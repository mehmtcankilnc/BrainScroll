// Lamps (Akari): the app's rules (LampRules.kt), solver (LampSolver.kt) and generator (LampGenerator.kt) in JS, to pick a real board and play it by the rules alone.
// A tap on a white cell goes empty, lamp, dot, empty... The board is won when every white cell is lit, no two lamps see each other and every wall number is right.
//   node lamps.mjs search [from] [to]    boards of the medium level (7 x 7, 10 walls, 6 numbers)
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 5, N = 7, WALLS = 10, NUMBERS = 6;
export const WHITE = -1, BLANK = 5, UNKNOWN = 0, LAMP = 1, NONE = 2;

export function makePuzzle(n, cells) {
  const white = cells.map((v, i) => (v === WHITE ? i : -1)).filter((i) => i >= 0), cache = [];
  const isWall = (c) => cells[c] !== WHITE, numberAt = (c) => (cells[c] >= 0 && cells[c] <= 4 ? cells[c] : -1);
  const neighbours = (c) => { const col = c % n, row = Math.floor(c / n), out = []; if (row > 0) out.push(c - n); if (row < n - 1) out.push(c + n); if (col > 0) out.push(c - 1); if (col < n - 1) out.push(c + 1); return out; };
  const seenFrom = (c) => {
    if (cache[c]) return cache[c];
    const out = [], col = c % n, row = Math.floor(c / n);
    for (const [dr, dc] of [[-1, 0], [1, 0], [0, -1], [0, 1]]) { let r = row + dr, k = col + dc; while (r >= 0 && r < n && k >= 0 && k < n && cells[r * n + k] === WHITE) { out.push(r * n + k); r += dr; k += dc; } }
    return (cache[c] = out);
  };
  return { n, cells, white, isWall, numberAt, neighbours, seenFrom };
}
export function lit(p, lamps) { const out = new Array(lamps.length).fill(false); lamps.forEach((l, c) => { if (l) { out[c] = true; p.seenFrom(c).forEach((s) => { out[s] = true; }); } }); return out; }
export function clashing(p, lamps) { const out = new Set(); lamps.forEach((l, c) => { if (l) p.seenFrom(c).forEach((s) => { if (lamps[s]) { out.add(c); out.add(s); } }); }); return out; }
export const lampsAround = (p, lamps, wall) => p.neighbours(wall).filter((x) => lamps[x]).length;
export function overfull(p, lamps) { return new Set(p.cells.map((_, i) => i).filter((i) => p.numberAt(i) >= 0 && lampsAround(p, lamps, i) > p.numberAt(i))); }
export function satisfied(p, lamps) { return new Set(p.cells.map((_, i) => i).filter((i) => p.numberAt(i) >= 0 && lampsAround(p, lamps, i) === p.numberAt(i))); }
export function isSolved(p, lamps) {
  if (lamps.some((l, c) => l && p.isWall(c))) return false;
  const l = lit(p, lamps); if (p.white.some((c) => !l[c])) return false;
  if (clashing(p, lamps).size) return false;
  return p.cells.every((_, i) => p.numberAt(i) < 0 || lampsAround(p, lamps, i) === p.numberAt(i));
}

export function contradiction(p, st) {
  for (const c of p.white) if (st[c] === LAMP && p.seenFrom(c).some((s) => st[s] === LAMP)) return true;
  for (const c of p.white) { if (st[c] === LAMP || p.seenFrom(c).some((s) => st[s] === LAMP)) continue; if (st[c] === NONE && p.seenFrom(c).every((s) => st[s] !== UNKNOWN)) return true; }
  for (let w = 0; w < p.cells.length; w++) {
    const number = p.numberAt(w); if (number < 0) continue;
    const around = p.neighbours(w).filter((x) => !p.isWall(x)), lamps = around.filter((x) => st[x] === LAMP).length, open = around.filter((x) => st[x] === UNKNOWN).length;
    if (lamps > number || lamps + open < number) return true;
  }
  return false;
}
/** What the rules force now: {cell, value (LAMP or NONE), rule, evidence}. Rules: LIT 0, ONLY_SELF 1, ONLY_OTHER 2, WALL_FULL 3, WALL_NEEDS 4. */
export function forcedWhy(p, st) {
  const out = new Map();
  for (const c of p.white) if (st[c] === LAMP) for (const s of p.seenFrom(c)) if (st[s] === UNKNOWN) out.set(s, { cell: s, value: NONE, rule: 0, evidence: c });
  for (const c of p.white) {
    if (st[c] === LAMP || p.seenFrom(c).some((s) => st[s] === LAMP)) continue;
    const cand = []; if (st[c] === UNKNOWN) cand.push(c); for (const s of p.seenFrom(c)) if (st[s] === UNKNOWN) cand.push(s);
    if (cand.length === 1) out.set(cand[0], { cell: cand[0], value: LAMP, rule: cand[0] === c ? 1 : 2, evidence: c });
  }
  for (let w = 0; w < p.cells.length; w++) {
    const number = p.numberAt(w); if (number < 0) continue;
    const around = p.neighbours(w).filter((x) => !p.isWall(x)), lamps = around.filter((x) => st[x] === LAMP).length, open = around.filter((x) => st[x] === UNKNOWN);
    if (!open.length) continue;
    if (lamps === number) open.forEach((c) => out.set(c, { cell: c, value: NONE, rule: 3, evidence: w }));
    else if (lamps + open.length === number) open.forEach((c) => out.set(c, { cell: c, value: LAMP, rule: 4, evidence: w }));
  }
  return [...out.values()];
}
export function propagate(p, st) {
  for (;;) {
    if (contradiction(p, st)) return false;
    const forced = forcedWhy(p, st); if (!forced.length) return true;
    for (const f of forced) { if (st[f.cell] !== UNKNOWN && st[f.cell] !== f.value) return false; st[f.cell] = f.value; }
  }
}
export function solveByLogic(p, lookahead) {
  const st = new Array(p.n * p.n).fill(UNKNOWN);
  for (;;) {
    if (!propagate(p, st)) return null;
    const open = p.white.filter((c) => st[c] === UNKNOWN);
    if (!open.length) { const lamps = st.map((v) => v === LAMP); return isSolved(p, lamps) ? lamps : null; }
    if (!lookahead) return null;
    let progress = false;
    for (const c of open) {
      if (st[c] !== UNKNOWN) continue;
      const a = st.slice(); a[c] = LAMP; const b = st.slice(); b[c] = NONE;
      const lf = !propagate(p, a), nf = !propagate(p, b);
      if (lf && nf) return null;
      if (lf || nf) { st[c] = lf ? NONE : LAMP; progress = true; if (!propagate(p, st)) return null; }
    }
    if (!progress) return null;
  }
}
export function solutions(p, limit) {
  const found = [];
  const rec = (st) => {
    if (found.length >= limit) return; if (!propagate(p, st)) return;
    const next = p.white.find((c) => st[c] === UNKNOWN);
    if (next === undefined) { const lamps = st.map((v) => v === LAMP); if (isSolved(p, lamps)) found.push(lamps); return; }
    for (const ch of [LAMP, NONE]) { const copy = st.slice(); copy[next] = ch; rec(copy); }
  };
  rec(new Array(p.n * p.n).fill(UNKNOWN)); return found;
}
/** The app's generator for the medium level (the seed only decides the board here: mulberry instead of Kotlin's Random). */
export function generate(seed, n = N, walls = WALLS, numbers = NUMBERS, lookahead = false) {
  const rand = mulberry(seed), shuffle = (a) => { for (let i = a.length - 1; i > 0; i--) { const j = Math.floor(rand() * (i + 1)); [a[i], a[j]] = [a[j], a[i]]; } return a; };
  for (let attempt = 0; attempt < 5000; attempt++) {
    const cells = new Array(n * n).fill(WHITE);
    shuffle([...Array(n * n).keys()]).slice(0, walls).forEach((w) => { cells[w] = BLANK; });
    const bare = makePuzzle(n, cells.slice()); if (!bare.white.length) continue;
    const lamps = new Array(n * n).fill(false), lt = new Array(n * n).fill(false);
    for (const c of shuffle(bare.white.slice())) { if (lt[c]) continue; lamps[c] = true; lt[c] = true; bare.seenFrom(c).forEach((s) => { lt[s] = true; }); }
    for (let w = 0; w < n * n; w++) if (cells[w] !== WHITE) cells[w] = bare.neighbours(w).filter((x) => lamps[x]).length;
    let puzzle = makePuzzle(n, cells.slice()); if (!solveByLogic(puzzle, lookahead)) continue;
    let numbered = cells.map((v, i) => (v >= 0 && v <= 4 ? i : -1)).filter((i) => i >= 0);
    for (const w of shuffle(numbered.slice())) {
      if (numbered.length <= numbers) break;
      const number = cells[w]; cells[w] = BLANK;
      const fewer = makePuzzle(n, cells.slice());
      if (solveByLogic(fewer, lookahead)) { puzzle = fewer; numbered = numbered.filter((x) => x !== w); } else cells[w] = number;
    }
    return puzzle;
  }
  throw new Error('no board');
}
/** The way a player does it: rounds of what the rules force; every lamp the rules put is one tap (reading order inside a round). Returns [{cell, rule, evidence}]. */
export function playOrder(p) {
  const st = new Array(p.n * p.n).fill(UNKNOWN), lampsOut = [];
  for (;;) {
    const forced = forcedWhy(p, st); if (!forced.length) break;
    forced.sort((a, b) => a.cell - b.cell);
    for (const f of forced) { st[f.cell] = f.value; if (f.value === LAMP) lampsOut.push(f); }
    if (contradiction(p, st)) throw new Error('a rule broken while playing');
  }
  const lamps = st.map((v) => v === LAMP);
  if (!isSolved(p, lamps)) throw new Error('rules alone do not light the board');
  return lampsOut;
}

if (process.argv[1] && process.argv[1].endsWith('lamps.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 15);
  for (let seed = from; seed <= to; seed++) {
    const p = generate(seed), order = playOrder(p), numbers = p.cells.filter((v) => v >= 0 && v <= 4).length;
    console.log(`seed ${seed}: ${p.white.length} white, ${order.length} lamps, ${numbers} numbers, rules of the lamps ${order.map((o) => o.rule).join('')}`);
  }
}
