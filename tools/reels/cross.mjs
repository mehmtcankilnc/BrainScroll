// Cross Sum (Kakuro): the app's rules (CrossPuzzle.kt, CrossGame.kt), reasoning (CrossSolver.kt) and generator (CrossGenerator.kt) in JS, to pick a real board and fill it by the sums alone.
// The player taps a white cell (selected) and then a digit key 1..9; the same key again empties the cell. Won when every white cell holds a digit and every block has different digits that add up to its sum.
//   node cross.mjs search [from] [to]    boards of the medium level (5 x 5, density 0.7, at most 4 given digits, 2 wanted)
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 7, ROWS = 5, COLS = 5, DENSITY = 0.7, MAX_GIVENS = 4, WANT_GIVENS = 2, ATTEMPTS = 150;
export const ALL = 0x3FE;
export const LAST = 1, ONE_BLOCK = 0, TWO_BLOCKS = 2, CHAIN = 3;

const single = (b) => b !== 0 && (b & (b - 1)) === 0, digitOf = (b) => 31 - Math.clz32(b & -b), bitCount = (x) => { let c = 0; while (x) { c += x & 1; x >>= 1; } return c; };

/** Every block (run of white cells of length >= 2 along a row, then along a column) with its sum, or null when a white cell stands alone in a row/column. */
export function runsOf(rows, cols, white, solution) {
  const out = [];
  for (let r = 0; r < rows; r++) { let c = 0; while (c < cols) { if (!white[r * cols + c]) { c++; continue; } const s = c; while (c < cols && white[r * cols + c]) c++; if (c - s < 2) return null; const cells = []; for (let k = s; k < c; k++) cells.push(r * cols + k); out.push({ cells, sum: solution ? cells.reduce((a, x) => a + solution[x], 0) : 0, across: true, clueRow: r + 1, clueColumn: s }); } }
  for (let c = 0; c < cols; c++) { let r = 0; while (r < rows) { if (!white[r * cols + c]) { r++; continue; } const s = r; while (r < rows && white[r * cols + c]) r++; if (r - s < 2) return null; const cells = []; for (let k = s; k < r; k++) cells.push(k * cols + c); out.push({ cells, sum: solution ? cells.reduce((a, x) => a + solution[x], 0) : 0, across: false, clueRow: s, clueColumn: c + 1 }); } }
  return out;
}
/** For each cell of the run, the digits some filling of the block with different digits adding up to its sum allows there (bits), or null if none. */
export function blockPossible(run, cand) {
  const k = run.cells.length, possible = new Array(k).fill(0), masks = run.cells.map((c) => cand[c]), chosen = new Array(k).fill(0);
  const fill = (i, used, left) => {
    if (i === k) { if (left === 0) for (let j = 0; j < k; j++) possible[j] |= 1 << chosen[j]; return; }
    const remaining = k - i - 1; let bits = masks[i] & ~used;
    while (bits) {
      const d = digitOf(bits); bits &= bits - 1; const rest = left - d; if (rest < 0) break;
      if (remaining === 0) { if (rest !== 0) continue; } else if (rest < remaining * (remaining + 1) / 2 || rest > remaining * (19 - remaining) / 2) continue;
      chosen[i] = d; fill(i + 1, used | (1 << d), rest);
    }
  };
  fill(0, 0, run.sum);
  return possible.some((x) => x === 0) ? null : possible;
}
export function candidates(p, start) {
  const cand = p.white.map((w, i) => (w ? (start[i] > 0 ? 1 << start[i] : ALL) : 0));
  let changed = true;
  while (changed) { changed = false; for (const run of p.runs) { const possible = blockPossible(run, cand); if (!possible) return null; for (let i = 0; i < run.cells.length; i++) { const cell = run.cells[i], narrowed = cand[cell] & possible[i]; if (narrowed === 0) return null; if (narrowed !== cand[cell]) { cand[cell] = narrowed; changed = true; } } } }
  return cand;
}
export function solve(p) {
  const start = p.given.map((g, i) => (g ? p.solution[i] : 0)), cand = candidates(p, start); if (!cand) return null;
  const out = new Array(cand.length).fill(0); for (const c of p.whiteCells) { if (!single(cand[c])) return null; out[c] = digitOf(cand[c]); } return out;
}
/** The next digit a player can put with certainty, given the digits on the board now (the app's hint): the last cell of a block, then a cell one block decides, then one two blocks decide, then a longer chain. */
export function hint(p, values) {
  const empty = p.whiteCells.filter((c) => values[c] === 0); if (!empty.length) return null;
  const all = p.white.map((w, i) => (w ? (values[i] > 0 ? 1 << values[i] : ALL) : 0)), alone = new Map();
  for (const run of p.runs) { const pos = blockPossible(run, all); if (!pos) return null; alone.set(run, pos); }
  const bitsOf = (run, cell) => alone.get(run)[run.cells.indexOf(cell)] & all[cell], runsFor = (cell) => p.runs.filter((r) => r.cells.includes(cell));
  for (const cell of empty) for (const run of runsFor(cell)) if (run.cells.filter((c) => values[c] === 0).length === 1) return { cell, digit: digitOf(bitsOf(run, cell)), rule: LAST, evidence: run.cells.filter((c) => c !== cell) };
  let best = null, bestEmpty = Infinity;
  for (const cell of empty) for (const run of runsFor(cell)) { const bits = bitsOf(run, cell), open = run.cells.filter((c) => values[c] === 0).length; if (single(bits) && open < bestEmpty) { best = { cell, digit: digitOf(bits), rule: ONE_BLOCK, evidence: run.cells.filter((c) => c !== cell) }; bestEmpty = open; } }
  if (best) return best;
  for (const cell of empty) { const runs = runsFor(cell), bits = runs.reduce((a, r) => a & bitsOf(r, cell), ALL); if (single(bits)) return { cell, digit: digitOf(bits), rule: TWO_BLOCKS, evidence: [...new Set(runs.flatMap((r) => r.cells.filter((c) => c !== cell)))] }; }
  const cand = candidates(p, values); if (!cand) return null;
  for (const cell of empty) if (single(cand[cell])) return { cell, digit: digitOf(cand[cell]), rule: CHAIN, evidence: [...new Set(runsFor(cell).flatMap((r) => r.cells.filter((c) => c !== cell)))] };
  return null;
}
export function makePuzzle(rows, cols, white, solution, given) {
  const runs = runsOf(rows, cols, white, solution); if (!runs) throw new Error('a white cell alone');
  return { rows, cols, white, solution, given, runs, whiteCells: white.map((w, i) => (w ? i : -1)).filter((i) => i >= 0), openCells: white.map((w, i) => (w && !given[i] ? i : -1)).filter((i) => i >= 0) };
}
export function isSolved(p, values) { return p.runs.every((run) => { const d = run.cells.map((c) => values[c]); return d.every((x) => x > 0) && new Set(d).size === d.length && d.reduce((a, x) => a + x, 0) === run.sum; }); }
export function conflicts(p, values) {
  const out = new Set();
  for (const run of p.runs) { const d = run.cells.map((c) => values[c]).filter((x) => x > 0), sum = d.reduce((a, x) => a + x, 0), twice = new Set(d).size !== d.length, full = d.length === run.cells.length; if (twice || sum > run.sum || (full && sum !== run.sum)) run.cells.forEach((c) => out.add(c)); }
  return out;
}

/** The app's generator (the seed only decides the board here: mulberry instead of Kotlin's Random). */
export function generate(seed, rows = ROWS, cols = COLS, density = DENSITY, maxGivens = MAX_GIVENS, wantGivens = WANT_GIVENS, attempts = ATTEMPTS) {
  const rand = mulberry(seed), nextInt = (m) => Math.floor(rand() * m), shuffle = (a) => { for (let i = a.length - 1; i > 0; i--) { const j = Math.floor(rand() * (i + 1)); [a[i], a[j]] = [a[j], a[i]]; } return a; };
  const n = rows * cols, maxWhite = Math.floor((32 * 6 - 6 - n) / 5);
  let best = null, bestGivens = maxGivens + 1;
  for (let att = 0; att < attempts; att++) {
    // pattern
    const white = new Array(n).fill(true), wanted = Math.max(n - maxWhite, Math.floor(n * (1 - density)) + (nextInt(3) - 1)); let blacks = 0;
    for (const cell of shuffle([...Array(n).keys()])) { if (blacks >= wanted) break; white[cell] = false; if (runsOf(rows, cols, white)) blacks++; else white[cell] = true; }
    if (!(blacks >= wanted && white.filter(Boolean).length >= Math.floor(n * 6 / 10))) continue;
    const blocks = runsOf(rows, cols, white); if (!blocks) continue;
    // fill with different digits in every block
    const cells = white.map((w, i) => (w ? i : -1)).filter((i) => i >= 0), blocksOf = new Map(cells.map((c) => [c, blocks.filter((b) => b.cells.includes(c))])), digits = new Array(n).fill(0);
    let nodes = 0; const place = (i) => { if (i === cells.length) return true; if (++nodes > 20000) return false; const cell = cells[i]; for (const d of shuffle([1, 2, 3, 4, 5, 6, 7, 8, 9])) { if (blocksOf.get(cell).some((b) => b.cells.some((x) => digits[x] === d))) continue; digits[cell] = d; if (place(i + 1)) return true; digits[cell] = 0; } return false; };
    if (!place(0)) continue;
    const solution = digits.slice(), base = makePuzzle(rows, cols, white, solution, new Array(n).fill(false)), start = new Array(n).fill(0);
    for (let given = 0; given < bestGivens; given++) {
      const cand = candidates(base, start); if (!cand) break;
      const open = base.whiteCells.filter((c) => start[c] === 0 && (cand[c] & (cand[c] - 1)) !== 0);
      if (!open.length) { best = makePuzzle(rows, cols, white, solution, start.map((v) => v > 0)); bestGivens = given; if (given <= wantGivens) return best; break; }
      const fewest = Math.min(...open.map((c) => bitCount(cand[c]))), pool = open.filter((c) => bitCount(cand[c]) === fewest), pick = pool[nextInt(pool.length)];
      start[pick] = solution[pick];
    }
  }
  if (!best) throw new Error('no board');
  return best;
}
/** The way a player does it: the app's hints one after the other. Returns [{cell, digit, rule, evidence}]. */
export function playOrder(p) {
  const values = p.given.map((g, i) => (g ? p.solution[i] : 0)), steps = [];
  for (;;) { const h = hint(p, values); if (!h) break; if (h.digit !== p.solution[h.cell]) throw new Error('a hint is wrong'); values[h.cell] = h.digit; steps.push(h); }
  if (!isSolved(p, values)) throw new Error('the hints do not finish the board');
  return steps;
}

if (process.argv[1] && process.argv[1].endsWith('cross.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 8);
  for (let seed = from; seed <= to; seed++) {
    const t = Date.now(), p = generate(seed), steps = playOrder(p);
    console.log(`seed ${seed}: ${p.whiteCells.length} white, ${p.given.filter(Boolean).length} given, ${steps.length} to fill, rules ${steps.map((s) => s.rule).join('')}, sums ${p.runs.map((r) => r.sum).join(',')} (${Date.now() - t} ms)`);
  }
}
