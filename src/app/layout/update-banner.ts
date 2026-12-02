import { DOCUMENT } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { SwUpdate } from '@angular/service-worker';
import { UI_TEXT } from '@app/core/ui-text';

/**
 * The service worker keeps the course readable offline. After a deploy it loads the new version in
 * the background – this banner offers to switch to it (the open page keeps running the old one).
 */
@Component({
  selector: 'app-update-banner',
  templateUrl: './update-banner.html',
  styleUrl: './update-banner.scss',
})
export class UpdateBanner {
  private readonly document = inject(DOCUMENT);
  protected readonly text = UI_TEXT;
  protected readonly ready = signal(false);

  constructor() {
    const updates = inject(SwUpdate);
    if (!updates.isEnabled) return;
    updates.versionUpdates.pipe(takeUntilDestroyed()).subscribe((event) => {
      if (event.type === 'VERSION_READY') this.ready.set(true);
    });
    // The cached version can no longer be served (e.g. its files are gone) – only a reload helps.
    updates.unrecoverable.pipe(takeUntilDestroyed()).subscribe(() => this.reload());
  }

  protected reload(): void {
    this.document.location.reload();
  }
}
