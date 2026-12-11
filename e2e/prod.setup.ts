import { expect, test as setup } from '@playwright/test';
import { isolateCloudProgress, PROD_AUTH_FILE } from './fixtures';

// Signs in once as the e2e account (created on /admin → "E2E test user", credentials in .env) and stores the
// session for the tests of the "prod-member" project.
setup('sign in as the e2e account', async ({ page }) => {
  const email = process.env['E2E_EMAIL'];
  const password = process.env['E2E_PASSWORD'];
  if (!email || !password) {
    throw new Error('E2E_EMAIL and E2E_PASSWORD are missing – create the test user on /admin and save it into .env.');
  }
  await isolateCloudProgress(page);
  await page.goto('account');
  const form = page.locator('form').filter({ has: page.getByRole('textbox', { name: 'Email address' }) });
  // /account is prerendered: a click before hydration submits the bare HTML form (a reload with empty fields)
  // instead of signing in, so retry until the sign-in request actually goes out.
  await expect(async () => {
    await form.getByRole('textbox', { name: 'Email address' }).fill(email);
    await form.getByLabel('Password').fill(password);
    const signIn = page.waitForRequest((r) => r.url().includes('/auth/v1/token'), { timeout: 2000 });
    await form.getByRole('button', { name: 'Sign in', exact: true }).click();
    await signIn;
  }).toPass();
  // Approved accounts continue to the start page with the course navigation.
  await expect(page.getByRole('navigation', { name: 'Course navigation' })).toBeVisible({ timeout: 30_000 });
  await page.context().storageState({ path: PROD_AUTH_FILE });
});
