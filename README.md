# Java Academy

[![CI](https://github.com/alexkolov/java-academy/actions/workflows/ci.yml/badge.svg)](https://github.com/alexkolov/java-academy/actions/workflows/ci.yml)
[![Runner](https://github.com/alexkolov/java-academy/actions/workflows/runner.yml/badge.svg)](https://github.com/alexkolov/java-academy/actions/workflows/runner.yml)

**Learn Java the way you'll use it on real projects – right in your browser.**

Java Academy takes you from your very first line of Java to Spring Boot applications with REST APIs, security,
persistence and Docker. Every example runs on a real JDK 25, every exercise checks itself, and the examples come
from the world the course is made for: **IT consultants building software for banks and insurance companies**.

👉 **[alexkolov.github.io/java-academy](https://alexkolov.github.io/java-academy/)**

![The start page: choose the quick or the full course, take the placement test, pick a level](docs/screenshots/home.png)

## Why it's fun to learn here

- **Run real Java in the browser.** Change the code, press *Run* (or Ctrl+Enter) and see the output a second later –
  compiled and executed on a real JDK 25. No installation needed to start.
- **Exercises that check themselves.** Hidden tests check your solution and give hints, not just "wrong". Your code is
  kept while you work on it, and the solution is one click away when you're stuck.
- **Real-world examples.** Policies, premiums, claims, accounts and transfers instead of toy examples. Money is
  `BigDecimal`, and security, transactions and auditability get the weight they have in regulated finance.
- **The stack you'll meet on client projects.** Modern Java 25, IntelliJ IDEA and VS Code, Maven, Spring Boot, Spring MVC,
  REST and OpenAPI, Spring Security, JPA/Hibernate with Flyway, testing, Docker and cloud deployment.
- **Two speeds.** The *quick course* shows the essentials of every lesson in a few bullet points – ideal to refresh
  what you know. The *full course* explains everything step by step. A placement test shows what you can skip.
- **Built to make it stick.** A quiz in every lesson, a review of the questions you got wrong, a cheat sheet, a
  glossary, notes and bookmarks, full-text search – and a certificate for each level.
- **Works everywhere.** Light and dark mode, phones and tablets, keyboard and screen readers (every page is checked
  with axe). Sign in, and your progress follows you to every device.

| Run code in every lesson | Exercises with instant feedback |
|---|---|
| ![A lesson with a runnable example and its output](docs/screenshots/playground.png) | ![An exercise in dark mode: three checks with hints](docs/screenshots/exercise.png) |

| Two levels, step by step | On your phone |
|---|---|
| ![The Basics level page with its chapters, in dark mode](docs/screenshots/level.png) | ![A lesson on a phone](docs/screenshots/mobile.png) |

**Two levels, about 140 lessons:** *Basics* (no prior Java knowledge needed: the Java language from variables to classes, interfaces, annotations and exceptions, IDEs, Maven, HTTP, the Spring
Framework and Spring Boot, MVC, controllers, services, templating, i18n and testing) and *Intermediate* (object-oriented
design, money and currencies, Spring Core in depth, REST APIs, web apps and the Backend for Frontend pattern, logging,
OpenAPI, security, persistence, asynchronous messaging, deployment and environments). The course is
open to approved members: sign in with Google, GitHub or email, and an admin unlocks your account.

---

## For developers

The platform is the same Angular app as the sibling project *Angular Academy*. Java code runs on a small
self-hosted **code runner** (a real JDK 25 in a locked-down container), see [runner/README.md](runner/README.md).

Curriculum outline: [docs/CURRICULUM.md](docs/CURRICULUM.md) · Optional accounts: [docs/cloud-setup.md](docs/cloud-setup.md)

## Development

Requirements: Node.js ≥ 24.15 (or ≥ 22.22.3) and Docker (for the code runner).

```bash
npm install
npm run runner            # Java code runner on http://localhost:8090 (Docker, keep it running)
npm start                 # dev server on http://localhost:4200 – open course from local files, /api/runner proxied
npm test                  # unit tests (Vitest)
npm run lint              # ESLint for TypeScript, templates and scripts (npm run lint:fix fixes what it can)
npm run build             # production build: closed course, no content inside → dist/java-academy/browser
npm run build:open        # same app with the course as plain files (for e2e) → dist/java-academy-open/browser
npm run e2e               # Playwright + axe against both builds – run both builds first
npm run e2e:prod          # the same tests against the live site (e2e account from /admin, credentials in .env)
npm run verify:examples   # every example compiles and runs, every exercise is solvable (needs the runner)
npm run screenshots       # README screenshots → docs/screenshots/ (needs build:open and the runner)
```

`npm start`, `npm test` and the builds regenerate the content first (`npm run content` → `content-build/`). While the
dev server is running, run `npm run content` again after changing `content/` or `examples/` and reload.

The course content is **never bundled into the app**. The production site is a closed course: visitors see a landing page built from the public
`overview.json` (level titles and sizes only, written to `content-public/` by the content build), sign in, an
admin approves them, and only then does the app load the content from Supabase
([docs/cloud-setup.md](docs/cloud-setup.md#members-and-approval)). `npm start` and `build:open` load the same content
from local JSON files instead (`src/app/content/content-source.ts`).

## Project structure

```
content/<NN-level>/_level.md                    level title and description (01-basics, 02-intermediate)
content/<NN-level>/<NN-chapter>/_chapter.md     chapter title, description, placement-test question
content/<NN-level>/<NN-chapter>/<NN-lesson>.md  lesson: Markdown + frontmatter (title, minutes, summary, quiz, exercise)
content/glossary.yaml                           key terms for /glossary, linked to lessons
examples/<id>/                                  runnable Java example or exercise
examples/_check-kit/                            test harness that runs exercise checks
runner/                                         Java code runner (Java 25, Docker)
scripts/build-content.mjs                       content/ + examples/ → validated JSON in content-build/ (git-ignored)
scripts/upload-content.mjs                      content-build/ → Supabase table "content" (deploy job)
supabase/migrations/                            database schema: accounts, members, approval, course content
src/app/                                        the Angular platform
```

## Writing a lesson

```markdown
---
title: Your First Program
minutes: 7
summary: |-
  - 4–7 key points with `code`, optionally followed by a short code block
quiz:
  - question: Which …?
    options: [A, B, C]
    answer: 1              # index of the correct option
    explanation: Optional, may contain `Markdown`.
---

# Your First Program

Text with `code`, tables and code blocks (```java, ```bash …).

> [!TIP]
> Callouts: NOTE, TIP, WARNING

::tryit{hello-world}
```

- Folder and file names define URL and order: `01-basics/01-getting-started/02-first-program.md` →
  `/basics/getting-started/first-program`.
- `::tryit{id}` embeds the editable, runnable example from `examples/<id>/`.
- Every chapter picks one quiz question for the placement test in `_chapter.md`:
  `placement: { lesson: <lesson slug>, question: <index> }`.
- `npm run content` fails on broken content: missing summary, invalid quiz, unknown example, empty table header cells,
  bold text in quiz questions, exercise checks that don't match.

## Examples and exercises

An **example** is a folder of `.java` files (folders = packages). The file started by **Run** is `Main.java` unless
`meta.json` says otherwise: `{ "main": "app/Main.java", "openFile": "app/Shape.java", "stdin": "Ada\n" }`.

An **exercise** adds hidden checks and a solution:

```
examples/ex-<name>/
  meta.json               { "exercise": true }
  Main.java               starter code with TODO comments
  checks/Checks.java      checks, using examples/_check-kit/CheckKit.java
  solution/Main.java      solution, shown on the page on request
```

```java
final class Checks {
    static void define(CheckKit t) {
        t.check("prints-greeting", () -> t.expectOutput("Hello, Java!", t.runMain()));
        t.check("greet", () -> t.expectEquals("Hello, Ada!", t.call("greet", "Ada"), "greet(\"Ada\")"));
    }
}
```

The lesson references it in its frontmatter and labels every check:

```yaml
exercise:
  example: ex-<name>
  title: Say hello
  task: |
    Markdown with the task …
  checks:
    prints-greeting: Prints `Hello, Java!`
    greet: '`greet("Ada")` returns `"Hello, Ada!"`'
```

On **Check**, the learner's files plus `checks/` and `examples/_check-kit/` are compiled together and
`CheckRunner` runs every check; results come back as `@@CHECK {json}` lines and fill the checklist.
**Before committing**, run `npm run verify:examples`: the starter code must fail at least one check and the solution
must pass all of them.

## Deployment

The site is static and is published to **GitHub Pages** at https://alexkolov.github.io/java-academy/ by the
`deploy` job in `.github/workflows/ci.yml` – after every push to `master` whose tests and example checks pass. Before
publishing, the job applies new database migrations and uploads the course to Supabase.

- **One-time setup:** repository *Settings → Pages → Build and deployment → Source: GitHub Actions*.
- **Subfolder:** the site lives under `/<repo>/`, so the job builds with `--base-href /java-academy/`. With a custom
  domain, add it under *Settings → Pages*, set the repository variable `BASE_HREF` to `/` and update `SITE.url`.
- **Client-rendered pages:** only the account, admin and privacy pages are prerendered. `npm run build` copies
  `index.csr.html` to `index.html` and `404.html` (`scripts/finish-build.mjs`); Pages serves `404.html` for every course
  URL and the app's router takes over.
- **Try a subfolder build locally:** `npm run build -- --base-href /java-academy/` (in Git Bash prefix
  `MSYS_NO_PATHCONV=1`), copy `dist/java-academy/browser` into a folder `java-academy/` and serve its parent.

The **code runner** is a separate service (Pages can only host static files). It runs on Render and is deployed by
`.github/workflows/runner.yml` – one-time setup in [runner/README.md](runner/README.md#deploy-to-render). Its URL goes
into `SITE.runner.url` in `src/app/core/site.ts`. Pages cannot proxy, so the site calls the runner cross-origin – the site's origin
(`https://alexkolov.github.io`) must be in the runner's `ALLOWED_ORIGINS` (already set in `docker-compose.yml`).
In development, `npm start` keeps using the `/api/runner` proxy.

**Accounts** (Google/GitHub/email login, admin approval, progress in the cloud, admin dashboard) and the protected
course content use a free Supabase project – setup, login providers, approval and syncing in
[docs/cloud-setup.md](docs/cloud-setup.md). Database changes are migrations in `supabase/migrations/`, applied by the
deploy job; `.github/workflows/supabase-keepalive.yml` calls the database once a day so Supabase doesn't pause the
project.

| Workflow | Runs on | Needs (*Settings → Secrets and variables → Actions*) |
|---|---|---|
| `ci.yml` – lint, tests, examples, e2e; deploy: migrations, course upload, Pages | every push / PR | secret `SUPABASE_DB_URL` (session pooler); Pages source: GitHub Actions; optional variable `BASE_HREF` |
| `runner.yml` – build, test, push and deploy the runner | changes in `runner/` | secrets `RENDER_DEPLOY_HOOK_URL`, `RUNNER_API_TOKEN`; variable `RUNNER_URL` |
| `supabase-keepalive.yml` – keep the Supabase project awake | daily 04:17 UTC | – (reads `SITE.cloud` from `site.ts`) |

The site is private (closed course), so it has no imprint; review `src/app/pages/legal/privacy-page.html` when the
setup changes. Search engines are blocked by the `noindex` meta tag in
`src/index.html` (GitHub Pages cannot send custom headers).

