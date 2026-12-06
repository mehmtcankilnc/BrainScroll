package com.mehmtcan.brainscroll.game.letterswap

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.GameLevels
import com.mehmtcan.brainscroll.game.wordle.WordList
import kotlin.random.Random

/**
 * Makes the boards of letter swap from the word list of a language: six answers that fit together (three across, three down, crossing on
 * their first, middle and last letters), then letters mixed up by random swaps until the board needs the number of swaps of the level.
 *
 * A board is only kept when it has **one** solution: no other way to set the 16 loose letters so that all six words are words of the
 * answer list (the words a player knows), with the corners and the middle where they are. The big valid list is not used for this: it
 * holds so many rare words that most boards of some languages would have a second way nobody could find. The board only depends on the seed and the list.
 */
object LetterSwapGenerator {
    private const val BOARDS = 40
    private const val SOLUTION_TRIES = 200_000
    private const val MIX_TRIES = 400
    private const val SEARCH_LIMIT = 400_000

    fun generate(seed: Int, list: WordList, difficulty: Difficulty): LetterSwapPuzzle = generate(seed, list, GameLevels.letterSwap(difficulty))

    fun generate(seed: Int, list: WordList, shape: GameLevels.LetterSwapShape): LetterSwapPuzzle {
        val random = Random(seed)
        val words = Words(list)
        var fallback: String? = null
        repeat(BOARDS) {
            val solution = words.randomSolution(random) ?: return@repeat
            if (fallback == null) fallback = solution
            if (!words.isUnique(solution)) return@repeat
            mix(list, solution, shape, random)?.let { return it }
        }
        // No board with one solution was found (a language with a very small list): the first board that fits will do.
        val solution = fallback ?: error("no board of letter swap fits the ${list.language} list")
        return mix(list, solution, shape, random) ?: LetterSwapPuzzle(list.language, solution, random.nextInt(), shape.minPar + 1)
    }

    /** True if the board of [puzzle] has one solution among the answers of [list] (for tests). */
    fun hasOneSolution(puzzle: LetterSwapPuzzle, list: WordList): Boolean = Words(list).isUnique(puzzle.solution)

    /** Boards (as the 21 letters of their solution) before the check for one solution, and how many of them have one (for tests). */
    fun uniquenessRate(list: WordList, boards: Int, seed: Int): Pair<Int, Int> {
        val random = Random(seed)
        val words = Words(list)
        var unique = 0
        repeat(boards) { words.randomSolution(random)?.let { if (words.isUnique(it)) unique++ } }
        return boards to unique
    }

    /** Draws mixings of [solution] until one needs a number of swaps the level allows. */
    private fun mix(list: WordList, solution: String, shape: GameLevels.LetterSwapShape, random: Random): LetterSwapPuzzle? {
        repeat(MIX_TRIES) {
            val swaps = random.nextInt(shape.minPar, shape.maxPar + 3)
            val puzzle = LetterSwapPuzzle(list.language, solution, random.nextInt(), swaps)
            if (puzzle.par in shape.minPar..shape.maxPar) return puzzle
        }
        return null
    }

    /** The word lists of one language, arranged for finding boards. */
    private class Words(val list: WordList) {
        /** The answers by their first, middle and last letters: the letters where a word crosses another. */
        private val answersByCross: Map<String, List<String>> = list.answers.groupBy { it.cross() }
        private val byEnds = list.answers.groupBy { "${it[0]}${it[4]}" }
        private val byMiddle = list.answers.groupBy { it[2] }
        private val byCross = answersByCross

        private fun String.cross() = "${this[0]}${this[2]}${this[4]}"

        /** Six different answers that fit together, as the 21 letters of a board, or null if none was found. */
        fun randomSolution(random: Random): String? {
            val answers = list.answers
            repeat(SOLUTION_TRIES) {
                val across = List(3) { answers[random.nextInt(answers.size)] }
                if (across.distinct().size < 3) return@repeat
                val down = (0..2).map { c ->
                    val column = c * 2
                    val options = answersByCross["${across[0][column]}${across[1][column]}${across[2][column]}"] ?: return@repeat
                    options[random.nextInt(options.size)]
                }
                if ((across + down).distinct().size < 6) return@repeat
                val board = CharArray(LetterSwapGrid.CELLS) { ' ' }
                across.forEachIndexed { i, word -> word.forEachIndexed { k, ch -> board[LetterSwapGrid.words[i][k]] = ch } }
                down.forEachIndexed { i, word -> word.forEachIndexed { k, ch -> board[LetterSwapGrid.words[3 + i][k]] = ch } }
                return LetterSwapPuzzle.text(board)
            }
            return null
        }

        /**
         * True if the loose letters of [solution] can be set in no other way that makes six words of the answer list. It looks for a second
         * way: the three words across first (their ends or their middle are fixed), then the words down from what is left.
         */
        fun isUnique(solution: String): Boolean {
            val board = LetterSwapPuzzle.board(solution)
            val left = HashMap<Char, Int>()
            for (cell in LetterSwapGrid.movable) left[board[cell]] = (left[board[cell]] ?: 0) + 1
            var found = 0
            var steps = 0

            fun take(letter: Char): Boolean {
                val n = left[letter] ?: 0
                if (n == 0) return false
                left[letter] = n - 1
                return true
            }

            fun give(letter: Char) {
                left[letter] = (left[letter] ?: 0) + 1
            }

            // Takes the letters of [word] at [positions] (all or nothing); returns the ones taken, or null.
            fun takeAll(word: String, positions: List<Int>): List<Char>? {
                val taken = ArrayList<Char>()
                for (p in positions) {
                    if (!take(word[p])) {
                        taken.forEach { give(it) }
                        return null
                    }
                    taken += word[p]
                }
                return taken
            }

            fun down(across: List<String>, column: Int): Boolean {
                // Columns 0, 2 and 4 in turn; [column] is the index (0 to 2).
                if (column == 3) {
                    found++
                    return found > 1
                }
                val c = column * 2
                for (word in byCross["${across[0][c]}${across[1][c]}${across[2][c]}"] ?: return false) {
                    if (steps++ > SEARCH_LIMIT) return true
                    val taken = takeAll(word, listOf(1, 3)) ?: continue
                    val stop = down(across, column + 1)
                    taken.forEach { give(it) }
                    if (stop) return true
                }
                return false
            }

            // Row 0 and row 4 have both ends fixed; row 2 has its middle fixed.
            val top = byEnds["${board[0]}${board[4]}"] ?: return false
            val bottom = byEnds["${board[20]}${board[24]}"] ?: return false
            val middle = byMiddle[board[12]] ?: return false
            for (a in top) {
                val ta = takeAll(a, listOf(1, 2, 3)) ?: continue
                for (c in bottom) {
                    val tc = takeAll(c, listOf(1, 2, 3)) ?: continue
                    for (b in middle) {
                        if (steps++ > SEARCH_LIMIT) return false
                        val tb = takeAll(b, listOf(0, 1, 3, 4)) ?: continue
                        val stop = down(listOf(a, b, c), 0)
                        tb.forEach { give(it) }
                        if (stop) {
                            tc.forEach { give(it) }
                            ta.forEach { give(it) }
                            return false
                        }
                    }
                    tc.forEach { give(it) }
                }
                ta.forEach { give(it) }
            }
            return found == 1
        }
    }
}
