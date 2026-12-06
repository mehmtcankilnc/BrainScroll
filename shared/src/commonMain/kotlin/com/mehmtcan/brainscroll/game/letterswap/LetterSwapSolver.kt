package com.mehmtcan.brainscroll.game.letterswap

/**
 * How many swaps a board needs. Every misplaced cell holds a letter that another cell wants: draw an arrow from the letter it holds to the
 * letter it should hold. Each letter has as many arrows in as out, so the arrows split into closed loops, and a loop of n arrows is put right with
 * n - 1 swaps. The fewest swaps are the arrows minus the most loops the arrows can be split into.
 */
object LetterSwapSolver {
    /** The fewest swaps that bring [current] to [solution] (boards of 25 letters, only the cells that exist count). */
    fun minSwaps(current: CharArray, solution: CharArray): Int {
        val from = ArrayList<Char>()
        val to = ArrayList<Char>()
        for (cell in LetterSwapGrid.cells) {
            if (current[cell] != solution[cell]) {
                from += current[cell]
                to += solution[cell]
            }
        }
        if (from.isEmpty()) return 0
        return from.size - Loops(from.toCharArray(), to.toCharArray()).most((1 shl from.size) - 1)
    }

    private class Loops(val from: CharArray, val to: CharArray) {
        private val memo = HashMap<Int, Int>()

        /** The most closed loops the arrows of [mask] (one bit for each) split into. */
        fun most(mask: Int): Int {
            if (mask == 0) return 0
            memo[mask]?.let { return it }
            val first = mask.countTrailingZeroBits()
            val start = from[first]
            var best = 0
            fun walk(node: Char, used: Int, seen: String) {
                for (arrow in from.indices) {
                    if (mask and (1 shl arrow) == 0 || used and (1 shl arrow) != 0 || from[arrow] != node) continue
                    val next = to[arrow]
                    if (next == start) {
                        best = maxOf(best, 1 + most(mask and (used or (1 shl arrow)).inv()))
                    } else if (next !in seen) {
                        walk(next, used or (1 shl arrow), seen + next)
                    }
                }
            }
            walk(to[first], 1 shl first, "$start${to[first]}")
            memo[mask] = best
            return best
        }
    }

    /** A swap that is part of the fewest: [from] holds the letter that belongs in [to]. */
    class Swap(val from: Int, val to: Int, val bothHome: Boolean, val finishesWord: Boolean)

    /**
     * A swap of two movable cells after which the board needs one swap fewer, preferring one that puts both letters home, then one that
     * finishes a word. Null when the board is solved.
     */
    fun hint(current: CharArray, solution: CharArray): Swap? {
        val par = minSwaps(current, solution)
        if (par == 0) return null
        var best: Swap? = null
        var bestScore = -1
        for (a in LetterSwapGrid.movable) {
            if (current[a] == solution[a]) continue
            for (b in LetterSwapGrid.movable) {
                if (a == b || current[b] == solution[b] || current[a] != solution[b]) continue
                val after = current.copyOf()
                after[a] = current[b]
                after[b] = current[a]
                if (minSwaps(after, solution) != par - 1) continue
                val bothHome = current[b] == solution[a]
                val finishes = (LetterSwapGrid.wordsOf(a) + LetterSwapGrid.wordsOf(b)).distinct().any { w ->
                    LetterSwapGrid.words[w].all { after[it] == solution[it] } && !LetterSwapGrid.words[w].all { current[it] == solution[it] }
                }
                val score = (if (bothHome) 2 else 0) + (if (finishes) 1 else 0)
                if (score > bestScore) {
                    bestScore = score
                    best = Swap(a, b, bothHome, finishes)
                }
            }
        }
        return best
    }
}
