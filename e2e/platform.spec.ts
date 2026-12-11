import AxeBuilder from '@axe-core/playwright';
import { type Page } from '@playwright/test';
import { expect, isProd, test } from './fixtures';
import { readFileSync } from 'node:fs';
import type { Level, PlacementQuestion, QuizQuestion } from '../src/app/content/content.model';
import { SITE } from '../src/app/core/site';

// Runs against the "open" build (npm run build:open): the course loads from plain files, no sign-in needed.
// Everything is derived from the built content, so the tests keep working as lessons are added.
const built = <T>(key: string): T => JSON.parse(readFileSync(`content-build/${key}.json`, 'utf8')) as T;
const curriculum = built<Level[]>('curriculum');
const placement = built<PlacementQuestion[]>('placement');
const quizzes = built<Record<string, QuizQuestion[]>>('quizzes');
const chapters = curriculum.flatMap((level) => level.chapters);
const lessons = chapters.flatMap((c) => c.lessons);
const first = lessons[0];
const firstUrl = `/${first.id}`;
const last = lessons[lessons.length - 1];
const lastUrl = `/${last.id}`;
const basics = curriculum[0];
const basicsLessons = basics.chapters.flatMap((c) => c.lessons);

/** The stored progress, whatever the storage prefix is. */
async function storedProgress(page: Page) {
  return page.evaluate(() => {
    const key = Object.keys(localStorage).find((k) => k.endsWith('.progress'));
    return key ? JSON.parse(localStorage.getItem(key)!) : null;
  });
}

test('the course mode chosen on the home page applies to lessons and is remembered', async ({
  page,
}) => {
  await page.goto('/');
  await page.getByText('Quick course', { exact: true }).click();

  await page.goto(firstUrl);
  const summary = page.getByRole('region', { name: 'Summary' });
  await expect(summary).toBeVisible();

  await page.reload();
  await expect(summary).toBeVisible();

  await page.getByRole('button', { name: 'Full', exact: true }).click();
  await expect(summary).toBeHidden();
});

test('the home page leads to both levels and a level page lists its chapters', async ({ page }) => {
  await page.goto('/');
  for (const level of curriculum)
    await expect(page.getByRole('link', { name: level.title, exact: true }).first()).toBeVisible();
  await page.getByRole('main').getByRole('link', { name: basics.title, exact: true }).click();
  await expect(page).toHaveURL(new RegExp(`/${basics.slug}$`));
  await expect(page.locator('main h1')).toHaveText(basics.title);
  await expect(page.locator('ol.chapters > li')).toHaveCount(basics.chapters.length);
});

test('wrong quiz answers go into the review queue', async ({ page }) => {
  const quiz = quizzes[first.id];
  await page.goto(firstUrl);

  const questions = page.locator('.quiz fieldset');
  for (const [i, q] of quiz.entries()) {
    await questions
      .nth(i)
      .getByRole('radio')
      .nth((q.answer + 1) % q.options.length)
      .check();
  }
  await page.getByRole('button', { name: 'Check answers' }).click();
  await expect(page.getByText(`0 of ${quiz.length} correct`)).toBeVisible();

  const progress = await storedProgress(page);
  expect(Object.keys(progress.review)).toEqual(quiz.map((_, i) => `${first.id}#${i}`));

  // The questions are due tomorrow, but can be practised right away.
  await page.locator('.review-hint').getByRole('link', { name: 'Review' }).click();
  await expect(page.getByText('Nothing is due right now.', { exact: false })).toBeVisible();
  await page.getByRole('button', { name: 'Practice now anyway' }).click();

  await expect(page.getByText(`Question 1 of ${quiz.length}`)).toBeVisible();
  await expect(page.getByRole('main').getByRole('heading', { level: 2 })).toBeFocused();
  await page.getByRole('main').getByRole('radio').nth(quiz[0].answer).check();
  await page.getByRole('button', { name: 'Check', exact: true }).click();
  await expect(page.getByText('Correct.')).toBeVisible();

  const after = await storedProgress(page);
  expect(after.review[`${first.id}#0`].box).toBe(1);
});

test('the placement test marks known chapters as done', async ({ page }) => {
  await page.goto('/placement');
  await page
    .locator('fieldset.question')
    .first()
    .getByRole('radio')
    .nth(placement[0].question.answer)
    .check();
  await page.getByRole('button', { name: 'See results' }).click();

  await expect(
    page.getByRole('heading', {
      name: `You already know your way around 1 of ${chapters.length} chapters.`,
    }),
  ).toBeFocused();
  await page.getByRole('button', { name: /as done/ }).click();
  await expect(page.getByText(/marked as done/)).toBeVisible();

  const progress = await storedProgress(page);
  expect(progress.completedLessons).toEqual(chapters[0].lessons.map((l) => l.id));
  // "Continue" on the home page leads to the first chapter that is left.
  expect(progress.lastLesson).toBe(chapters[1].lessons[0].id);
});

test('search finds lessons and opens them', async ({ page }) => {
  const target = last;
  await page.goto('/');
  const field = page.getByRole('combobox', { name: 'Search' });
  // The shortcut only works once the prerendered page is hydrated, so retry until the dialog opens.
  await expect(async () => {
    await page.keyboard.press('Control+k');
    await expect(field).toBeVisible({ timeout: 1000 });
  }).toPass();
  await field.fill(target.title);
  await page.getByRole('option').first().click();
  await expect(page).toHaveURL(new RegExp(`/${target.id}`));
});

test.describe('playground', () => {
  // Once the Angular service worker controls the page, it makes the fetch itself and page.route never sees it.
  test.use({ serviceWorkers: 'block' });

  test('the playground runs code on the runner and shows output and compiler errors', async ({
    page,
  }) => {
    // The static build has no runner – answer like runner/src/RunnerServer.java would.
    let calls = 0;
    // Matches the dev proxy path as well as an absolute runner URL in production builds.
    await page.route(/\/run$/, async (route) => {
      calls++;
      const body = route.request().postDataJSON() as { files: { path: string; content: string }[] };
      const broken = !body.files[0].content.includes(';');
      await route.fulfill({
        json: broken
          ? {
              compile: {
                ok: false,
                durationMs: 50,
                diagnostics: [
                  {
                    file: body.files[0].path,
                    line: 2,
                    column: 5,
                    kind: 'error',
                    message: "';' expected",
                  },
                ],
              },
              run: null,
            }
          : {
              compile: { ok: true, durationMs: 50, diagnostics: [] },
              run: {
                stdout: 'Hello from the runner\n',
                stderr: '',
                exitCode: 0,
                timedOut: false,
                truncated: false,
                durationMs: 42,
              },
            },
      });
    });
    const withExample =
      lessons.find((l) => l.id === 'basics/getting-started/first-program') ?? first;
    await page.goto(`/${withExample.id}`);
    await page
      .getByRole('main')
      .getByRole('button', { name: /Try it yourself/ })
      .first()
      .click();
    const editor = page.getByRole('textbox', { name: /Java code:/ }).first();
    await expect(editor).toBeVisible();

    await page.getByRole('button', { name: /Run/ }).first().click();
    await expect(page.getByText('Hello from the runner')).toBeVisible();
    await expect(page.getByText('Finished in 42 ms')).toBeVisible();

    await editor.click();
    await page.keyboard.press('Control+a');
    await page.keyboard.type('void main() {\n  IO.println("oops")\n}');
    await page.getByRole('button', { name: /Run/ }).first().click();
    await expect(page.getByText('Compilation failed – 1 error:')).toBeVisible();
    await expect(
      page.getByRole('region', { name: 'Output' }).getByText("';' expected"),
    ).toBeVisible();
    expect(calls).toBe(2);
  });
});

test('the cheat sheet lists every lesson and certificates need a whole level', async ({ page }) => {
  await page.goto('/cheatsheet');
  await expect(page.locator('article.lesson')).toHaveCount(lessons.length);

  await page.goto('/certificate');
  await expect(
    page.getByText(`So far you have completed 0 of ${basicsLessons.length}.`, { exact: false }),
  ).toBeVisible();
});

test('notes and bookmarks are saved and collected on the notes page', async ({ page }) => {
  await page.goto(firstUrl);
  const main = page.getByRole('main');
  await main.getByRole('button', { name: 'Bookmark lesson' }).click();
  await expect(main.getByRole('button', { name: 'Bookmarked' })).toHaveAttribute(
    'aria-pressed',
    'true',
  );
  await main.getByRole('textbox', { name: 'Your notes on this lesson' }).fill('Read again later');
  await expect(main.getByRole('status').filter({ hasText: 'Saved' })).toBeVisible();

  // Survives a reload …
  await page.reload();
  await expect(main.getByRole('textbox', { name: 'Your notes on this lesson' })).toHaveValue(
    'Read again later',
  );

  // … and shows up on the notes page.
  await page.goto('/notes');
  await expect(main.getByRole('heading', { name: 'Bookmarks', exact: true })).toBeVisible();
  await expect(main.getByRole('listitem').getByRole('link', { name: first.title })).toBeVisible();
  await expect(main.getByText('Read again later')).toBeVisible();

  await main.getByRole('button', { name: `Remove “${first.title}” from bookmarks` }).click();
  await expect(main.getByText('No bookmarks yet.', { exact: false })).toBeVisible();
  expect((await storedProgress(page)).bookmarks).toEqual([]);
});

test('the transfer code moves progress and notes to another browser', async ({ page, browser }) => {
  test.skip(isProd(), 'the second browser would need its own sign-in; cloud sync replaces the code there');
  await page.goto(firstUrl);
  await page
    .getByRole('main')
    .getByRole('textbox', { name: 'Your notes on this lesson' })
    .fill('Take along');
  await page.getByRole('main').getByRole('button', { name: 'Mark as done' }).click();
  await page.goto('/');
  await page.getByText('Manage progress').click();
  await page.getByRole('button', { name: 'Copy code' }).click();
  const code = await page.getByRole('textbox', { name: 'Your transfer code' }).inputValue();
  expect(code).toMatch(/^[A-Za-z0-9+/=]+$/);

  // A fresh browser context has no progress yet, so no confirmation is needed.
  const other = await browser.newPage();
  await other.goto('/');
  await other.getByText('Manage progress').click();
  await other.getByRole('textbox', { name: 'Code from the other device' }).fill(code);
  await other.getByRole('button', { name: 'Apply' }).click();
  await expect(other.getByRole('status').filter({ hasText: 'Progress applied.' })).toBeVisible();
  const progress = await storedProgress(other);
  expect(progress.completedLessons).toContain(first.id);
  expect(progress.notes[first.id]).toBe('Take along');
  await other.close();
});

test('the glossary filters terms and links to lessons', async ({ page }) => {
  await page.goto('/glossary');
  const main = page.getByRole('main');
  const terms = main.locator('dt');
  await expect(terms.first()).toBeVisible(); // the glossary is loaded at runtime
  const total = await terms.count();
  expect(total).toBeGreaterThan(20);

  await main.getByRole('searchbox', { name: 'Filter terms' }).fill('zzzz');
  await expect(main.getByText('No term matches “zzzz”.')).toBeVisible();
  await expect(terms).toHaveCount(0);

  await main.getByRole('searchbox', { name: 'Filter terms' }).fill('');
  await expect(terms).toHaveCount(total);
  const lessonLink = main.locator('dd a').first();
  const title = await lessonLink.textContent();
  await lessonLink.click();
  await expect(page.locator('main h1:visible').first()).toHaveText(title!.trim());
});

test('lessons stay readable offline once the service worker has cached the course', async ({
  page,
  context,
}) => {
  test.skip(isProd(), 'in the closed course the content comes from Supabase and is not cached for offline use');
  test.setTimeout(120_000);
  await page.goto(firstUrl);

  // Going offline while the worker is still downloading would abort its installation,
  // so wait until every file of the app and content groups is in its cache.
  await expect
    .poll(
      () =>
        page.evaluate(async () => {
          if (!navigator.serviceWorker.controller) return false;
          const manifest = await fetch(new URL('ngsw.json', document.baseURI), { cache: 'no-store' }).then((r) => r.json());
          const keys = await caches.keys();
          for (const group of ['app', 'content']) {
            const urls = manifest.assetGroups.find((g: { name: string }) => g.name === group).urls;
            const name = keys.find((key) => key.endsWith(`:assets:${group}:cache`));
            if (!name || (await (await caches.open(name)).keys()).length < urls.length) return false;
          }
          return true;
        }),
      { timeout: 90_000 },
    )
    .toBe(true);

  await context.setOffline(true);
  await page.goto(lastUrl);
  await expect(page.locator('main h1:visible').first()).toHaveText(last.title);
  await context.setOffline(false);
});

test('the account page offers the GitHub sign-in – or explains that accounts are off', async ({
  page,
}) => {
  test.skip(isProd(), 'signed in as the e2e account – the sign-in page is covered by members.spec.ts');
  if (SITE.cloud.url) {
    // Reached from the sign-in button at the top right, on every page.
    await page.goto('/');
    await page.getByRole('banner').getByRole('link', { name: 'Sign in' }).click();
    await expect(page).toHaveURL(/\/account$/);
  } else {
    await page.goto('/account');
  }
  const main = page.getByRole('main');
  const nav = page.getByRole('navigation', { name: 'Course navigation' });
  await expect(page.locator('main h1:visible').first()).toHaveText('Account');
  if (SITE.cloud.url) {
    await expect(main.getByRole('button', { name: 'Sign in with GitHub' })).toBeVisible();
    await expect(main.getByRole('textbox', { name: 'Email address' })).toBeVisible();
    // New email accounts need an invitation link, so there is no sign-up without one.
    await expect(main.getByText('New accounts with email need an invitation link', { exact: false })).toBeVisible();
    await expect(main.getByRole('button', { name: 'No account yet? Sign up' })).toHaveCount(0);
    await expect(nav.getByRole('link', { name: 'Account' })).toBeVisible();
  } else {
    await expect(
      main.getByText('Accounts aren’t set up on this site yet.', { exact: false }),
    ).toBeVisible();
    await expect(nav.getByRole('link', { name: 'Account' })).toHaveCount(0);
  }
});

test('the admin dashboard is only for admins', async ({ page }) => {
  await page.goto('/admin');
  await expect(page.locator('main h1:visible').first()).toHaveText('Dashboard');
  await expect(page.getByText('This page is for admins only.', { exact: false })).toBeVisible();
  await expect(
    page
      .getByRole('navigation', { name: 'Course navigation' })
      .getByRole('link', { name: 'Admin' }),
  ).toHaveCount(0);
});

test.describe('accessibility', () => {
  const pages = [
    '/',
    '/basics',
    '/intermediate',
    firstUrl,
    lastUrl,
    '/placement',
    '/review',
    '/cheatsheet',
    '/glossary',
    '/notes',
    '/account',
    '/admin',
    '/certificate',
    '/privacy',
  ];
  for (const colorScheme of ['light', 'dark'] as const) {
    for (const path of pages) {
      test(`${path} has no axe violations (${colorScheme})`, async ({ page }) => {
        await page.emulateMedia({ colorScheme });
        await page.goto(path);
        await expect(page.locator('main h1:visible').first()).toBeVisible();
        const results = await new AxeBuilder({ page })
          .withTags(['wcag2a', 'wcag2aa', 'best-practice'])
          .analyze();
        expect(
          results.violations.map((v) => `${v.id}: ${v.nodes.map((n) => n.target).join(', ')}`),
        ).toEqual([]);
      });
    }
  }
});
