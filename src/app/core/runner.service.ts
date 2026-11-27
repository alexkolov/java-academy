import { Service } from '@angular/core';
import { CHECK_MARKER, SourceFile } from '../content/content.model';
import { SITE } from './site';

/** A compiler message, positions are 1-based. */
export interface CompileDiagnostic {
  file: string | null;
  line: number | null;
  column: number | null;
  kind: 'error' | 'warning';
  message: string;
}

export interface ProgramRun {
  stdout: string;
  stderr: string;
  /** null when the program was stopped (timeout). */
  exitCode: number | null;
  timedOut: boolean;
  truncated: boolean;
  durationMs: number;
}

/** Response of the code runner (runner/src/RunnerServer.java). */
export interface RunResult {
  compile: { ok: boolean; diagnostics: CompileDiagnostic[]; durationMs: number };
  /** null if compilation failed. */
  run: ProgramRun | null;
}

export interface CheckResult {
  id: string;
  passed: boolean;
  message?: string;
}

/** Failure to reach or use the runner – the message is shown to the learner. */
export class RunnerError extends Error {}

/** Talks to the Java code runner: compiles and runs a set of source files on a real JDK. */
@Service()
export class RunnerService {
  readonly enabled = !!SITE.runner.url;

  async run(files: SourceFile[], main: { mainFile: string } | { mainClass: string }, stdin = ''): Promise<RunResult> {
    let response: Response;
    try {
      response = await fetch(`${SITE.runner.url}/run`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ files, ...main, stdin }),
      });
    } catch {
      throw new RunnerError('The code runner cannot be reached. Check your connection and try again.');
    }
    const body = (await response.json().catch(() => null)) as (RunResult & { error?: string }) | null;
    if (!response.ok || !body?.compile) {
      throw new RunnerError(body?.error ?? `The code runner answered with an error (${response.status}).`);
    }
    return body;
  }
}

/**
 * Splits the output of an exercise check run into the check results (lines starting with
 * CHECK_MARKER, see examples/_check-kit) and the remaining output.
 */
export function parseCheckOutput(stdout: string): { results: CheckResult[]; output: string } {
  const results: CheckResult[] = [];
  const rest: string[] = [];
  for (const line of stdout.split('\n')) {
    if (!line.startsWith(CHECK_MARKER)) {
      rest.push(line);
      continue;
    }
    try {
      const data = JSON.parse(line.slice(CHECK_MARKER.length)) as Partial<CheckResult>;
      if (typeof data.id === 'string') results.push({ id: data.id, passed: data.passed === true, message: data.message });
    } catch {
      rest.push(line);
    }
  }
  return { results, output: rest.join('\n').trim() };
}
