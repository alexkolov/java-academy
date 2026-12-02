import { Component, computed, effect, inject, signal } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CONTENT_SOURCE } from '@app/content/content-source';
import { ContentService } from '@app/content/content.service';
import { CloudService } from '@app/core/cloud.service';
import { SITE } from '@app/core/site';
import { UI_TEXT } from '@app/core/ui-text';

/**
 * Sign in with Google, GitHub or email so the progress is saved in the cloud and shows up on every device. In the
 * closed course (CONTENT_SOURCE "members") this is also the entrance: new accounts wait here until an admin
 * approves them, then the page leads on to where the visitor wanted to go (`?next=`).
 */
@Component({
  selector: 'app-account-page',
  imports: [RouterLink],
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
  /** Password reset needs email delivery (see SITE.cloud.emails). */
  protected readonly emails = SITE.cloud.emails;
  /**
   * Sign-in links (OAuth, email confirmation) lead back here and then on to `next` – the home page if the visitor
   * came here directly, so that nobody lands on the account page after signing in.
   */
  protected readonly returnPath = computed(() => `/account?next=${encodeURIComponent(this.next() ?? '/')}`);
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
    // Approved (right after signing in, or after "Check again"): continue to the page the visitor came for. Not while
    // a password reset link is open – the new password has to be set here first.
    effect(() => {
      const next = this.next();
      if (this.members && next && this.cloud.access() === 'approved' && !this.cloud.recovery()) {
        this.next.set(null);
        void this.content.open().then((open) => open && this.router.navigateByUrl(next));
      }
    });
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
      else await this.cloud.signUpWithEmail(email.trim(), password, this.returnPath());
    } finally {
      this.busy.set(false);
    }
  }

  protected async forgot(email: HTMLInputElement): Promise<void> {
    this.message.set('');
    if (!email.value.trim() || !email.checkValidity()) {
      this.message.set(this.text.forgotNeedsEmail);
      email.focus();
      return;
    }
    // The reset link must stay on this page (new password form), so it doesn't carry `next`.
    await this.cloud.resetPassword(email.value.trim(), '/account');
  }

  protected async setPassword(event: Event, password: string): Promise<void> {
    event.preventDefault();
    await this.cloud.updatePassword(password);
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
