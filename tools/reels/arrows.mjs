// Arrow Escape: the app's rules (ArrowsRules.kt, ArrowsGame.kt) and generator (ArrowsGenerator.kt, the Hard level) in JS, to pick a real hard board for the reel.
// An arrow is a winding path of cells from the tail to the head; the head points the way the last step went. A tap sends it out along its own path and straight on
// if nothing is in front of its head (to the edge); otherwise it is a mistake. Hard: 6 x 6, 8..10 arrows, 3..6 cells long, 1..3 arrows can leave at the start.
//   node arrows.mjs search [from] [to]    hard boards with the order that clears them
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 20;                   // 8 arrows, exactly ONE can leave at the start (the hook says so); clear order 7 3 6 5 4 2 1 0
export const UP = 0, RIGHT = 1, DOWN = 2, LEFT = 3;
export const dRow = [-1, 0, 1, 0], dCol = [0, 1, 0, -1];
const HARD = { size: 6, minArrows: 8, maxArrows: 10, minLength: 3, maxLength: 6, minFree: 1, maxFree: 3 };
const stepDir = (n, a, b) => { const dr = Math.floor(b / n) - Math.floor(a / n), dc = (b % n) - (a % n); for (let d = 0; d < 4; d++) if (dRow[d] === dr && dCol[d] === dc) return d; return -1; };

/** The first cell in front of the head of arrow i that holds a part of an arrow still on the board (its own body too), or -1. */
export function blockingCell(p, alive, i) {
  const a = p.arrows[i], n = p.size; let r = Math.floor(a.cells[a.cells.length - 1] / n) + dRow[a.dir], c = (a.cells[a.cells.length - 1] % n) + dCol[a.dir];
  while (r >= 0 && r < n && c >= 0 && c < n) { const o = p.owner[r * n + c]; if (o >= 0 && alive[o]) return r * n + c; r += dRow[a.dir]; c += dCol[a.dir]; }
  return -1;
}
export const free = (p, alive) => alive.map((_, i) => i).filter((i) => alive[i] && blockingCell(p, alive, i) < 0);
export function clearOrder(p) {
  const alive = p.arrows.map(() => true), order = [];
  for (;;) { const nx = free(p, alive)[0]; if (nx === undefined) break; alive[nx] = false; order.push(nx); }
  return { order, stuck: alive.map((_, i) => i).filter((i) => alive[i]) };
}
const ray = (n, a) => { const out = new Set(), h = a.cells[a.cells.length - 1]; let r = Math.floor(h / n) + dRow[a.dir], c = (h % n) + dCol[a.dir]; while (r >= 0 && r < n && c >= 0 && c < n) { out.add(r * n + c); r += dRow[a.dir]; c += dCol[a.dir]; } return out; };
const makePuzzle = (size, arrows) => { const owner = new Array(size * size).fill(-1); arrows.forEach((a, i) => a.cells.forEach((c) => { owner[c] = i; })); return { size, arrows, owner }; };
const encodedLength = (arrows) => 1 + Math.ceil((2 + 4 + arrows.reduce((s, a) => s + 6 + 3 + (a.cells.length === 1 ? 2 : 2 * (a.cells.length - 1)), 0)) / 6);

/** One more arrow: a random winding path whose head has a clear way out past the arrows already on the board, or null. */
function place(int, n, taken, shape) {
  const empty = taken.map((t, i) => (t ? -1 : i)).filter((i) => i >= 0); if (!empty.length) return null;
  const start = empty[int(empty.length)], length = shape.minLength + int(shape.maxLength - shape.minLength + 1), cells = [start];
  while (cells.length < length) {
    const last = cells[cells.length - 1], next = [];
    for (let d = 0; d < 4; d++) { const r = Math.floor(last / n) + dRow[d], c = (last % n) + dCol[d]; if (r >= 0 && r < n && c >= 0 && c < n && !taken[r * n + c] && !cells.includes(r * n + c)) next.push(r * n + c); }
    if (!next.length) break; cells.push(next[int(next.length)]);
  }
  if (cells.length < shape.minLength) return null;
  const dir = cells.length === 1 ? int(4) : stepDir(n, cells[cells.length - 2], cells[cells.length - 1]), h = cells[cells.length - 1];
  let r = Math.floor(h / n) + dRow[dir], c = (h % n) + dCol[dir];
  while (r >= 0 && r < n && c >= 0 && c < n) { const cell = r * n + c; if (taken[cell] || cells.includes(cell)) return null; r += dRow[dir]; c += dCol[dir]; }
  return { cells, dir };
}

/** The app's algorithm for the hard level (the seed only decides the board here: mulberry instead of Kotlin's Random). */
export function generate(seed, shape = HARD) {
  const rand = mulberry(seed), int = (k) => Math.floor(rand() * k), n = shape.size;
  for (let attempt = 0; attempt < 400; attempt++) {
    const taken = new Array(n * n).fill(false), arrows = [], rays = [], blocked = []; let failed = 0;
    while (arrows.length < shape.maxArrows && failed < 60) {
      let best = null, bestScore = -1;
      for (let k = 0; k < 12; k++) {
        const cand = place(int, n, taken, shape); if (!cand) continue;
        const score = 4 * rays.filter((ry, i) => !blocked[i] && cand.cells.some((c) => ry.has(c))).length + ray(n, cand).size;
        if (score > bestScore) { best = cand; bestScore = score; }
      }
      if (!best) failed++;
      else { rays.forEach((ry, i) => { if (best.cells.some((c) => ry.has(c))) blocked[i] = true; }); arrows.push(best); rays.push(ray(n, best)); blocked.push(false); best.cells.forEach((c) => { taken[c] = true; }); }
    }
    if (arrows.length < shape.minArrows) continue;
    const p = makePuzzle(n, arrows), fr = free(p, arrows.map(() => true)).length;
    if (clearOrder(p).stuck.length) continue;
    if (fr >= shape.minFree && fr <= shape.maxFree && encodedLength(arrows) <= 32) return p;
  }
  throw new Error('no board found');
}

if (process.argv[1] && process.argv[1].endsWith('arrows.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 30);
  for (let seed = from; seed <= to; seed++) {
    const p = generate(seed), fr = free(p, p.arrows.map(() => true)), { order } = clearOrder(p);
    console.log(`seed ${seed}: ${p.arrows.length} arrows, ${fr.length} free at start (${fr.join(',')}), lengths ${p.arrows.map((a) => a.cells.length).join('')}, order ${order.join(' ')}`);
  }
}
