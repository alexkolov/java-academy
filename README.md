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

The site is static (`dist/java-academy/browser`) and can be served by any web server or static host
(a `netlify.toml` is included). Two things to set up:

1. **Code runner** – deploy `runner/` (see [runner/README.md](runner/README.md)) and route `/api/runner/*` on the
   site's domain to it (reverse proxy, or the commented redirect in `netlify.toml`). Alternatively set an absolute
   `SITE.runner.url` in `src/app/core/site.ts` and allow the site's origin in the runner (`ALLOWED_ORIGINS`).
2. **Site facts** in `src/app/core/site.ts` – public URL, repository URL (enables "Report a mistake" links) and the
   operator details for the imprint and privacy policy. Review `src/app/pages/legal/privacy-page.html` before
   publishing.

Search engines are blocked by `noindex` (meta tag in `src/index.html`, `X-Robots-Tag` in `netlify.toml`).

---

## Training resources

### Level 1 - Basics

- [Video: Git Crash Course](https://youtu.be/yatvk0IqX84?si=5wWnP27C129zKQLK)
