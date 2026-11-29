// Lists the voices your ElevenLabs account can use (name, id, description, preview link). node eleven-voices.mjs
import fs from 'node:fs';
import path from 'node:path';
import { here } from './lib.mjs';
let key = process.env.ELEVENLABS_API_KEY;
const f = path.join(here, '.elevenlabs-key');
if (!key && fs.existsSync(f)) key = fs.readFileSync(f, 'utf8').split(/\r?\n/)[0].trim();
if (!key) throw new Error('No key: put it in tools/reels/.elevenlabs-key');
const res = await fetch('https://api.elevenlabs.io/v1/voices', { headers: { 'xi-api-key': key } });
if (!res.ok) throw new Error(`ElevenLabs ${res.status}: ${(await res.text()).slice(0, 200)}`);
for (const v of (await res.json()).voices) {
  const l = v.labels || {};
  console.log(`${v.name}\t${v.voice_id}\t${[l.gender, l.accent, l.age, l.descriptive || l.description, l.use_case].filter(Boolean).join(', ')}\n  ${v.preview_url || ''}`);
}
