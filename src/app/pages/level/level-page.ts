import { Component, computed, effect, inject, input } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { RouterLink } from '@angular/router';
import { LevelSlug } from '@app/content/content.model';
import { ContentService } from '@app/content/content.service';
import { ProgressService } from '@app/core/progress.service';
import { UI_TEXT } from '@app/core/ui-text';
import { ProgressBar } from '@app/shared/progress-bar';

const sum = (values: number[]) => values.reduce((a, b) => a + b, 0);

/** Overview of one level (/basics, /intermediate): its chapters with progress. */
@Component({
  selector: 'app-level-page',
  imports: [RouterLink, ProgressBar],
  templateUrl: './level-page.html',
  styleUrls: ['../home/home-page.scss', './level-page.scss'],
})
export default class LevelPage {
  private readonly content = inject(ContentService);
  private readonly progress = inject(ProgressService);
  private readonly title = inject(Title);
  protected readonly text = UI_TEXT;

  readonly level = input.required<LevelSlug>();

  protected readonly info = computed(() => this.content.level(this.level()));
  protected readonly index = computed(() => this.content.levels().findIndex((l) => l.slug === this.level()) + 1);
  protected readonly lessons = computed(() => this.content.allLessons(this.level()));
  protected readonly percent = computed(() => this.progress.percent(this.lessons().map((l) => l.id)));
  protected readonly started = computed(() => this.lessons().some((l) => this.progress.completed().has(l.id)));
  protected readonly next = computed(() => this.lessons().find((l) => !this.progress.completed().has(l.id)) ?? this.lessons()[0]);
  protected readonly minutes = computed(() => ({
    full: sum(this.lessons().map((l) => l.minutes)),
    short: sum(this.lessons().map((l) => l.summaryMinutes)),
  }));
  protected readonly chapters = computed(() =>
    this.content.chapters(this.level()).map((chapter) => ({
      ...chapter,
      percent: this.progress.percent(chapter.lessons.map((l) => l.id)),
      minutes: sum(chapter.lessons.map((l) => l.minutes)),
      summaryMinutes: sum(chapter.lessons.map((l) => l.summaryMinutes)),
    })),
  );

  constructor() {
    effect(() => this.title.setTitle(`${this.info()?.title ?? ''} – ${this.text.appName}`));
  }
}
