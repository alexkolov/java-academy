import { mergeEnv, randomPassword } from './env-file';

describe('mergeEnv', () => {
  it('replaces existing keys and keeps everything else', () => {
    const text = '# secrets\nSUPABASE_DB_URL=postgres://x\nE2E_EMAIL=old@x.de\n\nexport E2E_PASSWORD=old\n';
    expect(mergeEnv(text, { E2E_EMAIL: 'new@x.de', E2E_PASSWORD: 'secret' })).toBe(
      '# secrets\nSUPABASE_DB_URL=postgres://x\nE2E_EMAIL=new@x.de\n\nE2E_PASSWORD=secret\n',
    );
  });

  it('appends missing keys, also to an empty file or one without final newline', () => {
    expect(mergeEnv('', { A: '1' })).toBe('A=1\n');
    expect(mergeEnv('X=2', { A: '1' })).toBe('X=2\nA=1\n');
    expect(mergeEnv('X=2\r\nY=3\r\n', { Y: '4' })).toBe('X=2\nY=4\n');
  });
});

describe('randomPassword', () => {
  it('creates long, URL-safe and different passwords', () => {
    const a = randomPassword();
    expect(a).toMatch(/^[A-Za-z0-9_-]{24}$/);
    expect(randomPassword()).not.toBe(a);
  });
});
