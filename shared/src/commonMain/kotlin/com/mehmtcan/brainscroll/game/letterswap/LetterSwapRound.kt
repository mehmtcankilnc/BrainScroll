package com.mehmtcan.brainscroll.game.letterswap

import com.mehmtcan.brainscroll.game.FeedRound
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.PageSnapshot
import com.mehmtcan.brainscroll.game.guide.GuideTask
import com.mehmtcan.brainscroll.game.guide.LetterSwapGuide
import com.mehmtcan.brainscroll.game.wordle.FinishedRound
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.Mode
import com.mehmtcan.brainscroll.game.wordle.Outcome
import com.mehmtcan.brainscroll.game.wordle.StoredRound

/** Immutable picture of a letter swap page for the UI. */
data class LetterSwapSnapshot(
    override val id: String,
    override val index: Int,
    val state: LetterSwapState,
    /** The swaps that can be taken back right now. */
    val canUndo: Boolean,
    /** Time spent so far, as the round counts it (see [LetterSwapRound]). */
    val durationMs: Long,
    /** The language of the words of the board. */
    val language: Language,
    /** True once a hint was used: from then on the language of the page cannot be changed either. */
    val assisted: Boolean = false,
) : PageSnapshot {
    /** The same board with no time on it, to tell whether a page is still as it was (the time of a page that is on show never stops). */
    override fun withoutClock(): PageSnapshot = copy(durationMs = 0L)

    override val isFinished: Boolean get() = state.status == LetterSwapStatus.Won
    override val kind: GameKind get() = GameKind.LetterSwap

    /** True once a letter was moved: from then on the page is not swapped for another board. */
    val started: Boolean get() = state.moves > 0 || canUndo || assisted
}

/**
 * One board of letter swap in the feed: a [LetterSwapGame] plus the time. The time is the time the page is on show (see [onShown]): it
 * runs from the moment the page comes to the screen until the board is solved, and stops while the page is left. A result is always a
 * win; it shows the swaps against the board's par, and the time. The board is saved as its text (see [LetterSwapPuzzle.encode]) with the
 * letters as they lie now and the swaps made, so a game that was left comes back as it was (without the swaps it can still take back).
 *
 * [language] is the language of the words of the board.
 */
class LetterSwapRound(
    override val index: Int,
    override val id: String,
    private val puzzle: LetterSwapPuzzle,
    val language: Language,
    private val now: () -> Long = { 0L },
) : FeedRound {
    private val game = LetterSwapGame(puzzle)
    private var elapsedMs = 0L
    private var shownSince: Long? = null
    private var touched = false

    override val kind: GameKind get() = GameKind.LetterSwap

    override var assisted = false
        private set

    override fun markAssisted() {
        assisted = true
    }

    override fun guideTask(): GuideTask? {
        if (isFinished) return null
        val state = game.state
        return { LetterSwapGuide.step(state) }
    }

    override val isFinished: Boolean get() = game.isFinished

    override val isUntouched: Boolean get() = !touched

    /** Swaps the letters of the cells [a] and [b]. */
    fun swap(a: Int, b: Int): LetterSwapResult = game.swap(a, b).also {
        if (it != LetterSwapResult.Ignored) touched = true
        if (it == LetterSwapResult.Solved) onHidden()
    }

    /** Takes back the last swap. Returns false when there is none. */
    fun undo(): Boolean = game.undo()

    /** Puts every letter back as at the start. Returns false when nothing was moved. */
    fun restart(): Boolean = game.restart()

    /** The page came to the screen: the clock starts (or goes on), so thinking before the first swap counts. */
    override fun onShown() {
        if (!isFinished && shownSince == null) shownSince = now()
    }

    /** The page left the screen (swiped away, another tab, the app in the background) or the round is over: the clock stops. */
    override fun onHidden() {
        shownSince?.let { elapsedMs += (now() - it).coerceAtLeast(0) }
        shownSince = null
    }

    /** The time so far: what was counted before, and the time since the page came to the screen if it is on show now. */
    private fun total(): Long = elapsedMs + (shownSince?.let { (now() - it).coerceAtLeast(0) } ?: 0L)

    override fun snapshot() = LetterSwapSnapshot(id, index, game.state, game.canUndo, total(), language, assisted)

    /** `c` and the 21 letters as they lie now, then `n` and the number of swaps made. */
    private fun savedState(): List<String> {
        val state = game.state
        return listOf("c" + LetterSwapPuzzle.text(state.letters.toCharArray()), "n${state.moves}")
    }

    override fun toStored() = StoredRound(
        id = id,
        language = language,
        answer = puzzle.encode(),
        guesses = savedState(),
        input = total().toString(),
        position = index,
        assisted = assisted,
        game = GameKind.LetterSwap,
    )

    /** The history row. Its `guesses` is only the number of swaps. */
    override fun toFinished(finishedAt: Long) = FinishedRound(
        id = id,
        mode = Mode.ENDLESS,
        language = language,
        answer = puzzle.encode(),
        guesses = listOf(game.state.moves.toString()),
        outcome = Outcome.WON,
        assisted = assisted,
        finishedAt = finishedAt,
        durationMs = total(),
        game = GameKind.LetterSwap,
    )

    companion object {
        /** Rebuilds a round from storage. Null if what was saved cannot be read: a new one is started then. */
        fun restore(index: Int, stored: StoredRound, now: () -> Long): LetterSwapRound? {
            val puzzle = LetterSwapPuzzle.decode(stored.language, stored.answer) ?: return null
            val round = LetterSwapRound(index, stored.id, puzzle, stored.language, now)
            var letters: String? = null
            var moves = 0
            for (entry in stored.guesses) {
                when {
                    entry.length >= 2 && entry[0] == 'c' -> letters = entry.substring(1)
                    entry.length >= 2 && entry[0] == 'n' -> moves = entry.substring(1).toIntOrNull() ?: return null
                    else -> return null
                }
            }
            if (letters != null) {
                if (!round.game.restore(letters, moves)) return null
                round.touched = true
            }
            round.elapsedMs = stored.input.toLongOrNull() ?: 0L
            round.assisted = stored.assisted
            return round
        }
    }
}
