// Odd One Out: the app's rules (OddPuzzle.kt, OddGame.kt) in JS, to pick a real run. Five numbers, four follow a rule, the player picks the one that does not.
// A right pick shows the rule for a moment and brings the next question; one wrong pick ends the run; all rounds right wins. The EASY level: 8 rounds, level 1 rules, numbers 1..30.
//   node odd.mjs search [from] [to]    runs of the easy level with the rules they use
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 1, LEVEL = 1, ROUNDS = 8;

const isPrime = (n) => { if (n < 2) return false; for (let i = 2; i * i <= n; i++) if (n % i === 0) return false; return true; };
const isSquare = (n) => { let k = 1; while (k * k < n) k++; return k * k === n; };
const digitSum = (n) => String(n).split('').reduce((s, c) => s + +c, 0);
const TRI = new Set([1, 3, 6, 10, 15, 21, 28, 36, 45, 55, 66, 78, 91]), FIB = new Set([1, 2, 3, 5, 8, 13, 21, 34, 55, 89]);
/** [name, first level, test, how the app says it] */
export const RULES = [
  ['Even', 1, (n) => n % 2 === 0, 'even number'], ['Odd', 1, (n) => n % 2 === 1, 'odd number'], ['MultipleOf5', 1, (n) => n % 5 === 0, 'multiple of 5'],
  ['Below10', 1, (n) => n < 10, 'below 10'], ['TwoDigits', 1, (n) => n >= 10, 'two digits'],
  ['MultipleOf3', 2, (n) => n % 3 === 0, 'multiple of 3'], ['MultipleOf4', 2, (n) => n % 4 === 0, 'multiple of 4'], ['Prime', 2, isPrime, 'prime number'], ['Square', 2, isSquare, 'perfect square'],
  ['MultipleOf7', 3, (n) => n % 7 === 0, 'multiple of 7'], ['DigitSumEven', 3, (n) => digitSum(n) % 2 === 0, 'digit sum is even'], ['Triangular', 3, (n) => TRI.has(n), 'triangular number'], ['Fibonacci', 3, (n) => FIB.has(n), 'Fibonacci number'],
];
const MAX_NUMBER = [30, 60, 99];

/** The question of round `round` (from 0) of a run: {numbers, oddIndex, rule}. A question is made so that no other rule singles out a different number (the app's check, repeated). */
export function question(seed, level, round) {
  const rand = mulberry(seed * 7919 + round), pool = [...Array(MAX_NUMBER[level - 1])].map((_, i) => i + 1), rules = RULES.filter((r) => r[1] <= level);
  const shuffle = (a) => { for (let i = a.length - 1; i > 0; i--) { const j = Math.floor(rand() * (i + 1)); [a[i], a[j]] = [a[j], a[i]]; } return a; };
  for (let tries = 0; tries < 500; tries++) {
    const rule = rules[Math.floor(rand() * rules.length)], follows = pool.filter(rule[2]), breaks = pool.filter((x) => !rule[2](x));
    if (follows.length < 4 || !breaks.length) continue;
    const four = shuffle(follows.slice()).slice(0, 4), odd = breaks[Math.floor(rand() * breaks.length)], numbers = shuffle([...four, odd]);
    const clash = RULES.some((other) => other !== rule && (() => { const bad = numbers.filter((x) => !other[2](x)); return bad.length === 1 && bad[0] !== odd; })());
    if (!clash) return { numbers, oddIndex: numbers.indexOf(odd), rule: rule[0], ruleName: rule[3] };
  }
  throw new Error('no question');
}
export const run = (seed, level = LEVEL, rounds = ROUNDS) => [...Array(rounds)].map((_, i) => question(seed, level, i));

if (process.argv[1] && process.argv[1].endsWith('odd.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 15);
  for (let seed = from; seed <= to; seed++) {
    const qs = run(seed), rules = new Set(qs.map((q) => q.rule));
    console.log(`seed ${seed}: ${rules.size} rules: ${qs.map((q) => q.rule + '[' + q.numbers.join(',') + ']@' + q.oddIndex).join(' ')}`);
  }
}
