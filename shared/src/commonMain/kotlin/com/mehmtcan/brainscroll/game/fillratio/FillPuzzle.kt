package com.mehmtcan.brainscroll.game.fillratio

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.GameLevels
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * A round: how many percent of the picture is full ([percent], 5 to 95), how it is drawn ([kind]) and, for the grid, which of its
 * [GRID_CELLS] cells are full ([cells], exactly [percent] of them).
 */
data class FillQuestion(val percent: Int, val kind: GameLevels.FillKind, val cells: Set<Int>) {
    companion object {
        const val GRID_SIDE = 10
        const val GRID_CELLS = GRID_SIDE * GRID_SIDE
    }
}

/** The score of a guess: 100 for the exact percent, down to 0 at [forgive] points off. */
object FillScore {
    fun of(error: Int, forgive: Int): Int = (100.0 * max(0.0, 1.0 - error.toDouble() / forgive)).roundToInt()
}

/**
 * A run of fill ratio: [rounds] pictures of one [level]'s shape (see [GameLevels.fillRatio]). Every picture comes from the [seed] and its
 * number (see [question]), so a saved run needs only these numbers. The run is saved as text (see [encode]).
 */
class FillPuzzle(val level: Int, val seed: Int) {
    init {
        require(level in 1..3) { "level $level" }
        require(seed >= 0) { "seed $seed" }
    }

    val shape: GameLevels.FillShape get() = GameLevels.fillRatio(Difficulty.entries[level - 1])
    val rounds: Int get() = shape.rounds

    private val questions: List<FillQuestion> by lazy {
        val list = ArrayList<FillQuestion>(rounds)
        for (round in 0 until rounds) list += make(round, list.lastOrNull())
        list
    }

    /** The picture of round [round] (from 0). The same run always gives the same pictures. */
    fun question(round: Int): FillQuestion {
        require(round in 0 until rounds) { "round $round" }
        return questions[round]
    }

    private fun make(round: Int, before: FillQuestion?): FillQuestion {
        val random = Random(seed.toLong() * 7_919L + round + 1)
        val shape = shape
        val choices = (MIN_PERCENT..MAX_PERCENT).filter { it % shape.step == 0 }
        var percent = choices[random.nextInt(choices.size)]
        // Two pictures in a row with nearly the same fill would let the player repeat the last guess.
        if (before != null) {
            var guard = 0
            while (kotlin.math.abs(percent - before.percent) < MIN_GAP && guard++ < 200) percent = choices[random.nextInt(choices.size)]
        }
        var kind = shape.kinds[random.nextInt(shape.kinds.size)]
        // The same picture twice in a row only when the level has just the one.
        if (before != null && shape.kinds.size > 1) while (kind == before.kind) kind = shape.kinds[random.nextInt(shape.kinds.size)]
        val cells = if (kind == GameLevels.FillKind.Grid) scatter(percent, random) else emptySet()
        return FillQuestion(percent, kind, cells)
    }

    /** [count] of the grid's cells, picked anywhere. */
    private fun scatter(count: Int, random: Random): Set<Int> = (0 until FillQuestion.GRID_CELLS).shuffled(random).take(count).toSet()

    /** The level and the seed in base 36. */
    fun encode(): String = "$level${seed.toString(36)}"

    override fun equals(other: Any?) = other is FillPuzzle && level == other.level && seed == other.seed

    override fun hashCode() = 31 * level + seed

    companion object {
        /** No picture is nearly empty or full: those are guessed by eye. */
        const val MIN_PERCENT = 5
        const val MAX_PERCENT = 95

        /** Two rounds of a run never have a percent closer than this. */
        const val MIN_GAP = 10

        /** Reads what [encode] wrote. Null if it is not a run (so a saved game of another kind starts a new one). */
        fun decode(text: String): FillPuzzle? {
            if (text.length < 2) return null
            val level = text[0].digitToIntOrNull() ?: return null
            val seed = text.substring(1).toIntOrNull(36) ?: return null
            return runCatching { FillPuzzle(level, seed) }.getOrNull()
        }

    }
}
