package com.mehmtcan.brainscroll.ui

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.ui.dotcount.DotCountKey
import com.mehmtcan.brainscroll.ui.dotcount.DotPhaseKey
import com.mehmtcan.brainscroll.ui.dotcount.DotTypedKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The dot count page in the feed, driven through the real screen. The feed of the tests is at the middle level: the dots stay for a second
 * and a half and start has to be pressed. The pictures are random, so the tests read the real number the way a screen reader would not
 * (a test key on the picture).
 */
@OptIn(ExperimentalTestApi::class)
class DotCountUiTest {

    private val games = listOf(GameKind.DotCount)

    private fun ComposeUiTest.openBoard() {
        start(openFeed = false, games = games)
        openTab("Akış", "Feed")
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("dotArea").fetchSemanticsNodes().isNotEmpty() }
    }

    private fun ComposeUiTest.areaConfig() = onAllNodesWithTag("dotArea").fetchSemanticsNodes().first().config
    private fun ComposeUiTest.phase() = areaConfig()[DotPhaseKey]
    private fun ComposeUiTest.count() = areaConfig()[DotCountKey]
    private fun ComposeUiTest.typed() = onAllNodesWithTag("dotAnswer").fetchSemanticsNodes().first().config[DotTypedKey]

    private fun ComposeUiTest.pause(ms: Long = 100) {
        mainClock.advanceTimeBy(ms)
        waitForIdle()
    }

    private fun ComposeUiTest.pressStart() {
        onAllNodesWithTag("dotStart")[0].performClick()
        pause()
    }

    private fun ComposeUiTest.untilGuess() {
        repeat(30) {
            if (phase() == "Guess") return
            pause(250)
        }
        assertEquals("Guess", phase())
    }

    private fun ComposeUiTest.type(number: Int) {
        for (c in number.toString()) {
            onAllNodesWithTag("dotKey$c")[0].performClick()
            pause()
        }
    }

    private fun ComposeUiTest.ok() = onAllNodesWithTag("dotOk")[0]

    @Test
    fun theDotsWaitForStartAreShownForAMomentAndThenHidden() = runComposeUiTest {
        openBoard()
        pause(5_000)
        snap("440_dotcount_ready")
        assertEquals("Ready", phase(), "nothing is shown on its own")
        assertTrue(onAllNodesWithTag("dotStart").fetchSemanticsNodes().isNotEmpty())
        onAllNodesWithTag("dotRestart")[0].assertIsNotEnabled()
        pressStart()
        assertEquals("Show", phase())
        snap("441_dotcount_show")
        assertTrue(hasAnyText("Noktalara iyi bak", "Look at the dots"))
        pause(1_800)
        assertEquals("Guess", phase(), "after a while the dots go")
        assertTrue(hasAnyText("Kaç nokta vardı?", "How many were there?"))
        snap("442_dotcount_guess")
    }

    @Test
    fun theKeysTypeADeleteTakesTheLastDigitAndOkNeedsANumber() = runComposeUiTest {
        openBoard()
        pressStart()
        untilGuess()
        assertEquals(0, typed())
        ok().assertIsNotEnabled()
        type(4)
        type(7)
        assertEquals(47, typed())
        ok().assertIsEnabled()
        onAllNodesWithTag("dotDelete")[0].performClick()
        pause()
        assertEquals(4, typed())
        type(0)
        type(0)
        assertEquals(400, typed())
        type(5)
        assertEquals(400, typed(), "three digits at most")
        repeat(3) { onAllNodesWithTag("dotDelete")[0].performClick(); pause() }
        assertEquals(0, typed())
        onAllNodesWithTag("dotKey0")[0].performClick()
        pause()
        assertEquals(0, typed(), "a number does not start with zero")
    }

    @Test
    fun anExactGuessGivesAHundredAndNextBringsTheNextPicture() = runComposeUiTest {
        openBoard()
        pressStart()
        untilGuess()
        val real = count()
        type(real)
        ok().performClick()
        pause()
        assertTrue(hasAnyText("Tam isabet", "Exactly right"))
        assertTrue(onAllNodesWithTag("dotNext").fetchSemanticsNodes().isNotEmpty())
        assertEquals(real, count())
        snap("443_dotcount_reveal")
        onAllNodesWithTag("dotNext")[0].performClick()
        pause()
        assertEquals("Show", phase(), "the next picture is shown")
        assertTrue(hasAnyText("Resim 2 / 5", "Picture 2 of 5"))
        assertEquals(0, typed(), "the display is empty again")
    }

    @Test
    fun aGuessThatIsOffGivesFewerPoints() = runComposeUiTest {
        openBoard()
        pressStart()
        untilGuess()
        val real = count()
        // 20 percent too many is half of the forgiven 40 percent: 50 points, whatever the number.
        val guess = real + Math.round(real * 0.2).toInt()
        type(guess)
        ok().performClick()
        pause()
        assertFalse(hasAnyText("Tam isabet", "Exactly right"))
        assertTrue(onAllNodesWithTag("dotNext").fetchSemanticsNodes().isNotEmpty())
        snap("444_dotcount_off")
    }

    @Test
    fun fiveGuessesEndTheRunWithTheResultCard() = runComposeUiTest {
        openBoard()
        pressStart()
        repeat(5) { round ->
            untilGuess()
            type(count())
            ok().performClick()
            pause()
            if (round < 4) {
                onAllNodesWithTag("dotNext")[0].performClick()
                pause()
            }
        }
        pause(1_500)
        assertTrue(onAllNodesWithTag("dotResultCard").fetchSemanticsNodes().isNotEmpty())
        assertTrue(hasAnyText("500 üzerinden 500 puan", "500 points out of 500"))
        snap("445_dotcount_result")
    }

    @Test
    fun startingOverGoesBackToTheStartButton() = runComposeUiTest {
        openBoard()
        pressStart()
        untilGuess()
        onAllNodesWithTag("dotRestart")[0].assertIsEnabled()
        onAllNodesWithTag("dotRestart")[0].performClick()
        pause()
        assertEquals("Ready", phase())
        assertFalse(onAllNodesWithTag("dotStart").fetchSemanticsNodes().isEmpty())
    }
}
