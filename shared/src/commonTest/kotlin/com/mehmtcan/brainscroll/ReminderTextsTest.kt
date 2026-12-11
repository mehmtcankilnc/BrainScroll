package com.mehmtcan.brainscroll

import com.mehmtcan.brainscroll.data.ReminderTexts
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class ReminderTextsTest {
    private val texts = ReminderTexts("T", listOf("p0", "p1"), listOf("s0 {n}", "s1 {n}"), listOf("b0", "b1", "b2"))

    @Test
    fun theStreakLineHasTheNumber() = assertEquals("s0 7", texts.pick(streak = 7, daysAway = 0, day = 10))

    @Test
    fun withoutAStreakTheLineIsPlain() = assertTrue(texts.pick(streak = 0, daysAway = 1, day = 3).startsWith("p"))

    @Test
    fun awayForDaysTalksToSomeoneWhoLeft() = assertTrue(texts.pick(streak = 5, daysAway = ReminderTexts.AWAY_DAYS, day = 3).startsWith("b"))

    @Test
    fun anotherDayAnotherLine() = assertNotEquals(texts.pick(0, 0, 4), texts.pick(0, 0, 5))

    @Test
    fun aDayBeforeTheEpochStillPicks() = assertTrue(texts.pick(0, 0, -3).startsWith("p"))
}
