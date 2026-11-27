# Java Academy code runner

Compiles and runs learner code on a real JDK (Java 25) for the "Try it yourself" playgrounds and exercise checks.
Plain Java, no dependencies: `RunnerServer` (HTTP), `Sandbox` (compile + run), `Config` (environment), `Json`.

## Run it

```bash
docker compose -f runner/docker-compose.yml up --build      # or: npm run runner
curl http://localhost:8090/health
```

`npm start` proxies `/api/runner/*` to `http://localhost:8090` (see `proxy.conf.json`).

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
`429` rate limit, `503` all slots busy. `GET /health` returns the JDK version.

## How it works

1. Each request gets its own temporary directory under `WORK_DIR`; it is deleted when the request ends.
2. The sources are compiled **in-process** with `javax.tools` (`--release 25`, annotation processing off), so there is
   no JVM start-up for compiling.
3. The main class runs in a **separate JVM** with `-Xmx128m`, one CPU, serial GC, an empty environment, the run
   directory as working and temp directory, and a hard timeout. stdout/stderr are capped at 64 KB each.
4. At most `MAX_CONCURRENT` runs execute at the same time; further requests wait up to `QUEUE_WAIT_MS`.

## Security model

The runner executes untrusted code. The Java process boundary alone is **not** a sandbox – isolation comes from the
container setup in `docker-compose.yml`, which must be kept in production:

- The runner sits on an `internal` Docker network: **no internet access** for learner code. Only the Caddy proxy is
  published, and it forwards only `/run` and `/health`.
- Read-only root file system, `/tmp` as a size-limited tmpfs, all Linux capabilities dropped,
  `no-new-privileges`, non-root user, limits for processes (`pids_limit`), memory and CPU.
- Per-run limits (timeout, heap, output size) and a per-IP rate limit (`RATE_LIMIT_PER_MINUTE`).

Known limits: runs of different learners share the same container and user, so a malicious program could in theory
see files of a run that executes at the same moment, or use up the container's resources until its timeout. For an
internal training platform this is acceptable; for a public deployment put the runner behind authentication or a
gateway with stricter rate limits, and consider one container per run (e.g. gVisor/Firecracker) if the threat model
requires it.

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
| `TRUST_PROXY` | `false` | use `X-Forwarded-For` for the client IP (set when behind the proxy) |
| `ALLOWED_ORIGINS` | – | comma-separated origins for CORS, only needed for cross-origin calls |

## Possible extensions

- **JUnit** for the testing chapter: add the JUnit Platform Console Standalone jar to the image and a request field
  that puts it on the compile and run classpath.
- **Faster runs**: keep a pool of pre-started JVMs, or use an AppCDS archive of common classes.
