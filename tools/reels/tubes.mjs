// Color tubes: the app's rules (TubesGame.kt) in JS, to pick a hard board for the reel and to find its SHORTEST way out.
//   node tubes.mjs search [from] [to]    boards of the hard level (6 colors of 4, 2 empty tubes) that take the fewest pours
// the reel's board: layout(REEL_SEED) is a hard-level board (6 colors of 4, 2 empty tubes) whose fewest pours are 10 (proved by search)
export const REEL_SEED = 5246;
export const CAP = 4;
export const HARD = { colors: 6, empty: 2 };

export function mulberry(a) { return () => { a |= 0; a = (a + 0x6D2B79F5) | 0; let t = Math.imul(a ^ (a >>> 15), 1 | a); t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t; return ((t ^ (t >>> 14)) >>> 0) / 4294967296; }; }

/** The pour of tube `from` into tube `to` (TubesGame.poured): { tubes, amount, color } or null if it is not allowed. */
export function poured(tubes, from, to) {
  if (from === to) return null;
  const s = tubes[from], t = tubes[to];
  if (!s.length || t.length >= CAP) return null;
  const color = s[s.length - 1];
  if (t.length && t[t.length - 1] !== color) return null;
  if (!t.length && s.every((c) => c === color)) return null;
  let run = 0; for (let i = s.length - 1; i >= 0 && s[i] === color; i--) run++;
  const amount = Math.min(run, CAP - t.length);
  return { tubes: tubes.map((x, i) => (i === from ? x.slice(0, x.length - amount) : i === to ? x.concat(Array(amount).fill(color)) : x)), amount, color };
}
export const isSolved = (tubes) => tubes.every((t) => !t.length || (t.length === CAP && t.every((c) => c === t[0])));
const key = (tubes) => tubes.map((t) => t.join('')).sort().join('|');
/** Runs of one color in a tube beyond the first: every pour takes at most one of them away, so the sum is a lower bound of the pours. */
const extra = (tubes) => tubes.reduce((a, t) => { let r = 0; for (let i = 0; i < t.length; i++) if (i === 0 || t[i] !== t[i - 1]) r++; return a + Math.max(0, r - 1); }, 0);
export { extra as extraRuns };

export function layout(seed, shape = HARD) {
  const rand = mulberry(seed);
  for (;;) {
    const units = []; for (let c = 0; c < shape.colors; c++) for (let k = 0; k < CAP; k++) units.push(c);
    for (let i = units.length - 1; i > 0; i--) { const j = Math.floor(rand() * (i + 1)); [units[i], units[j]] = [units[j], units[i]]; }
    const tubes = []; for (let i = 0; i < units.length; i += CAP) tubes.push(units.slice(i, i + CAP));
    for (let e = 0; e < shape.empty; e++) tubes.push([]);
    if (tubes.some((t) => t.length && t.every((c) => c === t[0]))) continue;      // no tube starts finished
    return tubes;
  }
}

/** The fewest pours (IDA*, the bound is `extra`). Returns [{ from, to, amount, color }] or null when nothing is found within maxDepth / maxNodes. */
export function solve(start, maxDepth = 16, maxNodes = 4_000_000) {
  let nodes = 0;
  for (let bound = extra(start); bound <= maxDepth; bound++) {
    const seen = new Map(), path = [];
    const dfs = (tubes, g) => {
      if (++nodes > maxNodes) return 'limit';
      const h = extra(tubes);
      if (h === 0 && isSolved(tubes)) return true;
      if (g + h > bound) return false;
      const k = key(tubes), prev = seen.get(k);
      if (prev !== undefined && prev <= g) return false;
      seen.set(k, g);
      const moves = [];
      for (let f = 0; f < tubes.length; f++) for (let t = 0; t < tubes.length; t++) { const p = poured(tubes, f, t); if (p) moves.push({ f, t, p, h: extra(p.tubes) }); }
      moves.sort((a, b) => a.h - b.h);
      for (const m of moves) {
        path.push({ from: m.f, to: m.t, amount: m.p.amount, color: m.p.color });
        const r = dfs(m.p.tubes, g + 1);
        if (r === true) return true;
        if (r === 'limit') return 'limit';
        path.pop();
      }
      return false;
    };
    const r = dfs(start, 0);
    if (r === true) return path.slice();
    if (r === 'limit') return null;
  }
  return null;
}

if (process.argv[1] && process.argv[1].endsWith('tubes.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 400), maxE = +(process.argv[5] || 12);
  for (let seed = from; seed <= to; seed++) {
    const L = layout(seed); if (extra(L) > maxE) continue;
    const s = solve(L, 15, 1_500_000);
    if (s) console.log(`seed ${seed}: extra runs ${extra(L)}, fewest pours ${s.length}`);
  }
}
