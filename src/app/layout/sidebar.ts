import { Component, computed, inject, linkedSignal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterLink, RouterLinkActive } from '@angular/router';
import { filter, map } from 'rxjs';
import { isLevel, LevelSlug } from '../content/content.model';
import { ContentService } from '../content/content.service';
import { CloudService } from '../core/cloud.service';
import { ProgressService } from '../core/progress.service';
import { UI_TEXT } from '../core/ui-text';
import { ProgressBar } from '../shared/progress-bar';

@Component({
  selector: 'app-sidebar',
  imports: [RouterLink, RouterLinkActive, ProgressBar],
  template: `
    <nav [attr.aria-label]="text.courseNav">
      <div class="level-switch" role="group" [attr.aria-label]="text.levelNav">
        @for (level of levels(); track level.slug) {
          <button type="button" [attr.aria-pressed]="level.slug === selected()" (click)="selected.set(level.slug)">
            {{ level.title }}
          </button>
        }
      </div>
      <div class="overall">
        <span class="label">{{ text.levelProgress(selectedLevel()?.title ?? '') }}</span>
        <app-progress-bar [value]="overall()" [label]="text.levelProgress(selectedLevel()?.title ?? '')" />
      </div>

      <section>
        <h2>{{ text.learningTools }}</h2>
        <ul>
          @for (tool of tools(); track tool.path) {
            <li>
              <a [routerLink]="['/', tool.path]" routerLinkActive="active" ariaCurrentWhenActive="page">
                <span class="tool-icon" aria-hidden="true">{{ tool.icon }}</span>
                {{ tool.title }}
                @if (tool.badge) {
                  <span class="badge">{{ tool.badge }}</span>
                }
              </a>
            </li>
          }
        </ul>
      </section>

      @for (chapter of chapters(); track chapter.slug; let i = $index) {
        <section>
          <h2>
            <span class="number">{{ i + 1 }}</span>
            {{ chapter.title }}
          </h2>
          <ul>
            @for (lesson of chapter.lessons; track lesson.id) {
              <li>
                <a
                  [routerLink]="'/' + lesson.id"
                  routerLinkActive="active"
                  ariaCurrentWhenActive="page"
                >
                  <span class="check" [class.done]="progress.completed().has(lesson.id)" aria-hidden="true">✓</span>
                  {{ lesson.title }}
                  @if (progress.completed().has(lesson.id)) {
                    <span class="visually-hidden">({{ text.markedDone }})</span>
                  }
                </a>
              </li>
            }
          </ul>
        </section>
      }
    </nav>
  `,
  styles: `
    :host {
      display: block;
      padding: 1.25rem 0.75rem 2rem;
    }
    .level-switch {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 0.25rem;
      margin: 0 0.5rem 1rem;
      padding: 0.2rem;
      border: 1px solid var(--border-strong);
      border-radius: 0.5rem;
      button {
        padding: 0.4rem 0.5rem;
        border: 0;
        border-radius: 0.35rem;
        background: none;
        color: var(--text-muted);
        font: inherit;
        font-size: 0.85rem;
        font-weight: 600;
        cursor: pointer;
        &:hover {
          background: var(--surface-hover);
        }
        &[aria-pressed='true'] {
          background: var(--accent);
          color: var(--on-accent);
        }
      }
    }
    .overall {
      padding: 0 0.5rem 1rem;
      margin-bottom: 0.5rem;
      border-bottom: 1px solid var(--border);
    }
    .label {
      display: block;
      margin-bottom: 0.4rem;
      font-size: 0.8rem;
      font-weight: 600;
      color: var(--text-muted);
    }
    h2 {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      margin: 1.25rem 0.5rem 0.4rem;
      font-size: 0.8rem;
      text-transform: uppercase;
      letter-spacing: 0.04em;
      color: var(--text-muted);
    }
    .number {
      display: inline-grid;
      place-items: center;
      width: 1.3rem;
      height: 1.3rem;
      border-radius: 50%;
      background: var(--surface-hover);
      font-size: 0.7rem;
    }
    ul {
      list-style: none;
      margin: 0;
      padding: 0;
    }
    a {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      padding: 0.45rem 0.5rem;
      border-radius: 0.4rem;
      color: var(--text);
      font-size: 0.92rem;
      text-decoration: none;
      &:hover {
        background: var(--surface-hover);
      }
      &.active {
        background: var(--accent-soft);
        color: var(--accent-text);
        font-weight: 600;
      }
    }
    .tool-icon {
      flex: none;
      width: 1.1rem;
      text-align: center;
      color: var(--text-muted);
    }
    .badge {
      margin-left: auto;
      padding: 0 0.45rem;
      border-radius: 1rem;
      background: var(--accent);
      color: var(--on-accent);
      font-size: 0.75rem;
      font-weight: 700;
    }
    .check {
      flex: none;
      display: inline-grid;
      place-items: center;
      width: 1.1rem;
      height: 1.1rem;
      border: 1.5px solid var(--border-strong);
      border-radius: 50%;
      font-size: 0.65rem;
      color: transparent;
      &.done {
        border-color: var(--success);
        background: var(--success);
        color: #fff;
      }
    }
  `,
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
