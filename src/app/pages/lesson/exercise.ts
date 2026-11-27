import { Component, computed, inject, input, linkedSignal, signal } from '@angular/core';
import { Exercise as ExerciseDef, SolutionFile } from '../../content/content.model';
import { ContentService } from '../../content/content.service';
import { ProgressService } from '../../core/progress.service';
import { CheckResult } from '../../core/runner.service';
import { UI_TEXT } from '../../core/ui-text';
import { SafeHtmlPipe } from '../../shared/safe-html.pipe';
import { Playground } from './playground';

type CheckState = 'pending' | 'passed' | 'failed';

/**
 * An exercise: task, editable starter code and a checklist. "Check" compiles the learner's code
 * together with the hidden checks (examples/<id>/checks + examples/_check-kit) on the runner.
 */
@Component({
  selector: 'app-exercise',
  imports: [SafeHtmlPipe, Playground],
  templateUrl: './exercise.html',
  styleUrl: './exercise.scss',
})
export class Exercise {
  private readonly progress = inject(ProgressService);
  private readonly content = inject(ContentService);

  readonly exercise = input.required<ExerciseDef>();
  readonly lessonId = input.required<string>();

  protected readonly text = UI_TEXT;
  protected readonly solved = computed(() => this.progress.solvedExercises().has(this.lessonId()));

  /** Latest result per check; reset when the exercise changes (navigating between lessons). */
  protected readonly results = linkedSignal<ExerciseDef, Record<string, { passed: boolean; message?: string }>>({
    source: this.exercise,
    computation: () => ({}),
  });
  protected readonly hasResults = computed(() => Object.keys(this.results()).length > 0);
  protected readonly passedCount = computed(() => Object.values(this.results()).filter((r) => r.passed).length);
  protected readonly allPassed = computed(
    () => this.hasResults() && this.passedCount() === this.exercise().checks.length,
  );

  protected readonly solution = signal<SolutionFile[] | null>(null);
  protected readonly showSolution = signal(false);

  protected stateOf(checkId: string): CheckState {
    const result = this.results()[checkId];
    return !result ? 'pending' : result.passed ? 'passed' : 'failed';
  }

  protected messageOf(checkId: string): string | undefined {
    return this.results()[checkId]?.message;
  }

  protected onChecked(results: CheckResult[]): void {
    const known = new Set(this.exercise().checks.map((c) => c.id));
    this.results.set(
      Object.fromEntries(results.filter((r) => known.has(r.id)).map((r) => [r.id, { passed: r.passed, message: r.message }])),
    );
    if (this.allPassed()) this.progress.markExerciseSolved(this.lessonId());
  }

  protected async toggleSolution(): Promise<void> {
    if (!this.solution()) {
      const example = await this.content.loadExample(this.exercise().example);
      this.solution.set(example?.solution ?? []);
    }
    this.showSolution.update((v) => !v);
  }
}
