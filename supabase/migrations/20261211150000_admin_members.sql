-- Member list for /admin: every account with all its sign-in methods (Google, GitHub, email – an account can link
-- several, recorded in auth.users.raw_app_meta_data.providers) and whether it is an admin. auth.users is not exposed
-- to the Data API, hence a security definer function that returns rows only to admins.
create function public.admin_members()
returns table (
  user_id uuid,
  email text,
  name text,
  providers text[],
  is_admin boolean,
  status text,
  created_at timestamptz,
  decided_at timestamptz
)
language sql stable security definer set search_path = '' as $$
  select
    m.user_id,
    m.email,
    m.name,
    case
      when jsonb_typeof(u.raw_app_meta_data -> 'providers') = 'array'
        then array(select jsonb_array_elements_text(u.raw_app_meta_data -> 'providers'))
      else array_remove(array[m.provider], null)
    end,
    exists (select 1 from public.admins a where a.user_id = m.user_id),
    m.status,
    m.created_at,
    m.decided_at
  from public.members m
  left join auth.users u on u.id = m.user_id
  where (select public.is_admin())
  order by m.created_at desc;
$$;
revoke execute on function public.admin_members() from public, anon;
grant execute on function public.admin_members() to authenticated;
