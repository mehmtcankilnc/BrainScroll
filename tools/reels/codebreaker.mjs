// Code Breaker: the app's rules (CodePuzzle.kt, CodeGame.kt) and generator/solver (CodeGenerator.kt, the Hard level) in JS, to pick a real hard board for the reel.
// A secret code of 5 pegs, 8 colours, a colour may repeat. A guess is scored peg by peg like the word puzzle: a solid green ring = right colour in the right place, a dashed green ring = the colour is in the
// code but elsewhere, a grey ring = no more of that colour. There is no limit to the tries; the result is the number of guesses.
// The reel plays like a careful player: a fixed first guess, then always a code that still fits every clue so far (the app's own CodeSolver.nextGuess).
//   node codebreaker.mjs search [opener] [from] [to]    boards solved in exactly 5 guesses
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 104, OPENER = [0, 1, 2, 3, 3];   // code 77513: 5 guesses, one code left after the 4th (the last clue gives it away)
export const COLORS = 8, LENGTH = 5;

/** 'E' exact, 'P' present, 'A' absent, peg by peg (the app's two passes). */
export function feedback(secret, guess) {
  const marks = new Array(secret.length).fill('A'), left = new Array(8).fill(0);
  for (let i = 0; i < secret.length; i++) { if (secret[i] === guess[i]) marks[i] = 'E'; else left[secret[i]]++; }
  for (let i = 0; i < secret.length; i++) { if (marks[i] !== 'E' && left[guess[i]] > 0) { marks[i] = 'P'; left[guess[i]]--; } }
  return marks.join('');
}
export function generate(seed, length = LENGTH, colors = COLORS) { const rand = mulberry(seed); return Array.from({ length }, () => Math.floor(rand() * colors)); }
export const allCodes = (colors = COLORS, length = LENGTH) => { const out = []; const rec = (p) => { if (p.length === length) { out.push(p); return; } for (let c = 0; c < colors; c++) rec(p.concat([c])); }; rec([]); return out; };
const ALL = allCodes();
export const candidates = (guesses) => ALL.filter((code) => guesses.every((g) => feedback(code, g.colors) === g.fb));

/** The reel player: the opener, then the first code that fits every clue (the app's CodeSolver.nextGuess). */
export function play(secret, opener = OPENER, max = 12) {
  const guesses = []; let guess = opener;
  for (let n = 0; n < max; n++) {
    const fb = feedback(secret, guess), left = n === 0 ? ALL.length : candidates(guesses).length;
    guesses.push({ colors: guess, fb, left });
    if (fb === 'EEEEE') return guesses;
    guess = candidates(guesses)[0];
  }
  return guesses;
}

if (process.argv[1] && process.argv[1].endsWith('codebreaker.mjs') && process.argv[2] === 'search') {
  const opener = (process.argv[3] || OPENER.join('')).split('').map(Number), from = +(process.argv[4] || 1), to = +(process.argv[5] || 60);
  for (let seed = from; seed <= to; seed++) {
    const secret = generate(seed), g = play(secret, opener); if (g.length !== 5) continue;
    // a story: after the 4th guess only one code is left (the last clue gives it away), and the rings are of every kind along the way
    const after4 = candidates(g.slice(0, 4)).length, kinds = new Set(g.slice(0, 4).join('').split('')).size;
    console.log(`seed ${seed}: ${secret.join('')}  ${g.map((x) => `${x.colors.join('')} ${x.fb}`).join(' | ')}   fits after guess 4: ${after4}`);
  }
}
