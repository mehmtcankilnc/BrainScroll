package com.mehmtcan.brainscroll.ui

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.ui.fillratio.FillGuessKey
import com.mehmtcan.brainscroll.ui.fillratio.FillTargetKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The fill ratio page in the feed, driven through the real screen. The real percent is read from a test key on the picture. */
@OptIn(ExperimentalTestApi::class)
class FillRatioUiTest {

    private val games = listOf(GameKind.FillRatio)

    private fun ComposeUiTest.openBoard() {
        start(openFeed = false, games = games)
        openTab("Akış", "Feed")
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("fillPicture").fetchSemanticsNodes().isNotEmpty() }
    }

    private fun ComposeUiTest.real() = onAllNodesWithTag("fillPicture").fetchSemanticsNodes().first().config[FillTargetKey]
    private fun ComposeUiTest.guess() = onAllNodesWithTag("fillSlider").fetchSemanticsNodes().first().config[FillGuessKey]

    private fun ComposeUiTest.pause(ms: Long = 100) {
        mainClock.advanceTimeBy(ms)
        waitForIdle()
    }

    private fun ComposeUiTest.tap(tag: String) {
        onAllNodesWithTag(tag)[0].performClick()
        pause()
    }

    @Test
    fun thePictureStaysTheGuessStartsAtZeroAndOkNeedsAMove() = runComposeUiTest {
        openBoard()
        pause(3_000)
        snap("450_fillratio_start")
        // It starts at 0, a value no picture has, so the start gives nothing away.
        assertEquals(0, guess())
        assertTrue(onAllNodesWithTag("fillStart").fetchSemanticsNodes().isEmpty(), "there is no start button: the picture stays")
        onAllNodesWithTag("fillOk")[0].assertIsNotEnabled()
        onAllNodesWithTag("fillRestart")[0].assertIsNotEnabled()
        assertTrue(hasAnyText("Ne kadarı dolu? Kaydırıcıyı ayarla, sonra Tamam düğmesine bas", "How full is it? Set the slider, then press OK"))
        tap("fillMore")
        assertEquals(1, guess())
        onAllNodesWithTag("fillOk")[0].assertIsEnabled()
        tap("fillMore")
        tap("fillLess")
        assertEquals(1, guess())
        onAllNodesWithTag("fillRestart")[0].assertIsNotEnabled()
    }

    @Test
    fun aGuessIsScoredShownAndNextBringsAnotherPicture() = runComposeUiTest {
        openBoard()
        val first = real()
        repeat(7) { tap("fillMore") }
        val set = guess()
        tap("fillOk")
        snap("451_fillratio_revealed")
        assertTrue(onAllNodesWithTag("fillNext").fetchSemanticsNodes().isNotEmpty())
        val error = kotlin.math.abs(set - first)
        assertTrue(hasAnyText("$error% fark", "Off by $error%") || error == 0, "the message says how far off: $error")
        tap("fillNext")
        assertEquals(0, guess(), "the next picture starts at zero again")
        assertTrue(real() != first, "another picture")
        onAllNodesWithTag("fillRestart")[0].assertIsEnabled()
    }

    @Test
    fun fiveGuessesEndTheRunWithAResultCard() = runComposeUiTest {
        openBoard()
        repeat(5) { round ->
            tap("fillMore")
            tap("fillOk")
            if (round < 4) tap("fillNext")
        }
        pause(2_500)
        snap("452_fillratio_result")
        assertTrue(onAllNodesWithTag("fillResultCard").fetchSemanticsNodes().isNotEmpty())
        assertTrue(hasAnyText("Seri tamam!", "Run complete!"))
    }
}
