// Cube Fold: the app's rules (CubeFoldPuzzle.kt, CubeFoldGame.kt) in JS, to pick a real run. The player sees a net of six squares (a symbol on each) and some cubes seen from a corner (top, left, right face), and picks the cube the net folds to.
// A right pick shows the answer for 1.8 s and brings the next question; one wrong pick ends the run; all rounds right wins. The EASY level: 3 cubes to choose from, 6 questions.
//   node cube.mjs search [from] [to]    runs (the size of every net)
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 5, OPTIONS = 3, ROUNDS = 6;

const opposite = (face) => face ^ 1;
/** For every square (row, column) the face of the cube it becomes, or null if the net does not fold (a die is rolled over the squares: top 0, bottom 1, north 2, south 3, east 4, west 5). */
export function fold(cells) {
  const faceOf = new Array(cells.length).fill(-1), key = (r, c) => r + ',' + c, index = new Map(cells.map((c, i) => [key(c[0], c[1]), i]));
  const roll = (d, dr, dc) => { const [top, bottom, north, south, east, west] = d; if (dc === 1) return [west, east, north, south, top, bottom]; if (dc === -1) return [east, west, north, south, bottom, top]; if (dr === 1) return [north, south, bottom, top, east, west]; return [south, north, top, bottom, east, west]; };
  const start = [0, 1, 2, 3, 4, 5], seen = new Set([0]), queue = [[0, start]]; faceOf[0] = start[1];
  while (queue.length) {
    const [at, die] = queue.shift(), [row, col] = cells[at];
    for (const [dr, dc] of [[0, 1], [0, -1], [1, 0], [-1, 0]]) { const next = index.get(key(row + dr, col + dc)); if (next === undefined || seen.has(next)) continue; const rolled = roll(die, dr, dc); faceOf[next] = rolled[1]; seen.add(next); queue.push([next, rolled]); }
  }
  if (seen.size !== cells.length) return null;
  return new Set(faceOf).size === 6 ? faceOf : null;
}
function makeRandom(seed) {
  const rand = mulberry(seed);
  const nextInt = (n) => Math.floor(rand() * n), shuffled = (a) => { const o = a.slice(); for (let i = o.length - 1; i > 0; i--) { const j = Math.floor(rand() * (i + 1)); [o[i], o[j]] = [o[j], o[i]]; } return o; };
  return { nextInt, shuffled, nextBoolean: () => rand() < 0.5 };
}
const hasBlock = (cells) => cells.some(([r, c]) => cells.some((x) => x[0] === r && x[1] === c + 1) && cells.some((x) => x[0] === r + 1 && x[1] === c) && cells.some((x) => x[0] === r + 1 && x[1] === c + 1));
/** A random net: six connected squares, no 2 by 2 block, that folds to a cube, with a different symbol on each. */
export function randomNet(rnd) {
  for (;;) {
    const cells = [[0, 0]];
    while (cells.length < 6) { const [r, c] = cells[rnd.nextInt(cells.length)], [dr, dc] = [[0, 1], [0, -1], [1, 0], [-1, 0]][rnd.nextInt(4)], next = [r + dr, c + dc]; if (!cells.some((x) => x[0] === next[0] && x[1] === next[1])) cells.push(next); }
    if (hasBlock(cells)) continue;
    const minRow = Math.min(...cells.map((x) => x[0])), minCol = Math.min(...cells.map((x) => x[1])), shifted = cells.map(([r, c]) => [r - minRow, c - minCol]);
    if (fold(shifted) === null) continue;
    if (Math.max(...shifted.map((x) => x[0])) >= 5 || Math.max(...shifted.map((x) => x[1])) >= 5) continue;
    const symbols = rnd.shuffled([0, 1, 2, 3, 4, 5]);
    return shifted.map(([r, c], i) => ({ row: r, column: c, symbol: symbols[i] }));
  }
}
/** The eight corners of the cube as views (top, left, right) and the partner of every symbol (the symbol on the opposite face). */
export function corners(net) {
  const faceOf = fold(net.map((c) => [c.row, c.column])), symbolOfFace = new Array(6).fill(0);
  net.forEach((cell, i) => { symbolOfFace[faceOf[i]] = cell.symbol; });
  const partner = new Array(6).fill(0);
  for (const cell of net) partner[cell.symbol] = symbolOfFace[opposite(faceOf[net.findIndex((x) => x.symbol === cell.symbol)])];
  const views = [];
  for (const x of [4, 5]) for (const y of [2, 3]) for (const z of [0, 1]) {
    const sign = (x === 4 ? 1 : -1) * (y === 2 ? 1 : -1) * (z === 0 ? 1 : -1), order = sign < 0 ? [x, y, z] : [x, z, y];
    views.push(order.map((f) => symbolOfFace[f]));
  }
  return { views, partner };
}
/** The view turned so that it starts with its smallest symbol: two views are the same cube corner exactly when they have the same canonical form. */
export function canonical(view) { const k = view.indexOf(Math.min(...view)); return [...view.slice(k), ...view.slice(0, k)]; }
const keyOf = (v) => v.join(',');
/** One question with `options` views: one real corner, a view of the same corner turned the wrong way, one with opposite faces, and so on. */
export function makeQuestion(rnd, options) {
  const net = randomNet(rnd), { views, partner } = corners(net), real = new Set(views.map((v) => keyOf(canonical(v))));
  const answer = views[rnd.nextInt(views.length)], used = new Set([keyOf(canonical(answer))]), wrong = [];
  const mirrorOf = () => rnd.shuffled(views).map((v) => v.slice().reverse()).find((v) => !used.has(keyOf(canonical(v)))) || null;
  const oppositeView = () => {
    const all = [];
    for (let a = 0; a < 6; a++) for (let b = 0; b < 6; b++) for (let c = 0; c < 6; c++) { if (a === b || b === c || a === c) continue; const v = [a, b, c], k = keyOf(canonical(v)); if (real.has(k) || used.has(k)) continue; if (v.every((s) => !v.includes(partner[s]))) continue; all.push(v); }
    return all.length ? all[rnd.nextInt(all.length)] : null;
  };
  const m = mirrorOf(); if (m) { wrong.push([m, 'Mirror']); used.add(keyOf(canonical(m))); }
  const o = oppositeView(); if (o) { wrong.push([o, 'Opposite']); used.add(keyOf(canonical(o))); }
  while (wrong.length < options - 1) {
    const mirror = rnd.nextBoolean(), view = (mirror ? mirrorOf() : oppositeView()) || mirrorOf() || oppositeView(); if (!view) break;
    const kind = view.every((s) => !view.includes(partner[s])) ? 'Mirror' : 'Opposite'; wrong.push([view, kind]); used.add(keyOf(canonical(view)));
  }
  const all = [[answer, 'Right'], ...wrong.slice(0, options - 1)].map(([view, why]) => { const k = rnd.nextInt(3); return [[...view.slice(k), ...view.slice(0, k)], why]; });
  const shuffled = rnd.shuffled(all);
  return { net, options: shuffled.map((x) => x[0]), correct: shuffled.findIndex((x) => x[1] === 'Right'), whys: shuffled.map((x) => x[1]), partner, real };
}
export const question = (seed, round, options = OPTIONS) => makeQuestion(makeRandom(seed * 7919 + round * 104729 + 17), options);
export const run = (seed, options = OPTIONS, rounds = ROUNDS) => [...Array(rounds)].map((_, i) => question(seed, i, options));
/** Whether a view is a corner of the cube folded from the net (checked from the net alone). */
export const isCorner = (q, view) => q.real.has(keyOf(canonical(view)));

if (process.argv[1] && process.argv[1].endsWith('cube.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 12);
  for (let seed = from; seed <= to; seed++) {
    const qs = run(seed);
    console.log(`seed ${seed}: nets ${qs.map((q) => (Math.max(...q.net.map((c) => c.row)) + 1) + 'x' + (Math.max(...q.net.map((c) => c.column)) + 1)).join(' ')}  correct ${qs.map((q) => q.correct).join('')}`);
  }
}
