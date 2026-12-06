package com.mehmtcan.brainscroll.ui

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.ui.letterswap.LetterSwapFixedKey
import com.mehmtcan.brainscroll.ui.letterswap.LetterSwapLetterKey
import com.mehmtcan.brainscroll.ui.letterswap.LetterSwapSelectedKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** The letter swap page in the feed, driven through the real screen. The board is random, so the tests read the tiles the way a screen reader does. */
@OptIn(ExperimentalTestApi::class)
class LetterSwapUiTest {

    private val games = listOf(GameKind.Word, GameKind.LetterSwap)

    private fun ComposeUiTest.openBoard() {
        start(games = games)
        swipeFeedUp()
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("letterSwapTile").fetchSemanticsNodes().size >= 21 }
    }

    // The next page may be composed too: the board on show comes first, and has 21 tiles.
    private fun ComposeUiTest.tiles() = onAllNodesWithTag("letterSwapTile").fetchSemanticsNodes().take(21)

    private fun ComposeUiTest.letters() = tiles().map { it.config[LetterSwapLetterKey] }

    private fun ComposeUiTest.fixed() = tiles().map { it.config[LetterSwapFixedKey] }

    private fun ComposeUiTest.selected() = tiles().map { it.config[LetterSwapSelectedKey] }

    private fun ComposeUiTest.tap(tile: Int) {
        onAllNodesWithTag("letterSwapTile")[tile].performClick()
        mainClock.advanceTimeBy(300)
        waitForIdle()
    }

    @Test
    fun theBoardHasTwentyOneTilesAndFiveAreLocked() = runComposeUiTest {
        openBoard()
        snap("440_letterswap_start")
        assertTrue(hasAnyText("Harf Takası", "Letter Swap"))
        assertEquals(21, tiles().size)
        assertEquals(5, fixed().count { it })
        assertTrue(selected().none { it })
    }

    @Test
    fun twoTapsSwapTwoLettersAndOneTapSelects() = runComposeUiTest {
        openBoard()
        val free = fixed().indices.filter { !fixed()[it] }
        val before = letters()
        // Two tiles with different letters, or the swap would show nothing.
        val a = free.first()
        val b = free.first { before[it] != before[a] }
        tap(a)
        assertTrue(selected()[a])
        snap("441_letterswap_selected")
        tap(b)
        val after = letters()
        assertEquals(before[b], after[a])
        assertEquals(before[a], after[b])
        assertTrue(selected().none { it })
    }

    @Test
    fun aLockedTileCannotBeSwapped() = runComposeUiTest {
        openBoard()
        val locked = fixed().indexOfFirst { it }
        val free = fixed().indexOfFirst { !it }
        val before = letters()
        tap(locked)
        tap(free)
        assertEquals(before.filterIndexed { i, _ -> fixed()[i] }, letters().filterIndexed { i, _ -> fixed()[i] })
    }

    @Test
    fun undoAndRestartPutTheLettersBack() = runComposeUiTest {
        openBoard()
        val free = fixed().indices.filter { !fixed()[it] }
        val before = letters()
        val a = free.first()
        val b = free.first { before[it] != before[a] }
        tap(a)
        tap(b)
        assertNotEquals(before, letters())
        onAllNodesWithTag("letterSwapUndo")[0].performClick()
        mainClock.advanceTimeBy(300)
        waitForIdle()
        assertEquals(before, letters())
        tap(a)
        tap(b)
        onAllNodesWithTag("letterSwapRestart")[0].performClick()
        mainClock.advanceTimeBy(300)
        waitForIdle()
        assertEquals(before, letters())
    }
}
