package com.mehmtcan.brainscroll.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.swipeUp
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.ui.whichcountry.WhichAnswerKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** The which country page in the feed, driven through the real screen. The country shown is read from the shape's test key. */
@OptIn(ExperimentalTestApi::class)
class WhichCountryUiTest {

    private fun androidx.compose.ui.test.ComposeUiTest.openPage(games: List<GameKind> = listOf(GameKind.WhichCountry)) {
        start(openFeed = false, games = games)
        openTab("Akış", "Feed")
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("whichShape").fetchSemanticsNodes().isNotEmpty() }
    }

    private fun androidx.compose.ui.test.ComposeUiTest.pause(ms: Long = 100) {
        mainClock.advanceTimeBy(ms)
        waitForIdle()
    }

    /** The node of a tag that is on the screen (the next page is ready too but not laid out: its nodes have no size). */
    private fun androidx.compose.ui.test.ComposeUiTest.shown(tag: String) =
        onAllNodesWithTag(tag)[onAllNodesWithTag(tag).fetchSemanticsNodes().indexOfFirst { it.boundsInRoot.height > 0f }]

    private fun androidx.compose.ui.test.ComposeUiTest.answer(): String = onAllNodesWithTag("whichShape").fetchSemanticsNodes().first { it.boundsInRoot.height > 0f }.config[WhichAnswerKey]

    private fun androidx.compose.ui.test.ComposeUiTest.tapOption(id: String) {
        // The button on the screen, not one of the same name on the page that is ready but not laid out yet.
        val index = onAllNodesWithTag("whichOption_$id").fetchSemanticsNodes().indexOfFirst { it.boundsInRoot.height > 0f }
        onAllNodesWithTag("whichOption_$id")[index].performClick()
        pause(100)
    }

    /** The four names of the question on the screen (the feed has the next page ready too, but not laid out: its buttons have no size). */
    private fun androidx.compose.ui.test.ComposeUiTest.optionIds(): List<String> =
        com.mehmtcan.brainscroll.game.findcountry.TestWorldMap.countries.map { it.id }.filter { id ->
            onAllNodesWithTag("whichOption_$id").fetchSemanticsNodes().any { it.boundsInRoot.height > 0f }
        }

    @Test
    fun theShapeAndFourNamesAreShownAndThereIsNothingToRestartYet() = runComposeUiTest {
        openPage()
        pause(1_000)
        snap("480_whichcountry_start")
        assertEquals(4, optionIds().size)
        assertTrue(answer() in optionIds())
        shown("whichRestart").assertIsNotEnabled()
        assertTrue(hasAnyText("Bu ülkenin adını seç", "Pick the name of this country"))
    }

    @Test
    fun aRightNameIsPraisedAWrongOneNamesTheRightCountryAndNextBringsAnotherCountry() = runComposeUiTest {
        openPage()
        val first = answer()
        tapOption(first)
        pause(1_000)
        snap("481_whichcountry_right")
        assertTrue(hasAnyText("Doğru! 100 puan", "Right! 100 points"))
        shown("whichNext").performClick()
        pause()
        shown("whichRestart").assertIsEnabled()
        assertNotEquals(first, answer(), "the next question is another country")
        val wrong = optionIds().first { it != answer() }
        tapOption(wrong)
        pause(1_000)
        snap("482_whichcountry_wrong")
        assertTrue(hasAnyText("Yanlış, doğrusu", "Wrong: it is"))
    }

    @Test
    fun theCapitalGameAsksTheCapitalAndShowsCapitalNames() = runComposeUiTest {
        openPage(listOf(GameKind.FindCapital))
        pause(1_000)
        snap("484_findcapital_start")
        val ids = optionIds()
        assertEquals(4, ids.size)
        assertTrue(answer() in ids)
        assertTrue(hasAnyText("Bu ülkenin başkentini seç", "Pick the capital of this country"))
        val map = com.mehmtcan.brainscroll.game.findcountry.TestWorldMap
        val capital = map[answer()]!!.let { listOf(it.capital(com.mehmtcan.brainscroll.game.wordle.Language.TR), it.capital(com.mehmtcan.brainscroll.game.wordle.Language.EN)) }
        assertTrue(hasAnyText(*capital.filterNotNull().toTypedArray()), "the right capital is among the choices: $capital")
        tapOption(answer())
        pause(1_000)
        snap("485_findcapital_right")
        assertTrue(hasAnyText("Doğru! 100 puan", "Right! 100 points"))
    }

    @Test
    fun fiveAnswersEndTheRunWithAResultCard() = runComposeUiTest {
        openPage()
        repeat(5) { round ->
            tapOption(answer())
            pause(1_200)
            if (round < 4) {
                shown("whichNext").performClick()
                pause()
            }
        }
        pause(2_000)
        snap("483_whichcountry_result")
        assertTrue(onAllNodesWithTag("whichResultCard").fetchSemanticsNodes().isNotEmpty())
        assertTrue(hasAnyText("Seri tamam!", "Run complete!"))
        assertTrue(hasAnyText("500"))
    }

    @Test
    fun aSwipeOnTheShapeStillGoesToTheNextPage() = runComposeUiTest {
        openPage(listOf(GameKind.WhichCountry, GameKind.WhichCountry))
        val before = answer()
        shown("whichShape").performTouchInput { swipeUp() }
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        val after = answer()
        assertNotEquals(before, after, "the page moved on to another country")
    }

    @Test
    fun theTwoNamesOfARowAreAsTallAsEachOther() = runComposeUiTest {
        openPage()
        val ids = optionIds()
        val heights = ids.map { id -> onAllNodesWithTag("whichOption_$id").fetchSemanticsNodes().first { it.boundsInRoot.height > 0f }.boundsInRoot.height }
        assertEquals(heights[0], heights[1], "first row: $heights")
        assertEquals(heights[2], heights[3], "second row: $heights")
    }
}
