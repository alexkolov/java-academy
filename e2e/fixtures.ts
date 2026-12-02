import { test as base, type Page } from '@playwright/test';

/** Session of the e2e account, written by prod.setup.ts. */
export const PROD_AUTH_FILE = 'test-results/.auth/prod.json';

/** The project runs against the live site (playwright.prod.config.ts) instead of a local build. */
export const isProd = () => base.info().project.name.startsWith('prod');

/**
 * Against the live site, the tests run signed in as the e2e account. Its progress must not leak from one test into
 * the next (or into the cloud): the Supabase table "progress" is answered locally – nothing stored, nothing read.
 */
export async function isolateCloudProgress(page: Page): Promise<void> {
  await page.route(/\/rest\/v1\/progress(\?|$)/, async (route) => {
    if (route.request().method() === 'GET') return route.fulfill({ json: [] });
    return route.fulfill({ status: 201, json: { updated_at: new Date().toISOString() } });
  });
}

/**
 * App paths in the tests are written as on the site ("/basics"). The live site lives in a subfolder
 * (https://…/java-academy/), so they are resolved relative to the baseURL ("./basics") – locally that's the same.
 */
export const appUrl = (url: string) => (url.startsWith('/') && !url.startsWith('//') ? `.${url}` : url);

export const test = base.extend<{ cloudProgress: void }>({
  page: async ({ page }, use) => {
    const goto = page.goto.bind(page);
    page.goto = (url, options) => goto(appUrl(url), options);
    await use(page);
  },
  cloudProgress: [
    async ({ page }, use) => {
      if (isProd()) await isolateCloudProgress(page);
      await use();
    },
    { auto: true },
  ],
});

export { expect } from '@playwright/test';
