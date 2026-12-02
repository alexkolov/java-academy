import { DOCUMENT } from '@angular/common';
import { afterNextRender, Component, DestroyRef, effect, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TocEntry } from '@app/content/content.model';
import { UI_TEXT } from '@app/core/ui-text';

/** "On this page" navigation that highlights the section currently in view. */
@Component({
  selector: 'app-toc',
  imports: [RouterLink],
  templateUrl: './toc.html',
  styleUrl: './toc.scss',
})
export class Toc {
  private readonly document = inject(DOCUMENT);

  readonly entries = input.required<TocEntry[]>();

  protected readonly text = UI_TEXT;
  protected readonly active = signal<string | null>(null);
  private observer?: IntersectionObserver;

  constructor() {
    afterNextRender(() => {
      // A heading counts as current once it passes the upper third of the viewport.
      this.observer = new IntersectionObserver(
        (records) => {
          const visible = records.filter((r) => r.isIntersecting).map((r) => r.target.id);
          if (visible.length) this.active.set(visible[0]);
        },
        { rootMargin: '0px 0px -66% 0px' },
      );
      this.observe();
    });
    // Re-observe when the lesson (and thus the headings) changes.
    effect(() => {
      this.entries();
      this.active.set(null);
      queueMicrotask(() => this.observe());
    });
    inject(DestroyRef).onDestroy(() => this.observer?.disconnect());
  }

  private observe(): void {
    if (!this.observer) return;
    this.observer.disconnect();
    for (const entry of this.entries()) {
      const heading = this.document.getElementById(entry.id);
      if (heading) this.observer.observe(heading);
    }
  }
}
