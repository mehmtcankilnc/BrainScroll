// Mirror: the app's rules (MirrorPuzzle.kt, MirrorGame.kt) and generator (MirrorGenerator.kt, the Hard level) in JS, to pick a real hard board for the reel.
// A square of 8 x 8 cells; one half is given (some cells painted). The player paints the OTHER half so that the board is the same on both sides of the axis.
// Every cell of the other half is the picture of its partner, so there is exactly one answer, and the fewest taps = the number of cells to paint.
// Hard: the axis is the diagonal (top left to bottom right: the cells on and above it are given) or the point (a half turn: the first half of the cells is given).
//   node mirror.mjs search [from] [to]    hard boards
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 9;                    // diagonal axis, 28 cells to fill, 13 of them to paint
export const DIAGONAL = 'diagonal', POINT = 'point';

export const isGiven = (n, axis, cell) => { const r = Math.floor(cell / n), c = cell % n; return axis === DIAGONAL ? c >= r : cell < (n * n) / 2; };
export const partner = (n, axis, cell) => { const r = Math.floor(cell / n), c = cell % n; return axis === DIAGONAL ? c * n + r : n * n - 1 - cell; };
export const fillCells = (n, axis) => [...Array(n * n).keys()].filter((c) => !isGiven(n, axis, c));
export const target = (n, axis, pattern, cell) => pattern[partner(n, axis, cell)];
export const paintedTarget = (n, axis, pattern) => fillCells(n, axis).filter((c) => target(n, axis, pattern, c)).length;

/** The app's algorithm for the hard level (the seed only decides the board here: mulberry instead of Kotlin's Random). */
export function generate(seed, n = 8, axes = [DIAGONAL, POINT]) {
  const rand = mulberry(seed), axis = axes[Math.floor(rand() * axes.length)], fill = fillCells(n, axis).length;
  for (let i = 0; i < 1000; i++) {
    const density = 0.38 + rand() * 0.2, pattern = Array.from({ length: n * n }, (_, c) => isGiven(n, axis, c) && rand() < density), paint = paintedTarget(n, axis, pattern);
    if (paint >= n / 2 + 2 && paint <= fill - n / 2) return { n, axis, pattern };
  }
  return { n, axis, pattern: Array.from({ length: n * n }, (_, c) => isGiven(n, axis, c) && (Math.floor(c / n) + (c % n)) % 2 === 0) };
}

if (process.argv[1] && process.argv[1].endsWith('mirror.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 12);
  for (let seed = from; seed <= to; seed++) {
    const b = generate(seed), n = b.n;
    console.log(`seed ${seed}: ${b.axis}, ${fillCells(n, b.axis).length} cells to fill, ${paintedTarget(n, b.axis, b.pattern)} to paint`);
  }
}
