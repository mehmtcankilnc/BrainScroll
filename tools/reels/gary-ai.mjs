// Gary story reel, AI-video edition: two ElevenLabs/Kling clips around the app's REAL game footage.
//   node gary-ai.mjs [--lang=en|tr] [--clips=<folder with clipA_10s.mp4 and clipB_7s.mp4>]
// A (elevator, 10 s) -> real Lights Out footage (out/lights/clean, the shortest 7-tap solution) -> B (doors, 7 s) -> the app's own end card.
// Captions are burned in here (the AI clips are generated without any text); the narrator is the owner's voice clone (lines are cached in out/voice-cache).
import fs from 'node:fs';
import path from 'node:path';
import { spawnSync } from 'node:child_process';
import { here, synthVoiceEleven, synth, mixAudio } from './lib.mjs';

const flag = (k, d) => (process.argv.find((a) => a.startsWith(`--${k}=`)) || '').split('=')[1] || d;
const lang = flag('lang', 'en');
const clips = flag('clips', '');
const game = flag('game', 'lights');   // any kind rendered with: node play.mjs <kind> --clean
if (!['en', 'tr'].includes(lang) || !clips) throw new Error('usage: node gary-ai.mjs --clips=<folder> [--lang=en|tr]');
const A = path.join(clips, 'clipA_10s.mp4'), B = path.join(clips, 'clipB_7s_norail.mp4');
const TRS = flag('screen', '') === 'tr' || (lang === 'tr' && flag('screen', 'tr') === 'tr');   // Turkish game screen and end card (node play.mjs <kind> --clean --lang=tr first); --screen=en keeps the English screen
const cleanDir = path.join(here, 'out', game, TRS ? 'clean-tr' : 'clean'), CLEAN = path.join(cleanDir, `brainscroll_${game}_clean${TRS ? '_tr' : ''}.mp4`);
for (const f of [A, B, CLEAN]) if (!fs.existsSync(f)) throw new Error('missing ' + f);
const out = path.join(here, 'out', 'gary-ai', game, lang);
fs.mkdirSync(out, { recursive: true });
const run = (args) => { const r = spawnSync('ffmpeg', ['-y', '-v', 'error', ...args], { encoding: 'utf8' }); if (r.status !== 0) throw new Error('ffmpeg failed: ' + r.stderr); };

// ---- cut points ----
const ctl = JSON.parse(fs.readFileSync(path.join(cleanDir, 'timeline.json'), 'utf8'));
const taps = ctl.data.taps.map((x) => x.t + ctl.t.phoneIn), G_FROM = taps[0] - 0.5, G_LEN = +(taps[taps.length - 1] + 1.85 - G_FROM).toFixed(2);
const A2 = flag('a', 'old') === 'new';   // --a=new: the 7 s clip A made without the sandwich stranger (nothing to cut)
const A_SEGS = A2 ? [[0, 3.5], [3.5, 7.0]] : [[0, 2.3], [4.8, 9.2]], A_LEN = +A_SEGS.reduce((n, [a, b]) => n + b - a, 0).toFixed(2), CUT = A2 ? 1.8 : A_SEGS[0][1];   // the stretch 2.3-4.8 s is the sandwich stranger: cut
const B_LEN0 = 0, B_LEN = 7.0, END_LEN = 3.0, X1 = 0.4, X2 = 0.4, X3 = 0.3;
const gStart = A_LEN - X1, bStart = gStart + G_LEN - X2, endStart = bStart + B_LEN - X3, total = endStart + END_LEN;
console.log(`game footage ${G_FROM.toFixed(2)}+${G_LEN} s | game starts ${gStart.toFixed(2)}, B ${bStart.toFixed(2)}, end card ${endStart.toFixed(2)}, total ${total.toFixed(2)} s`);

const TEXT = {
  en: { hook: 'STUCK IN AN ELEVATOR.\n12% BATTERY.', min: 'Minute 4.', nosig: 'No signal.', off: 'Good thing it\nworks offline.', free: 'Sir, you\'re free.', more: 'One more puzzle.',
    lines: { n0: 'Stuck in an elevator.', n1: 'Minute four.', n2: 'No signal.', n3: 'Good thing it works offline.', n4: 'He\'s still in there.' } },
  tr: { hook: 'ASANSÖRDE MAHSUR.\nPİL %12.', min: '4. dakika.', nosig: 'Sinyal yok.', off: 'İyi ki çevrimdışı\nçalışıyor.', free: 'Efendim, serbestsiniz.', more: 'Bir bulmaca daha.',
    lines: { n0: 'Asansörde mahsur.', n1: 'Dördüncü dakika.', n2: 'Sinyal yok.', n3: 'İyi ki çevrimdışı çalışıyor.', n4: 'Bir bulmaca daha.' } },
}[lang];
const caps = [
  [0.3, A2 ? 1.7 : 2.2, TEXT.hook], ...(A2 ? [[1.8, 2.9, TEXT.min], [3.1, 4.5, TEXT.nosig], [4.7, A_LEN - 0.1, TEXT.off]] : [[CUT, CUT + 0.7, TEXT.min], [CUT + 0.8, CUT + 2.5, TEXT.nosig], [CUT + 2.7, A_LEN - 0.1, TEXT.off]]),
  [bStart + 2.5, bStart + 3.9, TEXT.free], [bStart + 3.9, bStart + B_LEN - 1.0, TEXT.more],
];

// ---- video ----
const draw = caps.map(([a, b, t], i) => { const f = path.join(out, `cap${i}.txt`); fs.writeFileSync(f, t, 'utf8'); return `drawtext=fontfile=../../shared/src/commonMain/composeResources/font/nunito_bold.ttf:textfile=${path.relative(here, f).replace(/\\/g, '/')}:expansion=none:text_align=center:fontsize=70:fontcolor=white:borderw=10:bordercolor=0x1B1B22:line_spacing=14:x=(w-text_w)/2:y=170:enable='between(t,${a.toFixed(2)},${b.toFixed(2)})'`; }).join(',');
const norm = 'fps=30,scale=1080:1920,setsar=1,format=yuv420p';
const fc = [
  ...A_SEGS.map(([a, b], i) => `[0:v]trim=${a}:${b},setpts=PTS-STARTPTS,${A2 ? '' : 'crop=972:1728:0:0,'}${norm}[as${i}]`), `[as0][as1]concat=n=2:v=1:a=0,fps=30,settb=1/30[a]`,
  `[1:v]trim=${G_FROM.toFixed(3)}:${(G_FROM + G_LEN).toFixed(3)},setpts=PTS-STARTPTS,${norm}[g]`,
  `[2:v]trim=0:${B_LEN},setpts=PTS-STARTPTS,${norm}[b]`,
  `[3:v]trim=${ctl.t.endStart.toFixed(3)}:${(ctl.t.endStart + END_LEN).toFixed(3)},setpts=PTS-STARTPTS,${norm}[e]`,
  `[a][g]xfade=transition=fade:duration=${X1}:offset=${gStart.toFixed(3)}[ag]`,
  `[ag][b]xfade=transition=fade:duration=${X2}:offset=${bStart.toFixed(3)}[agb]`,
  `[agb][e]xfade=transition=fade:duration=${X3}:offset=${endStart.toFixed(3)}[v0]`,
  `[v0]${draw}[v]`,
].join(';');
const silent = path.join(out, 'silent.mp4');
run(['-i', A, '-i', CLEAN, '-i', B, '-i', CLEAN, '-filter_complex', fc, '-map', '[v]', '-c:v', 'libx264', '-preset', 'medium', '-crf', '18', '-pix_fmt', 'yuv420p', '-r', '30', silent]);

// ---- audio: the clips' own ambience (quiet), the game's own sounds, the end chime, the narrator ----
const wav = (name, src, from, len) => { const f = path.join(out, name); run(['-ss', String(from), '-t', String(len), '-i', src, '-ar', '44100', '-ac', '2', f]); return f; };
const ambA = (() => { const f = path.join(out, 'ambA.wav'); run(['-i', A, '-filter_complex', A_SEGS.map(([a, b], i) => `[0:a]atrim=${a}:${b},asetpts=PTS-STARTPTS[s${i}]`).join(';') + ';[s0][s1]concat=n=2:v=0:a=1[o]', '-map', '[o]', '-ar', '44100', '-ac', '2', f]); return f; })(), ambB = wav('ambB.wav', B, 0, B_LEN);
const gameAudio = wav('game.wav', path.join(cleanDir, 'audio.wav'), G_FROM, G_LEN), endAudio = wav('end.wav', path.join(cleanDir, 'audio.wav'), ctl.t.endStart, END_LEN);
// owner's own clone sounded amateur -> professional library voices (EN: Tom Golden, TR: Kaan Vardar); override with --voice=<id>
// clip B's own audio had a voice saying something unwanted (Kling ignores 'no speech'): it is muted, these effects replace it
const sfx = synth(out, { sounds: [{ name: 'ding', kind: 'chime', midi: 79, dur: 1.4, vol: 0.5 }, { name: 'doors', kind: 'glide', midi: 48, dur: 0.9, vol: 0.28 }, { name: 'beep', kind: 'boop', midi: 45, dur: 0.35, vol: 0.3 }] });
const OWN = process.argv.includes('--own-voice');   // the owner's clone with its original settings (cached lines are reused); output gets an _ownvoice suffix
const NARRATOR = OWN ? { voiceId: 'sZSLxYlNveTToXz5Nn20', model: 'eleven_multilingual_v2', stability: 0.55, similarity: 0.8, style: 0.15, speed: 0.95 } : { voiceId: flag('voice', lang === 'en' ? 'Xv4gsuzOkxI2pl88nHVW' : 'bbnzyQpbvnDaCct77O9l'), model: 'eleven_multilingual_v2', stability: 0.5, similarity: 0.8, style: 0.2, speed: 1.0 };
const vd = await synthVoiceEleven(out, Object.entries(TEXT.lines).map(([id, text]) => ({ id, text })), NARRATOR);
console.log('narration lengths:', JSON.stringify(vd));
const ev = [
  { file: ambA, at: 0, vol: 0.9 }, { file: gameAudio, at: gStart, vol: 1 }, { file: sfx.ding, at: bStart + 1.9, vol: 1 }, { file: sfx.doors, at: bStart + 2.0, vol: 1 }, { file: sfx.beep, at: bStart + 5.9, vol: 1 }, { file: sfx.doors, at: bStart + 6.15, vol: 1 }, { file: endAudio, at: endStart, vol: 1 },
  { file: path.join(out, 'n0.wav'), at: 0.05, vol: 1 }, { file: path.join(out, 'n1.wav'), at: A2 ? 1.8 : CUT - 0.3, vol: 1 }, { file: path.join(out, 'n2.wav'), at: A2 ? 3.4 : CUT + 1.25, vol: 1 }, { file: path.join(out, 'n3.wav'), at: A2 ? 4.8 : CUT + 2.7, vol: 1 },
  { file: path.join(out, 'n4.wav'), at: bStart + 4.1, vol: 1 },
];
mixAudio(out, ev, total);
const final = path.join(out, `brainscroll_gary_ai_${game}_${lang}${A2 ? '_v2' : ''}${TRS ? '_trscreen' : ''}${OWN ? '_ownvoice' : ''}.mp4`);
run(['-i', silent, '-i', path.join(out, 'audio.wav'), '-map', '0:v', '-map', '1:a', '-c:v', 'copy', '-c:a', 'aac', '-b:a', '192k', '-movflags', '+faststart', '-shortest', final]);
console.log('done:', final);
