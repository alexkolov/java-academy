import {
  afterNextRender,
  Component,
  DestroyRef,
  effect,
  ElementRef,
  inject,
  input,
  output,
  untracked,
} from '@angular/core';
import type { EditorView } from '@codemirror/view';

/**
 * CodeMirror 6 editor for one Java file. The library is loaded on first use, so lesson pages
 * stay light until someone opens a playground.
 */
@Component({
  selector: 'app-java-editor',
  template: '',
  styles: `
    :host {
      display: block;
      min-height: 12rem;
      border-bottom: 1px solid var(--border);
      background: var(--code-bg);
    }
  `,
})
export class JavaEditor {
  private readonly host = inject<ElementRef<HTMLElement>>(ElementRef);

  /** Content of the file; setting a new value (other file, reset) replaces the document. */
  readonly doc = input.required<string>();
  /** Accessible name of the editor, e.g. the file name. */
  readonly label = input.required<string>();
  /** Id of an element that describes keyboard use (Tab, Esc, Ctrl+Enter). */
  readonly describedBy = input<string>();
  readonly readOnly = input(false);
  readonly docChange = output<string>();
  /** Ctrl+Enter / ⌘+Enter. */
  readonly runRequested = output<void>();

  private view?: EditorView;
  /** Last text known to the component, to tell outside changes from typing. */
  private current = '';

  constructor() {
    afterNextRender(() => void this.createView());
    effect(() => {
      const doc = this.doc();
      if (this.view && doc !== this.current) {
        this.current = doc;
        this.view.dispatch({ changes: { from: 0, to: this.view.state.doc.length, insert: doc } });
      }
    });
    inject(DestroyRef).onDestroy(() => this.view?.destroy());
  }

  private async createView(): Promise<void> {
    const { createEditor } = await import('./java-editor-setup');
    this.current = untracked(this.doc);
    this.view = createEditor({
      parent: this.host.nativeElement,
      doc: this.current,
      label: untracked(this.label),
      describedBy: untracked(this.describedBy),
      readOnly: untracked(this.readOnly),
      onChange: (text) => {
        this.current = text;
        this.docChange.emit(text);
      },
      onRun: () => this.runRequested.emit(),
    });
  }

  /** Moves the cursor to a 1-based line (and column) and focuses the editor – used by compiler messages. */
  goTo(line: number, column = 1): void {
    const view = this.view;
    if (!view) return;
    const info = view.state.doc.line(Math.min(Math.max(1, line), view.state.doc.lines));
    const pos = Math.min(info.from + Math.max(0, column - 1), info.to);
    view.dispatch({ selection: { anchor: pos }, scrollIntoView: true });
    view.focus();
  }
}
