package com.mehmtcan.brainscroll.game.anglesense

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.GameLevels
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * An angle to be copied: [degrees] is how wide it opens (10 to 170; on the hardest level also 190 to 350, the wide side). [targetTurn] and [answerTurn] say where the fixed ray of the picture
 * of the target and of the player's empty corner points (degrees, clockwise from the right), and [mirrored] on which side the angle opens.
 * The two corners are turned differently on purpose: the player has to see the opening, not copy the direction of a line.
 */
data class AngleQuestion(val degrees: Int, val targetTurn: Int, val answerTurn: Int, val mirrored: Boolean)

/** The score of a guess: 100 for the exact angle, down to 0 at [forgive] degrees off. */
object AngleScore {
    fun of(error: Int, forgive: Int): Int = (100.0 * max(0.0, 1.0 - error.toDouble() / forgive)).roundToInt()
}

/**
 * A run of angle sense: [rounds] angles of one [level]'s shape (see [GameLevels.angleSense]: easy angles are multiples of 15 and stay on
 * screen, the others are any whole degree and are shown for a short time). Every angle comes from the [seed] and its number (see
 * [question]), so a saved run needs only these numbers. The run is saved as text (see [encode]).
 */
class AnglePuzzle(val level: Int, val seed: Int) {
    init {
        require(level in 1..3) { "level $level" }
        require(seed >= 0) { "seed $seed" }
    }

    val shape: GameLevels.AngleShape get() = GameLevels.angleSense(Difficulty.entries[level - 1])
    val rounds: Int get() = shape.rounds

    /** The angle of round [round] (from 0). The same run always gives the same angles. */
    fun question(round: Int): AngleQuestion {
        require(round in 0 until rounds) { "round $round" }
        val random = Random(seed.toLong() * 7_919L + round)
        val step = shape.step
        // No angle is near a straight line or a closed one: those are guessed by eye, so they teach and score nothing.
        val low = if (step == 1) MIN_DEGREES else step
        // The hardest level also asks the wide angles (more than a straight line); the ones next to 180 are left out like the ones near 0.
        val choices = (low..shape.maxDegrees - low).filter { it % step == 0 && (it <= MAX_DEGREES || it >= 360 - MAX_DEGREES) && (it != 180) }
        var degrees = choices[random.nextInt(choices.size)]
        // The same angle twice in a row would let the player repeat the last guess.
        if (round > 0 && step > 1) {
            val before = question(round - 1).degrees
            while (degrees == before) degrees = choices[random.nextInt(choices.size)]
        }
        val targetTurn = random.nextInt(24) * 15
        val mirrored = random.nextBoolean()
        val answerTurn = answerTurnFor(random, degrees, targetTurn, mirrored, if (step == 1) 5 else 15)
        return AngleQuestion(degrees, targetTurn, answerTurn, mirrored)
    }

    /**
     * Where the fixed ray of the player's corner points. No line of the player's corner (the fixed ray, and the arm when it is right,
     * on either side) may lie along a line of the target ([MIN_LINE_GAP] degrees apart at least), or the player could copy a direction
     * instead of an opening. The turns are tried from a random one in steps of [grid]; if none is clear enough the clearest is taken.
     */
    private fun answerTurnFor(random: Random, degrees: Int, targetTurn: Int, mirrored: Boolean, grid: Int): Int {
        val count = 360 / grid
        val first = random.nextInt(count)
        val targetArm = targetTurn + if (mirrored) -degrees else degrees
        var best = first * grid
        var bestGap = -1
        for (i in 0 until count) {
            val turn = ((first + i) % count) * grid
            val gap = lineGap(listOf(targetTurn, targetArm), listOf(turn, turn + degrees, turn - degrees))
            if (gap >= MIN_LINE_GAP) return turn
            if (gap > bestGap) {
                bestGap = gap
                best = turn
            }
        }
        return best
    }

    /** The level and the seed in base 36. */
    fun encode(): String = "$level${seed.toString(36)}"

    override fun equals(other: Any?) = other is AnglePuzzle && level == other.level && seed == other.seed

    override fun hashCode() = 31 * level + seed

    companion object {
        const val MIN_DEGREES = 10
        const val MAX_DEGREES = 170

        /** The least a line of the player's corner is turned away from a line of the target (lines, so 0 and 180 are the same). */
        const val MIN_LINE_GAP = 15

        /** The smallest turn between any line of [a] and any line of [b], in degrees (0 to 90): directions count mod 180. */
        fun lineGap(a: List<Int>, b: List<Int>): Int = a.minOf { x ->
            b.minOf { y ->
                val d = (((x - y) % 180) + 180) % 180
                minOf(d, 180 - d)
            }
        }

        /** Reads what [encode] wrote. Null if it is not a run (so a saved game of another kind starts a new one). */
        fun decode(text: String): AnglePuzzle? {
            if (text.length < 2) return null
            val level = text[0].digitToIntOrNull() ?: return null
            val seed = text.substring(1).toIntOrNull(36) ?: return null
            return runCatching { AnglePuzzle(level, seed) }.getOrNull()
        }
    }
}
