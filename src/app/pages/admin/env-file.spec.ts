import { e2eEnv, randomPassword, randomTestEmail } from './env-file';

describe('e2eEnv', () => {
  it('writes the three E2E_* lines', () => {
    expect(e2eEnv('https://x.dev/app/', 'a@b.de', 'secret')).toBe(
      'E2E_BASE_URL=https://x.dev/app/\nE2E_EMAIL=a@b.de\nE2E_PASSWORD=secret\n',
    );
  });
});

describe('randomTestEmail', () => {
  it("makes a random plus address of the admin's mailbox", () => {
    const a = randomTestEmail('Ada.Lovelace+old@Example.org');
    expect(a).toMatch(/^ada\.lovelace\+e2e-[a-z0-9x]{8}@example\.org$/);
    expect(randomTestEmail('ada@example.org')).not.toBe(randomTestEmail('ada@example.org'));
  });

  it('falls back to a reserved domain without an admin address', () => {
    expect(randomTestEmail(null)).toMatch(/^e2e-[a-z0-9x]{8}@e2e\.invalid$/);
  });
});

describe('randomPassword', () => {
  it('creates long, URL-safe and different passwords', () => {
    const a = randomPassword();
    expect(a).toMatch(/^[A-Za-z0-9_-]{24}$/);
    expect(randomPassword()).not.toBe(a);
  });
});
