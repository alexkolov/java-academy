-- Invitation links replace the pre-approval by email address (20261202120000_member_invites.sql), which needed
-- confirmation emails (SMTP) to work for email/password accounts. Supabase now runs with "Confirm email" off and
-- sends no emails at all.
--
-- An admin enters the address of someone they expect and gets a link /account?invite=<code> to pass on. Whoever
-- signs up through it (email/password, Google or GitHub) with exactly that address is approved at once; any other
-- address waits for a manual approval as usual. Codes are random (122 bits), stored only as a SHA-256 hash, valid
-- for 30 days and usable once. See docs/cloud-setup.md ("Members and approval").

-- ---------------------------------------------------------------------------------------------------------------
-- Remove the email-based pre-approval
-- ---------------------------------------------------------------------------------------------------------------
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
  return new;
end $$;

drop trigger if exists member_confirmed on auth.users;
drop function if exists public.member_confirmed();
drop function if exists public.add_member_invite(text);
drop function if exists public.remove_member_invite(text);
drop function if exists public.apply_invite(auth.users);
drop function if exists public.verified_email(auth.users);
drop table if exists public.member_invites;

-- ---------------------------------------------------------------------------------------------------------------
-- Invitations: one per expected address; creating a new link for the same address replaces the old one
-- ---------------------------------------------------------------------------------------------------------------
create table public.member_invitations (
  email text primary key check (email = lower(email) and position('@' in email) > 1),
  code_hash bytea not null unique,
  created_at timestamptz not null default now(),
  created_by uuid references auth.users (id) on delete set null,
  expires_at timestamptz not null,
  used_at timestamptz,
  used_by uuid references auth.users (id) on delete set null
);

alter table public.member_invitations enable row level security;

-- Admins see the list and remove entries; links are created and redeemed only through the functions below
create policy "admins read invitations" on public.member_invitations
  for select to authenticated
  using ((select public.is_admin()));
create policy "admins delete invitations" on public.member_invitations
  for delete to authenticated
  using ((select public.is_admin()));
grant select, delete on public.member_invitations to authenticated;

-- Admins: a new link for this address (valid 30 days). Returns the code – it is not stored and shown only once.
create function public.create_member_invitation(p_email text) returns text
language plpgsql security definer set search_path = '' as $$
declare
  v_email text := lower(trim(p_email));
  v_code text := replace(gen_random_uuid()::text, '-', '');
begin
  if not public.is_admin() then
    raise exception 'admins only' using errcode = '42501';
  end if;
  if v_email !~ '^[^@\s]+@[^@\s]+\.[^@\s]+$' then
    raise exception 'invalid email address' using errcode = '22023';
  end if;
  insert into public.member_invitations (email, code_hash, created_by, expires_at)
  values (v_email, sha256(convert_to(v_code, 'UTF8')), (select auth.uid()), now() + interval '30 days')
  on conflict (email) do update
    set code_hash = excluded.code_hash, created_at = now(), created_by = excluded.created_by,
        expires_at = excluded.expires_at, used_at = null, used_by = null;
  return v_code;
end $$;
revoke execute on function public.create_member_invitation(text) from public, anon;
grant execute on function public.create_member_invitation(text) to authenticated;

-- Anyone with a link: the invited address (to fill in the sign-up form), or null if the link is unknown, expired or
-- already used.
create function public.invitation_email(p_code text) returns text
language sql stable security definer set search_path = '' as $$
  select email from public.member_invitations
  where code_hash = sha256(convert_to(coalesce(p_code, ''), 'UTF8'))
    and used_at is null and expires_at > now();
$$;
revoke execute on function public.invitation_email(text) from public;
grant execute on function public.invitation_email(text) to anon, authenticated;

-- The signed-in account redeems a link: approved if its address is the invited one.
-- Returns 'approved', 'other-email' (the link stays valid) or 'invalid' (unknown, expired or used).
create function public.redeem_member_invitation(p_code text) returns text
language plpgsql security definer set search_path = '' as $$
declare
  v_invitation public.member_invitations;
  v_email text;
begin
  select * into v_invitation from public.member_invitations
  where code_hash = sha256(convert_to(coalesce(p_code, ''), 'UTF8'))
    and used_at is null and expires_at > now()
  for update;
  if not found then
    return 'invalid';
  end if;
  select lower(email) into v_email from auth.users where id = (select auth.uid());
  if v_email is distinct from v_invitation.email then
    return 'other-email';
  end if;
  -- Also a declined account: the invitation is the admin's newer decision.
  update public.members
  set status = 'approved', decided_at = now(), decided_by = v_invitation.created_by
  where user_id = (select auth.uid()) and status <> 'approved';
  update public.member_invitations
  set used_at = now(), used_by = (select auth.uid())
  where email = v_invitation.email;
  return 'approved';
end $$;
revoke execute on function public.redeem_member_invitation(text) from public, anon;
grant execute on function public.redeem_member_invitation(text) to authenticated;
