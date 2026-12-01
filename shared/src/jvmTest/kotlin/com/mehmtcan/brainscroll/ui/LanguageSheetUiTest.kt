package com.mehmtcan.brainscroll.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.semantics.getOrNull
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The language line of the settings opens a sheet with every language in its own name; choosing one closes the sheet. */
@OptIn(ExperimentalTestApi::class)
class LanguageSheetUiTest {

    // Choosing a language sets the locale of the whole JVM; put it back so no later test runs in Spanish.
    private val savedLocale = java.util.Locale.getDefault()

    @kotlin.test.AfterTest
    fun restoreLocale() = java.util.Locale.setDefault(savedLocale)

    @Test
    fun theLineOpensASheetWithEveryLanguageAndChoosingOneClosesIt() = runComposeUiTest {
        start()
        openProfilePage("Ayarlar", "Settings")

        onNodeWithTag("appLanguageField").performClick()
        waitForIdle()
        onNodeWithTag("appLanguageSheet").assertExists()
        for (option in listOf("DEVICE", "TR", "EN", "ES", "DE", "FR", "PT", "IT")) onNodeWithTag("appLanguage_$option").assertExists()

        onNodeWithTag("appLanguage_ES").performClick()
        waitUntil(timeoutMillis = 5_000) { onAllNodesWithTag("appLanguageSheet").fetchSemanticsNodes().isEmpty() }
        assertEquals(0, onAllNodesWithTag("appLanguageSheet").fetchSemanticsNodes().size)
        // The settings are now in Spanish.
        waitUntil(timeoutMillis = 5_000) { hasAnyText("PREFERENCIAS") }
    }

    @Test
    fun theFlagOfAWordPuzzleOpensAMenuOfEveryLanguageAndChoosingOneSwitchesIt() = runComposeUiTest {
        start()
        waitForIdle()
        onAllNodesWithTag("languageFlag")[0].performClick()
        waitForIdle()
        onNodeWithTag("languageMenu").assertExists()
        for (language in com.mehmtcan.brainscroll.game.wordle.Language.entries) onNodeWithTag("languageOption_${language.name}").assertExists()
        onNodeWithTag("languageOption_ES").performClick()
        waitUntil(timeoutMillis = 5_000) { onAllNodesWithTag("languageMenu").fetchSemanticsNodes().isEmpty() }
        val description = onAllNodesWithTag("languageFlag")[0].fetchSemanticsNode().config
            .getOrNull(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription)?.firstOrNull().orEmpty()
        assertTrue("Español" in description, "the flag now names Spanish: $description")
    }

    @Test
    fun theFlagOfAStartedPuzzleIsLockedAndItsMenuDoesNotOpen() = runComposeUiTest {
        start()
        waitForIdle()
        // Before anything is typed the flag opens its menu (the test above); after the first letter the puzzle is started.
        assertTrue(onAllNodesWithTag("languageFlagLocked").fetchSemanticsNodes().isEmpty(), "a fresh puzzle has a flag that works")
        key('A')
        waitForIdle()
        assertTrue(onAllNodesWithTag("languageFlagLocked").fetchSemanticsNodes().isNotEmpty(), "the started puzzle's flag is locked")
        onAllNodesWithTag("languageFlagLocked")[0].performClick()
        waitForIdle()
        assertEquals(0, onAllNodesWithTag("languageMenu").fetchSemanticsNodes().size, "a locked flag opens no menu")
    }

    @Test
    fun theFlagIsLockedAfterAHintEvenWhenNothingWasTyped() = runComposeUiTest {
        start()
        waitForIdle()
        assertTrue(onAllNodesWithTag("languageFlagLocked").fetchSemanticsNodes().isEmpty(), "a fresh puzzle has a flag that works")
        onAllNodesWithTag("guideButton")[0].performClick()
        // The hint is shown (the page does not look changed to the guide) and the language of the page is locked.
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("languageFlagLocked").fetchSemanticsNodes().isNotEmpty() }
        assertTrue(onAllNodesWithTag("guideClose").fetchSemanticsNodes().isNotEmpty(), "the hint is on show")
        onAllNodesWithTag("languageFlagLocked")[0].performClick()
        waitForIdle()
        assertEquals(0, onAllNodesWithTag("languageMenu").fetchSemanticsNodes().size, "a locked flag opens no menu")
    }

    /** How much detail the middle of the screen has (the edges of the tiles): a board that is coming in is fainter than one that is settled. */
    private fun androidx.compose.ui.test.ComposeUiTest.boardDetail(): Double {
        val bitmap = onRoot().captureToImage().asSkiaBitmap()
        fun grey(x: Int, y: Int): Int { val c = bitmap.getColor(x, y); return (((c shr 16) and 255) + ((c shr 8) and 255) + (c and 255)) / 3 }
        var sum = 0.0
        var n = 0
        for (y in bitmap.height / 4 until bitmap.height / 2 step 2) for (x in bitmap.width / 6 until bitmap.width * 5 / 6 - 4 step 2) {
            sum += kotlin.math.abs(grey(x, y) - grey(x + 4, y))
            n++
        }
        return sum / n
    }

    @Test
    fun aPageMadeAgainByALanguageChoiceGrowsInEvenWhenItIsBuiltInTheBackground() = runComposeUiTest {
        start(buildInBackground = true)
        waitForIdle()
        val before = boardDetail()
        mainClock.autoAdvance = false
        onAllNodesWithTag("languageFlag")[0].performClick()
        mainClock.advanceTimeBy(300)
        onNodeWithTag("languageOption_ES").performClick()
        fun flagSays(): String = onAllNodesWithTag("languageFlag")[0].fetchSemanticsNode().config
            .getOrNull(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription)?.firstOrNull().orEmpty()
        fun skeleton() = onAllNodesWithText("Bulmaca hazırlanıyor", substring = true).fetchSemanticsNodes().isNotEmpty() ||
            onAllNodesWithText("Preparing your puzzle", substring = true).fetchSemanticsNodes().isNotEmpty()
        fun step() { mainClock.advanceTimeBy(16); Thread.sleep(10) }
        // The choice is made (the flag says Spanish); the new board is built off the main thread, and until it is there a skeleton
        // stands in the page. The first frame after the skeleton must show a board that is only starting to grow in.
        var waited = 0
        while ("Español" !in flagSays() && waited++ < 300) step()
        assertTrue("Español" in flagSays(), "the choice reached the feed")
        waited = 0
        while (skeleton() && waited++ < 400) step()
        step()
        val faintest = boardDetail()
        mainClock.advanceTimeBy(3_000)
        val settled = boardDetail()
        assertTrue(faintest < settled * 0.6, "the new board starts faint and grows in: faintest $faintest, settled $settled, before $before")
    }
}
