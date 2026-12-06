// Word puzzle: the app's rules (GuessEvaluator.kt, WordleGame.kt) and its own English word lists, to pick a real board and play it the way a good player does.
// The Hard level of the app: 5 guesses and "hard mode" (every hint found has to be used in the next guess). Five letters; the answers are the app's pool (en_answers.txt), a guess must be in en_valid.txt.
// The reel guesses with a simple strategy (only words that fit every colour so far, the one whose letters are the most common among them), so every guess is a word the app accepts in hard mode.
//   node wordle.mjs search [opener]    answers that this player finds in exactly 4 guesses
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
const dir = path.join(path.dirname(fileURLToPath(import.meta.url)), '..', '..', 'shared', 'src', 'commonMain', 'composeResources', 'files', 'words');
const read = (f, loc = 'en') => fs.readFileSync(path.join(dir, f), 'utf8').split(/\r?\n/).map((s) => s.trim()).filter((s) => s && !s.startsWith('#') && s.length === 5).map((s) => s.toLocaleUpperCase(loc));   // Turkish: i -> İ, ı -> I (the app's Language.uppercase)
export const VALID = new Set(read('en_valid.txt')), ANSWERS = read('en_answers.txt');
/** The lists of another language (the app's own files): { VALID, ANSWERS }. */
export const listsOf = (lang) => ({ VALID: new Set(read(`${lang}_valid.txt`, lang)), ANSWERS: read(`${lang}_answers.txt`, lang) });
export const REEL_ANSWER = 'ARROW', OPENER = 'CRANE';          // CRANE bgybb, BROAD bgyyb, ARMOR ggbgy, ARROW ggggg: found in 4 guesses, every guess allowed in hard mode

/** 'g' correct, 'y' present, 'b' absent: the app's two passes (exact matches first, then a letter is present while the answer still has an unused one). */
export function evaluate(guess, answer) {
  const res = new Array(5).fill('b'), left = {};
  for (let i = 0; i < 5; i++) { if (guess[i] === answer[i]) res[i] = 'g'; else left[answer[i]] = (left[answer[i]] || 0) + 1; }
  for (let i = 0; i < 5; i++) { if (res[i] === 'g') continue; if ((left[guess[i]] || 0) > 0) { res[i] = 'y'; left[guess[i]]--; } }
  return res.join('');
}
/** Hard mode (WordleGame.usesTheHints): every green stays in its place, every shown letter is in the guess as often as before. */
export function usesHints(guess, rows) {
  for (const { word, res } of rows) {
    for (let i = 0; i < 5; i++) if (res[i] === 'g' && guess[i] !== word[i]) return false;
    for (const ch of new Set(word)) { let shown = 0; for (let i = 0; i < 5; i++) if (word[i] === ch && res[i] !== 'b') shown++; if ([...guess].filter((x) => x === ch).length < shown) return false; }
  }
  return true;
}

/** The guesses of the reel player for `answer`: the opener, then the fitting word whose letters are the most common among the words that still fit. */
export function play(answer, opener = OPENER, max = 6, answers = ANSWERS) {
  const rows = []; let word = opener, pool = answers;
  for (let n = 0; n < max; n++) {
    const res = evaluate(word, answer); rows.push({ word, res, left: pool.length });
    if (word === answer) return rows;
    pool = pool.filter((w) => evaluate(word, w) === res);
    const freq = {}; for (const w of pool) for (const ch of new Set(w)) freq[ch] = (freq[ch] || 0) + 1;
    const score = (w) => [...new Set(w)].reduce((s, ch) => s + freq[ch], 0);
    word = [...pool].sort((a, b) => score(b) - score(a) || (a < b ? -1 : 1))[0];
  }
  return rows;
}

if (process.argv[1] && process.argv[1].endsWith('wordle.mjs') && process.argv[2] === 'search') {
  const opener = (process.argv[3] || OPENER).toUpperCase();
  if (!VALID.has(opener)) throw new Error('opener not in the valid list');
  for (const a of ANSWERS) {
    const rows = play(a, opener); if (rows.length !== 4 || rows[3].word !== a) continue;
    // a story: the first guess has a yellow and a green, the pool is still big after guess 2, every guess is allowed in hard mode
    const ok = rows.every((r, i) => usesHints(r.word, rows.slice(0, i))) && /g/.test(rows[0].res) && /y/.test(rows[0].res) && rows[1].left > 6;
    if (ok) console.log(`${a}: ${rows.map((r) => `${r.word} ${r.res}`).join('  ')}   (fits left: ${rows.map((r) => r.left).join(',')})`);
  }
}
