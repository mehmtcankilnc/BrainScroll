package com.mehmtcan.brainscroll.stats

import com.mehmtcan.brainscroll.time.IstanbulDay
import kotlin.test.Test
import kotlin.test.assertEquals

class StreakIconTest {
    private fun at(day: Long, hour: Int, minute: Int = 0) = IstanbulDay.startOfDay(day) + hour * 3_600_000L + minute * 60_000L

    /** [length] finished days in a row, the last one on [lastDay]. */
    private fun run(length: Int, lastDay: Long) = (lastDay - length + 1..lastDay).toList()

    private fun forState(streak: Int, played: Boolean = true, broken: Boolean = false, evening: Boolean = false) =
        StreakIcon.forState(streak, played, broken, evening)

    @Test
    fun theThresholdsAreFiveFourteenAndThirty() {
        for ((streak, icon) in listOf(
            0 to StreakIcon.Default, 4 to StreakIcon.Default, 5 to StreakIcon.Excited, 13 to StreakIcon.Excited,
            14 to StreakIcon.Motivated, 29 to StreakIcon.Motivated, 30 to StreakIcon.Strong, 400 to StreakIcon.Strong,
        )) assertEquals(icon, forState(streak), "streak $streak")
    }

    @Test
    fun inDangerOnlyInTheEveningOnlyWithAStreakAndOnlyWhileTodayIsOpen() {
        assertEquals(StreakIcon.AtRisk, forState(8, played = false, evening = true))
        assertEquals(StreakIcon.Excited, forState(8, played = false, evening = false), "in the morning there is time")
        assertEquals(StreakIcon.Excited, forState(8, played = true, evening = true), "today is done")
        assertEquals(StreakIcon.Default, forState(0, played = false, evening = true), "nothing to lose")
    }

    @Test
    fun brokenWinsOverEverything() {
        assertEquals(StreakIcon.Broken, forState(0, played = false, broken = true, evening = true))
        assertEquals(StreakIcon.Broken, forState(40, broken = true))
    }

    @Test
    fun theDayAndTheEveningAreIstanbulTime() {
        val day = 20_000L
        val days = run(8, day - 1) // finished up to yesterday
        assertEquals(StreakIcon.Excited, StreakIcon.forPlayer(days, at(day, 17, 59), pro = false), "just before 18:00")
        assertEquals(StreakIcon.AtRisk, StreakIcon.forPlayer(days, at(day, 18, 0), pro = false), "18:00 sharp")
        assertEquals(StreakIcon.AtRisk, StreakIcon.forPlayer(days, at(day, 23, 59), pro = false))
        // One minute after midnight a new day has begun: yesterday was the last day finished, so today is open but it is night.
        assertEquals(StreakIcon.Excited, StreakIcon.forPlayer(run(8, day), at(day + 1, 0, 1), pro = false))
        // A phone in another time zone changes nothing: the moment is the same instant.
        assertEquals(StreakIcon.Excited, StreakIcon.forPlayer(days, at(day, 9), pro = false))
    }

    @Test
    fun aMissedDayBreaksTheStreakUnlessAFreezeCoversIt() {
        val day = 20_000L
        // 10 days finished, the last one two days ago: yesterday was missed. Free rule: no freeze yet (first at 15 days).
        val broken = run(10, day - 2)
        assertEquals(StreakIcon.Broken, StreakIcon.forPlayer(broken, at(day, 9), pro = false))
        // The same player under the Pro rule has a freeze (one every 7 days): the missed day is covered, no anger.
        assertEquals(StreakIcon.Excited, StreakIcon.forPlayer(broken, at(day, 9), pro = true))
        // With a free freeze earned at 15 days the missed day is covered too.
        assertEquals(StreakIcon.Motivated, StreakIcon.forPlayer(run(16, day - 2), at(day, 9), pro = false))
    }

    @Test
    fun brokenLastsThreeDaysAndEndsWithAFinishedPuzzle() {
        val day = 20_000L
        val old = run(10, day - 2)
        assertEquals(StreakIcon.Broken, StreakIcon.forPlayer(old, at(day + 1, 9), pro = false), "three days after the last puzzle")
        assertEquals(StreakIcon.Default, StreakIcon.forPlayer(old, at(day + 2, 9), pro = false), "four days: the plain mascot is back")
        // Finishing a puzzle starts a new streak of one: the plain mascot.
        assertEquals(StreakIcon.Default, StreakIcon.forPlayer(old + day, at(day, 10), pro = false))
    }

    @Test
    fun aShortStreakThatBreaksIsNoEvent() {
        val day = 20_000L
        assertEquals(StreakIcon.Default, StreakIcon.forPlayer(run(2, day - 2), at(day, 9), pro = false))
        assertEquals(StreakIcon.Broken, StreakIcon.forPlayer(run(3, day - 2), at(day, 9), pro = false))
    }

    @Test
    fun aNewPlayerHasTheDefaultIconAndNeverAnAlarm() {
        val day = 20_000L
        assertEquals(StreakIcon.Default, StreakIcon.forPlayer(emptyList(), at(day, 23), pro = false))
    }
}
