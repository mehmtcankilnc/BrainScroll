// Untangle: the app's rules (UntanglePuzzle/UntangleGenerator/UntangleGame) in JS, to pick a hard board for the reel and to find a short way to undo it.
//   node untangle.mjs search [from] [to]    list boards with a short, always-improving way to untangle them
export const BOARD = 1000, MARGIN = 40;
// the reel's board: generate(REEL_SEED) is undone in 4 drags, every drag leaves fewer crossings (71 > 26 > 14 > 5 > 0)
export const REEL_SEED = 60;
export const HARD = { nodes: 14, edges: 23, minCrossings: 11 };

export function mulberry(a) { return () => { a |= 0; a = (a + 0x6D2B79F5) | 0; let t = Math.imul(a ^ (a >>> 15), 1 | a); t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t; return ((t ^ (t >>> 14)) >>> 0) / 4294967296; }; }

const side = (ax, ay, bx, by, cx, cy) => { const v = (bx - ax) * (cy - ay) - (by - ay) * (cx - ax); return v > 0 ? 1 : v < 0 ? -1 : 0; };
export function cross(p, a, b, c, d) {
  const o1 = side(p[2 * a], p[2 * a + 1], p[2 * b], p[2 * b + 1], p[2 * c], p[2 * c + 1]);
  const o2 = side(p[2 * a], p[2 * a + 1], p[2 * b], p[2 * b + 1], p[2 * d], p[2 * d + 1]);
  const o3 = side(p[2 * c], p[2 * c + 1], p[2 * d], p[2 * d + 1], p[2 * a], p[2 * a + 1]);
  const o4 = side(p[2 * c], p[2 * c + 1], p[2 * d], p[2 * d + 1], p[2 * b], p[2 * b + 1]);
  return o1 !== 0 && o2 !== 0 && o3 !== 0 && o4 !== 0 && o1 !== o2 && o3 !== o4;
}
const share = (e, f) => e[0] === f[0] || e[0] === f[1] || e[1] === f[0] || e[1] === f[1];
export function crossingPairs(p, edges) {
  let n = 0;
  for (let i = 0; i < edges.length; i++) for (let j = i + 1; j < edges.length; j++) if (!share(edges[i], edges[j]) && cross(p, edges[i][0], edges[i][1], edges[j][0], edges[j][1])) n++;
  return n;
}
export function crossingEdges(p, edges) {
  const out = new Set();
  for (let i = 0; i < edges.length; i++) for (let j = i + 1; j < edges.length; j++) if (!share(edges[i], edges[j]) && cross(p, edges[i][0], edges[i][1], edges[j][0], edges[j][1])) { out.add(i); out.add(j); }
  return out;
}
/** Where the dots lie when the board is given: on a circle, slots[i] is the place of dot i. */
export function startPositions(n, slots) {
  const out = [], r = BOARD / 2 - MARGIN - 60;
  for (let i = 0; i < n; i++) { const a = -Math.PI / 2 + 2 * Math.PI * slots[i] / n; out.push(Math.round(BOARD / 2 + Math.cos(a) * r), Math.round(BOARD / 2 + Math.sin(a) * r)); }
  return out;
}

function layout(rand, shape) {
  const n = shape.nodes, int = (k) => Math.floor(rand() * k), EDGE = MARGIN + 60, MIND = 150 * 150;
  const pos = []; let guard = 0;
  while (pos.length < 2 * n && guard++ < 5000) {
    const x = EDGE + int(BOARD - 2 * EDGE), y = EDGE + int(BOARD - 2 * EDGE);
    let far = true; for (let k = 0; k < pos.length / 2; k++) { const dx = pos[2 * k] - x, dy = pos[2 * k + 1] - y; if (dx * dx + dy * dy < MIND) { far = false; break; } }
    if (far) pos.push(x, y);
  }
  if (pos.length < 2 * n) return null;
  const dist = (a, b) => (pos[2 * a] - pos[2 * b]) ** 2 + (pos[2 * a + 1] - pos[2 * b + 1]) ** 2;
  const cand = []; for (let a = 0; a < n; a++) for (let b = a + 1; b < n; b++) cand.push([a, b]);
  cand.sort((e, f) => dist(e[0], e[1]) - dist(f[0], f[1]) || e[0] - f[0] || e[1] - f[1]);
  const planar = [];
  for (const e of cand) if (planar.every((f) => share(e, f) || !cross(pos, e[0], e[1], f[0], f[1]))) planar.push(e);
  const key = (e) => e[0] * 100 + e[1], kept = new Map(planar.slice(0, shape.edges).map((e) => [key(e), e]));
  const parent = [...Array(n).keys()], find = (x) => { while (parent[x] !== x) x = parent[x]; return x; };
  for (const e of kept.values()) parent[find(e[0])] = find(e[1]);
  for (const e of planar) if (!kept.has(key(e)) && find(e[0]) !== find(e[1])) { kept.set(key(e), e); parent[find(e[0])] = find(e[1]); }
  const degree = new Array(n).fill(0); for (const e of kept.values()) { degree[e[0]]++; degree[e[1]]++; }
  for (const e of planar) if (!kept.has(key(e)) && (degree[e[0]] < 2 || degree[e[1]] < 2)) { kept.set(key(e), e); degree[e[0]]++; degree[e[1]]++; }
  if (kept.size < n + 2) return null;
  const edges = [...kept.values()].sort((a, b) => a[0] - b[0] || a[1] - b[1]);
  for (let s = 0; s < 80; s++) {
    const slots = [...Array(n).keys()]; for (let i = n - 1; i > 0; i--) { const j = int(i + 1); [slots[i], slots[j]] = [slots[j], slots[i]]; }
    const start = startPositions(n, slots);
    if (crossingPairs(start, edges) >= shape.minCrossings) return { n, edges, slots, start, solution: pos };
  }
  return null;
}
export function generate(seed, shape = HARD) {
  const rand = mulberry(seed);
  for (let i = 0; i < 400; i++) { const b = layout(rand, shape); if (b) return b; }
  return null;
}

/**
 * A short way to undo the tangle: again and again the single drag (one dot, any place on a 25 x 25 grid, or the dot's own place of the
 * drawing it was made from) that leaves the fewest crossings. Every drag must leave fewer crossings than before (the chime of the app).
 * Returns { moves: [{ node, from: [x,y], to: [x,y], before, after }], final } or null.
 */
export function plan(b, maxDrags = 12) {
  const p = b.start.slice(), moves = [], n = b.n, EDGE_MIN = 120;
  const spots = []; const lo = MARGIN + 20, hi = BOARD - MARGIN - 20, st = (hi - lo) / 24;
  for (let i = 0; i <= 24; i++) for (let j = 0; j <= 24; j++) spots.push([Math.round(lo + i * st), Math.round(lo + j * st)]);
  let now = crossingPairs(p, b.edges);
  while (now > 0 && moves.length < maxDrags) {
    let best = null;
    for (let i = 0; i < n; i++) {
      const cands = spots.concat([[b.solution[2 * i], b.solution[2 * i + 1]]]);
      for (const [x, y] of cands) {
        if (Math.hypot(x - p[2 * i], y - p[2 * i + 1]) < 120) continue;                      // a drag, not a nudge
        let ok = true; for (let k = 0; k < n; k++) if (k !== i && Math.hypot(p[2 * k] - x, p[2 * k + 1] - y) < EDGE_MIN) { ok = false; break; }
        if (!ok) continue;
        const ox = p[2 * i], oy = p[2 * i + 1]; p[2 * i] = x; p[2 * i + 1] = y;
        const c = crossingPairs(p, b.edges);
        p[2 * i] = ox; p[2 * i + 1] = oy;
        const d = Math.hypot(x - ox, y - oy);
        if (!best || c < best.c || (c === best.c && d < best.d)) best = { i, x, y, c, d };
      }
    }
    if (!best || best.c >= now) return null;
    moves.push({ node: best.i, from: [p[2 * best.i], p[2 * best.i + 1]], to: [best.x, best.y], before: now, after: best.c });
    p[2 * best.i] = best.x; p[2 * best.i + 1] = best.y; now = best.c;
  }
  return now === 0 ? { moves, final: p } : null;
}

if (process.argv[1] && process.argv[1].endsWith('untangle.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 200);
  for (let seed = from; seed <= to; seed++) {
    const b = generate(seed); if (!b) continue;
    const r = plan(b); if (!r) continue;
    console.log(`seed ${seed}: ${crossingPairs(b.start, b.edges)} crossings, ${r.moves.length} drags: ${r.moves.map((m) => `${m.before}>${m.after}`).join(' ')}`);
  }
}
