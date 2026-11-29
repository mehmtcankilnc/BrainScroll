// Target number: the app's rules (TargetGame.kt) and generator (TargetGenerator.kt, the Hard level) in JS, to pick a real hard board and play its cheapest solution.
// A move: two numbers and an operation are replaced by the result; a result must be a whole number above zero (a - b needs a > b, a / b no rest). Reaching the target with any number wins.
// Hard: six numbers (one of them 10..20), a target of 100..300 that needs at least four operations (the fewest is the "par").
//   node target.mjs search [from] [to]    hard boards with the fewest steps
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 6;                    // [20, 1, 6, 2, 5, 1] -> 297: 1+2=3, 5x20=100, 100-1=99, 3x99=297 (the last step is the surprise)
const OPS = ['+', '-', '*', '/'], LABEL = { '+': '+', '-': '−', '*': '×', '/': '÷' };
export const label = (op) => LABEL[op];
export const apply = (op, a, b) => (op === '+' ? a + b : op === '-' ? (a > b ? a - b : null) : op === '*' ? a * b : b !== 0 && a % b === 0 ? a / b : null);

/** Breadth first over what is left on the table (the app's search): value -> {depth, steps} for the cheapest way (steps = [{a,op,b,result}]). */
export function reachable(numbers) {
  const best = new Map(), start = numbers.slice().sort((x, y) => x - y), seen = new Set([start.join()]);
  let frontier = [{ state: start, steps: [] }], depth = 0;
  while (frontier.length) {
    depth++; const next = [];
    for (const { state, steps } of frontier) for (let i = 0; i < state.length; i++) for (let j = 0; j < state.length; j++) {
      if (i === j) continue;
      for (const op of OPS) {
        if ((op === '+' || op === '*') && i > j) continue;
        const r = apply(op, state[i], state[j]); if (r === null) continue;
        const st = steps.concat([{ a: state[i], op, b: state[j], result: r }]);
        if (!best.has(r)) best.set(r, { depth, steps: st });
        const rest = state.filter((_, k) => k !== i && k !== j).concat([r]).sort((x, y) => x - y), key = rest.join();
        if (!seen.has(key)) { seen.add(key); next.push({ state: rest, steps: st }); }
      }
    }
    frontier = next;
  }
  return best;
}

/** The app's Hard algorithm (the seed only decides the board here: mulberry instead of Kotlin's Random). */
export function generate(seed, { minSteps = 4, minTarget = 100, maxTarget = 300, count = 6, big = [10, 20] } = {}) {
  const rand = mulberry(seed), int = (lo, hi) => lo + Math.floor(rand() * (hi - lo));          // hi exclusive
  for (let draw = 0; draw < 200; draw++) {
    const numbers = Array.from({ length: count }, () => int(1, 10)); numbers[int(0, count)] = int(big[0], big[1] + 1);
    const best = reachable(numbers);
    const cand = [...best.entries()].filter(([v, e]) => v >= minTarget && v <= maxTarget && e.depth >= minSteps && !numbers.includes(v)).map(([v]) => v).sort((a, b) => a - b);
    if (cand.length) { const target = cand[int(0, cand.length)]; return { numbers, target, par: best.get(target).depth, steps: best.get(target).steps }; }
  }
  throw new Error('no board');
}

if (process.argv[1] && process.argv[1].endsWith('target.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 12);
  for (let seed = from; seed <= to; seed++) { const b = generate(seed); console.log(`seed ${seed}: [${b.numbers.join(', ')}] -> ${b.target}  fewest ${b.par}:  ${b.steps.map((s) => `${s.a} ${label(s.op)} ${s.b} = ${s.result}`).join(' | ')}`); }
}
