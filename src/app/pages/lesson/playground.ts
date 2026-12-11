import { Component, computed, inject, input, linkedSignal, output, signal, viewChild } from '@angular/core';
import { CHECK_MAIN_CLASS, Example, SourceFile } from '@app/content/content.model';
import { ContentService } from '@app/content/content.service';
import { BrowserStorage } from '@app/core/browser-storage';
import { CheckResult, CompileDiagnostic, parseCheckOutput, ProgramRun, RunnerError, RunnerService } from '@app/core/runner.service';
import { SITE } from '@app/core/site';
import { UI_TEXT } from '@app/core/ui-text';
import { JavaEditor } from './java-editor';

type State = 'idle' | 'loading' | 'ready' | 'error';

interface Outcome {
  kind: 'run' | 'check';
  diagnostics: CompileDiagnostic[];
  compiled: boolean;
  run: ProgramRun | null;
  /** Output of a check run without the result markers. */
  output?: string;
}

let nextId = 0;

/**
 * "Try it yourself": an editable Java project with Run button and output. Exercises
 * (`checkable`) also get a "Check" button that runs the hidden checks and emits the results;
 * their code is kept in the browser until reset.
 */
@Component({
  selector: 'app-playground',
  imports: [JavaEditor],
  templateUrl: './playground.html',
  styleUrl: './playground.scss',
})
export class Playground {
  private readonly runner = inject(RunnerService);
  private readonly content = inject(ContentService);
  private readonly storage = inject(BrowserStorage);
  protected readonly text = UI_TEXT;
  protected readonly javaVersion = SITE.runner.javaVersion;
  protected readonly uid = `pg-${nextId++}`;

  readonly example = input.required<string>();
  /** Exercise mode: adds "Check" and remembers the learner's code. */
  readonly checkable = input(false);
  /** Overrides for the start button and hint, e.g. for exercises. */
  readonly label = input<string>();
  readonly hint = input<string>();
  /** Results of every "Check" run; compile errors fail all checks with the first error. */
  readonly checked = output<CheckResult[]>();

  // The component is reused when the router switches lessons, so everything tied to the
  // example resets when the `example` input changes.
  protected readonly state = linkedSignal<string, State>({ source: this.example, computation: () => 'idle' });
  protected readonly data = linkedSignal<string, Example | null>({ source: this.example, computation: () => null });
  protected readonly files = linkedSignal<string, SourceFile[]>({ source: this.example, computation: () => [] });
  protected readonly activePath = linkedSignal({ source: this.example, computation: () => '' });
  protected readonly stdin = linkedSignal({ source: this.example, computation: () => '' });
  protected readonly showInput = linkedSignal({ source: this.example, computation: () => false });
  protected readonly busy = signal<'run' | 'check' | null>(null);
  protected readonly outcome = linkedSignal<string, Outcome | null>({ source: this.example, computation: () => null });
  protected readonly error = linkedSignal<string, string | null>({ source: this.example, computation: () => null });

  protected readonly runnerEnabled = this.runner.enabled;
  protected readonly activeFile = computed(() => this.files().find((f) => f.path === this.activePath()));
  protected readonly modified = computed(() => {
    const original = this.data()?.files ?? [];
    return JSON.stringify(original) !== JSON.stringify(this.files());
  });
  protected readonly errors = computed(() => this.outcome()?.diagnostics.filter((d) => d.kind === 'error') ?? []);

  private readonly editor = viewChild(JavaEditor);
  private readonly draftKey = computed(() => `${SITE.storagePrefix}.code.${this.example()}`);

  protected async open(): Promise<void> {
    const id = this.example();
    this.state.set('loading');
    try {
      const example = await this.content.loadExample(id);
      if (id !== this.example()) return; // navigated to another lesson meanwhile
      if (!example) throw new Error(`Unknown example "${id}"`);
      this.data.set(example);
      const draft = this.checkable() ? this.storage.read<SourceFile[]>(this.draftKey()) : undefined;
      this.files.set(isDraftOf(draft, example) ? draft : example.files);
      this.activePath.set(example.openFile);
      this.stdin.set(example.stdin ?? '');
      this.showInput.set(!!example.stdin);
      this.state.set('ready');
    } catch (error) {
      console.error(error);
      if (id === this.example()) this.state.set('error');
    }
  }

  protected edit(path: string, content: string): void {
    this.files.update((files) => files.map((f) => (f.path === path ? { ...f, content } : f)));
    if (this.checkable()) this.storage.write(this.draftKey(), this.files());
  }

  protected reset(): void {
    const example = this.data();
    if (!example) return;
    this.files.set(example.files);
    this.stdin.set(example.stdin ?? '');
    this.outcome.set(null);
    this.error.set(null);
    if (this.checkable()) this.storage.remove(this.draftKey());
  }

  protected async run(): Promise<void> {
    const example = this.data();
    if (!example || this.busy() || !this.runnerEnabled) return;
    await this.execute('run', () => this.runner.run(this.files(), { mainFile: example.mainFile }, this.stdin()));
  }

  protected async check(): Promise<void> {
    const example = this.data();
    if (!example?.checkFiles || this.busy() || !this.runnerEnabled) return;
    await this.execute('check', () => this.runner.run([...this.files(), ...(example.checkFiles ?? [])], { mainClass: CHECK_MAIN_CLASS }));
  }

  private async execute(kind: 'run' | 'check', call: () => ReturnType<RunnerService['run']>): Promise<void> {
    const id = this.example();
    this.busy.set(kind);
    this.error.set(null);
    try {
      const result = await call();
      if (id !== this.example()) return; // result belongs to the previous lesson
      const outcome: Outcome = { kind, diagnostics: result.compile.diagnostics, compiled: result.compile.ok, run: result.run };
      if (kind === 'check') this.reportChecks(result.compile.ok, result.compile.diagnostics, result.run, outcome);
      this.outcome.set(outcome);
    } catch (e) {
      console.error(e);
      if (id !== this.example()) return;
      this.error.set(e instanceof RunnerError ? e.message : this.text.runnerFailed);
    } finally {
      this.busy.set(null);
    }
  }

  private reportChecks(compiled: boolean, diagnostics: CompileDiagnostic[], run: ProgramRun | null, outcome: Outcome): void {
    const ids = this.checkIds();
    if (!compiled || !run) {
      const first = diagnostics.find((d) => d.kind === 'error');
      const message = this.text.notCompiling(first ? `${first.file ?? ''}:${first.line ?? '?'} ${first.message}` : '');
      this.checked.emit(ids.map((id) => ({ id, passed: false, message })));
      return;
    }
    const { results, output } = parseCheckOutput(run.stdout);
    outcome.output = output;
    const fallback = run.timedOut ? this.text.checksTimedOut : this.text.checksCrashed;
    this.checked.emit(ids.map((id) => results.find((r) => r.id === id) ?? { id, passed: false, message: fallback }));
  }

  /** Check ids declared in Checks.java, in order – mirrors the build script. */
  private checkIds(): string[] {
    const checks = this.data()?.checkFiles?.find((f) => f.path === 'Checks.java')?.content ?? '';
    return [...checks.matchAll(/\bcheck\(\s*"([\w-]+)"/g)].map((m) => m[1]);
  }

  /** Clicking a compiler message opens the file and puts the cursor on the line. */
  protected jumpTo(diagnostic: CompileDiagnostic): void {
    if (!diagnostic.file || !this.files().some((f) => f.path === diagnostic.file)) return;
    this.activePath.set(diagnostic.file);
    // Let the editor show the other file first.
    setTimeout(() => this.editor()?.goTo(diagnostic.line ?? 1, diagnostic.column ?? 1));
  }

  protected isLearnerFile(file: string | null): boolean {
    return !!file && this.files().some((f) => f.path === file);
  }

  protected onTabKey(event: KeyboardEvent, index: number): void {
    const files = this.files();
    const delta = event.key === 'ArrowRight' ? 1 : event.key === 'ArrowLeft' ? -1 : 0;
    if (!delta) return;
    event.preventDefault();
    const next = files[(index + delta + files.length) % files.length];
    this.activePath.set(next.path);
    (event.currentTarget as HTMLElement).parentElement?.querySelector<HTMLElement>(`[data-path="${next.path}"]`)?.focus();
  }
}

function isDraftOf(draft: SourceFile[] | undefined, example: Example): draft is SourceFile[] {
  return (
    Array.isArray(draft) &&
    draft.length === example.files.length &&
    draft.every((f, i) => f?.path === example.files[i].path && typeof f.content === 'string')
  );
}
