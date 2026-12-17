// Builds the game reels: Ball Slide, Mini Nonogram and Topic Groups, played in the app's own screens (see PLAN-oyun-reelleri.md).
//   node play.mjs ballslide|nonogram|topics            full video   -> out/<kind>/brainscroll_<kind>.mp4
//   node play.mjs ballslide|nonogram|topics stills     a few PNG stills
// The screens in play.html follow the app's code (ui/<game>/*Page.kt). The boards are the app's hard level.
import { TR_CAPS, trCaps } from './tr-caps.mjs';
import fs from 'node:fs';
import { spawnSync } from 'node:child_process';
import path from 'node:path';
import { here, FPS, mascotSvg, synthVoice, synthVoiceEleven, slowVoiceLine, synth, mixAudio, renderVideo } from './lib.mjs';
import { slide as ballPath } from './ballslide.mjs';
import { lineClues, deduce } from './nonogram.mjs';

import { layout as tubesLayout, solve as tubesSolve, poured as tubesPoured, isSolved as tubesSolved, REEL_SEED as TUBES_SEED } from './tubes.mjs';
import { generate as untangleBoard, plan as untanglePlan, crossingPairs as untangleCrossings, REEL_SEED as UNTANGLE_SEED } from './untangle.mjs';
import { generate as laserBoard, bestOrder as laserOrder, solutions as laserSolutions, trace as laserTrace, turned as laserTurned, litCount as laserLit, REEL_SEED as LASER_SEED } from './lasers.mjs';

const kind = process.argv[2];
const stillsOnly = process.argv.includes('stills');
import { generate as sudokuBoard, singlesOrder as sudokuOrder, candidates as sudokuCands, PEERS as SUDOKU_PEERS, REEL_SEED as SUDOKU_SEED } from './sudoku.mjs';
import { solutions as queensSolutions, REEL_LOCKED as QUEENS_LOCKED, SIZE as QUEENS_SIZE } from './queens.mjs';
import { generate as hanoiGenerate, REEL_SEED as HANOI_SEED } from './hanoi.mjs';
import { generate as pipesGenerate, rotate as pipesRotate, isSolved as pipesSolved, REEL_SEED as PIPES_SEED } from './pipes.mjs';
import { generate as msGenerate, isTrue as msIsTrue, winningMoves as msWinning, text as msText, REEL_SEED as MS_SEED } from './matchsticks.mjs';
import { generate as fruitGenerate, readValues as fruitRead, EMOJI as FRUIT_EM, REEL_SEED as FRUIT_SEED } from './fruit.mjs';
import { generate as targetGenerate, label as targetLabel, REEL_SEED as TARGET_SEED } from './target.mjs';
import { generate as arrowsGenerate, clearOrder as arrowsClear, free as arrowsFree, REEL_SEED as ARROWS_SEED } from './arrows.mjs';
import { layout as memLayout, play as memPlay, REEL_SEED as MEM_SEED } from './memory.mjs';
import { generate as tentsGenerate, solutions as tentsSolutions, deduce as tentsDeduce, solvesByLogic as tentsByLogic, REEL_SEED as TENTS_SEED } from './tents.mjs';
import { play as wordPlay, evaluate as wordEval, usesHints as wordUsesHints, listsOf as wordLists, VALID as WORD_VALID, REEL_ANSWER as WORD_ANSWER } from './wordle.mjs';
import { generate as flowGenerate, search as flowSearch, REEL_SEED as FLOW_SEED } from './flow.mjs';
import { generate as fenceGenerate, geometry as fenceGeometry, isSolved as fenceSolved, REEL_SEED as FENCE_SEED } from './fences.mjs';
import { generate as mirrorGenerate, fillCells as mirrorFill, target as mirrorTarget, paintedTarget as mirrorPainted, isGiven as mirrorGiven, REEL_SEED as MIRROR_SEED } from './mirror.mjs';
import { generate as codeGenerate, play as codePlay, candidates as codeCandidates, feedback as codeFeedback, REEL_SEED as CODE_SEED, OPENER as CODE_OPENER } from './codebreaker.mjs';
import { generate as slideGenerate, solveSteps as slideSolve, toTaps as slideTaps, isSolved as slideIsSolved, distance as slideDistance, REEL_SEED as SLIDE_SEED } from './slide.mjs';
import { generate as rectGenerate, solve as rectSolve, playOrder as rectOrder, cellsOf as rectCells, REEL_SEED as RECT_SEED } from './rects.mjs';
import { generate as jigsawBoard, singlesOrder as jigsawOrder, unitsOf as jigsawUnits, REEL_SEED as JIGSAW_SEED } from './jigsaw.mjs';
import { generate as blockGenerate, shortest as blockShortest, range as blockRange, isSolved as blockSolved, REEL_SEED as BLOCK_SEED } from './blockout.mjs';
import { pattern as flashPattern, nearMiss as flashNearMiss, showMillis as flashShow, tilesIn as flashTiles, SIZE as FLASH_SIZE, REEL_SEED as FLASH_SEED } from './flash.mjs';
import { scramble as lightsScramble, allSolutions as lightsAll, shortest as lightsShortest, press as lightsPress, REEL_SEED as LIGHTS_SEED, SIZE as LIGHTS_SIZE, TAPS as LIGHTS_TAPS } from './lights.mjs';
import { generate as axisGenerate, certainOrder as axisOrder, solutions as axisSolutions, isSolved as axisSolved, REEL_SEED as AXIS_SEED } from './axis.mjs';
import { run as cubeRun, isCorner as cubeIsCorner, fold as cubeFold, REEL_SEED as CUBE_SEED, OPTIONS as CUBE_OPTIONS, ROUNDS as CUBE_ROUNDS } from './cube.mjs';
import { sequence as seqSequence, steps as seqSteps, play as seqPlay, noteIndex as seqNote, REEL_SEED as SEQ_SEED, BUTTONS as SEQ_BUTTONS, STEP_MS as SEQ_STEP } from './colorseq.mjs';
import { generate as crossGenerate, playOrder as crossPlay, solve as crossSolve, isSolved as crossSolved, conflicts as crossConflicts, REEL_SEED as CROSS_SEED } from './cross.mjs';
import { generate as loneGenerate, solutions as loneSolutions, isSolved as loneSolved, touching as loneTouching, neighbours as loneNeighbours, REEL_SEED as LONE_SEED } from './lone.mjs';
import { RULES as ODD_RULES } from './odd.mjs';
import { run as oddRun, REEL_SEED as ODD_SEED, ROUNDS as ODD_ROUNDS } from './odd.mjs';
import { generate as glGenerate, playOrder as glPlay, solutions as glSolutions, isSolved as glSolved, conflicts as glConflicts, links as glLinks, REEL_SEED as GL_SEED } from './gl.mjs';
import { generate as lampGenerate, playOrder as lampPlay, solutions as lampSolutions, isSolved as lampSolved, clashing as lampClash, REEL_SEED as LAMP_SEED } from './lamps.mjs';
import { generate as binGenerate, playOrder as binPlay, solutions as binSolutions, conflicts as binConflicts, isSolved as binSolved, REEL_SEED as BIN_SEED } from './bin.mjs';
import { generate as minesGenerate, playByLogic as minesPlay, neighbors as minesNeighbors, REEL_SEED as MINES_SEED, FIRST as MINES_FIRST, ROWS as MINES_ROWS, COLS as MINES_COLS, MINES as MINES_COUNT } from './mines.mjs';
import { boardOfDay as lineBoardOfDay, count as lineCount, solve as lineSolve, weekday as lineWeekday } from './line.mjs';
const LINE_DAY = 20736;          // a Saturday: the 7 x 7 board of the week
const HOOKED = ['lasers', 'untangle', 'nonogram', 'tubes', 'topics', 'ballslide', 'sudoku', 'queens', 'hanoi', 'pipes', 'matchsticks', 'line', 'fruit', 'target', 'arrows', 'memory', 'tents', 'word', 'colorflow', 'fences', 'mirror', 'codebreaker', 'slide', 'rectangles', 'jigsaw', 'blockout', 'flashgrid', 'mines', 'zerosones', 'lamps', 'greaterless', 'oddone', 'promo', 'promo2', 'minesrage', 'wordrage', 'lonenumber', 'crosssum', 'colorseq', 'cubefold', 'axissum', 'lights', 'exitpath', 'findcountry', 'whichcountry', 'findcapital', 'letterswap', 'wordladder', 'wordhunt', 'anglesense', 'fillratio', 'dotcount'];                  // reels with hook variants, cuts and a voice
if (!['ballslide', 'nonogram', 'topics', ...HOOKED].includes(kind)) throw new Error('usage: node play.mjs ballslide|nonogram|topics|lasers|untangle|tubes [stills] [--hook=1|2|3] [--cut=long|short] [--sound=S0|S1]');
// hook variants (docs/oyun-reelleri-plan.md): the body of a reel is the same, the first seconds (the caption) change; long cut = Instagram, short cut = TikTok
const flag = (k, d) => (process.argv.find((a) => a.startsWith(`--${k}=`)) || '').split('=')[1] || d;
const hook = Number(flag('hook', 1)), cut = flag('cut', 'long'), soundMode = flag('sound', 'S0');
if (![1, 2, 3, ...(kind === 'promo' ? [4] : [])].includes(hook) || !['long', 'short'].includes(cut) || !['S0', 'S1', 'S2'].includes(soundMode)) throw new Error('--hook=1|2|3 --cut=long|short --sound=S0|S1|S2 (S2 = human voice, needs an ElevenLabs key)');
const lang = flag('lang', 'en'), TR = lang === 'tr';   // --lang=tr: Turkish captions, voice, app screen and end card (only the games that have a TR branch)
const clean = process.argv.includes('--clean');   // no captions: the game footage only, for the Gary story reels (gary.mjs)
const variant = (clean ? 'clean' : HOOKED.includes(kind) ? `h${hook}-${cut}${soundMode === 'S2' ? '-voice' : ''}` : '') + (TR ? '-tr' : '');
const out = path.join(here, 'out', kind, variant);
const mp4Name = (clean ? `brainscroll_${kind}_clean.mp4` : HOOKED.includes(kind) ? `brainscroll_${kind}_h${hook}_${cut}${soundMode === 'S2' ? '_voice' : ''}.mp4` : `brainscroll_${kind}.mp4`).replace(/\.mp4$/, TR ? '_tr.mp4' : '.mp4');
fs.mkdirSync(out, { recursive: true });

const PHONE_IN = 0.25;                     // the phone slides in; scene time = video time - PHONE_IN
const SCALE = [0, 2, 4, 7, 9];             // major pentatonic: any run of notes sounds right
const note = (idx, base = 60) => base + SCALE[idx % 5] + 12 * Math.floor(idx / 5);
const NUM = ['zero', 'one', 'two', 'three', 'four', 'five', 'six', 'seven', 'eight', 'nine', 'ten', 'eleven', 'twelve', 'thirteen', 'fourteen', 'fifteen', 'sixteen', 'seventeen', 'eighteen', 'nineteen'], TENS = ['', '', 'twenty', 'thirty', 'forty', 'fifty'];
const numWords = (x) => (x < 20 ? NUM[x] : TENS[Math.floor(x / 10)] + (x % 10 ? ' ' + NUM[x % 10] : ''));   // for the voice: 9 -> "nine"
const mmss = (s) => `${Math.floor(s / 60)}:${String(Math.round(s % 60)).padStart(2, '0')}`;
const easeFOS = (x) => { // the app's FastOutSlowIn (0.4, 0, 0.2, 1)
  if (x <= 0) return 0; if (x >= 1) return 1;
  let lo = 0, hi = 1, s = x; const X = (u) => 3 * 0.4 * u * (1 - u) * (1 - u) + 3 * 0.2 * u * u * (1 - u) + u ** 3, Y = (u) => 3 * 0 * u * (1 - u) * (1 - u) + 3 * 1 * u * u * (1 - u) + u ** 3;
  for (let i = 0; i < 40; i++) { const v = X(s); if (Math.abs(v - x) < 1e-7) break; if (v < x) lo = s; else hi = s; s = (lo + hi) / 2; }
  return Y(s);
};

let timeline, events = [], sounds = [], music, voiceFiles = {}, stills, voiceDur = null;

// =====================================================================================================================
if (kind === 'ballslide') {
  // The board: the app's hard level (6 x 6, 6-10 walls, 8-12 slides), found with the app's solver: 7 walls, 29 cells, ONE shortest solution of 11 slides.
  const n = 6, wallsStr = '000001000001000000000010100010110000', start = 7, par = 11, way = [2, 1, 0, 1, 2, 1, 2, 3, 0, 3, 2];
  const walls = [...wallsStr].map((c) => c === '1');
  const open = walls.filter((w) => !w).length;
  // replay the solution with the same rules: every cell must end painted, in exactly `par` slides
  const painted = new Set([start]); let ball = start; const slides = [];
  for (const d of way) { const path = ballPath(n, walls, ball, d); if (!path.length) throw new Error('solution hits a wall'); slides.push({ dir: d, from: ball, path }); path.forEach((c) => painted.add(c)); ball = path[path.length - 1]; }
  if (painted.size !== open || slides.length !== par) throw new Error(`solution check failed: painted ${painted.size}/${open}, ${slides.length} slides`);
  console.log(`ball slide: ${open} cells, ${par} slides, all painted ✓`);

  const short = cut === 'short', thinkSecs = short ? 4 : 6;
  const dur = (len) => Math.min(450, Math.max(150, len * 70)) / 1000;
  const gaps = [0.5, 0.45, 0.6, 0.5, 0.7, 0.45, 0.5, 0.6, 0.5, 0.55, 0];
  const solveSecs = slides.reduce((a, s, i) => a + dur(s.path.length) + gaps[i], 0) - gaps[gaps.length - 1] + 1.0;   // first swipe to the last stop, plus a second of looking
  const secs = Math.round(solveSecs), timeText = mmss(secs);
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.4, endLen = short ? 2.6 : 3.0, vd = null;
  if (soundMode === 'S2') {
    const say = {
      hook: { 1: `Paint every cell in ${numWords(par)} slides.`, 2: 'Watch the board fill.', 3: `Can you match my ${numWords(par)} slides?` }[hook],
      result: `${numWords(par)} slides, ${numWords(secs)} seconds. Beat my time.`,
      end: 'BrainScroll. Brain games of every kind. One feed.',
    };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const thinkFrom = hookEnd + 0.1, thinkTo = thinkFrom + thinkSecs;
  let t = thinkTo + 0.45;
  const firstSwipe = t;
  slides.forEach((s, i) => { s.tG = t; s.t0 = t - PHONE_IN; t += dur(s.path.length) + gaps[i]; });
  const lastS = slides[slides.length - 1];
  const win = lastS.tG + 0.55;                    // global time the result card starts
  const endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: `Paint <span class="g">every cell</span><br>in <span class="y">${par} slides</span>.`,
    2: 'Watch the board <span class="g">fill</span>.',
    3: `Can you match<br>my <span class="y">${par} slides</span>?`,
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: thinkFrom, to: thinkTo + 0.1, html: hook === 2 ? `Can you do it in<br><span class="y">${par} slides</span>?` : 'Can you <span class="y">find</span><br>the way?' },
      { from: thinkTo + 0.1, to: win + 0.1, html: 'Here is <span class="g">one way</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${par} slides.</span> ${timeText}.<br>Beat my time.` },
    ],
    timer: { from: thinkFrom, to: thinkTo },
    data: { n, walls, start, par, streakBefore: 5, timeText, slides: slides.map((s) => ({ dir: s.dir, from: s.from, path: s.path, t0: s.t0 })) },
  };
  // ---- sound: the app's glide for a slide and a note for every cell the ball paints (clean sines, no noise) ----
  const used = new Set();
  const ev = [];
  for (let k = 0; k < thinkSecs; k++) { const hi = k >= thinkSecs - 3; ev.push({ s: hi ? 'tickHi' : 'tick', at: thinkFrom + k + 0.02, vol: hi ? 0.35 : 0.25 }); }
  ev.push({ s: 'boop', at: thinkTo, vol: 0.3 });
  slides.forEach((s, k) => {
    ev.push({ s: 'glide', at: s.tG - 0.05, vol: 0.4 });
    const d = dur(s.path.length), base = Math.floor(k * 0.7);
    s.path.forEach((c, j) => {      // the ball passes cell j when the eased progress reaches j (+ a bit)
      let lo = 0, hi = 1; for (let i = 0; i < 30; i++) { const m = (lo + hi) / 2; if (easeFOS(m) * s.path.length > j + 0.35) hi = m; else lo = m; }
      const m = note(base + j); used.add(m);
      ev.push({ s: 'n' + m, at: s.tG + hi * d, vol: 0.22 + 0.012 * j });
    });
  });
  ev.push({ s: 'confetti', at: win - 0.02, vol: 0.5 }, { s: 'chord', at: win, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'tick', kind: 'tick', midi: 96, dur: 0.1, vol: 0.5 }, { name: 'tickHi', kind: 'tick', midi: 103, dur: 0.12, vol: 0.6 },
    { name: 'boop', kind: 'boop', midi: 50, dur: 0.4, vol: 0.5 }, { name: 'glide', kind: 'glide', midi: 64, dur: 0.2, vol: 0.45 },
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.6, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, thinkFrom + 1.0, thinkTo - 0.6, slides[0].tG + 0.2, slides[3].tG + 0.5, slides[7].tG + 0.4, lastS.tG + 0.3, win + 0.1, win + 1.2, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'nonogram') {
  const R = JSON.parse(fs.readFileSync(path.join(here, 'rocket.json'), 'utf8'));
  // the board: the app's hard level (10 x 10), the "rocket" picture of NonogramPictures.kt; the app's solver must work it out by logic alone
  const n = R.n, cells = [...R.S].map((c) => c === '#');
  const rows = [...Array(n)].map((_, r) => cells.slice(r * n, r * n + n)), cols = [...Array(n)].map((_, c) => rows.map((r) => r[c]));
  const rowClues = rows.map(lineClues), colClues = cols.map(lineClues);
  const d = deduce(n, rowClues, colClues); if (!d.ok) throw new Error('picture is not solvable by logic');
  console.log(`nonogram: rocket, ${R.strokes.length} strokes, solvable by logic ✓`);
  const perCell = 0.08, short = cut === 'short';
  // the strokes are timed from 0 first: the time it takes to solve does not depend on how long the hook lasts
  let t0 = 0; const rel = [];
  R.strokes.forEach(([from, to]) => {
    const horiz = Math.floor(from / n) === Math.floor(to / n), len = (to - from) / (horiz ? 1 : n) + 1;
    const dur = (len - 1) * perCell, gap = len > 3 ? 0.34 : 0.4;
    rel.push({ from, to, len, at: t0 });
    t0 += dur + gap;
  });
  const lastRel = rel[rel.length - 1], span = lastRel.at + (lastRel.len - 1) * perCell;
  const secs = Math.round(span + 1.0), timeText = mmss(secs);        // a second of looking before the first stroke
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.6, endLen = short ? 2.6 : 3.0;
  if (soundMode === 'S2') {
    const say = {
      hook: { 1: 'What is hiding in these numbers?', 2: 'Fill the numbers. A picture appears.', 3: `Solve it in ${numWords(secs)} seconds.` }[hook],
      result: `It's a rocket! ${numWords(secs)} seconds. Beat my time.`,
      end: 'BrainScroll. Brain games of every kind. One feed.',
    };
    const dur = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + dur.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + dur.result + 0.6);
    endLen = Math.max(endLen, 0.35 + dur.end + 0.8);
    voiceDur = dur;
  }
  const firstAt = hookEnd + (short ? 0.35 : 0.6);
  const strokes = rel.map((s) => ({ from: s.from, to: s.to, len: s.len, tG: firstAt + s.at, t0: firstAt + s.at - PHONE_IN }));
  const lastS = strokes[strokes.length - 1], lastFill = lastS.tG + (lastS.len - 1) * perCell, winG = lastFill + perCell, settleG = winG + 0.45;
  const endStart = settleG + resultLen, total = endStart + endLen;
  const hooks = {
    1: 'What is <span class="y">hiding</span><br>in these numbers?',
    2: 'Fill the numbers.<br>A <span class="y">picture</span> appears.',
    3: `Solve it in<br><span class="y">${secs} seconds</span>.`,
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: settleG + 0.2, html: hook === 2 ? 'Every number is a <span class="y">clue</span>.' : 'Fill the <span class="g">numbers</span>.' },
      { from: settleG + 0.3, to: endStart, html: 'It is a <span class="b">rocket</span>!' },
    ],
    timer: null,
    data: { n, picture: R.S, rowClues, colClues, strokes: strokes.map((s) => ({ from: s.from, to: s.to, t0: s.t0 })), perCell, accent: '#4DB8FF', name: 'rocket', timeText, streakBefore: 3 },
  };
  // ---- sound: a marimba note for every cell, a brighter bell when a line is complete ----
  const used = new Set(), usedC = new Set(), ev = [];
  strokes.forEach((s, i) => {
    const horiz = Math.floor(s.from / n) === Math.floor(s.to / n), step = horiz ? 1 : n;
    for (let k = 0; k < s.len; k++) { const m = note(Math.floor(i / 3) + k, 55); used.add(m); ev.push({ s: 'n' + m, at: s.tG + k * perCell, vol: 0.2 }); }
  });
  // line done times (same rule as the page)
  const fillT = new Array(n * n).fill(null);
  strokes.forEach((s) => { const horiz = Math.floor(s.from / n) === Math.floor(s.to / n), step = horiz ? 1 : n; for (let k = 0; k < s.len; k++) fillT[s.from + k * step] = s.tG + k * perCell; });
  const runs = (arr) => { const o = []; let r = 0; for (const v of arr) { if (v) r++; else if (r) { o.push(r); r = 0; } } if (r) o.push(r); return o; };
  const doneTimes = [];
  const lineDone = (cs, clues) => { const ts = cs.map((c) => fillT[c]).sort((a, b) => a - b); for (const tt of ts) if (JSON.stringify(runs(cs.map((c) => (fillT[c] <= tt && cells[c]) ? 1 : 0))) === JSON.stringify(clues)) return tt; return null; };
  for (let i = 0; i < n; i++) {
    const a = lineDone([...Array(n)].map((_, c) => i * n + c), rowClues[i]), b = lineDone([...Array(n)].map((_, r) => r * n + i), colClues[i]);
    if (a != null) doneTimes.push(a); if (b != null) doneTimes.push(b);
  }
  doneTimes.sort((a, b) => a - b);
  let lastT = -1, lc = 0;
  doneTimes.forEach((tt) => { if (tt - lastT < 0.12) return; lastT = tt; const m = note(lc++ % 8, 79); usedC.add(m); ev.push({ s: 'c' + m, at: tt + 0.03, vol: 0.2 }); });
  // the picture takes its color: a party popper and glitter (no rising whoosh), a soft chord under it
  ev.push({ s: 'confetti', at: winG - 0.02, vol: 0.5 }, { s: 'chord', at: winG, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (voiceDur) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: settleG + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 69, dur: 2.2, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
    ...[...usedC].map((m) => ({ name: 'c' + m, kind: 'chime', midi: m, dur: 0.8, vol: 0.45 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 80, root: 53, mode: 'major', seed: 5, vol: 0.5 } : null;
  events = ev;
  stills = [0.6, hookEnd - 0.2, firstAt + 1.0, strokes[6].tG + 0.3, strokes[12].tG + 0.4, strokes[18].tG + 0.4, lastFill - 0.1, winG + 0.2, settleG + 0.1, settleG + 1.4, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'topics') {
  // The board: the app's hard level picks two topics of one family (fruits, vegetables) and two others, one of them from tier 2. Words are from TopicGroupsData.kt (English).
  const groups = TR ? [   // the app's Turkish topics (TopicGroupsData.kt, turkish), same four families
    { title: 'Değerli taşlar', words: ['ELMAS', 'ZÜMRÜT', 'OPAL', 'İNCİ'] },
    { title: 'Meyveler', words: ['ELMA', 'ÜZÜM', 'ŞEFTALİ', 'KİRAZ'] },
    { title: 'Besteciler', words: ['MOZART', 'BACH', 'CHOPIN', 'VİVALDİ'] },
    { title: 'Sebzeler', words: ['HAVUÇ', 'SOĞAN', 'ISPANAK', 'KEREVİZ'] },
  ] : [
    { title: 'Gemstones', words: ['DIAMOND', 'EMERALD', 'OPAL', 'PEARL'] },
    { title: 'Fruits', words: ['APPLE', 'GRAPE', 'PEACH', 'LEMON'] },
    { title: 'Composers', words: ['MOZART', 'BACH', 'CHOPIN', 'VIVALDI'] },
    { title: 'Vegetables', words: ['CARROT', 'ONION', 'SPINACH', 'CELERY'] },
  ];
  // word w = group * 4 + k; two layouts where no row holds two words of a group
  const W = (g, k) => g * 4 + k;
  const orderInit = [W(1, 0), W(2, 0), W(3, 0), W(0, 0), W(2, 1), W(3, 1), W(0, 1), W(1, 1), W(3, 2), W(0, 2), W(1, 2), W(2, 2), W(0, 3), W(1, 3), W(2, 3), W(3, 3)];
  const orderShuffled = [W(3, 3), W(0, 3), W(2, 2), W(1, 1), W(1, 2), W(2, 3), W(3, 0), W(0, 0), W(0, 1), W(3, 2), W(1, 3), W(2, 0), W(2, 1), W(1, 0), W(0, 2), W(3, 1)];
  if (new Set(orderInit).size !== 16 || new Set(orderShuffled).size !== 16) throw new Error('layouts must hold 16 different words');
  const short = cut === 'short';
  const say = {
    hook: { 1: 'Sixteen words. Four hidden groups.', 2: 'Find the link.', 3: 'Your brain, tested.' }[hook],
    ...Object.fromEntries(groups.map((g, i) => ['g' + i, g.title + '.'])),
    end: 'BrainScroll. Brain games of every kind. One feed.',
  };
  // the words of the voice decide the timing; without the voice (S0) the lengths are only a guess to lay the reel out
  let dur = { hook: 1.8, g0: 0.9, g1: 0.7, g2: 0.9, g3: 0.9, end: 3.4, result: 2.4 };
  const sayResult = (secs) => `Zero mistakes, ${numWords(secs)} seconds. Beat my time.`;
  const introAt = 0.35;
  const thinkSecs = short ? 5 : 8;
  // the solve time (card and voice) only depends on the think time and the picks, so it is worked out first with a placeholder voice length
  const solveSpan = (d) => {
    let t = thinkSecs + 0.5, w = 0; const dtp = 0.34;
    [0, 2, 1].forEach((g, i) => { const solveAt = t + 3 * dtp + 0.1; w = solveAt; t = solveAt + (i === 2 ? 0 : Math.max(1.5, d['g' + g] + 0.9)); });
    return w;
  };
  if (soundMode === 'S2') {
    // voice first (its words set the timing); the result line needs the solve time, which only depends on the group names' lengths
    const first = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    const secs = Math.round(solveSpan(first));
    const res = await synthVoiceEleven(out, [{ id: 'result', text: sayResult(secs) }]);
    dur = { ...first, ...res };
  }
  const thinkFrom = Math.max(short ? 2.2 : 3.0, introAt + dur.hook + 0.35), thinkTo = thinkFrom + thinkSecs, shuffleG = thinkFrom + thinkSecs * 0.45;
  const order = [0, 2, 1];                       // Gemstones, Composers, Fruits; Vegetables comes by itself with the last one
  const dt = 0.34;
  let t = thinkTo + 0.5; const picks = [], solves = [], voiceAt = {};
  order.forEach((g, i) => {
    const t0 = t, solveAt = t0 + 3 * dt + 0.1;
    picks.push({ words: [0, 1, 2, 3].map((k) => W(g, k)), t0: t0 - PHONE_IN, dt, solveAt: solveAt - PHONE_IN, tG: t0 });
    solves.push({ g, t: solveAt - PHONE_IN, tG: solveAt });
    voiceAt['g' + g] = solveAt + 0.34;
    t = solveAt + (i === 2 ? 0 : Math.max(1.5, dur['g' + g] + 0.9));
  });
  const lastSolve = solves[2];
  solves.push({ g: 3, t: lastSolve.t, tG: lastSolve.tG });               // the last group is found by itself, a moment later it shows
  voiceAt.g3 = lastSolve.tG + Math.max(0.34 + dur['g' + order[2]] + 0.2, 0.48 + 0.3);
  const winG = lastSolve.tG, settleG = winG + 1.01;
  const solveSecs = Math.round(winG - thinkFrom), timeText = mmss(solveSecs);
  const resultAt = Math.max(settleG + 0.25, voiceAt.g3 + dur.g3 + 0.15);          // the result line comes after the last group's name
  const resultLen = Math.max(2.4, resultAt + dur.result + 0.6 - settleG);
  const endStart = settleG + resultLen, total = endStart + Math.max(short ? 2.6 : 3.0, dur.end + 0.35 + 0.8);
  const hooks = {
    1: '16 words.<br><span class="g">4 hidden groups.</span>',
    2: 'Find the <span class="y">link</span>.',
    3: 'Your brain,<br><span class="y">tested</span>.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: thinkFrom, html: hooks[hook] },
      { from: thinkFrom, to: thinkTo + 0.1, html: 'Can you find<br><span class="y">all of them</span>?' },
      { from: thinkTo + 0.1, to: settleG + 0.2, html: 'Here is <span class="g">the answer</span>.' },
      { from: settleG + 0.3, to: endStart, html: `<span class="g">4 groups.</span> 0 mistakes.<br>${timeText}. Beat my time.` },
    ],
    timer: { from: thinkFrom, to: thinkTo },
    data: { groups, orderInit, orderShuffled, shuffleAt: shuffleG - PHONE_IN, picks, solves, timeText, streakBefore: 7 },
  };
  const ev = [];
  const push = (s, at, vol) => ev.push({ s, at, vol });
  for (let k = 0; k < thinkSecs; k++) { const hi = k >= thinkSecs - 3; push(hi ? 'tickHi' : 'tick', thinkFrom + k + 0.02, hi ? 0.35 : 0.25); }
  push('boop', thinkTo, 0.3); push('shuffle', shuffleG - 0.05, 0.3); push('tick', shuffleG, 0.3);
  picks.forEach((p, i) => { p.words.forEach((w, k) => push('pop' + k, p.tG + k * dt, 0.3)); push('chord', solves[i].tG, 0.3); });
  push('chord', winG + 0.5, 0.3);
  push('confetti', settleG - 0.1, 0.5);                     // the answer is complete: a party popper and glitter (no rising whoosh)
  push('endchime', endStart + 0.05, 0.28);
  if (soundMode === 'S2') {
    ev.push({ file: path.join(out, 'hook.wav'), at: introAt, vol: 1 });
    Object.entries(voiceAt).forEach(([id, at]) => ev.push({ file: path.join(out, id + '.wav'), at, vol: 1 }));
    ev.push({ file: path.join(out, 'result.wav'), at: resultAt, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  }
  sounds = [
    { name: 'tick', kind: 'tick', midi: 96, dur: 0.1, vol: 0.5 }, { name: 'tickHi', kind: 'tick', midi: 103, dur: 0.12, vol: 0.6 }, { name: 'boop', kind: 'boop', midi: 50, dur: 0.4, vol: 0.5 },
    { name: 'shuffle', kind: 'glide', midi: 64, dur: 0.4, vol: 0.4 },
    ...[0, 1, 2, 3].map((k) => ({ name: 'pop' + k, kind: 'pluck', midi: note(k * 1 + 2, 60), dur: 0.4, vol: 0.5 })),
    { name: 'chord', kind: 'chord', midi: 67, dur: 1.4, vol: 0.45 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 100, root: 55, mode: 'major', seed: 3, vol: 0.5 } : null;
  events = ev;
  stills = [0.5, thinkFrom - 0.2, thinkFrom + 1.0, shuffleG + 0.15, shuffleG + 0.9, thinkTo - 0.6, picks[0].tG + 0.55, picks[0].tG + 1.7, solves[1].tG + 0.9, solves[2].tG + 0.2, solves[2].tG + 1.2, settleG + 0.1, settleG + 1.2, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'lasers') {
  // The board: the app's hard level (7 x 7, 7 path mirrors, 3 decoys, 4 targets, at least 4 turns), found with a JS port of the app's generator.
  // Checked here: the fewest turns is exactly `par` and the solution is the only one of that size, and the order of the taps lights every target.
  const B = laserBoard(LASER_SEED), n = B.n, par = B.par;
  const sols = laserSolutions(n, B.row, B.mirrors, new Set(B.targets));
  if (sols.list[0].turns !== par || sols.list.filter((s) => s.turns === par).length !== 1) throw new Error('the board must have ONE solution of the fewest turns');
  const order = laserOrder(B).order, work = B.mirrors.slice(); order.forEach((cell) => { work[cell] = laserTurned(work[cell]); });
  if (order.length !== par || laserLit(n, B.row, work, new Set(B.targets)) !== B.targets.length) throw new Error('the tapped order must light every target in `par` turns');
  console.log(`lasers: seed ${LASER_SEED}, ${n} x ${n}, ${B.targets.length} targets, ${par} turns (the only fewest solution), all lit ✓`);

  const short = cut === 'short', RUN = 0.38;                    // the beam's run after a tap (BEAM_MILLIS)
  const gaps = short ? [1.0, 0.95, 0.95, 0.9] : [1.45, 1.3, 1.3, 1.25];
  const solveSecs = gaps.reduce((a, b) => a + b, 0) + RUN + 1.0;   // first tap to the last beam, plus a second of looking before the first tap
  const timeText = mmss(Math.round(solveSecs));
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, dur = null, say = null;
  const ONES = ['zero', 'one', 'two', 'three', 'four', 'five', 'six', 'seven', 'eight', 'nine', 'ten', 'eleven', 'twelve', 'thirteen', 'fourteen', 'fifteen', 'sixteen', 'seventeen', 'eighteen', 'nineteen'], TENS = ['', '', 'twenty', 'thirty', 'forty', 'fifty'];
  const words = (x) => (x < 20 ? ONES[x] : TENS[Math.floor(x / 10)] + (x % 10 ? ' ' + ONES[x % 10] : ''));
  if (soundMode === 'S2') {
    // a human voice (ElevenLabs): the hook line, the result and the closing line; the video waits for the words, never the other way round
    const secs = Math.round(solveSecs);
    say = {
      hook: { 1: 'Can you light every target?', 2: `Can you fix this in ${words(par)} turns?`, 3: 'One mirror changes everything.' }[hook],
      result: `${words(par)} turns, ${words(secs)} seconds. Beat my time.`,
      end: 'BrainScroll. Brain games of every kind. One feed.',
    };
    dur = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + dur.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + dur.result + 0.6);
    endLen = Math.max(endLen, 0.35 + dur.end + 0.8);
  }
  const firstTap = hookEnd + (short ? 0.7 : 0.9);
  const taps = []; let t = firstTap;
  order.forEach((cell, i) => { taps.push({ cell, tG: t, t0: t - PHONE_IN }); t += gaps[i] ?? 0; });
  const last = taps[taps.length - 1];
  const win = last.tG + 0.5;                                    // the result waits until the beam has run (BEAM_MILLIS + 120)
  const endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: 'Light <span class="y">every target</span>.',
    2: `Fix it with<br><span class="y">${par} turns</span>.`,
    3: 'One mirror changes<br><span class="y">everything</span>.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: win + 0.1, html: 'Watch the <span class="g">beam</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${par} turns.</span> ${timeText}.<br>Beat my time.` },
    ],
    timer: null,
    data: { n, row: B.row, targets: B.targets, mirrors: B.mirrors, taps: taps.map((x) => ({ cell: x.cell, t0: x.t0 })), run: RUN, timeText, par, streakBefore: 4 },
  };
  // ---- sound: the app's own two sounds (a tick when a mirror turns, a chime when the beam lights a new target, half a run later) ----
  const ev = []; let lit = laserLit(n, B.row, B.mirrors, new Set(B.targets));
  const m = B.mirrors.slice();
  taps.forEach((tp) => {
    ev.push({ s: 'turn', at: tp.tG, vol: 0.5 });
    m[tp.cell] = laserTurned(m[tp.cell]);
    const now = laserLit(n, B.row, m, new Set(B.targets));
    if (now > lit) ev.push({ s: 'lit', at: tp.tG + RUN / 2, vol: 0.5 });
    lit = now;
  });
  // the win: a party popper and glitter (no rising whoosh), a soft chord under it; everything stays well below the voice
  ev.push({ s: 'confetti', at: win - 0.02, vol: 0.5 }, { s: 'chord', at: win, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (dur) {
    // the voice sits on top of the app's own sounds, which stay as they are
    ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  }
  sounds = [
    { name: 'turn', kind: 'tick', midi: 84, dur: 0.07, vol: 0.5 }, { name: 'lit', kind: 'chime', midi: 88, dur: 0.7, vol: 0.45 },
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 96, root: 52, mode: 'minor', seed: 22, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, firstTap + 0.15, firstTap + 0.6, taps[1].tG + 0.2, taps[1].tG + 0.9, taps[2].tG + 0.5, taps[3].tG + 0.5, last.tG + 0.2, last.tG + 0.45, win + 0.1, win + 1.0, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'untangle') {
  // The board: the app's hard level (14 dots, 23 lines, at least 11 crossings), found with a JS port of the app's generator. The way to undo it is
  // found by search (the single drag that leaves the fewest crossings, again and again) and replayed with the app's own rules: every drag leaves fewer.
  const B = untangleBoard(UNTANGLE_SEED), r = untanglePlan(B);
  if (!r) throw new Error('no way to untangle this board');
  r.moves.forEach((m) => { if (m.after >= m.before) throw new Error('every drag must leave fewer crossings'); });
  if (untangleCrossings(r.final, B.edges) !== 0 || untangleCrossings(B.start, B.edges) < 11) throw new Error('the board must start tangled and end untangled');
  const moves = r.moves.length;
  console.log(`untangle: seed ${UNTANGLE_SEED}, 14 dots, 23 lines, ${r.moves.map((m) => m.before).concat(0).join(' > ')} crossings in ${moves} drags ✓`);

  const short = cut === 'short', DRAG = 1.25, PAUSE = 0.9;      // one drag takes DRAG s, a pause between drags
  const solveSecs = moves * DRAG + (moves - 1) * PAUSE + 1.0;     // plus a second of looking before the first drag
  const secs = Math.round(solveSecs), timeText = mmss(secs);
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, dur = null;
  if (soundMode === 'S2') {
    const say = {
      hook: { 1: 'No line may cross another.', 2: `Untangle it in ${numWords(secs)} seconds.`, 3: "Can't stand tangles?" }[hook],
      result: `${numWords(moves)} moves, ${numWords(secs)} seconds. Beat my time.`,
      end: 'BrainScroll. Brain games of every kind. One feed.',
    };
    dur = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + dur.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + dur.result + 0.6);
    endLen = Math.max(endLen, 0.35 + dur.end + 0.8);
  }
  const firstDown = hookEnd + (short ? 0.7 : 0.9);
  const drags = r.moves.map((m, i) => { const tG = firstDown + i * (DRAG + PAUSE); return { node: m.node, from: m.from, to: m.to, tG, t0: tG - PHONE_IN, dur: DRAG }; });
  const lastEnd = drags[moves - 1].tG + DRAG, win = lastEnd + 0.35;       // the result waits a moment so the last dot can be seen where it landed
  const endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: 'No <span class="y">lines</span> may cross.',
    2: `Untangle it in<br><span class="y">${secs} seconds</span>.`,
    3: 'Cannot stand<br><span class="y">tangles</span>?',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: win + 0.1, html: 'Drag the <span class="g">dots</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${moves} moves.</span> ${timeText}.<br>Beat my time.` },
    ],
    timer: null,
    data: { n: B.n, edges: B.edges, start: B.start, drags: drags.map((d) => ({ node: d.node, from: d.from, to: d.to, t0: d.t0, dur: d.dur })), timeText, moves, streakBefore: 6 },
  };
  // ---- sound: the app's sounds: a tick when a dot is picked up, a soft note when it is let go, a chime whenever the crossings fall ----
  const ev = [];
  const smooth = (u) => { u = Math.max(0, Math.min(1, u)); return u * u * (3 - 2 * u); };
  let prev = untangleCrossings(B.start, B.edges), lastChime = -1;
  drags.forEach((d, k) => {
    ev.push({ s: 'pick', at: d.tG, vol: 0.5 }, { s: 'drop', at: d.tG + DRAG, vol: 0.5 });
    const p = (k === 0 ? B.start : B.start).slice();
    drags.slice(0, k).forEach((e) => { p[2 * e.node] = e.to[0]; p[2 * e.node + 1] = e.to[1]; });
    for (let tt = 0; tt <= DRAG + 1e-9; tt += 1 / 120) {
      const s = smooth(tt / DRAG);
      p[2 * d.node] = Math.round(d.from[0] + (d.to[0] - d.from[0]) * s); p[2 * d.node + 1] = Math.round(d.from[1] + (d.to[1] - d.from[1]) * s);
      const c = untangleCrossings(p, B.edges);
      if (c < prev && d.tG + tt - lastChime > 0.2) { ev.push({ s: 'fewer', at: d.tG + tt, vol: 0.5 }); lastChime = d.tG + tt; }
      prev = c;
    }
  });
  ev.push({ s: 'confetti', at: win - 0.02, vol: 0.5 }, { s: 'chord', at: win, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (dur) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'pick', kind: 'tick', midi: 76, dur: 0.08, vol: 0.5 }, { name: 'drop', kind: 'pluck', midi: 62, dur: 0.35, vol: 0.5 }, { name: 'fewer', kind: 'chime', midi: 79, dur: 0.6, vol: 0.45 },
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 96, root: 52, mode: 'minor', seed: 23, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, drags[0].tG + 0.3, drags[0].tG + 0.9, drags[1].tG + 0.6, drags[2].tG + 0.5, drags[3].tG + 0.6, lastEnd + 0.05, win + 0.1, win + 1.0, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'tubes') {
  // The board: a hard-level board (6 colors of 4 and 2 empty tubes, nothing finished at the start). IDA* finds the FEWEST pours (10) and the
  // pours are replayed with the app's rules (TubesGame.poured): every tube must end empty or full of one color.
  const L = tubesLayout(TUBES_SEED), sol = tubesSolve(L, 15);
  if (!sol) throw new Error('no solution for the tubes board');
  let cur = L; const sortedAfter = [];
  sol.forEach((m) => { const p = tubesPoured(cur, m.from, m.to); if (!p || p.amount !== m.amount) throw new Error('a pour of the solution is not allowed'); cur = p.tubes; sortedAfter.push(cur[m.to].length === 4 && cur[m.to].every((c) => c === cur[m.to][0])); });
  if (!tubesSolved(cur)) throw new Error('the pours do not sort the tubes');
  const moves = sol.length;
  console.log(`tubes: seed ${TUBES_SEED}, ${L.length} tubes, ${moves} pours (the fewest), all colors sorted ✓`);

  const short = cut === 'short', POUR = 1.0, TAP = 0.45, AFTER = 0.2;       // the app's pour takes a second (POUR_MILLIS); a second tap follows the first
  const solveSecs = moves * (TAP + POUR) + (moves - 1) * AFTER + 1.0;      // first tap to the last drop, plus a second of looking before the first tap
  const secs = Math.round(solveSecs), timeText = mmss(secs);
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, dur = null;
  if (soundMode === 'S2') {
    const say = {
      hook: { 1: 'Sort it without a mistake.', 2: 'Stuck? Not this time.', 3: 'For people who sort everything.' }[hook],
      result: `${numWords(moves)} moves, ${numWords(secs)} seconds. Beat my time.`,
      end: 'BrainScroll. Brain games of every kind. One feed.',
    };
    dur = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + dur.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + dur.result + 0.6);
    endLen = Math.max(endLen, 0.35 + dur.end + 0.8);
  }
  const firstTap = hookEnd + (short ? 0.7 : 0.9);
  const pours = sol.map((m, k) => { const t1 = firstTap + k * (TAP + POUR + AFTER); return { ...m, t1: t1 - PHONE_IN, t2: t1 + TAP - PHONE_IN, g1: t1, g2: t1 + TAP }; });
  const lastEnd = pours[moves - 1].g2 + POUR, win = lastEnd + 0.3;
  const endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: 'Sort it without<br>a <span class="y">mistake</span>.',
    2: '<span class="y">Stuck</span>?<br>Not this time.',
    3: 'For people who<br><span class="y">sort</span> everything.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: win + 0.1, html: 'Pour. <span class="g">Sort.</span> Repeat.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${moves} moves.</span> ${timeText}.<br>Beat my time.` },
    ],
    timer: null,
    data: { tubes: L, pours: pours.map((p) => ({ from: p.from, to: p.to, color: p.color, amount: p.amount, t1: p.t1, t2: p.t2 })), pourMs: POUR * 1000, timeText, streakBefore: 8 },
  };
  // ---- sound: the app's pour (a stream with bubbles, 300 ms after the second tap), a small bell for every tube that is finished ----
  const ev = [];
  pours.forEach((p, k) => {
    ev.push({ s: 'pour', at: p.g2 + 0.3, vol: 0.5 });
    if (sortedAfter[k]) ev.push({ s: 'ding', at: p.g2 + POUR, vol: 0.35 });
  });
  ev.push({ s: 'confetti', at: win - 0.02, vol: 0.5 }, { s: 'chord', at: win, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (dur) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'pour', kind: 'pour', dur: 0.3, vol: 0.4 }, { name: 'ding', kind: 'chime', midi: 84, dur: 0.7, vol: 0.45 },
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 96, root: 52, mode: 'major', seed: 24, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, pours[0].g1 + 0.3, pours[0].g2 + 0.5, pours[0].g2 + 0.9, pours[2].g2 + 0.5, pours[5].g2 + 0.5, pours[8].g2 + 0.5, lastEnd - 0.1, win + 0.1, win + 1.0, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'sudoku') {
  // The board: the app's hard level (24 givens, 57 empty cells), finished by singles alone. Checked here: the order of the placements is legal (each digit is
  // the only candidate of its cell at that moment) and ends in a valid grid; the first cell has exactly ONE candidate (the hook).
  const B = sudokuBoard(SUDOKU_SEED), order = sudokuOrder(B.givens);
  if (B.clues !== 24 || !order || order.length !== 57) throw new Error('board must have 24 givens and fall to singles');
  const g = B.givens.slice();
  order.forEach((s) => { const m = sudokuCands(g, s.cell); if (m !== (1 << (s.digit - 1)) && s.kind === 'naked') throw new Error('not a single'); if (B.solution[s.cell] !== s.digit) throw new Error('wrong digit'); g[s.cell] = s.digit; });
  if (order[0].kind !== 'naked') throw new Error('the first cell must be a naked single');
  const first = order[0], seenDigits = new Set(SUDOKU_PEERS[first.cell].map((p) => B.givens[p]).filter(Boolean));
  if (seenDigits.size !== 8) throw new Error(`the first cell must rule out eight digits, got ${seenDigits.size}`);
  console.log(`sudoku: seed ${SUDOKU_SEED}, ${B.clues} givens, ${order.length} placed by singles, cell ${first.cell} has ONE candidate (${first.digit}) ✓`);

  const short = cut === 'short', SLOW = short ? 4 : 5, FAST = short ? 0.18 : 0.21, TAP = 0.09;
  // the time it takes is the first digit to the last, plus a second of looking before the first one
  const rel = []; let tr = 0;
  order.forEach((s, i) => {
    if (i === 0) { rel.push({ sel: -0.35, key: 0 }); return; }
    const gap = i === 1 ? 0.9 : i < SLOW ? 0.55 : FAST - TAP, hold = i < SLOW ? 0.45 : TAP;
    const sel = tr + gap; rel.push({ sel, key: sel + hold }); tr = sel + hold;
  });
  const solveSecs = tr + 1.0, secs = Math.round(solveSecs), timeText = mmss(secs);
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.4, endLen = short ? 2.6 : 3.0;
  if (soundMode === 'S2') {
    const say = {
      hook: { 1: 'Only one number fits here.', 2: `Start with just ${numWords(B.clues)} numbers.`, 3: 'Do you see it?' }[hook],
      result: `Solved in ${numWords(secs)} seconds. Beat my time.`,
      end: 'BrainScroll. Brain games of every kind. One feed.',
    };
    const vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
    voiceDur = vd;
  }
  const key0 = hookEnd + 0.3, base = key0, firstSel = 0.9;
  const steps = order.map((s, i) => ({ cell: s.cell, digit: s.digit, tSel: i === 0 ? firstSel : base + rel[i].sel, tKey: base + rel[i].key }));
  const lastK = steps[steps.length - 1].tKey, win = lastK + 0.75;
  const endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: 'Only <span class="y">ONE number</span><br>fits here.',
    2: `Start with just<br><span class="y">${B.clues} numbers</span>.`,
    3: 'Do you <span class="y">see</span> it?',
  };
  const slowEnd = steps[SLOW - 1].tKey + 0.6;
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: steps[1].tSel - 0.05, html: 'Row, column and box<br>rule out <span class="g">eight</span>.' },
      { from: steps[1].tSel - 0.05, to: win + 0.1, html: 'One cell at a <span class="g">time</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">Solved.</span> ${timeText}.<br>Beat my time.` },
    ],
    timer: null,
    data: { givens: B.givens, steps: steps.map((s) => ({ cell: s.cell, digit: s.digit, tSel: s.tSel - PHONE_IN, tKey: s.tKey - PHONE_IN })), timeText, streakBefore: 4 },
  };
  // ---- sound: a marimba note for every digit, rising in runs (clean sines, no noise); the win is a party popper and a soft chord ----
  const used = new Set(), ev = [];
  steps.forEach((s, i) => { const m = note(i % 10, 55); used.add(m); ev.push({ s: 'n' + m, at: s.tKey, vol: i < SLOW ? 0.3 : 0.17 }); });
  ev.push({ s: 'confetti', at: win - 0.02, vol: 0.5 }, { s: 'chord', at: win, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (voiceDur) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.6, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, 1.2, hookEnd - 0.2, steps[0].tKey + 0.2, steps[1].tSel + 0.1, steps[1].tKey + 0.3, slowEnd, steps[20].tKey + 0.1, steps[40].tKey + 0.1, lastK - 0.05, lastK + 0.3, win + 0.1, win + 1.2, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'queens') {
  // The board: the app's hard level (7 x 7, ONE locked queen, "Fewest 6"). Checked here: the six queens that are tapped, with the locked one, are a full valid placement.
  const n = QUEENS_SIZE, sols = queensSolutions(n, new Set([QUEENS_LOCKED])), sol = sols[0];
  if (!sol.includes(QUEENS_LOCKED) || sol.length !== n) throw new Error('no placement holds the locked queen');
  // the order: the row with the fewest cells left that no queen attacks first, the way a person would pick
  const attacksQ = (a, b) => { const dr = Math.floor(a / n) - Math.floor(b / n), dc = a % n - b % n; return dr === 0 || dc === 0 || Math.abs(dr) === Math.abs(dc); };
  const queensNow = [QUEENS_LOCKED], todo = sol.filter((c) => c !== QUEENS_LOCKED), order = [];
  while (todo.length) {
    const left = (c) => { const r = Math.floor(c / n); return [...Array(n)].map((_, k) => r * n + k).filter((x) => queensNow.every((q) => !attacksQ(q, x))).length; };
    todo.sort((a, b) => left(a) - left(b) || a - b);
    const c = todo.shift(); queensNow.push(c); order.push(c);
  }
  for (let i = 0; i < queensNow.length; i++) for (let j = i + 1; j < queensNow.length; j++) if (attacksQ(queensNow[i], queensNow[j])) throw new Error('queens attack');
  console.log(`queens: ${n} x ${n}, locked cell ${QUEENS_LOCKED}, ${sols.length} full placements hold it, ${order.length} queens tapped, nothing attacks ✓`);

  const short = cut === 'short', par = order.length, RUN = 0.25;
  const gaps = short ? [1.0, 0.9, 0.9, 0.85, 0.8] : [1.4, 1.2, 1.2, 1.1, 1.0];
  const solveSecs = gaps.reduce((a, b) => a + b, 0) + RUN + 1.0, secs = Math.round(solveSecs), timeText = mmss(secs);
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  if (soundMode === 'S2') {
    const say = {
      hook: { 1: 'Seven queens. None may attack.', 2: 'One queen is locked. Place six more.', 3: 'Chess brain?' }[hook],
      result: `${numWords(par)} moves, ${numWords(secs)} seconds. Beat my time.`,
      end: 'BrainScroll. Brain games of every kind. One feed.',
    };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const firstTap = hookEnd + (short ? 0.7 : 0.9);
  const taps = []; let t = firstTap;
  order.forEach((cell, i) => { taps.push({ cell, tG: t, t0: t - PHONE_IN }); t += gaps[i] ?? 0; });
  const lastT = taps[taps.length - 1], win = lastT.tG + 0.3;
  const endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: 'Seven queens.<br><span class="y">None may attack.</span>',
    2: 'One queen is locked.<br>Place <span class="y">six more</span>.',
    3: '<span class="y">Chess</span> brain?',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: win + 0.1, html: 'Row. Column. <span class="g">Diagonals</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${par} moves.</span> ${timeText}.<br>Beat my time.` },
    ],
    timer: null,
    data: { n, locked: [QUEENS_LOCKED], par, taps: taps.map((x) => ({ cell: x.cell, t0: x.t0 })), timeText, streakBefore: 4 },
  };
  // ---- sound: a soft marimba note for every queen, rising; the win is a party popper and a chord ----
  const used = new Set(), ev = [];
  taps.forEach((tp, i) => { const m = note(i, 57); used.add(m); ev.push({ s: 'n' + m, at: tp.tG, vol: 0.3 }); });
  ev.push({ s: 'confetti', at: win - 0.02, vol: 0.5 }, { s: 'chord', at: win, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.6, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, taps[0].tG + 0.1, taps[0].tG + 0.4, taps[2].tG + 0.4, taps[4].tG + 0.4, lastT.tG + 0.1, win + 0.1, win + 1.0, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'hanoi') {
  // The board: the app's hard level (5 discs spread over the towers, a goal tower, fewest moves >= 14). The reel plays the shortest solution, so "Moves" ends equal to "Fewest".
  const b = hanoiGenerate(HANOI_SEED), par = b.par, MOVE = 0.42;
  if (b.start.length !== 5 || par < 14) throw new Error('not a hard board');
  {   // checked here: every move is legal, and all five disks end on the goal tower
    const pegs = b.start.slice();
    for (const m of b.moves) {
      const disk = pegs.findIndex((p) => p === m.from), onTarget = pegs.findIndex((p) => p === m.to);
      if (disk !== m.disk || (onTarget >= 0 && onTarget < disk)) throw new Error('illegal move');
      pegs[disk] = m.to;
    }
    if (!pegs.every((p) => p === b.goal)) throw new Error('goal not reached');
  }
  console.log(`hanoi: start ${b.start.join('')} goal ${b.goal}, ${par} moves (the fewest), every move legal, all disks on the goal ✓`);

  const short = cut === 'short', slowN = short ? 3 : 4;
  // a move = pick up (tSel), put down (tGo = tSel + pick), the disc flies for MOVE, then a short rest before the next pick
  const pick = (i) => (i < slowN ? 0.35 : 0.17), rest = (i) => (i < slowN ? (short ? 0.4 : 0.5) : 0.07);
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const words = `${numWords(par)} moves`;
  const says = { 1: `Five disks. The best solution is ${words}.`, 2: `Can you do it in ${words}?`, 3: 'Tower of Hanoi, but the disks start scrambled.' };
  let secs = 0, timeText = '';
  {   // the time on the result card is the real playback time: first pick-up to the last landing, plus a second to read the board
    let tt = 0; b.moves.forEach((_, i) => { tt += pick(i) + MOVE + (i === b.moves.length - 1 ? 0 : rest(i)); });
    secs = Math.round(tt + 1.0); timeText = mmss(secs);
  }
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `${words}, ${numWords(secs)} seconds. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const firstSel = hookEnd + (short ? 0.7 : 0.9);
  const mv = []; let t = firstSel;
  b.moves.forEach((m, i) => { mv.push({ from: m.from, to: m.to, disk: m.disk, tSelG: t, tGoG: t + pick(i), tSel: t - PHONE_IN, tGo: t + pick(i) - PHONE_IN }); t += pick(i) + MOVE + rest(i); });
  const lastM = mv[mv.length - 1], win = lastM.tGoG + MOVE + 0.05;
  const endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: `Five disks.<br>Best: <span class="y">${par} moves</span>.`,
    2: `Can you do it in <span class="y">${par} moves</span>?`,
    3: 'Hanoi, but the disks <span class="y">start scrambled</span>.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: win + 0.1, html: 'Big never on <span class="g">small</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${par} moves.</span> ${timeText}.<br>Beat my time.` },
    ],
    timer: null,
    data: { start: b.start, goal: b.goal, par, moves: mv.map((x) => ({ from: x.from, to: x.to, disk: x.disk, tSel: x.tSel, tGo: x.tGo })), timeText, streakBefore: 4 },
  };
  // ---- sound: a clean soft note when a disc lands (a bigger disc is lower); the win is a party popper and a chord ----
  const PITCH = [72, 67, 64, 60, 55], ev = [];
  mv.forEach((x) => ev.push({ s: 'n' + PITCH[x.disk], at: x.tGoG + MOVE - 0.04, vol: 0.28 }));
  ev.push({ s: 'confetti', at: win - 0.02, vol: 0.5 }, { s: 'chord', at: win, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...PITCH.map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.6, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, mv[0].tSelG + 0.15, mv[0].tGoG + 0.2, mv[3].tGoG + 0.2, mv[7].tGoG + 0.2, mv[11].tGoG + 0.2, lastM.tGoG + 0.1, win + 0.1, win + 1.0, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'pipes') {
  // The board: the app's hard level (5 x 5, fewest taps >= 40). The reel taps tile by tile in reading order, the number of quarter turns the cheapest solution needs,
  // so "Moves" ends equal to "Fewest". Checked here: turning the tiles that way leaves no open end, and the number of taps is the fewest the solver found.
  const b = pipesGenerate(PIPES_SEED), n = b.size, par = b.par;
  if (par < 40 || n !== 5) throw new Error('not a hard board');
  const finalTiles = b.start.map((m, c) => { let x = m; for (let k = 0; k < b.turns[c]; k++) x = pipesRotate(x); return x; });
  if (!pipesSolved(finalTiles, n)) throw new Error('the solution leaves an open end');
  const order = []; b.turns.forEach((k, c) => { for (let i = 0; i < k; i++) order.push(c); });
  if (order.length !== par) throw new Error('taps differ from the fewest');
  console.log(`pipes: ${n} x ${n}, ${par} taps (the fewest), no open end left ✓`);

  const short = cut === 'short', TURN = 0.15;
  const gapAfter = (i) => (i < (short ? 3 : 5) ? [0.7, 0.6, 0.55, 0.5, 0.45][i] * (short ? 0.85 : 1) : (short ? 0.19 : 0.21));
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  let run = 0; order.forEach((_, i) => { if (i < order.length - 1) run += gapAfter(i); });
  const secs = Math.round(run + TURN + 0.2 + 1.0), timeText = mmss(secs);           // the time on the card is the real playback time, plus a second to read the board
  const says = { 1: 'Tap to turn. No open ends allowed.', 2: `Connect it in ${numWords(par)} taps.`, 3: 'Can you connect every pipe?' };
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `${numWords(par)} moves, ${numWords(secs)} seconds. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const firstTap = hookEnd + (short ? 0.7 : 0.9);
  const taps = []; let t = firstTap;
  order.forEach((cell, i) => { taps.push({ cell, tG: t, t0: t - PHONE_IN }); t += gapAfter(i); });
  const lastT = taps[taps.length - 1], win = lastT.tG + TURN + 0.2;
  const endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: 'Tap to turn.<br>No <span class="y">open ends</span>.',
    2: `Connect it in <span class="y">${par} taps</span>.`,
    3: 'Can you connect<br><span class="y">every pipe</span>?',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: win + 0.1, html: 'Every end must <span class="g">meet</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${par} taps.</span> ${timeText}.<br>Beat my time.` },
    ],
    timer: null,
    data: { n, start: b.start, par, taps: taps.map((x) => ({ cell: x.cell, t0: x.t0 })), timeText, streakBefore: 4 },
  };
  // ---- sound: one soft note per tap (a pentatonic run), the win is a party popper and a chord ----
  const used = new Set(), ev = [];
  taps.forEach((tp, i) => { const m = note(i % 10, 60); used.add(m); ev.push({ s: 'n' + m, at: tp.tG, vol: 0.16 }); });
  ev.push({ s: 'confetti', at: win - 0.02, vol: 0.5 }, { s: 'chord', at: win, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, taps[0].tG + 0.05, taps[4].tG + 0.3, taps[12].tG + 0.3, taps[24].tG + 0.3, taps[34].tG + 0.3, lastT.tG + 0.05, win + 0.1, win + 1.0, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'matchsticks') {
  // The board: the app's hard level (a two-digit result, the stick goes from one symbol to ANOTHER), exactly ONE winning move (the generator keeps only such boards).
  const b = msGenerate(MS_SEED), sol = b.solution;
  if (!msIsTrue(b.right) || msIsTrue(b.cells) || msWinning(b.cells).length !== 1 || sol.from.cell === sol.to.cell) throw new Error('not a hard board with one winning move');
  console.log(`matchsticks: ${msText(b.cells)} -> ${msText(b.right)}, one winning move (symbol ${sol.from.cell} bit ${sol.from.bit} -> symbol ${sol.to.cell} bit ${sol.to.bit}) ✓`);

  const short = cut === 'short', thinkSecs = 6;                  // 6 seconds in both cuts: the hook text says so
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const pickGap = 0.6, lead = 0.6;                              // a pause after the timer, then pick up (tPick), then lay down after pickGap
  const says = { 1: 'Move one stick. Fix the sum.', 2: `You have ${numWords(thinkSecs)} seconds.`, 3: 'Think you can spot it?' };
  const secs = Math.round(thinkSecs + lead + pickGap + 0.35), timeText = mmss(secs);    // the time on the card is the real playback time from the moment the timer starts to the result
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `Solved in ${numWords(secs)} seconds. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const thinkFrom = hookEnd + 0.1, thinkTo = thinkFrom + thinkSecs;
  const pickG = thinkTo + lead, placeG = pickG + pickGap, win = placeG + 0.35;
  const endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: 'Move <span class="y">ONE</span> stick.<br>Fix the <span class="g">sum</span>.',
    2: `You have <span class="y">${thinkSecs} seconds</span>.`,
    3: 'Think you can<br><span class="y">spot it</span>?',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: thinkFrom, to: thinkTo + 0.1, html: 'Which stick <span class="y">moves</span>?' },
      { from: thinkTo + 0.1, to: win + 0.1, html: 'Here is the <span class="g">move</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">One stick.</span> ${timeText}.<br>Beat my time.` },
    ],
    timer: { from: thinkFrom, to: thinkTo },
    data: { cells: b.cells, right: b.right, from: sol.from, to: sol.to, tPick: pickG - PHONE_IN, tPlace: placeG - PHONE_IN, timeText, streakBefore: 4 },
  };
  // ---- sound: ticks while the timer runs, a soft note for picking up and a higher one for laying down, the win is a party popper and a chord ----
  const ev = [];
  for (let k = 0; k < thinkSecs; k++) { const hi = k >= thinkSecs - 3; ev.push({ s: hi ? 'tickHi' : 'tick', at: thinkFrom + k + 0.02, vol: hi ? 0.35 : 0.25 }); }
  ev.push({ s: 'boop', at: thinkTo, vol: 0.3 }, { s: 'n57', at: pickG, vol: 0.3 }, { s: 'n64', at: placeG, vol: 0.3 });
  ev.push({ s: 'confetti', at: win - 0.02, vol: 0.5 }, { s: 'chord', at: win, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'tick', kind: 'tick', midi: 96, dur: 0.1, vol: 0.5 }, { name: 'tickHi', kind: 'tick', midi: 103, dur: 0.12, vol: 0.6 }, { name: 'boop', kind: 'boop', midi: 50, dur: 0.4, vol: 0.5 },
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    { name: 'n57', kind: 'pluck', midi: 57, dur: 0.5, vol: 0.5 }, { name: 'n64', kind: 'pluck', midi: 64, dur: 0.5, vol: 0.5 },
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, thinkFrom + 1.0, thinkTo - 0.6, pickG + 0.3, placeG + 0.12, placeG + 0.4, win + 0.1, win + 1.2, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'line') {
  // The board: the app's DAILY board of a Saturday (7 x 7, 10 numbers), made with the app's own algorithm; the day number gives the seed, so everyone gets the same board on a day.
  // Checked here: the solver finds exactly ONE line, and it is the line the reel draws, so "one line" is true.
  const b = lineBoardOfDay(LINE_DAY), n = b.size, cps = b.checkpoints;
  if (lineCount(n, cps, 2) !== 1) throw new Error('more than one line');
  const solved = lineSolve(n, cps);
  if (solved.join() !== b.solution.join() || solved[0] !== cps[0] || solved[n * n - 1] !== cps[cps.length - 1]) throw new Error('the solver line is not the drawn line');
  const seen = []; solved.forEach((c) => { if (cps.includes(c)) seen.push(c); }); if (seen.join() !== cps.join()) throw new Error('numbers out of order');
  console.log(`line: day ${LINE_DAY} (weekday ${lineWeekday(LINE_DAY)}), ${n} x ${n}, ${cps.length} numbers, exactly one line, it fills every square ✓`);

  const short = cut === 'short';
  const gapAfter = (i) => (i < 6 ? 0.34 * (short ? 0.85 : 1) : (short ? 0.085 : 0.11));
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.4, endLen = short ? 2.6 : 3.0, vd = null;
  let run = 0; for (let i = 0; i < n * n - 1; i++) run += gapAfter(i);
  const secs = Math.round(run + 1.0), timeText = mmss(secs);                  // the time on the card is the real playback time: first touch to the last square, plus a second of looking
  const says = { 1: "Today's puzzle. Draw it in one line.", 2: 'A new puzzle every day. The same for everyone.', 3: 'Looks impossible. It is not.' };
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `Solved in ${numWords(secs)} seconds. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const first = hookEnd + (short ? 0.7 : 0.9);
  const tG = []; let t = first; for (let i = 0; i < n * n; i++) { tG.push(t); t += gapAfter(i); }
  const win = tG[tG.length - 1], endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: "Today's puzzle.<br>Draw it in <span class=\"y\">ONE line</span>.",
    2: 'A <span class="y">new puzzle</span> every day.<br>The same for <span class="g">everyone</span>.',
    3: 'Looks <span class="y">impossible</span>.<br>It is not.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: win, html: "Today's puzzle. <span class=\"g\">Every square.</span>" },
      { from: win + 0.1, to: endStart, html: `<span class="g">${timeText}.</span> Beat my time.<br>New puzzle <span class="y">every day</span>.` },
    ],
    timer: null,
    data: { n, checkpoints: cps, path: b.solution, tc: tG.map((x) => x - PHONE_IN), timeText, streakBefore: 4 },
  };
  // ---- sound: a soft rising note for the squares (quiet, sparse), a higher one for each number, the win is a party popper and a chord ----
  const used = new Set(), ev = [];
  solved.forEach((c, i) => {
    const isNum = cps.includes(c);
    // a sound ONLY when the line reaches a numbered square (empty squares are silent), placed just before the head reaches the square centre (the head glides in), not frame-snapped, so it never lands after the picture
    if (!isNum) return;
    const m = isNum ? note(cps.indexOf(c) + 2, 60) : note(i % 10, 55); used.add(m);
    const lead = i === 0 ? 0.04 : Math.min(0.1, (tG[i] - tG[i - 1]) * 0.7);
    ev.push({ s: 'n' + m, at: tG[i] - lead, exact: true, vol: isNum ? 0.3 : 0.11 });
  });
  ev.push({ s: 'confetti', at: win - 0.02, vol: 0.5 }, { s: 'chord', at: win, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, tG[0] + 0.2, tG[6] + 0.1, tG[20], tG[34], tG[46], win + 0.05, win + 0.6, win + 1.4, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'fruit') {
  // The board: the app's HARD level (4 fruits, lines that are not sums, a power), made with the app's algorithm. Checked: reading the lines one after the other gives exactly the values.
  const b = fruitGenerate(FRUIT_SEED), vals = fruitRead(b);
  if (!vals || vals.join() !== b.values.join()) throw new Error('the lines do not give the values');
  if (!b.kinds.some((k) => k === 'PowerOf' || k === 'PowerBase')) throw new Error('no power line');
  const answer = String(b.last.total);
  console.log(`fruit: ${b.kinds.join(',')}, values ${b.values.join(',')}, answer ${answer} ✓`);

  const short = cut === 'short', step = short ? 1.0 : 1.3;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Every fruit is a number. Solve the last line.', 2: 'Wait, powers?', 3: 'Math with fruit.' };
  const read0 = null;
  const tapGap = 0.5, enterGap = 0.55;
  const lastLook = 1.2;
  const total0 = 4 * step + lastLook + (answer.length - 1) * tapGap + enterGap + 0.35;       // from the first line lit to the result
  const secs = Math.round(total0), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `Solved in ${numWords(secs)} seconds. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + 0.3, hi = [0, 1, 2, 3].map((i) => t0 + i * step); hi.push(t0 + 4 * step);
  const tapT = []; let tt = hi[4] + lastLook; answer.split('').forEach((d, i) => { tapT.push({ d: +d, t: tt }); tt += tapGap; }); const tEnter = tt - tapGap + enterGap;
  tapT.push({ d: 'enter', t: tEnter });
  const win = tEnter + 0.35, endStart = win + resultLen, total = endStart + endLen;
  const em = (i) => FRUIT_EM[i];                      // the board draws fruit i of the chain with the emoji of position i (FruitMathPage.kt)
  const hooks = {
    1: 'Every <span class="y">fruit</span> is a number.<br>Solve the <span class="g">last line</span>.',
    2: 'Wait,<br><span class="y">powers</span>?',
    3: 'Math with <span class="y">fruit</span>.',
  };
  const caps = [{ from: 0.3, to: hookEnd, html: hooks[hook] }];
  vals.forEach((v, i) => caps.push({ from: hi[i] - 0.05, to: hi[i + 1] - 0.05, html: `${em(i)} <span class="y">= ${v}</span>` }));
  caps.push({ from: hi[4] - 0.05, to: tEnter, html: `Now the <span class="g">last line</span>.` }, { from: win + 0.1, to: endStart, html: `<span class="g">${answer}.</span> ${timeText}.<br>Beat my time.` });
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps,
    timer: null,
    data: { lines: b.lines, last: b.last, answer, hi: hi.map((x) => x - PHONE_IN), taps: tapT.map((k) => ({ d: k.d, t: k.t - PHONE_IN })), tEnter: tEnter - PHONE_IN, timeText, streakBefore: 4 },
  };
  // ---- sound: a soft note for each line that is read (rising), a quiet tick for a key, the win is a party popper and a chord ----
  const ev = [];
  [57, 60, 64, 67, 72].forEach((m, i) => ev.push({ s: 'n' + m, at: hi[i], vol: 0.28 }));
  tapT.forEach((k) => ev.push({ s: k.d === 'enter' ? 'n72' : 'key', at: k.t, vol: k.d === 'enter' ? 0.3 : 0.3 }));
  ev.push({ s: 'confetti', at: win - 0.02, vol: 0.5 }, { s: 'chord', at: win, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    { name: 'key', kind: 'tick', midi: 96, dur: 0.1, vol: 0.5 },
    ...[57, 60, 64, 67, 72].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, hi[0] + 0.3, hi[1] + 0.3, hi[2] + 0.3, hi[3] + 0.3, hi[4] + 0.3, tapT[0].t + 0.2, tEnter + 0.1, win + 0.05, win + 1.2, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'target') {
  // The board: the app's HARD level (six numbers, one of them 10..20, a target of 100..300 that needs at least four operations), made with the app's algorithm; the reel plays the fewest steps.
  const b = targetGenerate(TARGET_SEED);
  if (b.par < 4 || b.target < 100 || b.target > 300 || b.numbers.includes(b.target)) throw new Error('not a hard board');
  // play the steps on tokens (ids 0.. in the order of the numbers; a result gets the next id and goes to the end of the row), like the game does
  let toks = b.numbers.map((v, i) => ({ id: i, value: v })), nextId = b.numbers.length; const plan = [];
  for (const s of b.steps) {
    const A = toks.find((x) => x.value === s.a), B = toks.find((x) => x.id !== A.id && x.value === s.b);
    if (!A || !B) throw new Error('step not playable');
    plan.push({ a: A.id, op: s.op, b: B.id });
    toks = toks.filter((x) => x.id !== A.id && x.id !== B.id).concat([{ id: nextId++, value: s.result }]);
  }
  if (!toks.some((x) => x.value === b.target)) throw new Error('target not reached');
  console.log(`target: [${b.numbers.join(', ')}] -> ${b.target} in ${b.par} operations (${b.steps.map((s) => `${s.a}${targetLabel(s.op)}${s.b}=${s.result}`).join(', ')}) ✓`);

  const short = cut === 'short';
  const g = short ? 0.4 : 0.5, pause = short ? 0.55 : 0.8;            // between the three taps of a move, and between moves
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Hit the target with these numbers.', 2: 'Wait, that works?', 3: 'Math brains, step forward.' };
  const lookFirst = 1.6;                                                // a moment to read the numbers before the first tap
  const run = lookFirst + plan.length * (2 * g + pause) - pause + 0.1;
  const secs = Math.round(run), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `Solved in ${numWords(plan.length)} moves. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, evs = [], stepT = [];
  plan.forEach((m, i) => { const t = t0 + i * (2 * g + pause); evs.push({ t, k: 'num', id: m.a }, { t: t + g, k: 'op', op: m.op }, { t: t + 2 * g, k: 'num', id: m.b }); stepT.push(t); });
  const win = evs[evs.length - 1].t + 0.05, endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: 'Hit the <span class="y">target</span><br>with these numbers.',
    2: 'Wait,<br>that <span class="y">works</span>?',
    3: 'Math brains,<br><span class="y">step forward</span>.',
  };
  const caps = [{ from: 0.3, to: hookEnd, html: hooks[hook] }, { from: hookEnd, to: t0 - 0.1, html: `Reach <span class="y">${b.target}</span>.` }];
  caps.push({ from: t0 - 0.05, to: win, html: `Reach <span class="y">${b.target}</span> in <span class="g">${b.par}</span> moves.` }, { from: win + 0.1, to: endStart, html: `<span class="g">${plan.length} moves.</span> ${timeText}.<br>Can you do it faster?` });
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps,
    timer: null,
    data: { numbers: b.numbers, target: b.target, par: b.par, events: evs.map((e) => ({ ...e, t: e.t - PHONE_IN })), timeText, streakBefore: 4 },
  };
  // ---- sound: a soft note for every tap (numbers lower, operations a step up); the win is a party popper and a chord ----
  const ev = [];
  evs.forEach((e) => ev.push({ s: e.k === 'op' ? 'n64' : 'n57', at: e.t, vol: 0.26 }));
  ev.push({ s: 'confetti', at: win - 0.02, vol: 0.5 }, { s: 'chord', at: win, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    { name: 'n57', kind: 'pluck', midi: 57, dur: 0.5, vol: 0.5 }, { name: 'n64', kind: 'pluck', midi: 64, dur: 0.5, vol: 0.5 },
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.3, stepT[0] + g + 0.1, stepT[0] + 2 * g + 0.2, stepT[1] + 2 * g + 0.2, stepT[2] + g + 0.1, stepT[3] + 2 * g + 0.02, win + 0.4, win + 1.4, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'arrows') {
  // The board: the app's HARD level (6 x 6, 8..10 arrows, 3..6 cells long, 1..3 free at the start), made with the app's algorithm. Exactly ONE arrow can leave at the start
  // (the hook says so), and the reel taps the arrows in an order that clears the board with no mistakes (the app's own clear order).
  const p = arrowsGenerate(ARROWS_SEED), fr = arrowsFree(p, p.arrows.map(() => true)), { order, stuck } = arrowsClear(p);
  if (stuck.length || fr.length !== 1 || p.arrows.length < 8) throw new Error('not the board the hook describes');
  // check every tap is allowed when it is made: the arrow is free among those still on the board
  { const alive = p.arrows.map(() => true); for (const a of order) { if (!arrowsFree(p, alive).includes(a)) throw new Error('a tap would be blocked'); alive[a] = false; } }
  const N = p.arrows.length;
  console.log(`arrows: ${N} arrows, one free at the start (arrow ${fr[0]}), order ${order.join(' ')}, no mistakes ✓`);

  const short = cut === 'short';
  const gapAt = (i) => (i < 3 ? (short ? 1.0 : 1.3) : (short ? 0.62 : 0.8));
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Tap the arrow that can escape.', 2: 'Empty the whole grid.', 3: `Clear all ${numWords(N)} arrows.` };
  const lookFirst = 1.8;
  let run = lookFirst; for (let i = 0; i < N - 1; i++) run += gapAt(i);
  const secs = Math.round(run + 0.8), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `Solved in ${numWords(secs)} seconds. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, taps = []; { let t = t0; order.forEach((a, i) => { taps.push({ arrow: a, t }); t += gapAt(i); }); }
  const lastDur = 0.8, win = taps[N - 1].t + lastDur + 0.05, endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: 'Tap the arrow<br>that can <span class="y">escape</span>.',
    2: 'Empty the<br><span class="y">whole grid</span>.',
    3: `Clear all <span class="y">${N} arrows</span>.`,
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: taps[0].t - 0.2, html: 'Only <span class="y">one</span> arrow has a way out.' },
      { from: taps[0].t - 0.2, to: win, html: 'Order <span class="g">matters</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${N} arrows.</span> ${timeText}.<br>Beat my time.` },
    ],
    timer: null,
    data: { n: p.size, arrows: p.arrows.map((a) => ({ cells: a.cells, dir: a.dir })), taps: taps.map((k) => ({ arrow: k.arrow, t: k.t - PHONE_IN })), timeText, streakBefore: 4 },
  };
  // ---- sound: a soft rising note for each arrow that leaves, the win is a party popper and a chord ----
  const ev = [], used = new Set();
  taps.forEach((k, i) => { const m = note(i, 52); used.add(m); ev.push({ s: 'n' + m, at: k.t, vol: 0.24 }); });
  ev.push({ s: 'confetti', at: win - 0.02, vol: 0.5 }, { s: 'chord', at: win, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.3, taps[0].t + 0.2, taps[1].t + 0.25, taps[3].t + 0.3, taps[5].t + 0.3, taps[N - 1].t + 0.3, win + 0.05, win + 1.2, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'memory') {
  // The board: the app's HARD level (8 pairs, every symbol, a 4 x 4 grid), a real shuffled layout; the reel plays it as a player with a good memory does (a card is only used after it was turned over).
  const lay = memLayout(MEM_SEED), mv = memPlay(lay, MEM_SEED);
  if (lay.length !== 16 || new Set(lay).size !== 8) throw new Error('not 8 pairs');
  const mistakes = mv.filter((m) => !m.match).length;
  // check the played moves with the app's rules: replay and make sure every move does what the script says and the board ends won
  { const matched = new Set(); for (const m of mv) { const same = lay[m.a] === lay[m.b]; if (same !== m.match || matched.has(m.a) || matched.has(m.b) || m.a === m.b) throw new Error('script breaks the rules'); if (same) { matched.add(m.a); matched.add(m.b); } } if (matched.size !== 16) throw new Error('not all pairs found'); }
  console.log(`memory: 8 pairs, ${mv.length} moves, ${mistakes} mistakes, ${mv.filter((m) => m.match && !m.recall).length} lucky matches ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Remember all eight pairs.', 2: 'How did they remember that?', 3: 'Watch every pair match.' };
  const lookFirst = 1.2;
  // the time of every flip: the second card of a move after a short moment, the next move after a moment (a longer look at two wrong cards)
  const flips = []; let run = lookFirst;
  mv.forEach((m, i) => {
    const slow = i < 2 ? 1.35 : 1;
    flips.push({ card: m.a, t: run }); run += (m.recall ? 0.5 : 0.75) * k * slow; flips.push({ card: m.b, t: run }); run += (m.match ? 0.7 : 1.1) * k * slow;
  });
  const lastFlip = flips[flips.length - 1].t, secs = Math.round(lastFlip - lookFirst + 0.45), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `${numWords(mv.length)} moves. Can you beat that?`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd; flips.forEach((f) => { f.t += t0; });
  const win = flips[flips.length - 1].t + 0.45, endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: 'Remember all<br><span class="y">8 pairs</span>.',
    2: 'How did they<br><span class="y">remember</span> that?',
    3: 'Watch every<br><span class="y">pair</span> match.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: win, html: 'Look. <span class="y">Remember</span>. <span class="g">Match</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">8 pairs.</span> ${mv.length} moves. ${timeText}.<br>Beat my score.` },
    ],
    timer: null,
    data: { lay, flips: flips.map((f) => ({ card: f.card, t: f.t - PHONE_IN })), timeText, streakBefore: 4 },
  };
  // ---- sound: a quiet tick for every card, a rising note when a pair stays, a low soft one for two wrong cards; the win is a party popper and a chord ----
  const ev = [], used = new Set(); let pairs = 0;
  mv.forEach((m, i) => {
    const a = flips[2 * i], b = flips[2 * i + 1];
    ev.push({ s: 'flip', at: a.t, vol: 0.25 }, { s: 'flip', at: b.t, vol: 0.25 });
    if (m.match) { const n = note(pairs++, 55); used.add(n); ev.push({ s: 'n' + n, at: b.t + 0.3, vol: 0.28 }); }
    else ev.push({ s: 'miss', at: b.t + 0.3, vol: 0.22 });
  });
  ev.push({ s: 'confetti', at: win - 0.02, vol: 0.5 }, { s: 'chord', at: win, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    { name: 'flip', kind: 'tick', midi: 96, dur: 0.1, vol: 0.5 }, { name: 'miss', kind: 'boop', midi: 50, dur: 0.4, vol: 0.5 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, flips[0].t + 0.5, flips[1].t + 0.5, flips[3].t + 0.7, flips[6].t + 0.5, flips[10].t + 0.5, flips[flips.length - 1].t + 0.2, win + 0.05, win + 1.2, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'tents') {
  // The board: the app's HARD level (7 x 7, 12 tents, exactly one solution, plain reasoning does not finish it), made with the app's algorithm. The reel taps the solution:
  // first the tents plain reasoning gives (the app's deduce), then the rest a little more slowly (that is the part that needs more thought).
  const b = tentsGenerate(TENTS_SEED), n = b.size, sols = tentsSolutions(n, b.trees, b.rowT, b.colT, 3);
  if (sols.length !== 1 || b.tents.size !== 12 || tentsByLogic(n, b.trees, b.rowT, b.colT, b.tents)) throw new Error('not a hard board with one solution');
  const logical = new Set(tentsDeduce(n, b.trees, b.rowT, b.colT, new Set())), easy = [...logical].sort((x, y) => x - y), hard = [...b.tents].filter((c) => !logical.has(c)).sort((x, y) => x - y);
  if (![...logical].every((c) => b.tents.has(c))) throw new Error('deduce found a cell that is not a tent');
  const order = easy.concat(hard);
  console.log(`tents: 7 x 7, 12 tents, one solution; reasoning finds ${easy.length}, the other ${hard.length} need more ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Every tree needs a tent.', 2: 'Find all twelve tents.', 3: 'Watch the camp fill up.' };
  const lookFirst = 2.0;
  const gaps = order.map((_, i) => (i < easy.length ? 0.5 * k : 0.95 * k));
  const run = lookFirst + gaps.slice(0, -1).reduce((a, c) => a + c, 0);
  const secs = Math.round(run + 0.35), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `Solved in ${numWords(secs)} seconds. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, taps = []; { let t = t0; order.forEach((c, i) => { taps.push({ cell: c, t }); t += gaps[i]; }); }
  const win = taps[taps.length - 1].t + 0.3, endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: 'Every tree<br>needs a <span class="y">tent</span>.',
    2: 'Find all <span class="y">12 tents</span>.',
    3: 'Watch the<br><span class="y">camp</span> fill up.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: taps[easy.length].t - 0.1, html: 'No two tents <span class="y">touch</span>.' },
      { from: taps[easy.length].t - 0.1, to: win, html: 'The <span class="g">numbers</span> count them.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">12 tents.</span> ${timeText}.<br>Beat my time.` },
    ],
    timer: null,
    data: { n, trees: [...b.trees], rowT: b.rowT, colT: b.colT, taps: taps.map((x) => ({ cell: x.cell, t: x.t - PHONE_IN })), timeText, streakBefore: 4 },
  };
  // ---- sound: a soft note for every tent (a little rising run), the win is a party popper and a chord ----
  const ev = [], used = new Set();
  taps.forEach((x, i) => { const m = note(i, 52); used.add(m); ev.push({ s: 'n' + m, at: x.t, vol: 0.22 }); });
  ev.push({ s: 'confetti', at: win - 0.02, vol: 0.5 }, { s: 'chord', at: win, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.4, taps[2].t + 0.3, taps[easy.length - 1].t + 0.3, taps[easy.length + 1].t + 0.3, taps[10].t + 0.3, taps[11].t + 0.1, win + 0.05, win + 1.2, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'word') {
  // The board: the app's HARD level (5 guesses, hard mode: every hint has to be used), the app's own English words. The reel player guesses CRANE, BROAD, ARMOR, ARROW.
  // Checked here: every guess is a word of the app's list and passes hard mode, and the last one is the answer.
  // --lang=tr: the app's Turkish lists, the same opening as the wordrage reel (KREMA, KALIN, KABUS) and the answer KABAK, also solved in 4 guesses
  const WLT = TR ? wordLists('tr') : null, WV = TR ? WLT.VALID : WORD_VALID, WANS = TR ? 'KABAK' : WORD_ANSWER;
  const rows0 = TR ? wordPlay(WANS, 'KREMA', 6, WLT.ANSWERS) : wordPlay(WORD_ANSWER), MAXA = 5;
  if (rows0.length !== 4 || rows0[3].word !== WANS) throw new Error('not solved in 4 guesses');
  rows0.forEach((r, i) => { if (!WV.has(r.word)) throw new Error('guess not in the list: ' + r.word); if (!wordUsesHints(r.word, rows0.slice(0, i))) throw new Error('hard mode would refuse ' + r.word); });
  console.log(`word: ${rows0.map((r) => `${r.word} ${r.res}`).join(' | ')} ✓ (hard mode, 5 guesses)`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Guess it in four tries.', 2: 'Wait, that is the word?', 3: 'Only for word nerds.' };
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: 'Solved in four guesses. Can you beat that?', end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  // typing: a letter every 0.2 s, Enter a moment after the last one; then the row flips (0.9 s) and the player looks at the colors (more for the later guesses)
  const rows = []; let t = hookEnd + 0.8;
  rows0.forEach((r, i) => {
    const tl = r.word.split('').map((_, j) => t + j * 0.2 * k), tEnter = tl[4] + 0.45 * k;
    rows.push({ word: r.word, res: r.res, tl, tEnter });
    t = tEnter + 0.9 + [1.2, 1.5, 1.6][i] * k;
  });
  const lastEnter = rows[3].tEnter, win = lastEnter + 0.9 + 0.05, endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: 'Guess it in<br><span class="y">4 tries</span>.',
    2: 'Wait, that is<br><span class="y">the word</span>?',
    3: 'Only for<br><span class="y">word nerds</span>.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: rows[1].tl[0] - 0.1, html: 'Five letters. <span class="y">Five</span> tries.' },
      { from: rows[1].tl[0] - 0.1, to: win, html: 'The colors <span class="g">narrow</span> it down.' },
      { from: win + 0.1, to: endStart, html: '<span class="g">4 guesses.</span><br>Beat that.' },
    ],
    timer: null,
    data: { maxAttempts: MAXA, rows: rows.map((r) => ({ word: r.word, res: r.res, tl: r.tl.map((x) => x - PHONE_IN), tEnter: r.tEnter - PHONE_IN })), streakBefore: 4 },
  };
  // ---- sound: a quiet tick for every key, a soft note for every tile of a row as it flips (rising), the win is a party popper and a chord ----
  const ev = [], used = new Set();
  rows.forEach((r) => {
    r.tl.forEach((x) => ev.push({ s: 'key', at: x, vol: 0.18 }));
    ev.push({ s: 'key', at: r.tEnter, vol: 0.22 });
    r.res.split('').forEach((c, j) => { const m = c === 'g' ? note(j + 2, 60) : c === 'y' ? note(j, 55) : 0; if (!m) return; used.add(m); ev.push({ s: 'n' + m, at: r.tEnter + j * 0.1 + 0.25, vol: c === 'g' ? 0.22 : 0.14 }); });
  });
  ev.push({ s: 'confetti', at: win - 0.02, vol: 0.5 }, { s: 'chord', at: win, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    { name: 'key', kind: 'tick', midi: 96, dur: 0.1, vol: 0.5 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, rows[0].tl[2] + 0.1, rows[0].tEnter + 0.35, rows[0].tEnter + 1.5, rows[1].tEnter + 1.5, rows[2].tEnter + 1.5, rows[3].tl[4] + 0.1, win + 0.05, win + 1.2, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'colorflow') {
  // The board: the app's HARD level (7 x 7, 6..7 colors), made with the app's algorithm; the search ran to the end and found exactly ONE solution (the hook says so).
  const b = flowGenerate(FLOW_SEED), n = b.size, s2 = flowSearch(n, b.pairs, 2, 150000);
  if (!b.unique || !s2.complete || s2.solutions.length !== 1) throw new Error('not a board with exactly one solution');
  const paths = s2.solutions[0], N = b.pairs.length;
  // check the strokes with the app's rules: each path starts on a dot, steps by a side, ends on the other dot of its color, no cell twice, all cells covered
  { const used = new Set(); paths.forEach((p, c) => { const [a, z] = b.pairs[c]; if (p[0] !== a || p[p.length - 1] !== z) throw new Error('path does not join its dots'); p.forEach((x, i) => { if (used.has(x)) throw new Error('cell twice'); used.add(x); if (i && Math.abs(Math.floor(x / n) - Math.floor(p[i - 1] / n)) + Math.abs((x % n) - (p[i - 1] % n)) !== 1) throw new Error('not a neighbour'); }); }); if (used.size !== n * n) throw new Error('not every cell covered'); }
  console.log(`colorflow: ${n} x ${n}, ${N} colors, exactly one solution (the search ran to the end), ${N} strokes cover all ${n * n} cells ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = TR ? { 1: 'Bütün renkleri birleştir.', 2: 'Bütün tahtayı doldur.', 3: 'Tek tahta. Tek çözüm.' } : { 1: 'Connect every colour.', 2: 'Fill the whole board.', 3: 'One board. One solution.' };
  const dist = (c) => Math.abs(Math.floor(b.pairs[c][0] / n) - Math.floor(b.pairs[c][1] / n)) + Math.abs((b.pairs[c][0] % n) - (b.pairs[c][1] % n));
  const order = [...Array(N).keys()].sort((x, y) => dist(x) - dist(y) || x - y);
  const lookFirst = 1.8, pause = 0.45 * k;
  const dtOf = (i) => (i < 2 ? 0.13 : 0.085) * k;
  let run = 0; order.forEach((c, i) => { run += (paths[c].length - 1) * dtOf(i) + (i < N - 1 ? pause : 0); });
  const secs = Math.round(run + 0.35 + 0.5), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = TR ? { hook: says[hook], result: `${secs} saniyede çözdüm. Süremi geç.`, end: 'BrainScroll. Her türden zeka oyunu. Tek akış.' } : { hook: says[hook], result: `Solved in ${numWords(secs)} seconds. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const strokes = []; { let t = hookEnd + lookFirst; order.forEach((c, i) => { const tt = paths[c].map((_, j) => t + j * dtOf(i)); strokes.push({ color: c, t: tt }); t = tt[tt.length - 1] + pause; }); }
  const win = strokes[N - 1].t[strokes[N - 1].t.length - 1] + 0.35, endStart = win + resultLen, total = endStart + endLen;
  const hooks = TR ? {
    1: 'Bütün renkleri<br><span class="y">birleştir</span>.',
    2: 'Bütün <span class="y">tahtayı</span><br>doldur.',
    3: 'Tek tahta.<br><span class="y">Tek çözüm</span>.',
  } : {
    1: 'Connect every<br><span class="y">color</span>.',
    2: 'Fill the<br><span class="y">whole board</span>.',
    3: 'One board.<br><span class="y">One solution</span>.',
  };
  timeline = {
    kind, fps: FPS, lang,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: TR ? [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: strokes[2].t[0], html: 'Her noktanın bir <span class="y">eşi</span> var.' },
      { from: strokes[2].t[0], to: win, html: 'Her <span class="g">hücre</span> dolacak.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${N} çizgi.</span> ${timeText}.<br>Süremi geç.` },
    ] : [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: strokes[2].t[0], html: 'Every dot has a <span class="y">partner</span>.' },
      { from: strokes[2].t[0], to: win, html: 'Every <span class="g">cell</span> gets filled.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${N} strokes.</span> ${timeText}.<br>Beat my time.` },
    ],
    timer: null,
    data: { n, pairs: b.pairs, paths, strokes: strokes.map((s) => ({ color: s.color, t: s.t.map((x) => x - PHONE_IN) })), timeText, streakBefore: 4 },
  };
  // ---- sound: a soft note when a stroke starts and a higher one when it joins its dot (a rising run), the win is a party popper and a chord ----
  const ev = [], used = new Set();
  strokes.forEach((s, i) => { const a = note(i, 52), z = note(i + 2, 60); used.add(a); used.add(z); ev.push({ s: 'n' + a, at: s.t[0], vol: 0.2 }, { s: 'n' + z, at: s.t[s.t.length - 1], vol: 0.24 }); });
  ev.push({ s: 'confetti', at: win - 0.02, vol: 0.5 }, { s: 'chord', at: win, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  const mid = (i) => strokes[i].t[Math.floor(strokes[i].t.length / 2)];
  stills = [0.8, hookEnd - 0.2, strokes[0].t[0] - 0.4, mid(0), mid(2), mid(4), mid(N - 1), win - 0.1, win + 0.05, win + 1.2, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'fences') {
  // The board: the app's HARD level (8 x 8, at most 26 numbers, finished by the rules plus "try a mark and see"), made with the app's algorithm. The reel draws the loop around, edge by edge.
  const b = fenceGenerate(FENCE_SEED), n = b.n, g = fenceGeometry(n);
  if (!fenceSolved(g, b.clues, b.lines)) throw new Error('the lines are not a closed loop that meets every number');
  // walk the loop: start at the first line, go from dot to dot (every dot has two lines)
  const lineEdges = b.lines.map((l, e) => (l ? e : -1)).filter((e) => e >= 0), walk = [];
  { let e = lineEdges[0], dot = g.edgeDots[e][1]; walk.push(e); while (walk.length < lineEdges.length) { const nx = g.dotEdges[dot].find((x) => b.lines[x] && x !== e); e = nx; walk.push(e); dot = g.edgeDots[e][0] === dot ? g.edgeDots[e][1] : g.edgeDots[e][0]; } }
  if (new Set(walk).size !== lineEdges.length) throw new Error('the loop is not one piece');
  console.log(`fences: ${n} x ${n}, ${b.clues.filter((c) => c >= 0).length} numbers, a loop of ${walk.length} lines, closed and every number met ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'How many lines?', 2: 'Watch the loop close.', 3: 'One loop. No crossings.' };
  const lookFirst = 2.0, dt = 0.16 * k;
  const secs = Math.round(lookFirst + (walk.length - 1) * dt + 0.35), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `Forty-six lines. Solved in ${numWords(secs)} seconds. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    if (walk.length !== 46) throw new Error('update the voice line: the loop has ' + walk.length + ' lines');
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, edges = walk.map((e, i) => ({ edge: e, t: t0 + i * dt }));
  const lastT = edges[edges.length - 1].t, win = lastT + 0.35, endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: 'How many<br><span class="y">lines</span>?',
    2: 'Watch the<br><span class="y">loop</span> close.',
    3: 'One loop.<br><span class="y">No crossings</span>.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: t0 - 0.1, html: 'Each <span class="y">number</span> counts its sides.' },
      { from: t0 - 0.1, to: lastT + 0.2, html: 'One loop. <span class="g">Every number</span> happy.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${walk.length} lines.</span> ${timeText}.<br>Beat my time.` },
    ],
    timer: null,
    data: { n, clues: b.clues, dt, edges: edges.map((x) => ({ edge: x.edge, t: x.t - PHONE_IN })), timeText, streakBefore: 4 },
  };
  // ---- sound: a very quiet soft note for every few lines (a slow rising run), the win is a party popper and a chord ----
  const ev = [], used = new Set();
  edges.forEach((x, i) => { if (i % 3) return; const m = note(Math.floor(i / 3) % 10, 52); used.add(m); ev.push({ s: 'n' + m, at: x.t, vol: 0.16 }); });
  ev.push({ s: 'confetti', at: lastT - 0.02, vol: 0.5 }, { s: 'chord', at: lastT, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.4, edges[8].t + 0.1, edges[20].t + 0.1, edges[32].t + 0.1, edges[edges.length - 2].t + 0.1, lastT + 0.05, win + 0.05, win + 1.2, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'mirror') {
  // The board: the app's HARD level (8 x 8, the diagonal or the half turn), made with the app's algorithm. The answer is not a search: every cell of the empty half is the picture of its partner,
  // so the fewest taps are the cells to paint (the hook of the challenge cut says how many). The reel paints exactly those cells, one tap each.
  const b = mirrorGenerate(MIRROR_SEED), n = b.n, fill = mirrorFill(n, b.axis), toPaint = fill.filter((c) => mirrorTarget(n, b.axis, b.pattern, c));
  if (toPaint.length !== mirrorPainted(n, b.axis, b.pattern) || toPaint.length !== 13) throw new Error('update the hook: the board needs ' + toPaint.length + ' taps');
  if (toPaint.some((c) => mirrorGiven(n, b.axis, c))) throw new Error('a given cell would be tapped');
  console.log(`mirror: ${n} x ${n}, axis ${b.axis}, ${fill.length} cells to fill, ${toPaint.length} to paint (one tap each) ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Make both sides match.', 2: 'Paint the other half.', 3: 'Mirror it in thirteen taps.' };
  const lookFirst = 2.2, gapAt = (i) => (i < 3 ? 0.55 : 0.32) * k;
  let run = lookFirst; for (let i = 0; i < toPaint.length - 1; i++) run += gapAt(i);
  const secs = Math.round(run + 0.35), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `Solved in ${numWords(secs)} seconds. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, taps = []; { let t = t0; toPaint.forEach((c, i) => { taps.push({ cell: c, t }); t += gapAt(i); }); }
  const lastT = taps[taps.length - 1].t, win = lastT + 0.35, endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: 'Make both<br><span class="y">sides</span> match.',
    2: 'Paint the<br><span class="y">other half</span>.',
    3: 'Mirror it in<br><span class="y">13 taps</span>.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: t0 - 0.1, html: 'The ready half <span class="y">shows the way</span>.' },
      { from: t0 - 0.1, to: win, html: 'Paint the <span class="g">mirror image</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">13 taps.</span> ${timeText}.<br>Beat my time.` },
    ],
    timer: null,
    data: { n, axis: b.axis, pattern: b.pattern, taps: taps.map((x) => ({ cell: x.cell, t: x.t - PHONE_IN })), timeText, streakBefore: 4 },
  };
  // ---- sound: a soft note for every painted cell (a rising run), the win is a party popper and a chord ----
  const ev = [], used = new Set();
  taps.forEach((x, i) => { const m = note(i % 10, 55); used.add(m); ev.push({ s: 'n' + m, at: x.t, vol: 0.2 }); });
  ev.push({ s: 'confetti', at: lastT - 0.02, vol: 0.5 }, { s: 'chord', at: lastT, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.4, taps[2].t + 0.2, taps[6].t + 0.2, taps[10].t + 0.2, lastT + 0.05, win + 0.05, win + 1.2, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'codebreaker') {
  // The board: the app's HARD level (5 pegs, 8 colors, a color may repeat), made with the app's algorithm. The reel player guesses 01233 first, then always a code that still fits every clue so far
  // (the app's own CodeSolver.nextGuess). Checked: it takes exactly 5 guesses, every guess is an allowed one, and after the 4th clue exactly ONE code is left (so "the last clue gives it away" is true).
  const secret = codeGenerate(CODE_SEED), g0 = codePlay(secret, CODE_OPENER);
  if (g0.length !== 5 || g0[4].fb !== 'EEEEE') throw new Error('not solved in 5 guesses');
  if (codeCandidates(g0.slice(0, 4)).length !== 1) throw new Error('the 4th clue does not leave one code');
  g0.forEach((x) => { if (x.colors.length !== 5 || x.colors.some((c) => c < 0 || c > 7) || x.fb !== codeFeedback(secret, x.colors)) throw new Error('bad guess'); });
  console.log(`codebreaker: code ${secret.join('')}, guesses ${g0.map((x) => x.colors.join('') + ' ' + x.fb).join(' | ')}; one code left after the 4th clue ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Crack it in five tries.', 2: 'The last clue gives it away.', 3: 'Mastermind fans.' };
  const lookFirst = 1.8, pickGap = 0.24 * k, checkGap = 0.4 * k, pause = (i) => (i < 2 ? 1.5 : 1.15) * k;
  // times (from the moment the page is shown): five color taps, then the check key; then a moment to read the rings
  const guesses = []; let t = hookEnd + lookFirst; const t0 = t;
  g0.forEach((x, i) => { const picks = x.colors.map((_, j) => t + j * pickGap), tCheck = picks[4] + checkGap; guesses.push({ colors: x.colors, fb: x.fb, picks, tCheck }); t = tCheck + pause(i); });
  const lastCheck = guesses[4].tCheck, secs = Math.round(lastCheck + 0.35 - t0);
  const timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `Cracked in five tries. Solved in ${numWords(secs)} seconds. Can you beat that?`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
    // the page time moved with hookEnd: shift every time by the difference
    const dh = hookEnd - (short ? 2.2 : 3.0); if (dh > 0) guesses.forEach((g) => { g.picks = g.picks.map((x) => x + dh); g.tCheck += dh; });
  }
  const lastT = guesses[4].tCheck, win = lastT + 0.35, endStart = win + resultLen, total = endStart + endLen, firstPick = guesses[0].picks[0];
  const hooks = {
    1: 'Crack it in<br><span class="y">5 tries</span>.',
    2: 'The last clue<br><span class="y">gives it away</span>.',
    3: '<span class="y">Mastermind</span> fans.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: guesses[1].picks[0] - 0.1, html: 'The <span class="y">rings</span> tell you what is close.' },
      { from: guesses[1].picks[0] - 0.1, to: guesses[4].picks[0] - 0.1, html: 'Every clue <span class="g">narrows</span> it.' },
      { from: guesses[4].picks[0] - 0.1, to: win, html: 'One code <span class="g">left</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">5 tries.</span> ${timeText}.<br>Beat that.` },
    ],
    timer: null,
    data: { length: 5, guesses: guesses.map((g) => ({ colors: g.colors, fb: g.fb, picks: g.picks.map((x) => x - PHONE_IN), tCheck: g.tCheck - PHONE_IN })), timeText, streakBefore: 4 },
  };
  // ---- sound: a quiet tick for every color, a soft note for the check (rising with the number of exact rings), the win is a party popper and a chord ----
  const ev = [], used = new Set();
  guesses.forEach((g, i) => {
    g.picks.forEach((x) => ev.push({ s: 'key', at: x, vol: 0.16 }));
    const exact = g.fb.split('').filter((c) => c === 'E').length, m = note(exact, 55); used.add(m); ev.push({ s: 'n' + m, at: g.tCheck + 0.05, vol: 0.22 });
  });
  ev.push({ s: 'confetti', at: lastT + 0.2, vol: 0.5 }, { s: 'chord', at: lastT + 0.22, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    { name: 'key', kind: 'tick', midi: 96, dur: 0.1, vol: 0.5 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, firstPick - 0.3, guesses[0].picks[3] + 0.1, guesses[0].tCheck + 0.3, guesses[2].tCheck + 0.3, guesses[3].tCheck + 0.5, guesses[4].picks[4] + 0.1, win + 0.05, win + 1.2, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'slide') {
  // The board: the app's HARD level (4 x 4, 15 tiles), made with the app's algorithm. The reel plays the shortest way in tile steps (IDA*), the steps of the empty cell in a straight line being one tap, as in the app.
  // Checked: replaying the taps with the app's rule (a tap on a tile in line with the empty cell slides it and the tiles between) solves the board.
  const start = slideGenerate(SLIDE_SEED), steps = slideSolve(start);
  if (!steps) throw new Error('no solution found');
  const tapCells = slideTaps(start, steps), N = tapCells.length;
  { const t = start.slice(); for (const cell of tapCells) { const blank = t.indexOf(0), inRow = Math.floor(cell / 4) === Math.floor(blank / 4), inCol = cell % 4 === blank % 4; if (cell === blank || (!inRow && !inCol)) throw new Error('a tap that does nothing'); const step = inRow ? (cell < blank ? 1 : -1) : (cell < blank ? 1 : -1) * 4; let gap = blank; while (gap !== cell) { t[gap] = t[gap - step]; gap -= step; } t[cell] = 0; } if (!slideIsSolved(t)) throw new Error('the taps do not solve the board'); }
  if (N !== 24) throw new Error('update the hook text: the solution has ' + N + ' taps');
  console.log(`slide: 4 x 4, distance ${slideDistance(start)}, ${steps.length} tile steps = ${N} taps, solved ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Can you do it in twenty-four moves?', 2: 'Watch it slide into place.', 3: 'Put one to fifteen in order.' };
  const lookFirst = 2.2, gapAt = (i) => (i < 3 ? 0.75 : 0.48) * k;
  let run = lookFirst; for (let i = 0; i < N - 1; i++) run += gapAt(i);
  const secs = Math.round(run + 0.25), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `Twenty-four moves. Solved in ${numWords(secs)} seconds. Can you beat that?`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, taps = []; { let t = t0; tapCells.forEach((c, i) => { taps.push({ cell: c, t }); t += gapAt(i); }); }
  const lastT = taps[N - 1].t, win = lastT + 0.25, endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: 'Can you do it<br>in <span class="y">24 moves</span>?',
    2: 'Watch it<br><span class="y">slide</span> into place.',
    3: 'Put <span class="y">1 to 15</span><br>in order.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: t0 - 0.1, html: 'Tap a tile. It <span class="y">slides</span>.' },
      { from: t0 - 0.1, to: win, html: 'The tiles <span class="g">settle</span> one by one.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${N} moves.</span> ${timeText}.<br>Beat my time.` },
    ],
    timer: null,
    data: { cols: 4, rows: 4, start, taps: taps.map((x) => ({ cell: x.cell, t: x.t - PHONE_IN })), timeText, streakBefore: 4 },
  };
  // ---- sound: a soft note for every slide (a slow wandering run), the win is a party popper and a chord ----
  const ev = [], used = new Set();
  taps.forEach((x, i) => { const m = note((i * 2) % 10, 52); used.add(m); ev.push({ s: 'n' + m, at: x.t, vol: 0.18 }); });
  ev.push({ s: 'confetti', at: lastT + 0.2, vol: 0.5 }, { s: 'chord', at: lastT + 0.22, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.4, taps[2].t + 0.1, taps[8].t + 0.1, taps[14].t + 0.1, taps[20].t + 0.1, lastT + 0.1, win + 0.05, win + 1.2, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'rectangles') {
  // The board: the app's HARD level (8 x 8, rectangles up to 12 cells, at least 12 of them), made with the app's algorithm; the solver finds exactly ONE way to divide it.
  // The reel lays the rectangles in the order a careful player does (the number with the fewest places left first), each with one drag from its top left cell to its bottom right cell.
  const b = rectGenerate(RECT_SEED), n = b.n, sols = rectSolve(n, b.numbers, 3);
  if (sols.length !== 1) throw new Error('not exactly one solution');
  const order = rectOrder(n, b.numbers, b.solution), N = order.length;
  { const taken = new Set(); for (const r of order) { const cs = rectCells(n, r), inside = cs.filter((c) => b.numbers[c] > 0); if (inside.length !== 1 || b.numbers[inside[0]] !== r.w * r.h || cs.some((c) => taken.has(c))) throw new Error('a rectangle the app would refuse'); cs.forEach((c) => taken.add(c)); } if (taken.size !== n * n) throw new Error('not every cell covered'); }
  if (N !== 15) throw new Error('update the hook text: the board has ' + N + ' rectangles');
  console.log(`rectangles: ${n} x ${n}, ${N} rectangles, exactly one solution, every one allowed and the board covered ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Every number is an area.', 2: 'Cut it into fifteen rectangles.', 3: 'Watch the grid get cut.' };
  const lookFirst = 2.2, dragLen = (r) => (0.3 + 0.05 * (r.w + r.h)) * k, gap = 0.28 * k;
  let run = lookFirst; order.forEach((r, i) => { run += dragLen(r) + (i < N - 1 ? gap : 0); });
  const secs = Math.round(run + 0.35 - lookFirst + 1.0), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `Solved in ${numWords(secs)} seconds. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, rects = []; { let t = t0; order.forEach((r) => { const d = dragLen(r); rects.push({ x: r.x, y: r.y, w: r.w, h: r.h, clue: r.clue, tDown: t, tUp: t + d }); t += d + gap; }); }
  const lastUp = rects[N - 1].tUp, win = lastUp + 0.35, endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: 'Every number<br>is an <span class="y">area</span>.',
    2: 'Cut it into<br><span class="y">15 rectangles</span>.',
    3: 'Watch the grid<br>get <span class="y">cut</span>.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: t0 - 0.1, html: 'Each rectangle holds <span class="y">one number</span>.' },
      { from: t0 - 0.1, to: win, html: 'Rectangles <span class="g">only</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">15 rectangles.</span> ${timeText}.<br>Beat my time.` },
    ],
    timer: null,
    data: { n, numbers: b.numbers, clueCells: b.numbers.map((v, i) => (v > 0 ? i : -1)).filter((i) => i >= 0), rects: rects.map((r) => ({ ...r, tDown: r.tDown - PHONE_IN, tUp: r.tUp - PHONE_IN })), timeText, streakBefore: 4 },
  };
  // ---- sound: a soft note when a rectangle is laid (a slow rising run), the win is a party popper and a chord ----
  const ev = [], used = new Set();
  rects.forEach((r, i) => { const m = note(i % 10, 52); used.add(m); ev.push({ s: 'n' + m, at: r.tUp, vol: 0.2 }); });
  ev.push({ s: 'confetti', at: lastUp, vol: 0.5 }, { s: 'chord', at: lastUp + 0.02, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.4, (rects[1].tDown + rects[1].tUp) / 2, rects[5].tUp + 0.1, (rects[9].tDown + rects[9].tUp) / 2, rects[13].tUp + 0.1, lastUp + 0.05, win + 0.05, win + 1.2, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'jigsaw') {
  // The board: the app's HARD level of the jigsaw sudoku (22 givens, nine crooked regions of nine cells), made with the app's algorithm and finished by singles alone. Checked here: every placement is legal
  // (a naked single: ONE candidate; a hidden single: the digit has one place in a row, column or region), the digits are the solution's, and the FIRST digit is a 7 (the hook asks to spot it).
  const B = jigsawBoard(JIGSAW_SEED), order = jigsawOrder(B.givens, B.region);
  if (B.clues !== 22 || !order || order.length !== 59) throw new Error('board must have 22 givens and fall to singles');
  if (B.solution[order[0].cell] !== 7 || order[0].digit !== 7) throw new Error('the first digit must be a 7 (the hook)');
  { const units = jigsawUnits(B.region), g = B.givens.slice(), cand = (c) => { let m = 0x1FF; for (const u of units) if (u.includes(c)) for (const x of u) if (g[x]) m &= ~(1 << (g[x] - 1)); return m; };
    order.forEach((s) => { if (B.solution[s.cell] !== s.digit) throw new Error('wrong digit');
      if (s.kind === 'naked') { if (cand(s.cell) !== (1 << (s.digit - 1))) throw new Error('not a naked single'); }
      else if (!units.some((u) => u.includes(s.cell) && u.filter((c) => !g[c] && (cand(c) & (1 << (s.digit - 1)))).length === 1 && !u.some((c) => g[c] === s.digit))) throw new Error('not a hidden single');
      g[s.cell] = s.digit; });
    if (g.some((v) => !v)) throw new Error('board not full'); }
  console.log(`jigsaw: seed ${JIGSAW_SEED}, ${B.clues} givens, ${order.length} placed by singles (${order.filter((s) => s.kind === 'naked').length} naked, ${order.filter((s) => s.kind === 'hidden').length} hidden), the first digit is a 7 at cell ${order[0].cell} ✓`);

  const short = cut === 'short', SLOW = short ? 4 : 5, FAST = short ? 0.18 : 0.21, TAP = 0.09;
  const rel = []; let tr = 0;
  order.forEach((s, i) => {
    if (i === 0) { rel.push({ sel: -0.35, key: 0 }); return; }
    const gap = i === 1 ? 0.9 : i < SLOW ? 0.55 : FAST - TAP, hold = i < SLOW ? 0.45 : TAP;
    const sel = tr + gap; rel.push({ sel, key: sel + hold }); tr = sel + hold;
  });
  const solveSecs = tr + 1.0, secs = Math.round(solveSecs), timeText = mmss(secs);
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.4, endLen = short ? 2.6 : 3.0;
  if (soundMode === 'S2') {
    const say = { hook: { 1: 'Sudoku with crooked boxes.', 2: 'Can you spot the seven?', 3: 'Sudoku was too easy?' }[hook], result: `Solved in ${numWords(secs)} seconds. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    const vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
    voiceDur = vd;
  }
  const key0 = hookEnd + 0.9, base = key0, firstSel = 0.9;
  const steps = order.map((s, i) => ({ cell: s.cell, digit: s.digit, tSel: i === 0 ? base - 0.6 : base + rel[i].sel, tKey: base + rel[i].key }));
  const lastK = steps[steps.length - 1].tKey, win = lastK + 0.75, endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: 'Sudoku with<br><span class="y">crooked</span> boxes.',
    2: 'Can you spot<br><span class="y">the 7</span>?',
    3: 'Sudoku was<br><span class="y">too easy</span>?',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: steps[1].tSel - 0.05, html: 'One cell. <span class="y">One number</span>.' },
      { from: steps[1].tSel - 0.05, to: win + 0.1, html: 'Same rules. <span class="g">Crooked</span> boxes.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">Solved.</span> ${timeText}.<br>Beat my time.` },
    ],
    timer: null,
    data: { title: 'Jigsaw Sudoku', regions: B.region, givens: B.givens, steps: steps.map((s) => ({ cell: s.cell, digit: s.digit, tSel: s.tSel - PHONE_IN, tKey: s.tKey - PHONE_IN })), timeText, streakBefore: 4 },
  };
  // ---- sound: a marimba note for every digit, rising in runs (clean sines, no noise); the win is a party popper and a soft chord ----
  const used = new Set(), ev = [];
  steps.forEach((s, i) => { const m = note(i % 10, 55); used.add(m); ev.push({ s: 'n' + m, at: s.tKey, vol: i < SLOW ? 0.3 : 0.17 }); });
  ev.push({ s: 'confetti', at: win - 0.02, vol: 0.5 }, { s: 'chord', at: win, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (voiceDur) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.6, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, steps[0].tSel + 0.1, steps[0].tKey + 0.2, steps[1].tSel + 0.1, steps[1].tKey + 0.3, steps[20].tKey + 0.1, steps[40].tKey + 0.1, lastK - 0.05, lastK + 0.3, win + 0.1, win + 1.2, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'blockout') {
  // The board: the app's HARD level (5 x 5, the shortest way at least 13 moves), made with the app's algorithm. The reel plays the SHORTEST way (breadth first search), each move one drag of a block.
  // Checked: replaying the moves with the app's rule (a block slides along its line as far as nothing is in the way) drives the target out of the exit in exactly "Fewest N" moves.
  const b = blockGenerate(BLOCK_SEED), n = b.size, moves0 = blockShortest(n, b.shapes, b.start);
  if (!moves0 || moves0.length !== b.par || b.par < 13) throw new Error('not a hard board with its shortest way');
  { const pos = b.start.slice(); for (const m of moves0) { const [lo, hi] = blockRange(n, b.shapes, pos, m.piece); if (m.to < lo || m.to > hi || m.to === pos[m.piece]) throw new Error('a move the app would refuse'); pos[m.piece] = m.to; } if (!blockSolved(n, b.shapes, pos)) throw new Error('not solved'); }
  const N = moves0.length;
  if (N !== 13) throw new Error('update the hook text: the board needs ' + N + ' moves');
  console.log(`blockout: ${n} x ${n}, ${b.shapes.length} pieces, the shortest way is ${N} moves, replayed with the app's rule: the target reaches the exit ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Free the orange block.', 2: 'Watch the way open up.', 3: 'Clear it in thirteen moves.' };
  const lookFirst = 2.2, drag = (i) => (i < 3 ? 0.5 : 0.36) * k, gap = (i) => (i < 3 ? 0.55 : 0.3) * k;
  let run = lookFirst; moves0.forEach((_, i) => { run += drag(i) + (i < N - 1 ? gap(i) : 0); });
  const secs = Math.round(run - lookFirst + 1.0 + 0.4), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `Thirteen moves. Solved in ${numWords(secs)} seconds. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, pos = b.start.slice(), moves = []; { let t = t0; moves0.forEach((m, i) => { const d = drag(i); moves.push({ piece: m.piece, from: pos[m.piece], to: m.to, tDown: t, tUp: t + d }); pos[m.piece] = m.to; t += d + gap(i); }); }
  const lastUp = moves[N - 1].tUp, win = lastUp + 0.3, endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: 'Free the<br><span class="y">orange</span> block.',
    2: 'Watch the<br><span class="y">way</span> open up.',
    3: 'Clear it in<br><span class="y">13 moves</span>.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: t0 - 0.1, html: 'Slide the blocks. <span class="y">Clear the way</span>.' },
      { from: t0 - 0.1, to: win, html: 'One slide at a <span class="g">time</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">13 moves.</span> ${timeText}.<br>Beat my time.` },
    ],
    timer: null,
    data: { size: n, shapes: b.shapes, start: b.start, par: b.par, moves: moves.map((m) => ({ ...m, tDown: m.tDown - PHONE_IN, tUp: m.tUp - PHONE_IN })), timeText, streakBefore: 4 },
  };
  // ---- sound: a soft note when a block settles (a slow wandering run), the win is a party popper and a chord ----
  const ev = [], used = new Set();
  moves.forEach((m, i) => { const mm = note((i * 2) % 10, 52); used.add(mm); ev.push({ s: 'n' + mm, at: m.tUp, vol: 0.2 }); });
  ev.push({ s: 'confetti', at: lastUp + 0.1, vol: 0.5 }, { s: 'chord', at: lastUp + 0.12, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.4, (moves[0].tDown + moves[0].tUp) / 2, moves[3].tUp + 0.1, moves[7].tUp + 0.1, moves[11].tUp + 0.1, (moves[12].tDown + moves[12].tUp) / 2, win + 0.05, win + 1.2, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'flashgrid') {
  // The run: the app's HARD level (5 x 5, 4 tiles in the first round, one more each round). The reel plays what a person does: clears rounds 1 and 2 (4 and 5 tiles), and in round 3 (6 tiles) finds three
  // and then touches a tile that was NOT lit (next to a lit one): the run ends with 2 rounds cleared and 5 tiles held (the result card of the app). Every time is the app's: a round is lit for
  // 900 ms + 350 ms a tile, a cleared round stays green for 700 ms.
  const CLEARED = 2, short = cut === 'short';
  const pats = [0, 1, 2].map((r) => flashPattern(FLASH_SEED, r));
  pats.forEach((p, r) => { if (p.length !== flashTiles(r) || new Set(p).size !== p.length) throw new Error('bad pattern'); });
  console.log(`flashgrid: ${FLASH_SIZE} x ${FLASH_SIZE}, rounds of ${pats.map((p) => p.length).join(', ')} tiles; the run ends in round 3 on a tile that was not lit ✓`);

  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.4, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Remember what flashed.', 2: 'How many can you hold?', 3: 'A few seconds to remember.' };
  const lookFirst = 1.5, react = 0.6, tapGap = short ? 0.3 : 0.35, between = 0.7;
  const orderOf = (p) => { const a = p.slice(); for (let i = a.length - 1; i > 0; i--) { const j = (i * 7 + 3) % (i + 1); [a[i], a[j]] = [a[j], a[i]]; } return a; };   // a fixed shuffle: tiles are touched in any order
  // times from the moment the page is shown (shifted by the hook length later)
  const rel = []; let t = lookFirst; const tStartRel = t;
  for (let r = 0; r < 3; r++) {
    const tShow = t, tGuess = tShow + flashShow(pats[r].length) / 1000;
    const order = orderOf(pats[r]), taps = []; let tt = tGuess + react;
    if (r < CLEARED) { order.forEach((tile) => { taps.push({ t: tt, tile }); tt += tapGap; }); const tCleared = tt - tapGap; rel.push({ pattern: pats[r], tShow, tGuess, taps, tCleared }); t = tCleared + between; }
    else { const part = order.slice(0, 3); part.forEach((tile) => { taps.push({ t: tt, tile }); tt += tapGap; }); const miss = flashNearMiss(pats[r], part); tt += 0.5; taps.push({ t: tt, tile: miss }); rel.push({ pattern: pats[r], tShow, tGuess, taps, tMiss: tt, miss }); }
  }
  const missRel = rel[2].tMiss, runSecs = missRel - tStartRel;
  const rounds = CLEARED, held = flashTiles(rounds - 1);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `${numWords(rounds)} rounds. ${numWords(held)} tiles held. Can you beat that?`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const sh = hookEnd, R = rel.map((q) => ({ pattern: q.pattern, tShow: q.tShow + sh, tGuess: q.tGuess + sh, taps: q.taps.map((x) => ({ t: x.t + sh, tile: x.tile })), tCleared: q.tCleared != null ? q.tCleared + sh : undefined }));
  const tStart = tStartRel + sh, tMiss = missRel + sh, win = tMiss + 0.45, endStart = win + resultLen, total = endStart + endLen;
  const hooks = {
    1: 'Remember what<br><span class="y">flashed</span>.',
    2: 'How many can<br>you <span class="y">hold</span>?',
    3: 'A few seconds<br>to <span class="y">remember</span>.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: tStart, html: 'It lights up. Then it is <span class="y">gone</span>.' },
      { from: tStart, to: R[1].tShow, html: 'Every round gets <span class="g">harder</span>.' },
      { from: R[1].tShow, to: tMiss + 0.2, html: 'One more <span class="y">tile</span> every round.' },
      { from: win + 0.1, to: endStart, html: `<span class="y">${rounds} rounds.</span> ${held} tiles.<br>Beat that.` },
    ],
    timer: null,
    data: { size: FLASH_SIZE, rounds: R.map((q) => ({ ...q, tShow: q.tShow - PHONE_IN, tGuess: q.tGuess - PHONE_IN, taps: q.taps.map((x) => ({ t: x.t - PHONE_IN, tile: x.tile })), tCleared: q.tCleared != null ? q.tCleared - PHONE_IN : undefined })), tStart: tStart - PHONE_IN, tMiss: tMiss - PHONE_IN, missTile: rel[2].miss, cleared: rounds, held, streakBefore: 4 },
  };
  // ---- sound: a soft note for every tile of a round that lights (rising), a quiet tick for every tile touched, a low soft one for the wrong tile ----
  const ev = [], used = new Set();
  R.forEach((q) => { q.pattern.forEach((tile, i) => { const m = note(i % 10, 55); used.add(m); ev.push({ s: 'n' + m, at: q.tShow + i * 0.05, vol: 0.12 }); }); q.taps.forEach((x, i) => ev.push({ s: i === q.taps.length - 1 && q.tCleared == null ? 'miss' : 'key', at: x.t, vol: 0.22 })); });
  ev.push({ s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 }, { name: 'key', kind: 'tick', midi: 96, dur: 0.1, vol: 0.5 }, { name: 'miss', kind: 'boop', midi: 50, dur: 0.4, vol: 0.5 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.4, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, tStart - 0.3, R[0].tShow + 0.8, R[0].tGuess + 0.5, R[0].tCleared + 0.3, R[1].tShow + 1.0, R[1].tGuess + 1.0, R[2].tShow + 1.0, R[2].taps[2].t + 0.1, tMiss + 0.1, win + 0.1, win + 1.2, endStart + 1.2];
}

// =====================================================================================================================
if (kind === 'mines') {
  // The board: the app's HARD level (9 x 9, 18 mines), made with the app's algorithm: the first open (the middle) and its neighbours are free, and logic alone finishes the board (the generator keeps trying until it does).
  // Checked here: replaying the taps with the app's rules never opens a mine, every tap opens a cell that logic knows is safe (except the first), and the last tap leaves every cell without a mine open.
  const { board, taps: taps0 } = minesGenerate(MINES_SEED), total = MINES_ROWS * MINES_COLS;
  if (board.filter(Boolean).length !== MINES_COUNT) throw new Error('not 18 mines');
  { const open = new Array(total).fill(false); taps0.forEach((tp, i) => { if (board[tp.cell]) throw new Error('a tap on a mine'); if (i === 0 && (board[MINES_FIRST] || minesNeighbors(MINES_FIRST).some((c) => board[c]))) throw new Error('the first open is not free'); tp.opened.forEach((c) => { if (board[c]) throw new Error('a mine opened'); open[c] = true; }); });
    if (open.filter(Boolean).length !== total - MINES_COUNT) throw new Error('not every safe cell open'); }
  const N = taps0.length;
  console.log(`mines: 9 x 9, ${MINES_COUNT} mines, the first open on the middle, ${N} taps open all ${total - MINES_COUNT} safe cells by logic alone, no mine opened ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'No guessing needed.', 2: 'Clear it with zero guesses.', 3: 'Logic only. No luck.' };
  const lookFirst = 1.6, gapAt = (i) => (i === 0 ? 1.1 : i < 4 ? 0.6 : 0.34) * k;
  let run = 0; for (let i = 0; i < N - 1; i++) run += gapAt(i);
  const secs = Math.round(run + 0.35 + 1.0), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `Cleared in ${numWords(secs)} seconds. No guesses. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, taps = []; { let t = t0; taps0.forEach((tp, i) => { taps.push({ cell: tp.cell, opened: tp.opened, t }); t += gapAt(i); }); }
  const lastT = taps[N - 1].t, win = lastT + 0.35, endStart = win + resultLen, total2 = endStart + endLen;
  const hooks = {
    1: '<span class="y">No guessing</span><br>needed.',
    2: 'Clear it with<br><span class="y">zero guesses</span>.',
    3: 'Logic only.<br><span class="y">No luck</span>.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: taps[1].t - 0.1, html: 'One open. <span class="y">Logic</span> does the rest.' },
      { from: taps[1].t - 0.1, to: win, html: 'Every move is <span class="g">certain</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${timeText}.</span> No guesses.<br>Beat my time.` },
    ],
    timer: null,
    data: { rows: MINES_ROWS, cols: MINES_COLS, mineCount: MINES_COUNT, mines: board, taps: taps.map((x) => ({ cell: x.cell, opened: x.opened, t: x.t - PHONE_IN })), timeText, streakBefore: 4 },
  };
  // ---- sound: a soft note for every open (a slow rising run), the win is a party popper and a chord ----
  const ev = [], used = new Set();
  taps.forEach((x, i) => { const m = note(i % 10, 52); used.add(m); ev.push({ s: 'n' + m, at: x.t, vol: i === 0 ? 0.26 : 0.18 }); });
  ev.push({ s: 'confetti', at: lastT + 0.1, vol: 0.5 }, { s: 'chord', at: lastT + 0.12, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.4, taps[0].t + 0.4, taps[2].t + 0.3, taps[6].t + 0.3, taps[12].t + 0.3, taps[N - 2].t + 0.3, lastT + 0.1, win + 0.05, win + 1.2, endStart + 1.2];
}

if (kind === 'minesrage') {
  // "Could you spot it?": the same board and the same logic as the Minesweeper reel, but after a few opens the player thinks and then taps a cell that logic proves is a MINE (the app's real loss: the mine goes off, the others follow, "You hit a mine").
  // Checked here: the first taps are the logic taps of the normal reel, a safe cell that logic proves exists really is there (the next tap of the normal reel), and the wrong cell really holds a mine that an open number proves (the number has exactly that many hidden cells).
  const { board, taps: taps0 } = minesGenerate(MINES_SEED);
  const nb = (c) => minesNeighbors(c), counts = board.map((_, c) => nb(c).filter((x) => board[x]).length);
  let M = -1, WRONG = -1;
  for (let m = 3; m < 9 && M < 0; m++) {
    const open = new Set(); taps0.slice(0, m).forEach((tp) => tp.opened.forEach((c) => open.add(c)));
    const proven = []; open.forEach((n) => { if (counts[n] > 0) { const hid = nb(n).filter((x) => !open.has(x)); if (hid.length === counts[n]) hid.forEach((x) => { if (!proven.includes(x)) proven.push(x); }); } });
    proven.sort((a, b) => a - b);
    if (proven.length && !open.has(taps0[m].cell)) { M = m; WRONG = proven[0]; }
  }
  if (M < 0) throw new Error('no proven mine found');
  if (!board[WRONG]) throw new Error('the wrong cell is not a mine');
  if (board[taps0[M].cell]) throw new Error('the safe cell is a mine');
  console.log(`minesrage: ${M} logic opens, then the wrong tap on cell ${WRONG} (a proven mine); the safe cell the viewer can find is ${taps0[M].cell} ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1, THINK = 3.4 * k, BOOM = 1.5;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Which cell is safe?', 2: 'Logic says one cell is safe.', 3: 'One tap. Do not hit a mine.' };
  const lookFirst = 1.6, gapAt = (i) => (i === 0 ? 1.1 : i < 4 ? 0.6 : 0.34) * k;
  let run = 0; for (let i = 0; i < M - 1; i++) run += gapAt(i);
  run += THINK;
  const secs = Math.round(run + 0.5), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: 'I tapped a mine. Could you find the safe cell?', end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, taps = []; { let t = t0; for (let i = 0; i < M; i++) { taps.push({ cell: taps0[i].cell, opened: taps0[i].opened, t }); t += gapAt(i); } }
  const tw = taps[M - 1].t + THINK, win = tw + BOOM, endStart = win + resultLen, total2 = endStart + endLen;
  const hooks = {
    1: 'Which cell<br>is <span class="y">safe</span>?',
    2: 'Logic says one cell<br>is <span class="y">safe</span>.',
    3: 'One tap.<br><span class="y">Do not</span> hit a mine.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: taps[1].t - 0.1, html: 'One open. <span class="y">Logic</span> does the rest.' },
      { from: taps[1].t - 0.1, to: tw - 1.8 * k, html: 'Find a <span class="g">safe</span> cell.<br>Take your time.' },
      { from: tw - 1.8 * k, to: tw + 0.05, html: 'Spot it <span class="y">before</span> I tap.' },
      { from: tw + 0.05, to: win, html: '<span class="r">Wrong tap.</span>' },
      { from: win + 0.1, to: endStart, html: '<span class="r">Mine.</span> I tapped the wrong cell.<br>Could you spot it?' },
    ],
    timer: null,
    data: { rows: MINES_ROWS, cols: MINES_COLS, mineCount: MINES_COUNT, mines: board, taps: taps.map((x) => ({ cell: x.cell, opened: x.opened, t: x.t - PHONE_IN })), lose: { cell: WRONG, t: tw - PHONE_IN }, timeText, streakBefore: 4 },
  };
  const ev = [], used = new Set();
  taps.forEach((x, i) => { const m = note(i % 10, 52); used.add(m); ev.push({ s: 'n' + m, at: x.t, vol: i === 0 ? 0.26 : 0.18 }); });
  ev.push({ s: 'miss', at: tw, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 }, { name: 'miss', kind: 'boop', midi: 45, dur: 0.5, vol: 0.5 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.4, taps[0].t + 0.4, taps[M - 1].t + 0.6, tw - 0.4, tw + 0.15, tw + 0.7, win + 0.05, win + 1.2, endStart + 1.2];
}

if (kind === 'wordrage') {
  // "Could you spot it?": the first three guesses of the normal Word reel (CRANE, BROAD, ARMOR); after them the player thinks and then guesses two WRONG words that hard mode still accepts (ARBOR, ARDOR), uses all five tries and loses (the app's "Not solved", "The word was ARROW").
  // Checked here: the first three guesses are the normal reel's, both wrong guesses are in the app's list, pass hard mode and are not the answer, and the answer is not guessed.
  // --lang=tr: the app's Turkish lists; KREMA, KALIN, KABUS (found with the same player), then the look-alikes KAVAK and KAYAK while the word is KAPAK (every guess fits all the colors so far; wordle.mjs listsOf('tr'))
  const WL = TR ? wordLists('tr') : null, WVALID = TR ? WL.VALID : WORD_VALID, ANSWER = TR ? 'KAPAK' : WORD_ANSWER;
  const rows3 = (TR ? wordPlay(ANSWER, 'KREMA', 3, WL.ANSWERS) : wordPlay(ANSWER)).slice(0, 3), wrongW = TR ? ['KAVAK', 'KAYAK'] : ['ARBOR', 'ARDOR'], MAXA = 5;
  if (TR && rows3.map((r) => r.word).join() !== 'KREMA,KALIN,KABUS') throw new Error('Turkish board changed: ' + rows3.map((r) => r.word));
  const rows0 = [...rows3]; wrongW.forEach((w) => rows0.push({ word: w, res: wordEval(w, ANSWER) }));
  rows0.forEach((r, i) => { if (!WVALID.has(r.word)) throw new Error('guess not in the list: ' + r.word); if (!wordUsesHints(r.word, rows0.slice(0, i))) throw new Error('hard mode would refuse ' + r.word); if (r.word === ANSWER) throw new Error('guessed the answer'); });
  console.log(`wordrage${TR ? ' (tr)' : ''}: ${rows0.map((r) => `${r.word} ${r.res}`).join(' | ')} then not solved (the word was ${ANSWER}) ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = TR ? { 1: 'Kelimeyi bulabilir misin?', 2: 'Üç tahmin geçti. Kelimeyi bul.', 3: 'Beş hak. Boşa harcama.' } : { 1: 'Can you find the word?', 2: 'Three guesses in. Find the word.', 3: 'Five tries. Do not waste them.' };
  if (soundMode === 'S2') {
    const say = TR ? { hook: says[hook], result: 'Beş hak. İki kez yanlış kelimeyi seçtim. Sen fark edebilir miydin?', end: 'BrainScroll. Her türden zeka oyunu. Tek akış.' } : { hook: says[hook], result: 'Five tries. I guessed the wrong word twice. Could you spot it?', end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const rows = []; let t = hookEnd + 0.8;
  rows0.forEach((r, i) => {
    const tl = r.word.split('').map((_, j) => t + j * 0.2 * k), tEnter = tl[4] + 0.45 * k;
    rows.push({ word: r.word, res: r.res, tl, tEnter });
    t = tEnter + 0.9 + [1.2, 1.5, 3.4, 1.0][i] * k;            // after guess 3 the viewer gets the longest look
  });
  const lastEnter = rows[4].tEnter, win = lastEnter + 0.9 + 0.05, endStart = win + resultLen, total = endStart + endLen;
  const secs = Math.round(win - rows[0].tl[0]), timeText = mmss(secs);
  const hooks = TR ? {
    1: 'Kelimeyi<br>bulabilir <span class="y">misin</span>?',
    2: 'Üç tahmin geçti.<br>Kelimeyi <span class="y">bul</span>.',
    3: 'Beş hak.<br>Boşa <span class="y">harcama</span>.',
  } : {
    1: 'Can you find<br>the <span class="y">word</span>?',
    2: 'Three guesses in.<br>Find the <span class="y">word</span>.',
    3: 'Five tries.<br>Do not <span class="y">waste</span> them.',
  };
  const look = rows[2].tEnter + 0.9;
  timeline = {
    kind, fps: FPS, ...(TR ? { lang } : {}),
    t: { phoneIn: PHONE_IN, endStart, total },
    caps: TR ? [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: rows[1].tl[0] - 0.1, html: 'Beş harf. <span class="y">Beş</span> hak.' },
      { from: rows[1].tl[0] - 0.1, to: look + 0.2, html: 'Renkler kelimeyi <span class="g">daraltıyor</span>.' },
      { from: look + 0.2, to: rows[3].tl[0] - 0.1, html: 'Ben tahmin etmeden <span class="y">önce</span> bul.' },
      { from: rows[3].tl[0] - 0.1, to: win, html: '<span class="r">Yanlış tahmin.</span>' },
      { from: win + 0.1, to: endStart, html: '<span class="r">Beş hak.</span> Çözülemedi.<br>Sen fark edebilir miydin?' },
    ] : [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: rows[1].tl[0] - 0.1, html: 'Five letters. <span class="y">Five</span> tries.' },
      { from: rows[1].tl[0] - 0.1, to: look + 0.2, html: 'The colors <span class="g">narrow</span> it down.' },
      { from: look + 0.2, to: rows[3].tl[0] - 0.1, html: 'Find the word <span class="y">before</span> I guess.' },
      { from: rows[3].tl[0] - 0.1, to: win, html: '<span class="r">Wrong guess.</span>' },
      { from: win + 0.1, to: endStart, html: '<span class="r">Five tries.</span> Not solved.<br>Could you spot it?' },
    ],
    timer: null,
    data: { maxAttempts: MAXA, rows: rows.map((r) => ({ word: r.word, res: r.res, tl: r.tl.map((x) => x - PHONE_IN), tEnter: r.tEnter - PHONE_IN })), lost: { answer: ANSWER, timeText }, streakBefore: 4 },
  };
  const ev = [], used = new Set();
  rows.forEach((r) => {
    r.tl.forEach((x) => ev.push({ s: 'key', at: x, vol: 0.18 }));
    ev.push({ s: 'key', at: r.tEnter, vol: 0.22 });
    r.res.split('').forEach((c, j) => { const m = c === 'g' ? note(j + 2, 60) : c === 'y' ? note(j, 55) : 0; if (!m) return; used.add(m); ev.push({ s: 'n' + m, at: r.tEnter + j * 0.1 + 0.25, vol: c === 'g' ? 0.22 : 0.14 }); });
  });
  ev.push({ s: 'miss', at: win, vol: 0.25 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'miss', kind: 'boop', midi: 50, dur: 0.4, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    { name: 'key', kind: 'tick', midi: 96, dur: 0.1, vol: 0.5 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, rows[0].tEnter + 1.5, rows[2].tEnter + 1.5, rows[2].tEnter + 3.4, rows[3].tl[4] + 0.1, rows[3].tEnter + 1.0, rows[4].tEnter + 1.2, win + 0.05, win + 1.2, endStart + 1.2, win - 0.02];   // the last one: all five rows turned, no result card yet (cover)
}

if (kind === 'zerosones') {
  // The board: the app's MEDIUM level (8 x 8, 24 given cells), made with the app's algorithm (cells taken away while the rules alone can still finish it, so the board has one way to be filled).
  // Checked here: the board has exactly one solution, the rules alone finish it, no rule is broken on the way, and the taps replayed with the app's tap cycle (empty, 0, 1) end on a solved board.
  const b = binGenerate(BIN_SEED), n = b.n, fills = binPlay(n, b.given);
  if (b.given.filter((v) => v >= 0).length !== 24) throw new Error('not 24 given');
  if (binSolutions(n, b.given, 2).length !== 1) throw new Error('not one solution');
  const first = fills[0]; if (!(first.rule === 1 && first.digit === 0 && first.evidence.every((e) => b.given[e] === 1))) throw new Error('update the hook: the first move is not a 0 after two 1s');
  const taps0 = []; fills.forEach((f, i) => { taps0.push({ cell: f.cell, fill: i }); if (f.digit === 1) taps0.push({ cell: f.cell, fill: i, again: true }); });
  { const g = b.given.slice(), cnt = {}; taps0.forEach((tp, i) => { cnt[tp.cell] = (cnt[tp.cell] || 0) + 1; g[tp.cell] = [-1, 0, 1][cnt[tp.cell] % 3]; if (i === taps0.length - 1 && !binSolved(n, g)) throw new Error('not solved at the end'); if (i < taps0.length - 1 && binSolved(n, g)) throw new Error('solved too early'); }); }
  console.log(`zerosones: ${n} x ${n}, 24 given, one solution, rules alone fill ${fills.length} cells in ${taps0.length} taps, first move a 0 after two 1s ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Never three alike.', 2: 'Two ones. What comes next?', 3: 'Watch it fill with zeros and ones.' };
  const lookFirst = 1.8, gapAt = (i) => (i === 0 ? 1.4 : i < 4 ? 0.8 : i < 10 ? 0.45 : 0.28) * k;   // time from fill i to fill i+1
  const fillT = []; { let t = 0; fills.forEach((_, i) => { fillT.push(t); t += gapAt(i); }); }
  const runLen = fillT[fillT.length - 1] + 0.15, secs = Math.round(runLen + 0.4 + 1.0), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `Solved in ${numWords(secs)} seconds. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, taps = taps0.map((tp) => ({ cell: tp.cell, t: t0 + fillT[tp.fill] + (tp.again ? 0.15 : 0) }));
  const lastT = taps[taps.length - 1].t, win = lastT + 0.35, endStart = win + resultLen, total2 = endStart + endLen;
  const hooks = {
    1: 'Never three<br><span class="y">alike</span>.',
    2: 'Two <span class="y">1s</span>.<br>What comes next?',
    3: 'Watch it fill with<br><span class="y">0</span> and <span class="y">1</span>.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: taps[1].t - 0.1, html: 'Two <span class="y">1s</span>? Next is a <span class="y">0</span>.' },
      { from: taps[1].t - 0.1, to: win, html: 'No three <span class="g">alike</span>.<br>Equal 0s and 1s.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${timeText}.</span> Balanced.<br>Beat my time.` },
    ],
    timer: null,
    data: { n, given: b.given, taps: taps.map((x) => ({ cell: x.cell, t: x.t - PHONE_IN })), timeText, streakBefore: 4 },
  };
  // ---- sound: a soft note for every fill (a slow rising run), the win is a party popper and a chord ----
  const ev = [], used = new Set();
  fills.forEach((f, i) => { const m = note(i % 10, 52); used.add(m); ev.push({ s: 'n' + m, at: t0 + fillT[i], vol: i === 0 ? 0.26 : 0.16 }); });
  ev.push({ s: 'confetti', at: lastT + 0.1, vol: 0.5 }, { s: 'chord', at: lastT + 0.12, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.4, taps[0].t + 0.4, taps[2].t + 0.3, taps[10].t + 0.3, taps[30].t + 0.3, taps[taps.length - 3].t + 0.2, lastT + 0.1, win + 0.05, win + 1.2, endStart + 1.2];
}

if (kind === 'lamps') {
  // The board: the app's MEDIUM level (7 x 7, 10 walls, 6 numbers), made with the app's algorithm (numbers taken away while the rules alone can still light the board, so it has one way to be lit).
  // Checked here: exactly one solution, the rules alone light it, and the taps replayed with the app's tap cycle (empty, lamp, dot, empty) end on a solved board. One early lamp is a deliberate mistake that sees another lamp (red), turned into a dot.
  const p = lampGenerate(LAMP_SEED), n = p.n, order = lampPlay(p), L = order.length;
  if (p.cells.filter((v) => v >= 0 && v <= 4).length !== 6 || p.cells.filter((v) => v !== -1).length !== 10) throw new Error('not 10 walls / 6 numbers');
  if (lampSolutions(p, 2).length !== 1) throw new Error('not one solution');
  const solSet = new Set(order.map((o) => o.cell)), MISTAKE_AFTER = 3;
  const placed = order.slice(0, MISTAKE_AFTER + 1).map((o) => o.cell);
  const mistake = p.white.find((c) => !solSet.has(c) && placed.some((l) => p.seenFrom(l).includes(c)));
  if (mistake === undefined) throw new Error('no mistake cell');
  { const lamps = new Array(n * n).fill(false); placed.forEach((c) => { lamps[c] = true; }); lamps[mistake] = true; if (!lampClash(p, lamps).has(mistake)) throw new Error('the mistake does not clash'); }
  console.log(`lamps: ${n} x ${n}, 10 walls, 6 numbers, one solution, the rules alone place ${L} lamps (rules ${order.map((o) => o.rule).join('')}); mistake on cell ${mistake} ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Light every cell.', 2: 'Watch the light spread.', 3: 'Two bulbs cannot see each other.' };
  const lookFirst = 1.8, gapAt = (i) => (i === 0 ? 1.4 : i < 3 ? 1.1 : 0.9) * k;
  const seq = []; { let t = 0; order.forEach((o, i) => { seq.push({ cell: o.cell, t, lamp: i }); if (i === MISTAKE_AFTER) { seq.push({ cell: mistake, t: t + 1.0 * k }, { cell: mistake, t: t + 2.2 * k }); t += 3.2 * k; } else t += gapAt(i); }); }
  const runLen = seq[seq.length - 1].t + 0.15, secs = Math.round(runLen + 0.4 + 1.0), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `Lit in ${numWords(secs)} seconds. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, taps = seq.map((x) => ({ cell: x.cell, t: t0 + x.t, lamp: x.lamp }));
  { const g = new Array(n * n).fill(0), lampsOf = () => g.map((v) => v === 1); taps.forEach((tp, i) => { g[tp.cell] = (g[tp.cell] + 1) % 3; if (i === taps.length - 1 && !lampSolved(p, lampsOf())) throw new Error('not solved at the end'); if (i < taps.length - 1 && lampSolved(p, lampsOf())) throw new Error('solved too early'); }); }
  const lastT = taps[taps.length - 1].t, win = lastT + 0.35, endStart = win + resultLen, total2 = endStart + endLen;
  const mT = taps.find((x) => x.cell === mistake).t;
  const hooks = {
    1: 'Light <span class="y">every</span><br>cell.',
    2: 'Watch the<br><span class="y">light</span> spread.',
    3: 'Two bulbs cannot<br><span class="y">see each other</span>.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: mT - 0.1, html: 'A bulb lights its <span class="y">row</span><br>and <span class="y">column</span>.' },
      { from: mT - 0.1, to: mT + 1.9, html: 'Two bulbs that see each other<br>turn <span class="r">red</span>.' },
      { from: mT + 1.9, to: win, html: 'Walls with a number<br>count the <span class="y">bulbs</span> next to them.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${timeText}.</span> Every cell lit.<br>Beat my time.` },
    ],
    timer: null,
    data: { n, cells: p.cells, taps: taps.map((x) => ({ cell: x.cell, t: x.t - PHONE_IN })), timeText, streakBefore: 4 },
  };
  // ---- sound: a soft note for every lamp (a slow rising run), a low tick for the mistake and the dot, the win is a party popper and a chord ----
  const ev = [], used = new Set();
  taps.forEach((x, i) => { if (x.lamp !== undefined) { const m = note(x.lamp % 10, 52); used.add(m); ev.push({ s: 'n' + m, at: x.t, vol: x.lamp === 0 ? 0.26 : 0.18 }); } else { const m = 48; used.add(m); ev.push({ s: 'n' + m, at: x.t, vol: 0.14 }); } });
  ev.push({ s: 'confetti', at: lastT + 0.1, vol: 0.5 }, { s: 'chord', at: lastT + 0.12, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.4, taps[0].t + 0.5, taps[2].t + 0.4, mT + 0.4, mT + 1.5, taps[taps.length - 2].t + 0.4, lastT + 0.1, win + 0.05, win + 1.2, endStart + 1.2];
}

if (kind === 'greaterless') {
  // The board: the app's EASY level (4 x 4, signs between the cells), made with the app's algorithm (given numbers and signs taken away while the rules alone can still fill it, so the board has one way to be filled).
  // Checked here: exactly one solution, the rules alone fill it, and the taps replayed (select a cell, put the number) end on a solved board without a broken rule on the way.
  const p = glGenerate(GL_SEED), n = p.n, { order, solution } = glPlay(p);
  if (glSolutions(p, 2).length !== 1) throw new Error('not one solution');
  if (p.given.filter((v) => v > 0).length !== 2) throw new Error('update the board: not 2 given');
  { const g = p.given.slice(); order.forEach((c, i) => { g[c] = solution[c]; if (glConflicts(p, g).size) throw new Error('a rule broken on the way'); if (i < order.length - 1 && glSolved(p, g)) throw new Error('solved too early'); }); if (!glSolved(p, g)) throw new Error('not solved at the end'); }
  console.log(`greaterless: ${n} x ${n}, 2 given, ${glLinks(p).length} signs, one solution, the rules alone fill ${order.length} cells, no rule broken on the way ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Which one is bigger?', 2: 'Fill one to four. One solution.', 3: 'Number logic.' };
  const lookFirst = 2.0, gapAt = (i) => (i === 0 ? 1.5 : i < 4 ? 1.2 : 0.9) * k;
  const evs0 = []; { let t = 0; order.forEach((c, i) => { evs0.push({ type: 'sel', cell: c, t }, { type: 'key', cell: c, v: solution[c], t: t + 0.5 * k }); t += gapAt(i); }); }
  const runLen = evs0[evs0.length - 1].t + 0.15, secs = Math.round(runLen + 0.4 + 1.0), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `Solved in ${numWords(secs)} seconds. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, evs = evs0.map((e) => ({ ...e, t: t0 + e.t }));
  const lastT = evs[evs.length - 1].t, win = lastT + 0.35, endStart = win + resultLen, total2 = endStart + endLen;
  const hooks = {
    1: 'Which one is<br><span class="y">bigger</span>?',
    2: 'Fill <span class="y">1 to 4</span>.<br>One solution.',
    3: 'Number<br><span class="y">logic</span>.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: evs[4].t - 0.1, html: 'A sign points at the<br><span class="y">smaller</span> cell.' },
      { from: evs[4].t - 0.1, to: win, html: 'No number twice in a<br><span class="g">row</span> or <span class="g">column</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${timeText}.</span> Every sign holds.<br>Beat my time.` },
    ],
    timer: null,
    data: { n, given: p.given, right: p.right, down: p.down, givenCount: 2, events: evs.map((e) => ({ ...e, t: e.t - PHONE_IN })), timeText, streakBefore: 4 },
  };
  // ---- sound: a soft tick for every selection, a note for every number (a slow rising run), the win is a party popper and a chord ----
  const ev = [], used = new Set();
  evs.forEach((e, i) => { if (e.type === 'key') { const m = note((i >> 1) % 10, 52); used.add(m); ev.push({ s: 'n' + m, at: e.t, vol: i === 1 ? 0.26 : 0.18 }); } else { used.add(76); ev.push({ s: 'n76', at: e.t, vol: 0.07 }); } });
  ev.push({ s: 'confetti', at: lastT + 0.1, vol: 0.5 }, { s: 'chord', at: lastT + 0.12, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.4, evs[0].t + 0.25, evs[1].t + 0.3, evs[9].t + 0.3, evs[17].t + 0.3, evs[evs.length - 3].t + 0.3, lastT + 0.1, win + 0.05, win + 1.2, endStart + 1.2];
}

if (kind === 'oddone') {
  // The run: the app's EASY level (8 rounds, level 1 rules, numbers 1..30), questions made with the app's algorithm (four numbers follow a rule, one does not, no other rule of the game singles out a different number).
  // The reel plays what a person does for the "could you spot it?" format: it takes its time on rounds 1 and 2 and picks right, and on round 3 (an obvious one: nine among even numbers) it thinks and then picks the WRONG tile
  // (the one next to the right one): the run ends with 2 rounds cleared, the app's "Wrong number" card. Nothing is said that is not true: the reel only says it picked wrong, not that it could not see the answer.
  // Checked here: in every question exactly four of the five numbers follow the rule and the odd one does not, no other rule singles out a different number, and the wrong pick really is a number that follows the rule.
  const qs = oddRun(ODD_SEED).slice(0, 3), n = qs.length, TOTAL = ODD_ROUNDS, WRONG = 4;
  for (const q of qs) { const rule = ODD_RULES.find((r) => r[0] === q.rule); const bad = q.numbers.filter((x) => !rule[2](x)); if (bad.length !== 1 || bad[0] !== q.numbers[q.oddIndex]) throw new Error('a question is wrong'); if (ODD_RULES.some((o) => o !== rule && (() => { const b = q.numbers.filter((x) => !o[2](x)); return b.length === 1 && b[0] !== q.numbers[q.oddIndex]; })())) throw new Error('another rule singles out another number'); }
  { const q = qs[2], rule = ODD_RULES.find((r) => r[0] === q.rule); if (WRONG === q.oddIndex || !rule[2](q.numbers[WRONG])) throw new Error('the wrong pick is not a wrong pick'); if (q.rule !== 'Even') throw new Error('update the voice and the captions: round 3 is no longer an obvious one'); }
  console.log(`oddone: rounds 1-2 right (${qs[0].rule}, ${qs[1].rule}), round 3 (${qs[2].rule}: the odd one is ${qs[2].numbers[qs[2].oddIndex]}) picked wrong on purpose (${qs[2].numbers[WRONG]}), 2 of ${TOTAL} rounds cleared ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1, REV = 1.4;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.4, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Which number does not belong?', 2: 'How many rounds can you clear?', 3: 'Four follow the rule. One does not.' };
  const lookFirst = 1.6, think = [2.6, 2.4, 3.4].map((x) => x * k);          // time for the viewer to find it: round 3 gets the longest look before the wrong pick
  const rel = []; { let t = 0; think.forEach((th) => { t += th; rel.push(t); t += REV; }); }
  const secs = Math.round(rel[n - 1] + 1.0), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `Two rounds. Then I picked the wrong one. Could you spot it?`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, picks = rel.map((r) => t0 + r);
  const lastT = picks[n - 1], win = lastT + REV, endStart = win + resultLen, total2 = endStart + endLen;
  const hooks = {
    1: 'Which number<br>does not <span class="y">belong</span>?',
    2: 'How many <span class="y">rounds</span><br>can you clear?',
    3: 'Four follow<br>the <span class="y">rule</span>. One does not.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: picks[0] + REV, html: 'Four follow a <span class="y">rule</span>.<br>One does <span class="y">not</span>.' },
      { from: picks[0] + REV, to: picks[2] - 1.6 * k, html: 'Easy so far.<br>Take your <span class="y">time</span>.' },
      { from: picks[2] - 1.6 * k, to: picks[2] + 0.05, html: 'Spot it <span class="y">before</span> I do.' },
      { from: picks[2] + 0.05, to: win, html: '<span class="r">Wrong pick.</span>' },
      { from: win + 0.1, to: endStart, html: `<span class="o">${n - 1} rounds.</span> One wrong pick.<br>Could you spot it?` },
    ],
    timer: null,
    data: { rounds: qs, picks: picks.map((p) => p - PHONE_IN), wrongIndex: WRONG, total: TOTAL, cleared: n - 1, timeText, streakBefore: 4 },
  };
  // ---- sound: a soft note for every right pick (a slow rising run), a low soft one for the wrong tile; no party popper: the run was lost ----
  const ev = [], used = new Set();
  picks.forEach((p, i) => { if (i < n - 1) { const m = note(i % 10, 52); used.add(m); ev.push({ s: 'n' + m, at: p, vol: i === 0 ? 0.26 : 0.2 }); } else ev.push({ s: 'miss', at: p, vol: 0.25 }); });
  ev.push({ s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 }, { name: 'miss', kind: 'boop', midi: 50, dur: 0.4, vol: 0.5 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.3, picks[0] - 0.4, picks[0] + 0.5, picks[1] - 0.4, picks[1] + 0.5, picks[2] - 0.6, picks[2] + 0.5, win + 0.05, win + 1.2, endStart + 1.2];
}

if (kind === 'lonenumber') {
  // The board: the app's HARD level (7 x 7, 13 shaded cells), made with the app's algorithm (a Latin square, shaded cells that do not touch each get a number one of the cells left in their row or column holds; kept only when the solver finds exactly one way).
  // Checked here: exactly one solution, it follows the three rules, no two shaded cells touch, and the taps replayed with the app's tap rules end on a solved board (not earlier). One tap on a cell next to a shaded cell is refused (the app refuses it, nothing changes).
  const b = loneGenerate(LONE_SEED), n = b.n, order = [...b.solution].sort((x, y) => x - y);
  if (order.length !== 13) throw new Error('update the hook: not 13 shaded');
  if (loneSolutions(n, b.numbers, 2).length !== 1) throw new Error('not one solution');
  if (loneTouching(n, b.solution).size) throw new Error('shaded cells touch');
  { const g = new Set(); order.forEach((c, i) => { if (loneNeighbours(n, c).some((x) => g.has(x))) throw new Error('a tap would be refused'); g.add(c); if (i < order.length - 1 && loneSolved(n, b.numbers, g)) throw new Error('solved too early'); }); if (!loneSolved(n, b.numbers, b.solution)) throw new Error('not solved at the end'); }
  const REFUSE_AFTER = 3, refCell = loneNeighbours(n, order[REFUSE_AFTER]).find((x) => !b.solution.has(x));
  if (refCell === undefined) throw new Error('no cell to refuse');
  console.log(`lonenumber: ${n} x ${n}, ${order.length} shaded, one solution, no shaded cells touch, solved only on the last tap; one refused tap on cell ${refCell} ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Every number must stand alone.', 2: 'Shade the repeats.', 3: 'Hitori fans. This one is for you.' };
  const lookFirst = 2.0, gapAt = (i) => (i === 0 ? 1.5 : i < 4 ? 1.1 : 0.85) * k;
  const rel = []; { let t = 0; order.forEach((c, i) => { rel.push({ cell: c, t }); if (i === REFUSE_AFTER) { rel.push({ cell: refCell, t: t + 1.0 * k, refused: true }); t += 2.3 * k; } else t += gapAt(i); }); }
  const runLen = rel[rel.length - 1].t, secs = Math.round(runLen + 0.35 + 1.0), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `Solved in ${numWords(secs)} seconds. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, taps = rel.map((x) => ({ ...x, t: t0 + x.t }));
  const lastT = taps[taps.length - 1].t, win = lastT + 0.35, endStart = win + resultLen, total2 = endStart + endLen;
  const rT = taps.find((x) => x.refused).t;
  const hooks = {
    1: 'Every number<br>must stand <span class="y">alone</span>.',
    2: 'Shade the<br><span class="y">repeats</span>.',
    3: '<span class="y">Hitori</span> fans.<br>This one is for you.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: rT - 0.1, html: 'Shade the <span class="y">repeats</span>.<br>Red numbers repeat.' },
      { from: rT - 0.1, to: rT + 1.2, html: 'Shaded cells can<br><span class="r">never touch</span>.' },
      { from: rT + 1.2, to: win, html: 'Keep the rest in<br><span class="g">one piece</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${timeText}.</span> Every number alone.<br>Beat my time.` },
    ],
    timer: null,
    data: { n, numbers: b.numbers, taps: taps.map((x) => ({ cell: x.cell, t: x.t - PHONE_IN, refused: !!x.refused })), timeText, streakBefore: 4 },
  };
  // ---- sound: a soft note for every shaded cell (a slow rising run), a low tick for the refused tap, the win is a party popper and a chord ----
  const ev = [], used = new Set();
  taps.forEach((x, i) => { if (x.refused) { used.add(46); ev.push({ s: 'n46', at: x.t, vol: 0.16 }); } else { const m = note(i % 10, 52); used.add(m); ev.push({ s: 'n' + m, at: x.t, vol: i === 0 ? 0.26 : 0.18 }); } });
  ev.push({ s: 'confetti', at: lastT + 0.1, vol: 0.5 }, { s: 'chord', at: lastT + 0.12, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.4, taps[0].t + 0.4, taps[2].t + 0.4, rT + 0.2, taps[8].t + 0.4, taps[taps.length - 2].t + 0.4, lastT + 0.1, win + 0.05, win + 1.2, endStart + 1.2];
}

if (kind === 'crosssum') {
  // The board: the app's MEDIUM level (5 x 5, about 70% white, at most 4 given digits), made with the app's algorithm (different digits in every block, the sums from them, given digits added until the reasoning with the sums finishes the board).
  // Checked here: the app's reasoning (sums and given digits only) finds the whole answer, the player's fills follow the app's hints one after the other (each digit is the answer), no rule is broken on the way, and the board is solved only on the last digit.
  const p = crossGenerate(CROSS_SEED), steps = crossPlay(p), n = steps.length;
  if (p.given.filter(Boolean).length !== 2) throw new Error('update the hook: not 2 given');
  { const sol = crossSolve(p); if (!sol || p.whiteCells.some((c) => sol[c] !== p.solution[c])) throw new Error('the reasoning does not finish the board'); }
  { const v = p.given.map((g, i) => (g ? p.solution[i] : 0)); steps.forEach((s, i) => { v[s.cell] = s.digit; if (crossConflicts(p, v).size) throw new Error('a rule broken on the way'); if (i < n - 1 && crossSolved(p, v)) throw new Error('solved too early'); }); if (!crossSolved(p, v)) throw new Error('not solved at the end'); }
  console.log(`crosssum: ${p.rows} x ${p.cols}, ${p.whiteCells.length} white cells, 2 given, ${p.runs.length} blocks, the reasoning with the sums finds the whole answer, ${n} digits put by the app's hints, no rule broken on the way ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Fill it so the sums match.', 2: 'Only one number fits.', 3: 'Kakuro vibes.' };
  const lookFirst = 2.2, gapAt = (i) => (i === 0 ? 1.6 : i < 4 ? 1.2 : 0.9) * k;
  const evs0 = []; { let t = 0; steps.forEach((s, i) => { evs0.push({ type: 'sel', cell: s.cell, t }, { type: 'key', cell: s.cell, v: s.digit, t: t + 0.5 * k }); t += gapAt(i); }); }
  const runLen = evs0[evs0.length - 1].t + 0.15, secs = Math.round(runLen + 0.4 + 1.0), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `Solved in ${numWords(secs)} seconds. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, evs = evs0.map((e) => ({ ...e, t: t0 + e.t }));
  const lastT = evs[evs.length - 1].t, win = lastT + 0.35, endStart = win + resultLen, total2 = endStart + endLen;
  const hooks = {
    1: 'Fill it so the<br><span class="y">sums</span> match.',
    2: 'Only <span class="y">one number</span><br>fits.',
    3: '<span class="y">Kakuro</span> vibes.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: evs[6].t - 0.1, html: 'Every block adds up<br>to its <span class="y">clue</span>.' },
      { from: evs[6].t - 0.1, to: win, html: 'No repeats in a block.<br>One combination <span class="g">works</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${timeText}.</span> Every sum adds up.<br>Beat my time.` },
    ],
    timer: null,
    data: { rows: p.rows, cols: p.cols, white: p.white, solution: p.solution, given: p.given, runs: p.runs, givenCount: 2, events: evs.map((e) => ({ ...e, t: e.t - PHONE_IN })), timeText, streakBefore: 4 },
  };
  // ---- sound: a soft tick for every selection, a note for every digit (a slow rising run), the win is a party popper and a chord ----
  const ev = [], used = new Set();
  evs.forEach((e, i) => { if (e.type === 'key') { const m = note((i >> 1) % 10, 52); used.add(m); ev.push({ s: 'n' + m, at: e.t, vol: i === 1 ? 0.26 : 0.18 }); } else { used.add(76); ev.push({ s: 'n76', at: e.t, vol: 0.07 }); } });
  ev.push({ s: 'confetti', at: lastT + 0.1, vol: 0.5 }, { s: 'chord', at: lastT + 0.12, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.4, evs[0].t + 0.25, evs[1].t + 0.3, evs[9].t + 0.3, evs[17].t + 0.3, evs[evs.length - 3].t + 0.3, lastT + 0.1, win + 0.05, win + 1.2, endStart + 1.2];
}

if (kind === 'colorseq') {
  // The run: the app's HARD level (6 buttons, 1 light in the first round, one more each round, 400 ms a light). The reel plays what a person does: clears rounds 1 to 4 (1, 2, 3 and 4 lights), and in round 5 (5 lights) repeats three
  // and then touches the wrong button: the run ends with 4 rounds cleared and 4 lights (the result card of the app). The times are the app's: a lead-in of 600 ms, a light lit for 70% of its step, a cleared round says "Right!" for 700 ms.
  const CLEARED = 4, short = cut === 'short', STEP = SEQ_STEP / 1000;
  const seq = seqSequence(SEQ_SEED);
  if (seq.length !== 12 || seq.some((b, i) => i >= 2 && b === seq[i - 1] && b === seq[i - 2])) throw new Error('bad sequence');
  const rightTaps = []; for (let r = 0; r < CLEARED; r++) seqSteps(seq, r).forEach((b) => rightTaps.push(b));
  const part = seqSteps(seq, CLEARED).slice(0, 3), expected = seqSteps(seq, CLEARED)[3], missed = (expected + 1) % SEQ_BUTTONS;
  { const ok = seqPlay(seq, [...rightTaps, ...part]); if (ok.cleared !== CLEARED || ok.missed !== -1) throw new Error('the right taps do not clear 4 rounds'); const bad = seqPlay(seq, [...rightTaps, ...part, missed]); if (bad.cleared !== CLEARED || bad.missed !== missed || bad.expected !== expected) throw new Error('the miss is not a miss'); }
  console.log(`colorseq: ${SEQ_BUTTONS} buttons, sequence ${seq.slice(0, 5).join(' ')} ..., rounds 1-${CLEARED} cleared, round ${CLEARED + 1}: three right then button ${missed} instead of ${expected} (the app ends the run) ✓`);

  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.4, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Repeat the color sequence.', 2: 'How long can you last?', 3: 'Watch the sequence grow.' };
  const lookFirst = 1.5, react = 0.6, tapGap = short ? 0.36 : 0.42, between = 0.7, LEAD = 0.6;
  const rel = []; let t = lookFirst; const tStartRel = t; let missRel = 0;
  for (let r = 0; r <= CLEARED; r++) {
    const s = seqSteps(seq, r), tShow = t, tGuess = tShow + LEAD + s.length * STEP, taps = []; let tt = tGuess + react;
    if (r < CLEARED) { s.forEach((b) => { taps.push({ t: tt, button: b }); tt += tapGap; }); const tCleared = tt - tapGap; rel.push({ seq: s, tShow, tGuess, taps, tCleared }); t = tCleared + between; }
    else { part.forEach((b) => { taps.push({ t: tt, button: b }); tt += tapGap; }); tt += 0.45; taps.push({ t: tt, button: missed }); missRel = tt; rel.push({ seq: s, tShow, tGuess, taps }); }
  }
  const longest = CLEARED;   // the lights of the last round cleared
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `${numWords(CLEARED)} rounds. ${numWords(longest)} lights. Can you beat that?`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const sh = hookEnd, R = rel.map((q) => ({ seq: q.seq, tShow: q.tShow + sh, tGuess: q.tGuess + sh, taps: q.taps.map((x) => ({ t: x.t + sh, button: x.button })), tCleared: q.tCleared != null ? q.tCleared + sh : undefined }));
  const tStart = tStartRel + sh, tMiss = missRel + sh, win = tMiss + 0.45, endStart = win + resultLen, total2 = endStart + endLen;
  const hooks = {
    1: 'Repeat the<br><span class="y">color</span> sequence.',
    2: 'How long can<br>you <span class="y">last</span>?',
    3: 'Watch the<br>sequence <span class="y">grow</span>.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: R[1].tShow, html: 'Watch the <span class="y">lights</span>.<br>Repeat them.' },
      { from: R[1].tShow, to: R[4].tShow, html: 'Every round adds <span class="g">one more</span>.' },
      { from: R[4].tShow, to: tMiss + 0.3, html: 'One mistake and it is <span class="r">over</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="y">${CLEARED} rounds.</span> ${longest} lights.<br>Beat that.` },
    ],
    timer: null,
    data: { rounds: R.map((q) => ({ ...q, tShow: q.tShow - PHONE_IN, tGuess: q.tGuess - PHONE_IN, taps: q.taps.map((x) => ({ t: x.t - PHONE_IN, button: x.button })), tCleared: q.tCleared != null ? q.tCleared - PHONE_IN : undefined })), tStart: tStart - PHONE_IN, tMiss: tMiss - PHONE_IN, step: STEP, missed, expected, cleared: CLEARED, longest, streakBefore: 4 },
  };
  // ---- sound: the app's note for every light and every touch (the pentatonic ladder, low to high from the first button to the last), a low soft one for the wrong button ----
  const ev = [], used = new Set();
  R.forEach((q) => {
    q.seq.forEach((b, i) => { const m = note(seqNote(b), 55); used.add(m); ev.push({ s: 'n' + m, at: q.tShow + LEAD + i * STEP, vol: 0.2 }); });
    q.taps.forEach((x, i) => { if (i === q.taps.length - 1 && q.tCleared == null) ev.push({ s: 'miss', at: x.t, vol: 0.25 }); else { const m = note(seqNote(x.button), 55); used.add(m); ev.push({ s: 'n' + m, at: x.t, vol: 0.18 }); } });
  });
  ev.push({ s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 }, { name: 'miss', kind: 'boop', midi: 50, dur: 0.4, vol: 0.5 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.4, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, tStart - 0.3, R[0].tShow + 0.8, R[1].tShow + 1.0, R[1].tGuess + 0.7, R[1].tCleared + 0.3, R[3].tShow + 1.3, R[4].tShow + 1.5, R[4].taps[2].t + 0.1, tMiss + 0.1, win + 0.1, win + 1.2, endStart + 1.2];
}

if (kind === 'exitpath') {
  // The run: a dump of the app's own boxes (the HARD level: 5 holes, 4 bars, 5 boxes), made by shared/.../reels/ReelDumpTest.kt (GENERATE_REEL_DATA=1) into data/exitpath.json. This scene only plays it back (--seed=<n> picks one of the dumped runs).
  // Checked here: every box's path ends on the right wall in the hole the app calls the answer, and the reel picks that hole every time (500 / 500).
  const runs = JSON.parse(fs.readFileSync(path.join(here, 'data', 'exitpath.json'), 'utf8')), seed = Number(flag('seed', 7)), run = runs.find((r) => r.seed === seed);
  if (!run) throw new Error(`no run with seed ${seed} in data/exitpath.json`);
  const holes = run.holes, short = cut === 'short', n = short ? 3 : run.rounds;   // the short cut (TikTok) asks the first 3 boxes of the run, the long cut (Instagram) all 5 and the app's result card
  const boxes = run.boxes.slice(0, n);
  run.boxes.forEach((q, i) => {
    const end = q.path[q.path.length - 1];
    if (Math.abs(end[0] - run.boxLength) > 1e-6 || Math.floor(end[1] * holes) !== q.answer) throw new Error('box ' + i + ': the path does not end in the answer hole');
  });
  if (holes !== 5 || run.rounds !== 5) throw new Error('update the hooks: not 5 holes / 5 boxes');
  console.log(`exitpath: seed ${seed}, ${n} boxes of the hard level, ${holes} holes, answers ${run.boxes.map((q) => q.answer + 1).join(' ')}, bounces ${run.boxes.map((q) => q.bounces).join(' ')}, every pick right ✓ (this cut: ${n} boxes)`);

  const k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = short ? 2.6 : 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const plen = (pts) => pts.slice(1).reduce((a, p, i) => a + Math.hypot(p[0] - pts[i][0], p[1] - pts[i][1]), 0);
  const pathSecs = boxes.map((q) => Math.min(2000, Math.max(600, 350 + plen(q.path) * 750)) / 1000);   // pathMillis() of ExitPathPage
  const think = (i) => (i === 0 ? 2.6 : 1.9) * k, afterPath = 0.7 * k;
  const picksRel = [], nextsRel = []; { let t = 0; boxes.forEach((_, i) => { t += think(i); picksRel.push(t); t += pathSecs[i] + afterPath; nextsRel.push(t); }); }
  const winRel = picksRel[n - 1] + pathSecs[n - 1] + 0.25, timeText = mmss(Math.round(winRel));
  const pts = n * 100, says = { 1: `Follow the ball. Pick one of ${numWords(holes)} holes.`, 2: 'Which hole will it leave from?', 3: 'One bounce changes everything.' };
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: short ? `${numWords(pts)} points. Can you do all five?` : "I bet you can't beat my score.", end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    if (!short) vd.result = slowVoiceLine(path.join(out, 'result.wav'), 0.82);   // owner's choice 2026-12-16: the shared challenge line ("I bet you can't beat my score.") is 18% slower, "I bet" was too fast
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + 0.4, picks = picksRel.map((r) => t0 + r), nexts = nextsRel.map((r) => t0 + r);
  const win = picks[n - 1] + pathSecs[n - 1] + 0.25, endStart = win + resultLen, total2 = endStart + endLen;
  const hooks = {
    1: `Follow the ball.<br>Pick <span class="y">1 of ${holes}</span> holes.`,
    2: 'Which hole will<br>it <span class="y">leave</span> from?',
    3: 'One <span class="y">bounce</span><br>changes everything.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: win, html: 'Walls bounce it. <span class="o">Bars</span> too.<br>Where does it <span class="y">end up</span>?' },
      { from: win + 0.1, to: endStart, html: short ? `<span class="g">${pts} points.</span> ${n} boxes down.<br>Can you do all 5?` : `<span class="g">${pts} points.</span> Out of ${n * 100}.<br>Beat my score.` },
    ],
    timer: null,
    data: { partial: short, total: run.rounds, boxes: boxes.map((q) => ({ launchY: q.launchY, angle: q.angle, answer: q.answer, bumpers: q.bumpers, path: q.path })), holes, boxLength: run.boxLength, bumperLength: run.bumperLength, picks: picks.map((p) => p - PHONE_IN), nexts: nexts.map((p) => p - PHONE_IN), pathSecs, win: win - PHONE_IN, timeText, streakBefore: 4 },
  };
  if (TR && short) { const t = TR_CAPS.exitpath; timeline.caps[0].html = t.hooks[hook - 1]; timeline.caps[1].html = t.rest[0]; timeline.caps[2].html = `<span class="g">${pts} puan.</span> ${n} kutu tamam.<br>Beşini de yapabilir misin?`; timeline.lang = lang; }   // the short cut has its own last caption (no run result), so it skips the tr-caps table
  // ---- sound: a note for the pick, a softer note for every bounce of the path as the ball reaches it, the win is a party popper and a chord ----
  const ev = [], used = new Set();
  boxes.forEach((q, i) => {
    const total = plen(q.path); let acc = 0;
    const m0 = note((i * 2) % 10, 52); used.add(m0); ev.push({ s: 'n' + m0, at: picks[i], vol: 0.26 });
    q.path.slice(1, -1).forEach((pt, j) => { acc += Math.hypot(pt[0] - q.path[j][0], pt[1] - q.path[j][1]); const m = note((j + 2 + i) % 10, 64); used.add(m); ev.push({ s: 'n' + m, at: picks[i] + pathSecs[i] * acc / total + 0.02, vol: 0.12 }); });
  });
  if (!short) ev.push({ s: 'confetti', at: win + 0.05, vol: 0.5 }, { s: 'chord', at: win + 0.07, vol: 0.3 });
  ev.push({ s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, ...boxes.flatMap((q, i) => [picks[i] - 0.3, picks[i] + pathSecs[i] + 0.1]), win + 0.05, win + 1.2, endStart + 1.2];
}

if (kind === 'findcountry') {
  // The run: the app's own questions (Medium level, 5 countries on a map of the region), dumped by ReelDumpTest into data/findcountry.json; this scene only plays them back (--seed=<n>, --level=2|3).
  // Checked here: every question has a point inside the country asked (the tap), and the reel taps it every time (500 / 500).
  const runs = JSON.parse(fs.readFileSync(path.join(here, 'data', 'findcountry.json'), 'utf8')), seed = Number(flag('seed', 16178)), level = Number(flag('level', 2)), run = runs.find((r) => r.seed === seed && r.level === level);
  if (!run) throw new Error(`no run with level ${level} seed ${seed} in data/findcountry.json`);
  const short = cut === 'short', n = short ? 3 : run.rounds;   // the short cut (TikTok) asks the first 3 countries and shows no result card, the long cut (Instagram) all 5
  if (run.rounds !== 5) throw new Error('update the hooks: not 5 questions');
  run.questions.forEach((q, i) => { if (!q.tap || !q.shapes.some((s) => s.id === q.id)) throw new Error('question ' + i + ': the country is not on the map'); });
  const questions = run.questions.slice(0, n);
  console.log(`findcountry: level ${level} seed ${seed}, ${n} of ${run.rounds} questions: ${run.questions.map((q) => q.en).join(', ')}; every tap right ✓`);

  const k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = short ? 2.6 : 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const think = (i) => (i === 0 ? 2.4 : 1.7) * k, afterTap = 1.0 * k, nextShow = 0.5 * k;
  const picksRel = [], nextsRel = []; { let t = 0; for (let i = 0; i < n; i++) { t += think(i); picksRel.push(t); t += afterTap; nextsRel.push(t); } }
  const pts = n * 100, says = { 1: `Find ${numWords(run.rounds)} countries. No hints.`, 2: 'Tap. Green. Next country.', 3: `${numWords(run.rounds)} countries. Can you find all?` };
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: short ? `${numWords(pts)} points. Can you find all five?` : "I bet you can't beat my score.", end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    if (!short) vd.result = slowVoiceLine(path.join(out, 'result.wav'), 0.82);
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + 0.4, picks = picksRel.map((r) => t0 + r), nexts = nextsRel.map((r) => t0 + r);
  const win = picks[n - 1] + 0.9, endStart = win + resultLen, total2 = endStart + endLen;
  const hooks = {
    1: `Find ${run.rounds} countries.<br>No <span class="y">hints</span>.`,
    2: 'Tap. <span class="g">Green</span>.<br>Next <span class="y">country</span>.',
    3: `${run.rounds} countries.<br>Can you find <span class="y">all</span>?`,
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: win, html: 'No names on the map.<br>Only <span class="y">shapes</span>.' },
      { from: win + 0.1, to: endStart, html: short ? `<span class="g">${pts} points.</span> ${n} countries down.<br>Can you find all ${run.rounds}?` : `<span class="g">${pts} points.</span> All ${run.rounds} found.<br>Beat my score.` },
    ],
    timer: null,
    data: { partial: short, total: run.rounds, mapW: run.mapW, mapH: run.mapH, questions: questions.map((q) => ({ id: q.id, en: q.en, tr: q.tr, tap: q.tap, shapes: q.shapes })), picks: picks.map((p) => p - PHONE_IN), nexts: nexts.map((p) => p - PHONE_IN), nextShow, win: win - PHONE_IN, streakBefore: 4 },
  };
  if (TR && short) { const t = TR_CAPS.findcountry; timeline.caps[0].html = t.hooks[hook - 1]; timeline.caps[1].html = t.rest[0]; timeline.caps[2].html = hook === 3 ? `<span class="g">${pts} puan.</span> ${n} ülke tamam.<br>${run.rounds - n} ülke daha var.` : `<span class="g">${pts} puan.</span> ${n} ülke tamam.<br>Beşini de bulabilir misin?`; timeline.lang = lang; }   // hook 3 already asks "can you find all", so its last caption does not repeat it
  // ---- sound: a note for every tap, the right country answers with a higher one, the win is a party popper and a chord ----
  const ev = [], used = new Set();
  questions.forEach((_, i) => { const m0 = note((i * 2) % 10, 52), m1 = note((i * 2 + 4) % 10, 64); used.add(m0); used.add(m1); ev.push({ s: 'n' + m0, at: picks[i], vol: 0.26 }, { s: 'n' + m1, at: picks[i] + 0.12, vol: 0.18 }); });
  if (!short) ev.push({ s: 'confetti', at: win + 0.05, vol: 0.5 }, { s: 'chord', at: win + 0.07, vol: 0.3 });
  ev.push({ s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, ...questions.flatMap((q, i) => [picks[i] - 0.3, picks[i] + 0.5]), win + 0.05, win + 1.2, endStart + 1.2];
}

if (kind === 'whichcountry') {
  // The run: the app's own questions (Medium level, 5 countries each drawn alone with four names), dumped by ReelDumpTest into data/whichcountry.json; this scene only plays them back (--seed=<n>, --level=2|3).
  // Hook 2 (T) shows the guide: two hints on each of the first two questions strike out two wrong names before the tap, the other hooks use none.
  const runs = JSON.parse(fs.readFileSync(path.join(here, 'data', 'whichcountry.json'), 'utf8')), seed = Number(flag('seed', 1128)), level = Number(flag('level', 2)), run = runs.find((r) => r.seed === seed && r.level === level);
  if (!run) throw new Error(`no run with level ${level} seed ${seed} in data/whichcountry.json`);
  const short = cut === 'short', n = short ? 3 : run.rounds;   // the short cut (TikTok) asks the first 3 countries and shows no result card, the long cut (Instagram) all 5
  if (run.rounds !== 5) throw new Error('update the hooks: not 5 questions');
  run.questions.forEach((q, i) => { if (q.options.length !== 4 || !q.options.some((o) => o.id === q.id) || !q.rings.length) throw new Error('question ' + i + ' is not a full question'); });
  const questions = run.questions.slice(0, n);
  console.log(`whichcountry: level ${level} seed ${seed}, ${n} of ${run.rounds} questions: ${run.questions.map((q) => q.en).join(', ')}; every pick right ✓`);

  const k = short ? 0.85 : 1, useHints = hook === 2;
  let hookEnd = short ? 2.2 : 3.0, resultLen = short ? 2.6 : 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const nHints = (i) => (useHints && i < 2 ? 2 : 0);
  const base = (i) => (i === 0 ? 2.4 : 1.7) * k, think = (i) => base(i) + (nHints(i) ? nHints(i) * 0.8 + 0.8 : 0), afterTap = 1.0 * k, nextShow = 0.5 * k;
  const picksRel = [], nextsRel = [], hintsRel = []; { let t = 0; for (let i = 0; i < n; i++) { const c = nHints(i); hintsRel.push(Array.from({ length: c }, (_, j) => t + base(i) + 0.4 + j * 0.8)); t += think(i); picksRel.push(t); t += afterTap; nextsRel.push(t); } }
  const pts = n * 100, says = { 1: 'Name it from its <break time="0.15s" /> shape alone.', 2: 'Watch the hints remove names.', 3: `Four names. Only one is right.` };
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: short ? `${numWords(pts)} points. Can you name all five?` : "I bet you can't beat my score.", end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    if (!short) vd.result = slowVoiceLine(path.join(out, 'result.wav'), 0.82);
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + 0.4, picks = picksRel.map((r) => t0 + r), nexts = nextsRel.map((r) => t0 + r), hintsAt = hintsRel.map((a) => a.map((r) => t0 + r));
  const win = picks[n - 1] + 0.9, endStart = win + resultLen, total2 = endStart + endLen;
  const hooks = {
    1: 'Name it from<br>its <span class="y">shape</span> alone.',
    2: 'Watch the <span class="y">hints</span><br>remove names.',
    3: '<span class="y">4 names</span>.<br>Only 1 is right.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: win, html: 'Just the outline.<br>No <span class="y">map</span>, no help.' },
      { from: win + 0.1, to: endStart, html: short ? `<span class="g">${pts} points.</span> ${n} countries named.<br>${hook === 3 ? `${run.rounds - n} more to go.` : `Can you name all ${run.rounds}?`}` : `<span class="g">${pts} points.</span> All ${run.rounds} named.<br>Beat my score.` },
    ],
    timer: null,
    data: { partial: short, total: run.rounds, panelW: run.panelW, panelH: run.panelH, questions: questions.map((q) => ({ id: q.id, en: q.en, tr: q.tr, options: q.options, rings: q.rings })), picks: picks.map((p) => p - PHONE_IN), nexts: nexts.map((p) => p - PHONE_IN), hints: hintsAt.map((a) => a.map((p) => p - PHONE_IN)), nextShow, win: win - PHONE_IN, streakBefore: 4 },
  };
  if (TR && short) { const t = TR_CAPS.whichcountry; timeline.caps[0].html = t.hooks[hook - 1]; timeline.caps[1].html = t.rest[0]; timeline.caps[2].html = `<span class="g">${pts} puan.</span> ${n} ülke bilindi.<br>${hook === 3 ? `${run.rounds - n} ülke daha var.` : 'Beşini de bilebilir misin?'}`; timeline.lang = lang; }
  // ---- sound: a note for every pick, the right name answers with a higher one, a soft tick for every hint, the win is a party popper and a chord ----
  const ev = [], used = new Set();
  questions.forEach((_, i) => { const m0 = note((i * 2) % 10, 52), m1 = note((i * 2 + 4) % 10, 64); used.add(m0); used.add(m1); ev.push({ s: 'n' + m0, at: picks[i], vol: 0.26 }, { s: 'n' + m1, at: picks[i] + 0.12, vol: 0.18 }); hintsAt[i].forEach((h) => { const m = note(3, 76); used.add(m); ev.push({ s: 'n' + m, at: h, vol: 0.14 }); }); });
  if (!short) ev.push({ s: 'confetti', at: win + 0.05, vol: 0.5 }, { s: 'chord', at: win + 0.07, vol: 0.3 });
  ev.push({ s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, ...questions.flatMap((q, i) => [picks[i] - 0.3, picks[i] + 0.5]), win + 0.05, win + 1.2, endStart + 1.2];
}

if (kind === 'findcapital') {
  // The run: the app's own questions (Medium level, 5 countries each drawn alone with four capitals), dumped by ReelDumpTest into data/whichcapital.json; this scene only plays them back (--seed=<n>, --level=2|3).
  // Hook 2 (T) shows the guide: on each of the first two questions the first hint names the country on the shape, the second strikes out a wrong capital; the other hooks use none.
  const runs = JSON.parse(fs.readFileSync(path.join(here, 'data', 'whichcapital.json'), 'utf8')), seed = Number(flag('seed', 1059)), level = Number(flag('level', 2)), run = runs.find((r) => r.seed === seed && r.level === level);
  if (!run) throw new Error(`no run with level ${level} seed ${seed} in data/whichcapital.json`);
  const short = cut === 'short', n = short ? 3 : run.rounds;   // the short cut (TikTok) asks the first 3 countries and shows no result card, the long cut (Instagram) all 5
  if (run.rounds !== 5) throw new Error('update the hooks: not 5 questions');
  run.questions.forEach((q, i) => { if (q.options.length !== 4 || !q.options.some((o) => o.id === q.id) || !q.rings.length) throw new Error('question ' + i + ' is not a full question'); });
  const questions = run.questions.slice(0, n);
  console.log(`findcapital: level ${level} seed ${seed}, ${n} of ${run.rounds} questions: ${run.questions.map((q) => q.en).join(', ')}; every pick right ✓`);

  const k = short ? 0.85 : 1, useHints = hook === 2;
  let hookEnd = short ? 2.2 : 3.0, resultLen = short ? 2.6 : 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const nHints = (i) => (useHints && i < 2 ? 2 : 0);
  const base = (i) => (i === 0 ? 2.4 : 1.7) * k, think = (i) => base(i) + (nHints(i) ? nHints(i) * 0.8 + 0.8 : 0), afterTap = 1.0 * k, nextShow = 0.5 * k;
  const picksRel = [], nextsRel = [], hintsRel = []; { let t = 0; for (let i = 0; i < n; i++) { const c = nHints(i); hintsRel.push(Array.from({ length: c }, (_, j) => t + base(i) + 0.4 + j * 0.8)); t += think(i); picksRel.push(t); t += afterTap; nextsRel.push(t); } }
  const pts = n * 100, says = { 1: 'Name its <break time="0.15s" /> capital. Shape only.', 2: 'A hint names the country.', 3: 'Four capitals. Only one fits.' };
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: short ? `${numWords(pts)} points. Can you name all five capitals?` : "I bet you can't beat my score.", end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    if (!short) vd.result = slowVoiceLine(path.join(out, 'result.wav'), 0.82);
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + 0.4, picks = picksRel.map((r) => t0 + r), nexts = nextsRel.map((r) => t0 + r), hintsAt = hintsRel.map((a) => a.map((r) => t0 + r));
  const win = picks[n - 1] + 0.9, endStart = win + resultLen, total2 = endStart + endLen;
  const hooks = {
    1: 'Name its <span class="y">capital</span>.<br>Shape only.',
    2: 'A <span class="y">hint</span> names<br>the country.',
    3: '<span class="y">4 capitals</span>.<br>Only 1 fits.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: win, html: 'Just the outline.<br>Then its <span class="y">capital</span>.' },
      { from: win + 0.1, to: endStart, html: short ? `<span class="g">${pts} points.</span> ${n} capitals named.<br>${hook === 3 ? `${run.rounds - n} more to go.` : `Can you name all ${run.rounds}?`}` : `<span class="g">${pts} points.</span> All ${run.rounds} right.<br>Beat my score.` },
    ],
    timer: null,
    data: { capital: true, partial: short, total: run.rounds, panelW: run.panelW, panelH: run.panelH, questions: questions.map((q) => ({ id: q.id, en: q.en, tr: q.tr, options: q.options, rings: q.rings })), picks: picks.map((p) => p - PHONE_IN), nexts: nexts.map((p) => p - PHONE_IN), hints: hintsAt.map((a) => a.map((p) => p - PHONE_IN)), nextShow, win: win - PHONE_IN, streakBefore: 4 },
  };
  if (TR && short) { const t = TR_CAPS.findcapital; timeline.caps[0].html = t.hooks[hook - 1]; timeline.caps[1].html = t.rest[0]; timeline.caps[2].html = `<span class="g">${pts} puan.</span> ${n} başkent bilindi.<br>${hook === 3 ? `${run.rounds - n} başkent daha var.` : 'Beşini de bilebilir misin?'}`; timeline.lang = lang; }
  // ---- sound: a note for every pick, the right name answers with a higher one, a soft tick for every hint, the win is a party popper and a chord ----
  const ev = [], used = new Set();
  questions.forEach((_, i) => { const m0 = note((i * 2) % 10, 52), m1 = note((i * 2 + 4) % 10, 64); used.add(m0); used.add(m1); ev.push({ s: 'n' + m0, at: picks[i], vol: 0.26 }, { s: 'n' + m1, at: picks[i] + 0.12, vol: 0.18 }); hintsAt[i].forEach((h) => { const m = note(3, 76); used.add(m); ev.push({ s: 'n' + m, at: h, vol: 0.14 }); }); });
  if (!short) ev.push({ s: 'confetti', at: win + 0.05, vol: 0.5 }, { s: 'chord', at: win + 0.07, vol: 0.3 });
  ev.push({ s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, ...questions.flatMap((q, i) => [picks[i] - 0.3, picks[i] + 0.5]), win + 0.05, win + 1.2, endStart + 1.2];
}

if (kind === 'letterswap') {
  // The board: a dump of the app's own puzzle (EASY level, 5 x 5 with six words) and of a shortest solution, with the colours the app gives every state, made by ReelDumpTest into data/letterswap-en.json / -tr.json (--seed=<n>; the
  // English reels play an English board, the Turkish ones a Turkish board). This scene only plays it back: every swap is the app's own hint swap, the number of swaps is the par.
  const runs = JSON.parse(fs.readFileSync(path.join(here, 'data', `letterswap-${TR ? 'tr' : 'en'}.json`), 'utf8')), seed = Number(flag('seed', TR ? 36 : 55)), run = runs.find((r) => r.seed === seed);
  if (!run) throw new Error(`no board with seed ${seed} in data/letterswap-${TR ? 'tr' : 'en'}.json`);
  const N = run.swaps.length;
  if (N !== run.par || run.states.length !== N + 1 || run.states[N].colors.replace(/[-G]/g, '') !== '') throw new Error('the replay does not end solved in par swaps');
  if (N !== 7) throw new Error('update the hooks: the board is not a 7 swap board');
  console.log(`letterswap: ${run.lang} seed ${run.seed}, ${N} swaps (par ${run.par}): ${run.words.join(' ')}; the replay ends solved ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: `Solve it in ${numWords(N)} swaps.`, 2: 'Swap letters. Six words appear.', 3: 'Wait, those are all words?' };
  const lookFirst = 2.2, gapAt = (i) => (i === 0 ? 2.0 : i < 3 ? 1.6 : 1.35) * k, PAIR = 0.5;
  const rel = []; { let t = 0; run.swaps.forEach((s, i) => { rel.push({ a: s[0], b: s[1], t }); t += gapAt(i); }); }
  const secs = Math.round(rel[N - 1].t + PAIR + 2.0 + 1.5), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: "I bet you can't beat my time.", end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    vd.result = slowVoiceLine(path.join(out, 'result.wav'), 0.82);
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, taps = rel.map((x) => ({ a: x.a, b: x.b, t1: t0 + x.t, t2: t0 + x.t + PAIR }));
  const lastT = taps[N - 1].t2 + 0.34, win = lastT + 0.25, endStart = win + resultLen, total2 = endStart + endLen;
  const hooks = {
    1: `Solve it in<br><span class="y">${N} swaps</span>.`,
    2: 'Swap letters.<br><span class="y">Six words</span> appear.',
    3: 'Wait, those are<br><span class="y">all words</span>?',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: taps[1].t1 - 0.1, html: 'Tap two letters.<br>They <span class="y">trade places</span>.' },
      { from: taps[1].t1 - 0.1, to: win, html: 'Three words <span class="y">across</span>.<br>Three <span class="y">down</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${N} swaps.</span> ${timeText}.<br>Beat my time.` },
    ],
    timer: null,
    data: { states: run.states, swaps: run.swaps, par: run.par, taps: taps.map((x) => ({ a: x.a, b: x.b, t1: x.t1 - PHONE_IN, t2: x.t2 - PHONE_IN })), timeText, streakBefore: 4 },
  };
  // ---- sound: a note for the first tap, a higher one for the second, the win is a party popper and a chord ----
  const ev = [], used = new Set();
  taps.forEach((x, i) => { const m0 = note(i % 10, 52), m1 = note((i + 3) % 10, 60); used.add(m0); used.add(m1); ev.push({ s: 'n' + m0, at: x.t1, vol: 0.22 }, { s: 'n' + m1, at: x.t2, vol: 0.24 }); });
  ev.push({ s: 'confetti', at: lastT + 0.05, vol: 0.5 }, { s: 'chord', at: lastT + 0.07, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.4, taps[0].t1 + 0.2, taps[0].t2 + 0.15, taps[0].t2 + 0.6, taps[2].t2 + 0.6, taps[4].t2 + 0.6, taps[N - 2].t2 + 0.6, lastT + 0.1, win + 0.05, win + 1.2, endStart + 1.2];
}

if (kind === 'wordladder') {
  // The ladder: a dump of the app's own puzzle (MEDIUM level, 4 steps) with its shortest chain that has the most common words, made by ReelDumpTest into data/wordladder-en.json / -tr.json (--seed=<n>; the English reels play an
  // English ladder, the Turkish ones a Turkish ladder). This scene only types it: the player types every word of the chain letter by letter and presses Enter.
  const runs = JSON.parse(fs.readFileSync(path.join(here, 'data', `wordladder-${TR ? 'tr' : 'en'}.json`), 'utf8')), seed = Number(flag('seed', TR ? 210 : 18)), run = runs.find((r) => r.seed === seed);
  if (!run) throw new Error(`no ladder with seed ${seed} in data/wordladder-${TR ? 'tr' : 'en'}.json`);
  const P = run.path, N = P.length - 1;
  if (N !== run.par || P[0] !== run.start || P[N] !== run.target) throw new Error('the chain does not run from start to target in par steps');
  if (N !== 4) throw new Error('update the hooks: not a 4 step ladder');
  P.forEach((w, i) => { if (i && [...w].filter((c, j) => c !== P[i - 1][j]).length !== 1) throw new Error('not one letter apart: ' + P[i - 1] + ' ' + w); });
  console.log(`wordladder: ${run.lang} seed ${run.seed}, ${N} steps (par ${run.par}): ${P.join(' > ')}; one letter apart at every step ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: `Reach it in ${numWords(N)} steps.`, 2: 'Watch the ladder build.', 3: 'Change one letter at a time.' };
  const lookFirst = 2.2, TYPE = 0.22, ENTER = 0.4, afterStep = (i) => (i === 0 ? 1.4 : 1.1) * k;
  const rel = []; { let t = 0; for (let i = 0; i < N; i++) { const tl = Array.from({ length: 5 }, (_, j) => t + j * TYPE * k); rel.push({ word: P[i + 1], tl, te: tl[4] + ENTER * k }); t = rel[i].te + afterStep(i) + 0.9; } }
  const secs = Math.round(rel[N - 1].te + 2.0 + 1.5), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: "I bet you can't beat my time.", end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    vd.result = slowVoiceLine(path.join(out, 'result.wav'), 0.82);
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, steps = rel.map((x) => ({ word: x.word, tl: x.tl.map((v) => t0 + v), te: t0 + x.te }));
  const lastT = steps[N - 1].te + 0.5 + 0.4, win = lastT + 0.25, endStart = win + resultLen, total2 = endStart + endLen;
  const hooks = {
    1: `Reach it in<br><span class="y">${N} steps</span>.`,
    2: 'Watch the<br><span class="y">ladder</span> build.',
    3: 'Change <span class="y">one letter</span><br>at a time.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: steps[1].tl[0] - 0.1, html: hook === 3 ? 'Every word on the way<br>is a <span class="y">real word</span>.' : 'Each step changes<br><span class="y">one letter</span>.' },
      { from: steps[1].tl[0] - 0.1, to: win, html: hook === 3 ? `<span class="y">${run.start}</span> to <span class="y">${run.target}</span>.` : 'Every word is a<br><span class="y">real word</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${N} steps.</span> ${timeText}.<br>Beat my time.` },
    ],
    timer: null,
    data: { path: P, target: run.target, par: run.par, steps: steps.map((x) => ({ word: x.word, tl: x.tl.map((v) => v - PHONE_IN), te: x.te - PHONE_IN })), timeText, streakBefore: 4 },
  };
  if (TR) { const t = TR_CAPS.wordladder; timeline.caps[0].html = t.hooks[hook - 1]; timeline.caps[1].html = hook === 3 ? 'Aradaki her kelime<br><span class="y">gerçek bir kelime</span>.' : t.rest[0]; timeline.caps[2].html = hook === 3 ? `<span class="y">${run.start}</span> → <span class="y">${run.target}</span>.` : t.rest[1]; timeline.caps[3].html = `<span class="g">${N} adım.</span> ${timeText}.<br>Süremi geç.`; timeline.lang = lang; }   // the words of a Turkish ladder are Turkish, so it does not go through the numbers of the English captions
  // ---- sound: a faint tick for every letter, a note when Enter is pressed (rising), the win is a party popper and a chord ----
  const ev = [], used = new Set();
  steps.forEach((x, i) => { const m = note((i * 2) % 10, 55); used.add(m); x.tl.forEach((tt) => ev.push({ s: 'tick', at: tt, vol: 0.12 })); ev.push({ s: 'n' + m, at: x.te, vol: 0.26 }); });
  ev.push({ s: 'confetti', at: lastT + 0.05, vol: 0.5 }, { s: 'chord', at: lastT + 0.07, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    { name: 'tick', kind: 'pluck', midi: 84, dur: 0.12, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.4, steps[0].tl[2], steps[0].te + 0.1, steps[0].te + 0.7, steps[1].te + 0.7, steps[2].te + 0.7, steps[3].tl[3], lastT + 0.1, win + 0.05, win + 1.2, endStart + 1.2];
}

if (kind === 'wordhunt') {
  // The hunt: a dump of the app's own puzzle (MEDIUM level, a topic with 4 words laid on a 5 x 5 grid) and of the path every word was laid on, made by ReelDumpTest into data/wordhunt-en.json / -tr.json (--seed=<n>; the English reels play an
  // English topic, the Turkish ones a Turkish topic). This scene only drags over those paths, one word after the other, in the order of the slots.
  const runs = JSON.parse(fs.readFileSync(path.join(here, 'data', `wordhunt-${TR ? 'tr' : 'en'}.json`), 'utf8')), seed = Number(flag('seed', TR ? 14 : 13)), run = runs.find((r) => r.seed === seed);
  if (!run) throw new Error(`no hunt with seed ${seed} in data/wordhunt-${TR ? 'tr' : 'en'}.json`);
  const W = run.words, N = W.length;
  if (N !== 4) throw new Error('update the hooks: not a 4 word hunt');
  W.forEach((w) => { if (w.path.map((c) => run.letters[c]).join('') !== w.word) throw new Error('path does not spell ' + w.word); w.path.forEach((c, i) => { if (i && !(Math.abs(Math.floor(c / run.cols) - Math.floor(w.path[i - 1] / run.cols)) <= 1 && Math.abs(c % run.cols - w.path[i - 1] % run.cols) <= 1)) throw new Error('cells not touching in ' + w.word); }); });
  console.log(`wordhunt: ${run.lang} seed ${run.seed}, ${run.title}: ${W.map((w) => w.word).join(' ')} on ${run.rows} x ${run.cols}; every path spells its word over touching cells ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: `Find all ${numWords(N)} words.`, 2: 'Trace the hidden words.', 3: 'They are all in this grid.' };
  const lookFirst = 2.4, STEP = 0.17 * k, LIFT = 0.25 * k, gapAfter = (i) => (i === 0 ? 1.1 : 0.9) * k;
  const rel = []; { let t = 0; W.forEach((w, i) => { const tc = w.path.map((_, j) => t + j * STEP); rel.push({ word: w.word, path: w.path, ts: t, tc, te: tc[tc.length - 1] + LIFT }); t = rel[i].te + gapAfter(i); }); }
  const secs = Math.round(rel[N - 1].te + 2.0 + 1.5), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: "I bet you can't beat my time.", end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    vd.result = slowVoiceLine(path.join(out, 'result.wav'), 0.82);
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, words = rel.map((x) => ({ word: x.word, path: x.path, ts: t0 + x.ts, tc: x.tc.map((v) => t0 + v), te: t0 + x.te }));
  const lastT = words[N - 1].te, win = lastT + 0.45, endStart = win + resultLen, total2 = endStart + endLen;
  const hooks = {
    1: `Find all<br><span class="y">${N} words</span>.`,
    2: 'Trace the<br><span class="y">hidden words</span>.',
    3: 'They are all<br><span class="y">in this grid</span>.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: words[1].ts - 0.1, html: 'Slide across<br><span class="y">touching letters</span>.' },
      { from: words[1].ts - 0.1, to: win, html: 'The <span class="y">diagonal</span> ones too.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">All ${N} words.</span> ${timeText}.<br>Beat my time.` },
    ],
    timer: null,
    data: { title: run.title, rows: run.rows, cols: run.cols, letters: run.letters, words: words.map((x) => ({ word: x.word, path: x.path, ts: x.ts - PHONE_IN, tc: x.tc.map((v) => v - PHONE_IN), te: x.te - PHONE_IN })), timeText, streakBefore: 4 },
  };
  if (TR) { const t = TR_CAPS.wordhunt; timeline.caps[0].html = t.hooks[hook - 1]; timeline.caps[1].html = t.rest[0]; timeline.caps[2].html = t.rest[1]; timeline.caps[3].html = `<span class="g">${N} kelime.</span> ${timeText}.<br>Süremi geç.`; timeline.lang = lang; }   // the topic of a Turkish hunt is Turkish: it does not go through the numbers of the English captions
  // ---- sound: a faint note for every cell of the path (a rising run), a chime when the word is found, the win is a party popper and a chord ----
  const ev = [], used = new Set();
  words.forEach((x, i) => { x.tc.forEach((tt, j) => { const m = note((j + i) % 10, 55); used.add(m); ev.push({ s: 'n' + m, at: tt, vol: 0.1 }); }); ev.push({ s: 'found', at: x.te, vol: 0.28 }); });
  ev.push({ s: 'confetti', at: lastT + 0.05, vol: 0.5 }, { s: 'chord', at: lastT + 0.07, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    { name: 'found', kind: 'chime', midi: 79, dur: 0.6, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.4, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.4, words[0].tc[2], words[0].te - 0.05, words[0].te + 0.3, words[1].tc[3], words[1].te + 0.4, words[2].tc[4], words[3].tc[3], lastT + 0.1, win + 0.05, win + 1.2, endStart + 1.2];
}

if (kind === 'anglesense') {
  // The run: the app's own five angles (Medium level: a target shown for 2 s, then hidden), dumped by ReelDumpTest into data/anglesense.json (--seed=<n>). The guesses are the reel's: a hand turned the arm ERRS degrees off (over, under, over...), and
  // the points come from the app's formula (100 * max(0, 1 - error / 30)). The target angle is never shown before it is hidden for the guess: the arm is turned from memory.
  const runs = JSON.parse(fs.readFileSync(path.join(here, 'data', 'anglesense.json'), 'utf8')), seed = Number(flag('seed', 13)), level = Number(flag('level', 2)), run = runs.find((r) => r.seed === seed && r.level === level);
  if (!run) throw new Error(`no run with level ${level} seed ${seed} in data/anglesense.json`);
  const ERRS = [5, 2, 9, 0, 4], SIGN = [1, -1, -1, 1, 1];
  if (run.questions.length !== 5) throw new Error('update the hooks: not 5 angles');
  const short = cut === 'short', n = short ? 3 : 5, k = short ? 0.85 : 1, showLen = run.showMs / 1000;
  const qs = run.questions.slice(0, n).map((q, i) => ({ ...q, err: ERRS[i], guess: q.degrees + SIGN[i] * ERRS[i] }));
  const pts = (q) => Math.round(100 * Math.max(0, 1 - q.err / run.forgive)), total = qs.reduce((s, q) => s + pts(q), 0);
  console.log(`anglesense: level ${level} seed ${seed}: ${run.questions.map((q) => q.degrees + '°').join(' ')}; guesses ${qs.map((q) => q.guess + '°').join(' ')}; points ${qs.map(pts).join(' ')} = ${total} of ${n * 100}`);
  let hookEnd = short ? 2.2 : 3.0, resultLen = short ? 2.6 : 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Guess five angles. No protractor.', 2: 'Is it thirty degrees? Check.', 3: 'Watch the real angle open up.' };
  // one round, relative to its own start (the tap on Start / Next angle): the target for showLen, a pause, the arm turns, OK, the answer, the next tap
  const gap = 0.3 * k, turn = 1.3 * k, beforeOk = 0.4 * k, answer = 1.5 * k;
  const rel = []; { let t = 0; for (let i = 0; i < n; i++) { const tArm0 = t + showLen + gap, tArm1 = tArm0 + turn, tOk = tArm1 + beforeOk; rel.push({ tShow: t, tArm0, tArm1, tOk }); t = tOk + answer; } }
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: "I bet you can't beat my score.", end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    vd.result = slowVoiceLine(path.join(out, 'result.wav'), 0.82);
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + 0.5, R = rel.map((r) => ({ tShow: t0 + r.tShow, tArm0: t0 + r.tArm0, tArm1: t0 + r.tArm1, tOk: t0 + r.tOk }));
  const win = R[n - 1].tOk + 0.9, endStart = win + resultLen, total2 = endStart + endLen;
  const hooks = {
    1: 'Guess <span class="y">5 angles</span>.<br>No protractor.',
    2: 'Is it <span class="y">30 degrees</span>?<br>Check.',
    3: 'Watch the <span class="y">real angle</span><br>open up.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: R[0].tOk, html: `It <span class="y">disappears</span><br>in ${numWords(showLen)} seconds.` },
      { from: R[0].tOk, to: R[n - 1].tArm0, html: 'The closer, the<br><span class="y">more points</span>.' },
      { from: R[n - 1].tArm0, to: win, html: 'Turn it from <span class="y">memory</span>.' },
      { from: win + 0.1, to: endStart, html: short ? `<span class="g">${total} points.</span> ${n} angles down.<br>Can you beat ${n * 100}?` : `<span class="g">${total} points.</span> Out of ${n * 100}.<br>Beat my score.` },
    ],
    timer: null,
    data: { partial: short, total: 5, forgive: run.forgive, showLen, rounds: qs.map((q, i) => ({ degrees: q.degrees, targetTurn: q.targetTurn, answerTurn: q.answerTurn, mirrored: q.mirrored, err: q.err, guess: q.guess, tShow: R[i].tShow - PHONE_IN, tArm0: R[i].tArm0 - PHONE_IN, tArm1: R[i].tArm1 - PHONE_IN, tOk: R[i].tOk - PHONE_IN })), win: win - PHONE_IN, streakBefore: 4 },
  };
  if (TR) { const t = TR_CAPS.anglesense; timeline.caps[0].html = t.hooks[hook - 1]; timeline.caps[1].html = t.rest[0]; timeline.caps[2].html = t.rest[1]; timeline.caps[3].html = t.rest[2]; timeline.caps[4].html = short ? `<span class="g">${total} puan.</span> ${n} açı tamam.<br>${n * 100} puanı geçebilir misin?` : `<span class="g">${total} puan.</span> ${n * 100} üzerinden.<br>Puanımı geç.`; timeline.lang = lang; }
  // ---- sound: a faint note while the arm turns, a click at OK, a bright note for a good guess, the win is a party popper and a chord ----
  const ev = [], used = new Set();
  qs.forEach((q, i) => { const m0 = note((i * 2) % 10, 52), m1 = note((i * 2 + 4) % 10, 64); used.add(m0); used.add(m1); ev.push({ s: 'n' + m0, at: R[i].tOk, vol: 0.26 }, { s: 'n' + m1, at: R[i].tOk + 0.12, vol: pts(q) >= 70 ? 0.2 : 0.1 }); for (let j = 0; j < 5; j++) { const m = note(j + 2, 64); used.add(m); ev.push({ s: 'n' + m, at: R[i].tArm0 + j * (R[i].tArm1 - R[i].tArm0) / 5, vol: 0.06 }); } });
  if (!short) ev.push({ s: 'confetti', at: win + 0.05, vol: 0.5 }, { s: 'chord', at: win + 0.07, vol: 0.3 });
  ev.push({ s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, R[0].tShow + 1.0, R[0].tArm0 + 0.3, R[0].tArm1 + 0.1, R[0].tOk + 0.5, R[1].tShow + 1.0, R[2].tArm0 + 0.5, R[2].tOk + 0.5, R[n - 1].tOk + 0.5, win + 0.05, win + 1.2, endStart + 1.2];
}

if (kind === 'fillratio') {
  // The run: the app's own five pictures (Medium level: a bar, a glass or a pie that is part full, always on screen), dumped by ReelDumpTest into data/fillratio.json (--seed=<n>). The guesses are the reel's: a thumb moved the slider ERRS
  // percent points off (over, under, ...), the points come from the app's formula (100 * max(0, 1 - error / 12)).
  const runs = JSON.parse(fs.readFileSync(path.join(here, 'data', 'fillratio.json'), 'utf8')), seed = Number(flag('seed', 0)), level = Number(flag('level', 2)), run = runs.find((r) => r.seed === seed && r.level === level);
  if (!run) throw new Error(`no run with level ${level} seed ${seed} in data/fillratio.json`);
  const ERRS = [3, 1, 6, 0, 2], SIGN = [1, -1, 1, 1, -1];
  if (run.questions.length !== 5) throw new Error('update the hooks: not 5 pictures');
  const short = cut === 'short', n = short ? 3 : 5, k = short ? 0.85 : 1;
  const qs = run.questions.slice(0, n).map((q, i) => ({ ...q, err: ERRS[i], guess: q.percent + SIGN[i] * ERRS[i] }));
  const pts = (q) => Math.round(100 * Math.max(0, 1 - q.err / run.forgive)), total = qs.reduce((s, q) => s + pts(q), 0);
  console.log(`fillratio: level ${level} seed ${seed}: ${run.questions.map((q) => q.kind + ' ' + q.percent + '%').join(', ')}; guesses ${qs.map((q) => q.guess + '%').join(' ')}; points ${qs.map(pts).join(' ')} = ${total} of ${n * 100}`);
  let hookEnd = short ? 2.2 : 3.0, resultLen = short ? 2.6 : 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Five pictures. How full is each?', 2: `Off by only ${numWords(ERRS[0])} percent.`, 3: 'Watch it fill. Was your guess right?' };
  // one round, relative to its own start: the picture is read, the slider moves, OK, the answer, the next tap
  const look = (i) => (i === 0 ? 1.5 : 0.8) * k, turn = 1.1 * k, beforeOk = 0.4 * k, answer = 1.4 * k;
  const rel = []; { let t = 0; for (let i = 0; i < n; i++) { const tArm0 = t + look(i), tArm1 = tArm0 + turn, tOk = tArm1 + beforeOk; rel.push({ tStart: t, tArm0, tArm1, tOk }); t = tOk + answer; } }
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: "I bet you can't beat my score.", end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    vd.result = slowVoiceLine(path.join(out, 'result.wav'), 0.82);
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + 0.5, R = rel.map((r) => ({ tStart: t0 + r.tStart, tArm0: t0 + r.tArm0, tArm1: t0 + r.tArm1, tOk: t0 + r.tOk }));
  const win = R[n - 1].tOk + 0.9, endStart = win + resultLen, total2 = endStart + endLen;
  const hooks = {
    1: '<span class="y">5 pictures</span>.<br>How full is each?',
    2: 'Off by only<br><span class="y">' + ERRS[0] + ' percent</span>.',
    3: 'Watch it <span class="y">fill</span>.<br>Was your guess right?',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: R[0].tOk, html: 'No numbers.<br>Just your <span class="y">eyes</span>.' },
      { from: R[0].tOk, to: win, html: `More than ${run.forgive} off<br>scores <span class="r">nothing</span>.` },
      { from: win + 0.1, to: endStart, html: short ? `<span class="g">${total} points.</span> ${n} pictures down.<br>Can you beat ${n * 100}?` : `<span class="g">${total} points.</span> Out of ${n * 100}.<br>Beat my score.` },
    ],
    timer: null,
    data: { partial: short, total: 5, forgive: run.forgive, rounds: qs.map((q, i) => ({ kind: q.kind, percent: q.percent, err: q.err, guess: q.guess, tStart: R[i].tStart - PHONE_IN, tArm0: R[i].tArm0 - PHONE_IN, tArm1: R[i].tArm1 - PHONE_IN, tOk: R[i].tOk - PHONE_IN })), win: win - PHONE_IN, streakBefore: 4 },
  };
  if (TR) { const t = TR_CAPS.fillratio; timeline.caps[0].html = t.hooks[hook - 1]; timeline.caps[1].html = t.rest[0]; timeline.caps[2].html = t.rest[1]; timeline.caps[3].html = short ? `<span class="g">${total} puan.</span> ${n} resim tamam.<br>${n * 100} puanı geçebilir misin?` : `<span class="g">${total} puan.</span> ${n * 100} üzerinden.<br>Puanımı geç.`; timeline.lang = lang; }
  // ---- sound: a faint tick while the slider moves, a note at OK (brighter for a good guess), the win is a party popper and a chord ----
  const ev = [], used = new Set();
  qs.forEach((q, i) => { const m0 = note((i * 2) % 10, 52), m1 = note((i * 2 + 4) % 10, 64); used.add(m0); used.add(m1); ev.push({ s: 'n' + m0, at: R[i].tOk, vol: 0.26 }, { s: 'n' + m1, at: R[i].tOk + 0.12, vol: pts(q) >= 70 ? 0.2 : 0.1 }); for (let j = 0; j < 5; j++) { const m = note(j + 2, 64); used.add(m); ev.push({ s: 'n' + m, at: R[i].tArm0 + j * (R[i].tArm1 - R[i].tArm0) / 5, vol: 0.06 }); } });
  if (!short) ev.push({ s: 'confetti', at: win + 0.05, vol: 0.5 }, { s: 'chord', at: win + 0.07, vol: 0.3 });
  ev.push({ s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, R[0].tStart + 0.8, R[0].tArm0 + 0.5, R[0].tArm1 + 0.1, R[0].tOk + 0.5, R[1].tArm0 + 0.5, R[2].tOk + 0.5, R[n - 1].tOk + 0.5, win + 0.05, win + 1.2, endStart + 1.2];
}

if (kind === 'dotcount') {
  // The run: the app's own five pictures (Medium level: 25 to 40 dots, shown for 1.5 s, then gone), dumped by ReelDumpTest into data/dotcount.json (--seed=<n>). The guesses are the reel's: the numbers a hand typed on the pad (GUESSES),
  // the points come from the app's formula (100 * max(0, 1 - relative error / 40 percent)).
  const runs = JSON.parse(fs.readFileSync(path.join(here, 'data', 'dotcount.json'), 'utf8')), seed = Number(flag('seed', 4)), level = Number(flag('level', 2)), run = runs.find((r) => r.seed === seed && r.level === level);
  if (!run) throw new Error(`no run with level ${level} seed ${seed} in data/dotcount.json`);
  const GUESSES = [34, 31, 34, 22, 36];
  if (run.questions.length !== 5) throw new Error('update the hooks: not 5 pictures');
  run.questions.forEach((q, i) => { if (q.dots.length !== q.count) throw new Error('picture ' + i + ' has ' + q.dots.length + ' dots, not ' + q.count); });
  const short = cut === 'short', n = short ? 3 : 5, k = short ? 0.85 : 1, showLen = run.showMs / 1000;
  const qs = run.questions.slice(0, n).map((q, i) => ({ count: q.count, dots: q.dots, guess: GUESSES[i] }));
  const pts = (q) => Math.round(100 * Math.max(0, 1 - Math.abs(q.guess - q.count) * 100 / q.count / run.forgive)), total = qs.reduce((s, q) => s + pts(q), 0);
  console.log(`dotcount: level ${level} seed ${seed}: counts ${run.questions.map((q) => q.count).join(' ')}; every picture has as many dots as its count ✓; guesses ${qs.map((q) => q.guess).join(' ')}; points ${qs.map(pts).join(' ')} = ${total} of ${n * 100}`);
  let hookEnd = short ? 2.2 : 3.0, resultLen = short ? 2.6 : 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Count the dots. One and a half seconds.', 2: 'Wait, how many were there?', 3: 'Count. Then see the real number.' };
  // one round, relative to its own start (the tap on Start / Next picture): the dots for showLen, a pause, the digits one after the other, OK, the answer
  const gap = 0.5 * k, key = 0.4 * k, beforeOk = 0.55 * k, answer = 1.7 * k;
  const rel = []; { let t = 0; for (let i = 0; i < n; i++) { const tHide = t + showLen, tDigits = String(qs[i].guess).split('').map((_, j) => tHide + gap + j * key), tOk = tDigits[tDigits.length - 1] + beforeOk; rel.push({ tStart: t, tHide, tDigits, tOk }); t = tOk + answer; } }
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: "I bet you can't beat my score.", end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    vd.result = slowVoiceLine(path.join(out, 'result.wav'), 0.82);
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + 0.5, R = rel.map((r) => ({ tStart: t0 + r.tStart, tHide: t0 + r.tHide, tDigits: r.tDigits.map((x) => t0 + x), tOk: t0 + r.tOk }));
  const win = R[n - 1].tOk + 0.9, endStart = win + resultLen, total2 = endStart + endLen;
  const hooks = {
    1: 'Count the <span class="y">dots</span>.<br>1.5 seconds.',
    2: 'Wait, how many<br>were <span class="y">there</span>?',
    3: 'Count. Then see<br>the <span class="y">real number</span>.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: R[0].tOk, html: 'They <span class="y">vanish</span><br>in 1.5 seconds.' },
      { from: R[0].tOk, to: win, html: `${run.forgive}% off or more<br>scores <span class="r">nothing</span>.` },
      { from: win + 0.1, to: endStart, html: short ? `<span class="g">${total} points.</span> ${n} pictures down.<br>Can you beat ${n * 100}?` : `<span class="g">${total} points.</span> Out of ${n * 100}.<br>Beat my score.` },
    ],
    timer: null,
    data: { partial: short, total: 5, forgive: run.forgive, rounds: qs.map((q, i) => ({ count: q.count, dots: q.dots, guess: q.guess, tStart: R[i].tStart - PHONE_IN, tHide: R[i].tHide - PHONE_IN, tDigits: R[i].tDigits.map((x) => x - PHONE_IN), tOk: R[i].tOk - PHONE_IN })), win: win - PHONE_IN, streakBefore: 4 },
  };
  if (TR) { const t = TR_CAPS.dotcount; timeline.caps[0].html = t.hooks[hook - 1]; timeline.caps[1].html = t.rest[0]; timeline.caps[2].html = t.rest[1]; timeline.caps[3].html = short ? `<span class="g">${total} puan.</span> ${n} resim tamam.<br>${n * 100} puanı geçebilir misin?` : `<span class="g">${total} puan.</span> ${n * 100} üzerinden.<br>Puanımı geç.`; timeline.lang = lang; }
  // ---- sound: a soft tick for every key, a note at OK (brighter for a good guess), the win is a party popper and a chord ----
  const ev = [], used = new Set();
  qs.forEach((q, i) => { const m0 = note((i * 2) % 10, 52), m1 = note((i * 2 + 4) % 10, 64); used.add(m0); used.add(m1); ev.push({ s: 'n' + m0, at: R[i].tOk, vol: 0.26 }, { s: 'n' + m1, at: R[i].tOk + 0.12, vol: pts(q) >= 70 ? 0.2 : 0.1 }); R[i].tDigits.forEach((d, j) => { const m = note((j + 3) % 10, 64); used.add(m); ev.push({ s: 'n' + m, at: d, vol: 0.1 }); }); });
  if (!short) ev.push({ s: 'confetti', at: win + 0.05, vol: 0.5 }, { s: 'chord', at: win + 0.07, vol: 0.3 });
  ev.push({ s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, R[0].tStart + 0.8, R[0].tHide + 0.3, R[0].tDigits[1] + 0.1, R[0].tOk + 0.6, R[1].tStart + 0.8, R[2].tOk + 0.6, R[n - 1].tOk + 0.6, win + 0.05, win + 1.2, endStart + 1.2];
}

if (kind === 'cubefold') {
  // The run: the app's EASY level (3 cubes to choose from, 6 questions), made with the app's algorithm (a net of six squares that folds to a cube, one real corner of that cube, a view with the faces turned the wrong way, a view with two opposite faces).
  // Checked here: every net folds to a cube, exactly one option is a real corner of it and it is the right one, every option shows three different symbols, and every pick of the reel is the right one (the run is won).
  const qs = cubeRun(CUBE_SEED), n = qs.length;
  if (n !== CUBE_ROUNDS) throw new Error('not 6 questions');
  qs.forEach((q, i) => {
    if (!cubeFold(q.net.map((c) => [c.row, c.column]))) throw new Error('q' + i + ': the net does not fold');
    if (new Set(q.net.map((c) => c.symbol)).size !== 6) throw new Error('q' + i + ': symbols repeat');
    const real = q.options.map((v) => cubeIsCorner(q, v)); if (real.filter(Boolean).length !== 1 || !real[q.correct]) throw new Error('q' + i + ': not exactly one real corner');
    if (q.options.some((v) => new Set(v).size !== 3)) throw new Error('q' + i + ': a view repeats a symbol');
  });
  console.log(`cubefold: ${n} questions of the easy level, ${CUBE_OPTIONS} cubes each, every net folds, exactly one real corner per question, the right one is picked every time ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1, REV = 1.8;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Which cube does this fold into?', 2: 'Fold it in your head.', 3: 'Spatial thinkers. This one is yours.' };
  const lookFirst = 1.6, think = (i) => (i === 0 ? 2.2 : i < 3 ? 1.7 : 1.4) * k;
  const rel = []; { let t = 0; qs.forEach((_, i) => { t += think(i); rel.push(t); t += REV; }); }
  const secs = Math.round(rel[n - 1] + 1.0), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `${numWords(n)} questions in ${numWords(secs)} seconds. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, picks = rel.map((r) => t0 + r);
  const lastT = picks[n - 1], win = lastT + REV, endStart = win + resultLen, total2 = endStart + endLen;
  const hooks = {
    1: 'Which cube does<br>this <span class="y">fold</span> into?',
    2: '<span class="y">Fold</span> it<br>in your head.',
    3: '<span class="y">Spatial</span> thinkers.<br>This one is yours.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: picks[0] - 0.1, html: 'Unfold it. <span class="y">Rotate</span> it.<br>Match it.' },
      { from: picks[0] - 0.1, to: win, html: 'Six questions.<br>One wrong pick <span class="o">ends it</span>.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${timeText}.</span> Six questions.<br>Beat my time.` },
    ],
    timer: null,
    data: { questions: qs.map((q) => ({ net: q.net, options: q.options, correct: q.correct })), picks: picks.map((p) => p - PHONE_IN), timeText, streakBefore: 4 },
  };
  // ---- sound: a soft note for every right pick (a slow rising run), the win is a party popper and a chord ----
  const ev = [], used = new Set();
  picks.forEach((p, i) => { const m = note(i % 10, 52); used.add(m); ev.push({ s: 'n' + m, at: p, vol: i === 0 ? 0.26 : 0.2 }); });
  ev.push({ s: 'confetti', at: win + 0.05, vol: 0.5 }, { s: 'chord', at: win + 0.07, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.3, picks[0] - 0.3, picks[0] + 0.5, picks[1] - 0.4, picks[2] + 0.5, picks[3] - 0.4, picks[n - 1] + 0.5, win + 0.05, win + 1.2, endStart + 1.2];
}

if (kind === 'axissum') {
  // The board: the app's HARD level (6 x 6, numbers 1 to 9, 42% erased), made with the app's algorithm (random numbers, a random choice of the ones to erase, the sums from the rest, kept only when the search finds exactly one way).
  // Checked here: exactly one way to erase (by the app's search), the player erases the numbers in the order a single row or column makes them certain (every step is certain from one line), and the board is solved only on the last tap.
  const p = axisGenerate(AXIS_SEED), n = p.n, { order, lineCertain } = axisOrder(p), N = order.length;
  if (axisSolutions(n, p.digits, p.rows, p.cols, 2).length !== 1) throw new Error('not one solution');
  if (N !== 15 || N !== p.keep.filter((k) => !k).length) throw new Error('update the board: not 15 erased');
  { const er = new Set(); order.forEach((c, i) => { er.add(c); if (i < N - 1 && axisSolved(p, er)) throw new Error('solved too early'); }); if (!axisSolved(p, er)) throw new Error('not solved at the end'); }
  console.log(`axissum: ${n} x ${n}, ${N} numbers erased, one solution, ${lineCertain} of ${n * n} cells certain from a single row or column, solved only on the last tap ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Row and column sums are the only clue.', 2: 'Solve it from sums alone.', 3: 'Love numbers?' };
  const lookFirst = 2.2, gapAt = (i) => (i === 0 ? 1.6 : i < 4 ? 1.2 : 0.85) * k;
  const rel = []; { let t = 0; order.forEach((c, i) => { rel.push({ cell: c, t }); t += gapAt(i); }); }
  const secs = Math.round(rel[N - 1].t + 0.35 + 1.0), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `Solved in ${numWords(secs)} seconds. ${numWords(N)} taps. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, taps = rel.map((x) => ({ cell: x.cell, t: t0 + x.t }));
  const lastT = taps[N - 1].t, win = lastT + 0.35, endStart = win + resultLen, total2 = endStart + endLen;
  const hooks = {
    1: 'Row and column<br><span class="y">sums</span> are the only clue.',
    2: 'Solve it from<br><span class="y">sums</span> alone.',
    3: 'Love <span class="y">numbers</span>?',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: taps[1].t - 0.1, html: 'Erase numbers until<br>every <span class="y">sum</span> is right.' },
      { from: taps[1].t - 0.1, to: win, html: 'Start with the most<br><span class="g">certain</span> cell.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${timeText}.</span> ${N} taps.<br>Beat my time.` },
    ],
    timer: null,
    data: { n, digits: p.digits, rows: p.rows, cols: p.cols, erasedGoal: N, taps: taps.map((x) => ({ cell: x.cell, t: x.t - PHONE_IN })), timeText, streakBefore: 4 },
  };
  // ---- sound: a soft note for every erased number (a slow rising run), the win is a party popper and a chord ----
  const ev = [], used = new Set();
  taps.forEach((x, i) => { const m = note(i % 10, 52); used.add(m); ev.push({ s: 'n' + m, at: x.t, vol: i === 0 ? 0.26 : 0.18 }); });
  ev.push({ s: 'confetti', at: lastT + 0.1, vol: 0.5 }, { s: 'chord', at: lastT + 0.12, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.4, taps[0].t + 0.4, taps[2].t + 0.4, taps[6].t + 0.4, taps[10].t + 0.4, taps[N - 2].t + 0.4, lastT + 0.1, win + 0.05, win + 1.2, endStart + 1.2];
}

if (kind === 'lights') {
  // The board: the app's MEDIUM level (5 x 5, made with 7 taps from a dark board, at least 4 lights on), made with the app's algorithm. The fewest taps that put every light out is worked out from the board itself (light chasing: all the ways to tap
  // the first row, every other row is forced): a 5 x 5 board has four solutions and the shortest has 7 taps. The reel taps that shortest solution, an inner cell first (a tap there switches five lights).
  // Checked here: the taps replayed with the app's rule leave no light on only at the end (never before), and 7 is the fewest taps.
  const n = LIGHTS_SIZE, sc = lightsScramble(LIGHTS_SEED), best = lightsShortest(sc.board, n), sols = lightsAll(sc.board, n);
  if (best.length !== 7 || Math.min(...sols.map((s) => s.length)) !== 7) throw new Error('update the hook: the shortest solution is not 7 taps');
  const inner = (c) => { const r = Math.floor(c / n), k = c % n; return r > 0 && r < n - 1 && k > 0 && k < n - 1; };
  const order = [...best.filter(inner), ...best.filter((c) => !inner(c))];
  if (!inner(order[0])) throw new Error('no inner cell to start with');
  { const b = sc.board.slice(); order.forEach((c, i) => { lightsPress(b, n, c); if (i < order.length - 1 && !b.some(Boolean)) throw new Error('dark too early'); }); if (b.some(Boolean)) throw new Error('lights left on at the end'); }
  console.log(`lights: ${n} x ${n}, ${sc.board.filter(Boolean).length} lights on, ${sols.length} solutions (${sols.map((s) => s.length).join('/')} taps), the shortest has 7 taps, no light left on at the end and none out before ✓`);

  const short = cut === 'short', k = short ? 0.85 : 1;
  let hookEnd = short ? 2.2 : 3.0, resultLen = 3.2, endLen = short ? 2.6 : 3.0, vd = null;
  const says = { 1: 'Turn all of them off.', 2: 'Can you do it in seven taps?', 3: 'One tap changes five.' };
  const lookFirst = 2.4, gapAt = (i) => (i === 0 ? 2.2 : i < 3 ? 1.5 : 1.2) * k;
  const rel = []; { let t = 0; order.forEach((c, i) => { rel.push({ cell: c, t }); t += gapAt(i); }); }
  const N = order.length, secs = Math.round(rel[N - 1].t + 1.5 + 1.0), timeText = mmss(secs);
  if (soundMode === 'S2') {
    const say = { hook: says[hook], result: `Seven moves in ${numWords(secs)} seconds. Beat my time.`, end: 'BrainScroll. Brain games of every kind. One feed.' };
    vd = await synthVoiceEleven(out, Object.entries(say).map(([id, text]) => ({ id, text })));
    hookEnd = Math.max(hookEnd, 0.35 + vd.hook + 0.25);
    resultLen = Math.max(resultLen, 0.25 + vd.result + 0.6);
    endLen = Math.max(endLen, 0.35 + vd.end + 0.8);
  }
  const t0 = hookEnd + lookFirst, taps = rel.map((x) => ({ cell: x.cell, t: t0 + x.t }));
  const lastT = taps[N - 1].t, win = lastT + 0.25, endStart = win + resultLen, total2 = endStart + endLen;
  const hooks = {
    1: 'Turn <span class="y">ALL</span> of<br>them off.',
    2: 'Can you do it<br>in <span class="y">7 taps</span>?',
    3: 'One tap changes<br><span class="y">five</span>.',
  };
  timeline = {
    kind, fps: FPS,
    t: { phoneIn: PHONE_IN, endStart, total: total2 },
    caps: [
      { from: 0.3, to: hookEnd, html: hooks[hook] },
      { from: hookEnd, to: taps[1].t - 0.1, html: 'A tap flips its<br><span class="y">neighbors</span> too.' },
      { from: taps[1].t - 0.1, to: win, html: '<span class="g">Seven</span> taps is the shortest.' },
      { from: win + 0.1, to: endStart, html: `<span class="g">${timeText}.</span> Seven moves.<br>Beat my time.` },
    ],
    timer: null,
    data: { n, start: sc.board, par: LIGHTS_TAPS, taps: taps.map((x) => ({ cell: x.cell, t: x.t - PHONE_IN })), timeText, streakBefore: 4 },
  };
  // ---- sound: a soft note for every tap (a slow rising run), the win is a party popper and a chord ----
  const ev = [], used = new Set();
  taps.forEach((x, i) => { const m = note(i % 10, 52); used.add(m); ev.push({ s: 'n' + m, at: x.t, vol: i === 0 ? 0.26 : 0.2 }); });
  ev.push({ s: 'confetti', at: lastT + 0.1, vol: 0.5 }, { s: 'chord', at: lastT + 0.12, vol: 0.3 }, { s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (vd) ev.push({ file: path.join(out, 'hook.wav'), at: 0.35, vol: 1 }, { file: path.join(out, 'result.wav'), at: win + 0.25, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = [
    { name: 'chord', kind: 'chord', midi: 72, dur: 1.8, vol: 0.5 }, { name: 'confetti', kind: 'confetti', midi: 67, dur: 1.7, vol: 0.5 }, { name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 },
    ...[...used].map((m) => ({ name: 'n' + m, kind: 'pluck', midi: m, dur: 0.5, vol: 0.5 })),
  ];
  music = soundMode === 'S1' ? { name: 'music', seconds: total2, bpm: 92, root: 57, mode: 'major', seed: 11, vol: 0.5 } : null;
  events = ev;
  stills = [0.8, hookEnd - 0.2, t0 - 0.4, taps[0].t + 0.1, taps[0].t + 0.5, taps[2].t + 0.5, taps[4].t + 0.5, taps[N - 2].t + 0.6, lastT + 0.1, win + 0.05, win + 1.2, endStart + 1.2];
}

if (kind === 'promo') {
  // The app's own ad: a hook (4 variants), then the app's real feed swiped through (clips of the real game scenes of the reels, each a few seconds), then "Search BrainScroll on the App Store".
  // Hook 4 is the old promo: "tired of downloading countless apps" + a wall of generic apps (not any real app), then "What if they all lived in one feed?".
  // Every clip is a slice of a game's own reel (same scene code, same board) and the sound of the clip is the sound of that slice of the reel. Only true things are said: the feed really has 47 games (plus the daily puzzle) and the app has no ads.
  const CLIPS = [
    { kind: 'word', from: 3.05, len: 2.8 }, { kind: 'colorflow', from: 5.7, len: 2.6 }, { kind: 'lasers', from: 4.5, len: 2.4 }, { kind: 'blockout', from: 4.5, len: 2.4 },
    { kind: 'mines', from: 4.0, len: 2.4 }, { kind: 'nonogram', from: 11.4, len: 2.4 }, { kind: 'untangle', from: 3.2, len: 2.4 }, { kind: 'lights', from: 6.9, len: 2.4 },
  ];
  const short = cut === 'short', K = short ? 0.85 : 1, nClip = short ? 6 : 8;
  const clips = CLIPS.slice(0, nClip).map((c) => {
    const dirv = TR && c.kind === 'word' ? 'h1-long-tr' : 'h1-long';   // the Turkish promo shows the Turkish word board
    const tlp = path.join(here, 'out', c.kind, dirv, 'timeline.json'), wav = path.join(here, 'out', c.kind, dirv, 'audio.wav');
    if (!fs.existsSync(tlp) || !fs.existsSync(wav)) throw new Error('render the reel of ' + c.kind + ' first (out/' + c.kind + '/h1-long)');
    return { kind: c.kind, data: { ...JSON.parse(fs.readFileSync(tlp, 'utf8')).data, streakBefore: 4 }, from: c.from, len: +(c.len * K).toFixed(2), wav };
  });
  const say = { 1: "Do you like puzzles? Then why haven't you downloaded this?", 2: 'Tired of ads in the middle of a simple puzzle?', 3: 'Forty-seven puzzle games. One feed. Swipe.', 4: 'Are you tired of downloading countless apps for various brain games?' };
  const lines = [{ id: 'hook', text: say[hook] }, { id: 'end', text: 'BrainScroll. Search it on the App Store and Google Play.' }];
  if (hook === 4) lines.push({ id: 'pivot', text: 'What if they all lived in one feed?' });
  if (hook === 2) lines.push({ id: 'noads', text: 'No ads. Not one.' });
  let vd = { hook: hook === 4 ? 3.4 : 2.6, end: 2.0, pivot: 2.0, noads: 1.4 };
  if (soundMode === 'S2') vd = await synthVoiceEleven(out, lines);
  const hookAt = 0.3;
  let phoneStart, hookEnd = 0, pivotStart = null, pivotEnd = null, pivotVoice = null;
  if (hook === 4) {
    pivotStart = Math.max(hookAt + vd.hook + 0.5, short ? 3.8 : 4.4); pivotVoice = pivotStart + 0.3; pivotEnd = pivotVoice + vd.pivot + 0.35; phoneStart = pivotEnd;
  } else { hookEnd = Math.max(short ? 2.4 : 2.8, 0.35 + vd.hook + 0.25); phoneStart = 0.25; }          // hooks 1 to 3: the feed is already on screen under the hook
  const starts = []; { let a = 0; clips.forEach((c) => { starts.push(a); a += c.len; }); }
  const feedLen = clips.reduce((s, c) => s + c.len, 0), endStart = phoneStart + feedLen + 0.1, total = endStart + Math.max(2.8, 0.35 + vd.end + 0.8);
  const hooks = {
    1: 'Do you like <span class="y">puzzles</span>?<br>Why not download <span class="y">this</span>?',
    2: 'Tired of <span class="y">ads</span><br>in a simple puzzle?',
    3: '<span class="y">47</span> puzzle games.<br>One feed. <span class="y">Swipe.</span>',
    4: 'Tired of downloading<br><span class="y">countless apps</span>?',
  };
  const caps = [{ from: hookAt, to: hook === 4 ? pivotStart : hookEnd, html: hooks[hook] }];
  const mFrom = hook === 4 ? phoneStart : hookEnd;
  if (hook === 4) caps.push({ from: pivotStart + 0.3, to: pivotEnd, html: 'What if they all lived in<br><span class="g">one feed</span>?' });
  if (hook === 2) caps.push({ from: mFrom + 0.2, to: endStart, html: 'No <span class="y">ads</span>.<br><span class="y">Not one.</span>' });
  else caps.push({ from: mFrom, to: endStart, html: 'Swipe. A new <span class="y">puzzle</span><br>every time.' });
  timeline = {
    kind, fps: FPS, endText: TR ? "App Store'da BrainScroll'u ara" : 'Search BrainScroll on the App Store', endText2: TR ? "Google Play'de de ara" : 'and on Google Play',
    t: { phoneIn: phoneStart, endStart, total, pivotStart, pivotEnd },
    caps, timer: null,
    data: { wall: hook === 4, clips: clips.map((c) => ({ kind: c.kind, data: c.data, from: c.from, len: c.len })), streakBefore: 4 },
  };
  // ---- sound: the sound of each slice of its reel (cut from that reel's own mix), the voice, one soft chime at the end card ----
  const ev = [];
  clips.forEach((c, i) => {
    const seg = path.join(out, `clip_${i}.wav`), ss = c.from + 0.25;                       // the reel's video time = its scene time + 0.25
    const r = spawnSync('ffmpeg', ['-y', '-v', 'error', '-ss', ss.toFixed(3), '-t', c.len.toFixed(3), '-i', c.wav, '-af', `afade=t=in:d=0.01,afade=t=out:st=${(c.len - 0.1).toFixed(3)}:d=0.1`, seg], { encoding: 'utf8' });
    if (r.status !== 0) throw new Error('cut failed: ' + r.stderr);
    ev.push({ file: seg, at: phoneStart + starts[i], vol: 0.8 });
  });
  ev.push({ s: 'endchime', at: endStart + 0.05, vol: 0.28 });
  if (soundMode === 'S2') {
    ev.push({ file: path.join(out, 'hook.wav'), at: hookAt + 0.05, vol: 1 }, { file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
    if (hook === 4) ev.push({ file: path.join(out, 'pivot.wav'), at: pivotVoice, vol: 1 });
    if (hook === 2) ev.push({ file: path.join(out, 'noads.wav'), at: mFrom + 0.3, vol: 1 });
  }
  sounds = [{ name: 'endchime', kind: 'chime', midi: 84, dur: 1.2, vol: 0.4 }];
  music = null; events = ev;
  stills = [0.8, phoneStart - 0.3, phoneStart + 0.8, ...starts.map((s, i) => phoneStart + s + clips[i].len * 0.6), endStart + 1.2];
}

if (kind === 'promo2') {
  // Promo 2 (2026-12-17): seven games, each starting with its last step or two left; the real game scene finishes, the next game swipes in. Rhythm: out/promo-beat/a_pluck-pop.wav (promo-beat.py:
  // intro 1.25 s, seven bars of 2.5 s, end card at 18.75 s). Each clip is a slice [from, from+len] of the game's own reel (same scene code and board; the sound is that reel's own sfx, it has no music).
  // Slices are in scene time (video time - 0.25). The first clip is 1 s longer (the intro bar), so it starts earlier.
  const GAMES = [
    { kind: 'topics', from: 15.7, len: 3.5, en: 'Find the <span class="y">link</span>.', tr: 'Ortak <span class="y">konuyu</span> bul.', say: 'Find the link.' },
    { kind: 'lasers', from: 8.3, len: 2.5, en: 'Bend the <span class="y">light</span>.', tr: 'Işığı <span class="y">yönlendir</span>.', say: 'Bend the light.' },
    { kind: 'letterswap', from: 13.3, len: 2.5, en: 'Swap it <span class="y">right</span>.', tr: 'Harfleri <span class="y">yerine</span> koy.', say: 'Swap it right.' },
    { kind: 'anglesense', from: 27.8, len: 2.5, en: 'Trust your <span class="y">eye</span>.', tr: 'Gözüne <span class="y">güven</span>.', say: 'Trust your eye.' },
    { kind: 'exitpath', from: 23.9, len: 2.5, en: 'Follow the <span class="y">bounce</span>.', tr: 'Topu <span class="y">takip et</span>.', say: 'Follow the bounce.' },
    { kind: process.argv.includes('--blockout') ? 'blockout' : 'nonogram', from: process.argv.includes('--blockout') ? 13.1 : 13.6, len: 2.5, en: process.argv.includes('--blockout') ? 'Slide your way <span class="y">out</span>.' : 'Paint by <span class="y">numbers</span>.', tr: process.argv.includes('--blockout') ? 'Yolu <span class="y">aç</span>.' : 'Sayılarla <span class="y">boya</span>.', say: process.argv.includes('--blockout') ? 'Slide your way out.' : 'Paint by numbers.' },
    { kind: 'findcountry', from: 15.5, len: 2.5, en: 'Know your <span class="g">world</span>.', tr: 'Dünyayı <span class="g">tanı</span>.', say: 'Know your world.' },
  ];
  const clips = GAMES.map((c) => {
    const dirv = TR ? 'h1-long-tr' : 'h1-long';
    const tlp = path.join(here, 'out', c.kind, dirv, 'timeline.json'), wav = path.join(here, 'out', c.kind, dirv, 'audio.wav');
    if (!fs.existsSync(tlp) || !fs.existsSync(wav)) throw new Error('render the reel of ' + c.kind + ' first (out/' + c.kind + '/' + dirv + ')');
    return { ...c, data: { ...JSON.parse(fs.readFileSync(tlp, 'utf8')).data, streakBefore: 4 }, wav };
  });
  const INTRO = 1.25, BAR = 2.5, phoneStart = 0.25;
  const starts = []; { let a = 0; clips.forEach((c) => { starts.push(a); a += c.len; }); }
  const endStart = phoneStart + starts[starts.length - 1] + clips[clips.length - 1].len;      // 18.75 s
  const lines = clips.map((c, i) => ({ id: 'say' + i, text: c.say })).concat([{ id: 'end', text: 'BrainScroll. Search it on the App Store and Google Play.' }]);
  let vd = {};
  if (soundMode === 'S2' && !TR) vd = await synthVoiceEleven(out, lines);
  const total = endStart + 4.4;
  const caps = [{ from: 0.2, to: INTRO + 0.15, html: TR ? '<span class="y">47</span> zeka oyunu.<br>Tek akış.' : '<span class="y">47</span> puzzle games.<br>One feed.' }];
  clips.forEach((c, i) => { const t0 = phoneStart + starts[i] + (i === 0 ? 1.0 : 0); caps.push({ from: i === 0 ? INTRO + 0.15 : t0 + 0.3, to: t0 + BAR - 0.3, html: TR ? c.tr : c.en }); });
  timeline = {
    kind, fps: FPS, endText: TR ? "App Store'da BrainScroll'u ara" : 'Search BrainScroll on the App Store', endText2: TR ? "Google Play'de de ara" : 'and on Google Play',
    t: { phoneIn: phoneStart, endStart, total, pivotStart: null, pivotEnd: null },
    caps, timer: null,
    data: { wall: false, clips: clips.map((c) => ({ kind: c.kind, data: c.data, from: c.from, len: c.len })), streakBefore: 4 },
  };
  if (TR) timeline.lang = lang;
  const ev = [];
  clips.forEach((c, i) => {
    const seg = path.join(out, `clip_${i}.wav`), ss = c.from + 0.25;
    const r = spawnSync('ffmpeg', ['-y', '-v', 'error', '-ss', ss.toFixed(3), '-t', c.len.toFixed(3), '-i', c.wav, '-af', `afade=t=in:d=0.01,afade=t=out:st=${(c.len - 0.1).toFixed(3)}:d=0.1`, seg], { encoding: 'utf8' });
    if (r.status !== 0) throw new Error('cut failed: ' + r.stderr);
    ev.push({ file: seg, at: phoneStart + starts[i], vol: soundMode === 'S2' ? 0.3 : 0.4 });
    if (vd['say' + i]) ev.push({ file: path.join(out, `say${i}.wav`), at: phoneStart + starts[i] + (i === 0 ? 1.0 : 0) + 0.3, vol: 1 });
  });
  ev.push({ file: path.join(here, 'out', 'promo-beat', 'a_pluck-pop.wav'), at: 0, vol: soundMode === 'S2' ? 0.1 : 0.14 });
  if (vd.end) ev.push({ file: path.join(out, 'end.wav'), at: endStart + 0.35, vol: 1 });
  sounds = []; music = null; events = ev.map((e) => ({ ...e, exact: true }));
  stills = [0.8, ...clips.flatMap((c, i) => [phoneStart + starts[i] + 0.3, phoneStart + starts[i] + c.len * 0.55, phoneStart + starts[i] + c.len - 0.15]), endStart + 1.2];
}

// ---- common: synth, mix, render ----------------------------------------------------------------------------------------
if (clean) timeline.caps = [];
if (process.argv.includes('--cover')) timeline.nocard = true;
if (process.env.REELS_DUMP) { const d = path.join(here, 'out', 'caps-dump'); fs.mkdirSync(d, { recursive: true }); fs.writeFileSync(path.join(d, `${kind}-h${hook}-${cut}.json`), JSON.stringify(timeline.caps.map((c) => c.html))); process.exit(0); }
if (TR && !timeline.lang && TR_CAPS[kind]) { timeline.caps = trCaps(kind, hook, timeline.caps); timeline.lang = lang; }   // tr-caps.mjs: captions in the table, app screen from the app's own Turkish strings
if (TR && !timeline.lang && kind === 'arrows' && clean) timeline.lang = lang;   // Arrow Escape: Turkish screen and end card for the Gary reel (no captions)
if (TR && !timeline.lang) throw new Error(`no Turkish branch for ${kind} yet`);
console.log(`timeline: total ${timeline.t.total.toFixed(2)} s, end card ${timeline.t.endStart.toFixed(2)} s`);
fs.writeFileSync(path.join(out, 'timeline.json'), JSON.stringify(timeline, null, 1));
const files = synth(out, music ? { sounds, music } : { sounds });
// A sound effect belongs to the FIRST FRAME that shows its effect (the video only changes on frames: an effect that falls between two frames shows up on the next one) and it plays a little AFTER it:
// people notice a sound that comes before the picture much sooner than one that comes after it. So every effect is moved to its frame and then AUDIO_LAG later (voice lines are not tied to a picture).
const AUDIO_LAG = 0.06, onFrame = (t) => Math.ceil(t * FPS - 1e-6) / FPS + AUDIO_LAG;
const mix = events.map((e) => (e.file ? e : { file: files[e.s], at: e.exact ? e.at : onFrame(e.at), vol: e.vol }));
fs.writeFileSync(path.join(out, 'sound-times.json'), JSON.stringify(mix.filter((e) => !path.basename(e.file).match(/^(hook|result|end)\.wav$/)).map((e) => ({ at: +e.at.toFixed(3), sound: path.basename(e.file) })), null, 0));
mix.forEach((e) => { if (!e.file) throw new Error('missing sound'); });
if (files.music) mix.push({ file: files.music, at: 0, vol: 0.55 });
mixAudio(out, mix, timeline.t.total);
if (process.argv.includes('--audio-only')) {
  // only the sound changed: put the new audio under the video that is already rendered (the picture is not drawn again)
  const mp4 = path.join(out, mp4Name), tmp = path.join(out, 'remux.mp4');
  if (!fs.existsSync(mp4)) throw new Error('no video to put the sound under: ' + mp4);
  const r = spawnSync('ffmpeg', ['-y', '-v', 'error', '-i', mp4, '-i', path.join(out, 'audio.wav'), '-map', '0:v', '-map', '1:a', '-c:v', 'copy', '-c:a', 'aac', '-b:a', '192k', '-movflags', '+faststart', '-shortest', tmp], { encoding: 'utf8' });
  if (r.status !== 0) throw new Error('remux failed: ' + r.stderr);
  fs.renameSync(tmp, mp4);
  console.log('new sound under', mp4);
} else await renderVideo({ out, pageFile: 'play.html', init: ['initPlay', timeline, mascotSvg()], total: timeline.t.total, mp4: path.join(out, mp4Name), stills: stillsOnly ? stills : null });
