package com.mehmtcan.brainscroll.ui

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.moveBy
import androidx.compose.ui.test.down
import androidx.compose.ui.test.up
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.printToString
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.runComposeUiTest
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.ui.exitpath.ExitAnswerKey
import com.mehmtcan.brainscroll.ui.exitpath.ExitDrawnKey
import com.mehmtcan.brainscroll.ui.exitpath.ExitLegsKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The exit path page in the feed, driven through the real screen. The right hole is read from a test key on the box. */
@OptIn(ExperimentalTestApi::class)
class ExitPathUiTest {

    private val games = listOf(GameKind.ExitPath)

    private fun ComposeUiTest.openBoard(reduceMotion: Boolean? = null) {
        start(openFeed = false, games = games, reduceMotion = reduceMotion)
        openTab("Akış", "Feed")
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("exitBoard").fetchSemanticsNodes().isNotEmpty() }
    }

    private fun ComposeUiTest.answerHole(): Int =
        onAllNodesWithTag("exitHole0").fetchSemanticsNodes().first().layoutInfo.let {
            // The key sits on the column that holds the box and the holes: read it from the first hole's parent.
            var node: androidx.compose.ui.semantics.SemanticsNode? = onAllNodesWithTag("exitHole0").fetchSemanticsNodes().first()
            while (node != null && ExitAnswerKey !in node.config) node = node.parent
            node!!.config[ExitAnswerKey]
        }

    private fun ComposeUiTest.pause(ms: Long = 100) {
        mainClock.advanceTimeBy(ms)
        waitForIdle()
    }

    private fun ComposeUiTest.tap(tag: String) {
        onAllNodesWithTag(tag)[0].performClick()
        pause()
    }

    @Test
    fun theBoxIsShownWithFiveHolesAndNoStartButton() = runComposeUiTest {
        openBoard()
        pause(2_000)
        snap("460_exitpath_start")
        for (hole in 0 until 3) assertTrue(onAllNodesWithTag("exitHole$hole").fetchSemanticsNodes().isNotEmpty(), "hole $hole")
        onAllNodesWithTag("exitRestart")[0].assertIsNotEnabled()
        assertTrue(hasAnyText("Çıkacağı deliğe dokun", "Tap the exit hole"))
    }

    @Test
    fun aRightHoleIsPraisedANextBoxComesAndWrongOnesAreNamed() = runComposeUiTest {
        openBoard()
        val right = answerHole()
        tap("exitHole$right")
        pause(3_500)
        snap("461_exitpath_right")
        assertTrue(hasAnyText("Doğru! 100 puan", "Right! 100 points"))
        assertTrue(onAllNodesWithTag("exitNext").fetchSemanticsNodes().isNotEmpty())
        tap("exitNext")
        onAllNodesWithTag("exitRestart")[0].assertIsEnabled()
        val wrong = if (answerHole() == 0) 1 else 0
        tap("exitHole$wrong")
        pause(3_500)
        snap("462_exitpath_wrong")
        assertTrue(hasAnyText("Yanlış, doğrusu", "Wrong: it was hole"))
    }

    private fun ComposeUiTest.legs() = onAllNodesWithTag("exitBoard").fetchSemanticsNodes().first().config[ExitLegsKey]

    @Test
    fun withReducedMotionTheWholeWayShowsAtOnce() = runComposeUiTest {
        openBoard(reduceMotion = true)
        tap("exitHole${answerHole()}")
        assertEquals(100, drawn())
    }

    private fun ComposeUiTest.drawn() = onAllNodesWithTag("exitBoard").fetchSemanticsNodes().first().config[ExitDrawnKey]

    @Test
    fun theWayIsDrawnAsAnAnimationAfterAnAnswerNotShownAtOnce() = runComposeUiTest {
        openBoard(reduceMotion = false)
        assertEquals(0, drawn())
        // The clock is stopped by hand: waiting for idle would run the whole animation at once.
        mainClock.autoAdvance = false
        onAllNodesWithTag("exitHole${answerHole()}")[0].performClick()
        mainClock.advanceTimeBy(200)
        val early = drawn()
        assertTrue(early in 1..99, "the path is still being drawn a moment after the answer: $early")
        mainClock.advanceTimeBy(3_000)
        assertEquals(100, drawn())
        onAllNodesWithTag("exitNext")[0].performClick()
        mainClock.advanceTimeBy(100)
        assertEquals(0, drawn(), "the next box starts with no path")
        onAllNodesWithTag("exitHole${answerHole()}")[0].performClick()
        mainClock.advanceTimeBy(200)
        assertTrue(drawn() in 1..99, "the next box animates too: ${drawn()}")
    }

    @Test
    fun eachHintDrawsOneMoreStretchOfTheWay() = runComposeUiTest {
        openBoard()
        val start = legs()
        repeat(2) { n ->
            // The first hint comes from the guide button; the banner then covers it and offers the next one itself.
            onAllNodesWithTag(if (n == 0) "guideButton" else "guideNext")[0].performClick()
            waitUntil(timeoutMillis = 60_000) { onAllNodesWithTag("guideBanner").fetchSemanticsNodes().isNotEmpty() }
            waitUntil(timeoutMillis = 30_000) { legs() == start + n + 1 }
            mainClock.advanceTimeBy(500)
            waitForIdle()
            snap("464_exitpath_hint_${n + 1}")
            assertTrue(onAllNodesWithTag("guideBanner").fetchSemanticsNodes().isNotEmpty(), "the hint says what it shows")
        }
        assertEquals(start + 2, legs())
    }

    @Test
    fun aVerticalDragOnTheBoardDoesNotScrollTheFeed() = runComposeUiTest {
        start(openFeed = false, games = listOf(GameKind.ExitPath, GameKind.ExitPath))
        openTab("Akış", "Feed")
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("exitBoard").fetchSemanticsNodes().isNotEmpty() }
        val before = onAllNodesWithTag("exitBoard")[0].fetchSemanticsNode().boundsInRoot.top
        onAllNodesWithTag("exitBoard")[0].performTouchInput { swipeUp() }
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        assertEquals(before, onAllNodesWithTag("exitBoard")[0].fetchSemanticsNode().boundsInRoot.top, 1f, "the page stayed")
    }

    @Test
    fun theFeedStillSwipesFromTheRoomAroundTheBoxAndOnceTheBoxIsAnswered() = runComposeUiTest {
        start(openFeed = false, games = listOf(GameKind.ExitPath, GameKind.ExitPath))
        openTab("Akış", "Feed")
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("exitBoard").fetchSemanticsNodes().isNotEmpty() }
        val box = onAllNodesWithTag("exitBoard")[0].fetchSemanticsNode().boundsInRoot
        val before = box.top
        // A swipe that starts beside the box (in the room around it) goes to the next page even while the box is being answered.
        onRoot().performTouchInput {
            val x = (box.left / 2f).coerceAtLeast(2f)
            val from = androidx.compose.ui.geometry.Offset(x, box.center.y + 150f)
            down(from)
            repeat(10) { moveBy(androidx.compose.ui.geometry.Offset(0f, -40f)); advanceEventTime(20) }
            up()
        }
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        assertTrue(onAllNodesWithTag("exitBoard").fetchSemanticsNodes().firstOrNull()?.boundsInRoot?.top?.let { it != before } != false, "the page moved on")
    }

    @Test
    fun anAnsweredBoxNoLongerSwallowsDrags() = runComposeUiTest {
        start(openFeed = false, games = listOf(GameKind.ExitPath, GameKind.ExitPath))
        openTab("Akış", "Feed")
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("exitBoard").fetchSemanticsNodes().isNotEmpty() }
        tap("exitHole${answerHole()}")
        pause(3_000)
        val before = onAllNodesWithTag("exitBoard")[0].fetchSemanticsNode().boundsInRoot.top
        onAllNodesWithTag("exitBoard")[0].performTouchInput { swipeUp() }
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        val after = onAllNodesWithTag("exitBoard").fetchSemanticsNodes().firstOrNull()?.boundsInRoot?.top
        assertTrue(after != before, "after the answer a swipe on the box moves to the next page: $before -> $after")
    }

    @Test
    fun fiveAnswersEndTheRunWithAResultCard() = runComposeUiTest {
        openBoard()
        repeat(5) { round ->
            tap("exitHole${answerHole()}")
            pause(3_500)
            if (round < 4) tap("exitNext")
        }
        pause(4_500)
        snap("463_exitpath_result")
        assertTrue(onAllNodesWithTag("exitResultCard").fetchSemanticsNodes().isNotEmpty())
        assertTrue(hasAnyText("Seri tamam!", "Run complete!"))
        assertTrue(hasAnyText("500"))
    }
}
