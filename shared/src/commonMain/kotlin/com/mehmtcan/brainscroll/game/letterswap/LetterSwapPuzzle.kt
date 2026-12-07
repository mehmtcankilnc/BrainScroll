package com.mehmtcan.brainscroll.game.letterswap

import com.mehmtcan.brainscroll.game.wordle.Language
import kotlin.random.Random

/**
 * The shape of the board of letter swap: a 5 by 5 square with the four cells where an odd row meets an odd column left out, so 21 cells
 * are left and they spell six words: three across (rows 0, 2 and 4) and three down (columns 0, 2 and 4). Cells are numbered
 * `row * 5 + column`. The four corners and the middle cell are [locked]: they start in place and never move.
 */
object LetterSwapGrid {
    const val SIZE = 5
    const val CELLS = SIZE * SIZE

    /** The six words: three across, then three down, each as its five cells in reading order. */
    val words: List<List<Int>> =
        listOf(0, 2, 4).map { row -> List(SIZE) { row * SIZE + it } } + listOf(0, 2, 4).map { column -> List(SIZE) { it * SIZE + column } }

    fun exists(cell: Int) = cell in 0 until CELLS && !((cell / SIZE) % 2 == 1 && (cell % SIZE) % 2 == 1)

    /** The 21 cells of the board, in the order a board is written as text. */
    val cells: List<Int> = (0 until CELLS).filter { exists(it) }

    val locked: Set<Int> = setOf(0, 4, 12, 20, 24)

    /** The 16 cells that take part in the swaps. */
    val movable: List<Int> = cells.filter { it !in locked }

    /** The numbers (0 to 5) of the words a cell is part of: one for most cells, two for the cells where a row and a column cross. */
    fun wordsOf(cell: Int): List<Int> = words.indices.filter { cell in words[it] }
}

/** What a letter on the board tells the player, as in the word puzzle. */
enum class LetterSwapColor { Correct, Present, Absent }

/**
 * A board of letter swap: the six words (the [solution]) and how the letters were mixed up (a [scrambleSeed] and the number of random
 * [swaps] it made). The mixed board follows from these three, so a board is saved as text (see [encode]) and always comes back the same.
 * [solution] and the boards are written as 21 letters, in the order of [LetterSwapGrid.cells].
 */
class LetterSwapPuzzle(val language: Language, val solution: String, val scrambleSeed: Int, val swaps: Int) {
    init {
        require(solution.length == LetterSwapGrid.cells.size) { "solution ${solution.length}" }
        require(swaps in 1..MAX_SWAPS) { "swaps $swaps" }
    }

    /** The board at the start: the solution with [swaps] random swaps made on it. */
    val start: String by lazy { mix(solution, scrambleSeed, swaps) }

    /** The letters of the solution by cell (a space on the four cells that are not on the board). */
    val solutionBoard: CharArray by lazy { board(solution) }

    /** The six words of the solution, in the order of [LetterSwapGrid.words]. */
    val solutionWords: List<String> by lazy { LetterSwapGrid.words.map { cells -> CharArray(cells.size) { solutionBoard[cells[it]] }.concatToString() } }

    /** The fewest swaps that bring [start] to the solution. */
    val par: Int by lazy { LetterSwapSolver.minSwaps(board(start), solutionBoard) }

    /** The solution, then the seed and the number of swaps in base 36: at most 29 characters, a word of a language and a few digits. */
    fun encode(): String = solution + scrambleSeed.toUInt().toString(36) + "-" + swaps.toString(36)

    override fun equals(other: Any?) =
        other is LetterSwapPuzzle && language == other.language && solution == other.solution && scrambleSeed == other.scrambleSeed && swaps == other.swaps

    override fun hashCode() = 31 * (31 * solution.hashCode() + scrambleSeed) + swaps

    companion object {
        const val MAX_SWAPS = 35
        private const val PAIR_TRIES = 6

        /** A board as 25 letters by cell, from the 21 letters of its text. */
        fun board(text: String): CharArray {
            val letters = CharArray(LetterSwapGrid.CELLS) { ' ' }
            LetterSwapGrid.cells.forEachIndexed { i, cell -> letters[cell] = text[i] }
            return letters
        }

        /** The 21 letters of a board of 25. */
        fun text(board: CharArray): String = CharArray(LetterSwapGrid.cells.size) { board[LetterSwapGrid.cells[it]] }.concatToString()

        /**
         * [solution] with [swaps] swaps of two different letters of the movable cells, drawn from [seed]. Each swap is one that makes the board
         * need one more swap when a few tries find such a pair, so the board is as mixed up as the number of swaps allows. The same in every run.
         */
        fun mix(solution: String, seed: Int, swaps: Int): String {
            val letters = board(solution)
            val solutionBoard = board(solution)
            val random = Random(seed)
            val movable = LetterSwapGrid.movable
            var made = 0
            var guard = 0
            var par = 0
            while (made < swaps && guard++ < 10_000) {
                var pick: Pair<Int, Int>? = null
                var tries = 0
                while (tries < PAIR_TRIES) {
                    val a = movable[random.nextInt(movable.size)]
                    val b = movable[random.nextInt(movable.size)]
                    if (letters[a] == letters[b]) continue
                    tries++
                    pick = a to b
                    val keep = letters[a]
                    letters[a] = letters[b]
                    letters[b] = keep
                    val after = LetterSwapSolver.minSwaps(letters, solutionBoard)
                    letters[b] = letters[a]
                    letters[a] = keep
                    if (after > par) {
                        par = after
                        break
                    }
                    if (tries == PAIR_TRIES) par = after
                }
                val (a, b) = pick ?: break
                val keep = letters[a]
                letters[a] = letters[b]
                letters[b] = keep
                made++
            }
            return text(letters)
        }

        /** Reads what [encode] wrote. Null if it is not a board, so a saved game of another kind starts a new one. */
        fun decode(language: Language, text: String): LetterSwapPuzzle? {
            val size = LetterSwapGrid.cells.size
            if (text.length < size + 3) return null
            val solution = text.substring(0, size)
            if (!solution.all { it in language.alphabet }) return null
            val rest = text.substring(size).split('-')
            if (rest.size != 2) return null
            val seed = rest[0].toUIntOrNull(36)?.toInt() ?: return null
            val swaps = rest[1].toIntOrNull(36) ?: return null
            if (swaps !in 1..MAX_SWAPS) return null
            return LetterSwapPuzzle(language, solution, seed, swaps)
        }
    }
}
