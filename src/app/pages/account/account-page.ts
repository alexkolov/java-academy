import { NgTemplateOutlet } from '@angular/common';
import { afterNextRender, Component, computed, effect, inject, resource, signal } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CONTENT_SOURCE } from '@app/content/content-source';
import { ContentService } from '@app/content/content.service';
import { CloudService } from '@app/core/cloud.service';
import { UI_TEXT } from '@app/core/ui-text';

/**
 * Sign in with Google, GitHub or email so the progress is saved in the cloud and shows up on every device. In the
 * closed course (CONTENT_SOURCE "members") this is also the entrance: new accounts wait here until an admin
 * approves them, then the page leads on to where the visitor wanted to go (`?next=`).
 *
 * New email/password accounts need an invitation link (`?invite=…`, created on /admin): the site sends no emails,
 * so nothing else proves an address. Whoever signs up through the link with the invited address is approved at once.
 */
@Component({
  selector: 'app-account-page',
  imports: [NgTemplateOutlet, RouterLink],
  templateUrl: './account-page.html',
  styleUrl: './account-page.scss',
})
export default class AccountPage {
  private readonly title = inject(Title);
  private readonly router = inject(Router);
  protected readonly cloud = inject(CloudService);
  protected readonly content = inject(ContentService);
  protected readonly members = CONTENT_SOURCE === 'members';
  /** Where the visitor wanted to go before signing in (set by courseGuard) – only paths within this site. */
  protected readonly next = signal(safePath(inject(ActivatedRoute).snapshot.queryParamMap.get('next')));
  protected readonly text = UI_TEXT;
  protected readonly message = signal('');
  protected readonly mode = signal<'sign-in' | 'sign-up'>('sign-in');
  protected readonly busy = signal(false);
  /**
   * The page is prerendered: until the app has taken it over, a click on the submit button would send the bare HTML
   * form (a reload with empty fields) instead of signing in, so the button stays disabled until then.
   */
  protected readonly ready = signal(false);
  /** The address the invitation link is meant for; null for an unknown, expired or used link. */
  protected readonly invitation = resource({
    params: () => this.cloud.invite() ?? undefined,
    loader: ({ params }) => this.cloud.invitationEmail(params),
  });
  /**
   * Sign-in links (OAuth) lead back here and then on to `next` – the home page if the visitor came here directly, so
   * that nobody lands on the account page after signing in. They carry the invitation code along.
   */
  protected readonly returnPath = computed(() => {
    const invite = this.cloud.invite();
    const path = `/account?next=${encodeURIComponent(this.next() ?? '/')}`;
    return invite ? `${path}&invite=${encodeURIComponent(invite)}` : path;
  });
  protected readonly noticeText = computed(() => {
    const notice = this.cloud.notice();
    return notice ? this.text.cloudNotice[notice] : '';
  });
  /** Known Supabase errors in the visitor's language, anything else as Supabase phrased it. */
  protected readonly errorText = computed(() => {
    const known = this.text.authErrors as Record<string, string>;
    return known[this.cloud.errorCode()] ?? this.text.signInError(this.cloud.error());
  });
  protected readonly syncedTime = computed(() => {
    const time = this.cloud.lastSync();
    return time ? new Intl.DateTimeFormat('en', { timeStyle: 'short' }).format(time) : '';
  });

  constructor() {
    effect(() => this.title.setTitle(`${this.text.account} – ${this.text.appName}`));
    // Approved (right after signing in, or after "Check again"): continue to the page the visitor came for.
    effect(() => {
      const next = this.next();
      if (this.members && next && this.cloud.access() === 'approved') {
        this.next.set(null);
        void this.content.open().then((open) => open && this.router.navigateByUrl(next));
      }
    });
    // A valid invitation link opens the sign-up form.
    effect(() => {
      if (this.invitation.value()) this.mode.set('sign-up');
    });
    afterNextRender(() => this.ready.set(true));
  }

  protected async checkAgain(): Promise<void> {
    this.message.set('');
    this.busy.set(true);
    this.next.update((next) => next ?? '/');
    try {
      await this.cloud.refreshAccess();
      if (this.cloud.access() === 'pending') this.message.set(this.text.stillPending);
    } finally {
      this.busy.set(false);
    }
  }

  protected async submitEmail(event: Event, email: string, password: string): Promise<void> {
    event.preventDefault();
    this.message.set('');
    this.busy.set(true);
    // Signed in on this page: continue to the course afterwards (the effect in the constructor).
    this.next.update((next) => next ?? '/');
    try {
      if (this.mode() === 'sign-in') await this.cloud.signInWithEmail(email.trim(), password);
      else await this.cloud.signUpWithEmail(email.trim(), password);
    } finally {
      this.busy.set(false);
    }
  }

  protected async deleteAccount(): Promise<void> {
    if (!confirm(this.text.deleteAccountConfirm)) return;
    if (await this.cloud.deleteAccount()) this.message.set(this.text.accountDeleted);
  }
}

/** Accepts only paths on this site ("/basics/…"), never another origin ("//evil.example"). */
function safePath(path: string | null): string | null {
  return path && /^\/(?![/\\])/.test(path) ? path : null;
}
