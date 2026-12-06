package com.mehmtcan.brainscroll.game.wordladder

import com.mehmtcan.brainscroll.game.wordle.WordList

/**
 * The words of a language that are one letter apart: two words are neighbours when they differ in exactly one place. Every word has five
 * "patterns" (the word with one place left open); the words that share a pattern are the neighbours of each other.
 */
class WordLadderGraph private constructor(private val list: WordList) {
    private val index = HashMap<String, MutableList<String>>()

    init {
        for (word in list.ladderNodes) for (i in word.indices) index.getOrPut(pattern(word, i)) { ArrayList(2) } += word
    }

    /** The words one letter away from [word] (not the word itself). */
    fun neighbours(word: String): List<String> {
        val out = ArrayList<String>()
        for (i in word.indices) index[pattern(word, i)]?.forEach { if (it != word) out += it }
        return out
    }

    /** The fewest steps from [from] to every word that can be reached. */
    fun distances(from: String): Map<String, Int> {
        val dist = HashMap<String, Int>()
        dist[from] = 0
        val queue = ArrayDeque<String>()
        queue.addLast(from)
        while (queue.isNotEmpty()) {
            val word = queue.removeFirst()
            val d = dist.getValue(word)
            for (next in neighbours(word)) if (next !in dist) {
                dist[next] = d + 1
                queue.addLast(next)
            }
        }
        return dist
    }

    /** One of the shortest chains from [from] to [to], both included; null when there is none. */
    fun path(from: String, to: String): List<String>? {
        if (from == to) return listOf(from)
        val parent = HashMap<String, String>()
        parent[from] = from
        val queue = ArrayDeque<String>()
        queue.addLast(from)
        while (queue.isNotEmpty()) {
            val word = queue.removeFirst()
            for (next in neighbours(word)) {
                if (next in parent) continue
                parent[next] = word
                if (next == to) {
                    val chain = ArrayList<String>()
                    var at = to
                    while (at != from) {
                        chain += at
                        at = parent.getValue(at)
                    }
                    chain += from
                    chain.reverse()
                    return chain
                }
                queue.addLast(next)
            }
        }
        return null
    }

    companion object {
        private val cache = HashMap<WordList, WordLadderGraph>()

        /** The graph of a list. It takes a moment to build, so the last ones are kept. */
        fun of(list: WordList): WordLadderGraph = cache.getOrPut(list) { WordLadderGraph(list) }

        private fun pattern(word: String, open: Int) = word.substring(0, open) + "_" + word.substring(open + 1)

        /** True when the two words differ in exactly one place. */
        fun oneApart(a: String, b: String): Boolean = a.length == b.length && a.indices.count { a[it] != b[it] } == 1
    }
}
