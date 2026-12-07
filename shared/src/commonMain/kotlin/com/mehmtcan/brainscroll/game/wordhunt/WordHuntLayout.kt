package com.mehmtcan.brainscroll.game.wordhunt

import kotlin.random.Random

/**
 * Where the words of a word hunt lie: [letters] is the grid row by row (`rows * cols` letters, no gap) and [paths] gives, for each word
 * (in the order they were given), the cells it was laid on, first letter first. A path goes from a cell to a neighbour (also
 * diagonally) and never uses a cell twice; no two paths share a cell.
 */
class WordHuntLayout(val rows: Int, val cols: Int, val letters: String, val paths: List<List<Int>>) {
    companion object {
        /** The rows and columns of a grid of [area] cells: at most 6 rows, so the cells stay big on a short screen; the bigger grids are wider than tall. Null if the area is not offered. */
        fun sizeOf(area: Int): Pair<Int, Int>? = when (area) {
            15 -> 5 to 3
            16 -> 4 to 4
            18 -> 6 to 3
            20 -> 5 to 4
            21 -> 3 to 7
            24 -> 6 to 4
            25 -> 5 to 5
            28 -> 4 to 7
            30 -> 6 to 5
            35 -> 5 to 7
            36 -> 6 to 6
            42 -> 6 to 7
            else -> null
        }

        /** The cells next to [cell] (eight of them inside the grid, fewer at the edge). */
        fun neighbours(cell: Int, rows: Int, cols: Int): List<Int> {
            val r = cell / cols
            val c = cell % cols
            val out = ArrayList<Int>(8)
            for (dr in -1..1) for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val nr = r + dr
                val nc = c + dc
                if (nr in 0 until rows && nc in 0 until cols) out += nr * cols + nc
            }
            return out
        }

        /** True when [a] and [b] are different cells next to each other. */
        fun adjacent(a: Int, b: Int, cols: Int): Boolean {
            val dr = a / cols - b / cols
            val dc = a % cols - b % cols
            return a != b && dr in -1..1 && dc in -1..1
        }

        /**
         * Lays [words] on a `rows * cols` grid with no gap, as paths picked at random by [random]. Null if no layout was found within the
         * [budget] of search steps. The words must have as many letters as the grid has cells.
         */
        fun make(words: List<String>, rows: Int, cols: Int, random: Random, budget: Int = 60_000): WordHuntLayout? {
            val area = rows * cols
            require(words.sumOf { it.length } == area) { "the words do not fill the grid" }
            val packer = Packer(rows, cols, words.map { it.length }, random, budget)
            val paths = packer.pack() ?: return null
            val letters = CharArray(area)
            for ((i, path) in paths.withIndex()) for ((k, cell) in path.withIndex()) letters[cell] = words[i][k]
            return WordHuntLayout(rows, cols, letters.concatToString(), paths)
        }

        /** True when [word] can be spelled on [letters] along a path of neighbouring cells (each cell once), in the direction it is written. */
        fun traces(letters: String, rows: Int, cols: Int, word: String): Boolean = starts(letters, rows, cols, word).isNotEmpty()

        /** The cells a path that spells [word] (as written) can start from. */
        fun starts(letters: String, rows: Int, cols: Int, word: String): List<Int> {
            val seen = BooleanArray(letters.length)
            fun go(cell: Int, i: Int): Boolean {
                if (letters[cell] != word[i]) return false
                if (i == word.length - 1) return true
                seen[cell] = true
                var found = false
                for (n in neighbours(cell, rows, cols)) if (!seen[n] && go(n, i + 1)) { found = true; break }
                seen[cell] = false
                return found
            }
            return letters.indices.filter { go(it, 0) }
        }
    }

    /** Packs paths of the given lengths into the grid, the first free cell of each step being an end of the next path. */
    private class Packer(val rows: Int, val cols: Int, val lengths: List<Int>, val random: Random, val budget: Int) {
        val cells = rows * cols
        val grid = IntArray(cells) { -1 }
        val used = BooleanArray(lengths.size)
        val paths = arrayOfNulls<List<Int>>(lengths.size)
        val neighbours = Array(cells) { neighbours(it, rows, cols).toIntArray() }
        var nodes = 0

        fun pack(): List<List<Int>>? = if (search()) paths.map { it!! } else null

        /** Every free region must be as big as some set of the words left could fill (a region of 5 cells with words of 3 and 4 left cannot be filled). */
        private fun regionsOk(): Boolean {
            var sums = 1L
            for (i in lengths.indices) if (!used[i]) sums = sums or (sums shl lengths[i])
            val seen = BooleanArray(cells)
            val stack = IntArray(cells)
            for (start in 0 until cells) {
                if (grid[start] >= 0 || seen[start]) continue
                var top = 0
                stack[top++] = start
                seen[start] = true
                var size = 0
                while (top > 0) {
                    val c = stack[--top]
                    size++
                    for (n in neighbours[c]) if (grid[n] < 0 && !seen[n]) {
                        seen[n] = true
                        stack[top++] = n
                    }
                }
                if (size >= 63 || (sums shr size) and 1L == 0L) return false
            }
            return true
        }

        private fun search(): Boolean {
            if (++nodes > budget) return false
            val first = grid.indexOfFirst { it < 0 }
            if (first < 0) return used.all { it }
            if (used.all { it } || !regionsOk()) return false
            val tried = HashSet<Int>()
            for (word in lengths.indices.filter { !used[it] }.shuffled(random)) {
                if (!tried.add(lengths[word])) continue
                if (extend(first, 0, word, IntArray(lengths[word]))) return true
                if (nodes > budget) return false
            }
            return false
        }

        private fun extend(cell: Int, depth: Int, word: Int, path: IntArray): Boolean {
            grid[cell] = word
            path[depth] = cell
            if (depth == path.size - 1) {
                used[word] = true
                paths[word] = path.toList()
                if (search()) return true
                used[word] = false
                paths[word] = null
                grid[cell] = -1
                return false
            }
            for (n in neighbours[cell].toList().shuffled(random)) {
                if (grid[n] >= 0) continue
                if (extend(n, depth + 1, word, path)) return true
                if (nodes > budget) break
            }
            grid[cell] = -1
            return false
        }
    }
}
