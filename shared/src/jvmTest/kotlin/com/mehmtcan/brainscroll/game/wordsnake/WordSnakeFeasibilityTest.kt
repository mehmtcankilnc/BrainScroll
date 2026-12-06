package com.mehmtcan.brainscroll.game.wordsnake

import com.mehmtcan.brainscroll.game.topicgroups.TopicGroup
import com.mehmtcan.brainscroll.game.topicgroups.TopicGroupsData
import com.mehmtcan.brainscroll.game.wordle.Language
import java.io.File
import kotlin.random.Random
import kotlin.test.Test

/**
 * A measurement, not a check (plan 6, section 7): can the topic catalog fill a letter grid with no gap, how often does a packing
 * of snake paths succeed and how long does it take, and how often does a topic word that was not placed show up in the grid by
 * chance. It writes its table to build/wordsnake-measure.txt and prints it.
 */
class WordSnakeFeasibilityTest {

    /** Packs words of the given lengths into a rows x cols grid as self-avoiding paths over the 8 neighbours, leaving no cell free. */
    private class Packer(val rows: Int, val cols: Int, val random: Random, val budget: Int) {
        val cells = rows * cols
        val grid = IntArray(cells) { -1 }
        val neighbours: Array<IntArray> = Array(cells) { c ->
            val r = c / cols
            val k = c % cols
            val list = ArrayList<Int>()
            for (dr in -1..1) for (dk in -1..1) {
                if (dr == 0 && dk == 0) continue
                val nr = r + dr
                val nk = k + dk
                if (nr in 0 until rows && nk in 0 until cols) list += nr * cols + nk
            }
            list.toIntArray()
        }
        var nodes = 0
        lateinit var lengths: IntArray
        lateinit var used: BooleanArray
        lateinit var paths: Array<IntArray?>

        fun pack(lens: List<Int>): Array<IntArray?>? {
            lengths = lens.toIntArray()
            used = BooleanArray(lens.size)
            paths = arrayOfNulls(lens.size)
            return if (search()) paths else null
        }

        private fun remainingSums(): Long {
            var sums = 1L
            for (i in lengths.indices) if (!used[i]) sums = sums or (sums shl lengths[i])
            return sums
        }

        private fun regionsOk(): Boolean {
            val sums = remainingSums()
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
            val p = grid.indexOfFirst { it < 0 }
            if (p < 0) return used.all { it }
            if (used.all { it }) return false
            if (!regionsOk()) return false
            val tried = HashSet<Int>()
            val order = lengths.indices.filter { !used[it] }.shuffled(random)
            for (wi in order) {
                if (!tried.add(lengths[wi])) continue
                if (extend(p, 0, wi, IntArray(lengths[wi]))) return true
                if (nodes > budget) return false
            }
            return false
        }

        private fun extend(cell: Int, depth: Int, wi: Int, path: IntArray): Boolean {
            grid[cell] = wi
            path[depth] = cell
            if (depth == path.size - 1) {
                used[wi] = true
                paths[wi] = path.copyOf()
                if (search()) return true
                used[wi] = false
                paths[wi] = null
                grid[cell] = -1
                return false
            }
            val order = neighbours[cell].toList().shuffled(random)
            for (n in order) {
                if (grid[n] >= 0) continue
                if (extend(n, depth + 1, wi, path)) return true
                if (nodes > budget) break
            }
            grid[cell] = -1
            return false
        }
    }

    private fun canTrace(letters: CharArray, rows: Int, cols: Int, word: String): Boolean {
        val seen = BooleanArray(letters.size)
        fun go(cell: Int, i: Int): Boolean {
            if (letters[cell] != word[i]) return false
            if (i == word.length - 1) return true
            seen[cell] = true
            val r = cell / cols
            val k = cell % cols
            var found = false
            loop@ for (dr in -1..1) for (dk in -1..1) {
                if (dr == 0 && dk == 0) continue
                val nr = r + dr
                val nk = k + dk
                if (nr !in 0 until rows || nk !in 0 until cols) continue
                val n = nr * cols + nk
                if (!seen[n] && go(n, i + 1)) { found = true; break@loop }
            }
            seen[cell] = false
            return found
        }
        return letters.indices.any { go(it, 0) }
    }

    private fun subsets(words: List<String>, area: Int, minWords: Int): List<List<Int>> {
        val out = ArrayList<List<Int>>()
        for (mask in 1 until (1 shl words.size)) {
            val idx = words.indices.filter { mask shr it and 1 == 1 }
            if (idx.size < minWords) continue
            if (idx.sumOf { words[it].length } == area) out += idx
        }
        return out
    }

    private data class Size(val rows: Int, val cols: Int, val minWords: Int)

    @Test
    fun measure() {
        val sizes = listOf(Size(4, 5, 3), Size(5, 5, 3), Size(5, 6, 3), Size(6, 6, 4), Size(6, 7, 4), Size(6, 8, 4))
        val report = StringBuilder()
        fun line(s: String) { report.appendLine(s); println(s) }
        for (language in Language.entries) {
            val topics = TopicGroupsData.topics(language)
            line("== $language: ${topics.size} topics, words per topic ${topics.map { it.words.size }.groupingBy { it }.eachCount().toSortedMap()}")
            line("   word lengths ${topics.flatMap { t -> t.words.map { it.length } }.groupingBy { it }.eachCount().toSortedMap()}")
            for (size in sizes) {
                val area = size.rows * size.cols
                val able = topics.filter { subsets(it.words, area, size.minWords).isNotEmpty() }
                var attempts = 0
                var packed = 0
                var totalMs = 0L
                var maxMs = 0L
                var extras = 0
                var checked = 0
                val random = Random(area * 31 + language.ordinal)
                for (topic in able) {
                    val all = subsets(topic.words, area, size.minWords).shuffled(random).take(3)
                    for (subset in all) {
                        attempts++
                        val words = subset.map { topic.words[it] }
                        val started = System.nanoTime()
                        var result: Array<IntArray?>? = null
                        var packer: Packer? = null
                        repeat(3) {
                            if (result == null) {
                                packer = Packer(size.rows, size.cols, random, 60_000)
                                result = packer!!.pack(words.map { it.length })
                            }
                        }
                        val ms = (System.nanoTime() - started) / 1_000_000
                        totalMs += ms
                        if (ms > maxMs) maxMs = ms
                        val paths = result ?: continue
                        packed++
                        val letters = CharArray(area)
                        for ((i, path) in paths.withIndex()) for ((k, cell) in path!!.withIndex()) letters[cell] = words[i][k]
                        for (other in topic.words.indices - subset.toSet()) {
                            checked++
                            if (canTrace(letters, size.rows, size.cols, topic.words[other])) extras++
                        }
                    }
                }
                line("   ${size.rows}x${size.cols} (>=${size.minWords} words): topics able ${able.size}/${topics.size} | packed $packed/$attempts" +
                    " | mean ${if (attempts == 0) 0 else totalMs / attempts} ms, max $maxMs ms | unplaced topic words that appear by chance $extras/$checked")
            }
        }
        File("build/wordsnake-measure.txt").writeText(report.toString())
    }
}
