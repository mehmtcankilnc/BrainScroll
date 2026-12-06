package com.mehmtcan.brainscroll.game.exitpath

import com.mehmtcan.brainscroll.game.FeedRound
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.PageSnapshot
import com.mehmtcan.brainscroll.game.guide.GuideReason
import com.mehmtcan.brainscroll.game.guide.GuideStep
import com.mehmtcan.brainscroll.game.guide.GuideTask
import com.mehmtcan.brainscroll.game.wordle.FinishedRound
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.Mode
import com.mehmtcan.brainscroll.game.wordle.Outcome
import com.mehmtcan.brainscroll.game.wordle.StoredRound

/** Immutable picture of an exit path page for the UI. */
data class ExitSnapshot(
    override val id: String,
    override val index: Int,
    val state: ExitState,
    /** Time spent so far, as the round counts it (see [ExitRound]). */
    val durationMs: Long,
) : PageSnapshot {
    override fun withoutClock(): PageSnapshot = copy(durationMs = 0L)

    override val isFinished: Boolean get() = state.status != ExitStatus.Playing
    override val isWon: Boolean get() = isFinished
    override val kind: GameKind get() = GameKind.ExitPath
}

/**
 * One run of exit path in the feed: an [ExitGame] plus the time the page is on show. The result is the points of the run (100 a box
 * answered right); there is no losing, a finished run is always a win. A run is saved as it was given (the `answer`) with the picks made.
 *
 * The finished row keeps the points first (`guesses[0]`, what the table ranks) and then the hole picked for each box.
 *
 * [language] only fills the language of the saved result (the table needs one); this game has no language.
 */
class ExitRound(
    override val index: Int,
    override val id: String,
    puzzle: ExitPuzzle,
    private val language: Language,
    private val now: () -> Long = { 0L },
) : FeedRound {
    private val game = ExitGame(puzzle)
    private var elapsedMs = 0L
    private var shownSince: Long? = null
    private var touched = false

    override val kind: GameKind get() = GameKind.ExitPath

    override var assisted = false
        private set

    override fun markAssisted() {
        assisted = true
    }

    /**
     * The guide shows the ball's way one stretch at a time: each hint draws the next one, from the launch to the first bounce, to the
     * next, and so on to the hole. It never says the hole before the last stretch (docs/decisions.md).
     */
    override fun guideTask(): GuideTask? {
        if (isFinished) return null
        val state = game.state
        if (state.reveal != null) return null
        val question = state.question
        val next = state.shownLegs
        if (next >= question.path.size - 1) return null
        val rule = when {
            next == question.path.size - 2 -> 2
            question.barBounces[next] -> 0
            else -> 1
        }
        return { GuideStep(GuideReason.ExitLeg, numbers = listOf(question.answer + 1, next), rule = rule) }
    }

    override val guideAdvances: Boolean get() = true

    override fun onGuideGiven() {
        game.giveHint()
    }

    override val isFinished: Boolean get() = game.isFinished

    override val isUntouched: Boolean get() = !touched

    /** Starts the run over with other boxes. Returns false if there is nothing to start over. */
    fun restart(): Boolean = game.restart(game.freshPuzzle())

    /** Answers with the hole [pick]. */
    fun submit(pick: Int): ExitResult = game.submit(pick).also {
        if (it != ExitResult.Ignored) touched = true
        if (isFinished) onHidden()
    }

    /** Brings the next box. */
    fun next(): Boolean = game.next()

    override fun onShown() {
        if (!isFinished && shownSince == null) shownSince = now()
    }

    override fun onHidden() {
        shownSince?.let { elapsedMs += (now() - it).coerceAtLeast(0) }
        shownSince = null
    }

    private fun total(): Long = elapsedMs + (shownSince?.let { (now() - it).coerceAtLeast(0) } ?: 0L)

    override fun snapshot() = ExitSnapshot(id, index, game.state, total())

    override fun toStored(): StoredRound = StoredRound(
        id = id,
        language = language,
        answer = game.state.puzzle.encode(),
        guesses = game.state.picks.map { "p$it" } + game.hintEntries(),
        input = total().toString(),
        position = index,
        assisted = assisted,
        game = GameKind.ExitPath,
    )

    /** The history row. Its `guesses` is the points, then the hole picked for each box. */
    override fun toFinished(finishedAt: Long): FinishedRound {
        val state = game.state
        return FinishedRound(
            id = id,
            mode = Mode.ENDLESS,
            language = language,
            answer = state.puzzle.encode(),
            guesses = listOf(state.total.toString()) + state.picks.map { it.toString() },
            outcome = Outcome.WON,
            assisted = assisted,
            finishedAt = finishedAt,
            durationMs = total(),
            game = GameKind.ExitPath,
        )
    }

    companion object {
        /** Rebuilds a round from storage. Null if what was saved cannot be read: a new one is started then. */
        fun restore(index: Int, stored: StoredRound, now: () -> Long): ExitRound? {
            val puzzle = ExitPuzzle.decode(stored.answer) ?: return null
            val round = ExitRound(index, stored.id, puzzle, stored.language, now)
            val picks = ArrayList<Int>()
            val hints = HashMap<Int, Int>()
            for (entry in stored.guesses) {
                if (entry.length >= 2 && entry[0] == 'p') {
                    picks += entry.substring(1).toIntOrNull() ?: return null
                } else if (entry.length >= 4 && entry[0] == 'h') {
                    // "h<box>:<stretches>"
                    val (box, n) = entry.substring(1).split(':').takeIf { it.size == 2 } ?: return null
                    hints[box.toIntOrNull() ?: return null] = n.toIntOrNull() ?: return null
                } else return null
            }
            if (!round.game.restore(picks, hints)) return null
            round.touched = picks.isNotEmpty()
            round.elapsedMs = stored.input.toLongOrNull() ?: 0L
            round.assisted = stored.assisted
            return round
        }
    }
}
