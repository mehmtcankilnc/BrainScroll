// Memory match: the app's rules (MemoryGame.kt) and layout (newLayout) in JS, to pick a real hard board (8 pairs, a 4 x 4 grid) and play it the way a player with a good memory does.
// A move is two cards turned over. Equal cards stay (a match); different cards are a mistake and stay face up until the next tap (or 1.4 s), then turn back.
// The reel plays real rules on a real layout: the player looks at cards, and from the second move on uses what they have seen (no peeking: a card is only used once it was turned over).
//   node memory.mjs search [from] [to]    layouts with the moves and mistakes of this player
import { mulberry } from './sudoku.mjs';
export const SYMBOLS = ['circle', 'triangle', 'star', 'heart', 'diamond', 'square', 'plus', 'moon'];
export const REEL_SEED = 19;                   // 10 moves, 2 mistakes: a lucky first pair, then pairs remembered

export function layout(seed, pairs = 8) {
  const rand = mulberry(seed), int = (k) => Math.floor(rand() * k);
  const shuffled = (a) => { const x = a.slice(); for (let i = x.length - 1; i > 0; i--) { const j = int(i + 1); [x[i], x[j]] = [x[j], x[i]]; } return x; };
  const syms = shuffled([...Array(SYMBOLS.length).keys()]).slice(0, pairs);
  return shuffled(syms.concat(syms));
}

/** A player with a good memory: a pair already seen is taken first; else a new card, and if it matches one seen, that one; else another new card. Returns the moves [{a, b, match, recall}]. */
export function play(lay, seed = 1) {
  const rand = mulberry(seed * 7919 + 13), int = (k) => Math.floor(rand() * k);
  const seen = new Set(), matched = new Set(), moves = [];
  const unseen = () => lay.map((_, i) => i).filter((i) => !seen.has(i) && !matched.has(i));
  while (matched.size < lay.length) {
    // a pair that is already known
    let pair = null;
    for (const i of seen) { if (matched.has(i)) continue; for (const j of seen) if (j > i && !matched.has(j) && lay[i] === lay[j]) { pair = [i, j]; break; } if (pair) break; }
    if (pair) { moves.push({ a: pair[0], b: pair[1], match: true, recall: true }); matched.add(pair[0]); matched.add(pair[1]); continue; }
    const pool = unseen(), a = pool[int(pool.length)]; seen.add(a);
    const known = [...seen].find((i) => i !== a && !matched.has(i) && lay[i] === lay[a]);
    if (known !== undefined) { moves.push({ a, b: known, match: true, recall: true }); matched.add(a); matched.add(known); continue; }
    const rest = unseen().filter((i) => i !== a), b = rest[int(rest.length)]; seen.add(b);
    if (lay[a] === lay[b]) { moves.push({ a, b, match: true, recall: false }); matched.add(a); matched.add(b); }
    else moves.push({ a, b, match: false, recall: false });
  }
  return moves;
}

if (process.argv[1] && process.argv[1].endsWith('memory.mjs') && process.argv[2] === 'search') {
  const from = +(process.argv[3] || 1), to = +(process.argv[4] || 30);
  for (let seed = from; seed <= to; seed++) {
    const lay = layout(seed), mv = play(lay, seed), mistakes = mv.filter((m) => !m.match).length, lucky = mv.filter((m) => m.match && !m.recall).length;
    console.log(`seed ${seed}: ${mv.length} moves, ${mistakes} mistakes, ${lucky} lucky matches | ${lay.join('')} | ${mv.map((m) => `${m.a}${m.match ? '=' : 'x'}${m.b}`).join(' ')}`);
  }
}
