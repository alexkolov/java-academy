-- Closed course: every account must be approved by an admin, and the course content lives in the database, readable
-- only for approved accounts. See docs/cloud-setup.md ("Members and approval").

-- ---------------------------------------------------------------------------------------------------------------
-- Members: one row per account, created automatically on sign-up with status 'pending'
-- ---------------------------------------------------------------------------------------------------------------
create table public.members (
  user_id uuid primary key references auth.users (id) on delete cascade,
  email text,
  name text,
  provider text,
  status text not null default 'pending' check (status in ('pending', 'approved', 'rejected')),
  created_at timestamptz not null default now(),
  decided_at timestamptz,
  decided_by uuid references auth.users (id) on delete set null
);
create index members_status on public.members (status);

alter table public.members enable row level security;

-- Everyone sees their own row (to know whether they are approved); admins see all rows
create policy "own row or admin" on public.members
  for select to authenticated
  using (user_id = (select auth.uid()) or (select public.is_admin()));
-- Changes only through set_member_status() below
grant select on public.members to authenticated;

-- New account → pending member (name and provider for the admin's approval list)
create function public.create_member() returns trigger
language plpgsql security definer set search_path = '' as $$
begin
  insert into public.members (user_id, email, name, provider)
  values (
    new.id,
    new.email,
    coalesce(new.raw_user_meta_data ->> 'full_name', new.raw_user_meta_data ->> 'name', new.raw_user_meta_data ->> 'user_name'),
    new.raw_app_meta_data ->> 'provider')
  on conflict (user_id) do nothing;
  return new;
end $$;
revoke execute on function public.create_member() from public, anon, authenticated;

create trigger create_member after insert on auth.users
  for each row execute function public.create_member();

-- Accounts that exist already: admins are approved, everyone else waits for approval
insert into public.members (user_id, email, name, provider, status, decided_at)
select u.id, u.email,
  coalesce(u.raw_user_meta_data ->> 'full_name', u.raw_user_meta_data ->> 'name', u.raw_user_meta_data ->> 'user_name'),
  u.raw_app_meta_data ->> 'provider',
  case when a.user_id is null then 'pending' else 'approved' end,
  case when a.user_id is null then null else now() end
from auth.users u left join public.admins a on a.user_id = u.id
on conflict (user_id) do nothing;

-- May the signed-in account see the course? Approved members and admins. Also used by the code runner, which calls
-- POST /rest/v1/rpc/has_access with the learner's access token (runner/src/Access.java).
create function public.has_access() returns boolean
language sql stable security definer set search_path = '' as $$
  select exists (select 1 from public.members where user_id = (select auth.uid()) and status = 'approved')
      or exists (select 1 from public.admins where user_id = (select auth.uid()));
$$;
revoke execute on function public.has_access() from public, anon;
grant execute on function public.has_access() to authenticated;

-- Admins approve, decline or revoke accounts
create function public.set_member_status(p_user uuid, p_status text) returns void
language plpgsql security definer set search_path = '' as $$
begin
  if not public.is_admin() then
    raise exception 'admins only' using errcode = '42501';
  end if;
  if p_status not in ('pending', 'approved', 'rejected') then
    raise exception 'invalid status %', p_status using errcode = '22023';
  end if;
  update public.members
  set status = p_status, decided_at = now(), decided_by = (select auth.uid())
  where user_id = p_user;
  if not found then
    raise exception 'unknown account' using errcode = 'P0002';
  end if;
end $$;
revoke execute on function public.set_member_status(uuid, text) from public, anon;
grant execute on function public.set_member_status(uuid, text) to authenticated;

-- ---------------------------------------------------------------------------------------------------------------
-- Course content: written by the deploy pipeline (scripts/upload-content.mjs, as the database owner), readable only
-- for approved accounts. key = "curriculum", "lessons/<lesson id>", "examples/<id>", "search", …
-- ---------------------------------------------------------------------------------------------------------------
create table public.content (
  app text not null check (app in ('java-academy')),
  key text not null check (char_length(key) <= 300),
  data jsonb not null,
  updated_at timestamptz not null default now(),
  primary key (app, key)
);

alter table public.content enable row level security;

create policy "approved members read the course" on public.content
  for select to authenticated
  using ((select public.has_access()));
grant select on public.content to authenticated;

-- ---------------------------------------------------------------------------------------------------------------
-- Cloud progress only for approved accounts (it would be useless to anyone else)
-- ---------------------------------------------------------------------------------------------------------------
drop policy "own progress" on public.progress;
create policy "own progress, approved accounts" on public.progress
  for all to authenticated
  using ((select auth.uid()) = user_id and (select public.has_access()))
  with check ((select auth.uid()) = user_id and (select public.has_access()));
