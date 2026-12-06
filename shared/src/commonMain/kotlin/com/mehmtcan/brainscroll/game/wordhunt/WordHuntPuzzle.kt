package com.mehmtcan.brainscroll.game.wordhunt

import com.mehmtcan.brainscroll.game.topicgroups.TopicGroup
import com.mehmtcan.brainscroll.game.topicgroups.TopicGroupsData
import com.mehmtcan.brainscroll.game.wordle.Language
import kotlin.random.Random

/**
 * One word hunt: a topic of the word groups catalog ([TopicGroupsData], the same lists, so a topic is only ever added at the end), a
 * choice of its words ([mask], bit k set = the k-th word of the topic is hidden) and a [seed] that decides where they lie. The letters
 * of the chosen words add up to exactly the cells of the grid ([WordHuntLayout.sizeOf]), so the grid has no gap.
 *
 * The layout is made from these numbers alone (the same puzzle is always the same grid). A layout is only taken when none of the other
 * words of the topic can be spelled in it, forwards or backwards: a word the player can find that is not hidden would be a trap.
 */
class WordHuntPuzzle(val language: Language, val topic: Int, val mask: Int, val seed: Int) {
    val group: TopicGroup
    val words: List<String>
    val rows: Int
    val cols: Int
    val layout: WordHuntLayout

    init {
        val catalog = TopicGroupsData.topics(language)
        require(topic in catalog.indices) { "topic $topic" }
        group = catalog[topic]
        require(mask > 0 && mask < (1 shl group.words.size)) { "mask $mask" }
        words = group.words.filterIndexed { i, _ -> mask shr i and 1 == 1 }
        require(words.size >= 2) { "words $mask" }
        val size = WordHuntLayout.sizeOf(words.sumOf { it.length }) ?: error("no grid of ${words.sumOf { it.length }} cells")
        rows = size.first
        cols = size.second
        layout = makeLayout()
    }

    val title: String get() = group.title

    /** The word hidden along [cells] (in either direction), or null if the cells spell no hidden word. Does not look at the cells being valid. */
    fun wordAt(spelled: String): Int? {
        val index = words.indexOfFirst { it == spelled || it.reversed() == spelled }
        return index.takeIf { it >= 0 }
    }

    private fun makeLayout(): WordHuntLayout {
        val others = group.words.filter { it !in words }
        for (attempt in 0 until MAX_ATTEMPTS) {
            val random = Random(seed.toLong() * 7_919L + attempt)
            val layout = WordHuntLayout.make(words, rows, cols, random) ?: continue
            val trap = others.any { WordHuntLayout.traces(layout.letters, rows, cols, it) || WordHuntLayout.traces(layout.letters, rows, cols, it.reversed()) }
            if (!trap) return layout
        }
        error("no grid for $language $topic $mask $seed")
    }

    /** The saved form, at most 32 characters: `en:12:93:123456`. */
    fun encode(): String = "${language.name.lowercase()}:$topic:$mask:$seed"

    override fun equals(other: Any?) = other is WordHuntPuzzle && encode() == other.encode()

    override fun hashCode() = encode().hashCode()

    companion object {
        private const val MAX_ATTEMPTS = 40

        /** The puzzle of [encode], or null if the text is not one (or names a topic this version does not have). */
        fun decode(text: String): WordHuntPuzzle? {
            val parts = text.split(':')
            if (parts.size != 4) return null
            val language = Language.entries.firstOrNull { it.name.equals(parts[0], ignoreCase = true) } ?: return null
            val topic = parts[1].toIntOrNull() ?: return null
            val mask = parts[2].toIntOrNull() ?: return null
            val seed = parts[3].toIntOrNull() ?: return null
            return runCatching { WordHuntPuzzle(language, topic, mask, seed) }.getOrNull()
        }
    }
}
