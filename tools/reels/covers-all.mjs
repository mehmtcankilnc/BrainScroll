// Covers for every game: covers/<kind>_en.png and _tr.png (title = hook 1, white line + yellow line, the app screen under it).
// node covers-all.mjs [kind ...] [--force]   existing covers are kept unless --force. Needs out/caps-dump (REELS_DUMP) for the English hook and out/<kind>/h1-long-tr/timeline.json for the Turkish one.
// The picture is the clean still (no captions) just before the result card: the third from last still of play.mjs. Preview with the grid safe band: out/cv/preview_<name>.png
import fs from 'fs'; import path from 'path'; import { spawnSync } from 'child_process'; import { createRequire } from 'module';
const { chromium } = createRequire(import.meta.url)('playwright');
const here = path.dirname(new URL(import.meta.url).pathname.replace(/^\/(\w:)/, '$1'));
const force = process.argv.includes('--force');
const all = fs.readdirSync(path.join(here, 'out', 'caps-dump')).map((f) => f.split('-h')[0]).filter((k, i, a) => a.indexOf(k) === i);
const kinds = process.argv.slice(2).filter((a) => !a.startsWith('--')); const todo = kinds.length ? kinds : all;
const playMt = fs.statSync(path.join(here, 'play.html')).mtimeMs;
const stillOf = (kind, tr) => {
  const dir = path.join(here, 'out', kind, tr ? 'clean-tr' : 'clean');
  const list = () => (fs.existsSync(dir) ? fs.readdirSync(dir).filter((f) => /^still_\d+_/.test(f)).sort((a, b) => +a.split('_')[1] - +b.split('_')[1]) : []);
  let l = list();
  if (!l.length || fs.statSync(path.join(dir, l[0])).mtimeMs < playMt) {
    const r = spawnSync('node', ['play.mjs', kind, 'stills', '--clean', '--cover', ...(tr ? ['--lang=tr'] : [])], { cwd: here, encoding: 'utf8', env: process.env });
    if (r.status !== 0) throw new Error(`stills ${kind} ${tr ? 'tr' : 'en'}: ` + (r.stderr || '').split('\n').slice(-4).join(' '));
    l = list();
  }
  return path.join(dir, kind === 'wordrage' ? l[l.length - 1] : l[l.length - (Number(process.env.CIDX) || 3)]);
};
const lines = (html) => {
  let parts = html.split(/<br\s*\/?>/i).map((x) => x.replace(/<[^>]+>/g, '').replace(/\s+/g, ' ').trim()).filter(Boolean);
  if (parts.length === 1) { const w = parts[0].split(' '); if (w.length > 2) { let best = 1, bd = 1e9; for (let i = 1; i < w.length; i++) { const d = Math.abs(w.slice(0, i).join(' ').length - w.slice(i).join(' ').length); if (d < bd) { bd = d; best = i; } } parts = [w.slice(0, best).join(' '), w.slice(best).join(' ')]; } }
  return parts.length > 2 ? [parts[0], parts.slice(1).join(' ')] : parts;
};
const browser = await chromium.launch({ args: ['--no-sandbox'], executablePath: process.env.CHROMIUM_PATH || undefined });
const page = await browser.newPage({ viewport: { width: 1080, height: 1920 } });
const font = (w, f) => `@font-face{font-family:N;font-weight:${w};src:url('file:///${path.join(here, '..', '..', 'shared/src/commonMain/composeResources/font', f).split(path.sep).join('/')}')}`;
fs.mkdirSync(path.join(here, 'covers'), { recursive: true }); fs.mkdirSync(path.join(here, 'out', 'cv'), { recursive: true });
const made = [];
for (const kind of todo) for (const tr of [false, true]) {
  const name = `${kind}_${tr ? 'tr' : 'en'}.png`, outp = path.join(here, 'covers', name);
  if (fs.existsSync(outp) && !force) continue;
  let hook;
  try { hook = tr ? JSON.parse(fs.readFileSync(path.join(here, 'out', kind, 'h1-long-tr', 'timeline.json'), 'utf8')).caps[0].html : JSON.parse(fs.readFileSync(path.join(here, 'out', 'caps-dump', `${kind}-h1-long.json`), 'utf8'))[0]; } catch (e) { console.log('skip', name, e.message); continue; }
  const L = lines(hook), still = stillOf(kind, tr).split(path.sep).join('/');
  const html = `<html><head><style>${font(700, 'nunito_bold.ttf')}*{margin:0}body{width:1080px;height:1920px;background:#121212;position:relative;overflow:hidden;font-family:N}
#t{position:absolute;left:60px;width:960px;top:300px;text-align:center;font-weight:700;line-height:1.16;letter-spacing:-1px}#t div{white-space:nowrap}#t div:first-child{color:#fff}#t div:not(:first-child){color:#FFC93C}
#p{position:absolute;left:160px;top:620px;width:760px;height:1300px;overflow:hidden;border-radius:52px 52px 0 0}#p img{position:absolute;width:${1080 * 760 / 610}px;left:${-235 * 760 / 610}px;top:${-426 * 760 / 610}px}</style></head>
<body><div id="t">${L.map((x) => `<div>${x.replace(/</g, '&lt;')}</div>`).join('')}</div><div id="p"><img src="file:///${still}"></div></body></html>`;
  fs.writeFileSync(path.join(here, 'out', 'cv', 'cover.html'), html);
  await page.goto('file:///' + path.join(here, 'out', 'cv', 'cover.html').split(path.sep).join('/')); await page.evaluate(() => document.fonts.ready);
  await page.evaluate(() => { const t = document.getElementById('t'); let fs = 112; t.style.fontSize = fs + 'px'; while (fs > 60 && [...t.children].some((d) => d.scrollWidth > 960 || d.getBoundingClientRect().width > 960)) { fs -= 2; t.style.fontSize = fs + 'px'; } });
  await page.screenshot({ path: outp });
  spawnSync('ffmpeg', ['-v', 'error', '-y', '-i', outp, '-vf', 'drawbox=x=0:y=240:w=1080:h=3:color=red@0.9:t=fill,drawbox=x=0:y=1680:w=1080:h=3:color=red@0.9:t=fill', path.join(here, 'out', 'cv', 'preview_' + name)]);
  made.push(name); console.log('cover', name, L.join(' / '));
}
await browser.close(); console.log('made', made.length);
