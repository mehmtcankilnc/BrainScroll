package com.mehmtcan.brainscroll.game.wordladder

import com.mehmtcan.brainscroll.game.FeedRound
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.PageSnapshot
import com.mehmtcan.brainscroll.game.guide.GuideTask
import com.mehmtcan.brainscroll.game.guide.WordLadderGuide
import com.mehmtcan.brainscroll.game.wordle.FinishedRound
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.Mode
import com.mehmtcan.brainscroll.game.wordle.Outcome
import com.mehmtcan.brainscroll.game.wordle.StoredRound
import com.mehmtcan.brainscroll.game.wordle.WordList

/** Immutable picture of a word ladder page for the UI. */
data class WordLadderSnapshot(
    override val id: String,
    override val index: Int,
    val state: WordLadderState,
    /** The steps that can be taken back right now. */
    val canUndo: Boolean,
    /** Time spent so far, as the round counts it (see [WordLadderRound]). */
    val durationMs: Long,
    /** The language of the words of the ladder. */
    val language: Language,
    /** True once a hint was used: from then on the language of the page cannot be changed either. */
    val assisted: Boolean = false,
) : PageSnapshot {
    /** The same ladder with no time on it, to tell whether a page is still as it was (the time of a page that is on show never stops). */
    override fun withoutClock(): PageSnapshot = copy(durationMs = 0L)

    override val isFinished: Boolean get() = state.status == WordLadderStatus.Won
    override val kind: GameKind get() = GameKind.WordLadder

    /** True once a step was taken: from then on the page is not swapped for another ladder. */
    val started: Boolean get() = state.steps > 0 || assisted
}

/**
 * One word ladder in the feed: a [WordLadderGame] plus the time. The time is the time the page is on show: it runs from the moment the page
 * comes to the screen until the target is reached, and stops while the page is left. A result is always a win; it shows the steps against
 * the par, and the time. The ladder is saved as its text (see [WordLadderPuzzle.encode]) with the words the player has gone through.
 */
class WordLadderRound(
    override val index: Int,
    override val id: String,
    private val puzzle: WordLadderPuzzle,
    val language: Language,
    private val list: WordList,
    private val now: () -> Long = { 0L },
) : FeedRound {
    private val graph = WordLadderGraph.of(list)
    private val game = WordLadderGame(puzzle) { it in list.ladderNodes }
    private var elapsedMs = 0L
    private var shownSince: Long? = null
    private var touched = false

    override val kind: GameKind get() = GameKind.WordLadder

    override var assisted = false
        private set

    override fun markAssisted() {
        assisted = true
    }

    override fun guideTask(): GuideTask? {
        if (isFinished) return null
        val state = game.state
        val graph = graph
        return { WordLadderGuide.step(state, graph) }
    }

    override val isFinished: Boolean get() = game.isFinished

    override val isUntouched: Boolean get() = !touched

    /** The player typed [word] as the next word of the ladder. */
    fun submit(word: String): WordLadderResult = game.submit(word).also {
        if (it == WordLadderResult.Moved || it == WordLadderResult.Solved) touched = true
        if (it == WordLadderResult.Solved) onHidden()
    }

    /** Takes back the last step. Returns false when there is none. */
    fun undo(): Boolean = game.undo()

    /** Goes back to the start word. Returns false when nothing was done. */
    fun restart(): Boolean = game.restart()

    /** The page came to the screen: the clock starts (or goes on), so thinking before the first step counts. */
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

    override fun snapshot() = WordLadderSnapshot(id, index, game.state, game.canUndo, total(), language, assisted)

    override fun toStored() = StoredRound(
        id = id,
        language = language,
        answer = puzzle.encode(),
        guesses = game.state.chain.drop(1),
        input = total().toString(),
        position = index,
        assisted = assisted,
        game = GameKind.WordLadder,
    )

    /** The history row. Its `guesses` is only the number of steps. */
    override fun toFinished(finishedAt: Long) = FinishedRound(
        id = id,
        mode = Mode.ENDLESS,
        language = language,
        answer = puzzle.encode(),
        guesses = listOf(game.state.steps.toString()),
        outcome = Outcome.WON,
        assisted = assisted,
        finishedAt = finishedAt,
        durationMs = total(),
        game = GameKind.WordLadder,
    )

    companion object {
        /** Rebuilds a round from storage. Null if what was saved cannot be read: a new one is started then. */
        fun restore(index: Int, stored: StoredRound, list: WordList?, now: () -> Long): WordLadderRound? {
            list ?: return null
            val puzzle = WordLadderPuzzle.decode(stored.language, stored.answer) ?: return null
            val round = WordLadderRound(index, stored.id, puzzle, stored.language, list, now)
            if (stored.guesses.isNotEmpty()) {
                if (stored.guesses.any { it !in list.ladderNodes } || !round.game.restore(stored.guesses)) return null
                round.touched = true
            }
            round.elapsedMs = stored.input.toLongOrNull() ?: 0L
            round.assisted = stored.assisted
            return round
        }
    }
}
