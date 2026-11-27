import { Component, computed, inject, resource, signal } from '@angular/core';
import { CloudService, Member, MemberStatus } from '../../core/cloud.service';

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
};

const ORDER: Record<MemberStatus, number> = { pending: 0, approved: 1, rejected: 2 };

/** Approve or decline accounts (Supabase table "members", function set_member_status). Shown to admins only. */
@Component({
  selector: 'app-admin-members',
  template: `
    <section class="card" aria-labelledby="members-title">
      <h2 id="members-title">{{ t.title }}</h2>
      <p class="intro">{{ t.intro }}</p>
      @if (members.isLoading() && !members.hasValue()) {
        <p role="status">{{ t.loading }}</p>
      } @else if (members.error(); as error) {
        <p role="alert">{{ t.failed }} {{ errorText(error) }}</p>
      } @else {
        <p role="status" class="summary">{{ pendingCount() ? t.pending(pendingCount()) : t.nonePending }}</p>
        @if (sorted().length) {
          <div class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th scope="col">{{ t.name }}</th>
                  <th scope="col">{{ t.signedUp }}</th>
                  <th scope="col">{{ t.status }}</th>
                  <th scope="col">{{ t.actions }}</th>
                </tr>
              </thead>
              <tbody>
                @for (member of sorted(); track member.user_id) {
                  <tr>
                    <td>
                      <span class="who">{{ who(member) }}</span>
                      @if (member.name && member.email) {
                        <span class="detail">{{ member.email }}</span>
                      }
                      @if (member.provider) {
                        <span class="detail">{{ member.provider }}</span>
                      }
                    </td>
                    <td>{{ date(member.created_at) }}</td>
                    <td>
                      <span class="status" [class]="member.status">{{ t.statusLabel[member.status] }}</span>
                    </td>
                    <td class="buttons">
                      @if (member.status !== 'approved') {
                        <button
                          type="button"
                          class="button"
                          [disabled]="busy() === member.user_id"
                          [attr.aria-label]="t.actionLabel(t.approve, who(member))"
                          (click)="set(member, 'approved')"
                        >
                          {{ t.approve }}
                        </button>
                      }
                      @if (member.status === 'pending') {
                        <button
                          type="button"
                          class="button secondary"
                          [disabled]="busy() === member.user_id"
                          [attr.aria-label]="t.actionLabel(t.reject, who(member))"
                          (click)="set(member, 'rejected')"
                        >
                          {{ t.reject }}
                        </button>
                      }
                      @if (member.status === 'approved' && member.user_id !== cloud.user()?.id) {
                        <button
                          type="button"
                          class="button secondary"
                          [disabled]="busy() === member.user_id"
                          [attr.aria-label]="t.actionLabel(t.revoke, who(member))"
                          (click)="set(member, 'rejected')"
                        >
                          {{ t.revoke }}
                        </button>
                      }
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        } @else {
          <p>{{ t.none }}</p>
        }
      }
      @if (actionError()) {
        <p role="alert">{{ actionError() }}</p>
      }
    </section>
  `,
  styles: `
    .card {
      margin-bottom: 1.5rem;
      padding: 1rem 1.25rem;
      border: 1px solid var(--border);
      border-radius: 0.6rem;
      background: var(--surface);
    }
    h2 {
      margin-top: 0;
      font-size: 1.15rem;
    }
    .intro,
    .detail {
      color: var(--text-muted);
    }
    .summary {
      font-weight: 600;
    }
    .table-wrap {
      overflow-x: auto;
    }
    table {
      width: 100%;
      border-collapse: collapse;
    }
    th,
    td {
      padding: 0.6rem 0.5rem;
      border-bottom: 1px solid var(--border);
      text-align: left;
      vertical-align: top;
    }
    .who {
      font-weight: 600;
    }
    .detail {
      display: block;
      font-size: 0.85rem;
      overflow-wrap: anywhere;
    }
    .status {
      display: inline-block;
      padding: 0.1rem 0.5rem;
      border-radius: 999px;
      border: 1px solid var(--border-strong);
      font-size: 0.85rem;
      &.pending {
        border-color: var(--accent);
        background: var(--accent-soft);
      }
    }
    .buttons {
      display: flex;
      flex-wrap: wrap;
      gap: 0.5rem;
    }
  `,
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

  protected who(member: Member): string {
    return member.name || member.email || member.user_id;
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
