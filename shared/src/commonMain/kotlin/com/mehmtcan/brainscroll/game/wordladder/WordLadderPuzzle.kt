package com.mehmtcan.brainscroll.game.wordladder

import com.mehmtcan.brainscroll.game.wordle.Language

/**
 * A word ladder: go from [start] to [target] changing one letter at a time, every word on the way a real word. [par] is the fewest steps
 * (the length of a shortest chain). It is saved as the two words and the par in one letter or digit: 11 characters.
 */
data class WordLadderPuzzle(val start: String, val target: String, val par: Int) {
    fun encode(): String = start + target + par.toString(36)

    companion object {
        const val LENGTH = 5
        const val MAX_PAR = 35

        fun decode(language: Language, text: String): WordLadderPuzzle? {
            if (text.length != 2 * LENGTH + 1) return null
            val start = text.substring(0, LENGTH)
            val target = text.substring(LENGTH, 2 * LENGTH)
            if (!language.isValidWord(start) || !language.isValidWord(target) || start == target) return null
            val par = text.last().digitToIntOrNull(36) ?: return null
            if (par < 1) return null
            return WordLadderPuzzle(start, target, par)
        }
    }
}
