// Lights Out: the app's rules (LightsGame.kt) in JS, to pick a real board and put every light out. A tap switches the cell and the cells above, below, left and right of it.
// The board is made backwards: `taps` different cells are tapped on a dark board (at least 4 lights must be on). Every board has a solution of at most that many taps; here the shortest one is found by "light chasing"
// (all the ways to tap the first row, then every other row is forced), so a claim about the number of taps is a fact about the board.
//   node lights.mjs search [from] [to]    medium boards (5 x 5, 7 taps): the shortest solution of each
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 1, SIZE = 5, TAPS = 7, MIN_LIT = 4;

export function press(board, n, cell) {
  const r = Math.floor(cell / n), c = cell % n;
  board[cell] = !board[cell];
  if (r > 0) board[cell - n] = !board[cell - n];
  if (r < n - 1) board[cell + n] = !board[cell + n];
  if (c > 0) board[cell - 1] = !board[cell - 1];
  if (c < n - 1) board[cell + 1] = !board[cell + 1];
}
/** The board for a seed (the seed only decides the board here: mulberry instead of Kotlin's Random): {board, taps (the cells it was made with)}. */
export function scramble(seed, n = SIZE, taps = TAPS) {
  const rand = mulberry(seed), cells = n * n;
  let result = { board: new Array(cells).fill(false), taps: [] };
  for (let attempt = 0; attempt < 1000; attempt++) {
    const board = new Array(cells).fill(false), order = [...Array(cells).keys()];
    for (let i = order.length - 1; i > 0; i--) { const j = Math.floor(rand() * (i + 1)); [order[i], order[j]] = [order[j], order[i]]; }
    const chosen = order.slice(0, taps); chosen.forEach((c) => press(board, n, c));
    result = { board, taps: chosen };
    if (board.filter(Boolean).length >= MIN_LIT) return result;
  }
  return result;
}
/** Every set of taps that puts all the lights out (a 5 x 5 board has four), each as a sorted list of cells. */
export function allSolutions(board, n) {
  const out = [];
  for (let first = 0; first < (1 << n); first++) {
    const b = board.slice(), tapped = [];
    for (let c = 0; c < n; c++) if ((first >> c) & 1) { press(b, n, c); tapped.push(c); }
    for (let r = 1; r < n; r++) for (let c = 0; c < n; c++) if (b[(r - 1) * n + c]) { press(b, n, r * n + c); tapped.push(r * n + c); }
    if (!b.some(Boolean)) out.push(tapped.sort((a, c) => a - c));
  }
  return out;
}
export const shortest = (board, n) => allSolutions(board, n).reduce((a, s) => (s.length < a.length ? s : a));

if (process.argv[1] && process.argv[1].endsWith('lights.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 20);
  for (let seed = from; seed <= to; seed++) {
    const s = scramble(seed), sols = allSolutions(s.board, SIZE), best = shortest(s.board, SIZE);
    console.log(`seed ${seed}: ${s.board.filter(Boolean).length} lights on, solutions of ${sols.map((x) => x.length).join('/')} taps, shortest [${best.join(',')}]`);
  }
}
