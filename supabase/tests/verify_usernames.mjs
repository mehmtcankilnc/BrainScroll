// Applies the real migrations to an in-memory Postgres and checks assign_random_username(): the word pool never makes a
// blocked name, a made name fits the username rules, two players never get the same name, a taken or blocked draw is
// replaced, and it still finds a free name with a million players in the table. Also that the 1.0 call (set_username) works.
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
const id = (n) => `00000000-0000-0000-0000-${String(n).padStart(12, '0')}`
const as = async (user, sql) => {
  await db.exec(`set role authenticated; select set_config('request.jwt.claim.sub', '${user ?? ''}', false)`)
  try { return await db.query(sql) } finally { await db.exec('reset role') }
}
const codeOf = async (user, sql) => { try { await as(user, sql); return null } catch (e) { return e.code ?? e.message } }
const assign = async (user) => (await as(user, 'select public.assign_random_username() as r')).rows[0].r
const owner = async (sql) => (await db.query(sql)).rows
const addUsers = (from, to, anon = false) => db.exec(`insert into auth.users (id, is_anonymous) select ('00000000-0000-0000-0000-' || lpad(g::text, 12, '0'))::uuid, ${anon} from generate_series(${from}, ${to}) g`)

// ---- the pool itself ----
const [{ adj, noun }] = await owner(`select count(*) filter (where kind = 'adjective')::int as adj, count(*) filter (where kind = 'noun')::int as noun from public.name_word`)
check('the pool is big enough (300 adjectives, 500 nouns)', adj >= 300 && noun >= 500, `${adj} x ${noun} = ${adj * noun} pairs`)
const badPairs = await owner(`select a.word as a, n.word as n from public.name_word a cross join public.name_word n
  where a.kind = 'adjective' and n.kind = 'noun' and public.username_blocked(initcap(a.word) || initcap(n.word))`)
check('no word pair makes a blocked name', badPairs.length === 0, badPairs.slice(0, 40).map(p => p.a + p.n).join(' '))
const longest = (await owner(`select max(length(a.word) + length(n.word)) + 4 as m from public.name_word a cross join public.name_word n where a.kind = 'adjective' and n.kind = 'noun'`))[0].m
check('the longest possible name is 16 characters or less', longest <= 16, String(longest))
check('the app user cannot read the pool', (await codeOf(id(1), 'select * from public.name_word')) !== null)

// ---- one call ----
await addUsers(1, 5)
await addUsers(6, 6, true) // 6 is anonymous
const first = await assign(id(1))
check('a member gets a name and an invite code', /^[A-Za-z0-9_]{3,16}$/.test(first.username) && /^[A-HJ-NP-Z2-9]{8}$/.test(first.invite_code), JSON.stringify(first))
check('the name has the shape Adjective Noun 4 digits', /^[A-Z][a-z]+[A-Z][a-z]+[0-9]{4}$/.test(first.username), first.username)
const again = await assign(id(1))
check('asking again changes nothing', again.username === first.username && again.invite_code === first.invite_code)
check('an anonymous player cannot get a name (PT403)', (await codeOf(id(6), 'select public.assign_random_username()')) === 'PT403')
check('a visitor without a session cannot call it', (await codeOf(null, 'select public.assign_random_username()')) !== null)
const names = new Set([first.username.toLowerCase()])
for (const n of [2, 3, 4, 5]) names.add((await assign(id(n))).username.toLowerCase())
check('five players, five different names', names.size === 5)
check('the 1.0 call still works', (await as(id(2), `select public.set_username('Bob_the_1')`)).rows[0].set_username.username === 'Bob_the_1')

// ---- reserved and blocked ----
for (const bad of ['support', 'Official_Team', 'BrainScroll', 'moderator', 'Admin1', 'staff_member'])
  check(`"${bad}" cannot be taken by hand (PT422)`, (await codeOf(id(3), `select public.set_username('${bad}')`)) === 'PT422')

// ---- a blocked draw and a taken draw are replaced (small pool, so the outcome is certain) ----
await db.exec(`create table public.name_word_backup as select * from public.name_word; delete from public.name_word;
  insert into public.name_word values ('adjective', 'swift'), ('noun', 'panda'), ('noun', 'fuck')`)
await addUsers(100, 129)
const seen = new Set()
for (let n = 100; n < 130; n++) { const u = (await assign(id(n))).username; seen.add(u); if (/fuck/i.test(u)) check('a blocked word is never used', false, u) }
check('thirty players drew only SwiftPanda names, all different', seen.size === 30 && [...seen].every(u => /^SwiftPanda[0-9]{4}$/.test(u)))
// half of the 10,000 numbers taken: the draw has to try again, and still gets one
await db.exec(`delete from public.profile where username like 'SwiftPanda%'; insert into public.profile (user_id, username, invite_code)
  select ('00000000-0000-0000-0000-' || lpad((1000 + g)::text, 12, '0'))::uuid, 'SwiftPanda' || lpad(g::text, 4, '0'), 'T' || g from generate_series(0, 4999) g
  where false`)
await db.exec(`insert into auth.users (id) select ('00000000-0000-0000-0000-' || lpad((1000 + g)::text, 12, '0'))::uuid from generate_series(0, 4999) g;
  insert into public.profile (user_id, username, invite_code)
  select ('00000000-0000-0000-0000-' || lpad((1000 + g)::text, 12, '0'))::uuid, 'SwiftPanda' || lpad(g::text, 4, '0'), 'T' || g from generate_series(0, 4999) g`)
await addUsers(200, 219)
let clean = true
for (let n = 200; n < 220; n++) { const u = (await assign(id(n))).username; if (Number(u.slice(-4)) < 5000) clean = false }
check('with half of the numbers taken, a free one is found', clean)
await db.exec(`delete from public.profile where user_id::text like '00000000-0000-0000-0000-%' and username like 'SwiftPanda%'; delete from public.name_word;
  insert into public.name_word select * from public.name_word_backup; drop table public.name_word_backup`)

// ---- a million players ----
const t0 = Date.now()
await db.exec(`insert into auth.users (id) select ('00000001-0000-0000-0000-' || lpad(g::text, 12, '0'))::uuid from generate_series(1, 1000000) g;
  insert into public.profile (user_id, username, invite_code)
  select ('00000001-0000-0000-0000-' || lpad(g::text, 12, '0'))::uuid, 'Player' || g, 'M' || g from generate_series(1, 1000000) g`)
await addUsers(300, 309)
let found = 0
for (let n = 300; n < 310; n++) if (/^[A-Z]/.test((await assign(id(n))).username)) found++
check('with a million players a free name is still found', found === 10, `${Math.round((Date.now() - t0) / 1000)} s`)

console.log(failures ? `\n${failures} CHECK(S) FAILED` : '\nALL CHECKS PASSED')
process.exit(failures ? 1 : 0)
