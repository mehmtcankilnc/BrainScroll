package com.mehmtcan.brainscroll.game.dotcount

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
 * Immutable picture of a dot count page for the UI. [onShow] is true while the page is on the screen. The dots are shown when
 * [DotState.showToken] goes up (start pressed, "next" pressed), never because the page came back to the screen.
 */
data class DotSnapshot(
    override val id: String,
    override val index: Int,
    val state: DotState,
    val onShow: Boolean,
    /** Time spent so far, as the round counts it (see [DotRound]). */
    val durationMs: Long,
) : PageSnapshot {
    override fun withoutClock(): PageSnapshot = copy(durationMs = 0L, onShow = false)

    override val isFinished: Boolean get() = state.status != DotStatus.Playing
    override val isWon: Boolean get() = isFinished
    override val kind: GameKind get() = GameKind.DotCount
}

/**
 * One run of dot count in the feed: a [DotGame] plus the time (the time the page is on show). The result is the points of the run (out of
 * 100 a round); there is no losing, a finished run is always a win. A run is saved as it was given (the `answer`) with the guesses made;
 * the dots of the picture being asked are not shown again when the page comes back.
 *
 * The finished row keeps the points first (`guesses[0]`, what the table ranks) and then the guess of each picture.
 *
 * [language] only fills the language of the saved result (the table needs one); this game has no language.
 */
class DotRound(
    override val index: Int,
    override val id: String,
    puzzle: DotPuzzle,
    private val language: Language,
    private val now: () -> Long = { 0L },
) : FeedRound {
    private val game = DotGame(puzzle)
    private var elapsedMs = 0L
    private var shownSince: Long? = null
    private var touched = false

    override val kind: GameKind get() = GameKind.DotCount

    override var assisted = false
        private set

    override fun markAssisted() {
        assisted = true
    }

    /** No guide, on purpose: there is no reasoning to explain, the eye is the only tool (docs/decisions.md). */
    override fun guideTask(): GuideTask? = null

    override val isFinished: Boolean get() = game.isFinished

    override val isUntouched: Boolean get() = !touched

    /** The player pressed start: the first picture is shown. Returns false if it was started already. */
    fun start(): Boolean = game.start().also { if (it) touched = true }

    /** Starts the run over with other pictures. Returns false if there is nothing to start over. */
    fun restart(): Boolean = game.restart(game.freshPuzzle())

    /** Scores the guess [number]. */
    fun submit(number: Int): DotResult = game.submit(number).also {
        if (it != DotResult.Ignored) touched = true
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

    override fun snapshot() = DotSnapshot(id, index, game.state, shownSince != null, total())

    override fun toStored(): StoredRound {
        val state = game.state
        return StoredRound(
            id = id,
            language = language,
            answer = state.puzzle.encode(),
            guesses = state.guesses.map { "g$it" } + (if (state.started) listOf("s1") else emptyList()),
            input = total().toString(),
            position = index,
            assisted = assisted,
            game = GameKind.DotCount,
        )
    }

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
            game = GameKind.DotCount,
        )
    }

    companion object {
        /** Rebuilds a round from storage. Null if what was saved cannot be read: a new one is started then. */
        fun restore(index: Int, stored: StoredRound, now: () -> Long): DotRound? {
            val puzzle = DotPuzzle.decode(stored.answer) ?: return null
            val round = DotRound(index, stored.id, puzzle, stored.language, now)
            val guesses = ArrayList<Int>()
            var started = false
            for (entry in stored.guesses) {
                when {
                    entry.length >= 2 && entry[0] == 'g' -> guesses += entry.substring(1).toIntOrNull() ?: return null
                    entry == "s1" -> started = true
                    else -> return null
                }
            }
            if (!round.game.restore(guesses, started)) return null
            round.touched = started || guesses.isNotEmpty()
            round.elapsedMs = stored.input.toLongOrNull() ?: 0L
            round.assisted = stored.assisted
            return round
        }
    }
}
