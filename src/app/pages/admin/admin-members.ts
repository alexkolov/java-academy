import { Component, computed, inject, resource, signal } from '@angular/core';
import { CloudService, Member, MemberStatus } from '@app/core/cloud.service';

const TEXT = {
  title: 'Members',
  intro: 'New accounts can only see the course after you approve them. Declined accounts stay locked out.',
  pending: (n: number) => (n === 1 ? '1 account is waiting for approval.' : `${n} accounts are waiting for approval.`),
  nonePending: 'No account is waiting for approval.',
  loading: 'Loading members …',
  failed: 'The members could not be loaded:',
  name: 'Account',
  signedUp: 'Signed up',
  status: 'Status',
  actions: 'Actions',
  statusLabel: { pending: 'Waiting', approved: 'Approved', rejected: 'Declined' } satisfies Record<MemberStatus, string>,
  approve: 'Approve',
  reject: 'Decline',
  revoke: 'Revoke access',
  actionLabel: (action: string, who: string) => `${action}: ${who}`,
  none: 'No accounts yet.',
  admin: '(Admin)',
  authentication: 'Authentication',
};

const PROVIDER_LABEL: Record<string, string> = { google: 'Google', github: 'GitHub', email: 'Email' };

const ORDER: Record<MemberStatus, number> = { pending: 0, approved: 1, rejected: 2 };

/** Approve or decline accounts (Supabase table "members", function set_member_status). Shown to admins only. */
@Component({
  selector: 'app-admin-members',
  templateUrl: './admin-members.html',
  styleUrl: './admin-members.scss',
})
export class AdminMembers {
  protected readonly cloud = inject(CloudService);
  protected readonly t = TEXT;
  protected readonly busy = signal<string | null>(null);
  protected readonly actionError = signal('');

  protected readonly members = resource({ loader: () => this.cloud.members() });
  protected readonly sorted = computed(() =>
    [...(this.members.value() ?? [])].sort(
      (a, b) => ORDER[a.status] - ORDER[b.status] || b.created_at.localeCompare(a.created_at),
    ),
  );
  protected readonly pendingCount = computed(() => this.sorted().filter((m) => m.status === 'pending').length);

  /** Loads the list again, e.g. after a pre-approval approved an account. */
  reload(): void {
    this.members.reload();
  }

  protected who(member: Member): string {
    return member.name || member.email || member.user_id;
  }

  protected providers(member: Member): string {
    return member.providers.map((p) => PROVIDER_LABEL[p] ?? p.charAt(0).toUpperCase() + p.slice(1)).join(', ');
  }

  protected date(iso: string): string {
    return new Intl.DateTimeFormat('en', { dateStyle: 'medium', timeStyle: 'short' }).format(new Date(iso));
  }

  protected errorText(error: unknown): string {
    return error instanceof Error ? error.message : String(error);
  }

  protected async set(member: Member, status: MemberStatus): Promise<void> {
    this.actionError.set('');
    this.busy.set(member.user_id);
    try {
      await this.cloud.setMemberStatus(member.user_id, status);
      this.members.update((list) =>
        list?.map((m) => (m.user_id === member.user_id ? { ...m, status, decided_at: new Date().toISOString() } : m)),
      );
    } catch (error) {
      this.actionError.set(this.errorText(error));
    } finally {
      this.busy.set(null);
    }
  }
}
