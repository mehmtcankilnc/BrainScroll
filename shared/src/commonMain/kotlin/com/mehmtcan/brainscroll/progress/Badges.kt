package com.mehmtcan.brainscroll.progress

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.wordle.FinishedRound
import com.mehmtcan.brainscroll.game.wordle.Mode
import com.mehmtcan.brainscroll.game.wordle.Outcome
import com.mehmtcan.brainscroll.time.IstanbulDay

/**
 * Everything the badges are worked out from. Most of it comes from the history of finished puzzles, so a badge is earned again on a
 * new device without being saved; the things the history cannot say come in from outside.
 */
class BadgeFacts(
    /** Every finished puzzle, the ones solved with the guide included (those count for nothing here). */
    history: Collection<FinishedRound>,
    /** The best day streak of the daily puzzle, ever. */
    val bestDayStreak: Int,
    /** The games the feed has (a badge for trying them all). */
    val feedGames: Set<GameKind>,
    /** True while the player is first on a leaderboard (from the server; false when offline or never). */
    val leaderboardFirst: Boolean = false,
    /** The most puzzles solved in a row in one feed (kept on the device). */
    val bestFlow: Int = 0,
) {
    /** Puzzles the player did on their own: the guide was not used. */
    val own: List<FinishedRound> = history.filter { !it.assisted }
    val wins: List<FinishedRound> = own.filter { it.outcome == Outcome.WON }
    val dailyFinished: Int = own.count { it.mode == Mode.DAILY }

    fun winsOf(vararg games: GameKind): Int = wins.count { it.game in games }

    /** The Istanbul days the daily puzzle was finished on. */
    private val dailyDays: Set<Long> = own.filter { it.mode == Mode.DAILY }.map { it.dayIndex }.toSet()

    /** Weeks (Monday to Sunday) in which the daily puzzle was finished on all seven days. */
    val fullWeeks: Int = dailyDays.groupBy { weekOf(it) }.count { (_, days) -> days.size == 7 }

    /** Calendar months in which the daily puzzle was finished on every day of the month. */
    val fullMonths: Int = dailyDays.groupBy { IstanbulDay.date(it).let { (y, m, _) -> y * 100 + m } }
        .count { (key, days) -> days.size == daysInMonth(key / 100, key % 100) }

    /** Weekends (Saturday and Sunday of one week) on which a puzzle was finished on both days. */
    val weekends: Int = own.map { it.dayIndex }.toSet().groupBy { weekOf(it) }
        .count { (_, days) -> days.any { weekdayOf(it) == 5 } && days.any { weekdayOf(it) == 6 } }

    /** Puzzles finished between [from] and [until] o'clock (Istanbul), the end not included. */
    fun finishedBetween(from: Int, until: Int): Int = own.count { hourOf(it.finishedAt) in from until until }

    companion object {
        /** 0 = Monday ... 6 = Sunday (day 0 is Thursday 1970-01-01). */
        fun weekdayOf(dayIndex: Long): Int = (dayIndex + 3).mod(7L).toInt()
        fun weekOf(dayIndex: Long): Long = (dayIndex + 3).floorDiv(7L)
        fun hourOf(epochMillis: Long): Int = ((epochMillis - IstanbulDay.startOfDay(IstanbulDay.dayIndex(epochMillis))) / 3_600_000L).toInt()
        fun daysInMonth(year: Int, month: Int): Int = when (month) {
            2 -> if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 29 else 28
            4, 6, 9, 11 -> 30
            else -> 31
        }
    }
}

/** The three steps of a badge. A badge with one step only (a yes or no one) shows as gold. */
enum class Tier { Bronze, Silver, Gold }

/**
 * How far along a badge is: [current] against its [steps] (the targets of bronze, silver and gold, or fewer). The badge is earned when
 * the first step is reached; [tier] is the highest step reached.
 */
data class BadgeProgress(val current: Int, val steps: List<Int>) {
    constructor(current: Int, target: Int) : this(current, listOf(target))

    private val reached: Int get() = steps.count { current >= it }

    val done: Boolean get() = reached >= 1
    val maxed: Boolean get() = reached == steps.size

    /** How many steps are reached (0 to [steps] size). */
    val tiersReached: Int get() = reached

    /** The highest step reached, or null while none is. A single-step badge is gold. */
    val tier: Tier? get() = when {
        reached == 0 -> null
        steps.size == 1 -> Tier.Gold
        else -> Tier.entries[(reached - 1).coerceAtMost(2)]
    }

    /** The tier of the step being worked on (gold once everything is reached, and for a badge with one step). */
    val nextTier: Tier get() = if (steps.size == 1) Tier.Gold else Tier.entries[reached.coerceAtMost(steps.size - 1).coerceAtMost(2)]

    /** The target of the step being worked on (the last one once all are reached). */
    val target: Int get() = steps.firstOrNull { current < it } ?: steps.last()

    /** The target of the highest step reached (the first one while none is). */
    val reachedTarget: Int get() = if (reached == 0) steps.first() else steps[reached - 1]
}

/**
 * The badges, in the order they are shown. Each one is a mascot accessory (the picture is drawn elsewhere) with three steps, bronze,
 * silver and gold. A badge that is not earned yet is shown under its hidden name, never its real one, so it stays a surprise; the texts
 * for both are in the app texts under `badge_<id>_name`, `badge_<id>_hidden` and `badge_<id>_desc` (the description holds the target).
 */
enum class Badge(val id: String) {
    // Keeping at it
    Streak("streak"),
    DailyCount("dailycount"),
    FullWeek("fullweek"),
    FullMonth("fullmonth"),

    // Mastery
    Wins("wins"),
    HardMaster("hardmaster"),
    SudokuMaster("sudokumaster"),
    WordMaster("wordmaster"),
    Traveler("traveler"),
    FlowMaster("flowmaster"),
    Explorer("explorer"),

    // Time of day
    NightOwl("nightowl"),
    EarlyBird("earlybird"),
    WeekendWarrior("weekendwarrior"),

    // Others
    Leader("leader"),
    ;

    fun progress(f: BadgeFacts): BadgeProgress = when (this) {
        Streak -> BadgeProgress(f.bestDayStreak, listOf(7, 30, 100))
        DailyCount -> BadgeProgress(f.dailyFinished, listOf(25, 100, 300))
        FullWeek -> BadgeProgress(f.fullWeeks, listOf(1, 4, 12))
        FullMonth -> BadgeProgress(f.fullMonths, listOf(1, 3, 12))
        Wins -> BadgeProgress(f.wins.size, listOf(50, 250, 1000))
        HardMaster -> BadgeProgress(f.wins.count { it.difficulty == Difficulty.Hard }, listOf(25, 100, 400))
        SudokuMaster -> BadgeProgress(f.winsOf(GameKind.Sudoku), listOf(20, 75, 250))
        WordMaster -> BadgeProgress(f.winsOf(GameKind.Word), listOf(25, 100, 400))
        Traveler -> BadgeProgress(f.winsOf(GameKind.FindCountry, GameKind.WhichCountry, GameKind.FindCapital), listOf(15, 60, 200))
        FlowMaster -> BadgeProgress(f.bestFlow, listOf(15, 40, 100))
        Explorer -> {
            val tried = f.own.map { it.game }.toSet()
            val total = f.feedGames.size.coerceAtLeast(1)
            // Ten, twenty-five, then all of them (fewer steps when the feed has fewer games).
            BadgeProgress(f.feedGames.count { it in tried }, listOf(10, 25).filter { it < total } + total)
        }
        // A puzzle finished in the small hours (00:00 to 04:59 in Istanbul).
        NightOwl -> BadgeProgress(f.finishedBetween(0, 5), listOf(5, 25, 100))
        // ... and one finished in the early morning (05:00 to 08:59).
        EarlyBird -> BadgeProgress(f.finishedBetween(5, 9), listOf(5, 25, 100))
        WeekendWarrior -> BadgeProgress(f.weekends, listOf(2, 10, 30))
        Leader -> BadgeProgress(if (f.leaderboardFirst) 1 else 0, 1)
    }

    fun earned(f: BadgeFacts): Boolean = progress(f).done

    companion object {
        /** The badges earned, in the order of the list. */
        fun earned(f: BadgeFacts): List<Badge> = entries.filter { it.earned(f) }
    }
}
