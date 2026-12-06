-- Reporting a player from the leaderboards (App Store guideline 1.2): a cheater, or a username that is not fine.
--
-- Who may report: a member (signed in with Google or Apple) who has a username, so a report always has a person behind it.
-- Limits: a player cannot report themselves, cannot send the same report (same player, same reason) twice, and can send at most
-- 10 reports a day. The report is kept here; the report-player function (supabase/functions/report-player) mails it to support.
-- Nothing about the reporter leaves the database except through that mail, which only support reads.

create table public.player_report (
    id         bigint generated always as identity primary key,
    reporter   uuid not null references auth.users (id) on delete cascade,
    reported   uuid not null references auth.users (id) on delete cascade,
    reason     text not null check (reason in ('CHEAT', 'USERNAME')),
    -- Where the player was looking: "Hanoi, Medium, all time". Free text from the app, short.
    context    text check (char_length(context) <= 200),
    created_at timestamptz not null default now(),
    unique (reporter, reported, reason)
);
create index player_report_reporter_day on public.player_report (reporter, created_at);

alter table public.player_report enable row level security;
revoke all on public.player_report from anon, authenticated;

-- Returns what the mail needs. status is NEW the first time, DUPLICATE when this report was already sent (no second mail).
create function public.report_player(p_username text, p_reason text, p_context text default null)
    returns jsonb
    language plpgsql
    security definer
    set search_path = ''
as $$
declare
    uid           uuid := public.current_member();
    reporter_name text;
    other         uuid;
    other_name    text;
    new_id        bigint;
begin
    select p.username into reporter_name from public.profile p where p.user_id = uid;
    if reporter_name is null then
        raise exception 'choose a username first' using errcode = 'PT403';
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
    if (select count(*) from public.player_report r where r.reporter = uid and r.created_at > now() - interval '1 day') >= 10 then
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

revoke all on function public.report_player(text, text, text) from public, anon, authenticated;
grant execute on function public.report_player(text, text, text) to authenticated;
