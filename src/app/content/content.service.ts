import { DOCUMENT } from '@angular/common';
import { computed, effect, inject, Service, signal, untracked } from '@angular/core';
import { CloudService, ContentLocked } from '@app/core/cloud.service';
import { CONTENT_SOURCE } from './content-source';
import { Chapter, CourseContent, CourseOverview, Example, Lesson, LessonSummary, Level, LevelSlug } from './content.model';

export interface LessonNeighbours {
  previous?: LessonSummary;
  next?: LessonSummary;
}

/**
 * The course content. It is never part of the app bundle: it is loaded at runtime from the source chosen in
 * content-source.ts – for approved members only in production. Pages behind `courseGuard` can rely on the outline
 * (levels, chapters, lessons) being loaded.
 */
@Service()
export class ContentService {
  private readonly cloud = inject(CloudService);
  private readonly document = inject(DOCUMENT);
  private readonly curriculum = signal<Level[]>([]);
  private outline?: Promise<boolean>;
  private readonly cache = new Map<string, Promise<unknown>>();

  /** True once the course is open for this visitor (the outline is loaded). */
  readonly available = computed(() => this.curriculum().length > 0);
  /** Message of the last failed attempt to load the course (e.g. offline) – not set when access is missing. */
  readonly loadError = signal('');

  constructor() {
    // Signing out, or an account losing its approval, closes the course again.
    if (CONTENT_SOURCE === 'members') {
      effect(() => {
        if (this.cloud.access() !== 'approved') untracked(() => this.close());
      });
    }
  }

  /** Loads the course outline if this visitor may see the course. Resolves to false if not. */
  open(): Promise<boolean> {
    this.outline ??= this.get('curriculum').then(
      (levels) => {
        this.curriculum.set(levels);
        this.loadError.set('');
        return true;
      },
      (error: unknown) => {
        this.outline = undefined;
        if (!(error instanceof ContentLocked)) this.loadError.set(error instanceof Error ? error.message : String(error));
        return false;
      },
    );
    return this.outline;
  }

  levels(): Level[] {
    return this.curriculum();
  }

  level(slug: LevelSlug): Level | undefined {
    return this.curriculum().find((l) => l.slug === slug);
  }

  /** Chapters of one level, or of the whole course in order. */
  chapters(level?: LevelSlug): Chapter[] {
    return this.curriculum()
      .filter((l) => !level || l.slug === level)
      .flatMap((l) => l.chapters);
  }

  chapter(id: string): Chapter | undefined {
    return this.chapters().find((c) => c.id === id);
  }

  /** Lessons of one level, or of the whole course in order. */
  allLessons(level?: LevelSlug): LessonSummary[] {
    return this.chapters(level).flatMap((c) => c.lessons);
  }

  async loadLesson(id: string): Promise<Lesson | undefined> {
    if (!(await this.open()) || !this.allLessons().some((l) => l.id === id)) return undefined;
    return this.load<Lesson>(`lessons/${id}`);
  }

  async loadExample(id: string): Promise<Example | undefined> {
    return this.load<Example>(`examples/${id}`);
  }

  /** One of the course-wide entries, e.g. the search index or all quizzes. */
  get<K extends keyof CourseContent>(key: K): Promise<CourseContent[K]> {
    return this.load<CourseContent[K]>(key).then((value) => {
      if (value === undefined) throw new Error(`Course content "${key}" is missing.`);
      return value;
    });
  }

  /**
   * The public overview for the landing page (levels and their sizes, see build-content.mjs). Served next to the app
   * for everyone – unlike the course itself. Browser only.
   */
  async loadOverview(): Promise<CourseOverview> {
    const response = await fetch(new URL('overview.json', this.document.baseURI));
    if (!response.ok) throw new Error(`Loading the course overview failed (${response.status}).`);
    return (await response.json()) as CourseOverview;
  }

  /** Previous and next lesson within the same level. */
  neighbours(id: string): LessonNeighbours {
    const level = id.split('/')[0] as LevelSlug;
    const lessons = this.allLessons(level);
    const index = lessons.findIndex((l) => l.id === id);
    return index < 0 ? {} : { previous: lessons[index - 1], next: lessons[index + 1] };
  }

  private load<T>(key: string): Promise<T | undefined> {
    let entry = this.cache.get(key);
    if (!entry) {
      entry = this.fetch(key);
      this.cache.set(key, entry);
      entry.catch(() => this.cache.delete(key));
    }
    return entry as Promise<T | undefined>;
  }

  private async fetch(key: string): Promise<unknown> {
    if (CONTENT_SOURCE === 'members') return (await this.cloud.loadContent(key)) ?? undefined;
    const response = await fetch(new URL(`content/${key}.json`, this.document.baseURI));
    if (response.status === 404) return undefined;
    if (!response.ok) throw new Error(`Loading the course failed (${response.status}).`);
    return response.json();
  }

  private close(): void {
    this.curriculum.set([]);
    this.outline = undefined;
    this.cache.clear();
  }
}
