import AxeBuilder from '@axe-core/playwright';
import { expect, test } from './fixtures';
import { readFileSync } from 'node:fs';
import type { Level } from '../src/app/content/content.model';

// Runs against the production build (npm run build): the closed course. Without an approved account the site is
// only a landing page (public overview: levels and their sizes), sign-in and the privacy policy – and the course
// content is nowhere in the served files.
const curriculum = JSON.parse(readFileSync('content-build/curriculum.json', 'utf8')) as Level[];
const firstLesson = curriculum[0].chapters[0].lessons[0];

test('visitors who are not signed in see the landing page, but no course', async ({ page }) => {
  await page.goto('/');
  await expect(page).toHaveURL(/\/$/);
  const main = page.getByRole('main');
  await expect(main.locator('h1')).toHaveText('Java Academy');
  // The public overview: both levels with their sizes – no lesson titles.
  await expect(main.getByRole('link', { name: curriculum[0].title, exact: true })).toBeVisible();
  const lessonCount = curriculum[0].chapters.reduce((n, c) => n + c.lessons.length, 0);
  await expect(main.getByText(`${curriculum[0].chapters.length} chapters · ${lessonCount} lessons`).first()).toBeVisible();
  await expect(main.getByText(firstLesson.title)).toHaveCount(0);
  // No course navigation, no search.
  await expect(page.getByRole('navigation', { name: 'Course navigation' })).toHaveCount(0);
  await expect(page.getByRole('banner').getByRole('button', { name: /Search/ })).toHaveCount(0);

  // Every way into the course leads to sign-in.
  await main.getByRole('link', { name: curriculum[0].title, exact: true }).click();
  await expect(page).toHaveURL(new RegExp(`/account\\?next=${encodeURIComponent(`/${curriculum[0].slug}`)}$`));
  await expect(page.locator('main h1:visible').first()).toHaveText('Sign in');
  await expect(page.getByRole('main').getByText('only open to approved members', { exact: false })).toBeVisible();
  await expect(page.getByRole('main').getByRole('button', { name: 'Sign in with Google' })).toBeVisible();
  await expect(page.getByRole('main').getByRole('button', { name: 'Sign in with GitHub' })).toBeVisible();
});

test('a lesson link leads to sign-in and remembers where to go afterwards', async ({ page }) => {
  await page.goto(`/${firstLesson.id}`);
  await expect(page).toHaveURL(new RegExp(`/account\\?next=${encodeURIComponent(`/${firstLesson.id}`)}$`));
  await expect(page.getByText(firstLesson.title)).toHaveCount(0);
});

test('the course content is not part of the served files', async ({ request }) => {
  expect((await request.get('content/curriculum.json')).status()).toBe(404);
  // Every file of the build is listed in the service worker manifest.
  const manifest = (await (await request.get('ngsw.json')).json()) as { hashTable: Record<string, string> };
  const files = Object.keys(manifest.hashTable).filter((path) => /\.(js|html|json)$/.test(path));
  expect(files.length).toBeGreaterThan(5);
  for (const path of files) {
    const body = await (await request.get(path)).text();
    expect(body, path).not.toContain(firstLesson.title);
  }
});

test('the privacy policy stays public', async ({ page }) => {
  await page.goto('/privacy');
  await expect(page).toHaveURL(/\/privacy$/);
  await expect(page.locator('main h1:visible').first()).toHaveText('Privacy');
});

for (const colorScheme of ['light', 'dark'] as const) {
  for (const path of ['/account', '/']) {
    test(`${path} has no axe violations for visitors (${colorScheme})`, async ({ page }) => {
      await page.emulateMedia({ colorScheme });
      await page.goto(path);
      await expect(page.locator('main h1:visible').first()).toBeVisible();
      if (path === '/') await expect(page.getByRole('main').getByText(curriculum[0].description)).toBeVisible();
      const results = await new AxeBuilder({ page }).withTags(['wcag2a', 'wcag2aa', 'best-practice']).analyze();
      expect(results.violations.map((v) => `${v.id}: ${v.nodes.map((n) => n.target).join(', ')}`)).toEqual([]);
    });
  }
}
