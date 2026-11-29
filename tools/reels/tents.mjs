// Tents: the app's rules (TentsRules.kt), solver (TentsSolver.kt) and generator (TentsGenerator.kt, the Hard level) in JS, to pick a real hard board for the reel.
// Trees are given, and so are the number of tents of every row and column; every tree needs a tent next to it (above, below or beside), no two tents touch (corners too).
// The board has exactly ONE solution. Hard: 7 x 7, 12 tents, and plain reasoning alone does not finish it (the board needs more than that).
//   node tents.mjs search [from] [to]    hard boards
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 2;                    // 7 x 7, 12 tents, exactly one solution; plain reasoning finds 8 of the 12, the rest needs more
export const straight = (n, c) => { const r = Math.floor(c / n), k = c % n, a = []; if (r > 0) a.push(c - n); if (r < n - 1) a.push(c + n); if (k > 0) a.push(c - 1); if (k < n - 1) a.push(c + 1); return a; };
export const touch = (n, a, b) => a !== b && Math.abs(Math.floor(a / n) - Math.floor(b / n)) <= 1 && Math.abs((a % n) - (b % n)) <= 1;
export const rowCounts = (n, tents) => { const x = new Array(n).fill(0); for (const c of tents) x[Math.floor(c / n)]++; return x; };
export const colCounts = (n, tents) => { const x = new Array(n).fill(0); for (const c of tents) x[c % n]++; return x; };

/** Every set of tents that finishes the board, up to `limit`. */
export function solutions(n, trees, rowT, colT, limit = 2) {
  const list = [...trees].sort((a, b) => a - b), found = [], tents = new Set(), rows = new Array(n).fill(0), cols = new Array(n).fill(0);
  const place = (i) => {
    if (found.length >= limit) return;
    if (i === list.length) { if (rows.join() === rowT.join() && cols.join() === colT.join()) found.push(new Set(tents)); return; }
    for (const cell of straight(n, list[i])) {
      if (trees.has(cell) || tents.has(cell)) continue;
      if (rows[Math.floor(cell / n)] >= rowT[Math.floor(cell / n)] || cols[cell % n] >= colT[cell % n]) continue;
      if ([...tents].some((t) => touch(n, t, cell))) continue;
      tents.add(cell); rows[Math.floor(cell / n)]++; cols[cell % n]++;
      place(i + 1);
      tents.delete(cell); rows[Math.floor(cell / n)]--; cols[cell % n]--;
    }
  };
  place(0); return found;
}

/** The tents that follow by plain reasoning (the app's deduce), not counting those in `known`. */
export function deduce(n, trees, rowT, colT, known) {
  const st = new Array(n * n).fill(-1);
  for (let c = 0; c < n * n; c++) if (trees.has(c) || !straight(n, c).some((x) => trees.has(x))) st[c] = 0;
  for (const c of known) st[c] = 1;
  let changed = true; const set = (c, v) => { if (st[c] === -1) { st[c] = v; changed = true; } };
  while (changed) {
    changed = false;
    for (let c = 0; c < n * n; c++) if (st[c] === 1) for (let o = 0; o < n * n; o++) if (touch(n, c, o)) set(o, 0);
    for (let line = 0; line < n; line++) for (const byRow of [true, false]) {
      const cells = [...Array(n).keys()].map((k) => (byRow ? line * n + k : k * n + line)), target = byRow ? rowT[line] : colT[line];
      const have = cells.filter((c) => st[c] === 1).length, unknown = cells.filter((c) => st[c] === -1);
      if (have === target) unknown.forEach((c) => set(c, 0)); else if (have + unknown.length === target) unknown.forEach((c) => set(c, 1));
    }
    for (const tree of trees) { const around = straight(n, tree); if (around.some((c) => st[c] === 1)) continue; const open = around.filter((c) => st[c] === -1); if (open.length === 1) set(open[0], 1); }
  }
  return st.map((v, i) => (v === 1 && !known.has(i) ? i : -1)).filter((i) => i >= 0);
}
export function solvesByLogic(n, trees, rowT, colT, tents) {
  const known = new Set();
  for (;;) { const more = deduce(n, trees, rowT, colT, known); if (!more.length) break; more.forEach((c) => known.add(c)); }
  return known.size === tents.size && [...known].every((c) => tents.has(c));
}

/** The app's algorithm for the hard level (the seed only decides the board here: mulberry instead of Kotlin's Random). */
export function generate(seed, n = 7, count = 12, byLogic = false) {
  const rand = mulberry(seed), int = (k) => Math.floor(rand() * k);
  const shuffled = (a) => { const x = a.slice(); for (let i = x.length - 1; i > 0; i--) { const j = int(i + 1); [x[i], x[j]] = [x[j], x[i]]; } return x; };
  for (let attempt = 0; attempt < 20000; attempt++) {
    const tents = []; for (const c of shuffled([...Array(n * n).keys()])) { if (tents.length === count) break; if (!tents.some((t) => touch(n, t, c))) tents.push(c); }
    if (tents.length < count) continue;
    const trees = new Set(); let ok = true;
    for (const t of shuffled(tents)) { const room = straight(n, t).filter((c) => !tents.includes(c) && !trees.has(c)); if (!room.length) { ok = false; break; } trees.add(room[int(room.length)]); }
    if (!ok) continue;
    const tentSet = new Set(tents), rowT = rowCounts(n, tents), colT = colCounts(n, tents), sols = solutions(n, trees, rowT, colT);
    if (sols.length === 1 && (byLogic === null || solvesByLogic(n, trees, rowT, colT, tentSet) === byLogic)) return { size: n, trees, tents: tentSet, rowT, colT };
  }
  throw new Error('no board');
}

if (process.argv[1] && process.argv[1].endsWith('tents.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 6);
  for (let seed = from; seed <= to; seed++) {
    const b = generate(seed), n = b.size, known = new Set(); let rounds = 0; for (;;) { const m = deduce(n, b.trees, b.rowT, b.colT, known); if (!m.length) break; m.forEach((c) => known.add(c)); rounds++; }
    console.log(`seed ${seed}: rows ${b.rowT.join('')} cols ${b.colT.join('')}  logic finds ${known.size}/12 tents (${rounds} rounds)`);
    for (let r = 0; r < n; r++) console.log('   ' + [...Array(n).keys()].map((k) => { const c = r * n + k; return b.trees.has(c) ? 'T' : b.tents.has(c) ? 'x' : '.'; }).join(' '));
  }
}
