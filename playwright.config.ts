import { defineConfig, devices } from '@playwright/test';

const ci = !!process.env['CI'];
/** "open" build: course from plain files (platform features). Production build: the closed course. */
const OPEN = { port: 4173, dir: 'dist/java-academy-open/browser' };
const MEMBERS = { port: 4174, dir: 'dist/java-academy/browser' };

/**
 * End-to-end tests of the platform itself (not of the course examples).
 * Build first: `npm run build && npm run build:open`, then `npm run e2e`.
 */
export default defineConfig({
  testDir: './e2e',
  fullyParallel: true,
  // More workers make the prerendered pages hydrate too slowly on a busy machine.
  workers: 2,
  forbidOnly: ci,
  retries: ci ? 1 : 0,
  reporter: ci ? [['github'], ['list']] : 'list',
  use: {
    trace: 'retain-on-failure',
    // Locally the installed Chrome is enough; CI installs Playwright's Chromium.
    ...devices['Desktop Chrome'],
    channel: ci ? undefined : 'chrome',
  },
  projects: [
    { name: 'open', testMatch: 'platform.spec.ts', use: { baseURL: `http://localhost:${OPEN.port}` } },
    { name: 'members', testMatch: 'members.spec.ts', use: { baseURL: `http://localhost:${MEMBERS.port}` } },
  ],
  webServer: [OPEN, MEMBERS].map(({ port, dir }) => ({
    command: `npx serve ${dir} -l ${port} --no-clipboard`,
    url: `http://localhost:${port}/`,
    reuseExistingServer: !ci,
  })),
});
