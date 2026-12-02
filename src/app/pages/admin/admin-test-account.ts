import { Component, computed, inject, signal } from '@angular/core';
import { CloudService } from '@app/core/cloud.service';
import { SITE } from '@app/core/site';
import { e2eEnv, mergeEnv, randomPassword } from './env-file';

const TEXT = {
  title: 'E2E test user',
  intro:
    'Creates an approved email/password account for “npm run e2e:prod”, which runs the end-to-end tests against the live site. The credentials go into the git-ignored .env file of your local repository – they are shown only here and only once.',
  email: 'Email address of the test user',
  emailHint: 'Use an address you own, e.g. with plus addressing (you+e2e@example.com).',
  password: 'Password',
  regenerate: 'New password',
  create: 'Create test user',
  creating: 'Creating …',
  created: 'The test user exists and is approved. Save the lines below into your .env file.',
  envLabel: 'Lines for your .env file',
  copy: 'Copy',
  copied: 'Copied.',
  save: 'Save into .env …',
  saveHint: 'Choose the .env file in the repository root – E2E_* lines are replaced, everything else stays.',
  saved: (name: string) => `Saved into ${name}.`,
  download: 'Download',
  confirmFirst:
    'Email confirmation is on: Supabase sends a confirmation link to this address. Click it – the address is pre-approved, so the account is approved automatically. Then save the lines below into your .env file.',
};

/** Minimal typing of the File System Access API (Chromium browsers). */
interface WritableFile {
  getFile(): Promise<File>;
  createWritable(): Promise<{ write(data: string): Promise<void>; close(): Promise<void> }>;
  name: string;
}
type OpenFilePicker = (options?: { multiple?: boolean }) => Promise<WritableFile[]>;

/**
 * Creates the account for the end-to-end tests against the live site and hands its credentials over to the
 * local .env file (File System Access API where available, otherwise copy or download).
 */
@Component({
  selector: 'app-admin-test-account',
  templateUrl: './admin-test-account.html',
  styleUrls: ['./admin-members.scss', './admin-invites.scss', './admin-test-account.scss'],
})
export class AdminTestAccount {
  private readonly cloud = inject(CloudService);
  protected readonly t = TEXT;
  protected readonly password = signal(randomPassword());
  protected readonly busy = signal(false);
  protected readonly error = signal('');
  protected readonly message = signal('');
  /** Set once the account exists: the credentials to hand over. */
  protected readonly createdFor = signal<{ email: string; password: string } | null>(null);
  protected readonly envText = computed(() => {
    const created = this.createdFor();
    if (!created) return '';
    const values = e2eEnv(`${SITE.url}/`, created.email, created.password);
    return Object.entries(values)
      .map(([key, value]) => `${key}=${value}`)
      .join('\n');
  });
  protected readonly canSaveFile = typeof window !== 'undefined' && 'showOpenFilePicker' in window;

  protected regenerate(): void {
    this.password.set(randomPassword());
  }

  protected async create(event: Event, input: HTMLInputElement): Promise<void> {
    event.preventDefault();
    const email = input.value.trim().toLowerCase();
    if (!email || !input.checkValidity()) return;
    this.error.set('');
    this.message.set('');
    this.busy.set(true);
    try {
      const result = await this.cloud.createTestAccount(email, this.password());
      this.createdFor.set({ email, password: this.password() });
      this.message.set(result === 'approved' ? this.t.created : this.t.confirmFirst);
    } catch (error) {
      this.error.set(error instanceof Error ? error.message : String(error));
    } finally {
      this.busy.set(false);
    }
  }

  protected async copy(): Promise<void> {
    await navigator.clipboard.writeText(this.envText() + '\n');
    this.message.set(this.t.copied);
  }

  /** Lets the admin pick the existing .env file and merges the E2E_* lines into it. */
  protected async saveIntoFile(): Promise<void> {
    const created = this.createdFor();
    if (!created) return;
    this.error.set('');
    try {
      const picker = (window as unknown as { showOpenFilePicker: OpenFilePicker }).showOpenFilePicker;
      const [handle] = await picker({ multiple: false });
      const current = await (await handle.getFile()).text();
      const writable = await handle.createWritable();
      await writable.write(mergeEnv(current, e2eEnv(`${SITE.url}/`, created.email, created.password)));
      await writable.close();
      this.message.set(this.t.saved(handle.name));
    } catch (error) {
      if (error instanceof DOMException && error.name === 'AbortError') return;
      this.error.set(error instanceof Error ? error.message : String(error));
    }
  }

  protected download(): void {
    const url = URL.createObjectURL(new Blob([this.envText() + '\n'], { type: 'text/plain' }));
    const link = document.createElement('a');
    link.href = url;
    link.download = 'e2e.env';
    link.click();
    URL.revokeObjectURL(url);
  }
}
