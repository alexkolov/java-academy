// Takes the screenshots for README.md (docs/screenshots/*.png) from the open build.
// Usage: npm run build:open, npm run runner (code runner on :8090), then `node scripts/screenshots.mjs`.
// "Run" and "Check" are forwarded to the local runner, so the pictures show real compiler output.
import { chromium } from '@playwright/test';
import { spawn } from 'node:child_process';
import { mkdir } from 'node:fs/promises';

const PORT = 4175;
const BASE = `http://localhost:${PORT}`;
const RUNNER = process.env.RUNNER_URL ?? 'http://localhost:8090';
const OUT = 'docs/screenshots';

const server = spawn('npx', ['serve', 'dist/java-academy-open/browser', '-l', String(PORT), '--no-clipboard'], {
  shell: true,
  stdio: 'ignore',
});
try {
  await waitFor(BASE);
  await mkdir(OUT, { recursive: true });
  const browser = await chromium.launch({ channel: process.env.CI ? undefined : 'chrome' });

  const shoot = async (name, { dark = false, width = 1280, height = 800 } = {}, steps) => {
    const context = await browser.newContext({
      viewport: { width, height },
      deviceScaleFactor: 1.5,
      colorScheme: dark ? 'dark' : 'light',
      serviceWorkers: 'block',
    });
    const page = await context.newPage();
    await page.route(/\/run$/, async (route) => {
      const response = await route.fetch({ url: `${RUNNER}/run` });
      await route.fulfill({ response });
    });
    await steps(page);
    await page.waitForTimeout(400);
    await page.screenshot({ path: `${OUT}/${name}.png` });
    await context.close();
    console.log(`${OUT}/${name}.png`);
  };

  await shoot('home', {}, async (page) => {
    await page.goto(`${BASE}/`);
    await page.getByRole('heading', { name: 'Levels' }).waitFor();
  });

  await shoot('playground', {}, async (page) => {
    await page.goto(`${BASE}/basics/getting-started/first-program`);
    await page.getByRole('main').getByRole('button', { name: /Try it yourself/ }).first().click();
    await page.getByRole('button', { name: /^Run/ }).first().click();
    await page.getByText(/Finished in/).first().waitFor({ timeout: 30_000 });
    await page.getByRole('region', { name: 'Output' }).first().scrollIntoViewIfNeeded();
  });

  await shoot('exercise', { dark: true }, async (page) => {
    await page.goto(`${BASE}/basics/getting-started/first-program`);
    await page.getByRole('main').getByRole('button', { name: 'Start exercise' }).click();
    await page.getByRole('button', { name: 'Check', exact: true }).click();
    await page.getByRole('heading', { name: 'Checks' }).first().scrollIntoViewIfNeeded();
    await page.waitForTimeout(8_000);
  });

  await shoot('level', { dark: true }, async (page) => {
    await page.goto(`${BASE}/basics`);
    await page.locator('main h1:visible').first().waitFor();
  });

  await shoot('mobile', { width: 390, height: 844 }, async (page) => {
    await page.goto(`${BASE}/intermediate/money-and-currencies/why-not-double`);
    await page.locator('main h1:visible').first().waitFor();
  });

  await browser.close();
} finally {
  server.kill();
}

async function waitFor(url) {
  for (let i = 0; i < 60; i++) {
    try {
      if ((await fetch(url)).ok) return;
    } catch {
      // not up yet
    }
    await new Promise((resolve) => setTimeout(resolve, 500));
  }
  throw new Error(`${url} did not start`);
}
