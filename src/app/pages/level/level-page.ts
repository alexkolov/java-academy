import { Component, computed, effect, inject, input } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { RouterLink } from '@angular/router';
import { LevelSlug } from '../../content/content.model';
import { ContentService } from '../../content/content.service';
import { ProgressService } from '../../core/progress.service';
import { UI_TEXT } from '../../core/ui-text';
import { ProgressBar } from '../../shared/progress-bar';

const sum = (values: number[]) => values.reduce((a, b) => a + b, 0);

/** Overview of one level (/basics, /intermediate): its chapters with progress. */
@Component({
  selector: 'app-level-page',
  imports: [RouterLink, ProgressBar],
  template: `
    @if (info(); as lvl) {
      <section class="hero">
        <p class="kicker">{{ text.level }} {{ index() }}</p>
        <h1>{{ lvl.title }}</h1>
        <p>{{ lvl.description }}</p>
        <p class="meta">
          {{ text.levelMeta(lvl.chapters.length, lessons().length) }} ·
          <span class="full-only">{{ text.duration(minutes().full) }}</span>
          <span class="short-only">{{ text.duration(minutes().short) }}</span>
        </p>
        <div class="level-progress">
          <app-progress-bar [value]="percent()" [label]="text.levelProgress(lvl.title)" />
        </div>
        @if (next(); as lesson) {
          <a class="button" [routerLink]="'/' + lesson.id">
            {{ started() ? text.continueLevel(lvl.title) : text.startLevel(lvl.title) }} →
          </a>
        }
      </section>

      <h2 class="section-title">{{ text.chapters }}</h2>
      <ol class="chapters">
        @for (chapter of chapters(); track chapter.id; let i = $index) {
          <li class="card">
            <span class="number" aria-hidden="true">{{ i + 1 }}</span>
            <div class="body">
              <h3>
                @if (chapter.lessons[0]; as first) {
                  <a [routerLink]="'/' + first.id">{{ chapter.title }}</a>
                } @else {
                  {{ chapter.title }}
                }
              </h3>
              <p>{{ chapter.description }}</p>
              <p class="meta">
                {{ chapter.lessons.length }} {{ text.lessons }} ·
                <span class="full-only">{{ text.duration(chapter.minutes) }}</span>
                <span class="short-only">{{ text.duration(chapter.summaryMinutes) }}</span>
              </p>
              <app-progress-bar [value]="chapter.percent" [label]="text.progress + ': ' + chapter.title" />
            </div>
          </li>
        }
      </ol>
    }
  `,
  styleUrl: '../home/home-page.scss',
  styles: `
    .kicker {
      margin: 0 0 0.25rem;
      font-size: 0.85rem;
      font-weight: 700;
      text-transform: uppercase;
      letter-spacing: 0.05em;
      color: var(--accent-text);
    }
    .hero > p.meta {
      margin-bottom: 0.75rem;
      font-size: 0.9rem;
    }
    .level-progress {
      max-width: 24rem;
      margin-bottom: 1.5rem;
    }
  `,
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
