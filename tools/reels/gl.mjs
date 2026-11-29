// Greater / Less (Futoshiki): the app's rules (GlRules.kt), solver (GlSolver.kt) and generator (GlGenerator.kt) in JS, to pick a real board and fill it by the rules alone.
// The player taps a cell (it is selected) and then a number key; the same key again empties the cell. Signs: LESS (1) the cell is the smaller one of the two, MORE (2) the cell is the bigger one.
//   node gl.mjs search [from] [to]    boards of the easy level (4 x 4, 2 given, 5 signs)
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 4, N = 4, GIVEN = 2, SIGNS = 5;
export const LESS = 1, MORE = 2;

export const lines = (n) => [...Array(n)].map((_, r) => [...Array(n)].map((_, c) => r * n + c)).concat([...Array(n)].map((_, c) => [...Array(n)].map((_, r) => r * n + c)));
export const breaks = (sign, a, b) => a > 0 && b > 0 && (sign === LESS ? a >= b : sign === MORE ? a <= b : false);
export function links(p) { const n = p.n, out = []; for (let c = 0; c < n * n; c++) { if (p.right[c] > 0) out.push([c, c + 1, p.right[c]]); if (p.down[c] > 0) out.push([c, c + n, p.down[c]]); } return out; }
export function conflicts(p, grid) {
  const out = new Set();
  for (const line of lines(p.n)) for (let i = 0; i < line.length; i++) for (let j = i + 1; j < line.length; j++) if (grid[line[i]] > 0 && grid[line[i]] === grid[line[j]]) { out.add(line[i]); out.add(line[j]); }
  for (const [a, b, s] of links(p)) if (breaks(s, grid[a], grid[b])) { out.add(a); out.add(b); }
  return out;
}
export const isSolved = (p, grid) => grid.every((v) => v > 0) && conflicts(p, grid).size === 0;

const all = (n) => (1 << (n + 1)) - 2, single = (s) => s !== 0 && (s & (s - 1)) === 0, valueOf = (s) => (single(s) ? 31 - Math.clz32(s) : 0);
export const setsOf = (p, grid = p.given) => grid.map((v) => (v > 0 ? 1 << v : all(p.n)));
/** Prunes the sets the way the app does. `waves` (optional) gets, after every full pass, the cells that became a single number in it. */
export function propagate(p, sets, waves) {
  const n = p.n, ls = lines(n), lk = links(p);
  for (;;) {
    let changed = false;
    for (let cell = 0; cell < sets.length; cell++) {
      const set = sets[cell]; if (set === 0) return false; if (!single(set)) continue;
      const row = Math.floor(cell / n), col = cell % n;
      for (let k = 0; k < n; k++) {
        const inRow = row * n + k, inCol = k * n + col;
        if (inRow !== cell && (sets[inRow] & set)) { sets[inRow] &= ~set; if (sets[inRow] === 0) return false; changed = true; }
        if (inCol !== cell && (sets[inCol] & set)) { sets[inCol] &= ~set; if (sets[inCol] === 0) return false; changed = true; }
      }
    }
    for (const line of ls) for (let v = 1; v <= n; v++) {
      let count = 0, at = -1; for (const c of line) if (sets[c] & (1 << v)) { count++; at = c; }
      if (count === 0) return false;
      if (count === 1 && sets[at] !== (1 << v)) { sets[at] &= 1 << v; changed = true; }
    }
    for (const [a, b, sign] of lk) {
      const small = sign === LESS ? a : b, big = sign === LESS ? b : a;
      if (sets[small] === 0 || sets[big] === 0) return false;
      const top = 31 - Math.clz32(sets[big]), trimmedSmall = sets[small] & ((1 << top) - 1);
      if (trimmedSmall !== sets[small]) { sets[small] = trimmedSmall; changed = true; }
      if (trimmedSmall === 0) return false;
      const bottom = 31 - Math.clz32(sets[small] & -sets[small]), trimmedBig = sets[big] & ~((1 << (bottom + 1)) - 1);
      if (trimmedBig !== sets[big]) { sets[big] = trimmedBig; changed = true; }
      if (trimmedBig === 0) return false;
    }
    if (waves) waves.push(sets.map((s, i) => (single(s) ? i : -1)).filter((i) => i >= 0));
    if (!changed) return true;
  }
}
export function refine(p, sets, lookahead) {
  if (!propagate(p, sets)) return false; if (!lookahead) return true;
  let progress = true;
  while (progress) { progress = false; for (let c = 0; c < sets.length; c++) { if (single(sets[c])) continue; for (let v = 1; v <= p.n; v++) { if (!(sets[c] & (1 << v))) continue; const t = sets.slice(); t[c] = 1 << v; if (!propagate(p, t)) { sets[c] &= ~(1 << v); if (sets[c] === 0 || !propagate(p, sets)) return false; progress = true; } } } }
  return true;
}
export function solveByLogic(p, lookahead) { const sets = setsOf(p); if (!refine(p, sets, lookahead)) return null; const g = sets.map(valueOf); return g.every((v) => v > 0) ? g : null; }
export function solutions(p, limit) {
  const found = [];
  const rec = (sets) => {
    if (found.length >= limit) return; if (!propagate(p, sets)) return;
    let pick = -1; for (let c = 0; c < sets.length; c++) { if (single(sets[c])) continue; if (pick < 0 || bits(sets[c]) < bits(sets[pick])) pick = c; }
    if (pick < 0) { found.push(sets.map(valueOf)); return; }
    for (let v = 1; v <= p.n; v++) if (sets[pick] & (1 << v)) { const next = sets.slice(); next[pick] = 1 << v; rec(next); }
  };
  rec(setsOf(p)); return found;
}
const bits = (x) => { let c = 0; while (x) { c += x & 1; x >>= 1; } return c; };

/** The app's generator for the easy level (the seed only decides the board here: mulberry instead of Kotlin's Random). */
export function generate(seed, n = N, givenKeep = GIVEN, signsKeep = SIGNS, lookahead = false) {
  const rand = mulberry(seed), shuffle = (a) => { for (let i = a.length - 1; i > 0; i--) { const j = Math.floor(rand() * (i + 1)); [a[i], a[j]] = [a[j], a[i]]; } return a; };
  const grid = new Array(n * n).fill(0);
  const rec = (cell) => { if (cell === n * n) return true; const row = Math.floor(cell / n), col = cell % n; for (const v of shuffle([...Array(n)].map((_, i) => i + 1))) { if ([...Array(col)].some((_, k) => grid[row * n + k] === v) || [...Array(row)].some((_, k) => grid[k * n + col] === v)) continue; grid[cell] = v; if (rec(cell + 1)) return true; } grid[cell] = 0; return false; };
  if (!rec(0)) throw new Error('no square');
  const solution = grid.slice(), given = solution.slice();
  const sign = (a, b) => (a < b ? LESS : MORE);
  const right = solution.map((v, c) => (c % n < n - 1 ? sign(v, solution[c + 1]) : 0)), down = solution.map((v, c) => (Math.floor(c / n) < n - 1 ? sign(v, solution[c + n]) : 0));
  let givenLeft = n * n, signsLeft = right.filter((x) => x > 0).length + down.filter((x) => x > 0).length;
  const items = []; for (let c = 0; c < n * n; c++) { items.push([0, c]); if (right[c] > 0) items.push([1, c]); if (down[c] > 0) items.push([2, c]); }
  shuffle(items);
  for (const [kind, cell] of items) {
    if (givenLeft <= givenKeep && signsLeft <= signsKeep) break;
    if (kind === 0 && givenLeft <= givenKeep) continue;
    if (kind !== 0 && signsLeft <= signsKeep) continue;
    const arr = kind === 0 ? given : kind === 1 ? right : down, old = arr[cell]; arr[cell] = 0;
    if (solveByLogic({ n, given, right, down }, lookahead)) { if (kind === 0) givenLeft--; else signsLeft--; } else arr[cell] = old;
  }
  return { n, given, right, down, solution };
}
/** The way a player does it: the cells the rules settle, wave after wave (reading order inside a wave). Returns [cell...] for the cells that are not given. */
export function playOrder(p) {
  const sets = setsOf(p), waves = [];
  if (!propagate(p, sets, waves)) throw new Error('board breaks');
  const grid = sets.map(valueOf); if (!isSolved(p, grid)) throw new Error('rules alone do not fill the board');
  const done = new Set(p.given.map((v, i) => (v > 0 ? i : -1)).filter((i) => i >= 0)), order = [];
  for (const w of waves) for (const c of w.sort((a, b) => a - b)) if (!done.has(c)) { done.add(c); order.push(c); }
  if (order.length !== p.given.filter((v) => v === 0).length) throw new Error('order incomplete');
  return { order, solution: grid };
}

if (process.argv[1] && process.argv[1].endsWith('gl.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 15);
  for (let seed = from; seed <= to; seed++) {
    const p = generate(seed), { order } = playOrder(p), uniq = solutions(p, 2).length;
    console.log(`seed ${seed}: given ${p.given.filter((v) => v > 0).length}, signs ${links(p).length}, ${order.length} to fill, solutions ${uniq}, order ${order.join(',')}`);
  }
}
