// Jigsaw Sudoku: the app's generator (JigsawGenerator.kt) and its "singles" rule (SudokuGenerator.solveBySingles) in JS, to pick a real hard board for the reel (22 givens).
// Nine connected regions of nine cells instead of the 3 x 3 boxes; every row, column and region holds 1 to 9 once. The board is finished by naked and hidden singles alone (no guessing).
//   node jigsaw.mjs search [from] [to]    boards with 22 givens whose first step is a 7
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 7;                    // 22 givens (the hard level), the first digit is a 7 (a hidden single)
const SIZE = 9, CELLS = 81, ALL = 0x1FF;
const straight = (c) => { const r = Math.floor(c / SIZE), k = c % SIZE, a = []; if (r > 0) a.push(c - SIZE); if (r < SIZE - 1) a.push(c + SIZE); if (k > 0) a.push(c - 1); if (k < SIZE - 1) a.push(c + 1); return a; };
const bits = (m) => { let n = 0; while (m) { n += m & 1; m >>= 1; } return n; };
const digitOf = (m) => 32 - Math.clz32(m);

export function unitsOf(region) {
  const u = []; for (let r = 0; r < SIZE; r++) u.push([...Array(SIZE)].map((_, c) => r * SIZE + c)); for (let c = 0; c < SIZE; c++) u.push([...Array(SIZE)].map((_, r) => r * SIZE + c));
  for (let g = 0; g < SIZE; g++) u.push([...Array(CELLS).keys()].filter((x) => region[x] === g));
  return u;                                                  // 0..8 rows, 9..17 columns, 18..26 regions
}
const peersOf = (units) => [...Array(CELLS)].map((_, c) => [...new Set(units.filter((u) => u.includes(c)).flat())].filter((x) => x !== c));

const connected = (region, target) => {
  const start = region.indexOf(target); if (start < 0) return false; const seen = new Array(CELLS).fill(false), q = [start]; seen[start] = true; let reached = 0;
  while (q.length) { const c = q.shift(); reached++; for (const n of straight(c)) if (!seen[n] && region[n] === target) { seen[n] = true; q.push(n); } }
  return reached === region.filter((x) => x === target).length;
};
/** Nine connected regions of nine cells: the nine rows, changed by exchanging touching cells of two regions while both stay in one piece (the app's algorithm). */
export function randomLayout(rand) {
  const int = (k) => Math.floor(rand() * k), pick = (a) => a[int(a.length)], region = [...Array(CELLS)].map((_, c) => Math.floor(c / SIZE));
  for (let i = 0; i < 3000; i++) {
    const x = int(CELLS), y = pick(straight(x)), A = region[x], B = region[y]; if (A === B) continue;
    const a = pick([...Array(CELLS).keys()].filter((c) => region[c] === A && straight(c).some((n) => region[n] === B)));
    const b = pick([...Array(CELLS).keys()].filter((c) => region[c] === B && straight(c).some((n) => region[n] === A)));
    region[a] = B; region[b] = A;
    if (!connected(region, A) || !connected(region, B)) { region[a] = A; region[b] = B; }
  }
  return region;
}
/** A random full grid for the layout (every row, column and region holds 1..9 once), or null (some layouts have none). */
export function randomSolution(region, rand) {
  const units = unitsOf(region), grid = new Array(CELLS).fill(0), rows = new Array(9).fill(0), cols = new Array(9).fill(0), regs = new Array(9).fill(0); let nodes = 0;
  const cand = (c) => ALL & ~(rows[Math.floor(c / 9)] | cols[c % 9] | regs[region[c]]);
  const shuffled = (a) => { const x = a.slice(); for (let i = x.length - 1; i > 0; i--) { const j = Math.floor(rand() * (i + 1)); [x[i], x[j]] = [x[j], x[i]]; } return x; };
  const search = () => {
    let best = -1, bestCount = 10;
    for (let c = 0; c < CELLS; c++) { if (grid[c]) continue; const n = bits(cand(c)); if (n === 0) return false; if (n < bestCount) { best = c; bestCount = n; } }
    if (best < 0) return true; if (++nodes > 100000) return false;
    for (const d of shuffled([1, 2, 3, 4, 5, 6, 7, 8, 9].filter((x) => cand(best) & (1 << (x - 1))))) {
      const bit = 1 << (d - 1); grid[best] = d; rows[Math.floor(best / 9)] |= bit; cols[best % 9] |= bit; regs[region[best]] |= bit;
      if (search()) return true;
      grid[best] = 0; rows[Math.floor(best / 9)] &= ~bit; cols[best % 9] &= ~bit; regs[region[best]] &= ~bit;
    }
    return false;
  };
  return search() ? grid : null;
}

/** Plays by singles the way a person scans: the first naked single (a cell with ONE candidate) in reading order, else the first hidden single; null if singles are not enough. */
export function singlesOrder(givens, region) {
  const units = unitsOf(region), peers = peersOf(units), g = givens.slice(), order = [];
  const cand = (c) => { let seen = 0; for (const p of peers[c]) if (g[p]) seen |= 1 << (g[p] - 1); return ALL & ~seen; };
  while (g.some((v) => !v)) {
    let step = null;
    for (let c = 0; c < CELLS && !step; c++) if (!g[c]) { const m = cand(c); if (!m) return null; if (bits(m) === 1) step = { cell: c, digit: digitOf(m), kind: 'naked' }; }
    if (!step) for (const unit of units) {
      for (let d = 1; d <= 9 && !step; d++) { if (unit.some((c) => g[c] === d)) continue; const where = unit.filter((c) => !g[c] && (cand(c) & (1 << (d - 1)))); if (where.length === 1) step = { cell: where[0], digit: d, kind: 'hidden' }; }
      if (step) break;
    }
    if (!step) return null;
    g[step.cell] = step.digit; order.push(step);
  }
  return order;
}

/** The app's algorithm (the seed only decides the board here: mulberry instead of Kotlin's Random). */
export function generate(seed, clues = 22) {
  const rand = mulberry(seed);
  for (let i = 0; i < 500; i++) {
    const region = randomLayout(rand), solution = randomSolution(region, rand); if (!solution) continue;
    const givens = solution.slice(); let left = CELLS;
    const order = [...Array(CELLS).keys()]; for (let k = order.length - 1; k > 0; k--) { const j = Math.floor(rand() * (k + 1)); [order[k], order[j]] = [order[j], order[k]]; }
    for (const cell of order) { if (left <= clues) break; const d = givens[cell]; givens[cell] = 0; if (singlesOrder(givens, region)) left--; else givens[cell] = d; }
    return { region, solution, givens, clues: left };
  }
  throw new Error('no layout');
}

if (process.argv[1] && process.argv[1].endsWith('jigsaw.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 40);
  for (let seed = from; seed <= to; seed++) {
    const t0 = Date.now(), b = generate(seed), order = singlesOrder(b.givens, b.region);
    const naked0 = b.givens.reduce((a, v, c) => a + (!v ? 1 : 0), 0);
    console.log(`seed ${seed}: ${b.clues} givens, ${order.length} to fill, first ${order[0].kind} ${order[0].digit} at ${order[0].cell}, naked steps ${order.filter((s) => s.kind === 'naked').length} (${Date.now() - t0} ms)`);
  }
}
