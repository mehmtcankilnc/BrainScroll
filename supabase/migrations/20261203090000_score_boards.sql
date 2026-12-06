-- BrainScroll: the games that give a score (angle sense, and the two score games planned after it: dotcount, fillratio) are ranked like
-- the games of a series: the highest `moves` first, then the shortest time. For these games the first guess of a result is the points of
-- the run (angle sense: 0 to 500), so the table can read it the way it reads the rounds of a series. Nothing else changes: this is the
-- function of 20261124090000_endless_boards.sql with three more ids in `series` (read that file for what a table is).
--
-- A result with no points (a first guess of 0) is left out, like a series with no round.

create or replace function public.get_game_leaderboard(p_game text, p_scope text, p_friends boolean, p_difficulty integer, p_language text default null)
    returns jsonb
    language plpgsql
    stable
    security definer
    set search_path = ''
as $$
declare
    uid    uuid := auth.uid();
    result jsonb;
    series boolean := p_game in ('flashgrid', 'oddone', 'colorseq', 'cubefold', 'anglesense', 'dotcount', 'fillratio');
begin
    if uid is null then
        raise exception 'not signed in' using errcode = '28000';
    end if;
    if p_game !~ '^[a-z]{2,32}$'
       or p_game in ('line', 'crossword')
       or p_scope not in ('TODAY', 'ALL_TIME')
       or p_difficulty not between 0 and 2
       or (p_language is not null and p_language not in ('EN', 'TR', 'ES', 'FR', 'PT', 'DE', 'IT')) then
        raise exception 'unknown game or scope' using errcode = '22023';
    end if;
    if p_friends then
        uid := public.current_member();
    end if;

    with raw as (
        select r.user_id, p.username, r.duration_ms, r.outcome,
               (case p_game
                    when 'word' then cardinality(string_to_array(r.guesses, ','))
                    when 'memory' then cardinality(string_to_array(r.guesses, ',')) / 2
                    else (case when split_part(r.guesses, ',', 1) ~ '^[0-9]{1,9}$' then split_part(r.guesses, ',', 1)::integer end)
                end) as moves
        from public.game_result r
        join public.profile p on p.user_id = r.user_id
        where r.game = p_game
          and not r.was_skipped
          and r.difficulty = p_difficulty
          and r.duration_ms between 1000 and 86400000
          and (p_language is null or r.language = p_language)
          and (p_scope = 'ALL_TIME' or r.day_index = public.istanbul_day(now()))
          and (not p_friends or r.user_id in (select f.user_id from public.friend_scope(uid) f))
    ),
    eligible as (
        select user_id, username, duration_ms, moves,
               -- the two sort keys, smaller is better
               (case when series then -moves when p_game = 'word' then moves else duration_ms end)::bigint as k1,
               (case when series or p_game = 'word' then duration_ms else moves end)::bigint as k2
        from raw
        where moves is not null
          and (case when series then moves >= 1 else outcome = 'WON' end)
    ),
    best as (
        select distinct on (user_id) * from eligible order by user_id, k1, k2
    ),
    ranked as (
        select rank() over (order by k1, k2) as rnk, b.*, (b.user_id = uid) as is_me
        from best b
    )
    select jsonb_build_object(
        'rows', coalesce((select jsonb_agg(jsonb_build_object(
                    'rank', rnk, 'username', username, 'moves', moves, 'duration_ms', duration_ms, 'is_me', is_me)
                    order by rnk, username)
                from (select * from ranked order by rnk, username limit 50) top), '[]'::jsonb),
        'me', (select jsonb_build_object(
                    'rank', rnk, 'username', username, 'moves', moves, 'duration_ms', duration_ms, 'is_me', true)
                from ranked where is_me)
    ) into result;
    return result;
end;
$$;

revoke all on function public.get_game_leaderboard(text, text, boolean, integer, text) from public, anon, authenticated;
grant execute on function public.get_game_leaderboard(text, text, boolean, integer, text) to authenticated;
