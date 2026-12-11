import { Component, inject, resource, signal } from '@angular/core';
import { CloudService, MemberInvitation } from '@app/core/cloud.service';

const TEXT = {
  title: 'Invitation links',
  intro:
    'Enter the email address of someone you expect and send them the link (by chat or your own email). Whoever signs up through it with exactly this address – with a password, Google or GitHub – is approved at once; any other address waits for your approval above. A link works once and for 30 days.',
  email: 'Email address',
  create: 'Create link',
  creating: 'Creating …',
  created: (email: string) =>
    `Link for ${email} – copy it now, it is shown only once. Creating a new link for this address replaces it.`,
  linkLabel: 'Invitation link',
  copy: 'Copy link',
  copied: 'Copied.',
  loading: 'Loading …',
  failed: 'The list could not be loaded:',
  none: 'No invitation links yet.',
  address: 'Address',
  since: 'Created',
  state: 'State',
  actions: 'Actions',
  used: (date: string) => `Used ${date}`,
  expired: (date: string) => `Expired ${date}`,
  open: (date: string) => `Valid until ${date}`,
  remove: 'Remove',
  removeLabel: (email: string) => `Remove the invitation for ${email}`,
};

/** Invitation links for expected members (table "member_invitations", function create_member_invitation). */
@Component({
  selector: 'app-admin-invites',
  templateUrl: './admin-invites.html',
  styleUrls: ['./admin-members.scss', './admin-invites.scss'],
})
export class AdminInvites {
  private readonly cloud = inject(CloudService);
  protected readonly t = TEXT;

  protected readonly invitations = resource({ loader: () => this.cloud.invitations() });
  protected readonly busy = signal(false);
  protected readonly message = signal('');
  protected readonly error = signal('');
  /** The link just created – the code is not stored, so it can only be shown now. */
  protected readonly created = signal<{ email: string; link: string } | null>(null);

  protected date(iso: string): string {
    return new Intl.DateTimeFormat('en', { dateStyle: 'medium' }).format(new Date(iso));
  }

  protected state(invitation: MemberInvitation): string {
    if (invitation.used_at) return this.t.used(this.date(invitation.used_at));
    if (Date.parse(invitation.expires_at) <= Date.now()) return this.t.expired(this.date(invitation.expires_at));
    return this.t.open(this.date(invitation.expires_at));
  }

  protected errorText(error: unknown): string {
    return error instanceof Error ? error.message : String(error);
  }

  protected async create(event: Event, input: HTMLInputElement): Promise<void> {
    event.preventDefault();
    const email = input.value.trim().toLowerCase();
    if (!email || !input.checkValidity()) return;
    this.message.set('');
    this.error.set('');
    this.created.set(null);
    this.busy.set(true);
    try {
      const link = await this.cloud.createInvitation(email);
      this.created.set({ email, link });
      input.value = '';
      this.invitations.reload();
    } catch (error) {
      this.error.set(this.errorText(error));
    } finally {
      this.busy.set(false);
    }
  }

  protected async copy(link: string): Promise<void> {
    await navigator.clipboard.writeText(link);
    this.message.set(this.t.copied);
  }

  protected async remove(invitation: MemberInvitation): Promise<void> {
    this.message.set('');
    this.error.set('');
    try {
      await this.cloud.removeInvitation(invitation.email);
      this.invitations.update((list) => list?.filter((i) => i.email !== invitation.email));
      if (this.created()?.email === invitation.email) this.created.set(null);
    } catch (error) {
      this.error.set(this.errorText(error));
    }
  }
}
