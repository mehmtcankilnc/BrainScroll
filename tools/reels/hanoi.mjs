// Tower of Hanoi: the app's solver (HanoiSolver.kt) and generator (HanoiGenerator.kt) in JS, to pick a hard board for the reel and to play its shortest solution.
// The app's hard level is FIVE discs that start spread over the three towers at random (not stacked on one), a random goal tower, and a fewest-moves number
// of at least 14 (the "Fewest N" chip). So the reel never says 127 or "seven discs": that is the classic stack, which the app does not use.
//   node hanoi.mjs search [from] [to]    boards of the hard level with their fewest moves
import { mulberry } from './sudoku.mjs';
export const TOWERS = 3, DISKS = 5, MIN_PAR = 14;
// the reel's board: generate(REEL_SEED) is a hard board (5 discs, goal flag, fewest moves in REEL_PAR); see `node hanoi.mjs search`
export const REEL_SEED = 7;                     // start 00221, goal tower B, 15 moves at the fewest, discs spread over all three towers

const top = (pegs, tower) => { for (let d = 0; d < pegs.length; d++) if (pegs[d] === tower) return d; return -1; };
const canGo = (pegs, disk, to) => { if (pegs[disk] === to) return false; const t = top(pegs, to); return t < 0 || t > disk; };
const encode = (pegs) => pegs.reduce((k, p) => k * TOWERS + p, 0);

/** A shortest list of moves [{from, to, disk}] that puts every disc on `goal` (breadth-first search over all positions, like the app). */
export function shortest(start, goal) {
  const target = encode(start.map(() => goal)), startKey = encode(start);
  if (startKey === target) return [];
  const parent = new Map([[startKey, startKey]]), how = new Map(), queue = [start.slice()];
  for (let qi = 0; qi < queue.length; qi++) {
    const cur = queue[qi], key = encode(cur);
    for (let from = 0; from < TOWERS; from++) {
      const disk = top(cur, from); if (disk < 0) continue;
      for (let to = 0; to < TOWERS; to++) {
        if (!canGo(cur, disk, to)) continue;
        const next = cur.slice(); next[disk] = to; const nk = encode(next);
        if (parent.has(nk)) continue;
        parent.set(nk, key); how.set(nk, { from, to, disk });
        if (nk === target) { const path = []; for (let at = nk; at !== startKey; at = parent.get(at)) path.push(how.get(at)); return path.reverse(); }
        queue.push(next);
      }
    }
  }
  throw new Error('every position can be solved');
}

/** The app's algorithm (the seed only decides the board here: mulberry instead of Kotlin's Random). */
export function generate(seed, disks = DISKS, minPar = MIN_PAR) {
  const rand = mulberry(seed);
  for (let i = 0; i < 1000; i++) {
    const start = [...Array(disks)].map(() => Math.floor(rand() * TOWERS)), goal = Math.floor(rand() * TOWERS), moves = shortest(start, goal);
    if (moves.length >= minPar || i === 999) return { start, goal, moves, par: moves.length };
  }
}

if (process.argv[1] && process.argv[1].endsWith('hanoi.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 40);
  for (let seed = from; seed <= to; seed++) {
    const b = generate(seed), towers = [0, 1, 2].map((t) => b.start.filter((p) => p === t).length);
    console.log(`seed ${seed}: start ${b.start.join('')} goal ${b.goal} fewest ${b.par}, discs per tower ${towers.join('/')}`);
  }
}
