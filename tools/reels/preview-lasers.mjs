// Prints a laser board and the beam after every turn of the reel's solution (text preview). node preview-lasers.mjs <seed...>
import { generate, bestOrder, trace, turned, litCount } from './lasers.mjs';
const BS = String.fromCharCode(92);
for (const seed of process.argv.slice(2).map(Number)) {
  const b = generate(seed), o = bestOrder(b), n = b.n;
  console.log('seed', seed, 'par', b.par, 'row', b.row, 'targets', b.targets.map((t) => `(${Math.floor(t / n)},${t % n})`).join(' '));
  const draw = (m) => {
    const be = trace(n, b.row, m);
    for (let r = 0; r < n; r++) { let s = ''; for (let c = 0; c < n; c++) { const k = r * n + c, t = b.targets.includes(k); s += (m[k] === 1 ? '/' : m[k] === 2 ? BS : be.lit.has(k) ? '*' : '.') + (t ? (be.lit.has(k) ? 'L' : 'o') : ' '); } console.log(s); }
    console.log('lit', litCount(n, b.row, m, b.targets));
  };
  const m = b.mirrors.slice(); draw(m);
  o.order.forEach((cell) => { m[cell] = turned(m[cell]); console.log('-- turn', `(${Math.floor(cell / n)},${cell % n})`); draw(m); });
}
