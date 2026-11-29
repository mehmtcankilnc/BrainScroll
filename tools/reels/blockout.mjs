// Block Out: the app's rules (BlockOutPuzzle.kt, BlockOutGame.kt), solver (BlockOutSolver.kt) and generator (BlockOutGenerator.kt, the Hard level) in JS, to pick a real hard board for the reel.
// A sliding-block puzzle: blocks of 2 or 3 cells slide only along their own row or column; the orange TARGET block lies in the middle row and has to be driven out of the exit on the right edge.
// A slide of one or several cells in one go is one move. Hard: a 5 x 5 board whose shortest solution is at least 13 moves ("Fewest 13" or more).
//   node blockout.mjs search [from] [to]    hard boards with their shortest way
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 2;                    // 9 pieces, the shortest way is 13 moves (the hard minimum)
export const SIZE = 5, HARD_MIN_PAR = 13, MIN_OTHER = 6, MAX_OTHER = 10;

export const cellsOf = (size, s, pos) => Array.from({ length: s.length }, (_, i) => (s.horizontal ? s.line * size + pos + i : (pos + i) * size + s.line));
const firstCell = (size, s, pos) => (s.horizontal ? s.line * size + pos : pos * size + s.line);

/** Puts pieces given in any order into reading order (what a puzzle needs). */
export function of(size, shapes, start) {
  const order = shapes.map((_, i) => i).sort((a, b) => firstCell(size, shapes[a], start[a]) - firstCell(size, shapes[b], start[b]));
  return { size, shapes: order.map((i) => shapes[i]), start: order.map((i) => start[i]) };
}
/** The places a piece can slide to in one move, its own included. */
export function range(size, shapes, pos, piece) {
  const taken = new Array(size * size).fill(false); shapes.forEach((s, i) => { if (i !== piece) cellsOf(size, s, pos[i]).forEach((c) => { taken[c] = true; }); });
  const free = (place) => cellsOf(size, shapes[piece], place).every((c) => !taken[c]); let low = pos[piece], high = pos[piece];
  while (low > 0 && free(low - 1)) low--; while (high < size - shapes[piece].length && free(high + 1)) high++;
  return [low, high];
}
export const isSolved = (size, shapes, pos) => { const t = shapes.findIndex((s) => s.isTarget); return pos[t] + shapes[t].length === size; };

/** A shortest list of moves {piece, to} that drives the target to the exit (breadth first over positions), [] if it is there, null if it cannot be solved. */
export function shortest(size, shapes, start) {
  if (isSolved(size, shapes, start)) return [];
  const count = shapes.length, target = shapes.findIndex((s) => s.isTarget), goal = size - shapes[target].length;
  const masks = shapes.map((s) => Array.from({ length: size - s.length + 1 }, (_, place) => cellsOf(size, s, place).reduce((m, c) => m | (1 << c), 0)));
  const pack = (pos) => { let k = 0; for (let i = 0; i < count; i++) k += pos[i] * Math.pow(8, i); return k; };
  const startKey = pack(start), came = new Map([[startKey, null]]); let frontier = [start.slice()];
  while (frontier.length) {
    const next = [];
    for (const pos of frontier) {
      const key = pack(pos); let occ = 0; for (let i = 0; i < count; i++) occ |= masks[i][pos[i]];
      for (let piece = 0; piece < count; piece++) {
        const others = occ & ~masks[piece][pos[piece]], last = masks[piece].length - 1;
        for (const dir of [-1, 1]) for (let place = pos[piece] + dir; place >= 0 && place <= last && !(masks[piece][place] & others); place += dir) {
          const np = pos.slice(); np[piece] = place; const nk = pack(np); if (came.has(nk)) continue;
          came.set(nk, { from: key, piece, to: place, fromPos: pos });
          if (piece === target && place === goal) { const moves = []; let at = nk; while (at !== startKey) { const c = came.get(at); moves.push({ piece: c.piece, to: c.to }); at = c.from; } return moves.reverse(); }
          next.push(np);
        }
      }
    }
    frontier = next;
  }
  return null;
}

/** The app's algorithm for the hard level (the seed only decides the board here: mulberry instead of Kotlin's Random). */
export function generate(seed, size = SIZE, minPar = HARD_MIN_PAR) {
  const rand = mulberry(seed), int = (k) => Math.floor(rand() * k), range2 = (lo, hi) => lo + int(hi - lo);
  const taken = (d) => { const t = new Array(size * size).fill(false); d.shapes.forEach((s, i) => cellsOf(size, s, d.places[i]).forEach((c) => { t[c] = true; })); return t; };
  const withNew = (d) => { const t = taken(d); for (let k = 0; k < 40; k++) { const length = int(4) === 0 ? 3 : 2, shape = { horizontal: rand() < 0.5, line: int(size), length }, place = int(size - length + 1); if (cellsOf(size, shape, place).every((c) => !t[c])) return { shapes: d.shapes.concat([shape]), places: d.places.concat([place]) }; } return null; };
  const without = (d, i) => ({ shapes: d.shapes.filter((_, k) => k !== i), places: d.places.filter((_, k) => k !== i) });
  const fits = (d) => { const t = new Array(size * size).fill(false); for (let i = 0; i < d.shapes.length; i++) for (const c of cellsOf(size, d.shapes[i], d.places[i])) { if (t[c]) return false; t[c] = true; } return true; };
  const puzzleOf = (d) => of(size, d.shapes, d.places), parOf = (d) => { const p = puzzleOf(d), s = shortest(size, p.shapes, p.start); return s ? s.length : -1; };
  const randomDraft = () => { let d = { shapes: [{ horizontal: true, line: Math.floor(size / 2), length: 2, isTarget: true }], places: [int(size - 2)] }; const wanted = range2(MIN_OTHER + 1, MAX_OTHER); let tries = 0; while (d.shapes.length < wanted + 1 && tries++ < 300) d = withNew(d) || d; return d; };
  const mutate = (d) => {
    const others = d.shapes.length - 1;
    switch (int(10)) {
      case 0: return others < MAX_OTHER ? withNew(d) || d : d;
      case 1: return others > MIN_OTHER ? without(d, 1 + int(others)) : d;
      case 2: { const e = { shapes: d.shapes, places: d.places.slice() }; e.places[0] = int(size - 2); return fits(e) ? e : d; }
      default: return withNew(without(d, 1 + int(others))) || d;
    }
  };
  let best = null, steps = 0;
  while (steps < 60000) {
    let d = randomDraft(), score = -1;
    for (let k = 0; k < 120; k++) {
      steps++; const par = parOf(d);
      if (par >= minPar) { const p = puzzleOf(d); return { ...p, par }; }
      if (par > (best ? best.par : -1)) best = { ...puzzleOf(d), par };
      if (par >= score) score = par; else continue;
      const next = mutate(d), np = parOf(next); if (np >= score) { d = next; score = np; }
    }
  }
  return best;
}

if (process.argv[1] && process.argv[1].endsWith('blockout.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 6);
  for (let seed = from; seed <= to; seed++) {
    const t0 = Date.now(), b = generate(seed), g = new Array(b.size * b.size).fill('.'); let nextCh = 65;
    b.shapes.forEach((s, i) => { const ch = s.isTarget ? 'X' : String.fromCharCode(nextCh++); cellsOf(b.size, s, b.start[i]).forEach((c) => { g[c] = ch; }); });
    console.log(`seed ${seed}: ${b.shapes.length} pieces, shortest ${b.par} moves (${Date.now() - t0} ms)`);
    for (let r = 0; r < b.size; r++) console.log('   ' + g.slice(r * b.size, r * b.size + b.size).join(' '));
  }
}
