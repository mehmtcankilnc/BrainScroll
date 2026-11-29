// Zeros and Ones: the app's rules (BinRules.kt), solver (BinSolver.kt) and generator (BinGenerator.kt) in JS, to pick a real board and play it by the rules alone.
// A tap on a cell that is not given goes empty, 0, 1, empty... (so a 1 takes two taps). The board is won when every cell is filled and no rule is broken.
//   node bin.mjs search [from] [to]    boards of the medium level (8 x 8, 24 given) with the first move a pair of 1s
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 1, N = 8, GIVEN = 24;

export const lines = (n) => [...Array(n)].map((_, r) => [...Array(n)].map((_, c) => r * n + c)).concat([...Array(n)].map((_, c) => [...Array(n)].map((_, r) => r * n + c)));
/** The cells that break a rule: three alike side by side, a digit more than half the times in its line, two filled lines that are the same. */
export function conflicts(n, grid) {
  const out = new Set(), ls = lines(n);
  for (const line of ls) {
    for (let i = 0; i + 2 < n; i++) { const a = grid[line[i]]; if (a >= 0 && grid[line[i + 1]] === a && grid[line[i + 2]] === a) { out.add(line[i]); out.add(line[i + 1]); out.add(line[i + 2]); } }
    for (const d of [0, 1]) if (line.filter((x) => grid[x] === d).length > n / 2) for (const x of line) if (grid[x] === d) out.add(x);
  }
  for (const group of [ls.slice(0, n), ls.slice(n)]) {
    const full = group.filter((l) => l.every((x) => grid[x] >= 0));
    for (let i = 0; i < full.length; i++) for (let j = i + 1; j < full.length; j++) if (full[i].every((x, k) => grid[x] === grid[full[j][k]])) { full[i].forEach((x) => out.add(x)); full[j].forEach((x) => out.add(x)); }
  }
  return out;
}
export const isSolved = (n, grid) => grid.every((v) => v >= 0) && conflicts(n, grid).size === 0;

/** The cells the rules force, with the reason (PAIR 1, SPLIT 2, HALF 3) and the cells it rests on. A cell forced twice keeps the last reason. */
export function forcedWhy(n, grid) {
  const out = new Map();
  for (const line of lines(n)) {
    for (let i = 0; i + 2 < n; i++) {
      const a = grid[line[i]], b = grid[line[i + 1]], c = grid[line[i + 2]];
      if (a >= 0 && a === b && c < 0) out.set(line[i + 2], { cell: line[i + 2], digit: 1 - a, rule: 1, evidence: [line[i], line[i + 1]] });
      if (b >= 0 && b === c && a < 0) out.set(line[i], { cell: line[i], digit: 1 - b, rule: 1, evidence: [line[i + 1], line[i + 2]] });
      if (a >= 0 && a === c && b < 0) out.set(line[i + 1], { cell: line[i + 1], digit: 1 - a, rule: 2, evidence: [line[i], line[i + 2]] });
    }
    for (const d of [0, 1]) if (line.filter((x) => grid[x] === d).length === n / 2) { const holders = line.filter((x) => grid[x] === d); for (const x of line) if (grid[x] < 0) out.set(x, { cell: x, digit: 1 - d, rule: 3, evidence: holders }); }
  }
  return [...out.values()];
}
export function propagate(n, grid) {
  for (;;) {
    if (conflicts(n, grid).size) return false;
    const forced = forcedWhy(n, grid); if (!forced.length) return true;
    for (const f of forced) { if (grid[f.cell] >= 0 && grid[f.cell] !== f.digit) return false; grid[f.cell] = f.digit; }
  }
}
export function solveByLogic(n, start, lookahead) {
  const grid = start.slice();
  for (;;) {
    if (!propagate(n, grid)) return null;
    if (grid.every((v) => v >= 0)) return grid;
    if (!lookahead) return null;
    let progress = false;
    for (let cell = 0; cell < grid.length && !progress; cell++) { if (grid[cell] >= 0) continue; for (const d of [0, 1]) { const trial = grid.slice(); trial[cell] = d; if (!propagate(n, trial)) { grid[cell] = 1 - d; progress = true; break; } } }
    if (!progress) return null;
  }
}
export function solutions(n, start, limit) {
  const found = [];
  const rec = (grid) => { if (found.length >= limit) return; if (!propagate(n, grid)) return; const e = grid.findIndex((v) => v < 0); if (e < 0) { found.push(grid); return; } for (const d of [0, 1]) { const next = grid.slice(); next[e] = d; rec(next); } };
  rec(start.slice()); return found;
}
function randomSolution(rand, n) {
  const shuffle = (a) => { for (let i = a.length - 1; i > 0; i--) { const j = Math.floor(rand() * (i + 1)); [a[i], a[j]] = [a[j], a[i]]; } return a; };
  const rec = (grid) => { if (!propagate(n, grid)) return null; const e = grid.findIndex((v) => v < 0); if (e < 0) return grid; for (const d of shuffle([0, 1])) { const next = grid.slice(); next[e] = d; const r = rec(next); if (r) return r; } return null; };
  return rec(new Array(n * n).fill(-1));
}
/** The app's generator for the medium level (the seed only decides the board here: mulberry instead of Kotlin's Random). */
export function generate(seed, n = N, given = GIVEN, lookahead = false) {
  const rand = mulberry(seed), solution = randomSolution(rand, n), g = solution.slice();
  const order = [...Array(n * n).keys()]; for (let i = order.length - 1; i > 0; i--) { const j = Math.floor(rand() * (i + 1)); [order[i], order[j]] = [order[j], order[i]]; }
  let left = n * n;
  for (const cell of order) { if (left <= given) break; const d = g[cell]; g[cell] = -1; if (solveByLogic(n, g, lookahead)) left--; else g[cell] = d; }
  return { n, given: g, solution };
}
/** The way a player does it: rounds of what the rules force (reading order inside a round, a pair-of-1s cell first if there is one). Returns the fills [{cell, digit, rule, evidence}]. */
export function playOrder(n, given) {
  const grid = given.slice(), fills = [];
  for (;;) {
    const forced = forcedWhy(n, grid); if (!forced.length) break;
    forced.sort((a, b) => a.cell - b.cell);
    if (!fills.length) { const k = forced.findIndex((f) => f.rule === 1 && f.digit === 0); if (k > 0) forced.unshift(...forced.splice(k, 1)); }
    for (const f of forced) { grid[f.cell] = f.digit; fills.push(f); }
    if (conflicts(n, grid).size) throw new Error('a rule broken while playing');
  }
  if (!isSolved(n, grid)) throw new Error('rules alone do not finish the board');
  return fills;
}

if (process.argv[1] && process.argv[1].endsWith('bin.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 15);
  for (let seed = from; seed <= to; seed++) {
    const b = generate(seed), fills = playOrder(b.n, b.given), f = fills[0], taps = fills.reduce((s, x) => s + (x.digit ? 2 : 1), 0);
    console.log(`seed ${seed}: ${fills.length} cells, ${taps} taps, first: cell ${f.cell} <- ${f.digit} rule ${f.rule} from ${f.evidence.map((e) => b.given[e]).join('')}`);
  }
}
