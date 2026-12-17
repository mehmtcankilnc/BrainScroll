// "Gary waits": story reels. A character stuck in an everyday wait opens BrainScroll; the middle of the video is the app's REAL game footage.
//   node play.mjs lights --clean                 once: the game footage without captions -> out/lights/clean (Lights Out, the shortest 7-tap solution)
//   node gary.mjs elevator [--lang=en|tr] [stills]   episode 1 -> out/gary/elevator-<lang>/brainscroll_gary_elevator_<lang>.mp4
// The narrator is the owner's own ElevenLabs voice clone (settings override in NARRATOR below). The 2D art is drawn in gary.html (SVG, no AI video), so Gary looks the same in every episode.
import fs from 'node:fs';
import path from 'node:path';
import { spawnSync } from 'node:child_process';
import { pathToFileURL } from 'node:url';
import { here, mascotSvg, synthVoiceEleven, synth, mixAudio, renderVideo } from './lib.mjs';

const episode = process.argv[2] || 'elevator';
const lang = (process.argv.find((a) => a.startsWith('--lang=')) || '--lang=en').split('=')[1];
const stillsOnly = process.argv.includes('stills');
if (!['en', 'tr'].includes(lang) || episode !== 'elevator') throw new Error('usage: node gary.mjs elevator [--lang=en|tr] [stills]');

const NARRATOR = { voiceId: 'sZSLxYlNveTToXz5Nn20', model: 'eleven_multilingual_v2', stability: 0.55, similarity: 0.8, style: 0.15, speed: 0.95 };   // "Ben", the owner's clone
const out = path.join(here, 'out', 'gary', `${episode}-${lang}`);
fs.mkdirSync(out, { recursive: true });

// ---- the game footage: a slice of the real Lights Out reel (out/lights/clean), cut so the first tap is 0.5 s in ----
const cleanDir = path.join(here, 'out', 'lights', 'clean');
const cleanMp4 = path.join(cleanDir, 'brainscroll_lights_clean.mp4');
if (!fs.existsSync(cleanMp4)) throw new Error('render the game footage first: node play.mjs lights --clean');
const ctl = JSON.parse(fs.readFileSync(path.join(cleanDir, 'timeline.json'), 'utf8'));
const taps = ctl.data.taps.map((x) => x.t + ctl.t.phoneIn);          // video times of the taps
const SLICE_FROM = taps[0] - 0.5, LAST_TAP = taps[taps.length - 1], SLICE_LEN = +(LAST_TAP + 1.85 - SLICE_FROM).toFixed(2);   // ... until 1.85 s after the last tap (the result card is up)
const framesDir = path.join(here, 'out', 'gary', 'lights-frames');
if (!fs.existsSync(path.join(framesDir, '0001.jpg'))) {
  fs.mkdirSync(framesDir, { recursive: true });
  const r = spawnSync('ffmpeg', ['-y', '-v', 'error', '-ss', SLICE_FROM.toFixed(3), '-t', String(SLICE_LEN), '-i', cleanMp4, '-r', '30', '-q:v', '3', path.join(framesDir, '%04d.jpg')], { encoding: 'utf8' });
  if (r.status !== 0) throw new Error('frames failed: ' + r.stderr);
}
const nFrames = fs.readdirSync(framesDir).filter((f) => f.endsWith('.jpg')).length;
const gameWav = path.join(out, 'game.wav');
{ const r = spawnSync('ffmpeg', ['-y', '-v', 'error', '-ss', SLICE_FROM.toFixed(3), '-t', String(SLICE_LEN), '-i', path.join(cleanDir, 'audio.wav'), gameWav], { encoding: 'utf8' }); if (r.status !== 0) throw new Error('game audio failed: ' + r.stderr); }

// ---- the timeline (seconds) ----
const GAME_FROM = 11.0, GAME_TO = GAME_FROM + SLICE_LEN, EUREKA = GAME_FROM + (LAST_TAP + 0.1 - SLICE_FROM);
const T = { gameFrom: GAME_FROM, gameTo: GAME_TO, eureka: EUREKA, ding: GAME_TO + 0.2, doorsOpen: GAME_TO + 0.6, doorsClose: GAME_TO + 4.4, endStart: GAME_TO + 5.0 };
T.total = T.endStart + 3.0;

const TEXT = {
  en: {
    hook: 'STUCK IN AN ELEVATOR.<br><span class="y">12%</span> BATTERY.', min: 'Minute <span class="y">4</span>.', nosig: '<span class="r">No signal.</span>', off: 'Good thing it<br><span class="g">works offline</span>.',
    free: 'Sir, you\'re free.', more: '<span class="y">10 more seconds.</span>', tag: 'Brain games of every kind. One feed.', pill: 'Download on the App Store', pill2: 'Get it on Google Play',
    lines: { n1: 'Minute four.', n2: 'No signal.', n3: 'Good thing it works offline.', n4: 'He\'s still in there.' },
  },
  tr: {
    hook: 'ASANSÖRDE MAHSUR.<br>PİL <span class="y">%12</span>.', min: '<span class="y">4.</span> dakika.', nosig: '<span class="r">Sinyal yok.</span>', off: 'İyi ki<br><span class="g">çevrimdışı</span> çalışıyor.',
    free: 'Efendim, serbestsiniz.', more: '<span class="y">10 saniye daha.</span>', tag: 'Her türden zeka oyunu. Tek akış.', pill: 'App Store\'dan indir', pill2: 'Google Play\'den indir',
    lines: { n1: 'Dördüncü dakika.', n2: 'Sinyal yok.', n3: 'İyi ki çevrimdışı çalışıyor.', n4: 'Hâlâ içeride.' },
  },
}[lang];

// ---- sound: the narrator (voice clone) + a few synthetic effects + the game's own sound ----
const vd = await synthVoiceEleven(out, Object.entries(TEXT.lines).map(([id, text]) => ({ id, text })), NARRATOR);
const NARR = { n1: 2.0, n2: 5.4, n3: 7.7, n4: GAME_TO + 2.9 };
const fits = [['n1', 'n2'], ['n2', 'n3'], ['n3', 'tap']].map(([a, b]) => `${a} ${vd[a].toFixed(2)} s from ${NARR[a]} (next at ${b === 'tap' ? 8.5 : NARR[b]})`);
console.log('narration:', fits.join(' | '), `| n4 ${vd.n4.toFixed(2)} s from ${NARR.n4.toFixed(2)}, card at ${T.endStart.toFixed(2)}`);
if (NARR.n1 + vd.n1 > NARR.n2 || NARR.n2 + vd.n2 > NARR.n3 || NARR.n3 + vd.n3 > 10.0 || NARR.n4 + vd.n4 > T.endStart + 0.3) console.warn('WARNING: a narration line runs into the next beat');
const sounds = [
  { name: 'thunk', kind: 'thunk', midi: 38, dur: 0.6, vol: 0.7 }, { name: 'rustle', kind: 'whoosh', midi: 60, dur: 0.4, vol: 0.18 }, { name: 'beep', kind: 'boop', midi: 45, dur: 0.35, vol: 0.28 },
  { name: 'phonedown', kind: 'glide', midi: 55, dur: 0.5, vol: 0.2 }, { name: 'tap', kind: 'tick', midi: 80, dur: 0.15, vol: 0.55 }, { name: 'zoom', kind: 'whoosh', midi: 60, dur: 1.0, vol: 0.35, rising: true },
  { name: 'ding', kind: 'chime', midi: 79, dur: 1.4, vol: 0.5 }, { name: 'doors', kind: 'glide', midi: 48, dur: 0.9, vol: 0.28 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
];
const files = synth(out, { sounds });
const ev = [
  { file: files.thunk, at: 0.3, vol: 1 }, { file: path.join(out, 'n1.wav'), at: NARR.n1, vol: 1 }, { file: files.rustle, at: 2.0, vol: 1 },
  { file: files.beep, at: 5.4, vol: 1 }, { file: path.join(out, 'n2.wav'), at: NARR.n2 + 0.1, vol: 1 }, { file: files.phonedown, at: 7.2, vol: 1 },
  { file: path.join(out, 'n3.wav'), at: NARR.n3, vol: 1 }, { file: files.tap, at: 8.5, vol: 1 }, { file: files.zoom, at: 9.7, vol: 1 },
  { file: gameWav, at: GAME_FROM, vol: 1 }, { file: files.ding, at: T.ding, vol: 1 }, { file: files.doors, at: T.doorsOpen, vol: 1 }, { file: files.doors, at: T.doorsClose, vol: 1 },
  { file: path.join(out, 'n4.wav'), at: NARR.n4, vol: 1 }, { file: files.endchime, at: T.endStart + 0.1, vol: 1 },
];
mixAudio(out, ev, T.total);

const timeline = {
  t: T, frames: nFrames, framesUrl: pathToFileURL(framesDir).href + '/', pip: { x: 850, y: 36 },
  caps: [
    { from: 0.3, to: 2.0, html: TEXT.hook }, { from: 2.0, to: 5.0, html: TEXT.min }, { from: 5.0, to: 7.6, html: TEXT.nosig }, { from: 7.7, to: 9.9, html: TEXT.off },
    { from: T.doorsOpen + 0.9, to: T.doorsOpen + 2.1, html: TEXT.free }, { from: T.doorsOpen + 2.1, to: T.endStart - 0.2, html: TEXT.more },
  ],
  endTag: TEXT.tag, endPill: TEXT.pill, endPill2: TEXT.pill2,
};
fs.writeFileSync(path.join(out, 'timeline.json'), JSON.stringify(timeline, null, 1));
const stills = [0.2, 0.9, 1.8, 3.2, 6.0, 7.5, 8.6, 10.3, 11.5, 16, EUREKA + 0.3, T.ding + 0.1, T.doorsOpen + 1.4, T.doorsOpen + 3.0, T.endStart + 1.2];
await renderVideo({ out, pageFile: 'gary.html', init: ['initGary', timeline, mascotSvg()], total: T.total, mp4: path.join(out, `brainscroll_gary_${episode}_${lang}.mp4`), stills: stillsOnly ? stills : null });
