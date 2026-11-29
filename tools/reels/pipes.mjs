// Pipes: the app's generator and solver (PipesGenerator.kt) in JS, to pick a hard board for the reel and to play its cheapest solution.
// A tile is a number 0..15 (north 1, east 2, south 4, west 8); a tap turns a tile a quarter clockwise; the board is won when no tile has an open end.
// The app's hard level is a 5 x 5 board whose fewest taps are at least 40 (the "Fewest N" chip). There is no water in the app: the rule is "no open ends".
//   node pipes.mjs search [from] [to]    hard boards with their fewest taps
import { mulberry } from './sudoku.mjs';
export const SIZE = 5, HARD_MIN_PAR = 40;
// the reel's board: generate(REEL_SEED) is a hard board (see `node pipes.mjs search`)
export const REEL_SEED = 1;
const N = 1, E = 2, S = 4, W = 8;
export const rotate = (t) => ((t << 1) | (t >> 3)) & 15;

const shuffled = (arr, rand) => { const a = arr.slice(); for (let i = a.length - 1; i > 0; i--) { const j = Math.floor(rand() * (i + 1)); [a[i], a[j]] = [a[j], a[i]]; } return a; };

/** The finished board: a tree over every cell (randomized Kruskal), no cell with more than three pipes. */
function spanningTree(rand, size) {
  const cells = size * size;
  for (;;) {
    const edges = [];
    for (let c = 0; c < cells; c++) { if (c % size < size - 1) edges.push([c, c + 1]); if (Math.floor(c / size) < size - 1) edges.push([c, c + size]); }
    const parent = [...Array(cells).keys()], pipes = new Array(cells).fill(0), degree = new Array(cells).fill(0);
    const find = (x) => { while (parent[x] !== x) x = parent[x]; return x; };
    let joined = 0;
    for (const [a, b] of shuffled(edges, rand)) {
      if (degree[a] >= 3 || degree[b] >= 3) continue;
      const ra = find(a), rb = find(b); if (ra === rb) continue;
      parent[ra] = rb;
      if (b === a + 1) { pipes[a] |= E; pipes[b] |= W; } else { pipes[a] |= S; pipes[b] |= N; }
      degree[a]++; degree[b]++; joined++;
    }
    if (joined === cells - 1) return pipes;
  }
}

/** For every tile, the sides that meet an open side of the neighbor (the others are open ends). */
export function matched(tiles, size) {
  return tiles.map((t, c) => {
    const r = Math.floor(c / size), k = c % size; let m = 0;
    if (t & N && r > 0 && tiles[c - size] & S) m |= N;
    if (t & S && r < size - 1 && tiles[c + size] & N) m |= S;
    if (t & E && k < size - 1 && tiles[c + 1] & W) m |= E;
    if (t & W && k > 0 && tiles[c - 1] & E) m |= W;
    return m;
  });
}
export const isSolved = (tiles, size) => { const m = matched(tiles, size); return tiles.every((t, c) => m[c] === t); };

/** Quarter turns for every tile in the cheapest arrangement that leaves no open end (the app's search, tile by tile and row by row), or null. */
export function solve(start, size) {
  const cells = start.length, placed = new Array(cells).fill(0), turned = new Array(cells).fill(0);
  let best = null, bestCost = Infinity;
  const place = (cell, cost) => {
    if (cost >= bestCost) return;
    if (cell === cells) { bestCost = cost; best = turned.slice(); return; }
    const row = Math.floor(cell / size), col = cell % size, tried = [];
    let tile = start[cell];
    for (let turns = 0; turns < 4; turns++) {
      if (!tried.includes(tile)) {
        tried.push(tile);
        const west = col > 0 && (placed[cell - 1] & E) !== 0, north = row > 0 && (placed[cell - size] & S) !== 0;
        const fits = ((tile & W) !== 0) === west && ((tile & N) !== 0) === north && (col < size - 1 || !(tile & E)) && (row < size - 1 || !(tile & S));
        if (fits) { placed[cell] = tile; turned[cell] = turns; place(cell + 1, cost + turns); }
      }
      tile = rotate(tile);
    }
  };
  place(0, 0);
  return best;
}

/** The app's algorithm (the seed only decides the board here: mulberry instead of Kotlin's Random). */
export function generate(seed, size = SIZE, minPar = HARD_MIN_PAR) {
  const rand = mulberry(seed);
  for (let i = 0; i < 1000; i++) {
    const solved = spanningTree(rand, size), start = solved.map((t) => { let x = t; for (let k = Math.floor(rand() * 4); k > 0; k--) x = rotate(x); return x; });
    const turns = solve(start, size), par = turns.reduce((a, b) => a + b, 0);
    if (par >= minPar || i === 999) return { start, turns, par, size };
  }
}

if (process.argv[1] && process.argv[1].endsWith('pipes.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 20);
  for (let seed = from; seed <= to; seed++) {
    const b = generate(seed), tilesToTurn = b.turns.filter((x) => x > 0).length;
    console.log(`seed ${seed}: fewest ${b.par} taps, ${tilesToTurn} tiles to turn, turns ${b.turns.join('')}`);
  }
}
