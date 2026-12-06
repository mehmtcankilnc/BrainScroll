package com.mehmtcan.brainscroll.game.findcountry

import com.mehmtcan.brainscroll.game.Difficulty
import kotlin.random.Random

/** Playing: questions are still to be answered. Won: all of them were (there is no losing: a wrong answer just scores nothing). */
enum class FindStatus { Playing, Won }

/** What an answer did. */
enum class FindResult {
    /** Nothing changed (a run that is over, an answer already waiting for "next", a country that is not on the map). */
    Ignored,

    /** The answer was scored; "next" brings the next question. */
    Scored,

    /** The answer of the last question was scored: the run is over. */
    Finished,
}

/** The question that was just answered: the country tapped ([SEA] for none) and whether it was the one asked. */
data class FindReveal(val question: FindQuestion, val pick: String, val correct: Boolean)

/** The run for the UI. */
data class FindState(
    val puzzle: FindPuzzle,
    /** The countries tapped for the questions done so far ([FindGame.SEA] for a tap on the sea), and so the number of the question being asked. */
    val picks: List<String>,
    /** The question being asked (once the run is over, the last one). */
    val question: FindQuestion,
    /** The answer that was just scored and is waiting for "next", or null. */
    val reveal: FindReveal?,
    val status: FindStatus,
) {
    /** Which of the questions done so far were answered right. */
    val rights: List<Boolean> get() = picks.mapIndexed { i, pick -> pick == puzzle.question(i).country.id }

    /** How many were right. */
    val correct: Int get() = rights.count { it }

    /** The points so far: [POINTS_PER_QUESTION] for every country found. */
    val total: Int get() = correct * POINTS_PER_QUESTION

    /** The most a run can score. */
    val best: Int get() = POINTS_PER_QUESTION * puzzle.rounds

    companion object {
        const val POINTS_PER_QUESTION = 100
    }
}

/**
 * The rules of find the country, free of UI and time. A name is shown; the player taps the country on the map. A right tap scores 100;
 * "next" brings the next question. There is no losing: the result is the sum of the points, out of `100 * rounds`. Right or wrong, nothing
 * in between: a tap beside the country is wrong.
 */
class FindGame(puzzleStart: FindPuzzle) {
    var puzzle: FindPuzzle = puzzleStart
        private set
    private val picks = ArrayList<String>()
    private var reveal: FindReveal? = null
    private var status = FindStatus.Playing

    val isFinished: Boolean get() = status != FindStatus.Playing

    val state: FindState
        get() {
            val number = minOf(picks.size, puzzle.rounds - 1)
            return FindState(puzzle, picks.toList(), puzzle.question(number), reveal, status)
        }

    /** Answers the question being asked with the country [pick] (an id from the map, or [SEA]). */
    fun submit(pick: String): FindResult {
        if (isFinished || reveal != null || (pick != SEA && !puzzle.map.contains(pick))) return FindResult.Ignored
        val question = puzzle.question(picks.size)
        picks += pick
        reveal = FindReveal(question, pick, pick == question.country.id)
        if (picks.size >= puzzle.rounds) {
            status = FindStatus.Won
            return FindResult.Finished
        }
        return FindResult.Scored
    }

    /** Brings the next question. False if no answer is waiting. */
    fun next(): Boolean {
        if (isFinished || reveal == null) return false
        reveal = null
        return true
    }

    /** Starts the run over with the questions of [fresh]: nothing scored. False if the run is over or nothing was answered yet. */
    fun restart(fresh: FindPuzzle): Boolean {
        if (isFinished || (picks.isEmpty() && reveal == null)) return false
        puzzle = fresh
        picks.clear()
        reveal = null
        return true
    }

    /** Puts back a saved run: the [saved] picks. False if that cannot be (a country that is not on the map, as many picks as the run has). */
    fun restore(saved: List<String>): Boolean {
        if (saved.size >= puzzle.rounds || saved.any { it != SEA && !puzzle.map.contains(it) }) return false
        picks.clear()
        picks += saved
        reveal = null
        return true
    }

    /** New questions for a run that is started over: the same level, another seed (a different one for every restart). */
    fun freshPuzzle(): FindPuzzle = FindPuzzle(puzzle.level, ((puzzle.seed.toLong() * 1_103_515_245L + 12_345L) and 0x7FFFFFFFL).toInt(), puzzle.map)

    companion object {
        /** The pick of a tap on the sea (no country). */
        const val SEA = "-"
    }
}

/** Makes the runs: only the seed is chosen at random, the level says which countries are asked. */
object FindGenerator {
    fun generate(seed: Int, difficulty: Difficulty, map: com.mehmtcan.brainscroll.game.map.WorldMap): FindPuzzle =
        FindPuzzle(difficulty.ordinal + 1, Random(seed).nextInt(0, Int.MAX_VALUE), map)
}
