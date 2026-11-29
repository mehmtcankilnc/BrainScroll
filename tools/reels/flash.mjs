// Flash Grid: the app's rules (FlashPuzzle.kt, FlashGame.kt) in JS. A run of rounds on a 5 x 5 grid (the Hard level: 4 tiles in the first round, one more each round, up to 13 tiles = 10 rounds).
// A round lights its tiles for 900 ms + 350 ms a tile, then the player touches them from memory in any order; all found: the next round (a cleared round stays green for 700 ms);
// a tile that was not lit ends the run; its result is the number of rounds cleared. The tiles of every round come from the seed (mulberry here instead of Kotlin's Random).
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 5;
export const SIZE = 5, START_TILES = 4, MAX_TILES = 13;
export const rounds = () => MAX_TILES - START_TILES + 1;
export const tilesIn = (round) => START_TILES + round;
export const showMillis = (tiles) => 900 + 350 * tiles;
export function pattern(seed, round) {
  const rand = mulberry(seed * 7919 + round), cells = [...Array(SIZE * SIZE).keys()];
  for (let i = cells.length - 1; i > 0; i--) { const j = Math.floor(rand() * (i + 1)); [cells[i], cells[j]] = [cells[j], cells[i]]; }
  return cells.slice(0, tilesIn(round)).sort((a, b) => a - b);
}
/** A tile that was NOT lit, next to a lit one (the mistake a person makes when the memory is a little off). */
export function nearMiss(pat, found) {
  for (const t of pat.filter((x) => !found.includes(x))) for (const d of [1, -1, SIZE, -SIZE]) { const x = t + d; if (x < 0 || x >= SIZE * SIZE || (d === 1 && t % SIZE === SIZE - 1) || (d === -1 && t % SIZE === 0) || pat.includes(x)) continue; return x; }
  return [...Array(SIZE * SIZE).keys()].find((x) => !pat.includes(x));
}
