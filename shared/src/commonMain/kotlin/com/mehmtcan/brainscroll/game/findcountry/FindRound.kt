package com.mehmtcan.brainscroll.game.findcountry

import com.mehmtcan.brainscroll.game.FeedRound
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.PageSnapshot
import com.mehmtcan.brainscroll.game.guide.GuideTask
import com.mehmtcan.brainscroll.game.map.WorldMap
import com.mehmtcan.brainscroll.game.wordle.FinishedRound
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.Mode
import com.mehmtcan.brainscroll.game.wordle.Outcome
import com.mehmtcan.brainscroll.game.wordle.StoredRound

/** Immutable picture of a find the country page for the UI. */
data class FindSnapshot(
    override val id: String,
    override val index: Int,
    val state: FindState,
    /** Time spent so far, as the round counts it (see [FindRound]). */
    val durationMs: Long,
    /** The language the country names are shown in. */
    val language: Language,
) : PageSnapshot {
    override fun withoutClock(): PageSnapshot = copy(durationMs = 0L)

    override val isFinished: Boolean get() = state.status != FindStatus.Playing
    override val isWon: Boolean get() = isFinished
    override val kind: GameKind get() = GameKind.FindCountry
}

/**
 * One run of find the country in the feed: a [FindGame] plus the time the page is on show. The result is the points of the run (100 a
 * country found); there is no losing, a finished run is always a win. A run is saved as it was given (the `answer`) with the countries
 * tapped. There is no guide: nothing here can be worked out, a country is known or it is not.
 *
 * The finished row keeps the points first (`guesses[0]`, what the table ranks) and then the country tapped for each question.
 *
 * [language] is the language of the country names, the app language.
 */
class FindRound(
    override val index: Int,
    override val id: String,
    puzzle: FindPuzzle,
    private val language: Language,
    private val now: () -> Long = { 0L },
) : FeedRound {
    private val game = FindGame(puzzle)
    private var elapsedMs = 0L
    private var shownSince: Long? = null
    private var touched = false

    override val kind: GameKind get() = GameKind.FindCountry

    override var assisted = false
        private set

    override fun markAssisted() {
        assisted = true
    }

    override fun guideTask(): GuideTask? = null

    override val isFinished: Boolean get() = game.isFinished

    override val isUntouched: Boolean get() = !touched

    /** Starts the run over with other questions. Returns false if there is nothing to start over. */
    fun restart(): Boolean = game.restart(game.freshPuzzle())

    /** Answers with the country [pick] (an id, or [FindGame.SEA]). */
    fun submit(pick: String): FindResult = game.submit(pick).also {
        if (it != FindResult.Ignored) touched = true
        if (isFinished) onHidden()
    }

    /** Brings the next question. */
    fun next(): Boolean = game.next()

    override fun onShown() {
        if (!isFinished && shownSince == null) shownSince = now()
    }

    override fun onHidden() {
        shownSince?.let { elapsedMs += (now() - it).coerceAtLeast(0) }
        shownSince = null
    }

    private fun total(): Long = elapsedMs + (shownSince?.let { (now() - it).coerceAtLeast(0) } ?: 0L)

    override fun snapshot() = FindSnapshot(id, index, game.state, total(), language)

    override fun toStored(): StoredRound = StoredRound(
        id = id,
        language = language,
        answer = game.state.puzzle.encode(),
        guesses = game.state.picks.map { "p$it" },
        input = total().toString(),
        position = index,
        assisted = assisted,
        game = GameKind.FindCountry,
    )

    /** The history row. Its `guesses` is the points, then the country tapped for each question. */
    override fun toFinished(finishedAt: Long): FinishedRound {
        val state = game.state
        return FinishedRound(
            id = id,
            mode = Mode.ENDLESS,
            language = language,
            answer = state.puzzle.encode(),
            guesses = listOf(state.total.toString()) + state.picks,
            outcome = Outcome.WON,
            assisted = assisted,
            finishedAt = finishedAt,
            durationMs = total(),
            game = GameKind.FindCountry,
        )
    }

    companion object {
        /** Rebuilds a round from storage. Null if what was saved cannot be read: a new one is started then. */
        fun restore(index: Int, stored: StoredRound, map: WorldMap, now: () -> Long): FindRound? {
            val puzzle = FindPuzzle.decode(stored.answer, map) ?: return null
            val round = FindRound(index, stored.id, puzzle, stored.language, now)
            val picks = ArrayList<String>()
            for (entry in stored.guesses) {
                if (entry.length >= 2 && entry[0] == 'p') picks += entry.substring(1) else return null
            }
            if (!round.game.restore(picks)) return null
            round.touched = picks.isNotEmpty()
            round.elapsedMs = stored.input.toLongOrNull() ?: 0L
            round.assisted = stored.assisted
            return round
        }
    }
}
