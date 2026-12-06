-- Stricter limits for player reports (see 20261204090000_player_reports.sql):
--   * at most 5 reports in any 24 hours (was 10);
--   * the reporter's account must be at least 24 hours old, counted from the day the username was chosen: a pile of fresh accounts
--     cannot be used to flood support with reports. A young account is told so (PT423) and can report the next day.

create or replace function public.report_player(p_username text, p_reason text, p_context text default null)
    returns jsonb
    language plpgsql
    security definer
    set search_path = ''
as $$
declare
    uid           uuid := public.current_member();
    reporter_name text;
    reporter_since timestamptz;
    other         uuid;
    other_name    text;
    new_id        bigint;
begin
    select p.username, p.created_at into reporter_name, reporter_since from public.profile p where p.user_id = uid;
    if reporter_name is null then
        raise exception 'choose a username first' using errcode = 'PT403';
    end if;
    if reporter_since > now() - interval '24 hours' then
        raise exception 'account is too new to report' using errcode = 'PT423';
    end if;
    if p_reason is null or p_reason not in ('CHEAT', 'USERNAME') then
        raise exception 'unknown reason' using errcode = '22023';
    end if;
    select p.user_id, p.username into other, other_name
    from public.profile p where lower(p.username) = lower(btrim(coalesce(p_username, '')));
    if other is null then
        raise exception 'no such player' using errcode = 'PT404';
    end if;
    if other = uid then
        raise exception 'that is you' using errcode = '22023';
    end if;
    if (select count(*) from public.player_report r where r.reporter = uid and r.created_at > now() - interval '1 day') >= 5 then
        raise exception 'too many reports today' using errcode = 'PT429';
    end if;

    insert into public.player_report (reporter, reported, reason, context)
    values (uid, other, p_reason, left(nullif(btrim(coalesce(p_context, '')), ''), 200))
    on conflict (reporter, reported, reason) do nothing
    returning id into new_id;

    if new_id is null then
        return jsonb_build_object('status', 'DUPLICATE');
    end if;
    return jsonb_build_object(
        'status', 'NEW',
        'id', new_id,
        'reporter', reporter_name,
        'reported', other_name,
        'reason', p_reason,
        'context', left(nullif(btrim(coalesce(p_context, '')), ''), 200)
    );
end;
$$;
