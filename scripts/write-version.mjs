// Before the production build in the deploy job: writes the release version into src/app/core/version.ts, shown in
// the footer. Format: <date>.<n> – the date in German time (Europe/Berlin) and the number of the deploy on that day,
// starting with 1. The count comes from the successful GitHub Pages deployments of the day (GitHub API).
// Needs GITHUB_TOKEN (with "deployments: read") and GITHUB_REPOSITORY, both set in GitHub Actions.
// Usage: node scripts/write-version.mjs   (VERSION=… overrides the computed value)
import { writeFile } from 'node:fs/promises';

const TIME_ZONE = 'Europe/Berlin';
const dayOf = (date) => new Date(date).toLocaleDateString('sv-SE', { timeZone: TIME_ZONE }); // YYYY-MM-DD

async function api(path) {
  const response = await fetch(`https://api.github.com/repos/${process.env.GITHUB_REPOSITORY}${path}`, {
    headers: { Authorization: `Bearer ${process.env.GITHUB_TOKEN}`, Accept: 'application/vnd.github+json' },
  });
  if (!response.ok) throw new Error(`GitHub API ${path}: ${response.status} ${await response.text()}`);
  return response.json();
}

async function computeVersion() {
  const today = dayOf(Date.now());
  const deployments = await api('/deployments?environment=github-pages&per_page=100');
  let done = 0;
  for (const deployment of deployments.filter((d) => dayOf(d.created_at) === today)) {
    const [latest] = await api(`/deployments/${deployment.id}/statuses?per_page=1`);
    if (latest?.state === 'success') done++;
  }
  return `${today}.${done + 1}`;
}

const version = process.env.VERSION || (await computeVersion());
await writeFile(
  new URL('../src/app/core/version.ts', import.meta.url),
  `/** Release version shown in the footer – written by scripts/write-version.mjs in the deploy job. */\nexport const VERSION = '${version}';\n`,
);
console.log(`Version ${version}`);
