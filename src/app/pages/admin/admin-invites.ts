import { Component, inject, output, resource, signal } from '@angular/core';
import { CloudService, MemberInvite } from '@app/core/cloud.service';
import { SITE } from '@app/core/site';

const TEXT = {
  title: 'Pre-approved email addresses',
  intro:
    'Enter the email address of someone you expect. As soon as they sign in with Google or GitHub using that address, their account is approved automatically. An account that already exists with this address is approved right away.',
  emailOnly:
    'Email/password accounts are only approved automatically once their address has been confirmed by email – which needs email delivery (SMTP) set up in Supabase. Until then, approve them in the list above.',
  email: 'Email address',
  add: 'Pre-approve',
  adding: 'Saving …',
  added: (email: string, approved: number) =>
    approved ? `${email} is pre-approved – the existing account was approved now.` : `${email} is pre-approved.`,
  loading: 'Loading …',
  failed: 'The list could not be loaded:',
  none: 'No pre-approved addresses yet.',
  address: 'Address',
  since: 'Added',
  state: 'State',
  actions: 'Actions',
  used: (date: string) => `Used ${date}`,
  open: 'Not used yet',
  remove: 'Remove',
  removeLabel: (email: string) => `Remove ${email}`,
};

/** Pre-approval of members by email address (table "member_invites", functions add_/remove_member_invite). */
@Component({
  selector: 'app-admin-invites',
  templateUrl: './admin-invites.html',
  styleUrls: ['./admin-members.scss', './admin-invites.scss'],
})
export class AdminInvites {
  private readonly cloud = inject(CloudService);
  protected readonly t = TEXT;
  protected readonly emailsConfirmed = SITE.cloud.emails;
  /** Fires when adding an address approved an existing account, so the members list can reload. */
  readonly approved = output<void>();

  protected readonly invites = resource({ loader: () => this.cloud.invites() });
  protected readonly busy = signal(false);
  protected readonly message = signal('');
  protected readonly error = signal('');

  protected date(iso: string): string {
    return new Intl.DateTimeFormat('en', { dateStyle: 'medium' }).format(new Date(iso));
  }

  protected errorText(error: unknown): string {
    return error instanceof Error ? error.message : String(error);
  }

  protected async add(event: Event, input: HTMLInputElement): Promise<void> {
    event.preventDefault();
    const email = input.value.trim().toLowerCase();
    if (!email || !input.checkValidity()) return;
    this.message.set('');
    this.error.set('');
    this.busy.set(true);
    try {
      const approved = await this.cloud.addInvite(email);
      this.message.set(this.t.added(email, approved));
      input.value = '';
      this.invites.reload();
      if (approved) this.approved.emit();
    } catch (error) {
      this.error.set(this.errorText(error));
    } finally {
      this.busy.set(false);
    }
  }

  protected async remove(invite: MemberInvite): Promise<void> {
    this.message.set('');
    this.error.set('');
    try {
      await this.cloud.removeInvite(invite.email);
      this.invites.update((list) => list?.filter((i) => i.email !== invite.email));
    } catch (error) {
      this.error.set(this.errorText(error));
    }
  }
}
