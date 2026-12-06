package com.mehmtcan.brainscroll.game.guide

import com.mehmtcan.brainscroll.game.wordhunt.WordHuntLayout
import com.mehmtcan.brainscroll.game.wordhunt.WordHuntStatus
import com.mehmtcan.brainscroll.game.wordhunt.WordHuntState

/**
 * The guide of the word hunt: the first letter of a hidden word. It picks the word that can start from the fewest cells of the grid (the
 * spelling is looked for everywhere, so a word whose first letter is rare is easy to pin down); when that is one cell the sentence says
 * so ([GuideStep.rule] 0), otherwise it only names the letter and the length ([GuideStep.rule] 1). The cell is the start of the path the
 * word was laid on, so it is always a start that works. [GuideStep.text] is the first letter, [GuideStep.numbers] holds the length of
 * the word.
 */
object WordHuntGuide {
    fun step(state: WordHuntState, selection: List<Int> = emptyList()): GuideStep? {
        if (state.status != WordHuntStatus.Playing) return null
        val puzzle = state.puzzle
        val layout = puzzle.layout
        // A start was picked already: the guide goes on with the next letter of that word, as long as the picked cells follow its path.
        if (selection.isNotEmpty()) {
            val word = state.hidden.firstOrNull { w ->
                val path = layout.paths[w]
                selection.size < path.size && path.take(selection.size) == selection
            }
            if (word != null) {
                val at = selection.size
                return GuideStep(
                    GuideReason.WordHuntNext,
                    listOf(layout.paths[word][at]),
                    numbers = listOf(at + 1),
                    text = puzzle.words[word][at].toString(),
                )
            }
        }
        var best: Int? = null
        var bestStarts = Int.MAX_VALUE
        for (word in state.hidden) {
            val starts = WordHuntLayout.starts(layout.letters, puzzle.rows, puzzle.cols, puzzle.words[word]).size
            if (starts < bestStarts) {
                bestStarts = starts
                best = word
            }
        }
        val word = best ?: return null
        val start = layout.paths[word].first()
        return GuideStep(
            GuideReason.WordHuntStart,
            listOf(start),
            numbers = listOf(puzzle.words[word].length),
            text = puzzle.words[word].first().toString(),
            rule = if (bestStarts == 1) 0 else 1,
        )
    }
}
