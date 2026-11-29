// Fences (Slitherlink): the app's rules (FenceRules.kt), solver (FenceSolver.kt) and generator (FenceGenerator.kt, the Hard level) in JS, to pick a real hard board for the reel.
// The player draws ONE closed loop along the edges of the squares; a square with a number has that many of its four sides on the loop; the loop never crosses itself or branches.
// Hard: 8 x 8 squares, at most 26 numbers, and the board can be finished by the rules plus "try a mark and see the rules break" (so the loop is the only one).
//   node fences.mjs search [from] [to]    hard boards
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 3;                    // 8 x 8, 26 numbers, a loop of 46 lines
const UNKNOWN = 0, LINE = 1, CROSS = 2;

export function geometry(n) {
  const dotSide = n + 1, dots = dotSide * dotSide, horizontal = n * dotSide, edges = 2 * horizontal;
  const edgeDots = Array.from({ length: edges }, (_, e) => { if (e < horizontal) { const r = Math.floor(e / n), c = e % n; return [r * dotSide + c, r * dotSide + c + 1]; } const i = e - horizontal, r = Math.floor(i / dotSide), c = i % dotSide; return [r * dotSide + c, (r + 1) * dotSide + c]; });
  const cellEdges = Array.from({ length: n * n }, (_, cell) => { const r = Math.floor(cell / n), c = cell % n; return [r * n + c, (r + 1) * n + c, horizontal + r * dotSide + c, horizontal + r * dotSide + c + 1]; });
  const dotEdges = Array.from({ length: dots }, () => []); edgeDots.forEach((d, e) => d.forEach((x) => dotEdges[x].push(e)));
  const edgeCells = Array.from({ length: edges }, () => []); cellEdges.forEach((es, cell) => es.forEach((e) => edgeCells[e].push(cell)));
  return { n, dotSide, dots, horizontal, edges, edgeDots, cellEdges, dotEdges, edgeCells };
}
const GEO = {}; const geo = (n) => (GEO[n] ||= geometry(n));

const degrees = (g, lines) => { const d = new Array(g.dots).fill(0); for (let e = 0; e < g.edges; e++) if (lines[e]) g.edgeDots[e].forEach((x) => d[x]++); return d; };
export function isLoop(g, lines) {
  const deg = degrees(g, lines); if (deg.some((x) => x !== 0 && x !== 2)) return false;
  const start = lines.findIndex(Boolean); if (start < 0) return false;
  const seen = new Array(g.edges).fill(false), stack = [start]; seen[start] = true;
  while (stack.length) { const e = stack.pop(); for (const d of g.edgeDots[e]) for (const nx of g.dotEdges[d]) if (lines[nx] && !seen[nx]) { seen[nx] = true; stack.push(nx); } }
  return lines.every((l, e) => !l || seen[e]);
}
export const isSolved = (g, clues, lines) => clues.every((c, i) => c < 0 || g.cellEdges[i].filter((e) => lines[e]).length === c) && isLoop(g, lines);

function cluesMet(g, clues, marks, extra) {
  for (let cell = 0; cell < clues.length; cell++) { const c = clues[cell]; if (c < 0) continue; let lines = 0; for (const e of g.cellEdges[cell]) if (marks[e] === LINE || e === extra) lines++; if (lines !== c) return false; }
  return true;
}
/** Prunes the marks by the rules until nothing changes; false if a rule breaks. */
export function propagate(g, clues, marks) {
  const parent = new Array(g.dots), perRoot = new Array(g.dots);
  const find = (d) => { let x = d; while (parent[x] !== x) { parent[x] = parent[parent[x]]; x = parent[x]; } return x; };
  for (;;) {
    let changed = false;
    for (let cell = 0; cell < clues.length; cell++) {
      const clue = clues[cell]; if (clue < 0) continue; let lines = 0, unknown = 0;
      for (const e of g.cellEdges[cell]) { if (marks[e] === LINE) lines++; else if (marks[e] === UNKNOWN) unknown++; }
      if (lines > clue || lines + unknown < clue) return false; if (unknown === 0) continue;
      if (lines === clue) { for (const e of g.cellEdges[cell]) if (marks[e] === UNKNOWN) marks[e] = CROSS; changed = true; }
      else if (lines + unknown === clue) { for (const e of g.cellEdges[cell]) if (marks[e] === UNKNOWN) marks[e] = LINE; changed = true; }
    }
    for (let dot = 0; dot < g.dots; dot++) {
      let lines = 0, unknown = 0; for (const e of g.dotEdges[dot]) { if (marks[e] === LINE) lines++; else if (marks[e] === UNKNOWN) unknown++; }
      if (lines > 2 || (lines === 1 && unknown === 0)) return false; if (unknown === 0) continue;
      if (lines === 2) { for (const e of g.dotEdges[dot]) if (marks[e] === UNKNOWN) marks[e] = CROSS; changed = true; }
      else if (lines === 1 && unknown === 1) { for (const e of g.dotEdges[dot]) if (marks[e] === UNKNOWN) marks[e] = LINE; changed = true; }
      else if (lines === 0 && unknown === 1) { for (const e of g.dotEdges[dot]) if (marks[e] === UNKNOWN) marks[e] = CROSS; changed = true; }
    }
    for (let d = 0; d < g.dots; d++) parent[d] = d;
    let cycles = 0, total = 0;
    for (let e = 0; e < g.edges; e++) if (marks[e] === LINE) { total++; const a = find(g.edgeDots[e][0]), b = find(g.edgeDots[e][1]); if (a === b) cycles++; else parent[a] = b; }
    if (total > 0) { perRoot.fill(0); for (let e = 0; e < g.edges; e++) if (marks[e] === LINE) perRoot[find(g.edgeDots[e][0])]++; }
    if (cycles > 0) {
      if (cycles > 1) return false;
      const root = find(g.edgeDots[marks.findIndex((m) => m === LINE)][0]);
      if (perRoot[root] !== total) return false;
      if (!cluesMet(g, clues, marks, -1)) return false;
      for (let e = 0; e < g.edges; e++) if (marks[e] === UNKNOWN) { marks[e] = CROSS; changed = true; }
    } else if (total > 0) {
      for (let e = 0; e < g.edges; e++) {
        if (marks[e] !== UNKNOWN) continue; const a = find(g.edgeDots[e][0]); if (a !== find(g.edgeDots[e][1])) continue;
        if (!(perRoot[a] === total && cluesMet(g, clues, marks, e))) { marks[e] = CROSS; changed = true; }
      }
    }
    if (!changed) return true;
  }
}
export function refine(g, clues, marks, lookahead) {
  if (!propagate(g, clues, marks)) return false; if (!lookahead) return true;
  let progress = true;
  while (progress) {
    progress = false;
    for (let e = 0; e < marks.length; e++) {
      if (marks[e] !== UNKNOWN) continue;
      for (let v = LINE; v <= CROSS; v++) { const trial = marks.slice(); trial[e] = v; if (!propagate(g, clues, trial)) { marks[e] = v === LINE ? CROSS : LINE; if (!propagate(g, clues, marks)) return false; progress = true; break; } }
    }
  }
  return true;
}
export function solveByLogic(n, clues, lookahead) {
  const g = geo(n), marks = new Array(g.edges).fill(0);
  if (!refine(g, clues, marks, lookahead)) return null; if (marks.some((m) => m === UNKNOWN)) return null;
  return isSolved(g, clues, marks.map((m) => m === LINE)) ? marks : null;
}

/** The app's algorithm for the hard level (the seed only decides the board here: mulberry instead of Kotlin's Random). */
function randomLoop(rand, n) {
  const g = geo(n), int = (k) => Math.floor(rand() * k), blank = new Array(n * n).fill(-1);
  const shuffled = (a) => { const x = a.slice(); for (let i = x.length - 1; i > 0; i--) { const j = int(i + 1); [x[i], x[j]] = [x[j], x[i]]; } return x; };
  const border = (inside) => Array.from({ length: g.edges }, (_, e) => { const cs = g.edgeCells[e]; return cs.length === 1 ? inside[cs[0]] : inside[cs[0]] !== inside[cs[1]]; });
  const nbrs = (c) => { const a = [], r = Math.floor(c / n), k = c % n; if (r > 0) a.push(c - n); if (r < n - 1) a.push(c + n); if (k > 0) a.push(c - 1); if (k < n - 1) a.push(c + 1); return a; };
  const inside = new Array(n * n).fill(false); inside[int(n * n)] = true; let size = 1; const target = Math.max(4, Math.floor(n * n * 0.62));
  while (size < target) {
    const cand = shuffled([...Array(n * n).keys()].filter((c) => !inside[c] && nbrs(c).some((x) => inside[x]))); let pick = -1;
    for (const c of cand) { inside[c] = true; const ok = isLoop(g, border(inside)); inside[c] = false; if (ok) { pick = c; break; } }
    if (pick < 0) break; inside[pick] = true; size++;
  }
  return border(inside);
}
export function generate(seed, shape = { size: 8, clues: 26, lookahead: true }) {
  const n = shape.size, g = geo(n);
  for (let attempt = 0; attempt < 20; attempt++) {
    const rand = mulberry(seed + attempt * 7919), int = (k) => Math.floor(rand() * k), loop = randomLoop(rand, n);
    const full = Array.from({ length: n * n }, (_, cell) => g.cellEdges[cell].filter((e) => loop[e]).length);
    if (!solveByLogic(n, full, shape.lookahead)) continue;
    const clues = full.slice(); let left = n * n; const order = [...Array(n * n).keys()];
    for (let i = order.length - 1; i > 0; i--) { const j = int(i + 1); [order[i], order[j]] = [order[j], order[i]]; }
    for (const cell of order) { if (left <= shape.clues) break; const old = clues[cell]; clues[cell] = -1; if (solveByLogic(n, clues, shape.lookahead)) left--; else clues[cell] = old; }
    const marks = solveByLogic(n, clues, shape.lookahead); if (!marks) continue;
    return { n, clues, lines: marks.map((m) => m === LINE), loop };
  }
  throw new Error('no board');
}

if (process.argv[1] && process.argv[1].endsWith('fences.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 3);
  for (let seed = from; seed <= to; seed++) {
    const t0 = Date.now(), b = generate(seed), g = geo(b.n);
    console.log(`seed ${seed}: ${b.n} x ${b.n}, ${b.clues.filter((c) => c >= 0).length} numbers, loop of ${b.lines.filter(Boolean).length} lines (${Date.now() - t0} ms)`);
    for (let r = 0; r < b.n; r++) console.log('   ' + b.clues.slice(r * b.n, r * b.n + b.n).map((c) => (c < 0 ? '.' : c)).join(' '));
  }
}
