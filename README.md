# Java Academy

Interactive e-learning platform for Java 25: short lessons, code you edit and run right in the browser, quizzes
with instant feedback and exercises that check themselves. Two levels – **Basics** and **Intermediate** – in English.

The platform is the same Angular app as the sibling project *Angular Academy*. Java code runs on a small
self-hosted **code runner** (a real JDK 25 in a locked-down container), see [runner/README.md](runner/README.md).

Curriculum outline: [docs/CURRICULUM.md](docs/CURRICULUM.md) · Optional accounts: [docs/cloud-setup.md](docs/cloud-setup.md)

## Development

Requirements: Node.js ≥ 24.15 (or ≥ 22.22.3) and Docker (for the code runner).

```bash
npm install
npm run runner            # Java code runner on http://localhost:8090 (Docker, keep it running)
npm start                 # dev server on http://localhost:4200 – /api/runner is proxied to the runner
npm test                  # unit tests (Vitest)
npm run lint              # ESLint for TypeScript, templates and scripts (npm run lint:fix fixes what it can)
npm run build             # static build with prerendered pages → dist/java-academy/browser
npm run e2e               # platform tests (Playwright + axe) against the build – run npm run build first
npm run verify:examples   # every example compiles and runs, every exercise is solvable (needs the runner)
```

`npm start`, `npm test` and `npm run build` regenerate the content first (`npm run content`). While the dev server
is running, run `npm run content` again after changing `content/` or `examples/`.

## Project structure

```
content/<NN-level>/_level.md                    level title and description (01-basics, 02-intermediate)
content/<NN-level>/<NN-chapter>/_chapter.md     chapter title, description, placement-test question
content/<NN-level>/<NN-chapter>/<NN-lesson>.md  lesson: Markdown + frontmatter (title, minutes, summary, quiz, exercise)
examples/<id>/                                  runnable Java example or exercise
examples/_check-kit/                            test harness that runs exercise checks
runner/                                         Java code runner (Java 25, Docker)
scripts/build-content.mjs                       Markdown + examples → TypeScript modules in src/app/content/generated/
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
`deploy` job in `.github/workflows/ci.yml` – after every push to `master` whose tests and example checks pass.

- **One-time setup:** repository *Settings → Pages → Build and deployment → Source: GitHub Actions*.
- **Subfolder:** the site lives under `/<repo>/`, so the job builds with `--base-href /java-academy/`. With a custom
  domain, add it under *Settings → Pages*, set the repository variable `BASE_HREF` to `/` and update `SITE.url`.
- **Not-found pages:** the job copies `index.csr.html` to `404.html`; Pages serves it for unknown paths and the app
  shows its own not-found page.
- **Try a subfolder build locally:** `npm run build -- --base-href /java-academy/` (in Git Bash prefix
  `MSYS_NO_PATHCONV=1`), copy `dist/java-academy/browser` into a folder `java-academy/` and serve its parent.

The **code runner** is a separate service (Pages can only host static files). It runs on Render and is deployed by
`.github/workflows/runner.yml` – one-time setup in [runner/README.md](runner/README.md#deploy-to-render). Its URL goes
into `SITE.runner.url` in `src/app/core/site.ts`. Pages cannot proxy, so the site calls the runner cross-origin – the site's origin
(`https://alexkolov.github.io`) must be in the runner's `ALLOWED_ORIGINS` (already set in `docker-compose.yml`).
In development, `npm start` keeps using the `/api/runner` proxy.

**Accounts** (Google/GitHub/email login, progress in the cloud, admin dashboard) use a free Supabase project – setup,
login providers and how syncing works in [docs/cloud-setup.md](docs/cloud-setup.md). Database changes are migrations in
`supabase/migrations/`, applied by `.github/workflows/supabase.yml`; `.github/workflows/supabase-keepalive.yml` calls
the database once a day so Supabase doesn't pause the project.

| Workflow | Runs on | Needs (*Settings → Secrets and variables → Actions*) |
|---|---|---|
| `ci.yml` – lint, tests, examples, e2e, deploy to Pages | every push / PR | – (Pages source: GitHub Actions; optional variable `BASE_HREF`) |
| `runner.yml` – build, test, push and deploy the runner | changes in `runner/` | secret `RENDER_DEPLOY_HOOK_URL`, variable `RUNNER_URL` |
| `supabase.yml` – apply database migrations | changes in `supabase/` | secret `SUPABASE_DB_URL` (session pooler) |
| `supabase-keepalive.yml` – keep the Supabase project awake | daily 04:17 UTC | – (reads `SITE.cloud` from `site.ts`) |

Before publishing, fill in the operator details for the imprint and privacy policy in `src/app/core/site.ts` and
review `src/app/pages/legal/privacy-page.html`. Search engines are blocked by the `noindex` meta tag in
`src/index.html` (GitHub Pages cannot send custom headers).

---

## Training resources

### Level 1 - Basics

- [Video: Git Crash Course](https://youtu.be/yatvk0IqX84?si=5wWnP27C129zKQLK)
