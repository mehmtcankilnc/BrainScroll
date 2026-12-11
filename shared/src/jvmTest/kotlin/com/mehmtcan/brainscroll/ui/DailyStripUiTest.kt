package com.mehmtcan.brainscroll.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertTrue

/** The strip under the bar of the feed: today's puzzle one tap away. */
@OptIn(ExperimentalTestApi::class)
class DailyStripUiTest {

    @Test
    fun theFeedShowsTodaysPuzzleUnderTheBarAndTheStripOpensIt() = runComposeUiTest {
        start()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("dailyStrip").fetchSemanticsNodes().isNotEmpty() }
        onNodeWithTag("dailyStrip").assertIsDisplayed()
        // The name of the game is still in the bar, above the strip.
        onNodeWithTag("feedTitle").assertIsDisplayed()

        onNodeWithTag("dailyStrip").performClick()
        waitForIdle()
        // The daily puzzle is a page over the feed: the strip is not on the screen any more.
        assertTrue(onAllNodesWithTag("dailyStrip").fetchSemanticsNodes().isEmpty(), "the daily page did not open")
    }
}
