// After `ng build`: course pages are not prerendered (their content is loaded at runtime, for approved members only),
// so the static host needs the client-side app as index.html (start page) and 404.html (every other course URL –
// GitHub Pages serves it for unknown paths, and the app's router takes over).
// Usage: node scripts/finish-build.mjs [dist folder]   (default: dist/java-academy)
import { copyFile } from 'node:fs/promises';
import { join } from 'node:path';

const dir = join(process.argv[2] ?? 'dist/java-academy', 'browser');
for (const name of ['index.html', '404.html']) await copyFile(join(dir, 'index.csr.html'), join(dir, name));
console.log(`${dir}: index.html and 404.html written`);
