// Smoke test for a deployed code runner (see runner/README.md):
//   1. /health answers (retries while the service deploys or wakes up),
//      with --expect-version <v>: until it reports that version (a new deploy is live),
//   2. a Hello World program compiles and prints its output,
//   3. with --expect-no-network: a learner program cannot open outbound connections,
//   4. with --expect-auth: /run refuses requests without a token or with a wrong one.
// The runs authenticate with the environment variable RUNNER_API_TOKEN if it is set.
// Usage: node scripts/smoke-runner.mjs <runner URL> [--expect-version <v>] [--expect-no-network] [--expect-auth]
//          [--wait-minutes <n>]
const [base, ...flags] = process.argv.slice(2);
if (!base) {
  console.error(
    'Usage: node scripts/smoke-runner.mjs <runner URL> [--expect-version <v>] [--expect-no-network] [--expect-auth] [--wait-minutes <n>]',
  );
  process.exit(2);
}
const option = (name) => (flags.includes(name) ? flags[flags.indexOf(name) + 1] : undefined);
const url = base.replace(/\/$/, '');
const expectedVersion = option('--expect-version');
const waitMinutes = Number(option('--wait-minutes') ?? 5);
const token = process.env.RUNNER_API_TOKEN;
const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

async function waitForHealth() {
  const deadline = Date.now() + waitMinutes * 60_000;
  for (;;) {
    try {
      const response = await fetch(`${url}/health`, { signal: AbortSignal.timeout(90_000) });
      const body = await response.text();
      if (response.ok) {
        const version = JSON.parse(body).version;
        if (!expectedVersion || version === expectedVersion) return body;
        console.log(`health: version ${version}, waiting for ${expectedVersion} …`);
      } else {
        console.log(`health: ${response.status} ${body.slice(0, 200)}, retrying …`);
      }
    } catch (error) {
      console.log(`health: ${error.message}, retrying …`);
    }
    if (Date.now() > deadline)
      throw new Error(`the runner was not ready within ${waitMinutes} minutes`);
    await sleep(15_000);
  }
}

function post(source, authorization) {
  return fetch(`${url}/run`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...(authorization ? { Authorization: authorization } : {}) },
    body: JSON.stringify({
      files: [{ path: 'Main.java', content: source }],
      mainFile: 'Main.java',
      stdin: '',
    }),
    signal: AbortSignal.timeout(120_000),
  });
}

async function run(source) {
  const response = await post(source, token && `Bearer ${token}`);
  if (!response.ok) throw new Error(`/run answered ${response.status}: ${await response.text()}`);
  const result = await response.json();
  if (!result.compile.ok)
    throw new Error(`does not compile: ${JSON.stringify(result.compile.diagnostics)}`);
  if (result.run.timedOut) throw new Error('the program timed out');
  return result.run;
}

console.log(`health: ${await waitForHealth()}`);

const hello = await run('void main() {\n    IO.println("Hello from the runner");\n}\n');
if (hello.stdout.trim() !== 'Hello from the runner')
  throw new Error(`unexpected output: ${JSON.stringify(hello)}`);
console.log(`✓ Hello World (${hello.durationMs} ms)`);

if (flags.includes('--expect-no-network')) {
  // IP addresses, so a missing DNS resolver doesn't hide an open network.
  const probe = await run(`import java.net.*;

void main() {
    for (var target : new String[] {"1.1.1.1", "8.8.8.8"}) {
        try (var socket = new Socket()) {
            socket.connect(new InetSocketAddress(target, 443), 3000);
            IO.println("OPEN " + target);
        } catch (Exception e) {
            IO.println("BLOCKED " + target + " " + e.getClass().getSimpleName());
        }
    }
}
`);
  console.log(probe.stdout.trim());
  if (probe.stdout.includes('OPEN'))
    throw new Error('learner code can reach the internet – the network block is missing');
  console.log('✓ outbound network is blocked');
}

if (flags.includes('--expect-auth')) {
  const source = 'void main() {\n    IO.println("must not run");\n}\n';
  for (const [label, authorization] of [
    ['no token', undefined],
    ['a wrong token', 'Bearer not-a-valid-token'],
  ]) {
    const response = await post(source, authorization);
    if (response.status !== 401) throw new Error(`/run with ${label} answered ${response.status} instead of 401`);
  }
  console.log('✓ runs need an approved account');
}
