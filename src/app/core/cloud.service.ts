import { DOCUMENT, isPlatformBrowser } from '@angular/common';
import {
  afterNextRender,
  effect,
  inject,
  InjectionToken,
  PLATFORM_ID,
  Service,
  signal,
} from '@angular/core';
import type { SupabaseClient, User } from '@supabase/supabase-js';
import { BrowserStorage } from './browser-storage';
import { mergeProgress } from './progress-merge';
import { normalizeProgress, Progress, ProgressService } from './progress.service';
import { SITE } from './site';

/** Supabase project URL and publishable key; empty values switch the account feature off. */
export const CLOUD_CONFIG = new InjectionToken<{ url: string; key: string }>('CLOUD_CONFIG', {
  factory: () => SITE.cloud,
});

/** Creates the Supabase client. Loaded on demand, so visitors without an account never download it. */
export const CLOUD_CLIENT = new InjectionToken<() => Promise<SupabaseClient>>('CLOUD_CLIENT', {
  factory: () => {
    const { url, key } = inject(CLOUD_CONFIG);
    return () =>
      import('@supabase/supabase-js').then(({ createClient }) =>
        createClient(url, key, {
          auth: {
            flowType: 'pkce',
            persistSession: true,
            detectSessionInUrl: true,
            storageKey: AUTH_KEY,
          },
        }),
      );
  },
});

/** Row in the Supabase table "progress": one per user and Academy (see docs/cloud-setup.md). */
interface ProgressRow {
  data: unknown;
  updated_at: string;
}

/** What this browser knows about the synced state, kept in localStorage. */
interface SyncMeta {
  userId: string;
  /** updated_at of the cloud row the local progress builds on. */
  base?: string;
  /** Local changes that aren't in the cloud yet (e.g. made offline). */
  dirty: boolean;
}

export type SyncStatus = 'signed-out' | 'syncing' | 'saved' | 'error';
/** Approval of an account (Supabase table "members"): new accounts wait until an admin approves them. */
export type MemberStatus = 'pending' | 'approved' | 'rejected';

/** An account as admins see it (Supabase function admin_members). */
export interface Member {
  user_id: string;
  email: string | null;
  name: string | null;
  /** Sign-in methods linked to the account, e.g. ["google", "email"]. */
  providers: string[];
  is_admin: boolean;
  status: MemberStatus;
  created_at: string;
  decided_at: string | null;
}

/**
 * Row of the Supabase table "member_invitations": an open invitation link for an expected address. A redeemed link
 * is deleted (the account it approved is in the member list).
 */
export interface MemberInvitation {
  email: string;
  created_at: string;
  expires_at: string;
}

/** Thrown when course content is requested without an approved account. */
export class ContentLocked extends Error {
  constructor() {
    super('The course is only available to approved members.');
  }
}
/** Outcome of an invitation link that did not approve the account. */
export type CloudNotice = 'invite-other-email' | 'invite-invalid';

/** Result of the Supabase function admin_stats (see docs/cloud-setup.md). */
export interface AdminStats {
  views: { total: number; signedIn: number; anonymous: number; today: number };
  daily: { day: string; signedIn: number; anonymous: number }[];
  topPages: { path: string; views: number }[];
  /** Distinct signed-in accounts that viewed a page in the period. */
  activeUsers: number;
  users: {
    total: number;
    new: number;
    activeWeek: number;
    github: number;
    google: number;
    email: number;
  };
  learners: { withProgress: number; completedLessons: number; certificates: number };
}

const AUTH_KEY = `${SITE.storagePrefix}.auth`;
const META_KEY = `${SITE.storagePrefix}.cloud`;
const PUSH_DELAY = 2000;
/** Pull again when the tab comes back, at most this often. */
const PULL_INTERVAL = 30_000;
/** Sign-up without a session: Supabase still waits for an email confirmation, which this site can't send. */
const NO_SESSION =
  'The account was created but not signed in – “Confirm email” must be off in Supabase (docs/cloud-setup.md).';

/** Social logins offered on the account page; each must be enabled in Supabase (docs/cloud-setup.md). */
export type OAuthProvider = 'github' | 'google';

/**
 * Optional account (Google/GitHub/email login via Supabase) that keeps the progress in the cloud. Local
 * progress stays the source of truth for the UI; this service uploads changes and brings in changes from
 * other devices. Without SITE.cloud configured it does nothing.
 */
@Service()
export class CloudService {
  private readonly progress = inject(ProgressService);
  private readonly storage = inject(BrowserStorage);
  private readonly document = inject(DOCUMENT);
  private readonly createClient = inject(CLOUD_CLIENT);
  private readonly isBrowser = isPlatformBrowser(inject(PLATFORM_ID));

  private readonly config = inject(CLOUD_CONFIG);
  readonly enabled = !!(this.config.url && this.config.key);
  readonly user = signal<{ id: string; name: string; email: string | null } | null>(null);
  readonly status = signal<SyncStatus>('signed-out');
  readonly lastSync = signal<Date | null>(null);
  /** True while the session is being restored after a page load or the GitHub redirect. */
  readonly restoring = signal(false);
  readonly error = signal('');
  /** Supabase error code of the last failure (e.g. "invalid_credentials"), for a translated message. */
  readonly errorCode = signal('');
  /** Outcome to tell the visitor about, e.g. that an invitation link was meant for another address. */
  readonly notice = signal<CloudNotice | ''>('');
  /**
   * Code of the invitation link the visitor came with (`/account?invite=…`), taken out of the address bar. It is
   * redeemed right after signing in; Google/GitHub carry it through their redirect in the return path.
   */
  readonly invite = signal<string | null>(null);
  /** True for accounts listed in the Supabase table "admins" (see docs/cloud-setup.md). */
  readonly isAdmin = signal(false);
  /** Approval of the signed-in account; null while signed out or unknown (admins are always approved). */
  readonly access = signal<MemberStatus | null>(null);
  /** For admins: accounts waiting for approval. */
  readonly pendingMembers = signal(0);
  /** Settles once a stored session is restored (or there is none), e.g. before counting a page view. */
  readonly ready: Promise<void>;

  private markReady!: () => void;
  private client?: Promise<SupabaseClient>;
  /** The progress object that is known to be in the cloud – any other object is a local change. */
  private synced?: Progress;
  private pushTimer?: ReturnType<typeof setTimeout>;
  private lastPull = 0;
  private busy: Promise<void> = Promise.resolve();

  constructor() {
    this.ready = new Promise((resolve) => (this.markReady = resolve));
    if (!this.enabled || !this.isBrowser) {
      this.markReady();
      return;
    }

    afterNextRender(() => {
      const url = new URL(this.document.location.href);
      const invite = url.searchParams.get('invite');
      if (invite) {
        this.invite.set(invite);
        url.searchParams.delete('invite');
        this.replaceUrl(url);
      }
      const returning = url.searchParams.has('code') || url.searchParams.has('error_description');
      if (returning || this.storage.has(AUTH_KEY)) void this.restore(url);
      else this.markReady();
    });

    // Every local change is uploaded shortly after – a few changes in a row become one request.
    effect(() => {
      const current = this.progress.progress();
      if (!this.progress.loaded() || !this.user() || this.access() !== 'approved' || current === this.synced) return;
      this.writeMeta({ ...this.meta()!, dirty: true });
      clearTimeout(this.pushTimer);
      this.pushTimer = setTimeout(() => void this.run(() => this.push()), PUSH_DELAY);
    });

    const window = this.document.defaultView;
    this.document.addEventListener('visibilitychange', () => {
      if (this.document.visibilityState !== 'visible') return;
      // Someone waiting for approval gets in as soon as they come back after it.
      if (this.access() === 'pending') void this.refreshAccess();
      if (Date.now() - this.lastPull > PULL_INTERVAL) void this.sync();
    });
    window?.addEventListener('online', () => void this.sync());
  }

  /** Redirects to GitHub; afterwards GitHub sends the visitor back to `returnPath`. */
  async signIn(provider: OAuthProvider, returnPath: string): Promise<void> {
    this.clearMessages();
    const client = await this.getClient();
    const { error } = await client.auth.signInWithOAuth({
      provider,
      options: { redirectTo: this.absolute(returnPath) },
    });
    if (error) this.fail(error);
  }

  /**
   * Creates an account with email and password and signs it in right away ("Confirm email" is off in Supabase – the
   * site sends no emails). The account page offers this only with an invitation link.
   */
  async signUpWithEmail(email: string, password: string): Promise<void> {
    this.clearMessages();
    const client = await this.getClient();
    const { data, error } = await client.auth.signUp({ email, password });
    if (error) return this.fail(error);
    if (!data.session) return this.fail({ message: NO_SESSION });
    await this.signedIn(data.session.user);
  }

  async signInWithEmail(email: string, password: string): Promise<void> {
    this.clearMessages();
    const client = await this.getClient();
    const { data, error } = await client.auth.signInWithPassword({ email, password });
    if (error) return this.fail(error);
    await this.signedIn(data.user);
  }

  /** The address an invitation link is meant for – null if the link is unknown, expired or already used. */
  async invitationEmail(code: string): Promise<string | null> {
    const client = await this.getClient();
    const { data, error } = await client.rpc('invitation_email', { p_code: code });
    if (error) throw error;
    return typeof data === 'string' ? data : null;
  }

  /**
   * Reads whether the signed-in account is approved (table "members") and whether it is an admin. Called after
   * signing in, from the "Check again" button and when a waiting visitor comes back to the tab.
   */
  async refreshAccess(userId = this.user()?.id): Promise<void> {
    if (!userId) return;
    const client = await this.getClient();
    const [admin, member] = await Promise.all([
      client.rpc('is_admin'),
      client.from('members').select('status').eq('user_id', userId).maybeSingle<{ status: MemberStatus }>(),
    ]);
    const error = admin.error ?? member.error;
    if (error) {
      this.error.set(error.message);
      return;
    }
    const before = this.access();
    const status = admin.data === true ? 'approved' : (member.data?.status ?? 'pending');
    this.isAdmin.set(admin.data === true);
    this.access.set(status);
    if (admin.data === true) void this.countPending();
    // Just approved while signed in: bring the progress into the cloud now.
    if (this.user() && before !== 'approved' && status === 'approved') void this.sync();
  }

  /**
   * One entry of the course content (table "content", filled by scripts/upload-content.mjs) – null if there is no
   * such entry. Row level security only hands it out to approved accounts.
   */
  async loadContent(key: string): Promise<unknown> {
    await this.ready;
    if (this.access() !== 'approved') throw new ContentLocked();
    const client = await this.getClient();
    const { data, error } = await client
      .from('content')
      .select('data')
      .eq('app', SITE.storagePrefix)
      .eq('key', key)
      .maybeSingle<{ data: unknown }>();
    if (error) throw error;
    return data?.data ?? null;
  }

  /** Access token of the signed-in account, e.g. for the code runner – null when signed out. */
  async accessToken(): Promise<string | null> {
    if (!this.user()) return null;
    const client = await this.getClient();
    return (await client.auth.getSession()).data.session?.access_token ?? null;
  }

  /** All accounts with their approval state, sign-in methods and admin flag, newest first (admins only). */
  async members(): Promise<Member[]> {
    const client = await this.getClient();
    const { data, error } = await client.rpc('admin_members');
    if (error) throw error;
    void this.countPending();
    return (data ?? []) as Member[];
  }

  /** Approves or declines an account (Supabase function set_member_status, admins only). */
  async setMemberStatus(userId: string, status: MemberStatus): Promise<void> {
    const client = await this.getClient();
    const { error } = await client.rpc('set_member_status', { p_user: userId, p_status: status });
    if (error) throw error;
    await this.countPending();
  }

  /**
   * Removes an account for good: sign-in, member row and cloud progress (Supabase function delete_member, admins
   * only; not the own account and not other admins).
   */
  async deleteMember(userId: string): Promise<void> {
    const client = await this.getClient();
    const { error } = await client.rpc('delete_member', { p_user: userId });
    if (error) throw error;
    await this.countPending();
  }

  /** Invitation links (table "member_invitations", admins only), newest first. */
  async invitations(): Promise<MemberInvitation[]> {
    const client = await this.getClient();
    const { data, error } = await client
      .from('member_invitations')
      .select('email, created_at, expires_at')
      .order('created_at', { ascending: false })
      .returns<MemberInvitation[]>();
    if (error) throw error;
    return data;
  }

  /**
   * Creates an invitation link for an address (valid 30 days, deleted once redeemed); a link created before for the
   * same address stops working. The code is only stored as a hash, so the link can be shown only now.
   */
  async createInvitation(email: string): Promise<string> {
    const client = await this.getClient();
    const { data, error } = await client.rpc('create_member_invitation', { p_email: email });
    if (error) throw error;
    return this.absolute(`/account?invite=${encodeURIComponent(String(data))}`);
  }

  async removeInvitation(email: string): Promise<void> {
    const client = await this.getClient();
    const { error } = await client.from('member_invitations').delete().eq('email', email);
    if (error) throw error;
  }

  /**
   * Creates an approved email/password account for the end-to-end tests against the live site (`npm run e2e:prod`).
   * The sign-up runs on a separate client without a stored session, so the admin stays signed in.
   */
  async createTestAccount(email: string, password: string): Promise<void> {
    const { url, key } = this.config;
    const { createClient } = await import('@supabase/supabase-js');
    const temp = createClient(url, key, {
      auth: { persistSession: false, autoRefreshToken: false, detectSessionInUrl: false, storageKey: `${AUTH_KEY}.e2e` },
    });
    const { data, error } = await temp.auth.signUp({
      email,
      password,
      options: { data: { full_name: 'E2E tests' } },
    });
    if (error) throw error;
    if (!data.session) throw new Error(NO_SESSION);
    await temp.auth.signOut({ scope: 'local' });
    await this.setMemberStatus(data.session.user.id, 'approved');
  }

  private async countPending(): Promise<void> {
    const client = await this.getClient();
    const { count } = await client
      .from('members')
      .select('user_id', { count: 'exact', head: true })
      .eq('status', 'pending');
    this.pendingMembers.set(count ?? 0);
  }

  /** Visitor statistics for the admin dashboard (Supabase function admin_stats, admins only). */
  async adminStats(app: string, days: number): Promise<AdminStats> {
    const client = await this.getClient();
    const { data, error } = await client.rpc('admin_stats', { p_app: app, p_days: days });
    if (error) throw error;
    return data as AdminStats;
  }

  /**
   * Counts a page view (table "page_views"): only the page, language and time – plus the account
   * for signed-in visitors. Anonymous views go out as one small request without the Supabase library.
   */
  async recordPageView(path: string, lang: string): Promise<void> {
    if (!this.enabled || !this.isBrowser) return;
    await this.ready;
    const row = { app: SITE.storagePrefix, path, lang };
    try {
      if (this.user()) {
        const client = await this.getClient();
        await client.from('page_views').insert(row);
        return;
      }
      await fetch(`${this.config.url}/rest/v1/page_views`, {
        method: 'POST',
        headers: {
          apikey: this.config.key,
          'Content-Type': 'application/json',
          Prefer: 'return=minimal',
        },
        body: JSON.stringify(row),
        keepalive: true,
      });
    } catch {
      // Statistics are best effort – offline or blocked requests are simply not counted.
    }
  }

  /** Ends the session. The progress stays in this browser. */
  async signOut(): Promise<void> {
    const client = await this.getClient();
    await this.busy;
    await client.auth.signOut({ scope: 'local' });
    this.signedOut();
  }

  /** Deletes the account and its cloud progress (Supabase function delete_my_account). */
  async deleteAccount(): Promise<boolean> {
    const client = await this.getClient();
    await this.busy;
    const { error } = await client.rpc('delete_my_account');
    if (error) {
      this.error.set(error.message);
      return false;
    }
    await client.auth.signOut({ scope: 'local' });
    this.signedOut();
    return true;
  }

  /** Brings in changes from other devices and uploads local ones. */
  sync(): Promise<void> {
    if (!this.user() || this.access() !== 'approved') return Promise.resolve();
    return this.run(() => this.pull());
  }

  private async restore(url: URL): Promise<void> {
    this.restoring.set(true);
    try {
      const client = await this.getClient();
      // With ?code=… in the URL, getSession() waits until the client has exchanged it for a session.
      const { data, error } = await client.auth.getSession();
      const failure = url.searchParams.get('error_description') ?? error?.message;
      if (url.searchParams.has('code') || url.searchParams.has('error_description')) {
        for (const key of ['code', 'error', 'error_code', 'error_description'])
          url.searchParams.delete(key);
        this.replaceUrl(url);
      }
      if (failure) this.error.set(failure);
      if (!data.session) return;
      await this.signedIn(data.session.user);
    } catch (error) {
      this.error.set(String(error));
    } finally {
      this.restoring.set(false);
      this.markReady();
    }
  }

  private async signedIn(user: User): Promise<void> {
    const meta = this.meta();
    // Another account than last time: its cloud state is unrelated to the local one, so merge.
    if (meta?.userId !== user.id) this.writeMeta({ userId: user.id, dirty: true });
    await this.redeemInvite();
    // Only approved accounts keep progress in the cloud (row level security), so ask first.
    await this.refreshAccess(user.id);
    if (this.access() === 'approved') await this.run(() => this.pull());
    const name =
      user.user_metadata['user_name'] ??
      user.user_metadata['full_name'] ??
      user.user_metadata['name'] ??
      user.email ??
      'Account';
    this.user.set({ id: user.id, name, email: user.email ?? null });
  }

  private signedOut(): void {
    clearTimeout(this.pushTimer);
    this.user.set(null);
    this.isAdmin.set(false);
    this.access.set(null);
    this.pendingMembers.set(0);
    this.status.set('signed-out');
    this.synced = undefined;
    this.writeMeta(undefined);
  }

  /**
   * Redeems the invitation link the visitor came with: approves the account if its address is the invited one. With
   * another address the link stays valid (the visitor may sign out and come back with the invited address).
   */
  private async redeemInvite(): Promise<void> {
    const code = this.invite();
    if (!code) return;
    const client = await this.getClient();
    const { data, error } = await client.rpc('redeem_member_invitation', { p_code: code });
    if (error) {
      this.error.set(error.message);
      return;
    }
    if (data === 'other-email') {
      this.notice.set('invite-other-email');
      return;
    }
    this.invite.set(null);
    if (data === 'invalid') this.notice.set('invite-invalid');
  }

  private replaceUrl(url: URL): void {
    const history = this.document.defaultView?.history;
    history?.replaceState(history.state, '', url.pathname + url.search + url.hash);
  }

  /** Runs one sync step after the previous one, so pulls and pushes never overlap. */
  private run(step: () => Promise<void>): Promise<void> {
    this.busy = this.busy.then(async () => {
      this.status.set('syncing');
      try {
        await step();
        this.status.set('saved');
        this.lastSync.set(new Date());
        this.error.set('');
      } catch (error) {
        this.status.set('error');
        this.error.set(error instanceof Error ? error.message : String(error));
      }
    });
    return this.busy;
  }

  private async pull(): Promise<void> {
    this.lastPull = Date.now();
    const client = await this.getClient();
    const { data, error } = await client
      .from('progress')
      .select('data, updated_at')
      .eq('app', SITE.storagePrefix)
      .maybeSingle<ProgressRow>();
    if (error) throw error;
    const meta = this.meta()!;
    const local = this.progress.progress();
    const remote = data ? normalizeProgress(data.data) : undefined;

    if (!data || !remote) return this.push();
    if (data.updated_at === meta.base) {
      // Nothing new in the cloud – just upload what changed here.
      if (meta.dirty) return this.push();
      this.synced = local;
      return;
    }
    if (meta.base && !meta.dirty) {
      // Only the cloud changed: take it as it is, including removals made on the other device.
      this.apply(remote, data.updated_at);
      return;
    }
    // Both sides changed (or this is the first sync on this device): combine them.
    this.apply(mergeProgress(local, remote));
    await this.push();
  }

  private async push(): Promise<void> {
    clearTimeout(this.pushTimer);
    const client = await this.getClient();
    const user = (await client.auth.getSession()).data.session?.user;
    if (!user) throw new Error('Not signed in');
    const snapshot = this.progress.progress();
    const { data, error } = await client
      .from('progress')
      .upsert(
        { user_id: user.id, app: SITE.storagePrefix, data: snapshot },
        { onConflict: 'user_id,app' },
      )
      .select('updated_at')
      .single<Pick<ProgressRow, 'updated_at'>>();
    if (error) throw error;
    this.synced = snapshot;
    // Changed again while uploading? Then it stays dirty and the effect schedules the next push.
    this.writeMeta({
      userId: user.id,
      base: data.updated_at,
      dirty: this.progress.progress() !== snapshot,
    });
  }

  private apply(progress: Progress, base?: string): void {
    this.synced = progress;
    this.progress.replace(progress);
    const meta = this.meta()!;
    this.writeMeta(base ? { ...meta, base, dirty: false } : { ...meta, dirty: true });
  }

  private getClient(): Promise<SupabaseClient> {
    this.client ??= this.createClient().then((client) => {
      // Only set signals here – Supabase must not be called again inside this callback.
      client.auth.onAuthStateChange((event) => {
        if (event === 'SIGNED_OUT') this.signedOut();
      });
      return client;
    });
    return this.client;
  }

  private absolute(path: string): string {
    // Relative to <base href>, so it also works when the site lives in a subfolder (GitHub Pages).
    return new URL(path.replace(/^\//, ''), this.document.baseURI).href;
  }

  private clearMessages(): void {
    this.error.set('');
    this.errorCode.set('');
    this.notice.set('');
  }

  private fail(error: { message: string; code?: string }): void {
    this.error.set(error.message);
    this.errorCode.set(error.code ?? '');
  }

  private meta(): SyncMeta | undefined {
    return this.storage.read<SyncMeta>(META_KEY);
  }

  private writeMeta(meta: SyncMeta | undefined): void {
    if (meta) this.storage.write(META_KEY, meta);
    else this.storage.remove(META_KEY);
  }
}
