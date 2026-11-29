// Laser Mirrors: the app's rules (LaserPuzzle.kt / LaserGenerator.kt) in JS, to pick a hard board for the reel and to prove its solution.
//   node lasers.mjs search [from] [to]    list good boards (hard level: 7 x 7, 7 path mirrors, 3 decoys, 4 targets, at least 4 turns)
export const SLASH = 1, BACKSLASH = 2;
export const turned = (m) => (m === SLASH ? BACKSLASH : m === BACKSLASH ? SLASH : m);
// a beam going (dr, dc) after a mirror: a `/` sends right to up, a `\` right to down
export const reflect = (dr, dc, m) => (m === SLASH ? [-dc, -dr] : [dc, dr]);

/** The beam: corner points (in cells, (0,0) is the board's top left, a cell's middle is .5) and the cells it passes through. */
export function trace(n, row, mirrors) {
  let r = row, c = 0, dr = 0, dc = 1;
  const points = [[-0.45, row + 0.5]], lit = new Set();
  for (let i = 0; i < n * n * 4; i++) {
    lit.add(r * n + c);
    const m = mirrors[r * n + c];
    if (m) { points.push([c + 0.5, r + 0.5]); [dr, dc] = reflect(dr, dc, m); }
    const nr = r + dr, nc = c + dc;
    if (nr < 0 || nc < 0 || nr >= n || nc >= n) { points.push([c + 0.5 + dc * 0.5, r + 0.5 + dr * 0.5]); return { points, lit }; }
    r = nr; c = nc;
  }
  return { points, lit };
}
export const lightsAll = (n, row, mirrors, targets) => { const b = trace(n, row, mirrors); return [...targets].every((t) => b.lit.has(t)); };
export const sameBeam = (a, b) => a.points.length === b.points.length && a.points.every((p, i) => p[0] === b.points[i][0] && p[1] === b.points[i][1]);
export const litCount = (n, row, mirrors, targets) => { const b = trace(n, row, mirrors); return [...targets].filter((t) => b.lit.has(t)).length; };

/** All the ways to light every target: { turns, mask } of every mask (bit i = mirrorCells[i] turned), fewest first. */
export function solutions(n, row, mirrors, targets) {
  const cells = mirrors.map((m, i) => (m ? i : -1)).filter((i) => i >= 0);
  const work = mirrors.slice(), out = [];
  for (let mask = 0; mask < (1 << cells.length); mask++) {
    cells.forEach((cell, i) => { work[cell] = (mask >> i) & 1 ? turned(mirrors[cell]) : mirrors[cell]; });
    if (lightsAll(n, row, work, targets)) { let t = 0; for (let k = mask; k; k &= k - 1) t++; out.push({ turns: t, mask }); }
  }
  out.sort((a, b) => a.turns - b.turns);
  return { cells, list: out };
}

export function mulberry(a) { return () => { a |= 0; a = (a + 0x6D2B79F5) | 0; let t = Math.imul(a ^ (a >>> 15), 1 | a); t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t; return ((t ^ (t >>> 14)) >>> 0) / 4294967296; }; }

// the reel's board: generate(REEL_SEED) = 5 turns, the only fewest solution, the taps move the beam every time and the lit count never drops
export const REEL_SEED = 91;
// the app's hard shape (GameLevels.lasers)
export const HARD = { size: 7, pathMirrors: 7, decoys: 3, targets: 4, minTurns: 4 };

function layout(rand, shape) {
  const n = shape.size, int = (k) => Math.floor(rand() * k), shuffle = (a) => { a = a.slice(); for (let i = a.length - 1; i > 0; i--) { const j = int(i + 1); [a[i], a[j]] = [a[j], a[i]]; } return a; };
  const inside = (r, c) => r >= 0 && c >= 0 && r < n && c < n;
  const solution = new Array(n * n).fill(0), way = [], row = int(n);
  let r = row, c = 0, dr = 0, dc = 1;
  way.push(r * n + c);
  for (let m = 0; m < shape.pathMirrors; m++) {
    const length = m === 0 ? int(n - 1) : 1 + int(Math.max(1, n - 2));
    for (let s = 0; s < length; s++) {
      const nr = r + dr, nc = c + dc;
      if (!inside(nr, nc) || solution[nr * n + nc] !== 0) break;
      r = nr; c = nc; way.push(r * n + c);
    }
    if (way.filter((x) => x === r * n + c).length > 1) return null;
    const turns = shuffle([[dc, dr], [-dc, -dr]]).filter(([a, b]) => inside(r + a, c + b) && solution[(r + a) * n + c + b] === 0);
    if (!turns.length) return null;
    const [ndr, ndc] = turns[0], rf = reflect(dr, dc, SLASH);
    solution[r * n + c] = rf[0] === ndr && rf[1] === ndc ? SLASH : BACKSLASH;
    r += ndr; c += ndc; dr = ndr; dc = ndc; way.push(r * n + c);
  }
  for (;;) {
    const nr = r + dr, nc = c + dc;
    if (!inside(nr, nc) || solution[nr * n + nc] !== 0) break;
    r = nr; c = nc; way.push(r * n + c);
  }
  const onWay = new Set(way), candidates = [...onWay].filter((x) => solution[x] === 0 && x !== row * n);
  const free = [...Array(n * n).keys()].filter((x) => !onWay.has(x));
  if (candidates.length < shape.targets || free.length < shape.decoys) return null;
  const targets = new Set(shuffle(candidates).slice(0, shape.targets));
  shuffle(free).slice(0, shape.decoys).forEach((x) => { solution[x] = rand() < 0.5 ? SLASH : BACKSLASH; });
  if (!lightsAll(n, row, solution, targets)) return null;
  for (let k = 0; k < 30; k++) {
    const start = solution.map((m) => (m === 0 ? 0 : rand() < 0.5 ? SLASH : BACKSLASH));
    const sol = solutions(n, row, start, targets);
    if (!sol.list.length) continue;
    if (sol.list[0].turns >= shape.minTurns) return { n, row, mirrors: start, targets: [...targets].sort((a, b) => a - b), par: sol.list[0].turns, sol };
  }
  return null;
}

export function generate(seed, shape = HARD) {
  const rand = mulberry(seed);
  for (let i = 0; i < 3000; i++) { const b = layout(rand, shape); if (b) return b; }
  return null;
}

/** The order of the turns that tells the best story: every turn moves the beam, the lit count never drops, and the first turn does a lot. */
export function bestOrder(b) {
  const best = b.sol.list[0];
  const turnCells = b.sol.cells.filter((_, i) => (best.mask >> i) & 1);
  const perms = (a) => (a.length <= 1 ? [a] : a.flatMap((x, i) => perms([...a.slice(0, i), ...a.slice(i + 1)]).map((p) => [x, ...p])));
  let top = null;
  for (const order of perms(turnCells)) {
    const m = b.mirrors.slice(); let prev = trace(b.n, b.row, m), prevLit = litCount(b.n, b.row, m, b.targets);
    let moves = 0, drops = 0, firstGain = 0, rises = 0;
    order.forEach((cell, k) => {
      m[cell] = turned(m[cell]);
      const now = trace(b.n, b.row, m), lit = litCount(b.n, b.row, m, b.targets);
      if (!sameBeam(prev, now)) moves++;
      if (lit < prevLit) drops++;
      if (lit > prevLit) rises++;
      if (k === 0) firstGain = lit - prevLit;
      prev = now; prevLit = lit;
    });
    const score = moves * 10 - drops * 6 + rises * 3 + firstGain * 2;
    if (moves === order.length && (!top || score > top.score)) top = { order, score, drops, rises };
  }
  return top;
}

if (process.argv[1] && process.argv[1].endsWith('lasers.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 300);
  for (let seed = from; seed <= to; seed++) {
    const b = generate(seed); if (!b) continue;
    const unique = b.sol.list.filter((s) => s.turns === b.par).length === 1;
    if (!unique || b.par < 4 || b.par > 6) continue;
    const o = bestOrder(b); if (!o) continue;
    console.log(`seed ${seed}: par ${b.par}, unique, mirrors ${b.sol.cells.length}, row ${b.row}, story score ${o.score}, rises ${o.rises}, drops ${o.drops}`);
  }
}
