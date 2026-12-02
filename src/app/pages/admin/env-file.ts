/**
 * Sets keys in the text of a `.env` file: replaces existing `KEY=…` lines, appends missing ones and keeps everything
 * else (other variables, comments, blank lines) unchanged.
 */
export function mergeEnv(text: string, values: Record<string, string>): string {
  const lines = text.replace(/\r\n/g, '\n').split('\n');
  if (lines.at(-1) === '') lines.pop();
  const missing = new Map(Object.entries(values));
  const merged = lines.map((line) => {
    const key = /^\s*(?:export\s+)?([A-Za-z_][A-Za-z0-9_]*)\s*=/.exec(line)?.[1];
    const value = key === undefined ? undefined : missing.get(key);
    if (key === undefined || value === undefined) return line;
    missing.delete(key);
    return `${key}=${value}`;
  });
  for (const [key, value] of missing) merged.push(`${key}=${value}`);
  return merged.join('\n') + '\n';
}

/** The `.env` lines for the end-to-end tests against the live site (read by playwright.prod.config.ts). */
export function e2eEnv(baseUrl: string, email: string, password: string): Record<string, string> {
  return { E2E_BASE_URL: baseUrl, E2E_EMAIL: email, E2E_PASSWORD: password };
}

/** A random password of URL-safe characters. */
export function randomPassword(length = 24): string {
  const alphabet = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789-_';
  const bytes = crypto.getRandomValues(new Uint8Array(length));
  return Array.from(bytes, (b) => alphabet[b % alphabet.length]).join('');
}
