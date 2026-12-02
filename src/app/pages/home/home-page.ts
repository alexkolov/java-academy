import { Component, computed, effect, inject, signal, untracked } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { RouterLink } from '@angular/router';
import { LevelOverview } from '@app/content/content.model';
import { ContentService } from '@app/content/content.service';
import { CloudService } from '@app/core/cloud.service';
import { ProgressService } from '@app/core/progress.service';
import { ReadingMode, ReadingModeService } from '@app/core/reading-mode.service';
import { SITE } from '@app/core/site';
import { UI_TEXT } from '@app/core/ui-text';
import { ProgressBar } from '@app/shared/progress-bar';
import { ProgressManager } from './progress-manager';

const sum = (values: number[]) => values.reduce((a, b) => a + b, 0);

/**
 * The start page. For members it is the course overview with their progress. Visitors who may not open the course
 * (not signed in or not approved yet) see the same page as a landing page, built from the public overview
 * (levels and their sizes only); every link leads them on to sign-in via courseGuard.
 */
@Component({
  selector: 'app-home-page',
  imports: [RouterLink, ProgressBar, ProgressManager],
  templateUrl: './home-page.html',
  styleUrl: './home-page.scss',
})
export default class HomePage {
  private readonly content = inject(ContentService);
  private readonly progress = inject(ProgressService);
  private readonly title = inject(Title);
  protected readonly readingMode = inject(ReadingModeService);

  protected readonly text = UI_TEXT;

  /** The course isn't open for this visitor: show the landing page. */
  protected readonly preview = computed(() => !this.content.available());
  private readonly overview = signal<LevelOverview[]>([]);
  /** Signed in, but not approved (yet): the button leads to the account status instead of sign-in. */
  private readonly cloud = inject(CloudService);
  protected readonly signedIn = computed(() => !!this.cloud.user());

  /** Both levels with their sizes, and for members their progress and the lesson to start or continue with. */
  protected readonly levels = computed(() => {
    if (this.preview()) return this.overview().map((level) => ({ ...level, percent: 0 }));
    return this.content.levels().map((level): LevelOverview & { percent: number } => {
      const lessons = level.chapters.flatMap((c) => c.lessons);
      return {
        slug: level.slug,
        title: level.title,
        description: level.description,
        chapters: level.chapters.length,
        lessons: lessons.length,
        minutes: sum(lessons.map((l) => l.minutes)),
        summaryMinutes: sum(lessons.map((l) => l.summaryMinutes)),
        percent: this.progress.percent(lessons.map((l) => l.id)),
      };
    });
  });

  /** Where the primary button leads: the last visited lesson, or the very first one. */
  protected readonly startLesson = computed(() => {
    const lessons = this.content.allLessons();
    const last = this.progress.progress().lastLesson;
    return lessons.find((l) => l.id === last) ?? lessons[0];
  });
  /** The two ways through the course; the choice is the reading mode of every lesson. */
  protected readonly modes = computed(() => {
    const levels = this.levels();
    const text = this.text;
    const option = (mode: ReadingMode, title: string, description: string, minutes: number) => ({ mode, title, description, minutes });
    return [
      option('short', text.courseShort, text.courseShortText, sum(levels.map((l) => l.summaryMinutes))),
      option('full', text.courseFull, text.courseFullText, sum(levels.map((l) => l.minutes))),
    ];
  });
  protected readonly tools = computed(() => {
    const text = this.text;
    return [
      { path: 'placement', title: text.placement, description: text.toolPlacementText },
      { path: 'review', title: text.review, description: text.toolReviewText },
      { path: 'cheatsheet', title: text.cheatsheet, description: text.toolCheatsheetText },
      { path: 'glossary', title: text.glossary, description: text.toolGlossaryText },
      { path: 'notes', title: text.notes, description: text.toolNotesText },
      ...(SITE.cloud.url && !this.preview() ? [{ path: 'account', title: text.account, description: text.toolAccountText }] : []),
      { path: 'certificate', title: text.certificate, description: text.toolCertificateText },
    ];
  });
  protected readonly lessonCount = computed(() => sum(this.levels().map((l) => l.lessons)));
  protected readonly chapterCount = computed(() => sum(this.levels().map((l) => l.chapters)));
  protected readonly hasStarted = computed(() => !!this.progress.progress().lastLesson);
  /** Due review questions; 0 until the stored progress is loaded (the prerendered page knows none). */
  protected readonly reviewDue = computed(() =>
    this.progress.loaded() && !this.preview() ? this.progress.dueReviews().length : 0,
  );

  constructor() {
    effect(() => this.title.setTitle(this.text.appName));
    // Landing page: load the public overview once (also after signing out). Without it, the level cards stay empty.
    effect(() => {
      if (this.preview() && !untracked(this.overview).length) {
        void untracked(() => this.content.loadOverview().then((o) => this.overview.set(o.levels), () => undefined));
      }
    });
  }
}
