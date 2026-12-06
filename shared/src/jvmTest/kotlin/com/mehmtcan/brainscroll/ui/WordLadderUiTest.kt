package com.mehmtcan.brainscroll.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.ui.wordladder.WordLadderLetterKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The word ladder page in the feed, driven through the real screen. The words are random, so the tests read the tiles the way a screen reader does. */
@OptIn(ExperimentalTestApi::class)
class WordLadderUiTest {

    // Only ladders: the first keyboard on the screen has to be the one of the ladder on show.
    private val games = listOf(GameKind.WordLadder)

    private fun ComposeUiTest.openBoard() {
        start(games = games)
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("wordLadderCurrent").fetchSemanticsNodes().isNotEmpty() }
    }

    // The next page may be composed too: the page on show comes first.
    private fun ComposeUiTest.current() = onAllNodesWithTag("wordLadderCurrent").fetchSemanticsNodes().first().children.size

    private fun ComposeUiTest.typed() = onAllNodesWithTag("wordLadderInput").fetchSemanticsNodes().first().config[WordLadderLetterKey]

    private fun ComposeUiTest.oldRows() = onAllNodesWithTag("wordLadderOldRow").fetchSemanticsNodes().size

    private fun ComposeUiTest.pause() {
        mainClock.advanceTimeBy(300)
        waitForIdle()
    }

    private fun ComposeUiTest.write(word: String) {
        word.forEach { key(it) }
        pause()
    }

    /** The word the hint asks for: the word the player stands on with the hinted letter in the hinted place. */
    private fun ComposeUiTest.hintedWord(): String {
        val before = currentWord()
        onAllNodesWithTag("guideButton")[0].performClick()
        waitUntil(timeoutMillis = 60_000) { onAllNodesWithTag("guideBanner").fetchSemanticsNodes().isNotEmpty() }
        mainClock.advanceTimeBy(500)
        val text = onAllNodesWithTag("guideBanner").fetchSemanticsNodes().first().let { node ->
            (node.config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text } ?: "") + " " +
                node.children.joinToString(" ") { it.config.getOrNull(SemanticsProperties.Text)?.joinToString { t -> t.text } ?: "" }
        }
        val match = Regex("""(\d+)\D+[“„«]\s?(\S)\s?[”“»]""").find(text) ?: error("cannot read the hint: $text")
        val place = match.groupValues[1].toInt() - 1
        return before.substring(0, place) + match.groupValues[2] + before.substring(place + 1)
    }

    private fun ComposeUiTest.currentWord(): String =
        onAllNodesWithTag("wordLadderCurrent").fetchSemanticsNodes().first().children.joinToString("") { tile ->
            tile.children.firstOrNull()?.config?.getOrNull(SemanticsProperties.Text)?.joinToString { it.text }
                ?: tile.config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text } ?: "?"
        }

    @Test
    fun thePageShowsTheTargetTheStartWordAnEmptyRowAndTheKeyboard() = runComposeUiTest {
        openBoard()
        snap("450_wordladder_start")
        assertTrue(hasAnyText("Kelime Merdiveni", "Word Ladder"))
        assertEquals(5, onAllNodesWithTag("wordLadderTarget").fetchSemanticsNodes().first().children.size)
        assertEquals(5, current(), "the start word is on show")
        assertEquals("", typed(), "nothing is typed for the player")
        assertTrue(hasAnyText("ENTER", "GİR"), "the keyboard of the word puzzle")
        assertEquals(0, oldRows())
    }

    @Test
    fun theKeysTypeIntoTheRowAndTheBackspaceTakesALetterBack() = runComposeUiTest {
        openBoard()
        write("AB")
        assertEquals("AB", typed())
        onAllNodesWithTag("keyBackspace")[0].performClick()
        pause()
        assertEquals("A", typed())
    }

    @Test
    fun aShortWordAndAWordOfTwoChangesAreRefusedWithAMessage() = runComposeUiTest {
        openBoard()
        write("AB")
        enter()
        pause()
        assertTrue(hasAnyText("Beş harfli bir kelime yaz", "Type a word of five letters"))
        assertEquals("AB", typed(), "what was typed stays")
        val word = currentWord()
        repeat(2) { onAllNodesWithTag("keyBackspace")[0].performClick() }
        // Two letters of the word the player stands on are changed.
        val other = "ABCDEFGHIKLMNOPRSTUVYZ".filter { it != word[0] && it != word[1] }
        write("${other[0]}${other[1]}${word.substring(2)}")
        enter()
        pause()
        assertTrue(hasAnyText("tam bir harf farklı olmalı", "differ from the last one in exactly one letter"))
        assertEquals(0, oldRows())
    }

    @Test
    fun followingTheHintStepByStepReachesTheTargetAndShowsTheResult() = runComposeUiTest {
        openBoard()
        var steps = 0
        while (onAllNodesWithTag("wordLadderResultCard").fetchSemanticsNodes().isEmpty() && steps < 12) {
            val next = hintedWord()
            write(next)
            assertEquals(next, typed())
            enter()
            mainClock.advanceTimeBy(1_000)
            waitForIdle()
            steps++
            if (steps == 1) {
                snap("451_wordladder_step")
                assertEquals(1, oldRows(), "the start word is on the ladder under the target")
                assertTrue(hasAnyText("Adım 1", "Steps 1"))
                assertEquals("", typed(), "the row is empty again")
            }
        }
        assertTrue(onAllNodesWithTag("wordLadderResultCard").fetchSemanticsNodes().isNotEmpty(), "the ladder was finished in $steps steps")
        snap("452_wordladder_won")
    }

    @Test
    fun undoAndRestartTakeTheStepsBack() = runComposeUiTest {
        openBoard()
        val start = currentWord()
        write(hintedWord())
        enter()
        pause()
        assertEquals(1, oldRows())
        onAllNodesWithTag("wordLadderUndo")[0].performClick()
        pause()
        assertEquals(start, currentWord())
        assertEquals(0, oldRows())
        write(hintedWord())
        enter()
        pause()
        onAllNodesWithTag("wordLadderRestart")[0].performClick()
        pause()
        assertEquals(start, currentWord())
    }
}
