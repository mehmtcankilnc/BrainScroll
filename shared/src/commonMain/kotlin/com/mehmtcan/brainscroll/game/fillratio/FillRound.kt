package com.mehmtcan.brainscroll.game.fillratio

import com.mehmtcan.brainscroll.game.FeedRound
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.PageSnapshot
import com.mehmtcan.brainscroll.game.guide.GuideTask
import com.mehmtcan.brainscroll.game.wordle.FinishedRound
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.Mode
import com.mehmtcan.brainscroll.game.wordle.Outcome
import com.mehmtcan.brainscroll.game.wordle.StoredRound

/** Immutable picture of a fill ratio page for the UI. */
data class FillSnapshot(
    override val id: String,
    override val index: Int,
    val state: FillState,
    /** Time spent so far, as the round counts it (see [FillRound]). */
    val durationMs: Long,
) : PageSnapshot {
    override fun withoutClock(): PageSnapshot = copy(durationMs = 0L)

    override val isFinished: Boolean get() = state.status != FillStatus.Playing
    override val isWon: Boolean get() = isFinished
    override val kind: GameKind get() = GameKind.FillRatio
}

/**
 * One run of fill ratio in the feed: a [FillGame] plus the time the page is on show. The result is the points of the run (out of 100 a
 * round); there is no losing, a finished run is always a win. A run is saved as it was given (the `answer`) with the guesses made.
 *
 * The finished row keeps the points first (`guesses[0]`, what the table ranks) and then the guess of each picture.
 *
 * [language] only fills the language of the saved result (the table needs one); this game has no language.
 */
class FillRound(
    override val index: Int,
    override val id: String,
    puzzle: FillPuzzle,
    private val language: Language,
    private val now: () -> Long = { 0L },
) : FeedRound {
    private val game = FillGame(puzzle)
    private var elapsedMs = 0L
    private var shownSince: Long? = null
    private var touched = false

    override val kind: GameKind get() = GameKind.FillRatio

    override var assisted = false
        private set

    override fun markAssisted() {
        assisted = true
    }

    /** No guide, on purpose: there is no reasoning to explain, the eye is the only tool (docs/decisions.md). */
    override fun guideTask(): GuideTask? = null

    override val isFinished: Boolean get() = game.isFinished

    override val isUntouched: Boolean get() = !touched

    /** Starts the run over with other pictures. Returns false if there is nothing to start over. */
    fun restart(): Boolean = game.restart(game.freshPuzzle())

    /** Scores the guess [percent]. */
    fun submit(percent: Int): FillResult = game.submit(percent).also {
        if (it != FillResult.Ignored) touched = true
        if (isFinished) onHidden()
    }

    /** Brings the next picture. */
    fun next(): Boolean = game.next()

    override fun onShown() {
        if (!isFinished && shownSince == null) shownSince = now()
    }

    override fun onHidden() {
        shownSince?.let { elapsedMs += (now() - it).coerceAtLeast(0) }
        shownSince = null
    }

    private fun total(): Long = elapsedMs + (shownSince?.let { (now() - it).coerceAtLeast(0) } ?: 0L)

    override fun snapshot() = FillSnapshot(id, index, game.state, total())

    override fun toStored(): StoredRound = StoredRound(
        id = id,
        language = language,
        answer = game.state.puzzle.encode(),
        guesses = game.state.guesses.map { "g$it" },
        input = total().toString(),
        position = index,
        assisted = assisted,
        game = GameKind.FillRatio,
    )

    /** The history row. Its `guesses` is the points, then the guess of each picture. */
    override fun toFinished(finishedAt: Long): FinishedRound {
        val state = game.state
        return FinishedRound(
            id = id,
            mode = Mode.ENDLESS,
            language = language,
            answer = state.puzzle.encode(),
            guesses = listOf(state.total.toString()) + state.guesses.map { it.toString() },
            outcome = Outcome.WON,
            assisted = assisted,
            finishedAt = finishedAt,
            durationMs = total(),
            game = GameKind.FillRatio,
        )
    }

    companion object {
        /** Rebuilds a round from storage. Null if what was saved cannot be read: a new one is started then. */
        fun restore(index: Int, stored: StoredRound, now: () -> Long): FillRound? {
            val puzzle = FillPuzzle.decode(stored.answer) ?: return null
            val round = FillRound(index, stored.id, puzzle, stored.language, now)
            val guesses = ArrayList<Int>()
            for (entry in stored.guesses) {
                if (entry.length >= 2 && entry[0] == 'g') guesses += entry.substring(1).toIntOrNull() ?: return null else return null
            }
            if (!round.game.restore(guesses)) return null
            round.touched = guesses.isNotEmpty()
            round.elapsedMs = stored.input.toLongOrNull() ?: 0L
            round.assisted = stored.assisted
            return round
        }
    }
}
