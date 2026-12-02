import { Component, inject, signal } from '@angular/core';
import { ProgressService } from '@app/core/progress.service';
import { UI_TEXT } from '@app/core/ui-text';

/** Export, import and reset of the locally stored progress. */
@Component({
  selector: 'app-progress-manager',
  templateUrl: './progress-manager.html',
  styleUrl: './progress-manager.scss',
})
export class ProgressManager {
  private readonly progress = inject(ProgressService);
  protected readonly text = UI_TEXT;
  protected readonly status = signal<'' | 'fileInvalid' | 'codeInvalid' | 'imported'>('');
  protected readonly code = signal('');
  protected readonly copied = signal(false);

  protected export(): void {
    const blob = new Blob([this.progress.exportJson()], { type: 'application/json' });
    const link = document.createElement('a');
    link.href = URL.createObjectURL(blob);
    link.download = 'java-academy-progress.json';
    link.click();
    URL.revokeObjectURL(link.href);
  }

  protected async import(event: Event): Promise<void> {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;
    const json = await file.text();
    input.value = '';
    if (!this.confirmReplace()) return;
    this.status.set(this.progress.importJson(json) ? 'imported' : 'fileInvalid');
  }

  /** Shows the transfer code (for copying by hand) and puts it on the clipboard. */
  protected copyCode(): void {
    const code = this.progress.exportCode();
    this.code.set(code);
    void navigator.clipboard?.writeText(code).then(() => {
      this.copied.set(true);
      setTimeout(() => this.copied.set(false), 2000);
    });
  }

  protected applyCode(event: Event, field: HTMLTextAreaElement): void {
    event.preventDefault();
    if (!field.value.trim() || !this.confirmReplace()) return;
    const ok = this.progress.importJson(field.value);
    this.status.set(ok ? 'imported' : 'codeInvalid');
    if (ok) field.value = '';
  }

  private confirmReplace(): boolean {
    return !this.progress.hasData() || confirm(this.text.importConfirm);
  }

  protected reset(): void {
    if (confirm(this.text.resetConfirm)) this.progress.reset();
  }
}
