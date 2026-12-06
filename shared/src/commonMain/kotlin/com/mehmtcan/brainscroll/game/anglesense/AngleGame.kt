package com.mehmtcan.brainscroll.game.anglesense

import com.mehmtcan.brainscroll.game.Difficulty
import kotlin.math.abs
import kotlin.random.Random

/** Playing: angles are still to be copied. Won: all of them were (there is no losing: every guess scores). */
enum class AngleStatus { Playing, Won }

/** What a guess did. */
enum class AngleResult {
    /** Nothing changed (a run that is over, not started, a guess already waiting for "next", an angle outside 0..the level's most). */
    Ignored,

    /** The guess was scored; "next" brings the next angle. */
    Scored,

    /** The guess of the last angle was scored: the run is over. */
    Finished,
}

/** The angle that was just guessed: what the player set, how far off it was and the points. The screen shows it until "next". */
data class AngleReveal(val question: AngleQuestion, val guess: Int, val error: Int, val score: Int)

/** The picture of the run for the UI. */
data class AngleState(
    val puzzle: AnglePuzzle,
    /** Whether the player pressed start: until then nothing is shown. (A run whose target stays on screen needs no start.) */
    val started: Boolean,
    /** Goes up every time the screen has to show the target of a round: when the run is started and when "next" is pressed. */
    val showToken: Int,
    /** The errors (whole degrees) of the angles guessed so far, and so the number of the angle being asked. */
    val errors: List<Int>,
    /** The angle being asked (once the run is over, the last one). */
    val question: AngleQuestion,
    /** The guess that was just scored and is waiting for "next", or null. */
    val reveal: AngleReveal?,
    val status: AngleStatus,
) {
    /** The points of each angle guessed so far. */
    val scores: List<Int> get() = errors.map { AngleScore.of(it, puzzle.shape.forgiveDegrees) }

    /** The points so far (the most there is is 100 a round). */
    val total: Int get() = scores.sum()

    /** The most a run can score. */
    val best: Int get() = 100 * puzzle.rounds
}

/**
 * The rules of angle sense, free of UI and time. An angle is shown (for a while, or for good, by the level); the player sets an angle of
 * their own in an empty corner and confirms. The guess scores `100 * max(0, 1 - error / 30)`; "next" brings the next angle. There is no
 * losing: the result is the sum of the points, out of `100 * rounds`. How long the target stays is the screen's business.
 */
class AngleGame(puzzleStart: AnglePuzzle) {
    var puzzle: AnglePuzzle = puzzleStart
        private set
    private var started = !needsStart(puzzleStart)
    private var token = 0
    private val errors = ArrayList<Int>()
    private var reveal: AngleReveal? = null
    private var status = AngleStatus.Playing

    val isFinished: Boolean get() = status != AngleStatus.Playing

    val state: AngleState
        get() = AngleState(puzzle, started, token, errors.toList(), puzzle.question(minOf(errors.size, puzzle.rounds - 1)), reveal, status)

    /** The player pressed start: the target of the first angle is shown (the screen does that when [AngleState.showToken] goes up). False if it was started already. */
    fun start(): Boolean {
        if (isFinished || started) return false
        started = true
        token++
        return true
    }

    /** Scores the guess [degrees] (0 to the level's most, 180 or 360) for the angle being asked. */
    fun submit(degrees: Int): AngleResult {
        if (isFinished || !started || reveal != null || degrees !in 0..puzzle.shape.maxDegrees) return AngleResult.Ignored
        val question = puzzle.question(errors.size)
        val error = abs(degrees - question.degrees)
        errors += error
        reveal = AngleReveal(question, degrees, error, AngleScore.of(error, puzzle.shape.forgiveDegrees))
        if (errors.size >= puzzle.rounds) {
            status = AngleStatus.Won
            return AngleResult.Finished
        }
        return AngleResult.Scored
    }

    /** Brings the next angle (the screen shows its target when [AngleState.showToken] goes up). False if no guess is waiting. */
    fun next(): Boolean {
        if (isFinished || reveal == null) return false
        reveal = null
        token++
        return true
    }

    /**
     * Starts the run over with the new angles of [fresh]: nothing scored, and start has to be pressed again if the level needs it. Returns
     * false if the run is over, or nothing was started or scored yet.
     */
    fun restart(fresh: AnglePuzzle): Boolean {
        if (isFinished || (!started && errors.isEmpty()) || (!needsStart(puzzle) && errors.isEmpty() && reveal == null)) return false
        puzzle = fresh
        started = !needsStart(fresh)
        errors.clear()
        reveal = null
        token++
        return true
    }

    /**
     * Puts back a saved run: the [saved] errors of the angles scored and whether it was [wasStarted]. The target is not shown again (the
     * player may have left to do something else; to see angles again the run is started over). Returns false if that cannot be (an error
     * outside 0..180, or as many as the run has, or errors with no start).
     */
    fun restore(saved: List<Int>, wasStarted: Boolean): Boolean {
        if (saved.size >= puzzle.rounds || saved.any { it !in 0..puzzle.shape.maxDegrees } || (saved.isNotEmpty() && !wasStarted && needsStart(puzzle))) return false
        errors.clear()
        errors += saved
        started = wasStarted || !needsStart(puzzle)
        reveal = null
        return true
    }

    /** New angles for a run that is started over: the same level, another seed (a different one for every restart). */
    fun freshPuzzle(): AnglePuzzle = AnglePuzzle(puzzle.level, ((puzzle.seed.toLong() * 1_103_515_245L + 12_345L) and 0x7FFFFFFFL).toInt())

    private fun needsStart(puzzle: AnglePuzzle) = puzzle.shape.showMs > 0
}

/** Makes the runs: only the seed is chosen at random, the level says the shape of the angles. */
object AngleGenerator {
    fun generate(seed: Int, difficulty: Difficulty): AnglePuzzle = AnglePuzzle(difficulty.ordinal + 1, Random(seed).nextInt(0, Int.MAX_VALUE))
}
