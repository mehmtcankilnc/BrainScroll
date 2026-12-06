package com.mehmtcan.brainscroll.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import com.mehmtcan.brainscroll.game.GameKind
import kotlin.test.Test
import kotlin.test.assertTrue

/** Every game on a short, narrow screen with big text: the board must still be there and be usable, nothing squeezed to a sliver. */
@OptIn(ExperimentalTestApi::class)
class SmallScreenUiTest {

    private fun shot(kind: GameKind, name: String) = runComposeUiTest {
        start(games = listOf(kind), openFeed = false, fontScale = 1.3f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("300_small_$name")
    }

    @Test fun memory() = shot(GameKind.Memory, "memory")
    @Test fun tubes() = shot(GameKind.Tubes, "tubes")
    @Test fun mines() = shot(GameKind.Mines, "mines")
    @Test fun sudoku() = shot(GameKind.Sudoku, "sudoku")
    @Test fun lights() = shot(GameKind.Lights, "lights")
    @Test fun slide() = shot(GameKind.Slide, "slide")
    @Test fun target() = shot(GameKind.Target, "target")
    @Test fun pipes() = shot(GameKind.Pipes, "pipes")
    @Test fun hanoi() = shot(GameKind.Hanoi, "hanoi")
    @Test fun queens() = shot(GameKind.Queens, "queens")
    @Test fun tents() = shot(GameKind.Tents, "tents")
    @Test fun jigsaw() = shot(GameKind.Jigsaw, "jigsaw")
    @Test fun blockout() = shot(GameKind.BlockOut, "blockout")
    @Test fun arrows() = shot(GameKind.Arrows, "arrows")
    @Test fun nonogram() = shot(GameKind.Nonogram, "nonogram")
    @Test fun topicgroups() = shot(GameKind.TopicGroups, "topicgroups")

    /** The towers and the restart button are both on the short screen with big text, and nothing runs off its edge. */
    @Test
    fun hanoiFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.Hanoi), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("300_small_hanoi_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        for (tag in listOf("hanoiTower", "hanoiRestart")) {
            for (node in onAllNodesWithTag(tag).fetchSemanticsNodes()) {
                val b = node.boundsInRoot
                assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.top >= root.top - 1f && b.bottom <= root.bottom + 1f, "$tag is inside the screen: $b against $root")
            }
        }
    }

    /** The lone number board and the restart button are both on the short screen with big text, and no cell runs off the screen. */
    @Test
    fun loneNumberFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.LoneNumber), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("302_small_lonenumber_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        val cells = onAllNodesWithTag("loneCell").fetchSemanticsNodes()
        assertTrue(cells.isNotEmpty(), "the board is there")
        for (tag in listOf("loneCell", "loneRestart")) {
            for (node in onAllNodesWithTag(tag).fetchSemanticsNodes()) {
                val b = node.boundsInRoot
                assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.top >= root.top - 1f && b.bottom <= root.bottom + 1f, "$tag is inside the screen: $b against $root")
            }
        }
        // A cell is big enough to touch: at least 24 pixels on this short screen with big text.
        assertTrue(cells.first().boundsInRoot.width >= 24f, "cell width ${cells.first().boundsInRoot.width}")
    }

    /** The zeros and ones board and the restart button are both on the short screen with big text, and no cell runs off the screen. */
    @Test
    fun zerosOnesFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.ZerosOnes), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("303_small_zerosones_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        val cells = onAllNodesWithTag("binCell").fetchSemanticsNodes()
        assertTrue(cells.isNotEmpty(), "the board is there")
        for (tag in listOf("binCell", "binRestart")) {
            for (node in onAllNodesWithTag(tag).fetchSemanticsNodes()) {
                val b = node.boundsInRoot
                assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.top >= root.top - 1f && b.bottom <= root.bottom + 1f, "$tag is inside the screen: $b against $root")
            }
        }
        assertTrue(cells.first().boundsInRoot.width >= 20f, "cell width ${cells.first().boundsInRoot.width}")
    }

    /** The lamps board and the restart button are both on the short screen with big text, and no cell runs off the screen. */
    @Test
    fun lampsFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.Lamps), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("304_small_lamps_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        val cells = onAllNodesWithTag("lampCell").fetchSemanticsNodes()
        assertTrue(cells.isNotEmpty(), "the board is there")
        for (tag in listOf("lampCell", "lampRestart")) {
            for (node in onAllNodesWithTag(tag).fetchSemanticsNodes()) {
                val b = node.boundsInRoot
                assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.top >= root.top - 1f && b.bottom <= root.bottom + 1f, "$tag is inside the screen: $b against $root")
            }
        }
        assertTrue(cells.first().boundsInRoot.width >= 20f, "cell width ${cells.first().boundsInRoot.width}")
    }

    /** The greater and less board (the biggest one has 6 cells a side and signs between them) and the restart button fit the short screen with big text. */
    @Test
    fun greaterLessFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.GreaterLess), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("305_small_greaterless_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        val cells = onAllNodesWithTag("glCell").fetchSemanticsNodes()
        assertTrue(cells.isNotEmpty(), "the board is there")
        for (tag in listOf("glCell", "glKey", "glRestart")) {
            for (node in onAllNodesWithTag(tag).fetchSemanticsNodes()) {
                val b = node.boundsInRoot
                assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.top >= root.top - 1f && b.bottom <= root.bottom + 1f, "$tag is inside the screen: $b against $root")
            }
        }
        assertTrue(cells.first().boundsInRoot.width >= 20f, "cell width ${cells.first().boundsInRoot.width}")
    }

    /** The fences board (the biggest one has 8 by 8 squares, with the edges to tap) and the restart button fit the short screen with big text. */
    @Test
    fun fencesFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.Fences), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("306_small_fences_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        val edges = onAllNodesWithTag("fenceEdge").fetchSemanticsNodes()
        assertTrue(edges.isNotEmpty(), "the board is there")
        for (tag in listOf("fenceEdge", "fenceRestart")) {
            for (node in onAllNodesWithTag(tag).fetchSemanticsNodes()) {
                val b = node.boundsInRoot
                assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.top >= root.top - 1f && b.bottom <= root.bottom + 1f, "$tag is inside the screen: $b against $root")
            }
        }
        assertTrue(edges.maxOf { maxOf(it.boundsInRoot.width, it.boundsInRoot.height) } >= 20f, "an edge target is long enough to hit")
    }

    /** Angle sense: the two panels, the message and the buttons all fit the short screen with big text, and the start button is reachable. */
    @Test
    fun angleSenseFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.AngleSense), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("angleTarget").fetchSemanticsNodes().isNotEmpty() }
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        onAllNodesWithTag("angleStart")[0].performClick()
        mainClock.advanceTimeBy(2_500)
        waitForIdle()
        snap("310_small_anglesense_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        for (tag in listOf("angleTarget", "angleAnswer", "angleMessage", "angleLess", "angleOk", "angleMore", "angleRestart")) {
            val nodes = onAllNodesWithTag(tag).fetchSemanticsNodes().take(1)
            assertTrue(nodes.isNotEmpty(), "$tag is on the page")
            val b = nodes.first().boundsInRoot
            assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.bottom <= root.bottom + 1f && b.top >= root.top - 1f, "$tag is inside the screen: $b in $root")
            assertTrue(b.height >= 40f, "$tag is tall enough to be seen: ${b.height}")
        }
        val panels = listOf("angleTarget", "angleAnswer").map { onAllNodesWithTag(it)[0].fetchSemanticsNode().boundsInRoot.height }
        assertTrue(panels.all { it >= 100f }, "the panels are big enough to read an angle: $panels")
    }

    /** Dot count: the picture, the message, the display and the three rows of keys all fit the short screen with big text. */
    @Test
    fun dotCountFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.DotCount), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("dotPanel").fetchSemanticsNodes().isNotEmpty() }
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        onAllNodesWithTag("dotStart")[0].performClick()
        mainClock.advanceTimeBy(2_500)
        waitForIdle()
        snap("311_small_dotcount_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        for (tag in listOf("dotPanel", "dotMessage", "dotAnswer", "dotKey1", "dotKey5", "dotKey6", "dotKey0", "dotDelete", "dotOk", "dotRestart")) {
            val nodes = onAllNodesWithTag(tag).fetchSemanticsNodes().take(1)
            assertTrue(nodes.isNotEmpty(), "$tag is on the page")
            val b = nodes.first().boundsInRoot
            assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.bottom <= root.bottom + 1f && b.top >= root.top - 1f, "$tag is inside the screen: $b in $root")
            assertTrue(tag == "dotMessage" || b.height >= 40f, "$tag is tall enough: ${b.height}")
        }
        val panel = onAllNodesWithTag("dotPanel")[0].fetchSemanticsNode().boundsInRoot.height
        assertTrue(panel >= 100f, "the picture is big enough to count: $panel")
    }

    /** Fill ratio: the picture, the slider and the buttons fit the short screen with big text. */
    @Test
    fun fillRatioFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.FillRatio), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("fillPicture").fetchSemanticsNodes().isNotEmpty() }
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        onAllNodesWithTag("fillMore")[0].performClick()
        waitForIdle()
        snap("312_small_fillratio_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        for (tag in listOf("fillPicture", "fillGuess", "fillSlider", "fillMessage", "fillLess", "fillOk", "fillMore", "fillRestart")) {
            val nodes = onAllNodesWithTag(tag).fetchSemanticsNodes().take(1)
            assertTrue(nodes.isNotEmpty(), "$tag is on the page")
            val b = nodes.first().boundsInRoot
            assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.bottom <= root.bottom + 1f && b.top >= root.top - 1f, "$tag is inside the screen: $b in $root")
            assertTrue(tag == "fillMessage" || tag == "fillGuess" || b.height >= 40f, "$tag is tall enough: ${b.height}")
        }
        val picture = onAllNodesWithTag("fillPicture")[0].fetchSemanticsNode().boundsInRoot.height
        assertTrue(picture >= 100f, "the picture is big enough to read: $picture")
    }

    /** Exit path: the box, its holes and the buttons fit the short screen with big text. */
    @Test
    fun exitPathFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.ExitPath), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("exitBoard").fetchSemanticsNodes().isNotEmpty() }
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        onAllNodesWithTag("exitHole2")[0].performClick()
        mainClock.advanceTimeBy(3_500)
        waitForIdle()
        snap("313_small_exitpath_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        for (tag in listOf("exitBoard", "exitHole0", "exitHole2", "exitMessage", "exitNext")) {
            val nodes = onAllNodesWithTag(tag).fetchSemanticsNodes().take(1)
            assertTrue(nodes.isNotEmpty(), "$tag is on the page")
            val b = nodes.first().boundsInRoot
            assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.bottom <= root.bottom + 1f && b.top >= root.top - 1f, "$tag is inside the screen: $b in $root")
        }
        val board = onAllNodesWithTag("exitBoard")[0].fetchSemanticsNode().boundsInRoot
        assertTrue(board.width >= 120f && board.height >= 190f, "the box is big enough to follow the ball: $board")
        for (hole in 0 until 3) assertTrue(onAllNodesWithTag("exitHole$hole")[0].fetchSemanticsNode().boundsInRoot.height >= 40f, "hole $hole is tall enough")
    }

    /** The country name, the map and the buttons of find the country fit the short screen with big text, and the map is big enough to tap. */
    @Test
    fun findCountryFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.FindCountry), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("findMap").fetchSemanticsNodes().isNotEmpty() }
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        val point = onAllNodesWithTag("findMap").fetchSemanticsNodes().first().config[com.mehmtcan.brainscroll.ui.findcountry.FindTargetPointKey].split(',').map { it.toFloat() }
        onAllNodesWithTag("findMap")[0].performTouchInput { click(androidx.compose.ui.geometry.Offset(point[0], point[1])) }
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("314_small_findcountry_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        for (tag in listOf("findName", "findMap", "findMessage", "findNext")) {
            val nodes = onAllNodesWithTag(tag).fetchSemanticsNodes().take(1)
            assertTrue(nodes.isNotEmpty(), "$tag is on the page")
            val b = nodes.first().boundsInRoot
            assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.bottom <= root.bottom + 1f && b.top >= root.top - 1f, "$tag is inside the screen: $b in $root")
        }
        val map = onAllNodesWithTag("findMap")[0].fetchSemanticsNode().boundsInRoot
        assertTrue(map.width >= 250f && map.height >= 200f, "the map is big enough to tap a country on: $map")
    }

    /** The shape, the four names and the buttons of which country fit the short screen with big text, and the shape is big enough to read. */
    @Test
    fun whichCountryFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.WhichCountry), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("whichShape").fetchSemanticsNodes().isNotEmpty() }
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        val answer = onAllNodesWithTag("whichShape").fetchSemanticsNodes().first().config[com.mehmtcan.brainscroll.ui.whichcountry.WhichAnswerKey]
        onAllNodesWithTag("whichOption_$answer")[0].performClick()
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("315_small_whichcountry_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        val tags = listOf("whichShape", "whichMessage", "whichNext", "whichOption_$answer")
        for (tag in tags) {
            val nodes = onAllNodesWithTag(tag).fetchSemanticsNodes().take(1)
            assertTrue(nodes.isNotEmpty(), "$tag is on the page")
            val b = nodes.first().boundsInRoot
            assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.bottom <= root.bottom + 1f && b.top >= root.top - 1f, "$tag is inside the screen: $b in $root")
        }
        val shape = onAllNodesWithTag("whichShape")[0].fetchSemanticsNode().boundsInRoot
        assertTrue(shape.width >= 250f && shape.height >= 120f, "the shape is big enough to read: $shape")
    }

    /** The word ladder, its strip of letters and its buttons fit the short screen with big text. */
    @Test
    fun wordLadderFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.WordLadder), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("wordLadderCurrent").fetchSemanticsNodes().isNotEmpty() }
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("309_small_wordladder_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        for (tag in listOf("wordLadderCurrent", "wordLadderInput", "keyEnter", "wordLadderUndo", "wordLadderRestart")) {
            val nodes = onAllNodesWithTag(tag).fetchSemanticsNodes().take(1)
            assertTrue(nodes.isNotEmpty(), "$tag is there")
            for (node in nodes) {
                val b = node.boundsInRoot
                assertTrue(b.left >= root.left && b.right <= root.right && b.bottom <= root.bottom, "$tag is on the screen")
            }
        }
    }

    /** The letter swap board and its buttons fit the short screen with big text. */
    @Test
    fun letterSwapFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.LetterSwap), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("letterSwapTile").fetchSemanticsNodes().size >= 21 }
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("308_small_letterswap_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        val tiles = onAllNodesWithTag("letterSwapTile").fetchSemanticsNodes().take(21)
        assertTrue(tiles.size == 21, "the board is there")
        for (node in tiles) {
            val b = node.boundsInRoot
            assertTrue(b.left >= root.left && b.right <= root.right && b.bottom <= root.bottom, "a tile is on the screen")
        }
    }

    /** The word hunt board, its slots and its buttons fit the short screen with big text, and the cells stay big enough to touch. */
    @Test
    fun wordHuntFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.WordHunt), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("wordHuntTile").fetchSemanticsNodes().size >= 20 }
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("309_small_wordhunt_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        val tiles = onAllNodesWithTag("wordHuntTile").fetchSemanticsNodes().filter { it.boundsInRoot.width > 0f }
        for (node in tiles) {
            val b = node.boundsInRoot
            assertTrue(b.left >= root.left && b.right <= root.right && b.bottom <= root.bottom, "a tile is on the screen")
            assertTrue(b.width >= 30f, "a tile is big enough to touch: ${b.width}")
        }
        val ok = onAllNodesWithTag("wordHuntRestart").fetchSemanticsNodes().first().boundsInRoot
        assertTrue(ok.bottom <= root.bottom, "the restart button is on the screen")
    }

    /** The mirror board and the restart button fit the short screen with big text. */
    @Test
    fun mirrorFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.Mirror), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("307_small_mirror_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        val cells = onAllNodesWithTag("mirrorCell").fetchSemanticsNodes()
        assertTrue(cells.isNotEmpty(), "the board is there")
        for (tag in listOf("mirrorCell", "mirrorRestart")) {
            for (node in onAllNodesWithTag(tag).fetchSemanticsNodes()) {
                val b = node.boundsInRoot
                assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.top >= root.top - 1f && b.bottom <= root.bottom + 1f, "$tag is inside the screen: $b against $root")
            }
        }
        assertTrue(cells.first().boundsInRoot.width >= 28f, "cell width ${cells.first().boundsInRoot.width}")
    }

    /** The cross sums board (the biggest has 6 by 6 cells and a frame), the nine keys and the restart button fit the short screen with big text. */
    @Test
    fun crossSumFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.CrossSum), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("309_small_crosssum_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        val cells = onAllNodesWithTag("crossCell").fetchSemanticsNodes()
        assertTrue(cells.isNotEmpty(), "the board is there")
        for (tag in listOf("crossCell", "crossKey", "crossRestart")) {
            for (node in onAllNodesWithTag(tag).fetchSemanticsNodes()) {
                val b = node.boundsInRoot
                assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.top >= root.top - 1f && b.bottom <= root.bottom + 1f, "$tag is inside the screen: $b against $root")
            }
        }
        assertTrue(cells.first().boundsInRoot.width >= 24f, "cell width ${cells.first().boundsInRoot.width}")
    }

    /** The coloured buttons of the color sequence, the message and the result card fit the short screen with big text, each button big enough to hit. */
    @Test
    fun colorSeqFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.ColorSeq), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("310_small_colorseq_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        fun inside(tag: String) {
            for (node in onAllNodesWithTag(tag).fetchSemanticsNodes()) {
                val b = node.boundsInRoot
                assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.top >= root.top - 1f && b.bottom <= root.bottom + 1f, "$tag is inside the screen: $b against $root")
            }
        }
        inside("colorBoard")
        inside("colorStart")
        inside("colorMessage")
        inside("colorRestart")
        val first = onAllNodesWithTag("colorButton0").fetchSemanticsNodes().first().boundsInRoot
        assertTrue(first.width >= 56f && first.height >= 56f, "button size ${first.width} x ${first.height}")
        onAllNodesWithTag("colorStart")[0].performClick()
        mainClock.advanceTimeBy(100)
        waitForIdle()
        repeat(60) { mainClock.advanceTimeBy(100); waitForIdle() }
        val sequence = onAllNodesWithTag("colorBoard").fetchSemanticsNodes().first().config[com.mehmtcan.brainscroll.ui.colorseq.ColorSeqSequenceKey]
        val wrong = (0 until 4).first { it != sequence[0] }
        onAllNodesWithTag("colorButton$wrong")[0].performClick()
        mainClock.advanceTimeBy(1_000)
        waitForIdle()
        snap("311_small_colorseq_lost")
        inside("colorResultCard")
        val boardBottom = onAllNodesWithTag("colorBoard").fetchSemanticsNodes().first().boundsInRoot.bottom
        val cardTop = onAllNodesWithTag("colorResultCard").fetchSemanticsNodes().first().boundsInRoot.top
        assertTrue(boardBottom <= cardTop + 1f, "the buttons and the result card do not overlap: $boardBottom, $cardTop")
    }

    /** The net and the four cubes of cube folding, and the result card, fit the short screen with big text, each cube big enough to hit. */
    @Test
    fun cubeFoldFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.CubeFold), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("312_small_cubefold_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        fun inside(tag: String) {
            for (node in onAllNodesWithTag(tag).fetchSemanticsNodes()) {
                val b = node.boundsInRoot
                assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.top >= root.top - 1f && b.bottom <= root.bottom + 1f, "$tag is inside the screen: $b against $root")
            }
        }
        inside("cubeNet")
        inside("cubeOption")
        val cubes = onAllNodesWithTag("cubeOption").fetchSemanticsNodes().take(4).map { it.boundsInRoot }
        assertTrue(cubes.all { it.width >= 64f && it.height >= 64f }, "cube size ${cubes.first().width} x ${cubes.first().height}")
        val net = onAllNodesWithTag("cubeNet").fetchSemanticsNodes().first().boundsInRoot
        assertTrue(cubes.none { it.overlaps(net) }, "the net and the cubes do not overlap")
        val wrong = onAllNodesWithTag("cubeOption").fetchSemanticsNodes().indexOfFirst { !it.config[com.mehmtcan.brainscroll.ui.cubefold.CubeCorrectKey] }
        onAllNodesWithTag("cubeOption")[wrong].performClick()
        mainClock.advanceTimeBy(2_500)
        waitForIdle()
        snap("313_small_cubefold_lost")
        inside("cubeResultCard")
        val cardTop = onAllNodesWithTag("cubeResultCard").fetchSemanticsNodes().first().boundsInRoot.top
        assertTrue(onAllNodesWithTag("cubeOption").fetchSemanticsNodes().first().boundsInRoot.bottom <= cardTop + 1f, "the cubes and the result card do not overlap")
    }

    /** The five numbers of odd one out fit the short screen with big text, each big enough to hit. */
    @Test
    fun oddOneFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.OddOne), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("308_small_oddone_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        val numbers = onAllNodesWithTag("oddNumber").fetchSemanticsNodes()
        assertTrue(numbers.size >= 5, "the numbers are there")
        for (node in numbers) {
            val b = node.boundsInRoot
            assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.top >= root.top - 1f && b.bottom <= root.bottom + 1f, "a number is inside the screen: $b against $root")
        }
        assertTrue(numbers.first().boundsInRoot.width >= 40f, "number width ${numbers.first().boundsInRoot.width}")
    }

    /** The queens board and the restart button are both on the short screen with big text, and nothing runs off its edge. */
    @Test
    fun queensFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.Queens), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("301_small_queens_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        for (tag in listOf("queensCell", "queensRestart")) {
            for (node in onAllNodesWithTag(tag).fetchSemanticsNodes()) {
                val b = node.boundsInRoot
                assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.top >= root.top - 1f && b.bottom <= root.bottom + 1f, "$tag is inside the screen: $b against $root")
            }
        }
    }

    /** The block out board and the restart button are both on the short screen with big text, and nothing runs off its edge. */
    @Test
    fun blockOutFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.BlockOut), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("303_small_blockout_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        for (tag in listOf("blockoutPiece", "blockoutCell", "blockoutRestart")) {
            for (node in onAllNodesWithTag(tag).fetchSemanticsNodes()) {
                val b = node.boundsInRoot
                assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.top >= root.top - 1f && b.bottom <= root.bottom + 1f, "$tag is inside the screen: $b against $root")
            }
        }
    }

    /** The tents board and the restart button are both on the short screen with big text, and nothing runs off its edge. */
    @Test
    fun tentsFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.Tents), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("302_small_tents_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        for (tag in listOf("tentsCell", "tentsRestart", "tentsRowClue", "tentsColumnClue")) {
            for (node in onAllNodesWithTag(tag).fetchSemanticsNodes()) {
                val b = node.boundsInRoot
                assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.top >= root.top - 1f && b.bottom <= root.bottom + 1f, "$tag is inside the screen: $b against $root")
            }
        }
    }

    /** The arrow board and the restart button are both on the short screen with big text, and nothing runs off its edge. */
    @Test
    fun arrowsFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.Arrows), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("303_small_arrows_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        for (tag in listOf("arrowsCell", "arrowsRestart")) {
            for (node in onAllNodesWithTag(tag).fetchSemanticsNodes()) {
                val b = node.boundsInRoot
                assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.top >= root.top - 1f && b.bottom <= root.bottom + 1f, "$tag is inside the screen: $b against $root")
            }
        }
    }


    /** The nonogram board, its numbers and the restart button are all on the short screen with big text, and nothing runs off its edge. */
    @Test
    fun nonogramFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.Nonogram), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("304_small_nonogram_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        for (tag in listOf("nonogramCell", "nonogramRestart", "nonogramRowClue", "nonogramColumnClue")) {
            for (node in onAllNodesWithTag(tag).fetchSemanticsNodes()) {
                val b = node.boundsInRoot
                assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.top >= root.top - 1f && b.bottom <= root.bottom + 1f, "$tag is inside the screen: $b against $root")
            }
        }
    }

    @Test fun word() = shot(GameKind.Word, "word")

    @Test
    fun theRulesCardFitsAShortScreenWithBigText() = runComposeUiTest {
        start(fontScale = 1.5f, screen = 360 to 600)
        onAllNodesWithTag("howToButton")[0].performClick()
        waitForIdle()
        mainClock.advanceTimeBy(1_000)
        waitForIdle()
        snap("301_small_howto")
        // The card and its OK button are on screen, whatever the text size.
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        val button = onNodeWithTag("howToOk").fetchSemanticsNode().boundsInRoot
        assertTrue(button.bottom <= root.bottom + 1f && button.top >= 0f, "the OK button of the card is in view")
    }

    /** The sixteen words and the two buttons are all on the short screen with big text, and nothing runs off its edge. */
    @Test
    fun topicGroupsFitsAShortScreenWithBigText() = runComposeUiTest {
        start(games = listOf(GameKind.TopicGroups), openFeed = false, fontScale = 1.5f, screen = 360 to 600)
        openTab("Akış", "Feed")
        waitForIdle()
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        snap("304_small_topicgroups_big_text")
        val root = onRoot().fetchSemanticsNode().boundsInRoot
        for (tag in listOf("topicTile", "topicShuffle", "topicClear")) {
            val nodes = onAllNodesWithTag(tag).fetchSemanticsNodes().filter { it.boundsInRoot.width > 0f && it.boundsInRoot.top >= 0f }
            assertTrue(nodes.isNotEmpty(), tag)
            for (node in nodes) {
                val b = node.boundsInRoot
                assertTrue(b.left >= root.left - 1f && b.right <= root.right + 1f && b.top >= root.top - 1f && b.bottom <= root.bottom + 1f, "$tag is inside the screen: $b against $root")
            }
        }
        // A tile is still big enough to hit.
        val tile = onAllNodesWithTag("topicTile").fetchSemanticsNodes().first { it.boundsInRoot.width > 0f && it.boundsInRoot.top >= 0f }.boundsInRoot
        assertTrue(tile.height >= 40f && tile.width >= 40f, "a tile is ${tile.width} x ${tile.height}")
    }
}
