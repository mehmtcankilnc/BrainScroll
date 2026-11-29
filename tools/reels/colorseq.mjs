// Color Sequence: the app's rules (ColorSeqPuzzle.kt, ColorSeqGame.kt) in JS, to pick a real run. The screen lights a round (its first L lights of one long sequence), the player touches the buttons in the same order
// from memory; all right: the next round with one more light; one wrong button ends the run (its result is the rounds cleared).
// The HARD level: 6 buttons, rounds of 1..12 lights, 400 ms a light (lit for 70% of it).
//   node colorseq.mjs search [from] [to]    sequences (the first lights of each)
import { mulberry } from './sudoku.mjs';
export const REEL_SEED = 2, BUTTONS = 6, START = 1, TARGET = 12, STEP_MS = 400;
export const NAMES = ['red triangle', 'blue square', 'green circle', 'yellow star', 'violet diamond', 'orange hexagon'];

/** The whole sequence: the same button never comes three times in a row (the app's rule; mulberry instead of Kotlin's Random). */
export function sequence(seed, buttons = BUTTONS, target = TARGET) {
  const rand = mulberry(seed * 7919 + 13), out = [];
  while (out.length < target) { const next = Math.floor(rand() * buttons); if (out.length >= 2 && out[out.length - 1] === next && out[out.length - 2] === next) continue; out.push(next); }
  return out;
}
export const lengthIn = (round, start = START) => start + round;
export const steps = (seq, round) => seq.slice(0, lengthIn(round));
/** The app's own sound ladder: a note of the pentatonic ladder, low to high from the first button to the last. */
export const noteIndex = (button, buttons = BUTTONS) => Math.min(9, Math.max(0, Math.floor(button * 9 / Math.max(buttons - 1, 1))));
/** Plays a run with the app's rules: `taps` are the buttons touched in order (across rounds). Returns {cleared, missed, expected} where missed is -1 when nothing was missed. */
export function play(seq, taps, rounds = TARGET - START + 1) {
  let cleared = 0, entered = 0;
  for (const b of taps) {
    const st = steps(seq, cleared);
    if (b !== st[entered]) return { cleared, missed: b, expected: st[entered], won: false };
    entered++;
    if (entered >= st.length) { entered = 0; cleared++; if (cleared >= rounds) return { cleared, missed: -1, expected: -1, won: true }; }
  }
  return { cleared, missed: -1, expected: -1, won: false };
}

if (process.argv[1] && process.argv[1].endsWith('colorseq.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 12);
  for (let seed = from; seed <= to; seed++) console.log(`seed ${seed}: ${sequence(seed).slice(0, 8).join(' ')}`);
}
