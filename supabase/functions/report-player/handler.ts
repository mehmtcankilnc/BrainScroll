// The rules of the report-player function, with nothing from Deno or Supabase in them so they can be tested with plain node
// (supabase/tests/verify_report.mjs). index.ts wires them to the real request, the database and the mail service.
//
// A signed-in player reports another one ({ username, reason: "CHEAT" | "USERNAME", context? }). The database function report_player
// checks who may report whom and keeps the report; only a NEW report is mailed to support. A report that is saved but whose mail
// could not be sent is still a success for the player (it is in the table, and the failure is in the function logs).

export type Reason = 'CHEAT' | 'USERNAME'

export interface Saved {
  status: 'NEW' | 'DUPLICATE'
  id?: number
  reporter?: string
  reported?: string
  reason?: Reason
  context?: string | null
}

/** The database said no: [code] is its error code (PT403 not a member, PT404 no such player, 22023 bad request, PT429 too many, PT423 account too new). */
export class SaveRefused extends Error {
  code: string
  constructor(code: string) {
    super(`report refused: ${code}`)
    this.code = code
  }
}

export interface Deps {
  /** Saves the report as the player behind [authorization]. Throws SaveRefused, or any other error when the database is not reachable. */
  save: (authorization: string, username: string, reason: Reason, context: string | null) => Promise<Saved>
  /** Sends the mail. Throws when the mail service refuses. */
  mail: (subject: string, text: string) => Promise<void>
}

const json = (status: number, body: unknown) =>
  new Response(JSON.stringify(body), { status, headers: { 'content-type': 'application/json' } })

const REASON_TEXT: Record<Reason, string> = { CHEAT: 'Cheating', USERNAME: 'Inappropriate username' }

/** The mail: one line to scan in the inbox, the rest to act on. */
export function reportMail(s: Saved): { subject: string; text: string } {
  const reason = REASON_TEXT[s.reason as Reason] ?? String(s.reason)
  return {
    subject: `[BrainScroll report] ${reason}: ${s.reported}`,
    text: [
      `Reported player: ${s.reported}`,
      `Reason: ${reason}`,
      `Reported by: ${s.reporter}`,
      `Where: ${s.context ?? '(not given)'}`,
      `Report id: ${s.id}`,
      '',
      'Look at the player in the database (profile, game_result) and decide. To remove a username:',
      `  delete from public.profile where lower(username) = lower('${String(s.reported).replace(/'/g, "''")}');`,
    ].join('\n'),
  }
}

/** 200 saved (status NEW or DUPLICATE), 400 bad request, 401 not signed in, 403 not a member, 404 no such player, 423 account too new, 429 too many, 502 database down. */
export async function handleReport(req: Request, deps: Deps): Promise<Response> {
  if (req.method !== 'POST') return json(405, { error: 'POST only' })
  const authorization = req.headers.get('authorization')
  if (!authorization) return json(401, { error: 'unauthorized' })

  let body: any
  try {
    body = await req.json()
  } catch {
    return json(400, { error: 'body is not json' })
  }
  const username = typeof body?.username === 'string' ? body.username.trim() : ''
  const reason = body?.reason
  const context = typeof body?.context === 'string' ? body.context.trim().slice(0, 200) || null : null
  if (username.length < 3 || username.length > 16) return json(400, { error: 'bad username' })
  if (reason !== 'CHEAT' && reason !== 'USERNAME') return json(400, { error: 'bad reason' })

  let saved: Saved
  try {
    saved = await deps.save(authorization, username, reason, context)
  } catch (e) {
    if (e instanceof SaveRefused) {
      const status = e.code === 'PT403' ? 403 : e.code === 'PT404' ? 404 : e.code === 'PT429' ? 429 : e.code === 'PT423' ? 423 : e.code === '28000' ? 401 : 400
      return json(status, { error: e.code })
    }
    console.error('report save failed', e)
    return json(502, { error: 'save_failed' })
  }
  if (saved.status !== 'NEW') return json(200, { status: saved.status })

  let mailed = true
  try {
    const { subject, text } = reportMail(saved)
    await deps.mail(subject, text)
  } catch (e) {
    mailed = false
    console.error('report mail failed', e)
  }
  return json(200, { status: 'NEW', mailed })
}
