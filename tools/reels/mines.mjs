// Minesweeper: the app's rules (MinesGame.kt) and solver (MinesSolver.kt) in JS, to pick a real hard board (9 x 9, 18 mines) and play it by logic alone.
// The mines are placed at the FIRST open: that cell and its neighbours are free, and the board is one that logic alone can finish (the generator keeps trying until it is). Opening a cell with no mines
// around it opens its neighbours too (a flood). The board is won when every cell without a mine is open (then every mine shows a flag).
//   node mines.mjs search [from] [to]    hard boards, first open in the middle, with the taps logic needs
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 20, ROWS = 9, COLS = 9, MINES = 18, FIRST = 40;

export function neighbors(cell, rows = ROWS, cols = COLS) {
  const r = Math.floor(cell / cols), c = cell % cols, out = [];
  for (let dr = -1; dr <= 1; dr++) for (let dc = -1; dc <= 1; dc++) { if (!dr && !dc) continue; const nr = r + dr, nc = c + dc; if (nr >= 0 && nr < rows && nc >= 0 && nc < cols) out.push(nr * cols + nc); }
  return out;
}
/** What pure logic can tell about a board in view: cells that cannot be mines, and cells that must be (the app's two rules, repeated). numbers[cell] = mines around if open, else -1. */
export function deduce(rows, cols, numbers) {
  const mines = new Set(), safe = new Set(), around = numbers.map((_, c) => neighbors(c, rows, cols));
  let progress = true;
  while (progress) {
    progress = false; const cons = [];
    for (let c = 0; c < numbers.length; c++) { if (numbers[c] < 0) continue; const unknown = around[c].filter((x) => numbers[x] < 0 && !mines.has(x) && !safe.has(x)); if (!unknown.length) continue; cons.push({ cells: new Set(unknown), remaining: numbers[c] - around[c].filter((x) => mines.has(x)).length }); }
    const add = (set, items) => { let ch = false; for (const x of items) if (!set.has(x)) { set.add(x); ch = true; } return ch; };
    for (const k of cons) { if (k.remaining === 0) progress = add(safe, k.cells) || progress; else if (k.remaining === k.cells.size) progress = add(mines, k.cells) || progress; }
    if (progress) continue;
    for (const a of cons) for (const b of cons) {
      if (a === b || a.cells.size >= b.cells.size || ![...a.cells].every((x) => b.cells.has(x))) continue;
      const diff = [...b.cells].filter((x) => !a.cells.has(x)), extra = b.remaining - a.remaining;
      if (extra === 0) progress = add(safe, diff) || progress; else if (extra === diff.length) progress = add(mines, diff) || progress;
    }
  }
  return { safe, mines };
}
const countsOf = (board, rows, cols) => board.map((_, c) => neighbors(c, rows, cols).filter((x) => board[x]).length);

/** Plays by logic: opens the first cell, then opens every cell that is certainly safe, in reading order, one tap at a time. Returns the taps [{cell, opened:[cells]}] or null if logic is not enough. */
export function playByLogic(board, first, rows = ROWS, cols = COLS) {
  const total = rows * cols, counts = countsOf(board, rows, cols), open = new Array(total).fill(false), taps = [];
  const flood = (start) => { const out = [], q = [start]; open[start] = true; out.push(start); while (q.length) { const c = q.shift(); if (counts[c]) continue; for (const nx of neighbors(c, rows, cols)) if (!open[nx]) { open[nx] = true; out.push(nx); q.push(nx); } } return out; };
  taps.push({ cell: first, opened: flood(first) });
  const goal = total - board.filter(Boolean).length;
  while (open.filter(Boolean).length < goal) {
    const numbers = counts.map((v, i) => (open[i] ? v : -1)), safe = [...deduce(rows, cols, numbers).safe].filter((x) => !open[x]).sort((a, b) => a - b);
    if (!safe.length) return null;
    for (const c of safe) if (!open[c]) taps.push({ cell: c, opened: flood(c) });
  }
  return taps;
}
/** The app's generator for a first open on `first` (the seed only decides the board here: mulberry instead of Kotlin's Random). */
export function generate(seed, first = FIRST, rows = ROWS, cols = COLS, mineCount = MINES) {
  const rand = mulberry(seed), free = new Set(neighbors(first, rows, cols).concat([first])), cand = [...Array(rows * cols).keys()].filter((c) => !free.has(c));
  for (let attempt = 0; attempt < 3000; attempt++) {
    const a = cand.slice(); for (let i = a.length - 1; i > 0; i--) { const j = Math.floor(rand() * (i + 1)); [a[i], a[j]] = [a[j], a[i]]; }
    const board = new Array(rows * cols).fill(false); a.slice(0, mineCount).forEach((c) => { board[c] = true; });
    const taps = playByLogic(board, first, rows, cols); if (taps) return { board, taps };
  }
  throw new Error('no board');
}

if (process.argv[1] && process.argv[1].endsWith('mines.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 15);
  for (let seed = from; seed <= to; seed++) {
    const { board, taps } = generate(seed);
    console.log(`seed ${seed}: ${taps.length} taps, first opens ${taps[0].opened.length} cells`);
  }
}
