// Sudoku: the app's generator (SudokuGenerator.kt) and its "singles" rule in JS, to pick a hard board for the reel and to play it in the order a person would.
//   node sudoku.mjs search [from] [to]    boards of the hard level (24 givens) that start with several naked singles
// The board only depends on the seed here (mulberry instead of Kotlin's Random), but the algorithm is the app's: a patterned full grid with digits, rows and
// columns shuffled, then cells taken away in a random order while the board can still be finished by naked and hidden singles alone.
export const SIZE = 9, CELLS = 81, ALL = 0x1FF, HARD_CLUES = 24;
// the reel's board: generate(REEL_SEED) has exactly 24 givens (the app's hard level) and is finished by singles
// (found with `node sudoku.mjs search`: all 57 empty cells fall to naked singles, and the first one is a cell with ONE candidate)
export const REEL_SEED = 12;

export function mulberry(a) { return () => { a |= 0; a = (a + 0x6D2B79F5) | 0; let t = Math.imul(a ^ (a >>> 15), 1 | a); t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t; return ((t ^ (t >>> 14)) >>> 0) / 4294967296; }; }
const shuffled = (arr, rand) => { const a = arr.slice(); for (let i = a.length - 1; i > 0; i--) { const j = Math.floor(rand() * (i + 1)); [a[i], a[j]] = [a[j], a[i]]; } return a; };

export const boxOf = (cell) => Math.floor(cell / 27) * 3 + Math.floor((cell % 9) / 3);
export const UNITS = (() => {
  const u = [];
  for (let r = 0; r < 9; r++) u.push([...Array(9)].map((_, c) => r * 9 + c));
  for (let c = 0; c < 9; c++) u.push([...Array(9)].map((_, r) => r * 9 + c));
  for (let b = 0; b < 9; b++) u.push([...Array(CELLS).keys()].filter((x) => boxOf(x) === b));
  return u;                                                  // 0..8 rows, 9..17 columns, 18..26 boxes (the app's order)
})();
export const PEERS = [...Array(CELLS)].map((_, c) => [...new Set(UNITS.filter((u) => u.includes(c)).flat())].filter((x) => x !== c));

function solvedGrid(rand) {
  const digits = shuffled([1, 2, 3, 4, 5, 6, 7, 8, 9], rand);
  const lines = () => shuffled([0, 1, 2], rand).flatMap((band) => shuffled([0, 1, 2], rand).map((k) => band * 3 + k));
  const rows = lines(), cols = lines(), transpose = rand() < 0.5;
  return [...Array(CELLS)].map((_, cell) => {
    const r = transpose ? cols[cell % 9] : rows[Math.floor(cell / 9)], c = transpose ? rows[Math.floor(cell / 9)] : cols[cell % 9];
    return digits[(r * 3 + Math.floor(r / 3) + c) % 9];
  });
}

/** Candidates of an empty cell as a bit mask, from the digits in its row, column and box. */
export function candidates(grid, cell) {
  let seen = 0; for (const p of PEERS[cell]) if (grid[p]) seen |= 1 << (grid[p] - 1);
  return ALL & ~seen;
}
const bits = (m) => { let n = 0; while (m) { n += m & 1; m >>= 1; } return n; };
const digitOf = (m) => 32 - Math.clz32(m);

/**
 * Plays the board by singles the way a person scans it: the first naked single (a cell with ONE candidate) in reading order, and if there is none the first
 * hidden single (a digit with one place in a row, column or box). Returns [{ cell, digit, kind }] or null if singles are not enough.
 */
export function singlesOrder(givens) {
  const g = givens.slice(), order = [];
  while (g.some((v) => !v)) {
    let step = null;
    for (let c = 0; c < CELLS && !step; c++) if (!g[c]) { const m = candidates(g, c); if (!m) return null; if (bits(m) === 1) step = { cell: c, digit: digitOf(m), kind: 'naked' }; }
    if (!step) for (const unit of UNITS) {
      for (let d = 1; d <= 9 && !step; d++) {
        if (unit.some((c) => g[c] === d)) continue;
        const where = unit.filter((c) => !g[c] && candidates(g, c) & (1 << (d - 1)));
        if (where.length === 1) step = { cell: where[0], digit: d, kind: 'hidden' };
      }
      if (step) break;
    }
    if (!step) return null;
    g[step.cell] = step.digit; order.push(step);
  }
  return order;
}

export function generate(seed, clues = HARD_CLUES) {
  const rand = mulberry(seed), solution = solvedGrid(rand), givens = solution.slice();
  let left = CELLS;
  for (const cell of shuffled([...Array(CELLS).keys()], rand)) {
    if (left <= clues) break;
    const digit = givens[cell]; givens[cell] = 0;
    if (singlesOrder(givens)) left--; else givens[cell] = digit;
  }
  return { givens, solution, clues: left };
}

if (process.argv[1] && process.argv[1].endsWith('sudoku.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 60);
  for (let seed = from; seed <= to; seed++) {
    const b = generate(seed); if (b.clues !== HARD_CLUES) continue;
    const order = singlesOrder(b.givens), nakedNow = b.givens.reduce((a, v, c) => a + (!v && bits(candidates(b.givens, c)) === 1 ? 1 : 0), 0);
    const first = order[0];
    console.log(`seed ${seed}: ${b.clues} givens, ${order.length} to fill, naked singles at the start ${nakedNow}, first ${first.kind} at ${first.cell} -> ${first.digit}, naked steps ${order.filter((s) => s.kind === 'naked').length}`);
  }
}
