# Setting up accounts (Supabase + GitHub login)

Accounts are an optional feature and are **off by default**. When enabled, learners can sign in with GitHub or email. Their progress is then also stored in Supabase and available on every device; page views are counted for an admin dashboard.

To enable the feature, follow this guide and then fill in `cloud.url` and `cloud.key` in `src/app/core/site.ts`. As long as they are empty, there is no account page in the navigation and the privacy page does not mention accounts. Once they are set, the privacy page adapts automatically.

One Supabase project can serve several sites: each site stores its own row per person (`app` = the site's `storagePrefix`, here `java-academy`), while the account is shared.

## 1. Create a Supabase project

1. Create an account at <https://supabase.com> and choose **New project**.
2. Choose the region **Central EU (Frankfurt)** (the privacy page names Frankfurt).
3. In the project, open the **SQL Editor** and run this script:

```sql
-- Progress: one row per person and site
create table public.progress (
  user_id uuid not null default auth.uid() references auth.users (id) on delete cascade,
  app text not null check (app in ('java-academy')),
  data jsonb not null check (pg_column_size(data) < 500000),
  updated_at timestamptz not null default now(),
  primary key (user_id, app)
);

alter table public.progress enable row level security;

-- Each person can only see and change their own rows
create policy "own progress" on public.progress
  for all to authenticated
  using ((select auth.uid()) = user_id)
  with check ((select auth.uid()) = user_id);

grant select, insert, update, delete on public.progress to authenticated;

-- updated_at is always set by the database (the app uses it to detect changes)
create function public.touch_updated_at() returns trigger
language plpgsql set search_path = '' as $$
begin
  new.updated_at = now();
  return new;
end $$;

create trigger progress_touch before insert or update on public.progress
  for each row execute function public.touch_updated_at();

-- "Delete account" on the account page: deletes the account, progress is removed via cascade
create function public.delete_my_account() returns void
language sql security definer set search_path = '' as $$
  delete from auth.users where id = (select auth.uid());
$$;

revoke execute on function public.delete_my_account() from public, anon;
grant execute on function public.delete_my_account() to authenticated;
```

If several sites share this Supabase project, add their app ids to the `check (app in (...))` list (here and in step 6).

## 2. Create a GitHub OAuth app

1. GitHub → **Settings → Developer settings → OAuth Apps → New OAuth App**.
2. **Application name:** e.g. "Java Academy". **Homepage URL:** your site URL, e.g. `https://alexkolov.github.io/java-academy` (use your real site URL).
3. **Authorization callback URL:** `https://<project-ref>.supabase.co/auth/v1/callback` – Supabase shows the exact address under **Authentication → Sign In / Providers → GitHub**.
4. After creating the app, click **Generate a new client secret**.

## 3. Enable GitHub in Supabase

1. Supabase → **Authentication → Sign In / Providers → GitHub**: enable it.
2. Enter the **Client ID** and **Client Secret** from step 2 and save. The secret stays in Supabase – it never goes into the code.

## 4. Allowed redirect URLs

Supabase → **Authentication → URL Configuration** (use your real site URL instead of the placeholder):

- **Site URL:** `https://alexkolov.github.io/java-academy/`
- **Redirect URLs:**
  - `https://alexkolov.github.io/java-academy/**`
  - the URLs of any other sites that share this project
  - for local testing: `http://localhost:4200/**` (plus any other local ports you use)

## 5. Enter the credentials

Supabase → **Project Settings → API Keys** (or **Data API**):

- **Project URL**, e.g. `https://abcdefgh.supabase.co`
- **Publishable key** (`sb_publishable_…`; the `anon` key in older projects)

Enter both in `src/app/core/site.ts` as `cloud.url` and `cloud.key`. These values are meant to be public – the data is protected by the row level security from step 1. **Never** enter the `secret` or `service_role` key.

## How syncing works

- Progress stays stored in the browser; the cloud holds a copy (`CloudService` in `src/app/core/cloud.service.ts`).
- Every change is uploaded after 2 seconds. When the page opens and when the tab comes back to the foreground, the app fetches newer data.
- If only the cloud has changed, the app takes it over as is (including items unchecked on another device). If both sides have changed – or you sign in on a device for the first time – they are merged (`progress-merge.ts`): completed stays completed, notes are combined.
- The Supabase library is only loaded when someone is signed in or signs in.

## 6. Statistics and admin dashboard

A second script in the **SQL Editor** sets up page-view counting and the dashboard (`/admin`, visible to admins only). The `lang` column is kept for schema compatibility; this site always stores `'en'`.

```sql
-- Page views: no cookie and no visitor ID, only page, language, time (+ account if signed in)
create table public.page_views (
  id uuid primary key default gen_random_uuid(),
  app text not null check (app in ('java-academy')),
  path text not null check (char_length(path) <= 200),
  lang text check (lang in ('de', 'en')),
  user_id uuid default auth.uid() references auth.users (id) on delete set null,
  signed_in boolean generated always as (user_id is not null) stored,
  created_at timestamptz not null default now()
);
create index page_views_app_created on public.page_views (app, created_at);

alter table public.page_views enable row level security;

-- Anyone may record a view, but only for themselves (or anonymously) – nobody may read directly
create policy "record own views" on public.page_views
  for insert to anon, authenticated
  with check (user_id is not distinct from (select auth.uid()));
grant insert on public.page_views to anon, authenticated;

-- Admins: managed only here in the SQL Editor, not through the app
create table public.admins (user_id uuid primary key references auth.users (id) on delete cascade);
alter table public.admins enable row level security;

create function public.is_admin() returns boolean
language sql stable security definer set search_path = '' as $$
  select exists (select 1 from public.admins where user_id = (select auth.uid()));
$$;
revoke execute on function public.is_admin() from public, anon;
grant execute on function public.is_admin() to authenticated;

-- Numbers for the dashboard (admins only)
create function public.admin_stats(p_app text, p_days int default 30) returns jsonb
language plpgsql stable security definer set search_path = '' as $$
declare
  since timestamptz := date_trunc('day', now()) - make_interval(days => p_days - 1);
begin
  if not public.is_admin() then
    raise exception 'admins only' using errcode = '42501';
  end if;
  return jsonb_build_object(
    'views', (
      select jsonb_build_object(
        'total', count(*),
        'signedIn', count(*) filter (where signed_in),
        'anonymous', count(*) filter (where not signed_in),
        'today', count(*) filter (where created_at >= date_trunc('day', now())))
      from public.page_views where app = p_app and created_at >= since),
    'daily', (
      select coalesce(jsonb_agg(jsonb_build_object(
          'day', to_char(d.day, 'YYYY-MM-DD'), 'signedIn', d.signed_in, 'anonymous', d.anonymous) order by d.day), '[]')
      from (
        select day,
          count(v.id) filter (where v.signed_in) as signed_in,
          count(v.id) filter (where not v.signed_in) as anonymous
        from generate_series(since, date_trunc('day', now()), interval '1 day') as day
        left join public.page_views v
          on v.app = p_app and v.created_at >= day and v.created_at < day + interval '1 day'
        group by day) d),
    'topPages', (
      select coalesce(jsonb_agg(jsonb_build_object('path', t.path, 'views', t.views) order by t.views desc), '[]')
      from (
        select path, count(*) as views from public.page_views
        where app = p_app and created_at >= since
        group by path order by views desc limit 15) t),
    'activeUsers', (
      select count(distinct user_id) from public.page_views
      where app = p_app and created_at >= since and user_id is not null),
    'users', (
      select jsonb_build_object(
        'total', count(*),
        'new', count(*) filter (where created_at >= since),
        'activeWeek', count(*) filter (where last_sign_in_at >= now() - interval '7 days'),
        'github', count(*) filter (where raw_app_meta_data -> 'providers' ? 'github'),
        'email', count(*) filter (where raw_app_meta_data -> 'providers' ? 'email'))
      from auth.users),
    'learners', (
      select jsonb_build_object(
        'withProgress', count(*),
        'completedLessons', coalesce(sum(jsonb_array_length(data -> 'completedLessons')), 0),
        'certificates', count(*) filter (where data ? 'certificate'))
      from public.progress where app = p_app));
end $$;
revoke execute on function public.admin_stats(text, int) from public, anon;
grant execute on function public.admin_stats(text, int) to authenticated;
```

Then make yourself an admin. Your user ID is shown under **Authentication → Users** next to your account:

```sql
insert into public.admins (user_id) values ('<your-user-id>');
```

Views from `localhost` are not counted. To try it out locally, run `localStorage.setItem('java-academy.track-local', '1')` in the browser console.

## 7. Emails (confirmation, forgotten password)

Without your own mail server, Supabase sends emails **only to members of your Supabase team**, and only a few per hour. Without SMTP: under **Authentication → Sign In / Providers → Email**, turn off "Confirm email" and leave `cloud.emails: false` in `site.ts` (this hides "Forgot password?"). With SMTP: enter SMTP credentials under **Authentication → Emails → SMTP Settings** (e.g. Brevo, free up to 300 emails per day; verify the sender address there; without your own domain, the SMTP server of your own mail provider works better) and set `cloud.emails: true`. You can customize the templates under **Authentication → Emails → Templates**.
