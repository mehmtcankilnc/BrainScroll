// Matchsticks: the app's rules (MatchPuzzle.kt) and generator (MatchGenerator.kt) in JS, to pick a hard board for the reel.
// A sum of sticks is wrong by ONE stick: take one stick, lay it on an empty place, and the sum is right. The generator keeps a board only when exactly ONE
// move does that, so "one stick, one answer" is true. The hard level: a two-digit result (A + B = CD), and the stick goes from one symbol to ANOTHER.
//   node matchsticks.mjs search [from] [to]    hard boards
import { mulberry } from './sudoku.mjs';
const DIGITS = [0b0111111, 0b0000110, 0b1011011, 0b1001111, 0b1100110, 0b1101101, 0b1111101, 0b0000111, 0b1111111, 0b1101111];
export const MINUS = 1, PLUS = 3;
// the reel's board: generate(REEL_SEED) is a hard board (see `node matchsticks.mjs search`)
export const REEL_SEED = 4;                    // 4 + 5 = 18: the middle stick of the last digit goes to the 5 (it becomes a 6): 4 + 6 = 10
export const width = (cell) => (cell === 1 ? 2 : 7);
const digitOf = (mask) => DIGITS.indexOf(mask);

/** What the symbols read as, or null. */
export function read(cells) {
  const first = digitOf(cells[0]), second = digitOf(cells[2]);
  const plus = cells[1] === PLUS ? true : cells[1] === MINUS ? false : null;
  if (plus === null || first < 0 || second < 0) return null;
  let result = digitOf(cells[3]); if (result < 0) return null;
  if (cells.length === 5) { const u = digitOf(cells[4]); if (u < 0 || result === 0) return null; result = result * 10 + u; }
  return { first, plus, second, result, value: plus ? first + second : first - second };
}
export const isTrue = (cells) => { const r = read(cells); return !!r && r.value === r.result; };
export const text = (cells) => { const r = read(cells); return r ? `${r.first} ${r.plus ? '+' : '−'} ${r.second} = ${r.result}` : '?'; };
export function apply(cells, m) { const n = cells.slice(); n[m.from.cell] &= ~(1 << m.from.bit); n[m.to.cell] |= 1 << m.to.bit; return n; }
export function moves(cells) {
  const out = [];
  cells.forEach((cm, c) => { for (let b = 0; b < width(c); b++) { if (!((cm >> b) & 1)) continue;
    cells.forEach((dm, d) => { for (let e = 0; e < width(d); e++) { if (((dm >> e) & 1) || (c === d && b === e)) continue; out.push({ from: { cell: c, bit: b }, to: { cell: d, bit: e } }); } }); } });
  return out;
}
export const winningMoves = (cells) => moves(cells).filter((m) => isTrue(apply(cells, m)));
export const cellsOf = (a, plus, b, result) => [DIGITS[a], plus ? PLUS : MINUS, DIGITS[b], ...(result >= 10 ? [DIGITS[Math.floor(result / 10)], DIGITS[result % 10]] : [DIGITS[result]])];

/** The app's algorithm for the hard level (the seed only decides the board here: mulberry instead of Kotlin's Random). */
export function generate(seed, twoDigit = true, sameSymbol = false) {
  const rand = mulberry(seed), int = (n) => Math.floor(rand() * n);
  for (let i = 0; i < 40000; i++) {
    let right;
    for (;;) {
      const a = 1 + int(9), b = 1 + int(9), plus = twoDigit || rand() < 0.5, res = plus ? a + b : a - b;
      if (res < 0 || (twoDigit && res < 10) || (!twoDigit && res > 9)) continue;
      right = cellsOf(a, plus, b, res); break;
    }
    const all = moves(right), away = all[int(all.length)], cells = apply(right, away);
    if (!read(cells) || isTrue(cells)) continue;
    const wins = winningMoves(cells); if (wins.length !== 1) continue;
    if ((wins[0].from.cell === wins[0].to.cell) !== sameSymbol) continue;
    return { cells, solution: wins[0], right: apply(cells, wins[0]) };
  }
  throw new Error('no sum found');
}

if (process.argv[1] && process.argv[1].endsWith('matchsticks.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 20);
  for (let seed = from; seed <= to; seed++) {
    const b = generate(seed), s = b.solution;
    console.log(`seed ${seed}: ${text(b.cells)}  ->  ${text(b.right)}   stick from symbol ${s.from.cell} bit ${s.from.bit} to symbol ${s.to.cell} bit ${s.to.bit}`);
  }
}
