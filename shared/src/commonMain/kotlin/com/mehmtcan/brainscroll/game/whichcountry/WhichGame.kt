package com.mehmtcan.brainscroll.game.whichcountry

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.map.WorldMap
import kotlin.random.Random

/** Playing: questions are still to be answered. Won: all of them were (there is no losing: a wrong answer just scores nothing). */
enum class WhichStatus { Playing, Won }

/** What an answer did. */
enum class WhichResult {
    /** Nothing changed (a run that is over, an answer already waiting for "next", a name that is not among the four). */
    Ignored,

    /** The answer was scored; "next" brings the next question. */
    Scored,

    /** The answer of the last question was scored: the run is over. */
    Finished,
}

/** The question that was just answered: the country chosen and whether it was the one shown. */
data class WhichReveal(val question: WhichQuestion, val pick: String, val correct: Boolean)

/** The run for the UI. */
data class WhichState(
    val puzzle: WhichPuzzle,
    /** The countries chosen for the questions done so far, and so the number of the question being asked. */
    val picks: List<String>,
    /** The question being asked (once the run is over, the last one). */
    val question: WhichQuestion,
    /** The answer that was just scored and is waiting for "next", or null. */
    val reveal: WhichReveal?,
    val status: WhichStatus,
    /** How many hints the guide gave for the question being asked (see [eliminated] and [answerShown]). */
    val hints: Int = 0,
) {
    /** The wrong names the guide struck out for the question being asked: one more with each of the first two hints. */
    val eliminated: List<String>
        get() = question.options.filter { it.id != question.country.id }.take(minOf(maxOf(hints - firstHintsBefore, 0), WRONG_TO_STRIKE)).map { it.id }

    /** In a capital run the first hint says which country it is, so the hints that strike names come one later. */
    private val firstHintsBefore: Int get() = if (puzzle.capital) 1 else 0

    /** True once the guide has named the country on the shape (capital runs only: the first hint). */
    val countryShown: Boolean get() = puzzle.capital && hints >= 1

    /** The most hints a question of this run takes. */
    val maxHints: Int get() = MAX_HINTS + firstHintsBefore

    /** True once the guide has said which name is right (the hint after the wrong names are down to one). */
    val answerShown: Boolean get() = hints > WRONG_TO_STRIKE + firstHintsBefore

    /** How many of the questions done so far were answered right. */
    val correct: Int get() = picks.indices.count { picks[it] == puzzle.question(it).country.id }

    /** The points so far: [POINTS_PER_QUESTION] for every country named. */
    val total: Int get() = correct * POINTS_PER_QUESTION

    /** The most a run can score. */
    val best: Int get() = POINTS_PER_QUESTION * puzzle.rounds

    companion object {
        const val POINTS_PER_QUESTION = 100

        /** The first hints strike out two of the three wrong names; the next one names the right one. */
        const val WRONG_TO_STRIKE = 2

        /** Most hints a question takes. */
        const val MAX_HINTS = WRONG_TO_STRIKE + 1
    }
}

/**
 * The rules of which country, free of UI and time. A country is shown alone; the player picks its name from four. A right name scores
 * 100; "next" brings the next question. There is no losing: the result is the sum of the points, out of `100 * rounds`.
 */
class WhichGame(puzzleStart: WhichPuzzle) {
    var puzzle: WhichPuzzle = puzzleStart
        private set
    private val picks = ArrayList<String>()
    private var reveal: WhichReveal? = null
    private var status = WhichStatus.Playing
    private var hints = MutableList(puzzleStart.rounds) { 0 }

    val isFinished: Boolean get() = status != WhichStatus.Playing

    val state: WhichState
        get() {
            val number = minOf(picks.size, puzzle.rounds - 1)
            return WhichState(puzzle, picks.toList(), puzzle.question(number), reveal, status, hints[number])
        }

    /** The hints the guide gave, as saved entries ("h<question>:<hints>", only for questions that got some). */
    fun hintEntries(): List<String> = hints.withIndex().filter { it.value > 0 }.map { "h${it.index}:${it.value}" }

    /** The guide gives one more hint for the question being asked. False if it has all of them (or the question is answered). */
    fun giveHint(): Boolean {
        if (isFinished || reveal != null) return false
        val q = picks.size
        if (hints[q] >= state.maxHints) return false
        hints[q]++
        return true
    }

    /** Answers the question being asked with the country [pick] (the id of one of the four). */
    fun submit(pick: String): WhichResult {
        if (isFinished || reveal != null) return WhichResult.Ignored
        val question = puzzle.question(picks.size)
        if (question.options.none { it.id == pick }) return WhichResult.Ignored
        picks += pick
        reveal = WhichReveal(question, pick, pick == question.country.id)
        if (picks.size >= puzzle.rounds) {
            status = WhichStatus.Won
            return WhichResult.Finished
        }
        return WhichResult.Scored
    }

    /** Brings the next question. False if no answer is waiting. */
    fun next(): Boolean {
        if (isFinished || reveal == null) return false
        reveal = null
        return true
    }

    /** Starts the run over with the questions of [fresh]: nothing scored. False if the run is over or nothing was answered yet. */
    fun restart(fresh: WhichPuzzle): Boolean {
        if (isFinished || (picks.isEmpty() && reveal == null)) return false
        puzzle = fresh
        picks.clear()
        hints = MutableList(fresh.rounds) { 0 }
        reveal = null
        return true
    }

    /** Puts back a saved run: the [saved] picks. False if that cannot be (not one of the four, as many picks as the run has). */
    fun restore(saved: List<String>, savedHints: Map<Int, Int> = emptyMap()): Boolean {
        if (saved.size >= puzzle.rounds) return false
        for ((i, id) in saved.withIndex()) if (puzzle.question(i).options.none { it.id == id }) return false
        if (savedHints.any { (q, n) -> q !in 0 until puzzle.rounds || n !in 0..WhichState.MAX_HINTS + (if (puzzle.capital) 1 else 0) }) return false
        picks.clear()
        picks += saved
        hints = MutableList(puzzle.rounds) { savedHints[it] ?: 0 }
        reveal = null
        return true
    }

    /** New questions for a run that is started over: the same level, another seed. */
    fun freshPuzzle(): WhichPuzzle = WhichPuzzle(puzzle.level, ((puzzle.seed.toLong() * 1_103_515_245L + 12_345L) and 0x7FFFFFFFL).toInt(), puzzle.map, puzzle.capital)
}

/** Makes the runs: only the seed is chosen at random, the level says which countries are asked. */
object WhichGenerator {
    fun generate(seed: Int, difficulty: Difficulty, map: WorldMap, capital: Boolean = false): WhichPuzzle =
        WhichPuzzle(difficulty.ordinal + 1, Random(seed).nextInt(0, Int.MAX_VALUE), map, capital)
}
