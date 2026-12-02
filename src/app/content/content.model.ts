/** The two course levels. Folder names in content/ (without number prefix) must match. */
export const LEVELS = ['basics', 'intermediate'] as const;
export type LevelSlug = (typeof LEVELS)[number];

export const isLevel = (value: unknown): value is LevelSlug => LEVELS.includes(value as LevelSlug);

export interface LessonSummary {
  /** "<level>/<chapter>/<lesson>" – also the URL path of the lesson. */
  id: string;
  level: LevelSlug;
  /** Chapter slug (unique within its level). */
  chapter: string;
  slug: string;
  title: string;
  minutes: number;
  /** Reading time of the quick-course summary. */
  summaryMinutes: number;
}

export interface Chapter {
  /** "<level>/<chapter>" – unique across the course. */
  id: string;
  level: LevelSlug;
  slug: string;
  title: string;
  description: string;
  lessons: LessonSummary[];
}

export interface Level {
  slug: LevelSlug;
  title: string;
  description: string;
  chapters: Chapter[];
}

/** One level in the public course overview (content-public/overview.json) – sizes only, no lesson titles. */
export interface LevelOverview {
  slug: LevelSlug;
  title: string;
  description: string;
  chapters: number;
  lessons: number;
  /** Summed reading time of the lessons (full text / summaries). */
  minutes: number;
  summaryMinutes: number;
}

export interface CourseOverview {
  levels: LevelOverview[];
}

export type LessonSegment ={ type: 'html'; html: string } | { type: 'tryit'; example: string };

export interface QuizQuestion {
  /** Question and options: HTML-escaped text with `code` spans, rendered at build time. */
  question: string;
  options: string[];
  /** Index into `options`. */
  answer: number;
  /** Inline HTML rendered from Markdown at build time. */
  explanation?: string;
}

/** One question of the placement test: a quiz question that stands for the whole chapter. */
export interface PlacementQuestion {
  /** Chapter id ("<level>/<chapter>"). */
  chapter: string;
  /** Lesson id the question comes from. */
  lesson: string;
  question: QuizQuestion;
}

export interface TocEntry {
  /** Anchor id of the h2 heading. */
  id: string;
  text: string;
}

export interface ExerciseCheck {
  /** Matches the id in the exercise's checks/Checks.java. */
  id: string;
  /** Inline HTML rendered from Markdown at build time. */
  label: string;
}

export interface Exercise {
  /** Id of the exercise project in examples/. */
  example: string;
  title: string;
  /** HTML rendered from Markdown at build time. */
  task: string;
  checks: ExerciseCheck[];
}

export interface Lesson {
  id: string;
  title: string;
  minutes: number;
  toc: TocEntry[];
  segments: LessonSegment[];
  /** Short version for the quick course: HTML rendered from Markdown at build time. */
  summary: string;
  /** Reading time of the summary. */
  summaryMinutes: number;
  quiz: QuizQuestion[];
  exercise?: Exercise;
}

export interface SourceFile {
  /** Relative path, e.g. "Main.java" or "shop/Cart.java". */
  path: string;
  content: string;
}

export interface SolutionFile {
  path: string;
  /** Highlighted HTML rendered at build time. */
  html: string;
}

/** A runnable Java example or exercise from examples/<id>/. */
export interface Example {
  id: string;
  /** Files the learner sees and edits. */
  files: SourceFile[];
  /** File whose class is started by "Run". */
  mainFile: string;
  /** File shown first in the editor. */
  openFile: string;
  /** Default input for System.in / IO.readln(). */
  stdin?: string;
  /** Only for exercises: hidden check files (kit + checks), started with CHECK_MAIN_CLASS. */
  checkFiles?: SourceFile[];
  /** Only for exercises. */
  solution?: SolutionFile[];
}

/** Main class of the check kit (examples/_check-kit) that runs an exercise's checks. */
export const CHECK_MAIN_CLASS = 'CheckRunner';

/** Prefix of the stdout lines in which the check kit reports one result as JSON. */
export const CHECK_MARKER = '@@CHECK ';

/** A key term on the glossary page (content/glossary.yaml). */
export interface GlossaryEntry {
  /** Anchor on the glossary page. */
  id: string;
  term: string;
  /** Short explanation. Text in `backticks` is shown as code. */
  text: string;
  /** Lesson ids that explain the term in depth. */
  lessons: string[];
}

/**
 * Everything scripts/build-content.mjs produces, by key (content-build/<key>.json, or a row in the Supabase table
 * "content"). Lessons and examples are loaded one by one: "lessons/<lesson id>", "examples/<example id>".
 */
export interface CourseContent {
  curriculum: Level[];
  search: SearchDoc[];
  placement: PlacementQuestion[];
  quizzes: Record<string, QuizQuestion[]>;
  summaries: Record<string, string>;
  glossary: GlossaryEntry[];
}

/** One searchable lesson section, generated at build time. */
export interface SearchDoc {
  /** "<lesson id>#<anchor>" – unique. */
  id: string;
  lesson: string;
  lessonTitle: string;
  /** "<level title> · <chapter title>" */
  chapter: string;
  /** h2 id to jump to; empty for the lesson intro. */
  anchor: string;
  heading: string;
  text: string;
  exercise?: true;
}
