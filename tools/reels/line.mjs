// One Line (the daily puzzle): the app's generator (LineGenerator.kt), solver (LineSolver.kt), SplitMix64 and weekly sizes (LineSchedule.kt) in JS.
// The seed of a day is dayIndex xor 0x4C494E45 and the size grows through the week: Mon-Wed 5x5, Thu-Fri 6x6, Sat-Sun 7x7. So everyone gets the SAME board on a day.
// A board has exactly ONE line that starts on number 1, passes the numbers in order, fills every square and ends on the last number.
//   node line.mjs search [fromDay] [toDay]    boards of a day
const M = (1n << 64n) - 1n, GAMMA = 0x9E3779B97F4A7C15n, MIX1 = 0xBF58476D1CE4E5B9n, MIX2 = 0x94D049BB133111EBn;
class SplitMix64 {
  constructor(seed) { this.s = BigInt.asUintN(64, BigInt(seed)); }
  nextLong() { this.s = (this.s + GAMMA) & M; let z = this.s; z = ((z ^ (z >> 30n)) * MIX1) & M; z = ((z ^ (z >> 27n)) * MIX2) & M; return z ^ (z >> 31n); }   // unsigned 64 bit
  nextInt(bound) { return Number((this.nextLong() >> 1n) % BigInt(bound)); }
  nextBoolean() { return (this.nextLong() >> 63n) === 1n; }                          // nextLong() < 0
}
const SEED_SALT = 0x4C494E45n;
export const weekday = (day) => (((day + 3) % 7) + 7) % 7;                          // 0 Monday ... 6 Sunday
export const specFor = (day) => { const w = weekday(day); return w <= 2 ? { size: 5, checkpoints: 4 } : w <= 4 ? { size: 6, checkpoints: 5 } : { size: 7, checkpoints: 6 }; };

// ---- the solver: depth-first search with the app's pruning ----
function search(size, cps, limit, prefix = []) {
  const cells = size * size, last = cps.length, finalCell = cps[cps.length - 1];
  const number = new Array(cells).fill(0); cps.forEach((c, i) => { number[c] = i + 1; });
  const neighbors = [...Array(cells)].map((_, c) => { const r = Math.floor(c / size), k = c % size, a = []; if (r > 0) a.push(c - size); if (k > 0) a.push(c - 1); if (k < size - 1) a.push(c + 1); if (r < size - 1) a.push(c + size); return a; });
  const visited = new Array(cells).fill(false), path = new Array(cells).fill(0), stamp = new Array(cells).fill(0);
  let stampValue = 0, found = 0, first = null;
  const dist = (a, b) => Math.abs(Math.floor(a / size) - Math.floor(b / size)) + Math.abs((a % size) - (b % size));
  const canEnter = (cell, depth, reached) => { const n = number[cell]; return n === 0 || (n === reached + 1 && (n < last || depth === cells - 1)); };
  function feasible(head, depth, reached) {
    const free = cells - depth; let steps = 0, from = head;
    for (let i = reached; i < last; i++) { steps += dist(from, cps[i]); from = cps[i]; }
    if (steps > free) return false;
    if ((dist(head, finalCell) - free) % 2 !== 0) return false;
    stampValue++; const stack = []; let reachable = 0, ends = 0;
    for (const s of neighbors[head]) if (!visited[s] && stamp[s] !== stampValue) { stamp[s] = stampValue; stack.push(s); }
    while (stack.length) {
      const cell = stack.pop(); reachable++; let ways = 0;
      for (const nx of neighbors[cell]) { if (!visited[nx]) { ways++; if (stamp[nx] !== stampValue) { stamp[nx] = stampValue; stack.push(nx); } } else if (nx === head) ways++; }
      if (ways <= 1) { if (ways === 0 || cell !== finalCell || ++ends > 1) return false; }
    }
    return reachable === free;
  }
  function walk(head, depth, reached) {
    if (depth === cells) { found++; if (!first) first = path.slice(); return; }
    if (!feasible(head, depth, reached)) return;
    for (const nx of neighbors[head]) {
      if (visited[nx] || !canEnter(nx, depth, reached)) continue;
      visited[nx] = true; path[depth] = nx; walk(nx, depth + 1, number[nx] > 0 ? reached + 1 : reached); visited[nx] = false;
      if (found >= limit) return;
    }
  }
  let depth = 0, reached = 0, ok = true;
  for (const cell of prefix) {
    const valid = depth === 0 ? cell === cps[0] : (!visited[cell] && neighbors[path[depth - 1]].includes(cell) && canEnter(cell, depth, reached));
    if (!valid) { ok = false; break; }
    visited[cell] = true; path[depth++] = cell; if (number[cell] > 0) reached++;
  }
  if (ok) { if (depth === 0) { visited[cps[0]] = true; path[0] = cps[0]; depth = 1; reached = 1; } walk(path[depth - 1], depth, reached); }
  return { found, first };
}
export const count = (size, cps, limit = 2) => search(size, cps, limit).found;
export const solve = (size, cps) => search(size, cps, 1).first;

// ---- the generator ----
function randomPath(rand, size) {
  const cells = size * size;
  let path = [...Array(cells)].map((_, i) => { const r = Math.floor(i / size), k = i % size; return r * size + (r % 2 === 0 ? k : size - 1 - k); });
  const position = new Array(cells).fill(0);
  for (let rep = 0; rep < cells * 30; rep++) {
    if (rand.nextBoolean()) path = path.slice().reverse();
    path.forEach((c, i) => { position[c] = i; });
    const end = path[cells - 1], row = Math.floor(end / size), col = end % size, options = [];
    if (row > 0) options.push(end - size); if (col > 0) options.push(end - 1); if (col < size - 1) options.push(end + 1); if (row < size - 1) options.push(end + size);
    const neighbor = options[rand.nextInt(options.length)], index = position[neighbor];
    if (index < cells - 2) { const turned = path.slice(); for (let i = index + 1; i < cells; i++) turned[i] = path[cells - 1 - (i - index - 1)]; path = turned; }
  }
  return path;
}
function minimal(rand, size, path, chosen) {
  const kept = new Set(chosen), order = [...chosen].filter((i) => i !== 0 && i !== path.length - 1);
  for (let i = order.length - 1; i >= 0; i--) { const j = rand.nextInt(i + 1); [order[i], order[j]] = [order[j], order[i]]; }
  for (const index of order) {
    kept.delete(index);
    const cps = [...kept].sort((a, b) => a - b).map((i) => path[i]);
    if (count(size, cps, 2) !== 1) kept.add(index);
  }
  return [...kept].sort((a, b) => a - b).map((i) => path[i]);
}
export function generate(seed, size, checkpoints) {
  const rand = new SplitMix64(seed), cells = size * size, cap = cells;
  for (let attempt = 0; attempt < 200; attempt++) {
    const path = randomPath(rand, size), chosen = new Set([0, cells - 1]);
    while (chosen.size < checkpoints) chosen.add(1 + rand.nextInt(cells - 2));
    for (;;) {
      const cps = [...chosen].sort((a, b) => a - b).map((i) => path[i]);
      if (count(size, cps, 2) === 1) return { size, checkpoints: minimal(rand, size, path, chosen), solution: path };
      if (chosen.size >= cap) break;
      let best = -1, bestLines = Infinity;
      for (let t = 0; t < 6; t++) {
        const index = 1 + rand.nextInt(cells - 2); if (chosen.has(index)) continue;
        const tried = [...chosen, index].sort((a, b) => a - b).map((i) => path[i]), left = count(size, tried, 30);
        if (left < bestLines) { best = index; bestLines = left; }
      }
      if (best >= 0) chosen.add(best);
    }
  }
  throw new Error('no board');
}
export const boardOfDay = (day) => { const s = specFor(day); return generate(BigInt(day) ^ SEED_SALT, s.size, s.checkpoints); };

if (process.argv[1] && process.argv[1].endsWith('line.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 20736), to = +(process.argv[4] || 20750);
  for (let day = from; day <= to; day++) {
    const w = weekday(day); if (specFor(day).size < 6) continue;
    const b = boardOfDay(day), n = b.size, grid = new Array(n * n).fill('.'); b.checkpoints.forEach((c, i) => { grid[c] = String(i + 1); });
    console.log(`day ${day} (weekday ${w}): ${n}x${n}, ${b.checkpoints.length} numbers, checkpoints ${b.checkpoints.join(',')}`);
    for (let r = 0; r < n; r++) console.log('   ' + grid.slice(r * n, r * n + n).join(' '));
  }
}
