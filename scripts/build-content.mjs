// Reads content/ and examples/, validates them and writes the course as JSON files to content-build/:
//   curriculum.json, lessons/<lesson id>.json, examples/<id>.json, search.json, placement.json, quizzes.json,
//   summaries.json, glossary.json (from content/glossary.yaml)
// The app loads them at runtime, never from its bundle: from Supabase for approved members (production build,
// uploaded by scripts/upload-content.mjs) or as plain files next to the app (`npm start`, the "open" build).
//
// content/<NN-level>/_level.md                 level title + description
// content/<NN-level>/<NN-chapter>/_chapter.md  chapter title, description, placement question
// content/<NN-level>/<NN-chapter>/<NN-lesson>.md
// examples/<id>/                               runnable Java example or exercise (see CLAUDE.md)
import { mkdir, readdir, readFile, rm, writeFile } from 'node:fs/promises';
import { existsSync } from 'node:fs';
import { dirname, join, relative } from 'node:path';
import { fileURLToPath } from 'node:url';
import matter from 'gray-matter';
import { Marked } from 'marked';
import { createHighlighter } from 'shiki';

const ROOT = fileURLToPath(new URL('..', import.meta.url));
const CONTENT_DIR = join(ROOT, 'content');
const EXAMPLES_DIR = join(ROOT, 'examples');
const OUT_DIR = join(ROOT, 'content-build');
const PUBLIC_DIR = join(ROOT, 'content-public');
/** Must match LEVELS in src/app/content/content.model.ts. */
const LEVELS = ['basics', 'intermediate'];
const THEMES = { light: 'github-light-default', dark: 'github-dark-default' };

const highlighter = await createHighlighter({
  themes: Object.values(THEMES),
  langs: ['java', 'bash', 'json', 'xml', 'kotlin', 'groovy', 'properties', 'yaml', 'sql', 'diff', 'dockerfile', 'html'],
});

const LANG_ALIASES = { sh: 'bash', shell: 'bash', console: 'bash', pom: 'xml', kts: 'kotlin', gradle: 'groovy', yml: 'yaml', docker: 'dockerfile' };

/** h2 headings of the lesson currently being rendered – reset per lesson, used for the table of contents. */
let headings = [];

const slugify = (text) =>
  text
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-|-$/g, '');

const escapeHtml = (s) =>
  s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');

const highlight = (code, lang) => {
  const shikiLang = LANG_ALIASES[lang] ?? lang;
  return highlighter.getLoadedLanguages().includes(shikiLang)
    ? highlighter.codeToHtml(code, { lang: shikiLang, themes: THEMES, defaultColor: false })
    : // tabindex like Shiki's own output: long lines scroll, and keyboard users must be able to scroll them (axe).
      `<pre class="shiki" tabindex="0"><code>${escapeHtml(code)}</code></pre>`;
};

const marked = new Marked({
  renderer: {
    heading({ tokens, depth }) {
      const html = this.parser.parseInline(tokens);
      if (depth !== 2 && depth !== 3) return `<h${depth}>${html}</h${depth}>\n`;
      const text = html.replace(/<[^>]+>/g, '').replace(/&amp;/g, '&').replace(/&lt;/g, '<').replace(/&gt;/g, '>').replace(/&quot;/g, '"').replace(/&#39;/g, "'");
      let id = slugify(text) || 'section';
      for (let n = 2; headings.some((h) => h.id === id); n++) id = `${slugify(text)}-${n}`;
      headings.push({ id, text, depth });
      return `<h${depth} id="${id}">${html}</h${depth}>\n`;
    },
    code({ text, lang }) {
      const requested = (lang ?? '').trim().split(/\s+/)[0] || 'text';
      return `<div class="code-block"><button type="button" class="copy-button" data-copy>Copy</button>${highlight(text, requested)}</div>`;
    },
  },
});

/** Strips the numeric ordering prefix: "01-introduction" -> "introduction". */
const slugOf = (name) => name.replace(/^\d+-/, '').replace(/\.md$/, '');

/**
 * Quiz questions and options often contain markup like "List<String>" that must stay text,
 * so only `backticks` become <code> – everything else is escaped.
 */
const inlineCode = (s) => escapeHtml(s).replace(/`([^`]+)`/g, '<code>$1</code>');

/** GitHub-style alerts: "> [!TIP]" blockquotes become callout boxes. */
function renderCallouts(html) {
  return html.replace(
    /<blockquote>\s*<p>\[!(NOTE|TIP|WARNING)\]\s*/g,
    (_, kind) => `<blockquote class="callout callout-${kind.toLowerCase()}"><p>`,
  );
}

const renderMarkdown = (markdown) => renderCallouts(marked.parse(markdown));

/**
 * Splits the markdown body at "::tryit{example-id}" lines so the app can render
 * the interactive Java playground in between the static HTML segments.
 */
function renderSegments(markdown, examples, file) {
  const segments = [];
  const parts = markdown.split(/^::tryit\{([\w-]+)\}\s*$/m);
  parts.forEach((part, i) => {
    if (i % 2 === 1) {
      if (!examples.has(part)) throw new Error(`${file}: unknown example "${part}"`);
      segments.push({ type: 'tryit', example: part });
    } else if (part.trim()) {
      segments.push({ type: 'html', html: renderMarkdown(part) });
    }
  });
  return segments;
}

async function sortedDirs(dir) {
  const entries = await readdir(dir, { withFileTypes: true });
  return entries.filter((e) => e.isDirectory() && !e.name.startsWith('_')).map((e) => e.name).sort();
}

/** All files below dir as [{ path, content }], sorted by path. `skip` lists top-level folders to leave out. */
async function readFiles(dir, skip = [], base = dir) {
  const files = [];
  for (const entry of await readdir(dir, { withFileTypes: true })) {
    const path = join(dir, entry.name);
    if (entry.isDirectory()) {
      if (dir === base && skip.includes(entry.name)) continue;
      files.push(...(await readFiles(path, skip, base)));
    } else if (entry.isFile() && entry.name !== 'meta.json') {
      files.push({ path: relative(base, path).replace(/\\/g, '/'), content: (await readFile(path, 'utf8')).replace(/\r\n/g, '\n') });
    }
  }
  return files.sort((a, b) => a.path.localeCompare(b.path));
}

const JAVA_PATH = /^([A-Za-z_]\w*\/)*[A-Za-z_]\w*\.java$/;

/** Highlighted solution files of an exercise, rendered at build time. */
async function renderSolution(dir) {
  if (!existsSync(dir)) return [];
  return (await readFiles(dir)).map(({ path, content }) => ({ path, html: highlight(content, path.endsWith('.java') ? 'java' : 'text') }));
}

async function buildExamples() {
  const kitDir = join(EXAMPLES_DIR, '_check-kit');
  const kitFiles = existsSync(kitDir) ? await readFiles(kitDir) : [];
  const ids = await sortedDirs(EXAMPLES_DIR);
  /** exercise id → check ids declared in its checks/Checks.java */
  const exercises = new Map();
  for (const id of ids) {
    const dir = join(EXAMPLES_DIR, id);
    const where = `examples/${id}`;
    const meta = existsSync(join(dir, 'meta.json')) ? JSON.parse(await readFile(join(dir, 'meta.json'), 'utf8')) : {};
    const files = await readFiles(dir, ['checks', 'solution']);
    const mainFile = meta.main ?? 'Main.java';
    for (const f of files) {
      if (!JAVA_PATH.test(f.path)) throw new Error(`${where}: "${f.path}" – examples may only contain .java files (path = package).`);
    }
    if (!files.some((f) => f.path === mainFile)) throw new Error(`${where}: main file "${mainFile}" not found (set "main" in meta.json).`);
    const example = { id, files, mainFile, openFile: meta.openFile ?? mainFile, ...(meta.stdin ? { stdin: meta.stdin } : {}) };
    if (meta.exercise) {
      if (!kitFiles.length) throw new Error('examples/_check-kit is missing.');
      const checks = existsSync(join(dir, 'checks')) ? await readFiles(join(dir, 'checks')) : [];
      const checksJava = checks.find((f) => f.path === 'Checks.java');
      if (!checksJava) throw new Error(`${where}: exercises need checks/Checks.java`);
      const checkIds = [...checksJava.content.matchAll(/\bcheck\(\s*"([\w-]+)"/g)].map((m) => m[1]);
      if (!checkIds.length) throw new Error(`${where}: checks/Checks.java defines no t.check("id", …)`);
      if (new Set(checkIds).size !== checkIds.length) throw new Error(`${where}: duplicate check ids in Checks.java`);
      const clash = [...kitFiles, ...checks].find((k) => files.some((f) => f.path === k.path));
      if (clash) throw new Error(`${where}: "${clash.path}" clashes with a check/kit file name.`);
      exercises.set(id, checkIds);
      example.checkFiles = [...kitFiles, ...checks];
      example.solution = await renderSolution(join(dir, 'solution'));
      if (!example.solution.length) throw new Error(`${where}: exercises need a solution/ folder.`);
    } else if (existsSync(join(dir, 'checks')) || existsSync(join(dir, 'solution'))) {
      throw new Error(`${where}: checks/ or solution/ found, but meta.json lacks "exercise": true`);
    }
    await writeJson(`examples/${id}`, example);
  }
  return { examples: new Set(ids), exercises };
}

async function buildLessons(examples, exercises) {
  const curriculum = [];
  const searchDocs = [];
  const placement = [];
  /** All quiz questions per lesson id, for the review page. */
  const allQuizzes = {};
  /** All summaries per lesson id, for the cheat sheet. */
  const allSummaries = {};
  const levelDirs = await sortedDirs(CONTENT_DIR);
  const levelSlugs = levelDirs.map(slugOf);
  if (levelSlugs.join() !== LEVELS.join()) {
    throw new Error(`content/ must contain exactly the levels ${LEVELS.map((l, i) => `0${i + 1}-${l}`).join(', ')} – found: ${levelDirs.join(', ')}`);
  }
  for (const levelDir of levelDirs) {
    const levelSlug = slugOf(levelDir);
    const levelPath = join(CONTENT_DIR, levelDir);
    const levelMeta = await readMeta(join(levelPath, '_level.md'));
    const level = { slug: levelSlug, title: levelMeta.title, description: levelMeta.description ?? '', chapters: [] };
    for (const chapterDir of await sortedDirs(levelPath)) {
      const chapterSlug = slugOf(chapterDir);
      const chapterId = `${levelSlug}/${chapterSlug}`;
      const chapterPath = join(levelPath, chapterDir);
      const chapterMeta = await readMeta(join(chapterPath, '_chapter.md'));
      const chapter = { id: chapterId, level: levelSlug, slug: chapterSlug, title: chapterMeta.title, description: chapterMeta.description ?? '', lessons: [] };
      const files = (await readdir(chapterPath)).filter((f) => f.endsWith('.md') && !f.startsWith('_')).sort();
      if (!files.length) throw new Error(`${relative(ROOT, chapterPath)}: chapter has no lessons.`);
      const quizzes = new Map();
      for (const file of files) {
        const path = join(chapterPath, file);
        const where = relative(ROOT, path);
        const raw = (await readFile(path, 'utf8')).replace(/\r\n/g, '\n');
        const { data, content } = matter(raw);
        if (!data.title) throw new Error(`${where}: missing "title" in the frontmatter.`);
        assertNoYamlComments(raw, data, where);
        assertQuiz(data.quiz ?? [], where);
        const lessonSlug = slugOf(file);
        const id = `${chapterId}/${lessonSlug}`;
        headings = [];
        const segments = renderSegments(content, examples, where);
        assertRenderable(segments, data, where);
        const lesson = {
          id,
          title: data.title,
          minutes: data.minutes ?? 5,
          toc: headings.filter((h) => h.depth === 2).map(({ id, text }) => ({ id, text })),
          segments,
          ...buildSummary(data.summary, where),
          quiz: (data.quiz ?? []).map((q) => ({
            ...q,
            question: inlineCode(String(q.question)),
            options: q.options.map((o) => inlineCode(String(o))),
            explanation: q.explanation && marked.parseInline(q.explanation),
          })),
          ...(data.exercise ? { exercise: buildExercise(data.exercise, exercises, where) } : {}),
        };
        chapter.lessons.push({ id, level: levelSlug, chapter: chapterSlug, slug: lessonSlug, title: data.title, minutes: lesson.minutes, summaryMinutes: lesson.summaryMinutes });
        await writeJson(`lessons/${id}`, lesson);
        searchDocs.push(...searchDocsFor(lesson, `${level.title} · ${chapter.title}`));
        quizzes.set(lessonSlug, lesson.quiz);
        allQuizzes[id] = lesson.quiz;
        allSummaries[id] = lesson.summary;
      }
      placement.push(placementQuestion(chapterMeta.placement, chapterId, quizzes, relative(ROOT, join(chapterPath, '_chapter.md'))));
      level.chapters.push(chapter);
    }
    curriculum.push(level);
  }
  await writeJson('search', searchDocs);
  await writeJson('placement', placement);
  await writeJson('summaries', allSummaries);
  await writeJson('quizzes', allQuizzes);
  await writeJson('curriculum', curriculum);
  await writePublicOverview(curriculum);
  return Object.keys(allQuizzes);
}

/**
 * content-public/overview.json: what the public landing page shows visitors who aren't signed in – level titles,
 * descriptions and sizes, but no chapter or lesson titles and no lesson text. It is the only course data in the
 * deployed site (angular.json assets); everything else stays in the closed "content" table.
 */
async function writePublicOverview(curriculum) {
  const sum = (lessons, key) => lessons.reduce((total, lesson) => total + lesson[key], 0);
  const levels = curriculum.map((level) => {
    const lessons = level.chapters.flatMap((c) => c.lessons);
    return {
      slug: level.slug,
      title: level.title,
      description: level.description,
      chapters: level.chapters.length,
      lessons: lessons.length,
      minutes: sum(lessons, 'minutes'),
      summaryMinutes: sum(lessons, 'summaryMinutes'),
    };
  });
  await rm(PUBLIC_DIR, { recursive: true, force: true });
  await mkdir(PUBLIC_DIR, { recursive: true });
  await writeFile(join(PUBLIC_DIR, 'overview.json'), JSON.stringify({ levels }));
}

/** content/glossary.yaml: key terms with links to the lessons that explain them – every linked lesson must exist. */
async function buildGlossary(lessonIds) {
  const file = 'content/glossary.yaml';
  const yaml = (await readFile(join(ROOT, file), 'utf8')).replace(/\r\n/g, '\n');
  const entries = matter(`---\nentries:\n${yaml.replace(/^/gm, '  ')}\n---\n`).data.entries ?? [];
  const ids = new Set(lessonIds);
  const seen = new Set();
  const glossary = entries.map((entry) => {
    if (!entry?.id || !entry.term || !entry.text) throw new Error(`${file}: entry ${JSON.stringify(entry?.id)} needs id, term and text.`);
    if (seen.has(entry.id)) throw new Error(`${file}: duplicate id "${entry.id}".`);
    seen.add(entry.id);
    const lessons = entry.lessons ?? [];
    const missing = lessons.filter((id) => !ids.has(id));
    if (missing.length) throw new Error(`${file}: "${entry.id}" links to unknown lessons: ${missing.join(', ')}`);
    return { id: String(entry.id), term: String(entry.term), text: String(entry.text), lessons };
  });
  await writeJson('glossary', glossary);
}

async function readMeta(file) {
  if (!existsSync(file)) throw new Error(`${relative(ROOT, file)} is missing.`);
  const data = matter(await readFile(file, 'utf8')).data;
  if (!data.title) throw new Error(`${relative(ROOT, file)}: missing "title".`);
  return data;
}

/**
 * In unquoted YAML, " #" starts a comment – "Use the # sign" silently becomes "Use the".
 * Fail the build when a parsed value is followed by " #" in the source.
 */
function assertNoYamlComments(raw, data, file) {
  const values = [data.title, ...(data.quiz ?? []).flatMap((q) => [q.question, ...(q.options ?? [])])];
  for (const value of values) {
    if (typeof value === 'string' && raw.includes(`${value} #`)) {
      throw new Error(`${file}: "${value} #…" was cut off by YAML – put the value in quotes.`);
    }
  }
}

function assertQuiz(quiz, file) {
  quiz.forEach((q, i) => {
    const ok = q && q.question != null && Array.isArray(q.options) && q.options.length >= 2 && Number.isInteger(q.answer) && q.answer >= 0 && q.answer < q.options.length;
    if (!ok) throw new Error(`${file}: quiz question ${i + 1} needs "question", at least 2 "options" and a valid "answer" index.`);
  });
}

/** Catches markup that renders badly: empty table header cells (an axe violation) and bold in quiz texts. */
function assertRenderable(segments, data, file) {
  if (/<th[^>]*><\/th>/.test(JSON.stringify(segments))) {
    throw new Error(`${file}: a table has an empty header cell – give the first column a heading.`);
  }
  const quizTexts = (data.quiz ?? []).flatMap((q) => [q.question, ...q.options]);
  const bold = quizTexts.find((text) => String(text).replace(/`[^`]*`/g, '').includes('**'));
  if (bold) throw new Error(`${file}: quiz texts only support inline code, not **bold**: "${bold}"`);
}

const toPlainText = (html) =>
  html
    .replace(/<button[^>]*data-copy[^>]*>.*?<\/button>/g, '')
    // Block ends become spaces; inline tags (e.g. the many <span>s of highlighted code) vanish.
    .replace(/<\/(p|li|h\d|td|th|pre|div|tr|blockquote)>|<br\s*\/?>/g, ' ')
    .replace(/<[^>]+>/g, '')
    .replace(/&lt;/g, '<').replace(/&gt;/g, '>').replace(/&quot;/g, '"').replace(/&#39;/g, "'")
    // Shiki writes some characters as numeric entities, e.g. "&#x3C;" for "<".
    .replace(/&#x([0-9a-f]+);/gi, (_, hex) => String.fromCodePoint(parseInt(hex, 16)))
    .replace(/&#(\d+);/g, (_, dec) => String.fromCodePoint(Number(dec)))
    .replace(/&amp;/g, '&')
    .replace(/\s+/g, ' ')
    .trim();

/**
 * One search document per lesson section (split at h2), plus one for the exercise – so a hit
 * can link straight to the matching heading.
 */
function searchDocsFor(lesson, chapterTitle) {
  const html = lesson.segments.filter((s) => s.type === 'html').map((s) => s.html).join('\n');
  const parts = html.replace(/<h1>.*?<\/h1>/s, '').split(/<h2 id="([^"]+)">(.*?)<\/h2>/s);
  const base = { lesson: lesson.id, lessonTitle: lesson.title, chapter: chapterTitle };
  const docs = [{ ...base, id: `${lesson.id}#`, anchor: '', heading: '', text: toPlainText(parts[0]) }];
  for (let i = 1; i < parts.length; i += 3) {
    docs.push({ ...base, id: `${lesson.id}#${parts[i]}`, anchor: parts[i], heading: toPlainText(parts[i + 1]), text: toPlainText(parts[i + 2] ?? '') });
  }
  if (lesson.exercise) {
    docs.push({
      ...base,
      id: `${lesson.id}#exercise-title`,
      anchor: 'exercise-title',
      heading: lesson.exercise.title,
      text: toPlainText(lesson.exercise.task),
      exercise: true,
    });
  }
  return docs;
}

/** The placement test asks one quiz question per chapter, picked in _chapter.md. */
function placementQuestion(def, chapterId, quizzes, file) {
  const question = def && quizzes.get(def.lesson)?.[def.question];
  if (!question) {
    throw new Error(
      `${file}: every chapter needs "placement: { lesson: <lesson slug>, question: <index> }" pointing to an existing quiz question.`,
    );
  }
  return { chapter: chapterId, lesson: `${chapterId}/${def.lesson}`, question };
}

/**
 * "summary:" frontmatter – the short version of a lesson for the quick course: a few key points
 * and the most important code. Required, so the quick course never has gaps.
 */
function buildSummary(summary, file) {
  if (typeof summary !== 'string' || !summary.trim()) {
    throw new Error(`${file}: every lesson needs a "summary: |-" block for the quick course.`);
  }
  const html = renderMarkdown(summary);
  const words = toPlainText(html).split(' ').length;
  return { summary: html, summaryMinutes: Math.max(1, Math.round(words / 150)) };
}

/** Validates the "exercise:" frontmatter against the exercise project and renders its texts. */
function buildExercise(def, exercises, file) {
  const checkIds = exercises.get(def.example);
  if (!checkIds) throw new Error(`${file}: "${def.example}" is not an exercise (meta.json needs "exercise": true)`);
  const labels = def.checks ?? {};
  const missing = checkIds.filter((id) => !labels[id]);
  const unknown = Object.keys(labels).filter((id) => !checkIds.includes(id));
  if (missing.length || unknown.length) {
    throw new Error(`${file}: exercise checks out of sync – missing labels: [${missing}], unknown: [${unknown}]`);
  }
  return {
    example: def.example,
    title: def.title,
    task: renderMarkdown(def.task ?? ''),
    checks: checkIds.map((id) => ({ id, label: marked.parseInline(labels[id]) })),
  };
}

async function writeJson(key, data) {
  const path = join(OUT_DIR, `${key}.json`);
  await mkdir(dirname(path), { recursive: true });
  await writeFile(path, JSON.stringify(data));
}

await rm(OUT_DIR, { recursive: true, force: true });
await mkdir(OUT_DIR, { recursive: true });
const { examples, exercises } = await buildExamples();
const lessonIds = await buildLessons(examples, exercises);
await buildGlossary(lessonIds);
console.log(`Content built into content-build/: ${lessonIds.length} lessons, ${examples.size} examples (${exercises.size} exercises).`);
