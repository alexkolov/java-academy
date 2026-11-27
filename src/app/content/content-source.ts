/**
 * Where the course content comes from (see scripts/build-content.mjs):
 * - "members": the Supabase table "content", readable only for approved accounts. The course is closed: visitors
 *   must sign in and be approved by an admin (docs/cloud-setup.md). Used by the production build.
 * - "files": JSON files served next to the app (content-build/ → /content/), no sign-in needed. Used by `npm start`
 *   and the "open" build for the e2e tests – angular.json swaps in content-source.files.ts.
 */
export const CONTENT_SOURCE: 'members' | 'files' = 'members';
