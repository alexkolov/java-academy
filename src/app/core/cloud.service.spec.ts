import { TestBed } from '@angular/core/testing';
import type { SupabaseClient } from '@supabase/supabase-js';
import { CLOUD_CLIENT, CLOUD_CONFIG, CloudService, MemberStatus } from './cloud.service';
import { ProgressService } from './progress.service';
import { SITE } from './site';

interface Row {
  data: unknown;
  updated_at: string;
}

/** Just enough of the Supabase client for CloudService, with the "progress" and "members" tables in memory. */
function fakeSupabase(row: Row | null, status: MemberStatus = 'approved') {
  const db = {
    row,
    status,
    uploads: [] as unknown[],
    clock: 0,
    /** Answer of redeem_member_invitation; 'approved' also approves the account. */
    redeem: 'approved' as 'approved' | 'other-email' | 'invalid',
    redeemed: [] as unknown[],
  };
  const user = { id: 'user-1', user_metadata: { user_name: 'octocat' } };
  const client = {
    auth: {
      getSession: async () => ({ data: { session: { user } }, error: null }),
      onAuthStateChange: () => ({ data: { subscription: { unsubscribe: () => undefined } } }),
      signOut: async () => ({ error: null }),
    },
    from: (table: string) => ({
      select: () => ({
        eq: () => ({
          maybeSingle: async () => ({ data: table === 'members' ? { status: db.status } : db.row, error: null }),
        }),
      }),
      upsert: (value: { data: unknown }) => ({
        select: () => ({
          single: async () => {
            db.row = { data: structuredClone(value.data), updated_at: `t${++db.clock}` };
            db.uploads.push(db.row.data);
            return { data: { updated_at: db.row.updated_at }, error: null };
          },
        }),
      }),
    }),
    rpc: async (name: string, args?: { p_code?: string }) => {
      if (name !== 'redeem_member_invitation') return { error: null };
      db.redeemed.push(args?.p_code);
      if (db.redeem === 'approved') db.status = 'approved';
      return { data: db.redeem, error: null };
    },
  };
  return { client: client as unknown as SupabaseClient, db };
}

const key = (name: string) => `${SITE.storagePrefix}.${name}`;
const remoteProgress = (completedLessons: string[]) => ({ version: 1, completedLessons });

/** Sets up the services as after a page load with a stored session, and waits for the first sync. */
async function signedIn(
  row: Row | null,
  status: MemberStatus = 'approved',
  redeem?: ReturnType<typeof fakeSupabase>['db']['redeem'],
) {
  const supabase = fakeSupabase(row, status);
  if (redeem) supabase.db.redeem = redeem;
  localStorage.setItem(key('auth'), '{"session":"stored"}');
  TestBed.configureTestingModule({
    providers: [
      { provide: CLOUD_CONFIG, useValue: { url: 'https://example.supabase.co', key: 'publishable' } },
      { provide: CLOUD_CLIENT, useValue: () => Promise.resolve(supabase.client) },
    ],
  });
  const progress = TestBed.inject(ProgressService);
  const cloud = TestBed.inject(CloudService);
  TestBed.tick();
  await vi.waitFor(() => expect(cloud.user()).not.toBeNull());
  return { ...supabase, progress, cloud };
}

describe('CloudService', () => {
  beforeEach(() => {
    localStorage.clear();
    history.replaceState(null, '', '/');
  });

  it('merges the local and the cloud progress on the first sign-in and uploads the result', async () => {
    localStorage.setItem(key('progress'), JSON.stringify(remoteProgress(['a/local'])));
    const { progress, cloud, db } = await signedIn({ data: remoteProgress(['b/cloud']), updated_at: 't0' });

    expect(cloud.user()?.name).toBe('octocat');
    expect(progress.progress().completedLessons).toEqual(['b/cloud', 'a/local']);
    expect(db.uploads).toHaveLength(1);
    expect((db.row!.data as { completedLessons: string[] }).completedLessons).toEqual(['b/cloud', 'a/local']);
  });

  it('uploads the local progress when the cloud has none yet', async () => {
    localStorage.setItem(key('progress'), JSON.stringify(remoteProgress(['a/local'])));
    const { db } = await signedIn(null);
    expect((db.row!.data as { completedLessons: string[] }).completedLessons).toEqual(['a/local']);
  });

  it('takes newer cloud progress as it is when nothing changed locally – including removals', async () => {
    localStorage.setItem(key('progress'), JSON.stringify(remoteProgress(['a/one', 'a/two'])));
    localStorage.setItem(key('cloud'), JSON.stringify({ userId: 'user-1', base: 't1', dirty: false }));
    const { progress, db } = await signedIn({ data: remoteProgress(['a/one']), updated_at: 't2' });

    expect(progress.progress().completedLessons).toEqual(['a/one']);
    expect(db.uploads).toHaveLength(0);
  });

  it('uploads local changes shortly after they happen', async () => {
    const { progress, db } = await signedIn({ data: remoteProgress([]), updated_at: 't0' });
    const uploads = db.uploads.length;

    progress.markCompleted('a/new');
    TestBed.tick();
    await vi.waitFor(() => expect(db.uploads.length).toBe(uploads + 1), { timeout: 4000 });
    expect((db.row!.data as { completedLessons: string[] }).completedLessons).toEqual(['a/new']);
    expect(JSON.parse(localStorage.getItem(key('cloud'))!)).toMatchObject({ base: db.row!.updated_at, dirty: false });
  });

  it('counts an anonymous page view with one small request, without the Supabase library', async () => {
    const createClient = vi.fn();
    const fetch = vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response(null, { status: 201 }));
    TestBed.configureTestingModule({
      providers: [
        { provide: CLOUD_CONFIG, useValue: { url: 'https://example.supabase.co', key: 'publishable' } },
        { provide: CLOUD_CLIENT, useValue: createClient },
      ],
    });
    const cloud = TestBed.inject(CloudService);
    TestBed.tick();
    await cloud.recordPageView('/basics/getting-started', 'en');

    expect(createClient).not.toHaveBeenCalled();
    expect(fetch).toHaveBeenCalledOnce();
    const [url, init] = fetch.mock.calls[0];
    expect(url).toBe('https://example.supabase.co/rest/v1/page_views');
    expect(JSON.parse(init!.body as string)).toEqual({ app: SITE.storagePrefix, path: '/basics/getting-started', lang: 'en' });
    fetch.mockRestore();
  });

  it('keeps the local progress after signing out', async () => {
    const { progress, cloud } = await signedIn({ data: remoteProgress(['a/one']), updated_at: 't0' });
    await cloud.signOut();
    expect(cloud.user()).toBeNull();
    expect(progress.progress().completedLessons).toEqual(['a/one']);
    expect(localStorage.getItem(key('cloud'))).toBeNull();
  });

  it('keeps the progress local while the account waits for approval, and syncs once it is approved', async () => {
    localStorage.setItem(key('progress'), JSON.stringify(remoteProgress(['a/local'])));
    const { cloud, db } = await signedIn(null, 'pending');
    expect(cloud.access()).toBe('pending');
    expect(db.uploads).toHaveLength(0);

    db.status = 'approved';
    await cloud.refreshAccess();
    expect(cloud.access()).toBe('approved');
    await vi.waitFor(() => expect(db.uploads).toHaveLength(1));
  });

  it('redeems an invitation link after signing in and takes the code out of the address bar', async () => {
    history.replaceState(null, '', '/account?next=%2F&invite=secret-code');
    const { cloud, db } = await signedIn(null, 'pending');
    expect(db.redeemed).toEqual(['secret-code']);
    expect(cloud.access()).toBe('approved');
    expect(cloud.invite()).toBeNull();
    expect(location.search).toBe('?next=%2F');
  });

  it('keeps an invitation for another address, so the visitor can come back with the invited one', async () => {
    history.replaceState(null, '', '/account?invite=secret-code');
    const { cloud } = await signedIn(null, 'pending', 'other-email');
    expect(cloud.access()).toBe('pending');
    expect(cloud.notice()).toBe('invite-other-email');
    expect(cloud.invite()).toBe('secret-code');
  });
});
