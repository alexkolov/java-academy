import { DOCUMENT } from '@angular/common';
import { Component, computed, effect, inject, input, linkedSignal } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { RouterLink } from '@angular/router';
import { isLevel, LevelSlug } from '../../content/content.model';
import { ContentService } from '../../content/content.service';
import { ProgressService } from '../../core/progress.service';
import { UI_TEXT } from '../../core/ui-text';
import { ProgressBar } from '../../shared/progress-bar';

/**
 * Certificates of completion, one per level (?level=basics|intermediate), available once every
 * lesson of the level is done. Printable or savable as PDF.
 */
@Component({
  selector: 'app-certificate-page',
  imports: [RouterLink, ProgressBar],
  templateUrl: './certificate-page.html',
  styleUrl: './certificate-page.scss',
})
export default class CertificatePage {
  private readonly content = inject(ContentService);
  protected readonly progress = inject(ProgressService);
  private readonly title = inject(Title);
  private readonly document = inject(DOCUMENT);

  protected readonly text = UI_TEXT;
  protected readonly levels = this.content.levels();

  /** Query parameter ?level=… (bound by the router). */
  readonly level = input<string>();
  protected readonly selected = computed<LevelSlug>(() => {
    const level = this.level();
    return isLevel(level) ? level : 'basics';
  });
  protected readonly levelInfo = computed(() => this.content.level(this.selected()));
  protected readonly lessons = computed(() => this.content.allLessons(this.selected()));
  protected readonly chapterCount = computed(() => this.content.chapters(this.selected()).length);
  protected readonly doneCount = computed(() => this.lessons().filter((l) => this.progress.completed().has(l.id)).length);
  protected readonly percent = computed(() => this.progress.percent(this.lessons().map((l) => l.id)));
  protected readonly complete = computed(() => this.lessons().length > 0 && this.doneCount() === this.lessons().length);
  protected readonly nextLesson = computed(() => this.lessons().find((l) => !this.progress.completed().has(l.id)));

  protected readonly certificate = computed(() => this.progress.progress().certificates[this.selected()]);
  /** Whether the name form is shown: before the certificate exists, or while changing the name. */
  protected readonly editing = linkedSignal(() => !this.certificate());
  /** Name from another level's certificate, suggested for a new one. */
  protected readonly suggestedName = computed(
    () => this.certificate()?.name ?? Object.values(this.progress.progress().certificates)[0]?.name ?? '',
  );
  protected readonly date = computed(() => {
    const date = this.certificate()?.date;
    return date ? new Intl.DateTimeFormat('en', { dateStyle: 'long' }).format(Date.parse(date)) : '';
  });

  constructor() {
    effect(() => this.title.setTitle(`${this.text.certificate} – ${this.text.appName}`));
  }

  protected save(event: SubmitEvent, name: string): void {
    event.preventDefault();
    const trimmed = name.trim();
    if (!trimmed) return;
    this.progress.setCertificateName(this.selected(), trimmed);
    this.editing.set(false);
  }

  protected print(): void {
    this.document.defaultView?.print();
  }
}
