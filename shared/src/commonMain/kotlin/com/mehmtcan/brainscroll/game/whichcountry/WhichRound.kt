package com.mehmtcan.brainscroll.game.whichcountry

import com.mehmtcan.brainscroll.game.FeedRound
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.PageSnapshot
import com.mehmtcan.brainscroll.game.guide.GuideReason
import com.mehmtcan.brainscroll.game.guide.GuideStep
import com.mehmtcan.brainscroll.game.guide.GuideTask
import com.mehmtcan.brainscroll.game.map.WorldMap
import com.mehmtcan.brainscroll.game.wordle.FinishedRound
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.Mode
import com.mehmtcan.brainscroll.game.wordle.Outcome
import com.mehmtcan.brainscroll.game.wordle.StoredRound

/** Immutable picture of a which country page for the UI. */
data class WhichSnapshot(
    override val id: String,
    override val index: Int,
    val state: WhichState,
    /** Time spent so far, as the round counts it (see [WhichRound]). */
    val durationMs: Long,
    /** The language the country names are shown in. */
    val language: Language,
) : PageSnapshot {
    override fun withoutClock(): PageSnapshot = copy(durationMs = 0L)

    override val isFinished: Boolean get() = state.status != WhichStatus.Playing
    override val isWon: Boolean get() = isFinished
    override val kind: GameKind get() = if (state.puzzle.capital) GameKind.FindCapital else GameKind.WhichCountry
}

/**
 * One run of which country in the feed: a [WhichGame] plus the time the page is on show. The result is the points of the run (100 a
 * country found); there is no losing, a finished run is always a win. A run is saved as it was given (the `answer`) with the countries
 * tapped. The guide strikes out wrong names and then names the right one (saved as "h<question>:<hints>").
 *
 * With a capital puzzle ([WhichPuzzle.capital]) the same run is the find the capital game: its [kind] is [GameKind.FindCapital].
 *
 * The finished row keeps the points first (`guesses[0]`, what the table ranks) and then the country tapped for each question.
 *
 * [language] is the language of the country names, the app language.
 */
class WhichRound(
    override val index: Int,
    override val id: String,
    puzzle: WhichPuzzle,
    private val language: Language,
    private val now: () -> Long = { 0L },
) : FeedRound {
    private val game = WhichGame(puzzle)
    private var elapsedMs = 0L
    private var shownSince: Long? = null
    private var touched = false

    override val kind: GameKind = if (puzzle.capital) GameKind.FindCapital else GameKind.WhichCountry

    override var assisted = false
        private set

    override fun markAssisted() {
        assisted = true
    }

    /**
     * The guide works on the four names: the first hint strikes out a wrong one, the second another, and the third says which one is
     * right. In a capital run a hint before them names the country on the shape. Each hint is a step of its own ([guideAdvances]).
     */
    override fun guideTask(): GuideTask? {
        if (isFinished) return null
        val state = game.state
        if (state.reveal != null || state.hints >= state.maxHints) return null
        val question = state.question
        val language = language
        if (state.puzzle.capital && state.hints == 0) {
            return { GuideStep(GuideReason.WhichCountryName, text = question.country.name(language)) }
        }
        val struck = state.hints - (if (state.puzzle.capital) 1 else 0)
        return if (struck < WhichState.WRONG_TO_STRIKE) {
            val wrong = question.options.filter { it.id != question.country.id }[struck]
            { GuideStep(GuideReason.WhichEliminate, cells = listOf(question.options.indexOf(wrong)), text = state.puzzle.label(wrong, language)) }
        } else {
            { GuideStep(GuideReason.WhichAnswer, cells = listOf(question.options.indexOf(question.country)), text = state.puzzle.label(question.country, language)) }
        }
    }

    override val guideAdvances: Boolean get() = true

    override fun onGuideGiven() {
        game.giveHint()
    }

    override val isFinished: Boolean get() = game.isFinished

    override val isUntouched: Boolean get() = !touched

    /** Starts the run over with other questions. Returns false if there is nothing to start over. */
    fun restart(): Boolean = game.restart(game.freshPuzzle())

    /** Answers with the country [pick] (the id of one of the four). */
    fun submit(pick: String): WhichResult = game.submit(pick).also {
        if (it != WhichResult.Ignored) touched = true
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

    override fun snapshot() = WhichSnapshot(id, index, game.state, total(), language)

    override fun toStored(): StoredRound = StoredRound(
        id = id,
        language = language,
        answer = game.state.puzzle.encode(),
        guesses = game.state.picks.map { "p$it" } + game.hintEntries(),
        input = total().toString(),
        position = index,
        assisted = assisted,
        game = kind,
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
            game = kind,
        )
    }

    companion object {
        /** Rebuilds a round from storage. Null if what was saved cannot be read: a new one is started then. */
        fun restore(index: Int, stored: StoredRound, map: WorldMap, now: () -> Long): WhichRound? {
            val puzzle = WhichPuzzle.decode(stored.answer, map, capital = stored.game == GameKind.FindCapital) ?: return null
            val round = WhichRound(index, stored.id, puzzle, stored.language, now)
            val picks = ArrayList<String>()
            val hints = HashMap<Int, Int>()
            for (entry in stored.guesses) {
                if (entry.length >= 2 && entry[0] == 'p') {
                    picks += entry.substring(1)
                } else if (entry.length >= 4 && entry[0] == 'h') {
                    // "h<question>:<hints>"
                    val (q, n) = entry.substring(1).split(':').takeIf { it.size == 2 } ?: return null
                    hints[q.toIntOrNull() ?: return null] = n.toIntOrNull() ?: return null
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
