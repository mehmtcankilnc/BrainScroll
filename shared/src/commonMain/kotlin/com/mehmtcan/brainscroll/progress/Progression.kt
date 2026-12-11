package com.mehmtcan.brainscroll.progress

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.wordle.FinishedRound
import com.mehmtcan.brainscroll.game.wordle.Mode
import com.mehmtcan.brainscroll.game.wordle.Outcome

/**
 * What a puzzle is worth in experience points (XP). XP is never stored: it is added up from the history of finished puzzles, so
 * it is the same on every device the player signs in on, and a rule change here changes everyone's total the same way.
 */
object Xp {
    /** A puzzle finished with the guide: it counts for no statistic, so it is worth very little. */
    const val ASSISTED = 5

    /** A puzzle that was lost is worth nothing: XP is for solving. */
    const val LOST = 0

    /** A daily puzzle that was solved is worth this much more than the same puzzle in the feed. The guide is not offered there. */
    const val DAILY_BONUS = 40

    /** A win by level: the harder board is worth more. */
    fun forWin(level: Difficulty): Int = when (level) {
        Difficulty.Easy -> 15
        Difficulty.Medium -> 20
        Difficulty.Hard -> 30
    }

    fun forRound(round: FinishedRound): Int {
        val base = when {
            round.assisted -> ASSISTED
            round.outcome == Outcome.WON -> forWin(round.difficulty)
            else -> LOST
        }
        val daily = if (round.mode == Mode.DAILY && round.outcome == Outcome.WON) DAILY_BONUS else 0
        return base + daily
    }

    fun total(history: Collection<FinishedRound>): Int = history.sumOf { forRound(it) }
}

/**
 * XP just earned: [amount] of it, the new level when it was a level up (null otherwise), a counter [seq] so two equal gains are two
 * events, and the moment [atMillis] (a gain shown late, long after it happened, is not shown).
 */
data class XpGain(val amount: Int, val levelUp: Int?, val seq: Int, val atMillis: Long)

/** Where a total of XP puts the player: the level, how far into it, and what the level needs. */
data class Level(
    val number: Int,
    /** XP earned since this level began. */
    val into: Int,
    /** XP this level asks for before the next one. */
    val needed: Int,
) {
    val fraction: Float get() = if (needed <= 0) 0f else (into.toFloat() / needed).coerceIn(0f, 1f)
    val rank: Rank get() = Rank.of(number)

    companion object {
        /** XP that level [level] asks for before the next one: 120 for level 1, 20 more for each level up to level 9 (280), then 50 more each. */
        fun needed(level: Int): Int =
            if (level <= 9) 120 + 20 * (level - 1) else 120 + 20 * 8 + 50 * (level - 9)

        fun of(totalXp: Int): Level {
            var level = 1
            var left = totalXp.coerceAtLeast(0)
            while (left >= needed(level)) {
                left -= needed(level)
                level++
            }
            return Level(level, left, needed(level))
        }
    }
}

/** The title that goes with a band of levels. The words are in the app texts; this is only the order. */
enum class Rank(val id: String, val fromLevel: Int) {
    Apprentice("apprentice", 1),
    Journeyman("journeyman", 5),
    Expert("expert", 10),
    Master("master", 20),
    Grandmaster("grandmaster", 35),
    ;

    companion object {
        fun of(level: Int): Rank = entries.last { level >= it.fromLevel }
    }
}
