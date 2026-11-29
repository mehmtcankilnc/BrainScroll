// Lone Number (Hitori): the app's rules (LoneRules.kt), solver (LoneSolver.kt) and generator (LoneGenerator.kt) in JS, to pick a real board and play its one solution.
// A tap on an empty cell shades it (refused when a cell next to it is shaded), another tap circles it, another empties it. Won when no number is twice in a row/column among the unshaded cells,
// no two shaded cells touch (the game does not allow it) and the unshaded cells are in one piece.
//   node lone.mjs search [from] [to]    hard boards (7 x 7, 13 shaded cells)
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 1, N = 7, SHADED = 13;

export const neighbours = (n, c) => { const col = c % n, row = Math.floor(c / n), out = []; if (row > 0) out.push(c - n); if (row < n - 1) out.push(c + n); if (col > 0) out.push(c - 1); if (col < n - 1) out.push(c + 1); return out; };
/** The cells that are not shaded and hold a number that another unshaded cell of their row or column holds too. */
export function repeated(n, numbers, shaded) {
  const out = new Set();
  for (let c = 0; c < n * n; c++) {
    if (shaded.has(c)) continue;
    const row = Math.floor(c / n), col = c % n;
    for (let k = 0; k < n; k++) {
      const a = row * n + k, b = k * n + col;
      if (a !== c && !shaded.has(a) && numbers[a] === numbers[c]) out.add(c);
      if (b !== c && !shaded.has(b) && numbers[b] === numbers[c]) out.add(c);
    }
  }
  return out;
}
export const touching = (n, shaded) => new Set([...shaded].filter((c) => neighbours(n, c).some((x) => shaded.has(x))));
export function isJoined(n, shaded) {
  let start = -1; for (let c = 0; c < n * n; c++) if (!shaded.has(c)) { start = c; break; }
  if (start < 0) return false;
  const seen = new Set([start]), stack = [start];
  while (stack.length) { const c = stack.pop(); for (const x of neighbours(n, c)) if (!shaded.has(x) && !seen.has(x)) { seen.add(x); stack.push(x); } }
  return seen.size === n * n - shaded.size;
}
export const isSolved = (n, numbers, shaded) => repeated(n, numbers, shaded).size === 0 && touching(n, shaded).size === 0 && isJoined(n, shaded);

function masksOf(n, numbers, row) {
  const out = [];
  for (let mask = 0; mask < (1 << n); mask++) {
    if (mask & (mask >> 1)) continue;
    let seen = 0, ok = true;
    for (let c = 0; c < n; c++) { if ((mask >> c) & 1) continue; const bit = 1 << numbers[row * n + c]; if (seen & bit) { ok = false; break; } seen |= bit; }
    if (ok) out.push(mask);
  }
  return out;
}
export function solutions(n, numbers, limit) {
  const rowMasks = [...Array(n)].map((_, r) => masksOf(n, numbers, r)), chosen = new Array(n).fill(0), found = [];
  const lone = (row, mask) => { for (let c = 0; c < n; c++) { if ((mask >> c) & 1) continue; const num = numbers[row * n + c]; for (let k = 0; k < row; k++) if (!((chosen[k] >> c) & 1) && numbers[k * n + c] === num) return false; } return true; };
  const rec = (row) => {
    if (found.length >= limit) return;
    if (row === n) { const shaded = new Set(); for (let r = 0; r < n; r++) for (let c = 0; c < n; c++) if ((chosen[r] >> c) & 1) shaded.add(r * n + c); if (isJoined(n, shaded)) found.push(shaded); return; }
    for (const mask of rowMasks[row]) { if (row > 0 && (mask & chosen[row - 1])) continue; if (!lone(row, mask)) continue; chosen[row] = mask; rec(row + 1); }
    chosen[row] = 0;
  };
  rec(0); return found;
}
/** The app's generator for the hard level (the seed only decides the board here: mulberry instead of Kotlin's Random). */
export function generate(seed, n = N, count = SHADED) {
  const rand = mulberry(seed), nextInt = (m) => Math.floor(rand() * m), shuffle = (a) => { for (let i = a.length - 1; i > 0; i--) { const j = Math.floor(rand() * (i + 1)); [a[i], a[j]] = [a[j], a[i]]; } return a; };
  for (let attempt = 0; attempt < 50000; attempt++) {
    const shaded = new Set(); let tries = 0;
    while (shaded.size < count && tries++ < 500) { const c = nextInt(n * n); if (shaded.has(c)) continue; if (!neighbours(n, c).some((x) => shaded.has(x))) shaded.add(c); }
    const symbols = shuffle([...Array(n)].map((_, i) => i + 1)), rows = shuffle([...Array(n).keys()]), cols = shuffle([...Array(n).keys()]);
    const numbers = [...Array(n * n)].map((_, i) => symbols[(rows[Math.floor(i / n)] + cols[i % n]) % n]);
    let fits = true;
    for (const cell of shaded) {
      const row = Math.floor(cell / n), col = cell % n, choices = [];
      for (let k = 0; k < n; k++) { const a = row * n + k, b = k * n + col; if (a !== cell && !shaded.has(a)) choices.push(numbers[a]); if (b !== cell && !shaded.has(b)) choices.push(numbers[b]); }
      if (!choices.length) { fits = false; break; }
      numbers[cell] = choices[nextInt(choices.length)];
    }
    if (!fits) continue;
    const sols = solutions(n, numbers, 2);
    if (sols.length === 1) return { n, numbers, solution: sols[0] };
  }
  throw new Error('no board');
}

if (process.argv[1] && process.argv[1].endsWith('lone.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 6);
  for (let seed = from; seed <= to; seed++) {
    const t = Date.now(), b = generate(seed), sh = [...b.solution].sort((a, c) => a - c);
    console.log(`seed ${seed}: ${sh.length} shaded [${sh.join(',')}] repeated at start ${repeated(b.n, b.numbers, new Set()).size} (${Date.now() - t} ms)`);
  }
}
