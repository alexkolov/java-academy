import {
  Component,
  computed,
  DestroyRef,
  effect,
  inject,
  input,
  linkedSignal,
  signal,
  untracked,
} from '@angular/core';
import { ProgressService } from '@app/core/progress.service';
import { UI_TEXT } from '@app/core/ui-text';

/** How long to wait after the last keystroke before saving. */
const SAVE_DELAY = 600;

/** Personal notes on a lesson, saved automatically into the progress. */
@Component({
  selector: 'app-lesson-notes',
  templateUrl: './lesson-notes.html',
  styleUrl: './lesson-notes.scss',
})
export class LessonNotes {
  protected readonly progress = inject(ProgressService);

  readonly lessonId = input.required<string>();

  protected readonly text = UI_TEXT;
  private readonly stored = computed(() => this.progress.progress().notes[this.lessonId()] ?? '');
  /** What is in the field; follows the stored note when the lesson changes or the progress loads. */
  protected readonly draft = linkedSignal(() => this.stored());
  protected readonly saved = signal(false);

  private timer: ReturnType<typeof setTimeout> | undefined;
  /** Unsaved text and the lesson it belongs to – the input may already point to the next lesson. */
  private unsaved: { lessonId: string; value: string } | undefined;

  constructor() {
    // A new lesson starts without the "Saved" hint; text still unsaved from the last one is saved by the timer.
    effect(() => {
      this.lessonId();
      untracked(() => this.saved.set(false));
    });
    inject(DestroyRef).onDestroy(() => this.save());
  }

  protected edit(value: string): void {
    this.unsaved = { lessonId: this.lessonId(), value };
    this.draft.set(value);
    this.saved.set(false);
    clearTimeout(this.timer);
    this.timer = setTimeout(() => this.save(), SAVE_DELAY);
  }

  protected save(): void {
    clearTimeout(this.timer);
    if (!this.unsaved) return;
    const { lessonId, value } = this.unsaved;
    this.unsaved = undefined;
    this.progress.setNote(lessonId, value);
    if (lessonId === this.lessonId()) this.saved.set(true);
  }
}
