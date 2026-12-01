-- French (FR) and Brazilian Portuguese (PT) for everything that is kept per word language.
--
-- Same idea as the Spanish file (20261201090000_spanish.sql): every check constraint and every function that names the languages
-- ('EN', 'TR', 'ES') gets 'FR' and 'PT' added where it stands. Both languages are plain A-Z (the accents are not typed and are
-- removed from the lists), so the uppercase mapping and the pattern of a guess already fit: their `else` branches are used.
--
-- Only the language checks are changed: the daily puzzle is One Line and has no word answers, so nothing is added to answer_pool.

do $$
declare
    c record;
    f record;
    def text;
begin
    -- 1. Check constraints: language in ('EN'::text, 'TR'::text, 'ES'::text)
    for c in
        select conrelid::regclass as tbl, conname, pg_get_constraintdef(oid) as def
        from pg_constraint
        where contype = 'c' and connamespace = 'public'::regnamespace
          and pg_get_constraintdef(oid) like '%''ES''::text%'
          and pg_get_constraintdef(oid) not like '%''FR''::text%'
    loop
        execute format('alter table %s drop constraint %I', c.tbl, c.conname);
        execute format('alter table %s add constraint %I %s', c.tbl, c.conname,
                       replace(c.def, '''ES''::text', '''ES''::text, ''FR''::text, ''PT''::text'));
    end loop;

    -- 2. Functions that check the language
    for f in
        select p.oid, p.proname
        from pg_proc p
        where p.pronamespace = 'public'::regnamespace and p.prokind = 'f'
          and p.prosrc like '%(''EN'', ''TR'', ''ES'')%'
    loop
        def := replace(pg_get_functiondef(f.oid), '(''EN'', ''TR'', ''ES'')', '(''EN'', ''TR'', ''ES'', ''FR'', ''PT'')');
        execute def;
    end loop;
end
$$;
