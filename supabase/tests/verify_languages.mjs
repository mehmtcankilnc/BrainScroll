// Applies every real migration to an in-memory Postgres and checks the word languages: every table that keeps a language allows
// every language, and no table or function kept an old shorter list. When a language is added later, add it to LANGUAGES below.
import { PGlite } from '@electric-sql/pglite'
import { readdirSync, readFileSync } from 'node:fs'

const dir = process.argv[2] ?? new URL('../migrations', import.meta.url).pathname.replace(/^\/([A-Za-z]:)/, '$1')
const db = new PGlite()
await db.exec(`
  create role authenticated nologin;
  create role anon nologin;
  create role service_role nologin;
  create schema auth;
  create table auth.users (id uuid primary key, is_anonymous boolean not null default false);
  create function auth.uid() returns uuid language sql stable
    as $$ select nullif(current_setting('request.jwt.claim.sub', true), '')::uuid $$;
  grant usage on schema auth to authenticated, anon;
  grant execute on function auth.uid() to authenticated, anon;
  alter default privileges in schema public grant execute on functions to anon, authenticated, service_role;
`)
for (const f of readdirSync(dir).filter(f => f.endsWith('.sql')).sort()) await db.exec(readFileSync(`${dir}/${f}`, 'utf8'))

let failures = 0
const check = (name, ok, extra = '') => { console.log((ok ? 'PASS ' : 'FAIL ') + name + (extra ? '  ' + extra : '')); if (!ok) failures++ }
const alice = '11111111-1111-1111-1111-111111111111'
await db.exec(`insert into auth.users values ('${alice}')`)
const as = async (user, sql) => {
  await db.exec(`set role authenticated; select set_config('request.jwt.claim.sub', '${user ?? ''}', false)`)
  try { return await db.query(sql) } finally { await db.exec('reset role') }
}
const codeOf = async (user, sql) => { try { await as(user, sql); return null } catch (e) { return e.code ?? e.message } }
const owner = async (sql) => (await db.query(sql)).rows


// ---- nothing keeps the old list ----
const oldConstraints = await owner(`select conrelid::regclass::text as t from pg_constraint where contype = 'c' and connamespace = 'public'::regnamespace
  and pg_get_constraintdef(oid) like '%''TR''::text%' and pg_get_constraintdef(oid) not like '%''IT''::text%'`)
check('every table that checks the language allows every language', oldConstraints.length === 0, oldConstraints.map(r => r.t).join(' '))
const oldFunctions = await owner(`select proname from pg_proc where pronamespace = 'public'::regnamespace and prosrc like '%(''EN'', ''TR'')%' or prosrc like '%(''EN'', ''TR'', ''ES'')%' or prosrc like '%(''EN'', ''TR'', ''ES'', ''FR'', ''PT'')%'`)
check('every function that checks the language allows every language', oldFunctions.length === 0, oldFunctions.map(r => r.proname).join(' '))

// ---- every language is accepted where a language is kept ----
// (the daily puzzle is One Line and has no word answers: only the checks on the tables and functions are tested)
const LANGUAGES = ['EN', 'TR', 'ES', 'FR', 'PT', 'DE', 'IT']
const tables = await owner(`select distinct conrelid::regclass::text as t from pg_constraint where contype = 'c' and connamespace = 'public'::regnamespace
  and pg_get_constraintdef(oid) like '%''TR''::text%'`)
for (const l of LANGUAGES) {
  const missing = await owner(`select conrelid::regclass::text as t from pg_constraint where contype = 'c' and connamespace = 'public'::regnamespace
    and pg_get_constraintdef(oid) like '%''TR''::text%' and pg_get_constraintdef(oid) not like '%''${l}''::text%'`)
  check(`every table that checks the language allows ${l}`, missing.length === 0, missing.map(r => r.t).join(' '))
}
check('there are tables that check the language', tables.length > 0, tables.map(r => r.t).join(' '))
// ---- the boards of the feed games open in every language (a refused language shows as "the table could not be loaded") ----
for (const l of LANGUAGES) {
  check(`the word board opens for ${l}`, (await codeOf(alice, `select public.get_game_leaderboard('word','ALL_TIME',false,1,'${l}')`)) === null)
  check(`the word board of today opens for ${l}`, (await codeOf(alice, `select public.get_game_leaderboard('word','TODAY',true,0,'${l}')`)) === null)
}
check('the topic groups board opens', (await codeOf(alice, `select public.get_game_leaderboard('topicgroups','ALL_TIME',false,1,null)`)) === null)
check('a board with an unknown language is refused', (await codeOf(alice, `select public.get_game_leaderboard('word','ALL_TIME',false,1,'XX')`)) === '22023')
check('an unknown language is refused', (await codeOf(alice, `select public.start_daily('XX')`)) === '22023')

console.log(failures === 0 ? '\nAll language checks passed.' : `\n${failures} check(s) failed.`)
process.exit(failures === 0 ? 0 : 1)
