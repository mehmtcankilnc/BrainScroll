-- Before adding a word to name_word: replace 'newword' and the kind, run it, and add the word only if it returns no rows.
-- (The draw also skips blocked names by itself; this is to keep the pool clean.)
with candidate as (select 'noun'::text as kind, 'newword'::text as word)
select a.word as adjective, c.word as noun
from candidate c
join public.name_word a on c.kind = 'noun' and a.kind = 'adjective'
where public.username_blocked(initcap(a.word) || initcap(c.word))
union all
select c.word, n.word
from candidate c
join public.name_word n on c.kind = 'adjective' and n.kind = 'noun'
where public.username_blocked(initcap(c.word) || initcap(n.word));
