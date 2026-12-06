// Safe-area test clip: grid with y labels, estimated UI zones (red) and the planned layout boxes (green).
// node safe-test.mjs  ->  out/safe-test/brainscroll_safe_test.mp4 (+ .png)
import { chromium } from 'playwright';
import { mkdirSync, writeFileSync } from 'fs';
import { execFileSync } from 'child_process';
const out = 'out/safe-test'; mkdirSync(out, { recursive: true });
let lines = '', labels = '';
for (let y = 0; y <= 1900; y += 100) {
  lines += `<div style="position:absolute;left:0;top:${y}px;width:1080px;height:2px;background:#ffffff${y % 500 === 0 ? '88' : '33'}"></div>`;
  labels += `<div style="position:absolute;left:8px;top:${y + 4}px;font:700 26px sans-serif;color:#fff">y ${y}</div><div style="position:absolute;right:8px;top:${y + 4}px;font:700 26px sans-serif;color:#fff">y ${y}</div>`;
}
for (let x = 100; x < 1080; x += 100) lines += `<div style="position:absolute;top:0;left:${x}px;width:2px;height:1920px;background:#ffffff22"></div><div style="position:absolute;top:960px;left:${x + 4}px;font:700 22px sans-serif;color:#fff9">x${x}</div>`;
const red = (l, t, w, h, name) => `<div style="position:absolute;left:${l}px;top:${t}px;width:${w}px;height:${h}px;background:#ff2a2a44;border:3px solid #ff4a4a;color:#ffb0b0;font:700 28px sans-serif;display:flex;align-items:center;justify-content:center;text-align:center">${name}</div>`;
const green = (l, t, w, h, name) => `<div style="position:absolute;left:${l}px;top:${t}px;width:${w}px;height:${h}px;background:#3cff7a1c;border:4px solid #3cff7a;color:#9dffbd;font:700 32px sans-serif;display:flex;align-items:center;justify-content:center;text-align:center">${name}</div>`;
const html = `<html><body style="margin:0;width:1080px;height:1920px;background:#121212;position:relative;overflow:hidden">${lines}
${red(0, 120, 1080, 95, 'GUESSED: top search bar y120-215')}
${red(840, 890, 240, 530, 'GUESSED: right buttons<br>x840+ y890-1420')}
${red(0, 1500, 1080, 420, 'GUESSED: user, caption, comment y1500+')}
${green(60, 236, 960, 160, 'CAPTION y236-396 (2 lines)')}
${green(245, 436, 590, 1042, 'PHONE x245-835 y436-1478')}
${green(72, 250, 618 * 0 + 936 * 0.66, 1664 * 0.66, '')}
${labels}</body></html>`;
writeFileSync(`${out}/safe-test.html`, html);
const b = await chromium.launch({ executablePath: process.env.CHROMIUM_PATH });
const p = await b.newPage({ viewport: { width: 1080, height: 1920 } });
await p.setContent(html); await p.screenshot({ path: `${out}/brainscroll_safe_test.png` }); await b.close();
execFileSync('ffmpeg', ['-y', '-loop', '1', '-i', `${out}/brainscroll_safe_test.png`, '-f', 'lavfi', '-i', 'anullsrc=r=44100:cl=stereo', '-t', '8', '-r', '30', '-c:v', 'libx264', '-pix_fmt', 'yuv420p', '-c:a', 'aac', '-shortest', `${out}/brainscroll_safe_test.mp4`], { stdio: 'ignore' });
console.log('done', out);
