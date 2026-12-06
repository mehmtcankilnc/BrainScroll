// Reporting a player: the database function (who may report whom, the limits) on the real migrations in an in-memory Postgres, and the
// rules of the report-player function with plain node (what is mailed and what the player is told).
// Run: npm install && npm test   (from this folder; needs node 22.18 or newer, which runs .ts files as they are)
import { PGlite } from '@electric-sql/pglite'
import { readdirSync, readFileSync } from 'node:fs'
import { handleReport, reportMail, SaveRefused } from '../functions/report-player/handler.ts'

const dir = new URL('../migrations', import.meta.url).pathname.replace(/^\/([A-Za-z]:)/, '$1')
const db = new PGlite()
await db.exec(`
  create role authenticated nologin;
  create role anon nologin;
  create schema auth;
  create table auth.users (id uuid primary key, is_anonymous boolean not null default false);
  create function auth.uid() returns uuid language sql stable
    as $$ select nullif(current_setting('request.jwt.claim.sub', true), '')::uuid $$;
  grant usage on schema auth to authenticated, anon;
  grant execute on function auth.uid() to authenticated, anon;
`)
const alice = '11111111-1111-1111-1111-111111111111'
const bob = '22222222-2222-2222-2222-222222222222'
const carol = '33333333-3333-3333-3333-333333333333' // member without a username
const dave = '44444444-4444-4444-4444-444444444444' // anonymous
const eve = '55555555-5555-5555-5555-555555555555' // a member whose username is new
await db.exec(`insert into auth.users (id, is_anonymous) values ('${alice}', false), ('${bob}', false), ('${carol}', false), ('${dave}', true), ('${eve}', false)`)
for (const f of readdirSync(dir).filter(f => f.endsWith('.sql')).sort()) await db.exec(readFileSync(`${dir}/${f}`, 'utf8'))

let failures = 0
const check = (name, ok, extra = '') => { console.log((ok ? 'PASS ' : 'FAIL ') + name + (extra ? '  ' + extra : '')); if (!ok) failures++ }
const as = async (user, sql) => {
  await db.exec(`set role authenticated; select set_config('request.jwt.claim.sub', '${user ?? ''}', false)`)
  try { return await db.query(sql) } finally { await db.exec('reset role') }
}
const codeOf = async (user, sql) => { try { await as(user, sql); return null } catch (e) { return e.code ?? e.message } }
const owner = async (sql) => (await db.query(sql)).rows
const report = async (user, name, reason, context = 'null') => (await as(user, `select public.report_player('${name}', '${reason}', ${context}) as r`)).rows[0].r

await as(alice, `select public.set_username('alice')`)
await as(bob, `select public.set_username('bob')`)
// Accounts must be a day old to report: these two are made to look like it (a new account is tested below).
await owner(`update public.profile set created_at = now() - interval '2 days'`)

// ---- the database function ----
const first = await report(alice, 'Bob', 'CHEAT', `'Hanoi, Medium, all time'`)
check('a first report is NEW and says who, whom and why', first.status === 'NEW' && first.reporter === 'alice' && first.reported === 'bob' && first.reason === 'CHEAT' && first.context === 'Hanoi, Medium, all time', JSON.stringify(first))
check('the report is kept', Number((await owner(`select count(*) c from public.player_report`))[0].c) === 1)
check('the same report again is a DUPLICATE (no second mail)', (await report(alice, 'bob', 'CHEAT')).status === 'DUPLICATE')
check('another reason for the same player is a new report', (await report(alice, 'bob', 'USERNAME')).status === 'NEW')
check('a player cannot report themselves (22023)', (await codeOf(alice, `select public.report_player('alice', 'CHEAT')`)) === '22023')
check('an unknown reason is refused (22023)', (await codeOf(alice, `select public.report_player('bob', 'RUDE')`)) === '22023')
check('an unknown player is refused (PT404)', (await codeOf(alice, `select public.report_player('nobody', 'CHEAT')`)) === 'PT404')
check('an anonymous player cannot report (PT403)', (await codeOf(dave, `select public.report_player('bob', 'CHEAT')`)) === 'PT403')
check('a member without a username cannot report (PT403)', (await codeOf(carol, `select public.report_player('bob', 'CHEAT')`)) === 'PT403')
check('a visitor without a session cannot report (28000)', (await codeOf(null, `select public.report_player('bob', 'CHEAT')`)) === '28000')
check('the table cannot be read or written directly', (await codeOf(alice, `select * from public.player_report`)) !== null && (await codeOf(alice, `insert into public.player_report (reporter, reported, reason) values ('${alice}', '${bob}', 'CHEAT')`)) !== null)
check('a very long context is cut to 200 characters', (await report(bob, 'alice', 'CHEAT', `'${'x'.repeat(500)}'`)).context.length === 200)

// a new account
await as(eve, `select public.set_username('eve')`)
check('an account whose username is less than a day old cannot report (PT423)', (await codeOf(eve, `select public.report_player('bob', 'CHEAT')`)) === 'PT423')
await owner(`update public.profile set created_at = now() - interval '25 hours' where user_id = '${eve}'`)
check('the next day it can', (await report(eve, 'bob', 'CHEAT')).status === 'NEW')
await owner(`delete from public.player_report where reporter = '${eve}'`)

// five a day
await owner(`delete from public.player_report`)
await owner(`insert into public.player_report (reporter, reported, reason, created_at)
  select '${alice}', '${bob}', 'CHEAT', now() - interval '1 hour' from generate_series(1, 1)`)
for (let i = 0; i < 4; i++) {
  const u = `aaaaaaaa-0000-0000-0000-00000000000${i}`
  await owner(`insert into auth.users (id) values ('${u}')`)
  await owner(`insert into public.profile (user_id, username, invite_code) values ('${u}', 'victim${i}', 'CODE000${i}')`)
  await owner(`insert into public.player_report (reporter, reported, reason) values ('${alice}', '${u}', 'CHEAT')`)
}
check('the sixth report of a day is refused (PT429)', (await codeOf(alice, `select public.report_player('bob', 'USERNAME')`)) === 'PT429')

// reports go with the account
await owner(`delete from auth.users where id = '${bob}'`)
check('deleting an account deletes the reports about it and by it', Number((await owner(`select count(*) c from public.player_report where reporter = '${bob}' or reported = '${bob}'`))[0].c) === 0)

// ---- the function ----
const saved = { status: 'NEW', id: 7, reporter: 'alice', reported: "o'brien", reason: 'USERNAME', context: 'Ranks' }
const request = (body, headers = { authorization: 'Bearer token' }, method = 'POST') =>
  new Request('https://x/report-player', { method, headers, body: body === undefined ? undefined : JSON.stringify(body) })
const run = async (req, deps) => { const res = await handleReport(req, deps); return [res.status, await res.json()] }
const mails = []
const depsWith = (save) => ({ save, mail: async (s, t) => { mails.push([s, t]) } })
const good = { username: 'bob', reason: 'CHEAT', context: 'Hanoi' }

{
  mails.length = 0
  const calls = []
  const [status, body] = await run(request(good), depsWith(async (...a) => { calls.push(a); return saved }))
  check('a new report is saved as the caller and mailed', status === 200 && body.status === 'NEW' && body.mailed === true && mails.length === 1 && calls[0][0] === 'Bearer token' && calls[0][1] === 'bob' && calls[0][2] === 'CHEAT' && calls[0][3] === 'Hanoi')
  check('the mail has the player, the reason and who reported', /o'brien/.test(mails[0][0]) && /Inappropriate username/.test(mails[0][0]) && /Reported by: alice/.test(mails[0][1]) && /Where: Ranks/.test(mails[0][1]))
  check('a quote in a name cannot break the SQL hint', /lower\('o''brien'\)/.test(reportMail(saved).text))
}
{
  mails.length = 0
  const [status, body] = await run(request(good), depsWith(async () => ({ status: 'DUPLICATE' })))
  check('a duplicate is a success and sends no mail', status === 200 && body.status === 'DUPLICATE' && mails.length === 0)
}
{
  const [status, body] = await run(request(good), { save: async () => saved, mail: async () => { throw new Error('resend down') } })
  check('a mail that cannot be sent is not the player\'s problem', status === 200 && body.status === 'NEW' && body.mailed === false)
}
for (const [code, expected] of [['PT403', 403], ['PT404', 404], ['PT429', 429], ['PT423', 423], ['22023', 400], ['28000', 401]]) {
  const [status] = await run(request(good), depsWith(async () => { throw new SaveRefused(code) }))
  check(`${code} from the database becomes ${expected}`, status === expected, String(status))
}
check('an unreachable database is a 502', (await run(request(good), depsWith(async () => { throw new Error('down') })))[0] === 502)
check('no token is a 401', (await run(request(good, {}), depsWith(async () => saved)))[0] === 401)
check('GET is refused', (await run(request(undefined, { authorization: 'x' }, 'GET'), depsWith(async () => saved)))[0] === 405)
check('an unknown reason is a 400', (await run(request({ ...good, reason: 'RUDE' }), depsWith(async () => saved)))[0] === 400)
check('a missing name is a 400', (await run(request({ reason: 'CHEAT' }), depsWith(async () => saved)))[0] === 400)
check('a body that is not json is a 400', (await handleReport(new Request('https://x', { method: 'POST', headers: { authorization: 'x' }, body: 'nope' }), depsWith(async () => saved))).status === 400)

if (failures) { console.error(`${failures} failed`); process.exit(1) }
