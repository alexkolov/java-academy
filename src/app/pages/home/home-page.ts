import { Component, computed, effect, inject } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { RouterLink } from '@angular/router';
import { ContentService } from '../../content/content.service';
import { ProgressService } from '../../core/progress.service';
import { ReadingMode, ReadingModeService } from '../../core/reading-mode.service';
import { SITE } from '../../core/site';
import { UI_TEXT } from '../../core/ui-text';
import { ProgressBar } from '../../shared/progress-bar';
import { ProgressManager } from './progress-manager';

const sum = (values: number[]) => values.reduce((a, b) => a + b, 0);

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

  /** Both levels with their progress and the lesson to start or continue with. */
  protected readonly levels = computed(() =>
    this.content.levels().map((level) => {
      const lessons = level.chapters.flatMap((c) => c.lessons);
      const done = this.progress.completed();
      return {
        ...level,
        lessonCount: lessons.length,
        percent: this.progress.percent(lessons.map((l) => l.id)),
        minutes: sum(lessons.map((l) => l.minutes)),
        summaryMinutes: sum(lessons.map((l) => l.summaryMinutes)),
        started: lessons.some((l) => done.has(l.id)),
        next: lessons.find((l) => !done.has(l.id)) ?? lessons[0],
      };
    }),
  );

  /** Where the primary button leads: the last visited lesson, or the very first one. */
  protected readonly startLesson = computed(() => {
    const lessons = this.content.allLessons();
    const last = this.progress.progress().lastLesson;
    return lessons.find((l) => l.id === last) ?? lessons[0];
  });
  /** The two ways through the course; the choice is the reading mode of every lesson. */
  protected readonly modes = computed(() => {
    const lessons = this.content.allLessons();
    const text = this.text;
    const option = (mode: ReadingMode, title: string, description: string, minutes: number) => ({ mode, title, description, minutes });
    return [
      option('short', text.courseShort, text.courseShortText, sum(lessons.map((l) => l.summaryMinutes))),
      option('full', text.courseFull, text.courseFullText, sum(lessons.map((l) => l.minutes))),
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
      ...(SITE.cloud.url ? [{ path: 'account', title: text.account, description: text.toolAccountText }] : []),
      { path: 'certificate', title: text.certificate, description: text.toolCertificateText },
    ];
  });
  protected readonly lessonCount = computed(() => this.content.allLessons().length);
  protected readonly chapterCount = computed(() => this.content.chapters().length);
  protected readonly hasStarted = computed(() => !!this.progress.progress().lastLesson);
  /** Due review questions; 0 until the stored progress is loaded (the prerendered page knows none). */
  protected readonly reviewDue = computed(() => (this.progress.loaded() ? this.progress.dueReviews().length : 0));

  constructor() {
    effect(() => this.title.setTitle(this.text.appName));
  }
}
