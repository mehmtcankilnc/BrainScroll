package com.mehmtcan.brainscroll.game.letterswap

enum class LetterSwapStatus { Playing, Won }

/** What a swap did. */
enum class LetterSwapResult {
    /** Nothing changed (a board that is won, a locked cell, a cell that is not on the board, the same cell twice). */
    Ignored,

    /** The two letters traded places. */
    Swapped,

    /** The swap put the last letters home: the board is won. */
    Solved,
}

/** The picture of the board for the UI. */
data class LetterSwapState(
    val puzzle: LetterSwapPuzzle,
    /** The letter on each cell (25 of them, a space where there is no cell). */
    val letters: String,
    /** Swaps made so far (an undone swap is taken back). */
    val moves: Int,
    val status: LetterSwapStatus,
) {
    /** How each cell stands: null where there is no cell. */
    val colors: List<LetterSwapColor?> by lazy { LetterSwapColors.of(letters.toCharArray(), puzzle.solutionBoard) }
}

/** The colours of the letters, as in the word puzzle: right place, in the word but elsewhere, not in the word. Counted for each word. */
object LetterSwapColors {
    fun of(letters: CharArray, solution: CharArray): List<LetterSwapColor?> {
        val result = arrayOfNulls<LetterSwapColor>(LetterSwapGrid.CELLS)
        for (cell in LetterSwapGrid.cells) result[cell] = if (letters[cell] == solution[cell]) LetterSwapColor.Correct else LetterSwapColor.Absent
        for (word in LetterSwapGrid.words) {
            val left = HashMap<Char, Int>()
            for (cell in word) if (letters[cell] != solution[cell]) left[solution[cell]] = (left[solution[cell]] ?: 0) + 1
            for (cell in word) {
                if (letters[cell] == solution[cell]) continue
                val count = left[letters[cell]] ?: 0
                if (count > 0) {
                    left[letters[cell]] = count - 1
                    if (result[cell] == LetterSwapColor.Absent) result[cell] = LetterSwapColor.Present
                }
            }
        }
        return result.toList()
    }
}

/**
 * The rules of letter swap, free of UI and time. Two letters of the movable cells trade places; a swap can be taken back. The board is
 * won when every letter is in place. There is no losing: the result is the number of swaps, and the fewest possible is the board's par.
 */
class LetterSwapGame(private val puzzle: LetterSwapPuzzle) {
    private val letters = LetterSwapPuzzle.board(puzzle.start)
    private var moves = 0
    private var won = false
    private val history = ArrayList<Pair<Int, Int>>()

    val isFinished: Boolean get() = won

    val state: LetterSwapState get() = LetterSwapState(puzzle, letters.concatToString(), moves, if (won) LetterSwapStatus.Won else LetterSwapStatus.Playing)

    val canUndo: Boolean get() = !won && history.isNotEmpty()

    /** Swaps the letters of the cells [a] and [b]. */
    fun swap(a: Int, b: Int): LetterSwapResult {
        if (won || a == b || a !in LetterSwapGrid.movable || b !in LetterSwapGrid.movable) return LetterSwapResult.Ignored
        exchange(a, b)
        moves++
        history += a to b
        if (isSolved()) {
            won = true
            return LetterSwapResult.Solved
        }
        return LetterSwapResult.Swapped
    }

    /** Takes back the last swap. Returns false when there is none. */
    fun undo(): Boolean {
        if (!canUndo) return false
        val (a, b) = history.removeAt(history.lastIndex)
        exchange(a, b)
        moves--
        return true
    }

    /** Puts every letter back as at the start. Returns false when nothing was moved (or the board is won). */
    fun restart(): Boolean {
        if (won || (moves == 0 && history.isEmpty())) return false
        val start = LetterSwapPuzzle.board(puzzle.start)
        for (cell in LetterSwapGrid.cells) letters[cell] = start[cell]
        moves = 0
        history.clear()
        return true
    }

    /**
     * Puts back what a saved game holds: the 21 letters and the [savedMoves] made. Returns false if that cannot be a game of this board (other
     * letters, a locked cell that moved, a board that is solved): nothing is changed then. The swaps made before cannot be taken back.
     */
    fun restore(current: String, savedMoves: Int): Boolean {
        if (current.length != LetterSwapGrid.cells.size || savedMoves < 0) return false
        if (current.toList().sorted() != puzzle.solution.toList().sorted()) return false
        val board = LetterSwapPuzzle.board(current)
        if (LetterSwapGrid.locked.any { board[it] != puzzle.solutionBoard[it] }) return false
        if (LetterSwapGrid.cells.all { board[it] == puzzle.solutionBoard[it] }) return false
        for (cell in LetterSwapGrid.cells) letters[cell] = board[cell]
        moves = savedMoves
        history.clear()
        return true
    }

    private fun exchange(a: Int, b: Int) {
        val keep = letters[a]
        letters[a] = letters[b]
        letters[b] = keep
    }

    private fun isSolved() = LetterSwapGrid.cells.all { letters[it] == puzzle.solutionBoard[it] }
}
