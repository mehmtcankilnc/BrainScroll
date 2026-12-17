// Shared steps of every reel: voice (kokoro), sound effects, audio mix, frame render and mp4.
// build.mjs (target number) and promo.mjs (app promo) both use this.
import { spawnSync, spawn } from 'node:child_process';
import { createRequire } from 'node:module';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';
import { createHash } from 'node:crypto';

export const here = path.dirname(fileURLToPath(import.meta.url));
export const FPS = 30;
// `npm install` in this folder; PLAYWRIGHT_MODULE can point to another install of playwright.
const { chromium } = createRequire(import.meta.url)(process.env.PLAYWRIGHT_MODULE || 'playwright');
const PYTHON = process.env.PYTHON || (process.platform === 'win32' ? 'python' : 'python3');

/** The app's mascot, read from the app's docs folder. */
export function mascotSvg() {
  return fs.readFileSync(path.join(here, '..', '..', 'docs', 'assets', 'logo-mascot-draft.svg'), 'utf8');
}

/** Voice lines -> out/<id>.wav. Returns { id: seconds }. lines: [{ id, text }] */
export function synthVoice(out, lines, { voice = 'af_heart', speed = 1.28 } = {}) {
  fs.writeFileSync(path.join(out, 'voice.json'), JSON.stringify({ voice, speed, lines }, null, 1));
  const r = spawnSync(PYTHON, [path.join(here, 'tts.py'), path.join(out, 'voice.json'), out], { encoding: 'utf8' });
  if (r.status !== 0) throw new Error('tts failed: ' + r.stderr);
  process.stdout.write(r.stdout);
  return JSON.parse(fs.readFileSync(path.join(out, 'durations.json'), 'utf8'));
}

/**
 * Voice lines -> out/<id>.wav with a human-sounding cloud voice (ElevenLabs). Returns { id: seconds }. lines: [{ id, text }]
 * The key is read from the ELEVENLABS_API_KEY environment variable or from the first line of tools/reels/.elevenlabs-key (git-ignored).
 * Settings (voice, model, feel) come from tools/reels/eleven.json. Every line is cached by its text and settings in out/voice-cache, so a
 * re-render never pays twice. ELEVENLABS_MOCK=1 makes silent stand-ins of a believable length to test timing without a key.
 * Only the text of the lines is sent to ElevenLabs.
 */
export async function synthVoiceEleven(out, lines, override = {}) {
  // override: settings that replace eleven.json for this call only (the Gary story reels use the owner's own voice clone)
  const cfg = { voiceId: 'XrExE9yKIg1WjnnlVkGX', model: 'eleven_multilingual_v2', stability: 0.4, similarity: 0.75, style: 0.35, speed: 1.0, ...JSON.parse(fs.existsSync(path.join(here, 'eleven.json')) ? fs.readFileSync(path.join(here, 'eleven.json'), 'utf8') : '{}'), ...override };
  const mock = process.env.ELEVENLABS_MOCK === '1';
  let key = process.env.ELEVENLABS_API_KEY;
  const keyFile = path.join(here, '.elevenlabs-key');
  if (!key && fs.existsSync(keyFile)) key = fs.readFileSync(keyFile, 'utf8').split(/\r?\n/)[0].trim();
  if (!key && !mock) throw new Error('No ElevenLabs key: put it in tools/reels/.elevenlabs-key (one line) or set ELEVENLABS_API_KEY. ELEVENLABS_MOCK=1 tests the timing with silence.');
  const cache = path.join(here, 'out', 'voice-cache');
  fs.mkdirSync(cache, { recursive: true });
  const durations = {};
  for (const { id, text } of lines) {
    const wav = path.join(out, id + '.wav');
    if (mock) {
      const secs = 0.35 + text.length * 0.062;
      const r = spawnSync('ffmpeg', ['-y', '-v', 'error', '-f', 'lavfi', '-i', `anullsrc=r=44100:cl=stereo`, '-t', secs.toFixed(3), wav]);
      if (r.status !== 0) throw new Error('mock voice failed');
    } else {
      const hash = createHash('sha1').update(JSON.stringify([text, cfg.voiceId, cfg.model, cfg.stability, cfg.similarity, cfg.style, cfg.speed])).digest('hex').slice(0, 16);
      const cached = path.join(cache, `${hash}.v2.wav`);           // v2: de-essed (the "s" of the voice hissed)
      const mp3 = path.join(cache, `${hash}.mp3`);
      if (!fs.existsSync(cached)) {
        if (!fs.existsSync(mp3)) {
        if (process.env.ELEVENLABS_CACHE_ONLY === '1') throw new Error('CACHE_MISS (no ElevenLabs call): ' + text.slice(0, 60));
        const res = await fetch(`https://api.elevenlabs.io/v1/text-to-speech/${cfg.voiceId}?output_format=mp3_44100_128`, {
          method: 'POST', headers: { 'xi-api-key': key, 'Content-Type': 'application/json' },
          body: JSON.stringify({ text, model_id: cfg.model, voice_settings: { stability: cfg.stability, similarity_boost: cfg.similarity, style: cfg.style, use_speaker_boost: true, speed: cfg.speed } }),
        });
        if (!res.ok) throw new Error(`ElevenLabs ${res.status}: ${(await res.text()).slice(0, 300)}`);
        fs.writeFileSync(mp3, Buffer.from(await res.arrayBuffer()));
        }
        // trim the silence before and after the words so the line starts exactly when we say so; take the harsh "s" down (de-esser) and
        // keep nothing above 10 kHz, where a phone speaker only makes hiss
        const r = spawnSync('ffmpeg', ['-y', '-v', 'error', '-i', mp3, '-af', 'silenceremove=start_periods=1:start_threshold=-45dB:start_silence=0.03,areverse,silenceremove=start_periods=1:start_threshold=-45dB:start_silence=0.12,areverse,deesser=i=0.8:m=0.8:f=0.5,lowpass=f=10000', '-ar', '44100', '-ac', '2', cached]);
        if (r.status !== 0) throw new Error('voice convert failed');
      }
      fs.copyFileSync(cached, wav);
    }
    const p = spawnSync('ffprobe', ['-v', 'error', '-show_entries', 'format=duration', '-of', 'csv=p=0', wav], { encoding: 'utf8' });
    durations[id] = parseFloat(p.stdout);
  }
  fs.writeFileSync(path.join(out, 'durations.json'), JSON.stringify(durations, null, 1));
  return durations;
}

/** Sound effects and a music bed from synth.py. spec: { sounds: [{ name, kind, midi, dur, vol }], music: { name, seconds, bpm, root, mode, seed, vol } }. Returns { name: file }. */
export function synth(out, spec) {
  fs.writeFileSync(path.join(out, 'synth.json'), JSON.stringify(spec));
  const r = spawnSync(PYTHON, [path.join(here, 'synth.py'), path.join(out, 'synth.json'), out], { encoding: 'utf8' });
  if (r.status !== 0) throw new Error('synth failed: ' + r.stderr);
  const files = {};
  for (const s of spec.sounds || []) files[s.name] = path.join(out, s.name + '.wav');
  if (spec.music) files[spec.music.name] = path.join(out, spec.music.name + '.wav');
  return files;
}

/** Short sine blips. specs: { name: [frequency, seconds, volume] }. Returns { name: file }. */
export function makeTones(out, specs) {
  const files = {};
  for (const [name, [freq, d, vol]] of Object.entries(specs)) {
    const f = path.join(out, `sfx_${name}.wav`);
    const rr = spawnSync('ffmpeg', ['-y', '-v', 'error', '-f', 'lavfi', '-i', `sine=frequency=${freq}:duration=${d}:sample_rate=44100`, '-af', `afade=t=in:d=0.004,afade=t=out:st=${(d * 0.35).toFixed(3)}:d=${(d * 0.65).toFixed(3)},volume=${vol}`, f]);
    if (rr.status !== 0) throw new Error('sfx failed');
    files[name] = f;
  }
  return files;
}

/** Mixes audio files at given times into out/audio.wav. events: [{ file, at (s), vol }] */
export function mixAudio(out, events, total) {
  const args = ['-y', '-v', 'error'];
  events.forEach((e) => args.push('-i', e.file));
  const chains = events.map((e, i) => `[${i}:a]aformat=sample_rates=44100:channel_layouts=stereo,adelay=${Math.round(e.at * 1000)}|${Math.round(e.at * 1000)},volume=${e.vol}[a${i}]`);
  const mix = `${events.map((_, i) => `[a${i}]`).join('')}amix=inputs=${events.length}:normalize=0:dropout_transition=0,apad=whole_dur=${total.toFixed(3)},atrim=0:${total.toFixed(3)},alimiter=limit=0.95[m]`;
  args.push('-filter_complex', chains.join(';') + ';' + mix, '-map', '[m]', '-ar', '44100', '-ac', '2', path.join(out, 'audio.wav'));
  const r = spawnSync('ffmpeg', args, { encoding: 'utf8' });
  if (r.status !== 0) throw new Error('mix failed: ' + r.stderr);
  console.log('audio mixed');
}

/**
 * Draws the page frame by frame (window.render(t)) and encodes out/audio.wav with it into an mp4.
 * pageFile: html next to this file. init: [functionName, ...args] called once after load.
 * stills: array of times -> PNGs in `out` instead of a video.
 */
export async function renderVideo({ out, pageFile, init, total, mp4, stills = null }) {
  // CHROMIUM_PATH: an already installed Chromium (for example ms-playwright/chromium-XXXX/chrome-win64/chrome.exe), so no browser download is needed.
  const browser = await chromium.launch({ args: ['--no-sandbox', '--font-render-hinting=none'], executablePath: process.env.CHROMIUM_PATH || undefined });
  const page = await browser.newPage({ viewport: { width: 1080, height: 1920 }, deviceScaleFactor: 1 });
  page.on('pageerror', (e) => { console.error('page error:', e.message); process.exitCode = 1; });
  await page.goto(pathToFileURL(path.join(here, pageFile)).href);
  await page.evaluate(() => document.fonts.ready);
  await page.evaluate(([fn, ...args]) => window[fn](...args), init);
  await page.evaluate(() => document.fonts.ready);

  if (stills) {
    for (const [i, t] of stills.entries()) {
      await page.evaluate((tt) => window.render(tt), t);
      await page.screenshot({ path: path.join(out, `still_${i}_${t.toFixed(2)}.png`) });
    }
    { const un = await page.evaluate(() => [...(window.UNTR || [])]); if (un.length) console.log('UNTRANSLATED: ' + JSON.stringify(un)); }
    await browser.close();
    console.log('stills written to', out);
    return;
  }

  const ff = spawn('ffmpeg', ['-y', '-v', 'error', '-f', 'image2pipe', '-c:v', 'mjpeg', '-framerate', String(FPS), '-i', 'pipe:0', '-i', path.join(out, 'audio.wav'),
    '-c:v', 'libx264', '-preset', 'medium', '-crf', '18', '-pix_fmt', 'yuv420p', '-r', String(FPS), '-c:a', 'aac', '-b:a', '192k', '-movflags', '+faststart', '-shortest', mp4], { stdio: ['pipe', 'inherit', 'inherit'] });
  const done = new Promise((res) => ff.on('close', res));
  const frames = Math.ceil(total * FPS);
  const t0 = Date.now();
  for (let i = 0; i < frames; i++) {
    await page.evaluate((tt) => window.render(tt), i / FPS);
    const buf = await page.screenshot({ type: 'jpeg', quality: 95 });
    if (!ff.stdin.write(buf)) await new Promise((res) => ff.stdin.once('drain', res));
    if (i % 120 === 0) console.log(`frame ${i}/${frames}`);
  }
  ff.stdin.end();
  { const un = await page.evaluate(() => [...(window.UNTR || [])]); if (un.length) console.log('UNTRANSLATED: ' + JSON.stringify(un)); }
  const code = await done;
  await browser.close();
  console.log(`done in ${((Date.now() - t0) / 1000).toFixed(0)} s, ffmpeg exit ${code}: ${mp4}`);
}

/** Slows a voice line (a wav made by synthVoiceEleven) down to `tempo` (0.82 = 18% slower) without spending credits. Returns the new duration in seconds. */
export function slowVoiceLine(wav, tempo) {
  const tmp = wav.replace(/\.wav$/, '.slow.wav');
  const r = spawnSync('ffmpeg', ['-y', '-v', 'error', '-i', wav, '-af', `atempo=${tempo}`, tmp]);
  if (r.status !== 0) throw new Error('slowing the voice line failed');
  fs.renameSync(tmp, wav);
  const p = spawnSync('ffprobe', ['-v', 'error', '-show_entries', 'format=duration', '-of', 'csv=p=0', wav], { encoding: 'utf8' });
  return parseFloat(p.stdout);
}
