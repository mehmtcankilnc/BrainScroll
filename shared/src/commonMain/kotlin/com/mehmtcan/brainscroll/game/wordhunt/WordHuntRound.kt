package com.mehmtcan.brainscroll.game.wordhunt

import com.mehmtcan.brainscroll.game.FeedRound
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.PageSnapshot
import com.mehmtcan.brainscroll.game.guide.GuideTask
import com.mehmtcan.brainscroll.game.guide.WordHuntGuide
import com.mehmtcan.brainscroll.game.wordle.FinishedRound
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.Mode
import com.mehmtcan.brainscroll.game.wordle.Outcome
import com.mehmtcan.brainscroll.game.wordle.StoredRound

/** Immutable picture of a word hunt page for the UI. */
data class WordHuntSnapshot(
    override val id: String,
    override val index: Int,
    val state: WordHuntState,
    /** Time spent so far, as the round counts it (see [WordHuntRound]). */
    val durationMs: Long,
    /** The language of the words. */
    val language: Language,
    /** True once a hint was used: from then on the language of the page cannot be changed either. */
    val assisted: Boolean = false,
    /** The cells picked and not sent yet. Part of the snapshot so a hint asked again after picking one is a new question, not the one already paid for. */
    val selection: List<Int> = emptyList(),
) : PageSnapshot {
    override fun withoutClock(): PageSnapshot = copy(durationMs = 0L)

    override val isFinished: Boolean get() = state.status == WordHuntStatus.Won
    override val kind: GameKind get() = GameKind.WordHunt

    /** True once a word was found: from then on the page is not swapped for another puzzle. */
    val started: Boolean get() = state.found.isNotEmpty() || state.wrong > 0 || assisted
}

/**
 * One word hunt in the feed: a [WordHuntGame] plus the time (the time the page is on show, see [onShown]). A result is always a win; it
 * is ranked by the time. The puzzle is saved as its text (see [WordHuntPuzzle.encode]) with the words found (`f<word>:<cells>`) and the
 * number of paths that spelled nothing (`x<count>`).
 */
class WordHuntRound(
    override val index: Int,
    override val id: String,
    private val puzzle: WordHuntPuzzle,
    val language: Language,
    private val now: () -> Long = { 0L },
) : FeedRound {
    private val game = WordHuntGame(puzzle)
    private var elapsedMs = 0L
    private var shownSince: Long? = null
    private var touched = false

    override val kind: GameKind get() = GameKind.WordHunt

    override var assisted = false
        private set

    override fun markAssisted() {
        assisted = true
    }

    /** The cells the player has picked and not sent yet (set by the page), so the guide can name the next letter. */
    private var selection: List<Int> = emptyList()

    fun select(cells: List<Int>) {
        selection = cells
    }

    override fun guideTask(): GuideTask? {
        if (isFinished) return null
        val state = game.state
        val picked = selection
        return { WordHuntGuide.step(state, picked) }
    }

    /** The topic of the puzzle (its place in the catalog of the language). */
    val topic: Int get() = puzzle.topic

    override val isFinished: Boolean get() = game.isFinished

    override val isUntouched: Boolean get() = !touched

    /** The player drew [cells]. */
    fun submit(cells: List<Int>): WordHuntResult = game.submit(cells).also {
        selection = emptyList()
        if (it != WordHuntResult.Ignored) touched = true
        if (it == WordHuntResult.Solved) onHidden()
    }

    /** Takes every found word back. Returns false when there is nothing to take back. */
    fun restart(): Boolean = game.restart()

    override fun onShown() {
        if (!isFinished && shownSince == null) shownSince = now()
    }

    override fun onHidden() {
        shownSince?.let { elapsedMs += (now() - it).coerceAtLeast(0) }
        shownSince = null
    }

    private fun total(): Long = elapsedMs + (shownSince?.let { (now() - it).coerceAtLeast(0) } ?: 0L)

    override fun snapshot() = WordHuntSnapshot(id, index, game.state, total(), language, assisted, selection)

    override fun toStored(): StoredRound {
        val state = game.state
        return StoredRound(
            id = id,
            language = language,
            answer = puzzle.encode(),
            guesses = state.found.map { "f${it.word}:${it.cells.joinToString(",")}" } + (if (state.wrong > 0) listOf("x${state.wrong}") else emptyList()),
            input = total().toString(),
            position = index,
            assisted = assisted,
            game = GameKind.WordHunt,
        )
    }

    /** The history row. Its `guesses` is only the number of paths that spelled nothing. */
    override fun toFinished(finishedAt: Long) = FinishedRound(
        id = id,
        mode = Mode.ENDLESS,
        language = language,
        answer = puzzle.encode(),
        guesses = listOf(game.state.wrong.toString()),
        outcome = Outcome.WON,
        assisted = assisted,
        finishedAt = finishedAt,
        durationMs = total(),
        game = GameKind.WordHunt,
    )

    companion object {
        /** Rebuilds a round from storage. Null if what was saved cannot be read: a new one is started then. */
        fun restore(index: Int, stored: StoredRound, now: () -> Long): WordHuntRound? {
            val puzzle = WordHuntPuzzle.decode(stored.answer) ?: return null
            val round = WordHuntRound(index, stored.id, puzzle, stored.language, now)
            val found = ArrayList<FoundWord>()
            var wrong = 0
            for (entry in stored.guesses) {
                when {
                    entry.startsWith("f") -> {
                        val parts = entry.substring(1).split(':')
                        if (parts.size != 2) return null
                        val word = parts[0].toIntOrNull() ?: return null
                        val cells = parts[1].split(',').map { it.toIntOrNull() ?: return null }
                        found += FoundWord(word, cells)
                    }
                    entry.startsWith("x") -> wrong = entry.substring(1).toIntOrNull() ?: return null
                    else -> return null
                }
            }
            if (!round.game.restore(found, wrong)) return null
            round.touched = found.isNotEmpty() || wrong > 0
            round.elapsedMs = stored.input.toLongOrNull() ?: 0L
            round.assisted = stored.assisted
            return round
        }
    }
}
