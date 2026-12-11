package com.mehmtcan.brainscroll.progress

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RareWinTest {
    @Test
    fun rateZeroNeverAndRateOneAlways() {
        val r = Random(1)
        repeat(200) { assertNull(rollRareWin(r, 0.0)) }
        repeat(200) { assertTrue(rollRareWin(r, 1.0) != null) }
    }

    @Test
    fun aboutOneInTenIsRareAndAllFourShowUp() {
        val r = Random(42)
        val rolls = List(10_000) { rollRareWin(r) }
        val rare = rolls.filterNotNull()
        assertTrue(rare.size in 800..1200, "rare count ${rare.size}")
        assertEquals(RareWin.entries.toSet(), rare.toSet())
    }
}
