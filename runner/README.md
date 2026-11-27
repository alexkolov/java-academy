# Java Academy code runner

Compiles and runs learner code on a real JDK (Java 25) for the "Try it yourself" playgrounds and exercise checks.
Plain Java, no dependencies: `RunnerServer` (HTTP), `Sandbox` (compile + run), `Config` (environment), `Json`.

## Run it

```bash
docker compose -f runner/docker-compose.yml up --build      # or: npm run runner
curl http://localhost:8090/health
```

`npm start` proxies `/api/runner/*` to `http://localhost:8090` (see `proxy.conf.json`).

## Deploy to Render

Production runs on a [Render](https://render.com/docs/deploying-an-image) free web service (0.1 CPU, 512 MB,
Frankfurt), defined in [`render.yaml`](../render.yaml). `.github/workflows/runner.yml` runs on each push to `master`
that changes the runner (or manually via *Actions → Runner → Run workflow*):

1. builds the image and tests it under the free instance's limits, with network isolation switched on,
2. pushes it to GitHub Container Registry as `ghcr.io/<owner>/java-academy-runner:<commit>` and `:latest`,
3. calls the service's deploy hook with that image,
4. waits until `/health` reports the new version and smoke-tests it (`scripts/smoke-runner.mjs`) – including that
   learner code **cannot reach the internet** and that runs **without an approved account are refused**.

One-time setup:

1. **Push the image once:** push to `master` (or run the workflow). `build` pushes the image; `deploy` fails because
   Render isn't set up yet – that's expected.
2. **Make the image public:** new GHCR packages are private. On GitHub open your profile → *Packages* →
   `java-academy-runner` → *Package settings* → *Change visibility* → **Public**.
3. **Create the service:** Render dashboard → *New* → *Blueprint* → connect this repository. Render reads
   `render.yaml` and creates `java-academy-runner`. Wait for the first deploy; its log should show
   `network isolation: unshare` and no `REFUSING TO RUN CODE`.
4. **Connect the pipeline:** in Render, *java-academy-runner → Settings → Deploy Hook*, copy the URL. In GitHub
   (*Settings → Secrets and variables → Actions*) add it as **secret** `RENDER_DEPLOY_HOOK_URL`, and add the service
   URL (e.g. `https://java-academy-runner.onrender.com`) as **variable** `RUNNER_URL`.
5. **Pipeline token:** create a random value (e.g. `openssl rand -hex 32`, or a password manager). Add it in Render
   (*java-academy-runner → Environment*) as `RUNNER_API_TOKEN` and in GitHub as **secret** `RUNNER_API_TOKEN`. The
   smoke test uses it to run code without a learner account. If the service wasn't created from the Blueprint, also add
   `SUPABASE_URL` and `SUPABASE_KEY` from `render.yaml` in the dashboard.
6. **Point the site at it:** put the same URL into `SITE.runner.url` in `src/app/core/site.ts` and push.
7. Re-run the failed workflow – from now on every runner change deploys by itself.

Things to know about the free instance:

- It **spins down after 15 minutes without requests**. The next request wakes it, which takes about a minute – the
  first Run after a break is slow. Free services get 750 hours per month (sleeping time doesn't count).
- With 0.1 CPU a run takes about 1–5 s (compile + start a JVM). Timeouts are raised accordingly
  (`COMPILE_TIMEOUT_MS=60000`, `RUN_TIMEOUT_MS=30000`) and only one program runs at a time (`MAX_CONCURRENT=1`),
  further requests wait up to 30 s. If that gets too slow, change `plan` in `render.yaml`.
- Settings belong in `render.yaml` (Render syncs the Blueprint), not in the dashboard.
- **Network isolation:** Render cannot block outbound traffic, so the runner does it itself
  (`NETWORK_ISOLATION=unshare`): every learner JVM starts in its own empty network namespace via
  `unshare --net --map-root-user`, then drops all capabilities (`setpriv`), so it can't even configure the devices
  in there. Kernel placeholder devices such as `tunl0` (down, no address) are accepted as long as no route exists. This needs unprivileged user namespaces. If Render's hosts don't allow them, the
  runner logs `REFUSING TO RUN CODE`, `/health` answers 503 and the deploy never goes live – it fails closed instead
  of running code with internet access. In that case the runner needs a host that can block egress itself (e.g. a
  small VPS with `docker-compose.yml`).

## API

`POST /run`

```json
{
  "files": [{ "path": "Main.java", "content": "void main() { IO.println(\"Hi\"); }" }],
  "mainFile": "Main.java",
  "stdin": ""
}
```

`mainClass` (e.g. `"shop.App"`) can be given instead of `mainFile`. Paths must be relative `.java` paths; folders are
packages. Response:

```json
{
  "compile": { "ok": true, "diagnostics": [], "durationMs": 120 },
  "run": { "stdout": "Hi\n", "stderr": "", "exitCode": 0, "timedOut": false, "truncated": false, "durationMs": 45 }
}
```

With compile errors, `compile.ok` is `false`, `diagnostics` lists `{ file, line, column, kind, message }` and `run` is
`null`. A program that runs too long is killed (`timedOut: true`, `exitCode: null`). Errors: `400` invalid request,
`429` rate limit, `503` all slots busy or network isolation broken. `GET /health` returns the JDK version, the
network isolation mode and the image version (`RUNNER_VERSION`), or `503` if isolation is broken.

## How it works

1. Each request gets its own temporary directory under `WORK_DIR`; it is deleted when the request ends.
2. The sources are compiled **in-process** with `javax.tools` (`--release 25`, annotation processing off), so there is
   no JVM start-up for compiling.
3. The main class runs in a **separate JVM** with `-Xmx128m`, one CPU, serial GC, an empty environment, the run
   directory as working and temp directory, and a hard timeout. stdout/stderr are capped at 64 KB each.
4. At most `MAX_CONCURRENT` runs execute at the same time; further requests wait up to `QUEUE_WAIT_MS`.

## Security model

The runner executes untrusted code. The Java process boundary alone is **not** a sandbox – isolation comes from the
environment around it, which must be kept:

- **Only approved members** (production): with `SUPABASE_URL` set, `/run` needs `Authorization: Bearer <token>` –
  the learner's Supabase access token, which the site sends automatically. The runner asks Supabase
  (`POST /rest/v1/rpc/has_access` with that token) whether the account is approved and caches a "yes" for 5 minutes
  per token (`Access.java`). No or invalid token → 401, not approved → 403, Supabase unreachable → 503 (fails
  closed). `RUNNER_API_TOKEN` is a second, static key for the pipeline. Without `SUPABASE_URL` and
  `RUNNER_API_TOKEN` everyone may run code – fine on your machine and in CI, never on a public host.
- **No internet access** for learner code. With Docker Compose the runner sits on an `internal` network and only the
  Caddy proxy (forwarding `/run` and `/health`) is published. On Render (`NETWORK_ISOLATION=unshare`) each learner
  JVM runs in its own empty network namespace; the runner refuses to run code if that doesn't work, and the deploy
  workflow's smoke test fails if a program can open an outbound connection. Learner programs can't escape the
  namespace: processes they start inherit it.
- Docker Compose: read-only root file system, `/tmp` as a size-limited tmpfs, all Linux capabilities dropped,
  `no-new-privileges`, non-root user, limits for processes (`pids_limit`), memory and CPU.
- Per-run limits (timeout, heap, output size) and a per-IP rate limit (`RATE_LIMIT_PER_MINUTE`).

Known limits: runs of different learners share the same container and user, so a malicious program could in theory
see files of a run that executes at the same moment, or use up the container's resources until its timeout. With
only approved members allowed to run code this is acceptable for a training platform; consider one container per run
(e.g. gVisor/Firecracker) if the threat model requires more.

## Configuration (environment variables)

| Variable | Default | Meaning |
|---|---|---|
| `PORT` | `8080` | HTTP port inside the container |
| `WORK_DIR` | `$TMPDIR/java-academy-runs` | where run directories are created |
| `JAVA_RELEASE` | JDK feature version | `--release` for the compiler |
| `MAX_CONCURRENT` | CPU count | parallel runs |
| `QUEUE_WAIT_MS` | `10000` | how long a request waits for a free slot |
| `COMPILE_TIMEOUT_MS` | `15000` | compile time limit |
| `RUN_TIMEOUT_MS` | `10000` | run time limit |
| `RUN_MEMORY_MB` | `128` | heap of each program |
| `MAX_OUTPUT_BYTES` | `65536` | stdout/stderr limit each |
| `MAX_REQUEST_BYTES` | `524288` | request size limit |
| `MAX_FILES` | `40` | files per request |
| `RATE_LIMIT_PER_MINUTE` | `60` | runs per client IP per minute (0 = off) |
| `TRUST_PROXY` | `false` | use `X-Forwarded-For` for the client IP (set when behind a proxy) |
| `PROXY_HOPS` | `1` | number of trusted proxies; the client IP is taken that many entries from the right of `X-Forwarded-For` |
| `NETWORK_ISOLATION` | `none` | `none`: the environment blocks the network (Docker `internal` network); `unshare`: each run gets its own empty network namespace, runs are refused if that fails |
| `RUNNER_VERSION` | `dev` | shown by `/health`; set at image build time (`--build-arg`) |
| `RUNNER_HEAP` | `384m` | heap of the runner JVM itself (the in-process compiler), set in the Dockerfile's `CMD` |
| `ALLOWED_ORIGINS` | – | comma-separated origins for CORS, only needed for cross-origin calls |
| `SUPABASE_URL` | – | Supabase project URL: when set, only approved members may run code (see Security model) |
| `SUPABASE_KEY` | – | the project's publishable key, required with `SUPABASE_URL` |
| `RUNNER_API_TOKEN` | – | static bearer token that may always run code (pipeline smoke test, `verify-examples` against a protected runner) |

## Possible extensions

- **JUnit** for the testing chapter: add the JUnit Platform Console Standalone jar to the image and a request field
  that puts it on the compile and run classpath.
- **Faster runs**: keep a pool of pre-started JVMs, or use an AppCDS archive of common classes.
