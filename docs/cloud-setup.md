# Setting up accounts (Supabase + Google/GitHub login)

Accounts are optional and **off** until `cloud.url` and `cloud.key` are set in `src/app/core/site.ts`. When enabled,
learners can sign in with Google, GitHub or email. Their progress is then also stored in Supabase and available on
every device, and page views are counted for an admin dashboard (`/admin`). As long as the two values are empty,
there is no account page in the navigation and the privacy page does not mention accounts.

One Supabase project can serve several sites: each site stores its own row per person (`app` = the site's
`storagePrefix`, here `java-academy`), while the account is shared.

What lives where:

| Part | Where |
|---|---|
| Database schema, security rules, admin statistics, keep-alive function | `supabase/migrations/20261127120000_accounts.sql` |
| Login providers, redirect URLs, emails | Supabase dashboard (contain secrets – never in the repo) |
| Project URL + publishable key | `SITE.cloud` in `src/app/core/site.ts` (public by design) |
| Keep-alive schedule | `.github/workflows/supabase-keepalive.yml` |

## 1. Create the project

Supabase → **New project**, region **Central EU (Frankfurt)** (the privacy page names Frankfurt). Note the
database password somewhere safe; the app never needs it.

## 2. Create the database schema

The migration creates the tables `progress`, `page_views` and `admins` with row level security, the functions for
"Delete account" and the admin dashboard, and `keep_alive()`.

**Through the pipeline (used here):** `.github/workflows/supabase.yml` applies every new file in
`supabase/migrations/` on push to `master` (`supabase link` + `supabase db push`); applied migrations are recorded in
the database and skipped next time. One-time setup in GitHub (*Settings → Secrets and variables → Actions*):

| Name | Kind | Value |
|---|---|---|
| `SUPABASE_ACCESS_TOKEN` | secret | Supabase → *Account → Access Tokens* → new **scoped** token: only this project; permissions **Project Settings**, **API Keys** and **API Key Secrets**, each *Read* |
| `SUPABASE_DB_PASSWORD` | secret | the database password chosen when creating the project (*Project Settings → Database → Reset database password* if lost) |
| `SUPABASE_PROJECT_REF` | variable | the project ref, e.g. `abcdefgh` from `https://abcdefgh.supabase.co` |

Then run *Actions → Supabase → Run workflow* (or push a change in `supabase/`). New schema changes: add a new file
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

1. GitHub → **Settings → Developer settings → OAuth Apps → New OAuth App**.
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

Sign in on the site once, then copy your user ID from **Authentication → Users** and run in the SQL Editor (or ask
Claude via MCP):

```sql
insert into public.admins (user_id) values ('<your-user-id>');
```

The dashboard is at `/admin`. Views from `localhost` are not counted; to try it locally run
`localStorage.setItem('java-academy.track-local', '1')` in the browser console.

## 8. Emails (confirmation, forgotten password)

Without your own mail server, Supabase sends emails **only to members of your Supabase team**, and only a few per
hour. Without SMTP: under **Authentication → Sign In / Providers → Email**, turn off "Confirm email" and leave
`cloud.emails: false` in `site.ts` (this hides "Forgot password?"). With SMTP: enter credentials under
**Authentication → Emails → SMTP Settings** (e.g. Brevo, free up to 300 emails per day) and set `cloud.emails: true`.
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

- Progress stays stored in the browser; the cloud holds a copy (`CloudService` in `src/app/core/cloud.service.ts`).
- Every change is uploaded after 2 seconds. When the page opens and when the tab comes back to the foreground, the
  app fetches newer data.
- If only the cloud has changed, the app takes it over as is (including items unchecked on another device). If both
  sides have changed – or you sign in on a device for the first time – they are merged (`progress-merge.ts`):
  completed stays completed, notes are combined.
- The Supabase library is only loaded when someone is signed in or signs in.
