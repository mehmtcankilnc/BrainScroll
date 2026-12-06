package com.mehmtcan.brainscroll.game.exitpath

import com.mehmtcan.brainscroll.game.Difficulty
import kotlin.random.Random

/** Playing: boxes are still to be answered. Won: all of them were (there is no losing: a wrong answer just scores nothing). */
enum class ExitStatus { Playing, Won }

/** What an answer did. */
enum class ExitResult {
    /** Nothing changed (a run that is over, an answer already waiting for "next", a hole that does not exist). */
    Ignored,

    /** The answer was scored; "next" brings the next box. */
    Scored,

    /** The answer of the last box was scored: the run is over. */
    Finished,
}

/** The box that was just answered: the hole the player picked and whether it was right. The screen draws the path until "next". */
data class ExitReveal(val question: ExitQuestion, val pick: Int, val correct: Boolean)

/** The run for the UI. */
data class ExitState(
    val puzzle: ExitPuzzle,
    /** The holes picked for the boxes done so far, and so the number of the box being asked. */
    val picks: List<Int>,
    /** The box being asked (once the run is over, the last one). */
    val question: ExitQuestion,
    /** The answer that was just scored and is waiting for "next", or null. */
    val reveal: ExitReveal?,
    val status: ExitStatus,
    /** How many stretches of the ball's way the guide gave for the box being asked (see [shownLegs]). */
    val hintLegs: Int = 0,
) {
    /**
     * How many stretches of the ball's way (from the launch to the first bounce, from it to the next, ...) are drawn for the box being
     * asked: the first one is there from the start on the easy level, the guide adds one each time, and once the box is answered all are.
     */
    val shownLegs: Int
        get() {
            val legs = question.path.size - 1
            if (reveal != null) return legs
            return minOf(legs, (if (puzzle.shape.firstLeg) 1 else 0) + hintLegs)
        }

    /** Which of the boxes done so far were answered right. */
    val rights: List<Boolean> get() = picks.mapIndexed { i, pick -> pick == puzzle.question(i).answer }

    /** How many were right. */
    val correct: Int get() = rights.count { it }

    /** The points so far: [POINTS_PER_BOX] for every box answered right. */
    val total: Int get() = correct * POINTS_PER_BOX

    /** The most a run can score. */
    val best: Int get() = POINTS_PER_BOX * puzzle.rounds

    companion object {
        const val POINTS_PER_BOX = 100
    }
}

/**
 * The rules of exit path, free of UI and time. A box is shown for good; the player picks the hole the ball will leave by. A right pick
 * scores 100; "next" brings the next box. There is no losing: the result is the sum of the points, out of `100 * rounds`.
 */
class ExitGame(puzzleStart: ExitPuzzle) {
    var puzzle: ExitPuzzle = puzzleStart
        private set
    private val picks = ArrayList<Int>()

    /** The stretches the guide gave, for each box of the run (the box being asked is `picks.size`). */
    private var hints = MutableList(puzzleStart.rounds) { 0 }
    private var reveal: ExitReveal? = null
    private var status = ExitStatus.Playing

    val isFinished: Boolean get() = status != ExitStatus.Playing

    val state: ExitState
        get() {
            val box = minOf(picks.size, puzzle.rounds - 1)
            return ExitState(puzzle, picks.toList(), puzzle.question(box), reveal, status, hints[box])
        }

    /** The stretches the guide gave, as saved entries ("h<box>:<stretches>", only for boxes that got some). */
    fun hintEntries(): List<String> = hints.withIndex().filter { it.value > 0 }.map { "h${it.index}:${it.value}" }

    /** The guide shows one more stretch of the box being asked. False if nothing is left to show (or the box is answered). */
    fun giveHint(): Boolean {
        if (isFinished || reveal != null) return false
        val box = picks.size
        if (state.shownLegs >= puzzle.question(box).path.size - 1) return false
        hints[box]++
        return true
    }

    /** Answers the box being asked with the hole [pick] (from 0). */
    fun submit(pick: Int): ExitResult {
        if (isFinished || reveal != null || pick !in 0 until puzzle.holes) return ExitResult.Ignored
        val question = puzzle.question(picks.size)
        picks += pick
        reveal = ExitReveal(question, pick, pick == question.answer)
        if (picks.size >= puzzle.rounds) {
            status = ExitStatus.Won
            return ExitResult.Finished
        }
        return ExitResult.Scored
    }

    /** Brings the next box. False if no answer is waiting. */
    fun next(): Boolean {
        if (isFinished || reveal == null) return false
        reveal = null
        return true
    }

    /** Starts the run over with the new boxes of [fresh]: nothing scored. False if the run is over or nothing was answered yet. */
    fun restart(fresh: ExitPuzzle): Boolean {
        if (isFinished || (picks.isEmpty() && reveal == null)) return false
        puzzle = fresh
        picks.clear()
        hints = MutableList(fresh.rounds) { 0 }
        reveal = null
        return true
    }

    /**
     * Puts back a saved run: the [saved] picks and the stretches the guide gave ([savedHints]: box to stretches). False if that cannot be
     * (a hole that does not exist, as many picks as the run has, a stretch count that does not fit).
     */
    fun restore(saved: List<Int>, savedHints: Map<Int, Int> = emptyMap()): Boolean {
        if (saved.size >= puzzle.rounds || saved.any { it !in 0 until puzzle.holes }) return false
        if (savedHints.any { (box, n) -> box !in 0 until puzzle.rounds || n !in 0..MAX_HINTS }) return false
        picks.clear()
        picks += saved
        hints = MutableList(puzzle.rounds) { savedHints[it] ?: 0 }
        reveal = null
        return true
    }

    private companion object {
        /** More stretches than any path has: a saved count above this is not one. */
        const val MAX_HINTS = 20
    }

    /** New boxes for a run that is started over: the same level, another seed (a different one for every restart). */
    fun freshPuzzle(): ExitPuzzle = ExitPuzzle(puzzle.level, ((puzzle.seed.toLong() * 1_103_515_245L + 12_345L) and 0x7FFFFFFFL).toInt())
}

/** Makes the runs: only the seed is chosen at random, the level says the shape of the boxes. */
object ExitGenerator {
    fun generate(seed: Int, difficulty: Difficulty): ExitPuzzle = ExitPuzzle(difficulty.ordinal + 1, Random(seed).nextInt(0, Int.MAX_VALUE))
}
