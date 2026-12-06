package com.mehmtcan.brainscroll.game.wordhunt

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.GameLevels
import com.mehmtcan.brainscroll.game.topicgroups.TopicGroupsData
import com.mehmtcan.brainscroll.game.wordle.Language
import kotlin.random.Random

/**
 * Makes the puzzles of the word hunt: picks a topic (any topic: the level only sets the number of words and the grid sizes, see [GameLevels.wordHunt]), a set of its words
 * that fills one of the level's grid sizes exactly, and a seed for the layout. Only the seed and the language decide.
 */
object WordHuntGenerator {
    /** The choices a level has in [language]: topic, the words chosen (as a mask) and the area they fill. */
    fun choices(language: Language, difficulty: Difficulty): List<Triple<Int, Int, Int>> {
        val shape = GameLevels.wordHunt(difficulty)
        val catalog = TopicGroupsData.topics(language)
        val out = ArrayList<Triple<Int, Int, Int>>()
        for ((topic, group) in catalog.withIndex()) {
            for (mask in 1 until (1 shl group.words.size)) {
                val chosen = group.words.filterIndexed { i, _ -> mask shr i and 1 == 1 }
                val area = chosen.sumOf { it.length }
                if (chosen.size in shape.minWords..shape.maxWords && area in shape.areas) out += Triple(topic, mask, area)
            }
        }
        return out
    }

    fun generate(seed: Int, language: Language, difficulty: Difficulty): WordHuntPuzzle {
        val random = Random(seed)
        val options = choices(language, difficulty)
        // Pick the topic first (every topic as likely as the next), then one of its word sets: a topic with many sets is not favoured.
        val byTopic = options.groupBy { it.first }
        val topic = byTopic.keys.sorted()[random.nextInt(byTopic.size)]
        // A word set that cannot be laid without leaving a trap word (narrow grids with short words) is passed over for another set of the
        // same topic, so the topic stays what [topicOf] says.
        val sets = byTopic.getValue(topic).shuffled(random)
        var lastError: IllegalStateException? = null
        for (choice in sets.take(25)) {
            try {
                return WordHuntPuzzle(language, choice.first, choice.second, random.nextInt(0, Int.MAX_VALUE))
            } catch (e: IllegalStateException) {
                lastError = e
            }
        }
        throw lastError ?: IllegalStateException("no word hunt for $language $difficulty")
    }

    /** The topic [generate] would pick for these arguments, without making the grid. */
    fun topicOf(seed: Int, language: Language, difficulty: Difficulty): Int {
        val byTopic = choices(language, difficulty).groupBy { it.first }
        return byTopic.keys.sorted()[Random(seed).nextInt(byTopic.size)]
    }
}
