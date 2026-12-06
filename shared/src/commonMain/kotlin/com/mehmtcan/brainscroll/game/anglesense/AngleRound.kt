package com.mehmtcan.brainscroll.game.anglesense

import com.mehmtcan.brainscroll.game.FeedRound
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.PageSnapshot
import com.mehmtcan.brainscroll.game.guide.GuideTask
import com.mehmtcan.brainscroll.game.wordle.FinishedRound
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.Mode
import com.mehmtcan.brainscroll.game.wordle.Outcome
import com.mehmtcan.brainscroll.game.wordle.StoredRound

/**
 * Immutable picture of an angle sense page for the UI. [onShow] is true while the page is on the screen. The target is shown when
 * [AngleState.showToken] goes up (start pressed, "next" pressed), never because the page came back to the screen.
 */
data class AngleSnapshot(
    override val id: String,
    override val index: Int,
    val state: AngleState,
    val onShow: Boolean,
    /** Time spent so far, as the round counts it (see [AngleRound]). */
    val durationMs: Long,
) : PageSnapshot {
    /** The same run with no time and no showing on it, to tell whether a page is still as it was (they change by themselves). */
    override fun withoutClock(): PageSnapshot = copy(durationMs = 0L, onShow = false)

    override val isFinished: Boolean get() = state.status != AngleStatus.Playing
    override val isWon: Boolean get() = isFinished
    override val kind: GameKind get() = GameKind.AngleSense
}

/**
 * One run of angle sense in the feed: an [AngleGame] plus the time (the time the page is on show, see [onShown]). The result is the
 * points of the run (out of 100 a round); there is no losing, a finished run is always a win. A run is saved as it was given (the
 * `answer`) with the errors of the angles scored; the angle being asked is not shown again when the page comes back.
 *
 * The finished row keeps the points first (`guesses[0]`, what the table ranks) and then the error of each angle in degrees.
 *
 * [language] only fills the language of the saved result (the table needs one); this game has no language.
 */
class AngleRound(
    override val index: Int,
    override val id: String,
    puzzle: AnglePuzzle,
    private val language: Language,
    private val now: () -> Long = { 0L },
) : FeedRound {
    private val game = AngleGame(puzzle)
    private var elapsedMs = 0L
    private var shownSince: Long? = null
    private var touched = false

    override val kind: GameKind get() = GameKind.AngleSense

    override var assisted = false
        private set

    override fun markAssisted() {
        assisted = true
    }

    /** No guide, on purpose: there is no reasoning to explain, the eye is the only tool (docs/decisions.md). */
    override fun guideTask(): GuideTask? = null

    override val isFinished: Boolean get() = game.isFinished

    override val isUntouched: Boolean get() = !touched

    /** The player pressed start: the first target is shown. Returns false if it was started already. */
    fun start(): Boolean = game.start().also { if (it) touched = true }

    /** Starts the run over with other angles. Returns false if there is nothing to start over. */
    fun restart(): Boolean = game.restart(game.freshPuzzle())

    /** Scores the guess of [degrees]. */
    fun submit(degrees: Int): AngleResult = game.submit(degrees).also {
        if (it != AngleResult.Ignored) touched = true
        if (isFinished) onHidden()
    }

    /** Brings the next angle. */
    fun next(): Boolean = game.next()

    /** The page came to the screen: the clock starts (or goes on). */
    override fun onShown() {
        if (!isFinished && shownSince == null) shownSince = now()
    }

    /** The page left the screen (swiped away, another tab, the app in the background) or the run is over: the clock stops. */
    override fun onHidden() {
        shownSince?.let { elapsedMs += (now() - it).coerceAtLeast(0) }
        shownSince = null
    }

    /** The time so far: what was counted before, and the time since the page came to the screen if it is on show now. */
    private fun total(): Long = elapsedMs + (shownSince?.let { (now() - it).coerceAtLeast(0) } ?: 0L)

    override fun snapshot() = AngleSnapshot(id, index, game.state, shownSince != null, total())

    override fun toStored(): StoredRound {
        val state = game.state
        return StoredRound(
            id = id,
            language = language,
            answer = state.puzzle.encode(),
            guesses = state.errors.map { "e$it" } + (if (state.started && state.puzzle.shape.showMs > 0) listOf("s1") else emptyList()),
            input = total().toString(),
            position = index,
            assisted = assisted,
            game = GameKind.AngleSense,
        )
    }

    /** The history row. Its `guesses` is the points, then the error of each angle. */
    override fun toFinished(finishedAt: Long): FinishedRound {
        val state = game.state
        return FinishedRound(
            id = id,
            mode = Mode.ENDLESS,
            language = language,
            answer = state.puzzle.encode(),
            guesses = listOf(state.total.toString()) + state.errors.map { it.toString() },
            outcome = Outcome.WON,
            assisted = assisted,
            finishedAt = finishedAt,
            durationMs = total(),
            game = GameKind.AngleSense,
        )
    }

    companion object {
        /** Rebuilds a round from storage. Null if what was saved cannot be read: a new one is started then. */
        fun restore(index: Int, stored: StoredRound, now: () -> Long): AngleRound? {
            val puzzle = AnglePuzzle.decode(stored.answer) ?: return null
            val round = AngleRound(index, stored.id, puzzle, stored.language, now)
            val errors = ArrayList<Int>()
            var started = false
            for (entry in stored.guesses) {
                when {
                    entry.length >= 2 && entry[0] == 'e' -> errors += entry.substring(1).toIntOrNull() ?: return null
                    entry == "s1" -> started = true
                    else -> return null
                }
            }
            if (!round.game.restore(errors, started)) return null
            round.touched = started || errors.isNotEmpty()
            round.elapsedMs = stored.input.toLongOrNull() ?: 0L
            round.assisted = stored.assisted
            return round
        }
    }
}
