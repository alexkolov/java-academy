// Keeps the free Supabase project awake: Supabase pauses free projects after a week without activity.
// Calls the read-only database function public.keep_alive() through the Data API (see
// supabase/migrations/*_accounts.sql). Project URL and publishable key are read from SITE.cloud in
// src/app/core/site.ts – both are public by design. Run by .github/workflows/supabase-keepalive.yml.
import { readFile } from 'node:fs/promises';

const site = await readFile(new URL('../src/app/core/site.ts', import.meta.url), 'utf8');
const cloud = /cloud:\s*\{[^}]*?url:\s*'([^']*)'[^}]*?key:\s*'([^']*)'/s.exec(site);
const [url, key] = cloud ? [cloud[1], cloud[2]] : ['', ''];
if (!url || !key) {
  console.log('SITE.cloud is not configured – nothing to keep awake.');
  process.exit(0);
}

const response = await fetch(`${url.replace(/\/$/, '')}/rest/v1/rpc/keep_alive`, {
  method: 'POST',
  headers: { apikey: key, 'Content-Type': 'application/json' },
  body: '{}',
  signal: AbortSignal.timeout(60_000),
});
const body = await response.text();
if (!response.ok) {
  console.error(`keep_alive answered ${response.status}: ${body}`);
  process.exit(1);
}
console.log(`Supabase is awake – database time ${body}`);
