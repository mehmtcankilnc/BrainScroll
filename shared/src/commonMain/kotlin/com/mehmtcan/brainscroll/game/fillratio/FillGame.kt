package com.mehmtcan.brainscroll.game.fillratio

import com.mehmtcan.brainscroll.game.Difficulty
import kotlin.math.abs
import kotlin.random.Random

/** Playing: pictures are still to be guessed. Won: all of them were (there is no losing: every guess scores). */
enum class FillStatus { Playing, Won }

/** What a guess did. */
enum class FillResult {
    /** Nothing changed (a run that is over, a guess already waiting for "next", a percent outside 0..100). */
    Ignored,

    /** The guess was scored; "next" brings the next picture. */
    Scored,

    /** The guess of the last picture was scored: the run is over. */
    Finished,
}

/** The picture that was just guessed: what the player said, how far off it was and the points. The screen shows it until "next". */
data class FillReveal(val question: FillQuestion, val guess: Int, val error: Int, val score: Int)

/** The picture of the run for the UI. */
data class FillState(
    val puzzle: FillPuzzle,
    /** The guesses (percent) of the pictures done so far, and so the number of the picture being asked. */
    val guesses: List<Int>,
    /** The picture being asked (once the run is over, the last one). */
    val question: FillQuestion,
    /** The guess that was just scored and is waiting for "next", or null. */
    val reveal: FillReveal?,
    val status: FillStatus,
) {
    /** How many points off each guess was. */
    val errors: List<Int> get() = guesses.mapIndexed { i, g -> abs(g - puzzle.question(i).percent) }

    /** The points of each picture done so far. */
    val scores: List<Int> get() = errors.map { FillScore.of(it, puzzle.shape.forgivePoints) }

    /** The points so far (the most there is is 100 a round). */
    val total: Int get() = scores.sum()

    /** The most a run can score. */
    val best: Int get() = 100 * puzzle.rounds
}

/**
 * The rules of fill ratio, free of UI and time. A picture is shown for good; the player sets the percent of it that is full and confirms.
 * The guess scores `100 * max(0, 1 - error / forgive)`; "next" brings the next picture. There is no losing: the result is the sum of the
 * points, out of `100 * rounds`.
 */
class FillGame(puzzleStart: FillPuzzle) {
    var puzzle: FillPuzzle = puzzleStart
        private set
    private val guesses = ArrayList<Int>()
    private var reveal: FillReveal? = null
    private var status = FillStatus.Playing

    val isFinished: Boolean get() = status != FillStatus.Playing

    val state: FillState
        get() = FillState(puzzle, guesses.toList(), puzzle.question(minOf(guesses.size, puzzle.rounds - 1)), reveal, status)

    /** Scores the guess [percent] (0 to 100) for the picture being asked. */
    fun submit(percent: Int): FillResult {
        if (isFinished || reveal != null || percent !in 0..100) return FillResult.Ignored
        val question = puzzle.question(guesses.size)
        val error = abs(percent - question.percent)
        guesses += percent
        reveal = FillReveal(question, percent, error, FillScore.of(error, puzzle.shape.forgivePoints))
        if (guesses.size >= puzzle.rounds) {
            status = FillStatus.Won
            return FillResult.Finished
        }
        return FillResult.Scored
    }

    /** Brings the next picture. False if no guess is waiting. */
    fun next(): Boolean {
        if (isFinished || reveal == null) return false
        reveal = null
        return true
    }

    /** Starts the run over with the new pictures of [fresh]: nothing scored. False if the run is over or nothing was guessed yet. */
    fun restart(fresh: FillPuzzle): Boolean {
        if (isFinished || (guesses.isEmpty() && reveal == null)) return false
        puzzle = fresh
        guesses.clear()
        reveal = null
        return true
    }

    /** Puts back a saved run: the [saved] guesses. False if that cannot be (a guess outside 0..100, or as many as the run has). */
    fun restore(saved: List<Int>): Boolean {
        if (saved.size >= puzzle.rounds || saved.any { it !in 0..100 }) return false
        guesses.clear()
        guesses += saved
        reveal = null
        return true
    }

    /** New pictures for a run that is started over: the same level, another seed (a different one for every restart). */
    fun freshPuzzle(): FillPuzzle = FillPuzzle(puzzle.level, ((puzzle.seed.toLong() * 1_103_515_245L + 12_345L) and 0x7FFFFFFFL).toInt())
}

/** Makes the runs: only the seed is chosen at random, the level says the shape of the pictures. */
object FillGenerator {
    fun generate(seed: Int, difficulty: Difficulty): FillPuzzle = FillPuzzle(difficulty.ordinal + 1, Random(seed).nextInt(0, Int.MAX_VALUE))
}
