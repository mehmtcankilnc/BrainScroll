// Fruit Equations: the app's rules (FruitPuzzle.kt) and generator (FruitGenerator.kt, the Hard level) in JS, to pick a real hard board for the reel.
// Fruits are chained: line 0 has only the first fruit, every other line has the fruit before and its own, so each line gives the value of the next fruit.
// The player types the answer of the last line (the one with the ?). The hard level: 4 fruits, values 1..9, at least 2 lines that are not plain sums, at least 1 power.
//   node fruit.mjs search [from] [to]    hard boards
import { mulberry } from './sudoku.mjs';
export const EMOJI = ['🍎', '🍌', '🍇', '🍒', '🍍', '🥝', '🍋', '🍉'];
export const REEL_SEED = 4;                    // 🍎×3=9, 🍎^🍌=81, 🍌²+🍇=23, 🍇+🍇+🍒=16; last line: all four added = 16
const MAX_ANSWER = 999, MAX_BASE = 4, MAX_VALUE = 9;
const HARD = { fruits: 4, maxValue: 9, kinds: ['Sum', 'Product', 'Quotient', 'SquarePlus', 'SquareOnly', 'PowerOf', 'PowerBase'], special: 2, minPowers: 1, questions: ['SumAll', 'ProductPlus', 'PowerOnly'], maxTotal: 99, minAnswer: 12 };

export const power = (b, e) => { let r = 1; for (let i = 0; i < e; i++) { r *= b; if (r > 1e6) return 1e6; } return r; };
export const canPower = (b, e) => b >= 2 && b <= MAX_BASE && e >= 2 && power(b, e) <= MAX_ANSWER;

/** The lines of a board: tokens [{f, sq}|{op}|{pow:[base, exp]}] and the total. Throws when the board cannot be one (the app's init checks). */
export function build({ fruits, values, kinds, counts, question }) {
  const n = fruits.length, v = values, sumTokens = (parts) => { const out = []; for (const [f, c] of parts) for (let k = 0; k < c; k++) { if (out.length) out.push({ op: '+' }); out.push({ f }); } return out; };
  const lines = fruits.map((_, i) => {
    switch (kinds[i]) {
      case 'SquareOnly': return { tokens: [{ f: 0, sq: true }], total: v[0] * v[0] };
      case 'Product': return { tokens: [{ f: i - 1 }, { op: '×' }, { f: i }], total: v[i - 1] * v[i] };
      case 'Quotient': return { tokens: [{ f: i - 1 }, { op: '÷' }, { f: i }], total: v[i - 1] / v[i] };
      case 'SquarePlus': return { tokens: [{ f: i - 1, sq: true }, { op: '+' }, { f: i }], total: v[i - 1] * v[i - 1] + v[i] };
      case 'PowerOf': return { tokens: [{ pow: [i - 1, i] }], total: power(v[i - 1], v[i]) };
      case 'PowerBase': return { tokens: [{ pow: [i, i - 1] }], total: power(v[i], v[i - 1]) };
      default: { const parts = i === 0 ? [[0, counts[0][0]]] : [[i - 1, counts[i][0]], [i, counts[i][1]]]; return { tokens: sumTokens(parts), total: parts.reduce((s, [f, c]) => s + v[f] * c, 0) }; }
    }
  });
  let last; const q = question;
  if (q.kind === 'ProductPlus') last = { tokens: [{ f: q.a }, { op: '×' }, { f: q.b }, { op: '+' }, { f: q.c }], total: v[q.a] * v[q.b] + v[q.c] };
  else if (q.kind === 'PowerOnly') last = { tokens: [{ pow: [q.a, q.b] }], total: power(v[q.a], v[q.b]) };
  else { const parts = fruits.map((_, i) => [i, i === q.twice ? 2 : 1]); last = { tokens: sumTokens(parts), total: parts.reduce((s, [f, c]) => s + v[f] * c, 0) }; }
  if (!(last.total >= 1 && last.total <= MAX_ANSWER) || lines.some((l) => !(l.total >= 1))) throw new Error('bad board');
  for (let i = 1; i < n; i++) {
    if (kinds[i] === 'Quotient' && v[i - 1] % v[i] !== 0) throw new Error('quotient');
    if (kinds[i] === 'PowerOf' && !canPower(v[i - 1], v[i])) throw new Error('power');
    if (kinds[i] === 'PowerBase' && !canPower(v[i], v[i - 1])) throw new Error('power');
  }
  if (q.kind === 'PowerOnly' && !(q.a !== q.b && canPower(v[q.a], v[q.b]))) throw new Error('power question');
  return { fruits, values, kinds, counts, question, lines, last };
}

/** The values as the lines give them, one after the other (the app's readValues): this is how a player works the board out. */
export function readValues(p) {
  const { lines, kinds, counts, fruits } = p, read = new Array(fruits.length).fill(0);
  if (kinds[0] === 'SquareOnly') { const root = Math.round(Math.sqrt(lines[0].total)); if (root * root !== lines[0].total) return null; read[0] = root; }
  else { if (lines[0].total % counts[0][0] !== 0) return null; read[0] = lines[0].total / counts[0][0]; }
  for (let i = 1; i < fruits.length; i++) {
    const t = lines[i].total, pr = read[i - 1]; let next;
    switch (kinds[i]) {
      case 'Sum': { const rest = t - pr * counts[i][0]; if (rest <= 0 || rest % counts[i][1] !== 0) return null; next = rest / counts[i][1]; break; }
      case 'Product': if (t % pr !== 0) return null; next = t / pr; break;
      case 'Quotient': if (t === 0 || pr % t !== 0) return null; next = pr / t; break;
      case 'SquarePlus': next = t - pr * pr; break;
      case 'PowerOf': { const c = []; for (let e = 2; e <= MAX_VALUE; e++) if (power(pr, e) === t) c.push(e); if (c.length !== 1) return null; next = c[0]; break; }
      case 'PowerBase': { const c = []; for (let b = 2; b <= MAX_BASE; b++) if (power(b, pr) === t) c.push(b); if (c.length !== 1) return null; next = c[0]; break; }
      default: return null;
    }
    if (next < 1) return null; read[i] = next;
  }
  return read;
}

/** The app's algorithm for the hard level (the seed only decides the board here: mulberry instead of Kotlin's Random). */
export function generate(seed, shape = HARD) {
  const rand = mulberry(seed), int = (k) => Math.floor(rand() * k);
  const shuffled = (a) => { const x = a.slice(); for (let i = x.length - 1; i > 0; i--) { const j = int(i + 1); [x[i], x[j]] = [x[j], x[i]]; } return x; };
  const pick = (a) => a[int(a.length)];
  for (let tries = 0; tries < 6000; tries++) {
    const n = shape.fruits, fruits = shuffled([...Array(8).keys()]).slice(0, n), values = shuffled([...Array(shape.maxValue).keys()].map((k) => k + 1)).slice(0, n);
    const kinds = [], counts = [], opening = shape.kinds.filter((k) => k === 'Sum' || k === 'SquareOnly'), first = pick(opening);
    kinds.push(first); counts.push([first === 'Sum' ? 2 + int(3) : 1, 1]);
    for (let i = 1; i < n; i++) {
      const before = values[i - 1], own = values[i];
      const fits = shape.kinds.filter((k) => ({ Sum: true, Product: before * own <= shape.maxTotal, Quotient: before % own === 0, SquarePlus: before * before + own <= shape.maxTotal, SquareOnly: false,
        PowerOf: canPower(before, own) && power(before, own) <= shape.maxTotal, PowerBase: canPower(own, before) && power(own, before) <= shape.maxTotal })[k]);
      const others = fits.filter((k) => k !== 'Sum'), kind = others.length && int(100) < 70 ? pick(others) : 'Sum';
      kinds.push(kind); counts.push(kind === 'Sum' ? [1 + int(2), 1 + int(2)] : [1, 1]);
    }
    if (kinds.filter((k) => k !== 'Sum').length < shape.special) continue;
    if (kinds.filter((k) => k === 'PowerOf' || k === 'PowerBase').length < shape.minPowers) continue;
    let question; const qk = pick(shape.questions);
    if (qk === 'ProductPlus') { const three = shuffled([...Array(n).keys()]).slice(0, 3); question = { kind: qk, twice: -1, a: three[0], b: three[1], c: three[2] }; }
    else if (qk === 'PowerOnly') { const pairs = []; for (let a = 0; a < n; a++) for (let b = 0; b < n; b++) if (a !== b && canPower(values[a], values[b])) pairs.push([a, b]); if (!pairs.length) continue; const [a, b] = pick(pairs); question = { kind: qk, twice: -1, a, b, c: 0 }; }
    else question = { kind: qk, twice: n === 3 ? int(n) : -1, a: 0, b: 0, c: 0 };
    let puzzle; try { puzzle = build({ fruits, values, kinds, counts, question }); } catch { continue; }
    if (puzzle.lines.some((l) => l.total > shape.maxTotal) || puzzle.last.total > shape.maxTotal || puzzle.last.total < shape.minAnswer) continue;
    return puzzle;
  }
  throw new Error('no board found');
}

const lineText = (l) => l.tokens.map((t) => (t.op ? t.op : t.pow ? `${EMOJI[t.pow[0]]}^${EMOJI[t.pow[1]]}` : EMOJI[t.f] + (t.sq ? '²' : ''))).join(' ');
if (process.argv[1] && process.argv[1].endsWith('fruit.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 20);
  for (let seed = from; seed <= to; seed++) {
    const p = generate(seed), read = readValues(p), ok = read && read.join() === p.values.join();
    console.log(`seed ${seed}${ok ? '' : ' (READ MISMATCH)'}: ${p.kinds.join(',')} | question ${p.question.kind} | answer ${p.last.total}`);
    p.lines.forEach((l) => console.log('   ' + lineText(l) + ' = ' + l.total)); console.log('   ' + lineText(p.last) + ' = ?  (' + p.last.total + ')   values ' + p.values.join(','));
  }
}
