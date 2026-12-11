import { defineConfig, devices } from '@playwright/test';
import { existsSync } from 'node:fs';
import { PROD_AUTH_FILE } from './e2e/fixtures';
import { SITE } from './src/app/core/site';

/**
 * `npm run e2e:prod`: the same end-to-end tests as `npm run e2e`, against the live site.
 * - prod-visitor: members.spec.ts without an account (landing page, sign-in, no course content in the served files)
 * - prod-member:  platform.spec.ts signed in as the e2e account (create it on /admin → "E2E test user"; the
 *   credentials E2E_EMAIL / E2E_PASSWORD come from the git-ignored .env file). Its cloud progress is stubbed
 *   (e2e/fixtures.ts), so tests don't influence each other.
 * The tests derive their expectations from content-build/ – run them after the deploy of the same commit.
 */
if (existsSync('.env')) process.loadEnvFile('.env');

const baseURL = process.env['E2E_BASE_URL'] || `${SITE.url}/`;

export default defineConfig({
  testDir: './e2e',
  fullyParallel: true,
  workers: 2,
  retries: 1,
  reporter: 'list',
  timeout: 60_000,
  expect: { timeout: 15_000 },
  use: {
    // A trailing slash keeps the repository subfolder (/java-academy/) for the relative paths in the tests.
    baseURL: baseURL.endsWith('/') ? baseURL : `${baseURL}/`,
    trace: 'retain-on-failure',
    // Once the Angular service worker controls the page, it fetches from Supabase itself and page.route never sees
    // it – the stubbed cloud progress (e2e/fixtures.ts) would then read and write the e2e account's real progress.
    serviceWorkers: 'block',
    ...devices['Desktop Chrome'],
    channel: process.env['CI'] ? undefined : 'chrome',
  },
  projects: [
    { name: 'prod-visitor', testMatch: 'members.spec.ts' },
    { name: 'prod-setup', testMatch: 'prod.setup.ts' },
    {
      name: 'prod-member',
      testMatch: 'platform.spec.ts',
      dependencies: ['prod-setup'],
      use: { storageState: PROD_AUTH_FILE },
    },
  ],
});
