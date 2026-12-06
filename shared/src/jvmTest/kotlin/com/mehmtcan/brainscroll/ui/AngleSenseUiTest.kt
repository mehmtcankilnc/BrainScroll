package com.mehmtcan.brainscroll.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.ui.anglesense.AngleGuessKey
import com.mehmtcan.brainscroll.ui.anglesense.AnglePhaseKey
import com.mehmtcan.brainscroll.ui.anglesense.AngleTargetKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The angle sense page in the feed, driven through the real screen. The feed of the tests is at the middle level: the target is hidden
 * after two seconds and start has to be pressed. The angles are random, so the tests read the one being asked the way a screen reader
 * would (the level without a start button is covered by the unit tests).
 */
@OptIn(ExperimentalTestApi::class)
class AngleSenseUiTest {

    private val games = listOf(GameKind.AngleSense)

    private fun ComposeUiTest.openBoard() {
        // No game here has a keyboard: the feed is opened by hand.
        start(openFeed = false, games = games)
        openTab("Akış", "Feed")
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("angleTargetArea").fetchSemanticsNodes().isNotEmpty() }
    }

    private fun ComposeUiTest.targetConfig() = onAllNodesWithTag("angleTargetArea").fetchSemanticsNodes().first().config
    private fun ComposeUiTest.phase() = targetConfig()[AnglePhaseKey]
    private fun ComposeUiTest.target() = targetConfig()[AngleTargetKey]
    private fun ComposeUiTest.guess() = onAllNodesWithTag("angleAnswerArea").fetchSemanticsNodes().first().config[AngleGuessKey]

    private fun ComposeUiTest.pause(ms: Long = 100) {
        mainClock.advanceTimeBy(ms)
        waitForIdle()
    }

    private fun ComposeUiTest.pressStart() {
        onAllNodesWithTag("angleStart")[0].performClick()
        pause()
    }

    /** Lets the clock run until the target is gone and the page waits for the guess. */
    private fun ComposeUiTest.untilGuess() {
        repeat(30) {
            if (phase() == "Guess") return
            pause(250)
        }
        assertEquals("Guess", phase())
    }

    private fun ComposeUiTest.setGuess(degrees: Int) {
        onAllNodesWithTag("angleAnswerArea")[0].performSemanticsAction(SemanticsActions.SetProgress) { it(degrees.toFloat()) }
        pause()
    }

    private fun ComposeUiTest.ok() = onAllNodesWithTag("angleOk")[0]

    @Test
    fun theTargetWaitsForStartIsShownForAMomentAndThenHidden() = runComposeUiTest {
        openBoard()
        pause(5_000)
        snap("430_anglesense_ready")
        assertEquals("Ready", phase(), "nothing is shown on its own, however long the page is on show")
        assertTrue(onAllNodesWithTag("angleStart").fetchSemanticsNodes().isNotEmpty(), "the start button is over the target")
        ok().assertIsNotEnabled()
        onAllNodesWithTag("angleRestart")[0].assertIsNotEnabled()

        pressStart()
        assertEquals("Show", phase())
        snap("431_anglesense_show")
        assertTrue(hasAnyText("Açıya iyi bak", "Look at the angle"))
        pause(2_300)
        assertEquals("Guess", phase(), "after two seconds the target goes")
        val description = onAllNodesWithTag("angleTargetArea").fetchSemanticsNodes().first().config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription)?.joinToString() ?: ""
        assertTrue(description.contains("gizli") || description.contains("hidden"), "the target is hidden: $description")
        assertTrue(hasAnyText("Kolu aynı açıya", "Turn the arm"))
        snap("432_anglesense_guess")
    }

    @Test
    fun theOneDegreeButtonsMoveTheArmAndOkNeedsAMove() = runComposeUiTest {
        openBoard()
        pressStart()
        untilGuess()
        assertEquals(0, guess())
        ok().assertIsNotEnabled()
        onAllNodesWithTag("angleMore")[0].performClick()
        pause()
        onAllNodesWithTag("angleMore")[0].performClick()
        pause()
        assertEquals(2, guess())
        ok().assertIsEnabled()
        onAllNodesWithTag("angleLess")[0].performClick()
        pause()
        assertEquals(1, guess())
        repeat(3) { onAllNodesWithTag("angleLess")[0].performClick(); pause() }
        assertEquals(0, guess(), "the arm stops on the fixed line")
        setGuess(300)
        assertEquals(180, guess(), "and at the straight line")
    }

    @Test
    fun theGuessIsNotWrittenWhileItIsSetAndHoldingAButtonGoesInFives() = runComposeUiTest {
        openBoard()
        pressStart()
        untilGuess()
        onAllNodes(hasText("°", substring = true) and hasAnyAncestor(hasTestTag("angleAnswer")), useUnmergedTree = true)
            .assertCountEquals(0)
        onAllNodesWithTag("angleMore")[0].performTouchInput { down(center) }
        pause(1_000)
        onAllNodesWithTag("angleMore")[0].performTouchInput { up() }
        pause()
        val held = guess()
        assertTrue(held >= 10 && held % 5 == 0, "holding adds five at a time, was $held")
        pause(500)
        assertEquals(held, guess(), "letting go stops it")
        setGuess(held)
        onAllNodesWithTag("angleLess")[0].performTouchInput { down(center); up() }
        pause()
        assertEquals(held - 1, guess(), "a short press is one degree")
    }

    @Test
    fun anExactGuessGivesAHundredAndNextBringsTheNextAngle() = runComposeUiTest {
        openBoard()
        pressStart()
        untilGuess()
        val asked = target()
        setGuess(asked)
        ok().performClick()
        pause()
        assertTrue(hasAnyText("Tam isabet", "Exactly right"), "a guess on the angle says so")
        assertTrue(hasAnyText("Açı 2 / 5 · 100 puan", "Angle 2 of 5 · 100 points", "Açı 1 / 5 · 100 puan", "Angle 1 of 5 · 100 points"))
        assertTrue(onAllNodesWithTag("angleNext").fetchSemanticsNodes().isNotEmpty())
        assertEquals(asked, guess(), "the guess stays on show until next")
        snap("433_anglesense_reveal")
        onAllNodesWithTag("angleNext")[0].performClick()
        pause()
        assertEquals("Show", phase(), "the next target is shown")
        assertTrue(hasAnyText("Açı 2 / 5", "Angle 2 of 5"))
        assertEquals(0, guess(), "the arm is back on the fixed line")
    }

    @Test
    fun aGuessThatIsOffGivesFewerPoints() = runComposeUiTest {
        openBoard()
        pressStart()
        untilGuess()
        val asked = target()
        setGuess(if (asked >= 100) asked - 15 else asked + 15)
        ok().performClick()
        pause()
        assertTrue(hasAnyText("15° fark · 50 puan", "15° off · 50 points"), "fifteen degrees off is half the points")
    }

    @Test
    fun fiveGuessesEndTheRunWithTheResultCard() = runComposeUiTest {
        openBoard()
        pressStart()
        repeat(5) { round ->
            untilGuess()
            setGuess(target())
            ok().performClick()
            pause()
            if (round < 4) {
                onAllNodesWithTag("angleNext")[0].performClick()
                pause()
            }
        }
        pause(1_500)
        assertTrue(onAllNodesWithTag("angleResultCard").fetchSemanticsNodes().isNotEmpty(), "the result card takes the place of the buttons")
        assertTrue(hasAnyText("500 üzerinden 500 puan", "500 points out of 500"))
        snap("434_anglesense_result")
    }

    @Test
    fun startingOverGoesBackToTheStartButton() = runComposeUiTest {
        openBoard()
        pressStart()
        untilGuess()
        val restart = onAllNodesWithTag("angleRestart")[0]
        restart.assertIsEnabled()
        restart.performClick()
        pause()
        assertEquals("Ready", phase())
        assertFalse(onAllNodesWithTag("angleStart").fetchSemanticsNodes().isEmpty())
    }
}
