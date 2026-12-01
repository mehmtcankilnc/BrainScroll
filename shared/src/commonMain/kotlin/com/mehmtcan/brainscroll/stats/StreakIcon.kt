package com.mehmtcan.brainscroll.stats

import com.mehmtcan.brainscroll.time.IstanbulDay

/**
 * The app icon that goes with the day streak (docs/decisions.md, "BrainScroll 1.1" F). The default is the plain mascot; it gets more excited
 * as the streak grows, and worried or angry when the streak is in danger or just broke. The picture of each one is a separate
 * piece of work (every icon is approved by the owner before it is wired); this is only the rule that says which one is due.
 */
enum class StreakIcon {
    Default,

    /** A streak of [EXCITED_AT] days or more. */
    Excited,

    /** [MOTIVATED_AT] days or more. */
    Motivated,

    /** [STRONG_AT] days (a month) or more. */
    Strong,

    /** The player has a streak and has not finished today's puzzle yet, and it is evening. */
    AtRisk,

    /** A day was missed and no freeze covered it: the streak is gone. Shown for [BROKEN_DAYS] days or until a puzzle is finished. */
    Broken,
    ;

    companion object {
        const val EXCITED_AT = 5
        const val MOTIVATED_AT = 14
        const val STRONG_AT = 30

        /** From this hour of the Istanbul day (24-hour clock) an unfinished puzzle puts the streak "in danger". */
        const val EVENING_HOUR = 18

        /** A streak shorter than this does not make the icon angry when it breaks (losing a streak of one or two days is no event). */
        const val BROKEN_MIN_RUN = 3

        /** How many days after the last finished puzzle the "broken" icon stays; then the plain mascot comes back by itself. */
        const val BROKEN_DAYS = 3

        /**
         * The icon for a state. [streak] is the current day streak (0 once broken), [playedToday] says today's puzzle is finished,
         * [broken] says the streak just broke for good, [evening] says it is evening in Istanbul. Broken wins over everything; the
         * danger icon only appears for a player who has a streak to lose.
         */
        fun forState(streak: Int, playedToday: Boolean, broken: Boolean, evening: Boolean): StreakIcon = when {
            broken -> Broken
            streak > 0 && !playedToday && evening -> AtRisk
            streak >= STRONG_AT -> Strong
            streak >= MOTIVATED_AT -> Motivated
            streak >= EXCITED_AT -> Excited
            else -> Default
        }

        /**
         * The icon for a player from the days they finished the daily puzzle ([finishedDays], Istanbul day indexes), at the moment
         * [nowMillis] (epoch milliseconds). Freezes are counted by [DayStreaks]: a freeze that covers a missed day keeps the streak,
         * so the icon does not turn angry. The day and the hour are Istanbul's, whatever the clock of the phone says.
         */
        fun forPlayer(finishedDays: Collection<Long>, nowMillis: Long, pro: Boolean): StreakIcon {
            val today = IstanbulDay.dayIndex(nowMillis)
            val streak = DayStreaks.compute(finishedDays, today, pro)
            val last = finishedDays.maxOrNull()
            val playedToday = last == today
            val broken = streak.current == 0 && last != null && today - last <= BROKEN_DAYS &&
                DayStreaks.compute(finishedDays, last, pro).current >= BROKEN_MIN_RUN
            val hour = ((nowMillis + 3 * 3_600_000L).mod(IstanbulDay.DAY_MILLIS) / 3_600_000L).toInt()
            return forState(streak.current, playedToday, broken, evening = hour >= EVENING_HOUR)
        }
    }
}
