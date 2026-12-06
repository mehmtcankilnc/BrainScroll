package com.mehmtcan.brainscroll.game.dotcount

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.GameLevels
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

/** One dot, on a square that is [DotQuestion.SPAN] wide: 0 is the left (top) edge, SPAN the right (bottom) one. */
data class Dot(val x: Int, val y: Int)

/** A round: how many dots there are and where they are (none touches another). */
data class DotQuestion(val count: Int, val dots: List<Dot>) {
    companion object {
        const val SPAN = 1000
    }
}

/** The score of a guess: 100 for the exact number, down to 0 when it is [forgivePercent] percent of the real number off. */
object DotScore {
    fun of(guess: Int, count: Int, forgivePercent: Int): Int {
        val relative = abs(guess - count) * 100.0 / count
        return (100.0 * max(0.0, 1.0 - relative / forgivePercent)).roundToInt()
    }
}

/**
 * A run of dot count: [rounds] pictures of one [level]'s shape (see [GameLevels.dotCount]). Every picture comes from the [seed] and its
 * number (see [question]), so a saved run needs only these numbers. The run is saved as text (see [encode]).
 */
class DotPuzzle(val level: Int, val seed: Int) {
    init {
        require(level in 1..3) { "level $level" }
        require(seed >= 0) { "seed $seed" }
    }

    val shape: GameLevels.DotShape get() = GameLevels.dotCount(Difficulty.entries[level - 1])
    val rounds: Int get() = shape.rounds

    private val questions: List<DotQuestion> by lazy {
        val list = ArrayList<DotQuestion>(rounds)
        for (round in 0 until rounds) list += make(round, list.lastOrNull()?.count)
        list
    }

    /** The picture of round [round] (from 0). The same run always gives the same pictures. */
    fun question(round: Int): DotQuestion {
        require(round in 0 until rounds) { "round $round" }
        return questions[round]
    }

    private fun make(round: Int, before: Int?): DotQuestion {
        val random = Random(seed.toLong() * 7_919L + round + 1)
        val shape = shape
        var count = random.nextInt(shape.minDots, shape.maxDots + 1)
        // The same number twice in a row would let the player repeat the last guess.
        if (before != null) {
            var guard = 0
            while (abs(count - before) < MIN_GAP && guard++ < 50) count = random.nextInt(shape.minDots, shape.maxDots + 1)
        }
        return DotQuestion(count, place(count, random))
    }

    /** [count] dots with at least [MIN_DISTANCE] between any two, by trying places until one is free. */
    private fun place(count: Int, random: Random): List<Dot> {
        val dots = ArrayList<Dot>(count)
        val low = MARGIN
        val high = DotQuestion.SPAN - MARGIN
        var distance = MIN_DISTANCE
        var tries = 0
        while (dots.size < count) {
            val dot = Dot(random.nextInt(low, high + 1), random.nextInt(low, high + 1))
            if (dots.all { sq(it.x - dot.x) + sq(it.y - dot.y) >= distance * distance }) {
                dots += dot
                tries = 0
            } else if (++tries > 400) {
                // A crowded square: let the dots come a little closer (this never happens with the counts of the levels).
                distance = distance * 9 / 10
                tries = 0
            }
        }
        return dots
    }

    private fun sq(v: Int) = v * v

    /** The level and the seed in base 36. */
    fun encode(): String = "$level${seed.toString(36)}"

    override fun equals(other: Any?) = other is DotPuzzle && level == other.level && seed == other.seed

    override fun hashCode() = 31 * level + seed

    companion object {
        /** The least distance between two dot centres, and the edge of the square no dot touches, in [DotQuestion.SPAN] units. */
        const val MIN_DISTANCE = 62
        const val MARGIN = 40

        /** Two rounds of a run never have a count closer than this. */
        const val MIN_GAP = 3

        /** The most a guess can be (three digits). */
        const val MAX_GUESS = 999

        /** Reads what [encode] wrote. Null if it is not a run (so a saved game of another kind starts a new one). */
        fun decode(text: String): DotPuzzle? {
            if (text.length < 2) return null
            val level = text[0].digitToIntOrNull() ?: return null
            val seed = text.substring(1).toIntOrNull(36) ?: return null
            return runCatching { DotPuzzle(level, seed) }.getOrNull()
        }
    }
}
