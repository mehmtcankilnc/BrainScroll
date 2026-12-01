-- Spanish (ES) for everything that is kept per word language.
--
-- Until now two languages were written into the schema: a check constraint on every table that has a `language` column and
-- `in ('EN', 'TR')` in the functions that take one. Rather than copy those long functions here, this file rewrites them where they
-- stand: every check constraint and every function that names ('EN', 'TR') gets 'ES' added to the list, and the two places that
-- know the letters of a language (the uppercase mapping and the pattern of a guess) get a Spanish branch with `ñ` as a letter.
-- A later language is the same kind of file.
--
-- Only the language checks are changed: the daily puzzle is One Line and has no word answers, so nothing is added to answer_pool.

do $$
declare
    c record;
    f record;
    def text;
begin
    -- 1. Check constraints: language in ('EN'::text, 'TR'::text)
    for c in
        select conrelid::regclass as tbl, conname, pg_get_constraintdef(oid) as def
        from pg_constraint
        where contype = 'c' and connamespace = 'public'::regnamespace
          and pg_get_constraintdef(oid) like '%''EN''::text%' and pg_get_constraintdef(oid) like '%''TR''::text%'
          and pg_get_constraintdef(oid) not like '%''ES''::text%'
    loop
        execute format('alter table %s drop constraint %I', c.tbl, c.conname);
        execute format('alter table %s add constraint %I %s', c.tbl, c.conname,
                       replace(c.def, '''TR''::text', '''TR''::text, ''ES''::text'));
    end loop;

    -- 2. Functions that check the language
    for f in
        select p.oid, p.proname
        from pg_proc p
        where p.pronamespace = 'public'::regnamespace and p.prokind = 'f'
          and p.prosrc like '%(''EN'', ''TR'')%'
    loop
        def := replace(pg_get_functiondef(f.oid), '(''EN'', ''TR'')', '(''EN'', ''TR'', ''ES'')');
        -- the pattern of a valid guess (submit_daily_guess)
        def := replace(def,
            '        else ''^[ABCDEFGHIJKLMNOPQRSTUVWXYZ]{5}$''',
            '        when ''ES'' then ''^[ABCDEFGHIJKLMNÑOPQRSTUVWXYZ]{5}$''' || E'\n' || '        else ''^[ABCDEFGHIJKLMNOPQRSTUVWXYZ]{5}$''');
        execute def;
    end loop;
end
$$;

-- 3. The uppercase mapping: Spanish keeps `ñ` as a letter of its own (Ñ), the rest is plain a-z.
create or replace function public.daily_normalize(p_language text, p_text text)
    returns text
    language sql
    immutable
    set search_path = ''
as $$
    select case p_language
        when 'TR' then translate(p_text, 'abcçdefgğhıijklmnoöprsştuüvyz', 'ABCÇDEFGĞHIİJKLMNOÖPRSŞTUÜVYZ')
        when 'ES' then translate(p_text, 'abcdefghijklmnñopqrstuvwxyz', 'ABCDEFGHIJKLMNÑOPQRSTUVWXYZ')
        else translate(p_text, 'abcdefghijklmnopqrstuvwxyz', 'ABCDEFGHIJKLMNOPQRSTUVWXYZ')
    end
$$;
