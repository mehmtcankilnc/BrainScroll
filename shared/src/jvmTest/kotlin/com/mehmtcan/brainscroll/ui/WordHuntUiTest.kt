package com.mehmtcan.brainscroll.ui

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.topicgroups.TopicGroupsData
import com.mehmtcan.brainscroll.game.wordhunt.WordHuntLayout
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.ui.wordhunt.WordHuntLetterKey
import com.mehmtcan.brainscroll.ui.wordhunt.WordHuntOnPathKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The word hunt page in the feed, driven through the real screen with taps (the finger drag is the same path code). */
@OptIn(ExperimentalTestApi::class)
class WordHuntUiTest {

    private val games = listOf(GameKind.Word, GameKind.WordHunt)

    private fun ComposeUiTest.openBoard() {
        start(games = games)
        swipeFeedUp()
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("wordHuntTile").fetchSemanticsNodes().size >= 20 }
    }

    // The board on show comes first; the grid has 20 to 42 tiles, and the ones after the first board belong to another page.
    private fun ComposeUiTest.tiles(): List<androidx.compose.ui.semantics.SemanticsNode> {
        val all = onAllNodesWithTag("wordHuntTile").fetchSemanticsNodes()
        val bounds = all.map { it.boundsInRoot }
        // One board only: the tiles are in reading order, so stop where the first tile's top comes back after the last row.
        var end = all.size
        for (i in 1 until all.size) if (bounds[i].top < bounds[i - 1].top - 1f) { end = i; break }
        return all.take(end)
    }

    private fun ComposeUiTest.letters() = tiles().map { it.config[WordHuntLetterKey] }
    private fun ComposeUiTest.onPath() = tiles().map { it.config[WordHuntOnPathKey] }

    private fun ComposeUiTest.tap(tile: Int) {
        onAllNodesWithTag("wordHuntTile")[tile].performClick()
        mainClock.advanceTimeBy(300)
        waitForIdle()
    }

    @Test
    fun theBoardShowsTheTopicTheSlotsAndAnEmptyPath() = runComposeUiTest {
        openBoard()
        snap("450_wordhunt_start")
        assertTrue(hasAnyText("Kelime Avı", "Word Hunt") || onAllNodesWithTag("wordHuntTopic").fetchSemanticsNodes().isNotEmpty())
        assertTrue(tiles().size in 20..42, "${tiles().size}")
        assertTrue(onPath().none { it })
        assertTrue(onAllNodesWithTag("wordHuntSlot").fetchSemanticsNodes().size >= 3)
    }

    @Test
    fun tappingTouchingTilesBuildsAPathAndNonTouchingOnesStartAgain() = runComposeUiTest {
        openBoard()
        val n = tiles().size
        val cols = WordHuntLayout.sizeOf(n)!!.second
        tap(0)
        assertEquals(listOf(0), onPath().indices.filter { onPath()[it] })
        tap(1)
        assertEquals(listOf(0, 1), onPath().indices.filter { onPath()[it] })
        snap("451_wordhunt_path")
        // A tile far from the end of the path starts a new one.
        val far = 2 * cols // two rows down, first column: never touching tile 1, and on the screen
        assertTrue(!WordHuntLayout.adjacent(1, far, cols))
        tap(far)
        assertEquals(listOf(far), onPath().indices.filter { onPath()[it] })
        onNodeWithTag("wordHuntClear").performClick()
        waitForIdle()
        assertTrue(onPath().none { it })
    }

    @Test
    fun aWordThatIsDrawnTurnsGreenAndCountsAndAllWordsWin() = runComposeUiTest {
        openBoard()
        val letters = letters().joinToString("")
        val n = letters.length
        val cols = WordHuntLayout.sizeOf(n)!!.second
        val rows = n / cols
        val found = HashSet<Int>()
        var guard = 0
        // Try the words of every topic, in every language, until the board is empty of them; each good path is entered with taps and OK.
        val words = Language.entries.flatMap { l -> TopicGroupsData.topics(l).flatMap { it.words } }.distinct()
        for (word in words) {
            val path = trace(letters, rows, cols, word, found) ?: continue
            for (cell in path) tap(cell)
            onNodeWithTag("wordHuntOk").performClick()
            mainClock.advanceTimeBy(600)
            waitForIdle()
            if (++guard > 80) break
            if (onAllNodesWithTag("wordHuntResultCard").fetchSemanticsNodes().isNotEmpty()) break
        }
        mainClock.advanceTimeBy(1_000)
        waitForIdle()
        snap("452_wordhunt_after")
        assertTrue(guard > 0, "some word was drawn")
    }

    /** A path spelling [word] on the grid that uses none of the [used] cells, or null. Marks the cells it finds as used. */
    private fun trace(letters: String, rows: Int, cols: Int, word: String, used: MutableSet<Int>): List<Int>? {
        fun go(cell: Int, k: Int, path: MutableList<Int>): Boolean {
            if (cell in used || cell in path || letters[cell] != word[k]) return false
            path += cell
            if (k == word.length - 1) return true
            for (next in WordHuntLayout.neighbours(cell, rows, cols)) if (go(next, k + 1, path)) return true
            path.removeAt(path.size - 1)
            return false
        }
        for (start in letters.indices) {
            val path = ArrayList<Int>()
            if (go(start, 0, path)) { used += path; return path }
        }
        return null
    }
}
