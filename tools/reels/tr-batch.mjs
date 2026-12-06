// node tr-batch.mjs sudoku tubes ...   -> Turkish silent (S0) videos, hooks 1-3, long + short, out/<kind>/h<hook>-<cut>-tr/. Log: out/tr-batch.log
import fs from 'fs'; import path from 'path'; import { spawnSync } from 'child_process';
const here = path.dirname(new URL(import.meta.url).pathname.replace(/^\/(\w:)/, '$1'));
const log = (s) => { console.log(s); fs.appendFileSync(path.join(here, 'out', 'tr-batch.log'), s + '\n'); };
let ok = 0; const fails = [];
for (const kind of process.argv.slice(2)) for (const cut of ['long', 'short']) for (const hook of [1, 2, 3]) {
  const args = ['play.mjs', kind, `--hook=${hook}`, `--cut=${cut}`, '--sound=S0', '--lang=tr'];
  const r = spawnSync('node', args, { cwd: here, encoding: 'utf8', maxBuffer: 1 << 26 });
  const un = ((r.stdout || '').match(/UNTRANSLATED: .*/) || [''])[0];
  if (r.status === 0) { ok++; log(`OK   ${kind} h${hook} ${cut}${un ? '  ' + un : ''}`); } else { fails.push(`${kind} h${hook} ${cut}`); log(`FAIL ${kind} h${hook} ${cut}: ${((r.stderr || '') + (r.stdout || '')).split('\n').filter(Boolean).slice(-3).join(' | ')}`); }
}
log(`--- batch ${process.argv.slice(2).join(',')}: ok ${ok}, failed ${fails.length}`);
