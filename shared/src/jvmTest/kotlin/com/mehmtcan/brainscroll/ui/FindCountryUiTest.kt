package com.mehmtcan.brainscroll.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.swipeUp
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.ui.findcountry.FindAnswerKey
import com.mehmtcan.brainscroll.ui.findcountry.FindTargetPointKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** The find the country page in the feed, driven through the real screen. The country asked and a point inside it are read from the map's test keys. */
@OptIn(ExperimentalTestApi::class)
class FindCountryUiTest {

    private fun androidx.compose.ui.test.ComposeUiTest.openMap(games: List<GameKind> = listOf(GameKind.FindCountry)) {
        start(openFeed = false, games = games)
        openTab("Akış", "Feed")
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("findMap").fetchSemanticsNodes().isNotEmpty() }
    }

    private fun androidx.compose.ui.test.ComposeUiTest.pause(ms: Long = 100) {
        mainClock.advanceTimeBy(ms)
        waitForIdle()
    }

    private fun androidx.compose.ui.test.ComposeUiTest.answer(): String = onAllNodesWithTag("findMap").fetchSemanticsNodes().first().config[FindAnswerKey]

    private fun androidx.compose.ui.test.ComposeUiTest.targetPoint(): Offset {
        val (x, y) = onAllNodesWithTag("findMap").fetchSemanticsNodes().first().config[FindTargetPointKey].split(',').map { it.toFloat() }
        return Offset(x, y)
    }

    private fun androidx.compose.ui.test.ComposeUiTest.tapRight() {
        val point = targetPoint()
        onAllNodesWithTag("findMap")[0].performTouchInput { click(point) }
        pause(100)
    }

    private fun androidx.compose.ui.test.ComposeUiTest.tapSea() {
        onAllNodesWithTag("findMap")[0].performTouchInput { click(Offset(centerX, 14f)) }
        pause(100)
    }

    @Test
    fun theNameAndTheMapAreShownAndThereIsNothingToRestartYet() = runComposeUiTest {
        openMap()
        pause(1_000)
        snap("470_findcountry_start")
        assertTrue(onAllNodesWithTag("findName").fetchSemanticsNodes().isNotEmpty())
        onAllNodesWithTag("findRestart")[0].assertIsNotEnabled()
        assertTrue(hasAnyText("Haritada ülkeye dokun", "Tap the country on the map"))
    }

    @Test
    fun aRightTapIsPraisedAWrongOneNamesWhatWasTappedAndNextBringsAnotherCountry() = runComposeUITestFlow()

    private fun runComposeUITestFlow() = runComposeUiTest {
        openMap()
        val first = answer()
        tapRight()
        pause(1_000)
        snap("471_findcountry_right")
        assertTrue(hasAnyText("Doğru! 100 puan", "Right! 100 points"))
        assertTrue(onAllNodesWithTag("findNext").fetchSemanticsNodes().isNotEmpty())
        onAllNodesWithTag("findNext")[0].performClick()
        pause()
        onAllNodesWithTag("findRestart")[0].assertIsEnabled()
        assertNotEquals(first, answer(), "the next question is another country")
        tapSea()
        pause(1_000)
        snap("472_findcountry_wrong")
        // The corner of a close map may be land or sea: either way the answer is wrong and says what was tapped.
        assertTrue(hasAnyText("Yanlış, burası", "Wrong: that is"))
    }

    @Test
    fun fiveAnswersEndTheRunWithAResultCard() = runComposeUiTest {
        openMap()
        repeat(5) { round ->
            tapRight()
            pause(1_200)
            if (round < 4) {
                onAllNodesWithTag("findNext")[0].performClick()
                pause()
            }
        }
        pause(2_000)
        snap("473_findcountry_result")
        assertTrue(onAllNodesWithTag("findResultCard").fetchSemanticsNodes().isNotEmpty())
        assertTrue(hasAnyText("Seri tamam!", "Run complete!"))
        assertTrue(hasAnyText("500"))
    }

    @Test
    fun aSwipeOnTheMapStillGoesToTheNextPage() = runComposeUiTest {
        openMap(listOf(GameKind.FindCountry, GameKind.FindCountry))
        val before = onAllNodesWithTag("findMap")[0].fetchSemanticsNode().boundsInRoot.top
        onAllNodesWithTag("findMap")[0].performTouchInput { swipeUp() }
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        val after = onAllNodesWithTag("findMap").fetchSemanticsNodes().firstOrNull()?.boundsInRoot?.top
        assertNotEquals(before, after, "the page moved on")
        assertEquals(true, true)
    }
}
