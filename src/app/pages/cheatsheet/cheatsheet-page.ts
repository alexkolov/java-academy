import { DOCUMENT } from '@angular/common';
import { Component, computed, effect, inject, resource } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { RouterLink } from '@angular/router';
import { ContentService } from '../../content/content.service';
import { UI_TEXT } from '../../core/ui-text';
import { SafeHtmlPipe } from '../../shared/safe-html.pipe';

/** All lesson summaries on one page, grouped by chapter – to look things up or print. */
@Component({
  selector: 'app-cheatsheet-page',
  imports: [RouterLink, SafeHtmlPipe],
  templateUrl: './cheatsheet-page.html',
  styleUrl: './cheatsheet-page.scss',
  host: { '(click)': 'onClick($event)' },
})
export default class CheatsheetPage {
  private readonly content = inject(ContentService);
  private readonly title = inject(Title);
  private readonly document = inject(DOCUMENT);

  protected readonly text = UI_TEXT;
  /** All chapters of both levels, with an anchor and a label like "Basics · 1. Getting Started". */
  protected readonly chapters = computed(() =>
    this.content.levels().flatMap((level) =>
      level.chapters.map((chapter, i) => ({ ...chapter, anchor: `${level.slug}-${chapter.slug}`, label: `${level.title} · ${i + 1}. ${chapter.title}` })),
    ),
  );
  protected readonly summaries = resource({
    loader: () => import('../../content/generated/summaries').then((m) => m.default as Record<string, string>),
  });

  constructor() {
    effect(() => this.title.setTitle(`${this.text.cheatsheet} – ${this.text.appName}`));
  }

  protected print(): void {
    this.document.defaultView?.print();
  }

  /** Copy buttons live inside the rendered summaries, so they are handled by delegation. */
  protected onClick(event: MouseEvent): void {
    const button = (event.target as HTMLElement).closest<HTMLButtonElement>('[data-copy]');
    const code = button?.parentElement?.querySelector('pre')?.textContent;
    if (!button || code == null) return;
    void navigator.clipboard?.writeText(code).then(() => {
      button.textContent = this.text.copied;
      setTimeout(() => (button.textContent = this.text.copy), 1500);
    });
  }
}
