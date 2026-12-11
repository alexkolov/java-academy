-- 1. A redeemed invitation link is deleted instead of being kept as "used": the account it approved shows up in the
--    member list anyway, and the invited address isn't kept longer than needed.
-- 2. Admins can remove an account for good (auth user, member row, cloud progress). Revoking access
--    (set_member_status → 'rejected') stays the soft variant. Learners can't change their password on the site (it
--    sends no emails), so removing the account and sending a new invitation link is the way to reset it.
-- See docs/cloud-setup.md ("Members and approval").

-- ---------------------------------------------------------------------------------------------------------------
-- Redeem: same checks as before (20261211120000_invitation_links.sql), but the invitation is deleted
-- ---------------------------------------------------------------------------------------------------------------
create or replace function public.redeem_member_invitation(p_code text) returns text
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
  delete from public.member_invitations where email = v_invitation.email;
  return 'approved';
end $$;

-- Links redeemed before this migration
delete from public.member_invitations where used_at is not null;

-- ---------------------------------------------------------------------------------------------------------------
-- Remove an account for good (admins only). Not the admin's own account and not other admins – remove those in the
-- Supabase dashboard if really needed. members and progress go with the auth user (on delete cascade).
-- ---------------------------------------------------------------------------------------------------------------
create function public.delete_member(p_user uuid) returns void
language plpgsql security definer set search_path = '' as $$
begin
  if not public.is_admin() then
    raise exception 'admins only' using errcode = '42501';
  end if;
  if p_user = (select auth.uid()) then
    raise exception 'you can''t remove your own account here' using errcode = '22023';
  end if;
  if exists (select 1 from public.admins where user_id = p_user) then
    raise exception 'admin accounts can''t be removed here' using errcode = '22023';
  end if;
  delete from auth.users where id = p_user;
  if not found then
    raise exception 'unknown account' using errcode = 'P0002';
  end if;
end $$;
revoke execute on function public.delete_member(uuid) from public, anon;
grant execute on function public.delete_member(uuid) to authenticated;
