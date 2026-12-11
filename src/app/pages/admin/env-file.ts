/** The `.env` lines for the end-to-end tests against the live site (read by playwright.prod.config.ts). */
export function e2eEnv(baseUrl: string, email: string, password: string): string {
  return [`E2E_BASE_URL=${baseUrl}`, `E2E_EMAIL=${email}`, `E2E_PASSWORD=${password}`].join('\n') + '\n';
}

/**
 * A random, not yet used address for the e2e account. No email is ever sent to it, but Supabase rejects
 * placeholder domains, so it is a plus address of the admin's own mailbox (`ada+e2e-x7k2q9@example.org`).
 */
export function randomTestEmail(adminEmail: string | null | undefined): string {
  const tag = `e2e-${randomPassword(8).toLowerCase().replace(/[^a-z0-9]/g, 'x')}`;
  const at = adminEmail?.lastIndexOf('@') ?? -1;
  if (!adminEmail || at < 1) return `${tag}@e2e.invalid`;
  const local = adminEmail.slice(0, at).split('+')[0];
  return `${local}+${tag}${adminEmail.slice(at)}`.toLowerCase();
}

/** A random password of URL-safe characters. */
export function randomPassword(length = 24): string {
  const alphabet = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789-_';
  const bytes = crypto.getRandomValues(new Uint8Array(length));
  return Array.from(bytes, (b) => alphabet[b % alphabet.length]).join('');
}
