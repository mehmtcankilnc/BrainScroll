-- Names that are already taken but contain a word that is blocked today (run after adding blocked words).
select user_id, username, created_at
from public.profile p
where public.username_blocked(p.username)
order by created_at desc;
