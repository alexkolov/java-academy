// Uploads the built course (content-build/, see build-content.mjs) into the Supabase table "content", where only
// approved members can read it. Runs in the deploy job of .github/workflows/ci.yml before the site goes live.
// Replaces all rows of this site in one transaction, so learners never see a half-updated course.
//
// Usage: npm run content && SUPABASE_DB_URL=postgresql://… node scripts/upload-content.mjs
// Needs psql (preinstalled on GitHub's Ubuntu runners) and the session pooler connection string (docs/cloud-setup.md).
import { spawnSync } from 'node:child_process';
import { randomBytes } from 'node:crypto';
import { existsSync } from 'node:fs';
import { readdir, readFile } from 'node:fs/promises';
import { join, relative } from 'node:path';
import { fileURLToPath } from 'node:url';

const ROOT = fileURLToPath(new URL('..', import.meta.url));
const DIR = join(ROOT, 'content-build');
const dbUrl = process.env.SUPABASE_DB_URL;
if (!dbUrl) {
  console.error('SUPABASE_DB_URL is not set – see docs/cloud-setup.md.');
  process.exit(1);
}
if (!existsSync(join(DIR, 'curriculum.json'))) {
  console.error('content-build/ is missing – run `npm run content` first.');
  process.exit(1);
}

const site = await readFile(join(ROOT, 'src/app/core/site.ts'), 'utf8');
const app = site.match(/storagePrefix:\s*'([^']+)'/)?.[1];
if (!app) throw new Error('storagePrefix not found in src/app/core/site.ts');

async function files(dir) {
  const result = [];
  for (const entry of await readdir(dir, { withFileTypes: true })) {
    const path = join(dir, entry.name);
    if (entry.isDirectory()) result.push(...(await files(path)));
    else if (entry.name.endsWith('.json')) result.push(path);
  }
  return result;
}

// Dollar quoting keeps the JSON exactly as it is; the tag is random, so content can't end the string early.
const tag = `$c${randomBytes(8).toString('hex')}$`;
const quote = (text) => {
  if (text.includes(tag)) throw new Error('dollar-quote tag found in content – run again');
  return `${tag}${text}${tag}`;
};

const rows = [];
for (const path of (await files(DIR)).sort()) {
  const key = relative(DIR, path).replace(/\\/g, '/').replace(/\.json$/, '');
  const json = await readFile(path, 'utf8');
  JSON.parse(json);
  rows.push(`(${quote(app)}, ${quote(key)}, ${quote(json)}::jsonb)`);
}

const sql = [
  'begin;',
  `delete from public.content where app = ${quote(app)};`,
  `insert into public.content (app, key, data) values\n${rows.join(',\n')};`,
  'commit;',
].join('\n');

const psql = spawnSync('psql', [dbUrl, '-v', 'ON_ERROR_STOP=1', '-q', '-X'], {
  input: sql,
  encoding: 'utf8',
  maxBuffer: 64 * 1024 * 1024,
});
if (psql.error) throw psql.error;
if (psql.status !== 0) {
  console.error(psql.stderr || psql.stdout);
  process.exit(psql.status ?? 1);
}
console.log(`Uploaded ${rows.length} content entries for "${app}" (${Math.round(sql.length / 1024)} KB).`);
