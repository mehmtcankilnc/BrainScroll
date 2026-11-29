// Queens: the app's rules (QueensSolver.kt / QueensGame.kt) in JS, to pick a hard board for the reel and to play it with forced moves only.
// The app's queens is the n-queens puzzle: one queen in every row and column, no two on a diagonal; some queens are locked from the start.
// The hard level is 7 x 7 with ONE locked queen, so six queens are left to place (the "Fewest 6" chip).
//   node queens.mjs search    every locked cell of the 7 x 7 board that leaves exactly one solution, and whether the six queens can be placed by forced moves
export const SIZE = 7, LOCKED = 1;
// the reel's board: the locked queen (cell 25, row 3 column 4: the middle of the board) leaves 4 full placements; no locked cell of the 7 x 7 board leaves
// only one, and none can be finished by forced moves alone, so the reel never says "one way" and never says "no guessing"
export const REEL_LOCKED = 25;

const abs = Math.abs;
/** Every full placement of `size` queens that holds all the `fixed` cells, each as the cells in row order. */
export function solutions(size, fixed = new Set()) {
  const found = [], cols = new Array(size).fill(-1);
  const place = (row) => {
    if (row === size) { found.push(cols.map((c, r) => r * size + c)); return; }
    for (let c = 0; c < size; c++) {
      const cell = row * size + c, fixedInRow = [...fixed].find((f) => Math.floor(f / size) === row);
      if (fixedInRow !== undefined && fixedInRow !== cell) continue;
      let free = true; for (let a = 0; a < row; a++) if (cols[a] === c || abs(cols[a] - c) === row - a) { free = false; break; }
      if (!free) continue;
      cols[row] = c; place(row + 1);
    }
  };
  place(0);
  return found;
}
const attacks = (n, a, b) => { const dr = Math.floor(a / n) - Math.floor(b / n), dc = (a % n) - (b % n); return dr === 0 || dc === 0 || abs(dr) === abs(dc); };

/**
 * The order a person can place the rest in without guessing: again and again a row or a column that has exactly ONE cell not attacked by a queen
 * already on the board. Returns [{ cell, by: 'row'|'column' }] or null if a guess would be needed.
 */
export function forcedOrder(size, locked) {
  const queens = [...locked], order = [];
  const free = (c) => queens.every((q) => !attacks(size, q, c));
  while (queens.length < size) {
    let step = null;
    for (let r = 0; r < size && !step; r++) {
      if (queens.some((q) => Math.floor(q / size) === r)) continue;
      const cells = [...Array(size)].map((_, c) => r * size + c).filter(free);
      if (cells.length === 1) step = { cell: cells[0], by: 'row' };
    }
    for (let c = 0; c < size && !step; c++) {
      if (queens.some((q) => q % size === c)) continue;
      const cells = [...Array(size)].map((_, r) => r * size + c).filter(free);
      if (cells.length === 1) step = { cell: cells[0], by: 'column' };
    }
    if (!step) return null;
    queens.push(step.cell); order.push(step);
  }
  return order;
}

if (process.argv[1] && process.argv[1].endsWith('queens.mjs') && process.argv[2] === 'search') {
  for (let cell = 0; cell < SIZE * SIZE; cell++) {
    const s = solutions(SIZE, new Set([cell]));
    if (s.length !== 1) continue;
    const f = forcedOrder(SIZE, [cell]);
    console.log(`locked ${cell} (row ${Math.floor(cell / SIZE)}, col ${cell % SIZE}): 1 solution, forced ${f ? f.map((x) => x.cell).join(',') : 'no'}`);
  }
}
