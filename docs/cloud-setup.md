# Setting up accounts (Supabase + Google/GitHub login)

The deployed site is a **closed course**: without an approved account it shows only a landing page (the start page with
level titles and sizes from the public `overview.json` – no lesson titles or text), the sign-in page and the legal
pages; every link into the course leads to sign-in. New accounts wait until an admin approves them on `/admin` (see [Members and approval](#members-and-approval)).
The course content is not part of the published site at all – it lives in the Supabase table `content`, which only
approved accounts can read.

Accounts need `cloud.url` and `cloud.key` in `src/app/core/site.ts`. Learners sign in with Google, GitHub or email;
their progress is also stored in Supabase and available on every device, and page views are counted for the admin
dashboard (`/admin`). Without the two values there are no accounts – and the production build can't open the course.

One Supabase project can serve several sites: each site stores its own row per person (`app` = the site's
`storagePrefix`, here `java-academy`), while the account is shared.

What lives where:

| Part | Where |
|---|---|
| Database schema, security rules, admin statistics, keep-alive function | `supabase/migrations/*.sql` |
| Members, approval, protected course content | `supabase/migrations/20261127160000_members.sql` |
| Migrations + course upload on every deploy | deploy job in `.github/workflows/ci.yml`, `scripts/upload-content.mjs` |
| Login providers, redirect URLs, emails | Supabase dashboard (contain secrets – never in the repo) |
| Project URL + publishable key | `SITE.cloud` in `src/app/core/site.ts` (public by design) |
| Keep-alive schedule | `.github/workflows/supabase-keepalive.yml` |

## 1. Create the project

Supabase → **New project**, region **Central EU (Frankfurt)** (the privacy page names Frankfurt). Note the
database password somewhere safe; the app never needs it.

## 2. Create the database schema

The migration creates the tables `progress`, `page_views` and `admins` with row level security, the functions for
"Delete account" and the admin dashboard, and `keep_alive()`.

**Through the pipeline (used here):** the deploy job in `.github/workflows/ci.yml` applies every new file in
`supabase/migrations/` after each green push to `master` (`supabase db push`), then uploads the course
(`scripts/upload-content.mjs`) and publishes the site. Applied migrations are recorded in the database and skipped
next time. One-time setup: Supabase → project → **Connect** (top bar) → **Session pooler** → copy the
connection string and replace `[YOUR-PASSWORD]` with the database password (URL-encode special characters, e.g.
`@` → `%40`, `#` → `%23`). Add it in GitHub (*Settings → Secrets and variables → Actions*) as secret
**`SUPABASE_DB_URL`**. Use the session pooler (port 5432), not the direct connection: that one is IPv6-only and
GitHub runners have no IPv6.

Then push to `master` (or re-run the latest *CI* run). New schema changes: add a new file
`supabase/migrations/<YYYYMMDDHHMMSS>_<name>.sql` – never edit an applied one.

Other ways, e.g. for a second project: the Supabase MCP server in Claude Code
(see [below](#automatic-setup-with-claude-code)), the CLI on your machine (`npx supabase login`,
`npx supabase link --project-ref <ref>`, `npx supabase db push`), or pasting the file into the **SQL Editor** – a
migration applied by hand isn't recorded, so mark it with `supabase migration repair --status applied <version>`
before the pipeline runs.

If several sites share this project, add their app ids to both `check (app in (...))` lists.

## 3. Google login

1. [Google Cloud Console](https://console.cloud.google.com) → create a project (e.g. "Java Academy").
2. **APIs & Services → OAuth consent screen** (Google Auth Platform): user type **External**; app name
   "Java Academy", support email, developer contact. **Branding → Authorized domains:** add `supabase.co` and
   `alexkolov.github.io`. Scopes: the defaults `openid`, `email`, `profile` are enough – no verification needed.
3. **Audience:** click **Publish app** (status "In production"). In "Testing" only listed test users can sign in.
4. **Clients → Create client** → type **Web application**:
   - **Authorized JavaScript origins:** `https://alexkolov.github.io` (and `http://localhost:4200` for local tests)
   - **Authorized redirect URIs:** `https://<project-ref>.supabase.co/auth/v1/callback` – Supabase shows the exact
     address under **Authentication → Sign In / Providers → Google**.
5. Copy **Client ID** and **Client secret**.
6. Supabase → **Authentication → Sign In / Providers → Google**: enable, paste both, save.

## 4. GitHub login

1. GitHub → **Settings → Developer settings → OAuth Apps → New OAuth App**. Not *GitHub Apps*: their client id
   starts with `Iv23…` (OAuth Apps: `Ov23…`), they ignore the `user:email` scope and the login then fails.
2. **Application name:** "Java Academy". **Homepage URL:** `https://alexkolov.github.io/java-academy`.
3. **Authorization callback URL:** `https://<project-ref>.supabase.co/auth/v1/callback` (shown under
   **Authentication → Sign In / Providers → GitHub**).
4. Create the app, then **Generate a new client secret**.
5. Supabase → **Authentication → Sign In / Providers → GitHub**: enable, enter Client ID and Client Secret, save.

The client secrets stay in Supabase – they never go into the code or the repository.

## 5. Allowed redirect URLs

Supabase → **Authentication → URL Configuration**:

- **Site URL:** `https://alexkolov.github.io/java-academy/`
- **Redirect URLs:** `https://alexkolov.github.io/java-academy/**` and, for local testing, `http://localhost:4200/**`
  (plus the URLs of any other sites that share this project)

## 6. Turn accounts on

Supabase → **Project Settings → API Keys**: copy the **Project URL** (`https://<ref>.supabase.co`) and the
**Publishable key** (`sb_publishable_…`). Enter them in `src/app/core/site.ts` as `cloud.url` and `cloud.key` and push.
These values are public – the data is protected by row level security. **Never** use the `secret` /
`service_role` key in the site.

## 7. Make yourself an admin

Sign in on the site once (you'll see "Waiting for approval"), then copy your user ID from **Authentication → Users**
and run in the SQL Editor (or ask Claude via MCP):

```sql
insert into public.admins (user_id) values ('<your-user-id>');
```

Admins always have access – click **Check again** (or reload) and the course opens.

The dashboard is at `/admin`. Views from `localhost` are not counted; to try it locally run
`localStorage.setItem('java-academy.track-local', '1')` in the browser console.

## 8. Emails (confirmation, forgotten password)

This project uses **Brevo** as SMTP provider (named in the privacy policy). Without your own mail server, Supabase sends emails **only to members of your Supabase team**, and only a few per
hour. Without SMTP: under **Authentication → Sign In / Providers → Email**, turn off "Confirm email" and leave
`cloud.emails: false` in `site.ts` (this hides "Forgot password?").

**With SMTP (recommended – needed for pre-approving email/password accounts):**
1. Create a free account at an SMTP provider, e.g. [Brevo](https://www.brevo.com) (300 emails per day), verify your
   sender address or domain and create SMTP credentials (host `smtp-relay.brevo.com`, port 587, login, SMTP key).
2. Supabase: **Authentication → Emails → SMTP Settings** → enable custom SMTP, enter host, port, login, password
   (the SMTP key), sender email and sender name (e.g. "Java Academy").
3. **Authentication → Sign In / Providers → Email**: turn **"Confirm email" on**.
4. **Authentication → URL Configuration**: the site URL `https://alexkolov.github.io/java-academy/` and the redirect
   URL `https://alexkolov.github.io/java-academy/**` must be there (confirmation links lead back to `/account`).
5. Set `cloud.emails: true` in `src/app/core/site.ts` and deploy – the account page then offers "Forgot your
   password?", and new email sign-ups see "we sent you an email".
6. Optional: adapt the texts under **Authentication → Emails → Templates**.

From then on, email/password accounts confirm their address, so a pre-approved address is approved automatically
when its confirmation link is clicked. Accounts created before with "Confirm email" off stay as they are.
Templates: **Authentication → Emails → Templates**. Google and GitHub logins don't need any email.

## 9. Keep the free project awake

Supabase pauses free projects after **7 days without activity** (you can restore them in the dashboard, but the
site's accounts don't work meanwhile). `.github/workflows/supabase-keepalive.yml` prevents that: once a day it runs
`scripts/supabase-keepalive.mjs`, which calls the read-only database function `keep_alive()` through the Data API
(`POST <project URL>/rest/v1/rpc/keep_alive` with the publishable key, read from `site.ts`). Nothing to configure –
it starts working once `SITE.cloud` is filled in; before that it just logs "not configured". You can run it by hand
under **Actions → Supabase keep-alive → Run workflow**.

GitHub disables scheduled workflows in repositories without commits for 60 days (it emails you first). If the
repository may stay untouched that long, re-enable the workflow then, or additionally call the same URL from an
external scheduler such as cron-job.org (method POST, headers `apikey: <publishable key>` and
`Content-Type: application/json`, body `{}`).

## Members and approval

- Signing up (any provider) creates a row in `public.members` with status `pending` (trigger on `auth.users`).
- Pending or declined accounts see only the landing page and the account page ("Waiting for approval" / "No access"). They can't read the
  course content, keep progress in the cloud or run code.
- Admins see the list on **`/admin` → Members**, newest first with waiting accounts on top, and **Approve**,
  **Decline** or **Revoke access** (database function `set_member_status`). The sidebar shows "n new" at *Admin*
  while accounts are waiting. There are no notification emails – check the dashboard now and then.
- **Pre-approval:** on **`/admin` → Pre-approved email addresses** you enter the address of someone you expect
  (table `member_invites`, functions `add_member_invite` / `remove_member_invite`). When an account with that address
  signs up, it is approved immediately; an existing pending account is approved right when you add the address.
  Only **verified** addresses count: Google and GitHub verify them, email/password accounts only after a real email
  confirmation (`confirmation_sent_at` set) – with "Confirm email" off, anyone could register any address, so those
  accounts still need a manual approval. Remove addresses you no longer need (privacy page).
- **E2E test user:** `/admin` → **E2E test user** creates an approved email/password account for `npm run e2e:prod`
  (sign-up on a separate Supabase client, so the admin stays signed in; then `set_member_status`). The page shows the
  `E2E_BASE_URL` / `E2E_EMAIL` / `E2E_PASSWORD` lines once and can write them into your local `.env` (Chrome/Edge:
  *Save into .env …*, otherwise copy or download). With "Confirm email" on, the address is pre-approved and Supabase
  sends a confirmation link – click it, and the account is approved automatically.
- A waiting learner gets in as soon as they reload, click **Check again** or come back to the tab after approval.
- In SQL (e.g. to approve many at once): `update public.members set status = 'approved' where email like '%@example.com';`
- Who counts as approved is decided by `public.has_access()` (approved member or admin). Row level security on
  `content` and `progress` and the code runner (which calls `has_access` with the learner's token, see
  runner/README.md) all use it.
- Revoked access takes effect immediately for the site; the runner trusts an approval for up to 5 minutes.

What is (and isn't) protected: the published site contains no course text, and the content table is only readable
for approved accounts. The **repository itself is public**, though – `content/` and `examples/` (including the exercise
solutions) can be read on GitHub by anyone. Make the repository private if that matters (GitHub Pages then needs a
paid plan, or host the static site elsewhere).

**Local development** (`npm start`) and the e2e tests use the "open" variant: the course loads from `content-build/`
files, no approval needed (`src/app/content/content-source.ts`, swapped in `angular.json`). To try the closed course
locally, run `npx ng serve --configuration production` – it uses the real Supabase project (`http://localhost:4200/**`
must be an allowed redirect URL) and the course uploaded by the last deploy.

## Automatic setup with Claude Code

The official Supabase plugin for Claude Code includes the Supabase MCP server (`https://mcp.supabase.com/mcp`).
Once it is connected, Claude can list your projects, apply the migration, run SQL (e.g. the admin insert), check
security advisors and read the project URL and publishable key.

1. Run `/mcp` in Claude Code, select **supabase** and choose **Authenticate**; log in to Supabase in the browser and
   allow access to your organization.
2. Start a new Claude Code session (or reload the window) so the Supabase tools are loaded.

Provider settings (steps 3–5) and their client secrets stay manual – they are entered in the Google, GitHub and
Supabase dashboards, not handled by Claude.

## How syncing works

- Only approved accounts sync (row level security); a waiting account keeps its progress in the browser and uploads it
  once approved.
- Progress stays stored in the browser; the cloud holds a copy (`CloudService` in `src/app/core/cloud.service.ts`).
- Every change is uploaded after 2 seconds. When the page opens and when the tab comes back to the foreground, the
  app fetches newer data.
- If only the cloud has changed, the app takes it over as is (including items unchecked on another device). If both
  sides have changed – or you sign in on a device for the first time – they are merged (`progress-merge.ts`):
  completed stays completed, notes are combined.
- The Supabase library is only loaded when someone is signed in or signs in.
