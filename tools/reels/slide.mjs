// Sliding puzzle: the app's rules (SlideGame.kt) and board maker (generate) in JS, to pick a real hard board (4 x 4, 15 tiles) and find a way to solve it.
// A tap on a tile in the same row or column as the empty cell slides it and every tile between it and the empty cell one step: that is ONE move. The board is made by random slides from the finished picture,
// then more until it is not too close to finished (the sum of the distances of the tiles is at least 24 on 4 x 4).
// The solution is found with IDA* (Manhattan distance, a tile step each); steps of the empty cell in a straight line are one tap, as in the app.
//   node slide.mjs search [from] [to]    hard boards with the length of their shortest solution
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 18;                    // distance 24, shortest 34 tile steps = 24 taps
export const COLS = 4, ROWS = 4;

export const solvedBoard = (cols = COLS, rows = ROWS) => Array.from({ length: cols * rows }, (_, i) => (i === cols * rows - 1 ? 0 : i + 1));
export const isSolved = (t) => t.every((v, i) => v === (i === t.length - 1 ? 0 : i + 1));
export const distance = (t, cols = COLS) => t.reduce((s, tile, cell) => s + (tile ? Math.abs(Math.floor((tile - 1) / cols) - Math.floor(cell / cols)) + Math.abs(((tile - 1) % cols) - (cell % cols)) : 0), 0);
const neighbors = (cell, cols, rows) => { const r = Math.floor(cell / cols), c = cell % cols, a = []; if (r > 0) a.push(cell - cols); if (r < rows - 1) a.push(cell + cols); if (c > 0) a.push(cell - 1); if (c < cols - 1) a.push(cell + 1); return a; };

/** The app's algorithm (the seed only decides the board here: mulberry instead of Kotlin's Random). */
export function generate(seed, cols = COLS, rows = ROWS, scramble = 120) {
  const rand = mulberry(seed), board = solvedBoard(cols, rows), minDist = cols * rows >= 16 ? 24 : cols * rows <= 9 ? 8 : 14;
  let blank = board.length - 1, previous = -1, steps = 0;
  while (steps < scramble || (distance(board, cols) < minDist && steps < scramble + 500)) {
    const options = neighbors(blank, cols, rows).filter((x) => x !== previous), next = options[Math.floor(rand() * options.length)];
    board[blank] = board[next]; board[next] = 0; previous = blank; blank = next; steps++;
  }
  return board;
}

/** The shortest way in single tile steps, as the cells the empty cell moves to (IDA*), or null if the node limit is reached. */
export function solveSteps(start, cols = COLS, rows = ROWS, nodeLimit = 4e6) {
  const n = cols * rows, b = start.slice(); let blank = b.indexOf(0), nodes = 0, path = [];
  const goalRow = (tile) => Math.floor((tile - 1) / cols), goalCol = (tile) => (tile - 1) % cols;
  let h = distance(b, cols);
  const nb = Array.from({ length: n }, (_, c) => neighbors(c, cols, rows));
  const dfs = (g, bound, prev) => {
    const f = g + h; if (f > bound) return f; if (h === 0) return -1;
    if (++nodes > nodeLimit) return Infinity;
    let min = Infinity;
    for (const nx of nb[blank]) {
      if (nx === prev) continue;
      const tile = b[nx], oldD = Math.abs(goalRow(tile) - Math.floor(nx / cols)) + Math.abs(goalCol(tile) - (nx % cols)), newD = Math.abs(goalRow(tile) - Math.floor(blank / cols)) + Math.abs(goalCol(tile) - (blank % cols));
      b[blank] = tile; b[nx] = 0; const was = blank; blank = nx; h += newD - oldD; path.push(nx);
      const t = dfs(g + 1, bound, was);
      if (t === -1) return -1;
      h -= newD - oldD; blank = was; b[nx] = tile; b[was] = 0; path.pop();
      if (t < min) min = t;
      if (nodes > nodeLimit) return Infinity;
    }
    return min;
  };
  let bound = h;
  for (;;) { path = []; const t = dfs(0, bound, -1); if (t === -1) return path; if (!isFinite(t)) return null; bound = t; }
}

/** Single steps of the empty cell -> taps: steps of the blank in a straight line in the same direction are one tap (on the tile that many cells from the blank). */
export function toTaps(start, steps, cols = COLS) {
  const b = start.slice(); let blank = b.indexOf(0); const taps = []; let i = 0;
  while (i < steps.length) {
    const dir = steps[i] - blank; let j = i, pos = blank;
    while (j < steps.length && steps[j] - pos === dir) { pos = steps[j]; j++; }
    // the tile to tap is the farthest one the blank passes: the blank ends at `pos`, so the tile that was there
    const cell = pos; taps.push(cell);
    while (blank !== pos) { const nx = blank + dir; b[blank] = b[nx]; b[nx] = 0; blank = nx; }
    i = j;
  }
  return taps;
}

if (process.argv[1] && process.argv[1].endsWith('slide.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 30);
  for (let seed = from; seed <= to; seed++) {
    const b = generate(seed), s = solveSteps(b); if (!s) { console.log(`seed ${seed}: too long for the search (distance ${distance(b)})`); continue; }
    console.log(`seed ${seed}: distance ${distance(b)}, shortest ${s.length} tile steps, ${toTaps(b, s).length} taps | ${b.join(' ')}`);
  }
}
