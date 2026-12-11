import { Component, inject, signal } from '@angular/core';
import { CloudService } from '@app/core/cloud.service';
import { SITE } from '@app/core/site';
import { e2eEnv, randomPassword, randomTestEmail } from './env-file';

const COMMAND = 'npm run e2e:prod';

const TEXT = {
  title: 'E2E test user',
  intro:
    '“npm run e2e:prod” runs the end-to-end tests against the live site, signed in as an approved test account. Creating one picks a random address and password – no email is sent.',
  create: 'Create test user',
  createAgain: 'Create another test user',
  creating: 'Creating …',
  created: (email: string) => `Test user ${email} created and approved.`,
  step1: 'Paste these lines into the .env file in the root of your local repository (replace any E2E_* lines already there). The password is shown only here.',
  step2: 'Then run the tests:',
  envLabel: 'Lines for .env',
  commandLabel: 'Command',
  copy: 'Copy',
  copyEnv: 'Copy .env lines',
  copyCommand: 'Copy command',
  copied: 'Copied to the clipboard.',
  copiedEnv: 'The .env lines are in the clipboard.',
};

/** Creates the account for the end-to-end tests against the live site and shows its .env lines. */
@Component({
  selector: 'app-admin-test-account',
  templateUrl: './admin-test-account.html',
  styleUrls: ['./admin-members.scss', './admin-invites.scss', './admin-test-account.scss'],
})
export class AdminTestAccount {
  private readonly cloud = inject(CloudService);
  protected readonly t = TEXT;
  protected readonly command = COMMAND;
  protected readonly busy = signal(false);
  protected readonly error = signal('');
  protected readonly message = signal('');
  /** Set once the account exists: its address and the lines for .env. */
  protected readonly created = signal<{ email: string; env: string } | null>(null);

  protected async create(): Promise<void> {
    const email = randomTestEmail(this.cloud.user()?.email);
    const password = randomPassword();
    this.error.set('');
    this.message.set('');
    this.busy.set(true);
    try {
      await this.cloud.createTestAccount(email, password);
      const env = e2eEnv(`${SITE.url}/`, email, password);
      this.created.set({ email, env });
      // Copy right away; browsers may refuse without a fresh click, then the Copy button is there.
      if (await this.writeClipboard(env)) this.message.set(this.t.copiedEnv);
    } catch (error) {
      this.error.set(error instanceof Error ? error.message : String(error));
    } finally {
      this.busy.set(false);
    }
  }

  protected async copy(text: string): Promise<void> {
    this.message.set((await this.writeClipboard(text)) ? this.t.copied : '');
  }

  private async writeClipboard(text: string): Promise<boolean> {
    try {
      await navigator.clipboard.writeText(text);
      return true;
    } catch {
      return false;
    }
  }
}
