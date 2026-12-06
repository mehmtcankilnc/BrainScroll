package com.mehmtcan.brainscroll.game.dotcount

import com.mehmtcan.brainscroll.game.Difficulty
import kotlin.random.Random

/** Playing: pictures are still to be counted. Won: all of them were (there is no losing: every guess scores). */
enum class DotStatus { Playing, Won }

/** What a guess did. */
enum class DotResult {
    /** Nothing changed (a run that is over, not started, a guess already waiting for "next", a number outside 1..999). */
    Ignored,

    /** The guess was scored; "next" brings the next picture. */
    Scored,

    /** The guess of the last picture was scored: the run is over. */
    Finished,
}

/** The picture that was just guessed: what the player said, the real number and the points. The screen shows it until "next". */
data class DotReveal(val question: DotQuestion, val guess: Int, val score: Int)

/** The picture of the run for the UI. */
data class DotState(
    val puzzle: DotPuzzle,
    /** Whether the player pressed start: until then nothing is shown. */
    val started: Boolean,
    /** Goes up every time the screen has to show the dots of a round: when the run is started and when "next" is pressed. */
    val showToken: Int,
    /** The guesses of the pictures counted so far, and so the number of the picture being asked. */
    val guesses: List<Int>,
    /** The picture being asked (once the run is over, the last one). */
    val question: DotQuestion,
    /** The guess that was just scored and is waiting for "next", or null. */
    val reveal: DotReveal?,
    val status: DotStatus,
) {
    /** The points of each picture counted so far. */
    val scores: List<Int> get() = guesses.mapIndexed { i, g -> DotScore.of(g, puzzle.question(i).count, puzzle.shape.forgivePercent) }

    /** How far each guess was from the real number, in whole numbers (a guess of 3 too many is 3, of 3 too few is also 3). */
    val errors: List<Int> get() = guesses.mapIndexed { i, g -> kotlin.math.abs(g - puzzle.question(i).count) }

    /** The points so far (the most there is is 100 a round). */
    val total: Int get() = scores.sum()

    /** The most a run can score. */
    val best: Int get() = 100 * puzzle.rounds
}

/**
 * The rules of dot count, free of UI and time. A picture of dots is shown for a short time, then it goes; the player types how many there
 * were and confirms. The guess scores `100 * max(0, 1 - relativeError / forgive)`; "next" brings the next picture. There is no losing: the
 * result is the sum of the points, out of `100 * rounds`. How long the dots stay is the screen's business.
 */
class DotGame(puzzleStart: DotPuzzle) {
    var puzzle: DotPuzzle = puzzleStart
        private set
    private var started = false
    private var token = 0
    private val guesses = ArrayList<Int>()
    private var reveal: DotReveal? = null
    private var status = DotStatus.Playing

    val isFinished: Boolean get() = status != DotStatus.Playing

    val state: DotState
        get() = DotState(puzzle, started, token, guesses.toList(), puzzle.question(minOf(guesses.size, puzzle.rounds - 1)), reveal, status)

    /** The player pressed start: the first picture is shown (the screen does that when [DotState.showToken] goes up). False if it was started already. */
    fun start(): Boolean {
        if (isFinished || started) return false
        started = true
        token++
        return true
    }

    /** Scores the guess [number] (1 to 999) for the picture being asked. */
    fun submit(number: Int): DotResult {
        if (isFinished || !started || reveal != null || number !in 1..DotPuzzle.MAX_GUESS) return DotResult.Ignored
        val question = puzzle.question(guesses.size)
        guesses += number
        reveal = DotReveal(question, number, DotScore.of(number, question.count, puzzle.shape.forgivePercent))
        if (guesses.size >= puzzle.rounds) {
            status = DotStatus.Won
            return DotResult.Finished
        }
        return DotResult.Scored
    }

    /** Brings the next picture (the screen shows it when [DotState.showToken] goes up). False if no guess is waiting. */
    fun next(): Boolean {
        if (isFinished || reveal == null) return false
        reveal = null
        token++
        return true
    }

    /** Starts the run over with the new pictures of [fresh]: nothing scored, start has to be pressed again. False if the run is over or nothing was started yet. */
    fun restart(fresh: DotPuzzle): Boolean {
        if (isFinished || (!started && guesses.isEmpty())) return false
        puzzle = fresh
        started = false
        guesses.clear()
        reveal = null
        token++
        return true
    }

    /**
     * Puts back a saved run: the [saved] guesses of the pictures counted and whether it was [wasStarted]. The dots are not shown again (the
     * player may have left to do something else; to see pictures again the run is started over). False if that cannot be (a guess outside
     * 1..999, as many as the run has, or guesses with no start).
     */
    fun restore(saved: List<Int>, wasStarted: Boolean): Boolean {
        if (saved.size >= puzzle.rounds || saved.any { it !in 1..DotPuzzle.MAX_GUESS } || (saved.isNotEmpty() && !wasStarted)) return false
        guesses.clear()
        guesses += saved
        started = wasStarted
        reveal = null
        return true
    }

    /** New pictures for a run that is started over: the same level, another seed (a different one for every restart). */
    fun freshPuzzle(): DotPuzzle = DotPuzzle(puzzle.level, ((puzzle.seed.toLong() * 1_103_515_245L + 12_345L) and 0x7FFFFFFFL).toInt())
}

/** Makes the runs: only the seed is chosen at random, the level says the shape of the pictures. */
object DotGenerator {
    fun generate(seed: Int, difficulty: Difficulty): DotPuzzle = DotPuzzle(difficulty.ordinal + 1, Random(seed).nextInt(0, Int.MAX_VALUE))
}
