// report-player: a player reports another one (cheating, or an inappropriate username) and support gets a mail.
// The rules are in handler.ts, the checks and the table in migrations/20261204090000_player_reports.sql. Secrets (never in the
// repository), set once with `supabase secrets set`:
//   RESEND_API_KEY  an API key of resend.com (Resend > API Keys, "Sending access" is enough)
//   REPORT_TO       optional, who gets the mail; defaults to support@playbrainscroll.com
//   REPORT_FROM     optional, the sender; defaults to "BrainScroll Reports <reports@playbrainscroll.com>" (the domain must be verified in Resend)
// SUPABASE_URL and SUPABASE_ANON_KEY are provided to every function by Supabase itself.
import { handleReport, SaveRefused, type Saved } from './handler.ts'

declare const Deno: {
  env: { get(name: string): string | undefined }
  serve(handler: (req: Request) => Response | Promise<Response>): void
}

const url = Deno.env.get('SUPABASE_URL')!
const anonKey = Deno.env.get('SUPABASE_ANON_KEY')!

Deno.serve((req) =>
  handleReport(req, {
    // The database function runs as the player (their own token), so it sees who they are and applies its rules.
    save: async (authorization, username, reason, context): Promise<Saved> => {
      const res = await fetch(`${url}/rest/v1/rpc/report_player`, {
        method: 'POST',
        headers: { apikey: anonKey, authorization, 'content-type': 'application/json' },
        body: JSON.stringify({ p_username: username, p_reason: reason, p_context: context }),
      })
      if (res.ok) return await res.json()
      let code = ''
      try {
        code = (await res.json())?.code ?? ''
      } catch {
        // not json: treated as the database being unreachable
      }
      if (['PT403', 'PT404', 'PT423', 'PT429', '22023', '28000'].includes(code)) throw new SaveRefused(code)
      throw new Error(`report_player ${res.status}`)
    },
    mail: async (subject, text) => {
      const key = Deno.env.get('RESEND_API_KEY')
      if (!key) throw new Error('RESEND_API_KEY is not set')
      const res = await fetch('https://api.resend.com/emails', {
        method: 'POST',
        headers: { authorization: `Bearer ${key}`, 'content-type': 'application/json' },
        body: JSON.stringify({
          from: Deno.env.get('REPORT_FROM') ?? 'BrainScroll Reports <reports@playbrainscroll.com>',
          to: [Deno.env.get('REPORT_TO') ?? 'support@playbrainscroll.com'],
          subject,
          text,
        }),
      })
      if (!res.ok) throw new Error(`resend ${res.status}: ${await res.text()}`)
    },
  }),
)
