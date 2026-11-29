// Rectangles (Shikaku): the app's rules (RectPuzzle.kt, RectGame.kt), solver (RectSolver.kt) and generator (RectGenerator.kt, the Hard level) in JS, to pick a real hard board for the reel.
// A square of 8 x 8 cells, some with a number. The player divides the board into rectangles; each holds exactly ONE number and the number is its area. The numbers add up to 64.
// The generator cuts the square into rectangles at random (none bigger than 12 cells, at least 12 of them), puts a number on a cell of each and keeps a board with exactly ONE solution.
//   node rects.mjs search [from] [to]    hard boards
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 2;                    // 15 rectangles, exactly one solution
const SHAPE = { size: 8, maxArea: 12, minPieces: 12 }, MAX_CLUES = 24;

export const cellsOf = (n, r) => { const out = []; for (let y = r.y; y < r.y + r.h; y++) for (let x = r.x; x < r.x + r.w; x++) out.push(y * n + x); return out; };

/** Every rectangle the number at `cell` could be (the right area, inside the board, holding no other number). */
export function candidates(n, numbers, cell) {
  const value = numbers[cell], col = cell % n, row = Math.floor(cell / n), out = [];
  for (let w = 1; w <= value; w++) {
    if (value % w) continue; const h = value / w; if (w > n || h > n) continue;
    for (let x = Math.max(0, col - w + 1); x <= Math.min(col, n - w); x++) for (let y = Math.max(0, row - h + 1); y <= Math.min(row, n - h); y++) {
      const r = { x, y, w, h }; if (cellsOf(n, r).filter((c) => numbers[c] > 0).length === 1) out.push(r);
    }
  }
  return out;
}
/** Up to `limit` different solutions (each: the rectangle of every number, in the order of the clue cells). */
export function solve(n, numbers, limit = 2) {
  const clues = numbers.map((v, i) => (v > 0 ? i : -1)).filter((i) => i >= 0), all = clues.map((c) => candidates(n, numbers, c));
  if (all.some((a) => !a.length)) return [];
  const chosen = new Array(clues.length).fill(null), taken = new Array(n * n).fill(false), found = [];
  const free = (r) => cellsOf(n, r).every((c) => !taken[c]);
  const search = (left) => {
    if (found.length >= limit) return;
    if (!left) { found.push(chosen.map((r) => ({ ...r }))); return; }
    let best = -1, bestOpts = [];
    for (let i = 0; i < clues.length; i++) { if (chosen[i]) continue; const opts = all[i].filter(free); if (best < 0 || opts.length < bestOpts.length) { best = i; bestOpts = opts; if (opts.length <= 1) break; } }
    for (const r of bestOpts) { const cs = cellsOf(n, r); cs.forEach((c) => { taken[c] = true; }); chosen[best] = r; search(left - 1); chosen[best] = null; cs.forEach((c) => { taken[c] = false; }); if (found.length >= limit) return; }
  };
  search(clues.length); return found;
}

/** The app's algorithm for the hard level (the seed only decides the board here: mulberry instead of Kotlin's Random). */
export function generate(seed, shape = SHAPE) {
  const rand = mulberry(seed), int = (k) => Math.floor(rand() * k), n = shape.size;
  const cut = () => {
    const out = [];
    const split = (x, y, w, h) => {
      const area = w * h;
      if (area <= shape.maxArea && (area <= 3 || int(100) < 35)) { out.push({ x, y, w, h }); return; }
      const across = w > h || (w === h && rand() < 0.5);
      if (across && w > 1) { const c = 1 + int(w - 1); split(x, y, c, h); split(x + c, y, w - c, h); }
      else if (h > 1) { const c = 1 + int(h - 1); split(x, y, w, c); split(x, y + c, w, h - c); }
      else out.push({ x, y, w, h });
    };
    split(0, 0, n, n); return out;
  };
  for (let i = 0; i < 600; i++) {
    const pieces = cut(); if (pieces.length < shape.minPieces || pieces.length > MAX_CLUES) continue;
    for (let p = 0; p < 25; p++) {
      const numbers = new Array(n * n).fill(0);
      for (const piece of pieces) { const col = piece.x + int(piece.w), row = piece.y + int(piece.h); numbers[row * n + col] = piece.w * piece.h; }
      const sols = solve(n, numbers, 2); if (sols.length === 1) return { n, numbers, solution: sols[0] };
    }
  }
  throw new Error('no board');
}

/** The order a careful player lays the rectangles in: always the number that has the fewest places left to go (a number with one place goes first). */
export function playOrder(n, numbers, solution) {
  const clues = numbers.map((v, i) => (v > 0 ? i : -1)).filter((i) => i >= 0), all = clues.map((c) => candidates(n, numbers, c)), taken = new Array(n * n).fill(false), done = new Array(clues.length).fill(false), order = [];
  for (let step = 0; step < clues.length; step++) {
    let best = -1, bestCount = Infinity;
    clues.forEach((c, i) => { if (done[i]) return; const cnt = all[i].filter((r) => cellsOf(n, r).every((x) => !taken[x])).length; if (cnt < bestCount) { best = i; bestCount = cnt; } });
    const r = solution[best]; cellsOf(n, r).forEach((x) => { taken[x] = true; }); done[best] = true; order.push({ ...r, clue: clues[best], options: bestCount });
  }
  return order;
}

if (process.argv[1] && process.argv[1].endsWith('rects.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 8);
  for (let seed = from; seed <= to; seed++) {
    const t0 = Date.now(), b = generate(seed), order = playOrder(b.n, b.numbers, b.solution);
    console.log(`seed ${seed}: ${b.solution.length} rectangles, forced first moves ${order.filter((o) => o.options === 1).length} (${Date.now() - t0} ms)`);
    for (let r = 0; r < b.n; r++) console.log('   ' + b.numbers.slice(r * b.n, r * b.n + b.n).map((v) => String(v || '.').padStart(2)).join(' '));
  }
}
