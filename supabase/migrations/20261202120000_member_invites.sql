-- Pre-approval: admins enter email addresses on /admin; an account with such an address is approved automatically.
-- Only verified addresses count: Google and GitHub verify them, email/password accounts only once Supabase has
-- actually confirmed the address by email (with "Confirm email" off, anyone could sign up with any address).
-- See docs/cloud-setup.md ("Members and approval").

create table public.member_invites (
  email text primary key check (email = lower(email) and position('@' in email) > 1),
  created_at timestamptz not null default now(),
  created_by uuid references auth.users (id) on delete set null,
  used_at timestamptz,
  used_by uuid references auth.users (id) on delete set null
);

alter table public.member_invites enable row level security;

-- Only admins see the list; changes only through the functions below
create policy "admins read invites" on public.member_invites
  for select to authenticated
  using ((select public.is_admin()));
grant select on public.member_invites to authenticated;

-- Is this auth user's email address verified, so that an invitation may approve it?
create function public.verified_email(p_user auth.users) returns text
language sql stable security definer set search_path = '' as $$
  select case
    when p_user.email is null then null
    -- OAuth: the provider has verified the address
    when coalesce(p_user.raw_app_meta_data ->> 'provider', 'email') <> 'email' then lower(p_user.email)
    -- Email/password: only a real confirmation counts (an auto-confirmed account has no confirmation_sent_at)
    when p_user.email_confirmed_at is not null and p_user.confirmation_sent_at is not null then lower(p_user.email)
    else null
  end;
$$;
revoke execute on function public.verified_email(auth.users) from public, anon, authenticated;

-- Approves a pending member if their verified address is invited. Returns true if it did.
create function public.apply_invite(p_user auth.users) returns boolean
language plpgsql security definer set search_path = '' as $$
declare
  v_email text := public.verified_email(p_user);
begin
  if v_email is null or not exists (select 1 from public.member_invites where email = v_email) then
    return false;
  end if;
  update public.members
  set status = 'approved', decided_at = now(),
      decided_by = (select created_by from public.member_invites where email = v_email)
  where user_id = p_user.id and status = 'pending';
  if not found then
    return false;
  end if;
  update public.member_invites set used_at = now(), used_by = p_user.id where email = v_email;
  return true;
end $$;
revoke execute on function public.apply_invite(auth.users) from public, anon, authenticated;

-- New account → member row (as before), approved right away if invited
create or replace function public.create_member() returns trigger
language plpgsql security definer set search_path = '' as $$
begin
  insert into public.members (user_id, email, name, provider)
  values (
    new.id,
    new.email,
    coalesce(new.raw_user_meta_data ->> 'full_name', new.raw_user_meta_data ->> 'name', new.raw_user_meta_data ->> 'user_name'),
    new.raw_app_meta_data ->> 'provider')
  on conflict (user_id) do nothing;
  perform public.apply_invite(new);
  return new;
end $$;

-- Email/password account confirms its address later → check the invitation again
create function public.member_confirmed() returns trigger
language plpgsql security definer set search_path = '' as $$
begin
  perform public.apply_invite(new);
  return new;
end $$;
revoke execute on function public.member_confirmed() from public, anon, authenticated;

create trigger member_confirmed after update of email_confirmed_at on auth.users
  for each row when (old.email_confirmed_at is null and new.email_confirmed_at is not null)
  execute function public.member_confirmed();

-- Admins add an invitation; an existing pending account with that (verified) address is approved at once.
-- Returns the number of accounts approved now (0 or 1).
create function public.add_member_invite(p_email text) returns int
language plpgsql security definer set search_path = '' as $$
declare
  v_email text := lower(trim(p_email));
  v_user auth.users;
  v_count int := 0;
begin
  if not public.is_admin() then
    raise exception 'admins only' using errcode = '42501';
  end if;
  if v_email !~ '^[^@\s]+@[^@\s]+\.[^@\s]+$' then
    raise exception 'invalid email address' using errcode = '22023';
  end if;
  insert into public.member_invites (email, created_by) values (v_email, (select auth.uid()))
  on conflict (email) do nothing;
  for v_user in select * from auth.users where lower(email) = v_email loop
    if public.apply_invite(v_user) then
      v_count := v_count + 1;
    end if;
  end loop;
  return v_count;
end $$;
revoke execute on function public.add_member_invite(text) from public, anon;
grant execute on function public.add_member_invite(text) to authenticated;

create function public.remove_member_invite(p_email text) returns void
language plpgsql security definer set search_path = '' as $$
begin
  if not public.is_admin() then
    raise exception 'admins only' using errcode = '42501';
  end if;
  delete from public.member_invites where email = lower(trim(p_email));
end $$;
revoke execute on function public.remove_member_invite(text) from public, anon;
grant execute on function public.remove_member_invite(text) to authenticated;
