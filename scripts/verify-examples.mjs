// Checks every example and exercise against a running code runner (see runner/README.md):
//   - examples compile and run without error or timeout,
//   - exercises: the starter code fails at least one check, the solution passes all of them.
// Usage: npm run content && npm run verify:examples   (RUNNER_URL defaults to http://localhost:8090)
import { existsSync } from 'node:fs';
import { readdir, readFile } from 'node:fs/promises';
import { join } from 'node:path';
import { fileURLToPath } from 'node:url';

const ROOT = fileURLToPath(new URL('..', import.meta.url));
const GENERATED = join(ROOT, 'content-build/examples');
const RUNNER = process.env.RUNNER_URL ?? 'http://localhost:8090';
const MARKER = '@@CHECK ';
const only = process.argv[2];

async function loadExample(file) {
  return JSON.parse(await readFile(join(GENERATED, file), 'utf8'));
}

const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

async function run(files, main, stdin = '') {
  // The runner allows RATE_LIMIT_PER_MINUTE runs per client (sliding window of one minute). With more examples
  // than that, wait for the window to move on instead of failing.
  for (let attempt = 1; ; attempt++) {
    const response = await fetch(`${RUNNER}/run`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', ...(process.env.RUNNER_API_TOKEN ? { Authorization: `Bearer ${process.env.RUNNER_API_TOKEN}` } : {}) },
      body: JSON.stringify({ files, ...main, stdin }),
    });
    if (response.status === 429 && attempt <= 15) {
      await response.text();
      if (attempt === 1) console.log('  (rate limit reached – waiting for the runner)');
      await sleep(5000);
      continue;
    }
    if (!response.ok) throw new Error(`runner answered ${response.status}: ${await response.text()}`);
    return response.json();
  }
}

const describeCompile = (result) =>
  result.compile.diagnostics.filter((d) => d.kind === 'error').map((d) => `${d.file}:${d.line} ${d.message}`).join('; ');

function checkResults(result) {
  if (!result.compile.ok) return { error: `does not compile: ${describeCompile(result)}` };
  const results = result.run.stdout
    .split('\n')
    .filter((line) => line.startsWith(MARKER))
    .map((line) => JSON.parse(line.slice(MARKER.length)));
  return { results };
}

/** Starter files with solution/ files swapped in. */
async function solutionFiles(example) {
  const dir = join(ROOT, 'examples', example.id, 'solution');
  return Promise.all(
    example.files.map(async (f) => (existsSync(join(dir, f.path)) ? { ...f, content: (await readFile(join(dir, f.path), 'utf8')).replace(/\r\n/g, '\n') } : f)),
  );
}

const failures = [];
const files = (await readdir(GENERATED)).filter((f) => f.endsWith('.json') && (!only || f === `${only}.json`));
for (const file of files) {
  const example = await loadExample(file);
  try {
    if (!example.checkFiles) {
      const result = await run(example.files, { mainFile: example.mainFile }, example.stdin ?? '');
      if (!result.compile.ok) throw new Error(`does not compile: ${describeCompile(result)}`);
      if (result.run.timedOut) throw new Error('timed out');
      if (result.run.exitCode !== 0) throw new Error(`exit code ${result.run.exitCode}: ${result.run.stderr.slice(0, 300)}`);
      console.log(`✓ ${example.id}`);
      continue;
    }
    const checkMain = { mainClass: 'CheckRunner' };
    const starter = checkResults(await run([...example.files, ...example.checkFiles], checkMain));
    const solution = checkResults(await run([...(await solutionFiles(example)), ...example.checkFiles], checkMain));
    if (solution.error) throw new Error(`solution ${solution.error}`);
    const failed = solution.results.filter((r) => !r.passed);
    if (failed.length) throw new Error(`solution fails ${failed.map((r) => `${r.id} (${r.message})`).join(', ')}`);
    if (!starter.error && starter.results.every((r) => r.passed)) throw new Error('the starter code already passes every check');
    console.log(`✓ ${example.id} (exercise, ${solution.results.length} checks)`);
  } catch (error) {
    failures.push(example.id);
    console.error(`✗ ${example.id}: ${error.message}`);
  }
}

if (failures.length) {
  console.error(`\n${failures.length} of ${files.length} examples failed.`);
  process.exit(1);
}
console.log(`\nAll ${files.length} examples OK.`);
