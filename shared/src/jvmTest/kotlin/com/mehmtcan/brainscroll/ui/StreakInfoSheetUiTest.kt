package com.mehmtcan.brainscroll.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import com.mehmtcan.brainscroll.ui.pro.LocalPro
import com.mehmtcan.brainscroll.ui.pro.ProProduct
import com.mehmtcan.brainscroll.ui.pro.ProState
import com.mehmtcan.brainscroll.ui.pro.PurchaseResult
import com.mehmtcan.brainscroll.ui.pro.RestoreResult
import com.mehmtcan.brainscroll.ui.streak.StreakInfoSheet
import com.mehmtcan.brainscroll.ui.streak.StreakKind
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The daily streak sheet: the three lines (free and Pro), the freeze badge at the top right (0 and 1), a small phone, large text. */
@OptIn(ExperimentalTestApi::class)
class StreakInfoSheetUiTest {
    private class FakePro(pro: Boolean) : ProState {
        override val available = true
        override val isPro: StateFlow<Boolean> = MutableStateFlow(pro)
        override suspend fun product() = ProProduct("129,99")
        override suspend fun purchase(): PurchaseResult = PurchaseResult.Cancelled
        override suspend fun restore(): RestoreResult = RestoreResult.NothingToRestore
    }

    private fun androidx.compose.ui.test.ComposeUiTest.show(pro: Boolean, freezes: Int, fontScale: Float = 1f) =
        setContent {
            BrainScrollTheme {
                CompositionLocalProvider(
                    LocalPro provides FakePro(pro),
                    androidx.compose.ui.platform.LocalDensity provides Density(2f, fontScale),
                ) {
                    StreakInfoSheet(StreakKind.Daily, current = 7, best = 9, onClose = {}, modifier = Modifier, freezes = freezes)
                }
            }
        }

    private fun androidx.compose.ui.test.ComposeUiTest.badgeText(): String {
        val node = onNodeWithTag("streakFreezes").fetchSemanticsNode()
        return node.config[androidx.compose.ui.semantics.SemanticsProperties.ContentDescription].joinToString()
    }

    @Test
    fun freeSheetShowsTheFifteenDayRuleAndTheDimBadgeAtZero() = runSkikoComposeUiTest(size = Size(780f, 1480f), density = Density(2f)) {
        show(pro = false, freezes = 0)
        mainClock.advanceTimeBy(600)
        onNodeWithTag("streakFreezes").assertIsDisplayed()
        assertTrue(badgeText().endsWith(": 0"), "the badge says no freeze in hand: ${badgeText()}")
        onNode(hasText("15", substring = true)).assertIsDisplayed()
        assertTrue(onAllNodesWithTag("streakFreezesOld").fetchSemanticsNodes().isEmpty())
        snap("920_streak_sheet_free_0")
    }

    @Test
    fun proSheetShowsTheSevenDayRuleAndTheBadgeWithOne() = runSkikoComposeUiTest(size = Size(780f, 1480f), density = Density(2f)) {
        show(pro = true, freezes = 1)
        mainClock.advanceTimeBy(600)
        assertTrue(badgeText().endsWith(": 1"), "the badge counts the freeze: ${badgeText()}")
        onNode(hasText("7", substring = true)).assertIsDisplayed()
        // The Pro offer is for free players only.
        assertEquals(0, onAllNodesWithTag("streakPro").fetchSemanticsNodes().size)
        snap("921_streak_sheet_pro_1")
    }

    @Test
    fun smallPhoneAndLargeTextKeepTheBadgeVisible() = runSkikoComposeUiTest(size = Size(720f, 1200f), density = Density(2f)) {
        show(pro = false, freezes = 1, fontScale = 2f)
        mainClock.advanceTimeBy(600)
        onNodeWithTag("streakFreezes").assertIsDisplayed()
        snap("922_streak_sheet_small_large_text")
    }
}
