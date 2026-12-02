import { Component, computed, inject, linkedSignal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterLink, RouterLinkActive } from '@angular/router';
import { filter, map } from 'rxjs';
import { isLevel, LevelSlug } from '@app/content/content.model';
import { ContentService } from '@app/content/content.service';
import { CloudService } from '@app/core/cloud.service';
import { ProgressService } from '@app/core/progress.service';
import { UI_TEXT } from '@app/core/ui-text';
import { ProgressBar } from '@app/shared/progress-bar';

@Component({
  selector: 'app-sidebar',
  imports: [RouterLink, RouterLinkActive, ProgressBar],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.scss',
})
export class Sidebar {
  private readonly content = inject(ContentService);
  protected readonly progress = inject(ProgressService);
  private readonly cloud = inject(CloudService);

  protected readonly text = UI_TEXT;
  protected readonly levels = computed(() => this.content.levels());
  private readonly router = inject(Router);
  private readonly url = toSignal(
    this.router.events.pipe(
      filter((e) => e instanceof NavigationEnd),
      map(() => this.router.url),
    ),
    { initialValue: this.router.url },
  );
  /** Level of the page being shown ("/basics/…"), null on pages like the glossary. */
  private readonly urlLevel = computed(() => {
    const segment = this.url().split(/[/?#]/)[1];
    return isLevel(segment) ? segment : null;
  });
  /** Level whose chapters are listed: follows the URL, otherwise keeps the last choice. */
  protected readonly selected = linkedSignal<LevelSlug | null, LevelSlug>({
    source: this.urlLevel,
    computation: (level, previous) => level ?? previous?.value ?? this.lastLessonLevel(),
  });
  protected readonly selectedLevel = computed(() => this.content.level(this.selected()));
  protected readonly chapters = computed(() => this.content.chapters(this.selected()));
  /** Due reviews; 0 until the stored progress is loaded (the prerendered page knows none). */
  private readonly reviewDue = computed(() => (this.progress.loaded() ? this.progress.dueReviews().length : 0));
  protected readonly tools = computed(() => {
    const text = this.text;
    const due = this.reviewDue();
    return [
      { path: 'review', icon: '↻', title: text.review, badge: due ? text.reviewDueBadge(due) : '' },
      { path: 'placement', icon: '?', title: text.placement, badge: '' },
      { path: 'cheatsheet', icon: '≡', title: text.cheatsheet, badge: '' },
      { path: 'glossary', icon: 'A', title: text.glossary, badge: '' },
      { path: 'notes', icon: '✎', title: text.notes, badge: '' },
      { path: 'certificate', icon: '★', title: text.certificate, badge: '' },
      ...(this.cloud.enabled ? [{ path: 'account', icon: '☁', title: text.account, badge: this.cloud.user() ? '✓' : '' }] : []),
      ...(this.cloud.isAdmin()
        ? [{ path: 'admin', icon: '▦', title: 'Admin', badge: this.cloud.pendingMembers() ? text.pendingBadge(this.cloud.pendingMembers()) : '' }]
        : []),
    ];
  });
  protected readonly overall = computed(() =>
    this.progress.percent(this.content.allLessons(this.selected()).map((l) => l.id)),
  );

  private lastLessonLevel(): LevelSlug {
    const level = this.progress.progress().lastLesson?.split('/')[0];
    return isLevel(level) ? level : 'basics';
  }
}
