// Re-renders every tracker video with the current play.html layout, in plannedDay order. Resumable: a video newer than play.html is skipped.
// node rebuild-all.mjs [--dry] [--limit=N] [--cut=long|short]   Log: out/rebuild.log. Never calls ElevenLabs (cache only). Published rows are skipped.
import fs from 'fs'; import path from 'path'; import { spawnSync } from 'child_process';
const here = path.dirname(new URL(import.meta.url).pathname.replace(/^\/(\w:)/, '$1'));
const data = JSON.parse(fs.readFileSync(path.join(here, '..', 'reels-tracker', 'data', 'data.json'), 'utf8'));
const arg = (k) => (process.argv.find((a) => a.startsWith(`--${k}=`)) || '').split('=')[1];
const dry = process.argv.includes('--dry'), limit = +arg('limit') || 1e9, onlyCut = arg('cut');
const layoutStamp = fs.statSync(path.join(here, 'play.html')).mtimeMs;
const jobs = new Map();
for (const v of [...data.videos].sort((a, b) => (a.plannedDay ?? 1e9) - (b.plannedDay ?? 1e9))) {
  if (v.status === 'yayınlandı' || !v.file) continue;
  const m = v.file.match(/out\/([^/]+)\/h(\d)-(long|short)(-voice)?(-tr)?\//);
  if (!m) continue;                                   // gary-* and other kinds are handled separately
  if (onlyCut && m[3] !== onlyCut) continue;
  jobs.set(v.file, { kind: m[1], hook: m[2], cut: m[3], sound: m[4] ? 'S2' : 'S0', tr: !!m[5], file: v.file });
}
const log = (s) => { console.log(s); fs.appendFileSync(path.join(here, 'out', 'rebuild.log'), s + '\n'); };
let ok = 0, skip = 0; const fails = []; const t0 = Date.now(); let n = 0;
log(`--- start ${new Date().toISOString()}: ${jobs.size} jobs`);
for (const j of jobs.values()) {
  if (n >= limit) break;
  const f = path.join(here, '..', '..', j.file);
  if (fs.existsSync(f) && fs.statSync(f).mtimeMs > layoutStamp) { skip++; continue; }
  n++;
  if (dry) { log(`DRY ${j.kind} h${j.hook} ${j.cut} ${j.sound}${j.tr ? ' tr' : ''}`); continue; }
  const args = ['play.mjs', j.kind, `--hook=${j.hook}`, `--cut=${j.cut}`, `--sound=${j.sound}`, ...(j.tr ? ['--lang=tr'] : [])];
  const s = Date.now();
  const r = spawnSync('node', args, { cwd: here, encoding: 'utf8', env: { ...process.env, ELEVENLABS_CACHE_ONLY: '1' }, maxBuffer: 1 << 26 });
  if (r.status === 0) { ok++; log(`OK   ${args.slice(1).join(' ')} (${Math.round((Date.now() - s) / 1000)}s)`); }
  else { fails.push(args.slice(1).join(' ')); log(`FAIL ${args.slice(1).join(' ')}: ${((r.stderr || '') + (r.stdout || '')).split('\n').filter(Boolean).slice(-3).join(' | ')}`); }
}
log(`--- done: ok ${ok}, skipped(already new) ${skip}, failed ${fails.length}, ${Math.round((Date.now() - t0) / 60000)} min`);
if (fails.length) log('FAILED: ' + fails.join('; '));
