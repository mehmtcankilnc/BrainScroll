# Supabase

Project: `lxrfnaxecvofmgkdtvrn` (Frankfurt). The anon/publishable key and the URL are public and live in the app code;
nothing secret belongs in this folder. Never commit the service-role key or the database password.

## Apply the migrations (once per new migration)

```bash
npx supabase login
npx supabase link --project-ref lxrfnaxecvofmgkdtvrn   # asks for the database password
npx supabase db push                                    # shows what it will run, asks to confirm
```

`db push` only runs migrations the project has not seen yet. To look at the schema afterwards, open
Dashboard -> Table Editor, or run `npx supabase db diff --linked` to compare it with the files.

## Rules

- A migration is never edited after it has been pushed. A change is a new file in `migrations/`.
- Every table has Row Level Security on and policies for `authenticated` only (anonymous users are `authenticated`).
- Supabase stops granting Data API access to new `public` tables automatically (all projects, 2026-10-30). A new table
  therefore says what it exposes in its own migration: `revoke all ... from anon, authenticated`, then the `grant`s it
  needs (usually none, because access goes through `security definer` functions), plus `enable row level security`.
  Same for views (`security_invoker = on`) and sequences. Existing tables keep their grants.
- `config.toml` mirrors the dashboard's auth settings (site URL, redirect URL, anonymous sign-ins, manual linking).
  The dashboard is the real setting; we do not run `supabase config push`.

## Testing the SQL without a database

`supabase/tests` runs the real migrations in a Postgres engine that needs no Docker and no project (PGlite), and
checks the rules: who can see what, the hidden daily answer, the server clock, the coloring of guesses.

```bash
cd supabase/tests
npm install
npm test
```

Run it after every change to a migration, before `db push`.

## Live check of the daily puzzle

After pushing a migration that touches the daily puzzle, run the real-project smoke test (it creates anonymous test users):

```bash
PYTHONUTF8=1 python supabase/tests/live_daily_check.py
```

## Live check of the leaderboards

After pushing the leaderboards migration, run the real-project smoke test (it signs in as new anonymous users, so it checks
what an anonymous player may and may not do; the full rules are tested offline by `npm test`):

```bash
PYTHONUTF8=1 python supabase/tests/live_social_check.py
```

## Reading the anonymous counts and crash reports

The app can only add rows to `app_event` and `crash_report`; you read them in the dashboard (SQL editor):

```sql
-- crashes, newest first
select at, platform, app_version, kind, message from crash_report order by at desc limit 50;
-- what is used: events per day
select date_trunc('day', at) as day, name, count(*) from app_event group by 1, 2 order by 1 desc, 3 desc;
-- remove what is older than 90 days (the privacy policy promises this; run it now and then)
select purge_telemetry();
```

## Player reports (report-player function)

Players report cheaters and bad usernames from the ranks and friends pages; support gets a mail through Resend. Once:

```bash
npx supabase db push                                   # the player_report table and report_player()
npx supabase secrets set RESEND_API_KEY=re_xxxxxxxx    # Resend > API Keys (sending access)
npx supabase functions deploy report-player
```

Optional secrets: `REPORT_TO` (default support@playbrainscroll.com), `REPORT_FROM` (default `BrainScroll Reports <reports@playbrainscroll.com>`;
the domain must be verified in Resend: Domains > Add domain, then the DNS records it shows). Reports are in `player_report`; a mail that
could not be sent is in the function logs (Dashboard > Edge Functions > report-player > Logs), the report itself is kept either way.
