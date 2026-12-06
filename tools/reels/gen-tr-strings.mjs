// Builds tr-strings.js: English app string -> Turkish app string (same keys in values/ and values-tr/), used by play.html for --lang=tr screens.
import fs from 'fs';
const dir = '../../shared/src/commonMain/composeResources/';
const read = (f) => { const m = {}; for (const x of fs.readFileSync(dir + f, 'utf8').matchAll(/<string name="([^"]+)"[^>]*>([\s\S]*?)<\/string>/g)) m[x[1]] = x[2].replace(/\'/g, "'").replace(/\\"/g, '"').replace(/\n/g, '\n').replace(/&amp;/g, '&').replace(/&lt;/g, '<').replace(/&gt;/g, '>').replace(/\u([0-9a-fA-F]{4})/g, (_, h) => String.fromCharCode(parseInt(h, 16))); return m; };
const en = read('values/strings.xml'), trk = read('values-tr/strings.xml');
const exact = {}, pat = [];
for (const k of Object.keys(en)) {
  if (k.startsWith('a11y_') || !trk[k] || en[k] === trk[k]) continue;
  if (/%\d?\$?[sd]/.test(en[k])) pat.push([en[k], trk[k]]); else if (!(en[k] in exact)) exact[en[k]] = trk[k];
}
fs.writeFileSync('tr-strings.js', `const TR_EXACT = ${JSON.stringify(exact)};\nconst TR_PAT = ${JSON.stringify(pat)};\n`);
console.log(Object.keys(exact).length, 'exact,', pat.length, 'patterns');
