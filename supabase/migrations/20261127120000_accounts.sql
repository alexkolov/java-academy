-- Java Academy accounts: progress in the cloud, page-view statistics, admin dashboard, keep-alive.
-- Apply with the Supabase MCP server (apply_migration), `supabase db push`, or paste into the SQL Editor.
-- See docs/cloud-setup.md.

-- ---------------------------------------------------------------------------------------------------------------
-- Progress: one row per person and site (app = SITE.storagePrefix)
-- ---------------------------------------------------------------------------------------------------------------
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

-- ---------------------------------------------------------------------------------------------------------------
-- Page views: no cookie and no visitor ID, only page, language, time (+ account if signed in).
-- The lang column is kept for schema compatibility with Angular Academy; this site always stores 'en'.
-- ---------------------------------------------------------------------------------------------------------------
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
create index page_views_user on public.page_views (user_id);

alter table public.page_views enable row level security;

-- Anyone may record a view, but only for themselves (or anonymously) – nobody may read directly
create policy "record own views" on public.page_views
  for insert to anon, authenticated
  with check (user_id is not distinct from (select auth.uid()));
grant insert on public.page_views to anon, authenticated;

-- ---------------------------------------------------------------------------------------------------------------
-- Admins: managed only in SQL, not through the app
-- ---------------------------------------------------------------------------------------------------------------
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
        'google', count(*) filter (where raw_app_meta_data -> 'providers' ? 'google'),
        'email', count(*) filter (where raw_app_meta_data -> 'providers' ? 'email'))
      from auth.users),
    'learners', (
      select jsonb_build_object(
        'withProgress', count(*),
        'completedLessons', coalesce(sum(jsonb_array_length(data -> 'completedLessons')), 0),
        -- one certificate per level (data.certificates = { basics: {...}, intermediate: {...} })
        'certificates', coalesce(sum((select count(*) from jsonb_object_keys(
          case when jsonb_typeof(data -> 'certificates') = 'object' then data -> 'certificates' else '{}' end))), 0))
      from public.progress where app = p_app));
end $$;
revoke execute on function public.admin_stats(text, int) from public, anon;
grant execute on function public.admin_stats(text, int) to authenticated;

-- ---------------------------------------------------------------------------------------------------------------
-- Keep-alive: Supabase pauses free projects after a week without activity. A scheduled GitHub workflow
-- (.github/workflows/supabase-keepalive.yml) calls this through the Data API: POST /rest/v1/rpc/keep_alive.
-- Read-only and reveals nothing but the database time.
-- ---------------------------------------------------------------------------------------------------------------
create function public.keep_alive() returns timestamptz
language sql stable security invoker set search_path = '' as $$
  select now();
$$;
revoke execute on function public.keep_alive() from public;
grant execute on function public.keep_alive() to anon, authenticated;
