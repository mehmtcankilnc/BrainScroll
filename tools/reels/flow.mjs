// Color Flow: the app's rules (FlowGame.kt), generator (FlowGenerator.kt, the Hard level) and solver (FlowSolver.kt) in JS, to pick a real hard board for the reel.
// A board has dots in pairs; the player joins the two dots of every colour with a path (cells that touch by a side), the paths never share a cell, and together they cover EVERY cell.
// Hard: 7 x 7, 6..7 colours. The generator cuts the square into winding paths and keeps a board with exactly ONE solution (the solver checks it).
//   node flow.mjs search [from] [to]    hard boards with exactly one solution
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 6;                    // 7 x 7, 7 colours, exactly one solution (the search ran to the end)
const SHAPE = { size: 7, minColors: 6, maxColors: 7 };

const neighborsOf = (n) => Array.from({ length: n * n }, (_, c) => { const r = Math.floor(c / n), k = c % n, a = []; if (r > 0) a.push(c - n); if (r < n - 1) a.push(c + n); if (k > 0) a.push(c - 1); if (k < n - 1) a.push(c + 1); return a; });

/** The app's search: the colours one after the other (the dots closest first), every path over free cells, a cell no path could still pass cuts the branch. */
export function search(n, pairs, limit, nodeLimit = 150000) {
  const cells = n * n, nb = neighborsOf(n);
  const order = pairs.map((_, i) => i).sort((x, y) => (Math.abs(Math.floor(pairs[x][0] / n) - Math.floor(pairs[x][1] / n)) + Math.abs((pairs[x][0] % n) - (pairs[x][1] % n))) - (Math.abs(Math.floor(pairs[y][0] / n) - Math.floor(pairs[y][1] / n)) + Math.abs((pairs[y][0] % n) - (pairs[y][1] % n))));
  const taken = new Array(cells).fill(false), open = new Array(cells).fill(false);
  for (const [a, b] of pairs) { taken[a] = taken[b] = true; open[a] = open[b] = true; }
  const paths = pairs.map(() => []), found = []; let nodes = 0, ranOut = false;
  const dead = () => { for (let c = 0; c < cells; c++) { if (taken[c]) continue; let room = 0; for (const x of nb[c]) if (!taken[x] || open[x]) room++; if (room < 2) return true; } return false; };
  const stop = () => found.length >= limit || ranOut;
  const solveColor = (idx) => {
    if (stop()) return;
    if (idx === order.length) { if (taken.every(Boolean)) found.push(paths.map((p) => p.slice())); return; }
    const color = order[idx], [start, goal] = pairs[color], path = paths[color]; path.length = 0; path.push(start);
    const extend = () => {
      if (++nodes > nodeLimit) { ranOut = true; return; }
      const head = path[path.length - 1];
      for (const x of nb[head]) {
        if (x === goal) { path.push(x); open[head] = false; open[goal] = false; if (!dead()) solveColor(idx + 1); open[head] = true; open[goal] = true; path.pop(); }
        else if (!taken[x]) { taken[x] = true; path.push(x); open[head] = false; open[x] = true; if (!dead()) extend(); open[x] = false; open[head] = true; path.pop(); taken[x] = false; }
        if (stop()) return;
      }
    };
    extend(); path.length = 0;
  };
  solveColor(0);
  return { solutions: found, complete: !ranOut };
}

/** The square cut into paths with no cell left over, or null (stuck, too few or too many colours). */
function cut(rand, shape) {
  const n = shape.size, cells = n * n, free = new Array(cells).fill(true), nb = neighborsOf(n), int = (k) => Math.floor(rand() * k), pick = (a) => a[int(a.length)];
  const fn = (c) => nb[c].filter((x) => free[x]).length, minLen = 3, maxLen = Math.floor(cells / shape.minColors) + 3, paths = []; let left = cells;
  while (left > 0) {
    const cand = [...Array(cells).keys()].filter((c) => free[c]), fewest = Math.min(...cand.map(fn)), start = pick(cand.filter((c) => fn(c) === fewest));
    const wanted = minLen + int(maxLen - minLen + 1), path = [start]; free[start] = false; left--;
    while (path.length < wanted) {
      const opts = nb[path[path.length - 1]].filter((x) => free[x]); if (!opts.length) break;
      let next; if (int(10) < 7) { const least = Math.min(...opts.map(fn)); next = pick(opts.filter((x) => fn(x) === least)); } else next = pick(opts);
      free[next] = false; left--; path.push(next);
    }
    if (path.length < minLen) return null;
    paths.push(path); if (paths.length > shape.maxColors) return null;
  }
  return paths.length >= shape.minColors && paths.length <= shape.maxColors ? paths : null;
}

/** The app's algorithm (the seed only decides the board here: mulberry instead of Kotlin's Random). `unique` is true when the search ran to the end and found exactly one solution. */
export function generate(seed, shape = SHAPE) {
  const rand = mulberry(seed); let first = null, tries = 0;
  for (let i = 0; i < 400; i++) {
    const paths = cut(rand, shape); if (!paths) continue;
    const board = { size: shape.size, pairs: paths.map((p) => [p[0], p[p.length - 1]]), solution: paths };
    if (!first) first = board;
    const s = search(shape.size, board.pairs, 2, 60000);
    if (s.complete && s.solutions.length === 1) return { ...board, unique: true };
    if (++tries >= 300) return { ...first, unique: false };
  }
  return first ? { ...first, unique: false } : null;
}

if (process.argv[1] && process.argv[1].endsWith('flow.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 8);
  for (let seed = from; seed <= to; seed++) {
    const b = generate(seed), n = b.size, g = new Array(n * n).fill('.'); b.pairs.forEach(([x, y], i) => { g[x] = g[y] = String.fromCharCode(65 + i); });
    console.log(`seed ${seed}: ${b.pairs.length} colours, unique ${b.unique}, path lengths ${b.solution.map((p) => p.length).join(',')}`);
    for (let r = 0; r < n; r++) console.log('   ' + g.slice(r * n, r * n + n).join(' '));
  }
}
