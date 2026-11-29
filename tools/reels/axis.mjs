// Axis Sum: the app's rules (AxisSumPuzzle.kt, AxisSumGame.kt), solver (AxisSumSolver.kt) and generator (AxisSumGenerator.kt) in JS, to pick a real board and erase its one solution.
// A square of numbers 1-9 with the sum every row (left) and every column (top) must make from the numbers that are LEFT; a tap erases a number (or brings it back). Won when every row and column makes its sum.
//   node axis.mjs search [from] [to]    hard boards (6 x 6, digits 1-9, 42% erased)
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 1, SIZE = 6, MAX_DIGIT = 9, ERASE_SHARE = 0.42;

export function targets(n, digits, keep) {
  const rows = [...Array(n)].map((_, r) => [...Array(n)].reduce((s, _, c) => s + (keep[r * n + c] ? digits[r * n + c] : 0), 0));
  const cols = [...Array(n)].map((_, c) => [...Array(n)].reduce((s, _, r) => s + (keep[r * n + c] ? digits[r * n + c] : 0), 0));
  return { rows, cols };
}
/** Up to `limit` ways to keep numbers so that every row and column makes its sum (row by row, dropping a way as soon as a column is over or cannot be reached). */
export function solutions(n, digits, rowT, colT, limit = 2) {
  const ways = [...Array(n)].map((_, r) => { const out = []; for (let mask = 1; mask < (1 << n); mask++) { let s = 0; for (let c = 0; c < n; c++) if ((mask >> c) & 1) s += digits[r * n + c]; if (s === rowT[r]) out.push(mask); } return out; });
  const below = [...Array(n + 1)].map(() => new Array(n).fill(0));
  for (let r = n - 1; r >= 0; r--) for (let c = 0; c < n; c++) below[r][c] = below[r + 1][c] + digits[r * n + c];
  const found = [], chosen = new Array(n).fill(0), colSums = new Array(n).fill(0);
  const search = (row) => {
    if (found.length >= limit) return;
    if (row === n) { if (colSums.every((s, c) => s === colT[c])) found.push([...Array(n * n)].map((_, i) => ((chosen[Math.floor(i / n)] >> (i % n)) & 1) === 1)); return; }
    for (const mask of ways[row]) {
      let ok = true;
      for (let c = 0; c < n; c++) { if ((mask >> c) & 1) colSums[c] += digits[row * n + c]; if (colSums[c] > colT[c] || colSums[c] + below[row + 1][c] < colT[c]) ok = false; }
      if (ok) { chosen[row] = mask; search(row + 1); }
      for (let c = 0; c < n; c++) if ((mask >> c) & 1) colSums[c] -= digits[row * n + c];
      if (found.length >= limit) return;
    }
  };
  search(0); return found;
}
/** The app's generator (the seed only decides the board here: mulberry instead of Kotlin's Random). */
export function generate(seed, n = SIZE, maxDigit = MAX_DIGIT, eraseShare = ERASE_SHARE) {
  const rand = mulberry(seed), nextInt = (m) => Math.floor(rand() * m), shuffle = (a) => { for (let i = a.length - 1; i > 0; i--) { const j = Math.floor(rand() * (i + 1)); [a[i], a[j]] = [a[j], a[i]]; } return a; };
  for (let attempt = 0; attempt < 4000; attempt++) {
    const digits = [...Array(n * n)].map(() => 1 + nextInt(maxDigit)), erase = Math.min(n * n - n, Math.max(n, Math.floor(n * n * eraseShare))), keep = new Array(n * n).fill(true);
    shuffle([...Array(n * n).keys()]).slice(0, erase).forEach((c) => { keep[c] = false; });
    const both = [...Array(n)].every((_, r) => [...Array(n)].some((_, c) => keep[r * n + c]) && [...Array(n)].some((_, c) => !keep[r * n + c])) && [...Array(n)].every((_, c) => [...Array(n)].some((_, r) => keep[r * n + c]) && [...Array(n)].some((_, r) => !keep[r * n + c]));
    if (!both) continue;
    const { rows, cols } = targets(n, digits, keep), sols = solutions(n, digits, rows, cols, 2);
    if (sols.length === 1) return { n, digits, keep, rows, cols, solution: sols[0] };
  }
  throw new Error('no board');
}
/**
 * The order a player can find the numbers to erase by looking at one row or column at a time: in a line, the numbers that are the same in every way of reaching its sum (given what is decided) are certain.
 * Rounds of that; if a round finds nothing the rest is read off the one solution (every cell is certain then too, since there is only one). Returns {order: [cell...] (the erased ones, in the order they are found), lineCertain: how many came from a single line}.
 */
export function certainOrder(p) {
  const n = p.n, dec = new Array(n * n).fill(-1), lines = [];
  for (let r = 0; r < n; r++) lines.push({ cells: [...Array(n)].map((_, c) => r * n + c), target: p.rows[r] });
  for (let c = 0; c < n; c++) lines.push({ cells: [...Array(n)].map((_, r) => r * n + c), target: p.cols[c] });
  const order = []; let lineCertain = 0;
  for (;;) {
    const found = new Map();
    for (const ln of lines) {
      const keptSum = ln.cells.reduce((s, c) => s + (dec[c] === 1 ? p.digits[c] : 0), 0), unk = ln.cells.filter((c) => dec[c] === -1); if (!unk.length) continue;
      let all = null, any = 0;
      for (let mask = 0; mask < (1 << unk.length); mask++) { let s = keptSum; unk.forEach((c, i) => { if ((mask >> i) & 1) s += p.digits[c]; }); if (s !== ln.target) continue; any++; all = all === null ? mask : all; if (all !== null) { /* tracked below */ } }
      if (!any) throw new Error('a line has no way');
      const masks = []; for (let mask = 0; mask < (1 << unk.length); mask++) { let s = keptSum; unk.forEach((c, i) => { if ((mask >> i) & 1) s += p.digits[c]; }); if (s === ln.target) masks.push(mask); }
      unk.forEach((c, i) => { const bits = new Set(masks.map((m) => (m >> i) & 1)); if (bits.size === 1) found.set(c, [...bits][0]); });
    }
    if (!found.size) break;
    [...found.keys()].sort((a, b) => a - b).forEach((c) => { dec[c] = found.get(c); if (found.get(c) === 0) order.push(c); lineCertain++; });
  }
  for (let c = 0; c < n * n; c++) if (dec[c] === -1) { dec[c] = p.solution[c] ? 1 : 0; if (!p.solution[c]) order.push(c); }
  if (dec.some((v, c) => (v === 1) !== p.solution[c])) throw new Error('the order does not match the solution');
  return { order, lineCertain };
}
export function sums(p, erased) {
  const n = p.n, rowSums = [...Array(n)].map((_, r) => [...Array(n)].reduce((s, _, c) => s + (erased.has(r * n + c) ? 0 : p.digits[r * n + c]), 0)), colSums = [...Array(n)].map((_, c) => [...Array(n)].reduce((s, _, r) => s + (erased.has(r * n + c) ? 0 : p.digits[r * n + c]), 0));
  return { rowSums, colSums };
}
export const isSolved = (p, erased) => { const { rowSums, colSums } = sums(p, erased); return rowSums.every((s, r) => s === p.rows[r]) && colSums.every((s, c) => s === p.cols[c]); };

if (process.argv[1] && process.argv[1].endsWith('axis.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 8);
  for (let seed = from; seed <= to; seed++) {
    const t = Date.now(), p = generate(seed), { order, lineCertain } = certainOrder(p);
    console.log(`seed ${seed}: erase ${order.length}, ${lineCertain} cells certain from one line, rows ${p.rows.join(',')} cols ${p.cols.join(',')} (${Date.now() - t} ms)`);
  }
}
