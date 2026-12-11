# Java Academy – instructions for Claude

Interactive e-learning platform for **Java 25**, English only, two levels: **Basics** and **Intermediate**.
The platform is an Angular 22 app forked from the sibling project `../angular-academy` (same stack and features);
only the content, the code runner and a few platform parts differ. Learners run real Java code through a
small server-side runner (`runner/`).

**Goal and focus:** the academy prepares IT consultants to develop software for **insurance companies and banks in
Germany**. The framework focus is **Spring / Spring Boot**: Basics switches to it after the Java fundamentals and Maven
(chapter `spring-framework`), Intermediate deepens it step by step. Prefer the most widely used stack (Maven,
Spring Boot, Spring Data JPA/Hibernate, Flyway, Docker/Kubernetes), use insurance/banking examples where they help, and
use `BigDecimal` for money. Details: "Goal and focus" in docs/CURRICULUM.md.

Curriculum outline: [docs/CURRICULUM.md](docs/CURRICULUM.md) · Developer README: [README.md](README.md) ·
Runner: [runner/README.md](runner/README.md)

## Repository map

```
content/<NN-level>/_level.md                   level title + description (levels: 01-basics, 02-intermediate)
content/<NN-level>/<NN-chapter>/_chapter.md    chapter title, description, placement question
content/<NN-level>/<NN-chapter>/<NN-lesson>.md lesson: Markdown + frontmatter
content/glossary.yaml                          key terms for /glossary with links to lessons
examples/<id>/                                 runnable Java example or exercise (see below)
examples/_check-kit/                           CheckKit.java + CheckRunner.java, added to every exercise run
materials/                                     raw source material from the user (git-ignored) – input for lessons
runner/                                        Java 25 code runner service (Docker), no dependencies
supabase/migrations/                           database schema: accounts, members/approval, course content (docs/cloud-setup.md)
scripts/build-content.mjs                      content/ + examples/ → content-build/*.json (validates!, git-ignored) + content-public/overview.json
scripts/screenshots.mjs                        README screenshots → docs/screenshots/ (open build + runner)
scripts/upload-content.mjs                     content-build/ → Supabase table "content" (CI deploy job)
scripts/verify-examples.mjs                    runs every example/exercise against the runner
src/app/content/                               data model, ContentService, content-source.ts, course.guard.ts
src/app/core/                                  progress, runner client, search, theme, ui-text.ts, site.ts
src/app/layout/                                shell, header, sidebar (level switch), search dialog
src/app/pages/                                 home, level, lesson (playground, exercise, quiz), tools, legal
```

URLs: `/` home · `/basics`, `/intermediate` level pages · `/<level>/<chapter>/<lesson>` lessons ·
`/placement`, `/review`, `/cheatsheet`, `/glossary`, `/notes`, `/certificate?level=…`, `/account`, `/admin`,
`/privacy`. A lesson id is its URL path without the leading slash, e.g. `basics/getting-started/first-program`.

## Commands

```bash
npm start                 # dev server :4200, open course from content-build/ (runs `npm run content` first); /api/runner → :8090
npm run runner            # start the Java runner (Docker) on :8090 – needed for Run/Check
npm run content           # regenerate content after editing content/ or examples/
npm run verify:examples   # all examples compile/run, exercises: starter fails, solution passes (runner must run)
npm test                  # Vitest unit tests
npm run lint              # ESLint (typescript-eslint + angular-eslint incl. template a11y); lint:fix to auto-fix
npm run build             # production build, closed course without content → dist/java-academy/browser (deployed to Pages)
npm run build:open        # same app, course as files → dist/java-academy-open/browser (for e2e)
npm run e2e               # Playwright + axe: platform.spec.ts on the open build, members.spec.ts on the production build
npm run e2e:prod          # same tests against the live site: members.spec as visitor, platform.spec as the e2e account
                          # (create it on /admin → "E2E test user"; E2E_EMAIL/E2E_PASSWORD in the git-ignored .env)
npx ngc -p tsconfig.app.json --noEmit   # type-check app incl. templates without the Angular CLI
```

The Angular CLI needs Node ≥ 24.15 (or ≥ 22.22.3). On older Node, `ng build/serve/test` refuse to start –
use the `ngc` type-check above and tell the user to update Node.

## Writing content

Before writing lessons, read the outline in `docs/CURRICULUM.md` and any source material in `materials/`.
Material from the user takes precedence over the outline; keep the outline file in sync when the structure changes.

### Lesson file

```markdown
---
title: Your First Program
minutes: 7                       # reading time of the full text
summary: |-                      # REQUIRED – the quick-course version: 4–7 bullet points + optional short code block
  - …
quiz:                            # 2–4 questions; texts support `inline code` only (no bold)
  - question: Which …?
    options: [A, B, '`code`']
    answer: 1                    # index into options
    explanation: Optional, may use **Markdown**.
exercise:                        # optional, see "Exercises"
  example: ex-greeting
  title: Say hello
  task: |
    Markdown task description …
  checks:
    first-line: Label for check id "first-line" (Markdown)
---

# Your First Program

Intro paragraph …

## Section heading            ← every h2 becomes a table-of-contents entry and a search anchor

::tryit{hello-world}          ← embeds the runnable example examples/hello-world
```

Rules (the build fails on most violations):
- Folder/file names give URL and order: `01-basics/02-variables-and-types/03-type-conversion.md` →
  `/basics/variables-and-types/type-conversion`. Never rename published slugs casually – progress is keyed by lesson id.
- Every chapter needs `placement: { lesson: <lesson slug>, question: <index> }` in `_chapter.md`; pick a question
  that tests the core of the chapter.
- Callouts: `> [!NOTE]`, `> [!TIP]`, `> [!WARNING]`. Code fences: `java`, `bash`, `xml`, `kotlin`, `groovy`,
  `json`, `yaml`, `properties`, `sql`, `diff`, `dockerfile`, `html`, `text`.
- Tables need text in every header cell (axe). Quote YAML values that start with `` ` ``, `[`, `{` or contain ` #` / `: `.
- One lesson ≈ 5–10 minutes. Explain with small, complete, runnable examples; prefer `::tryit` over static code
  when the learner benefits from changing the code.
- Java style in all code: Java 25 (current LTS), 4-space indentation, modern idioms. Basics chapters start with
  compact source files (`void main()`, `IO.println`, `IO.readln`); classic `public static void main(String[] args)`
  is introduced in the classes chapter. Don't use preview features (`--enable-preview` is not available).
- Tone: second person ("you"), plain English, short sentences, no filler. Explain *why*, not just *how*.
- When a lesson introduces a term from `content/glossary.yaml`, add the lesson id to that entry's `lessons`
  (and add new key terms). The content build fails on unknown lesson ids.
- `src/app/core/search.service.spec.ts` uses the seed lessons – update it if those lessons change.

### Examples (`examples/<id>/`)

- Only `.java` files; the folder path is the package (`shop/Cart.java` → `package shop;`). Default package for
  beginner examples.
- `meta.json` (optional): `{ "main": "Main.java", "openFile": "Shape.java", "stdin": "Ada\n" }`. `main` is the file
  whose class is started (default `Main.java`), `stdin` pre-fills the program input.
- Keep examples small (one idea), deterministic and fast (no sleeps > 1 s). Output must not depend on time or randomness
  unless that is the point.
- The runner has no network and only a temporary working directory; file I/O examples should write to and read from
  temp files they create (`Files.createTempFile`) or use in-memory data.

### Exercises (`examples/ex-<name>/`)

```
examples/ex-<name>/
  meta.json               { "exercise": true }
  Main.java …             starter code with TODO comments (what the learner sees)
  checks/Checks.java      hidden checks
  solution/Main.java …    solution (shown on request; files replace starter files of the same name)
```

```java
final class Checks {
    static void define(CheckKit t) {
        t.check("prints-greeting", () -> t.expectOutput("Hello, Java!", t.runMain()));
        t.check("greet", () -> t.expectEquals("Hello, Ada!", t.call("greet", "Ada"), "greet(\"Ada\")"));
        t.check("reads-input", () -> t.expectContains(t.runMain("Ada\n"), "Ada", "Output"));
        t.check("slow-ok", 5000, () -> { /* custom time limit in ms */ });
    }
}
```

CheckKit API (`examples/_check-kit/CheckKit.java`): `runMain()`, `runMain(stdin)`, `runMain(className, stdin)`,
`captureOutput(stdin, body)`, `call(method, args…)` (on class `Main`, works for compact source files),
`callOn(className, method, args…)`, `findClass(name)`, `expect`, `expectEquals`, `expectContains`, `expectOutput`
(line by line, trailing spaces ignored), `lines(output)`, `fail`. Failure messages are shown to learners – write
them as helpful hints. Classes of the learner may also be used directly in `Checks.java` (compile errors then fail
all checks with the compiler message, which is fine).

- Check ids in `Checks.java` (`t.check("id", …)`) and the `checks:` labels in the lesson must match exactly.
- **Always run `npm run verify:examples` after adding or changing examples** – starter must fail ≥ 1 check,
  solution must pass all.
- Prefer checks on return values (`call`) over exact output where possible; they give clearer feedback.
- Input in checks: `IO.readln` caches its reader on first use, so `runMain(stdin)` / `captureOutput(stdin, …)` may not
  reach it. For input exercises, let the learner's method take its input as a parameter (e.g. `Supplier<String>` with
  `() -> IO.readln("Age: ")` in `main`) and pass simulated lines in the check (see `examples/ex-errors-read-age`).

## The code runner

`runner/` is a dependency-free Java 25 HTTP service (`RunnerServer`, `Sandbox`, `Config`, `Json`).
`POST /run {files:[{path,content}], mainFile|mainClass, stdin}` → `{compile:{ok,diagnostics,durationMs}, run:{stdout,stderr,exitCode,timedOut,truncated,durationMs}|null}`.
It compiles in-process with `javax.tools` (`--release 25`, `-proc:none`) and runs each program in its own JVM
(`-Xmx128m`, 10 s timeout, output capped). Isolation comes from the container (`runner/docker-compose.yml`): internal
network without internet, read-only root FS, tmpfs, no capabilities, pids/memory/CPU limits, behind a Caddy proxy.
Production: Render free web service (0.1 CPU, 512 MB, `render.yaml`), deployed by `.github/workflows/runner.yml`.
Render can't block egress, so `NETWORK_ISOLATION=unshare` runs each learner JVM in an empty network namespace and the
runner fails closed if that's impossible – never weaken this; `scripts/smoke-runner.mjs --expect-no-network` checks it.
The frontend calls it through `RunnerService` (`src/app/core/runner.service.ts`) at `SITE.runner.url`.
Changing the request/response format means changing `runner/src`, `runner.service.ts` and `verify-examples.mjs` together.

## Closed course and accounts (Supabase)

The deployed site is a **closed course**: only the start page (as a landing page for visitors without access, built from
`content-public/overview.json` – level titles and sizes, no lesson titles; `ContentService.loadOverview`), the account
page (sign-in, "waiting for approval"), `/admin` and the privacy policy are public. After signing in, the account page
leads on to `?next=` or the start page. New accounts are `pending` until an admin approves them on `/admin` (table `members`,
function `set_member_status`, `has_access()` decides). Admins create invitation links on `/admin`
(`member_invitations`, `create_member_invitation`/`redeem_member_invitation`): signing up through one with the invited
address approves the account at once. The site sends no emails ("Confirm email" off, no SMTP), so email/password
sign-up is only offered with an invitation link and there is no password reset. Details: [docs/cloud-setup.md](docs/cloud-setup.md).
- **Course content must never be bundled into the app.** Pages load it at runtime through `ContentService`
  (`levels()`, `loadLesson`, `loadExample`, `get('search' | 'quizzes' | …)`), never by importing `content-build/`.
  `CONTENT_SOURCE` (`src/app/content/content-source.ts`) is `members` in production (Supabase table `content`,
  approved accounts only) and `files` in `npm start` / `build:open` (angular.json `fileReplacements` + assets).
  `e2e/members.spec.ts` fails if lesson text shows up in the production build.
- Course routes sit behind `courseGuard` (`app.routes.ts`) and render on the client only; only `account`, `admin`,
  `privacy` are prerendered (`app.routes.server.ts`). Unauthorized visitors go to `/account?next=…`.
- The code runner only runs code for approved members (`SUPABASE_URL` in `render.yaml`, `runner/src/Access.java`);
  `RunnerService` sends the access token.
- Code: `CloudService` (`src/app/core/cloud.service.ts`, `access`, `members()`), `progress-merge.ts`, `pages/account`,
  `pages/admin` (`admin-members.ts`). Only approved accounts sync progress (RLS on `progress`).
- Schema changes: add a new `supabase/migrations/<YYYYMMDDHHMMSS>_<name>.sql` (never edit an applied one); the deploy
  job in `ci.yml` applies it, then uploads the course (secret `SUPABASE_DB_URL` = session pooler URL – the direct
  connection is IPv6-only and fails on GitHub runners). Every table needs RLS plus explicit `grant`s (new tables are
  not exposed to the Data API automatically).
- The repository is public, so `content/` and `examples/` (incl. solutions) are readable on GitHub – the protection
  covers the published site, not the repo.
- The publishable key in `site.ts` is public by design; never put the secret/service-role key, OAuth client secrets or
  the database URL into the repo.
- `keep_alive()` + `.github/workflows/supabase-keepalive.yml` keep the free project from pausing – don't remove them.
- GitHub login needs an **OAuth App** (client id `Ov23…`), not a GitHub App (`Iv23…`).

## Platform code (Angular)

Same conventions as the Angular Academy:

- Standalone components (don't set `standalone: true`), OnPush is the default (don't set it), signals for state,
  `computed()` for derived state, `linkedSignal()` for resettable derived state, `input()`/`output()`/`model()`,
  `inject()` instead of constructor injection, `@Service()` for singletons, native control flow (`@if`, `@for`),
  `class`/`style` bindings instead of `ngClass`/`ngStyle`, host bindings in the `host` object.
- Templates and styles always live in their own files (`templateUrl: './<component>.html'`,
  `styleUrl: './<component>.scss'`), never inline `template:`/`styles:` – easier to read. (Only trivial one-liners like
  `<router-outlet />` or an empty template stay inline.)
- Imports across folders use the path alias `@app/…` (= `src/app/…`, `tsconfig.json` `paths`), e.g.
  `import { Lesson } from '@app/content/content.model'`; only same-folder imports stay relative (`./…`).
- All UI text lives in `src/app/core/ui-text.ts` (`UI_TEXT`, English). Site/deployment facts live in
  `src/app/core/site.ts` (`SITE`): name, storage prefix, runner URL, Supabase. The site is private, so there is no imprint.
- Every page must pass axe (WCAG 2 A/AA + best practices) in light and dark mode; colors come from CSS custom
  properties in `src/styles.scss` (keep ≥ 4.5:1 contrast; editor syntax colors are `--syntax-*`).
- Hosting: GitHub Pages under the subfolder `/java-academy/` (`--base-href`). Never hard-code root-relative URLs
  (`/foo`, `location.origin`) – use `routerLink`, relative paths or `document.baseURI`. No server-side redirects,
  headers or proxies are available; the runner is called by absolute URL in production (`SITE.runner.url`).
- Prerendering: `app.routes.server.ts` prerenders only pages without course content; everything else is
  `RenderMode.Client` (`scripts/finish-build.mjs` writes index.html/404.html). Code that touches
  `window`, `localStorage` or `fetch` must only run in the browser (`afterNextRender`, click handlers, `BrowserStorage`).
- Progress (`ProgressService`, localStorage key `<prefix>.progress`) is keyed by lesson id; certificates are per level
  (`certificates.basics`, `certificates.intermediate`). Exercise code drafts: `<prefix>.code.<example id>`.
- If anything new stores data or contacts a server, update the privacy page (`src/app/pages/legal/privacy-page.html`).
- Platform features shared with `../angular-academy` can be ported from there; keep that project unchanged.

## Housekeeping

- Text files use LF line endings (the Windows checkout converts via `core.autocrlf`).
- `content-build/` is generated and git-ignored – never edit it.
- Commit or push only when the user asks.
