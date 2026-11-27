import { isDevMode } from '@angular/core';

/** Public facts about this site and its deployment – everything that is not course content. */
export const SITE = {
  name: 'Java Academy',
  /** Git repository for "Report a problem" links. Empty: those links are hidden. */
  repoUrl: 'https://github.com/alexkolov/java-academy',
  /** Public URL of the site without trailing slash (GitHub Pages, see README "Deployment"). */
  url: 'https://alexkolov.github.io/java-academy',
  /** Storage keys in the visitor's browser, listed in the privacy policy. */
  storagePrefix: 'java-academy',
  /** Operator for the imprint and privacy policy. TODO: fill in before publishing. */
  operator: {
    name: 'TODO: operator name',
    street: 'TODO: street',
    city: 'TODO: postcode and city',
    country: 'TODO: country',
    email: 'TODO: contact email',
  },
  /**
   * Java code runner (see runner/README.md): "Run" and exercise checks POST the code here.
   * In development `npm start` proxies /api/runner to http://localhost:8090 (proxy.conf.json).
   * GitHub Pages cannot proxy, so the deployed site calls the runner directly – its origin must be in
   * the runner's ALLOWED_ORIGINS. Empty: playgrounds show the code read-only.
   */
  runner: {
    // TODO: check against the Render service URL (runner/README.md "Deploy to Render").
    url: isDevMode() ? '/api/runner' : 'https://java-academy-runner.onrender.com',
    /** Java release the runner compiles for – shown in the playground. */
    javaVersion: 25,
  },
  /**
   * Supabase project for the optional account (Google/GitHub/email login, progress in the cloud), see
   * docs/cloud-setup.md. Both values are public by design (the database is protected by row level
   * security). Empty: no account feature, the site stays fully static.
   */
  cloud: {
    url: 'https://apmoszcxsxmiepfpvsdv.supabase.co',
    key: 'sb_publishable_q2GRKfK9j4ViLpF1z6VdpA_qyMRybsG',
    /**
     * Whether Supabase can send emails to anyone (custom SMTP set up). Without it, "Confirm email" is off
     * in Supabase, new email accounts work right away and "Forgot your password?" is hidden.
     */
    emails: false,
  },
  /** Date of the privacy policy, shown at its end. */
  privacyDate: '2026-11-27',
};

/** Link to a new issue about a lesson, with title and body filled in – empty without a repository. */
export function reportIssueUrl(lesson: { id: string; title: string }): string {
  if (!SITE.repoUrl) return '';
  const page = `${SITE.url}/${lesson.id}`;
  const params = new URLSearchParams({
    title: `[${lesson.id}] `,
    body: `Lesson: ${lesson.title}\n${page}\n\nWhat is wrong?\n\n`,
  });
  return `${SITE.repoUrl}/issues/new?${params}`;
}
