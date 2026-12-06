package com.mehmtcan.brainscroll.game.wordladder

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.guide.GuideReason
import com.mehmtcan.brainscroll.game.guide.WordLadderGuide
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.Mode
import com.mehmtcan.brainscroll.game.wordle.Outcome
import com.mehmtcan.brainscroll.game.wordle.WordList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** A small world: every word of five letters made of A, B, C: 243 words, each one letter away from 10 others. */
private val letters = listOf("A", "B", "C")
private val allWords: List<String> = (0 until 5).fold(listOf("")) { acc, _ -> acc.flatMap { w -> letters.map { w + it } } }
private val list = WordList(Language.EN, 5, allWords, allWords)

private fun puzzle() = WordLadderPuzzle("AAAAA", "CCCAA", 3)

/** The word a player types to follow a hint: the word they stand on with the letter of the hint in its place. */
private fun typed(g: WordLadderGame, step: com.mehmtcan.brainscroll.game.guide.GuideStep): String {
    val current = g.state.current
    val place = step.cells.single()
    return current.substring(0, place) + step.text + current.substring(place + 1)
}

class WordLadderGraphTest {
    private val graph = WordLadderGraph.of(list)

    @Test
    fun theNeighboursDifferInOneLetter() {
        val n = graph.neighbours("ABCAB")
        assertEquals(10, n.size)
        assertTrue(n.all { WordLadderGraph.oneApart("ABCAB", it) })
    }

    @Test
    fun theDistanceIsTheNumberOfLettersThatDiffer() {
        val d = graph.distances("AAAAA")
        assertEquals(0, d["AAAAA"])
        assertEquals(3, d["CCCAA"])
        assertEquals(5, d["CBCBC"])
        assertEquals(243, d.size)
    }

    @Test
    fun aPathIsAShortestChainFromTheStartToTheTarget() {
        val path = assertNotNull(graph.path("AAAAA", "CCCAA"))
        assertEquals("AAAAA", path.first())
        assertEquals("CCCAA", path.last())
        assertEquals(4, path.size)
        assertTrue(path.zipWithNext().all { (a, b) -> WordLadderGraph.oneApart(a, b) })
        assertEquals(listOf("AAAAA"), graph.path("AAAAA", "AAAAA"))
    }

    @Test
    fun aWordWithNoWayThereHasNoPath() {
        val islands = WordList(Language.EN, 5, listOf("AAAAA", "AAAAB", "CCCCC"), listOf("AAAAA", "CCCCC"))
        assertNull(WordLadderGraph.of(islands).path("AAAAA", "CCCCC"))
    }
}

class WordLadderPuzzleTest {
    @Test
    fun aPuzzleIsSavedAsElevenCharactersAndComesBack() {
        val p = WordLadderPuzzle("STONE", "SHARE", 3)
        assertEquals("STONESHARE3", p.encode())
        assertEquals(p, WordLadderPuzzle.decode(Language.EN, p.encode()))
        assertTrue(p.encode().length <= 32, "the server keeps at most 32 characters")
    }

    @Test
    fun whatIsNotAPuzzleIsRefused() {
        assertNull(WordLadderPuzzle.decode(Language.EN, "STONESHARE"))
        assertNull(WordLadderPuzzle.decode(Language.EN, "STONESTONE3"))
        assertNull(WordLadderPuzzle.decode(Language.EN, "STONESHARE0"))
        assertNull(WordLadderPuzzle.decode(Language.EN, "STON1SHARE3"))
        assertNull(WordLadderPuzzle.decode(Language.EN, "STONESHARE?"))
    }
}

class WordLadderGameTest {
    private fun game() = WordLadderGame(puzzle()) { it in list.valid }

    @Test
    fun aStepChangesOneLetterAndIsCounted() {
        val g = game()
        assertEquals(WordLadderResult.Moved, g.submit("CAAAA"))
        assertEquals("CAAAA", g.state.current)
        assertEquals(1, g.state.steps)
        assertTrue(g.canUndo)
    }

    @Test
    fun theSameWordTooManyLettersOrTooFewAreRefused() {
        val g = game()
        assertEquals(WordLadderResult.NotOneLetter, g.submit("AAAAA"), "the same word")
        assertEquals(WordLadderResult.NotOneLetter, g.submit("CCAAA"), "two letters changed")
        assertEquals(WordLadderResult.TooShort, g.submit("AAAA"))
        assertEquals(WordLadderResult.TooShort, g.submit(""))
        assertEquals(0, g.state.steps)
    }

    @Test
    fun aWordThatIsNotInTheListIsRefusedAndNotCounted() {
        val g = game()
        assertEquals(WordLadderResult.NotAWord, g.submit("AAAAZ"))
        assertEquals(0, g.state.steps)
        assertEquals("AAAAA", g.state.current)
    }

    @Test
    fun reachingTheTargetWinsAndEndsTheGame() {
        val g = game()
        assertEquals(WordLadderResult.Moved, g.submit("CAAAA"))
        assertEquals(WordLadderResult.Moved, g.submit("CCAAA"))
        assertEquals(WordLadderResult.Solved, g.submit("CCCAA"))
        assertTrue(g.isFinished)
        assertEquals(3, g.state.steps)
        assertEquals(WordLadderResult.Ignored, g.submit("CCCAB"))
        assertFalse(g.undo(), "a won game cannot be undone")
        assertFalse(g.restart())
    }

    @Test
    fun aLongerWayAlsoWinsAndTheStepsShowIt() {
        val g = game()
        for (word in listOf("BAAAA", "CAAAA", "CCAAA", "CCCAA")) g.submit(word)
        assertTrue(g.isFinished)
        assertEquals(4, g.state.steps)
        assertTrue(g.state.steps > g.state.puzzle.par)
    }

    @Test
    fun undoTakesBackTheLastStepAndRestartAllOfThem() {
        val g = game()
        g.submit("CAAAA")
        g.submit("CBAAA")
        assertTrue(g.undo())
        assertEquals("CAAAA", g.state.current)
        g.submit("CBAAA")
        assertTrue(g.restart())
        assertEquals("AAAAA", g.state.current)
        assertEquals(0, g.state.steps)
        assertFalse(g.undo())
        assertFalse(g.restart())
    }

    @Test
    fun restoreRefusesWhatCannotBeThisLadder() {
        assertFalse(game().restore(listOf("CCAAA")), "two letters at once")
        assertFalse(game().restore(listOf("CAAAA", "CAAAA")), "no change")
        assertFalse(game().restore(listOf("CAAAA", "CCAAA", "CCCAA")), "the target is not a saved game")
        val g = game()
        assertTrue(g.restore(listOf("CAAAA", "CBAAA")))
        assertEquals("CBAAA", g.state.current)
        assertEquals(2, g.state.steps)
    }
}

class WordLadderGeneratorTest {
    @Test
    fun theLaddersOfALevelHaveTheLengthOfTheLevel() {
        for (seed in 1..20) {
            val easy = WordLadderGenerator.generate(seed, list, Difficulty.Easy)
            assertEquals(3, easy.par)
            val medium = WordLadderGenerator.generate(seed, list, Difficulty.Medium)
            assertTrue(medium.par in 4..5, "${medium.par}")
            assertEquals(medium.par, WordLadderGraph.of(list).distances(medium.start).getValue(medium.target), "the par is the real distance")
        }
    }

    @Test
    fun aSeedAlwaysMakesTheSameLadder() {
        assertEquals(WordLadderGenerator.generate(42, list, Difficulty.Medium), WordLadderGenerator.generate(42, list, Difficulty.Medium))
        assertNotEquals(WordLadderGenerator.generate(1, list, Difficulty.Easy), WordLadderGenerator.generate(2, list, Difficulty.Easy))
    }

    @Test
    fun aLanguageThatCannotReachTheLevelStillGetsTheLongestLadderItHas() {
        val hard = WordLadderGenerator.generate(3, list, Difficulty.Hard)
        assertEquals(5, hard.par, "this world has no ladder longer than five")
    }
}

class WordLadderGuideTest {
    private val graph = WordLadderGraph.of(list)

    @Test
    fun theHintIsTheNextWordOfAShortestChain() {
        val g = WordLadderGame(puzzle()) { it in list.valid }
        val step = assertNotNull(WordLadderGuide.step(g.state, graph))
        assertEquals(GuideReason.WordLadderStep, step.reason)
        assertEquals(3, step.numbers.first())
        val place = step.cells.single()
        assertEquals(WordLadderResult.Moved, g.submit(typed(g, step)))
        assertEquals(2, graph.distances(g.state.current).getValue("CCCAA"), "one step closer")
        assertEquals(0, step.rule, "the letter is the one the target has")
    }

    @Test
    fun followingTheHintAlwaysWins() {
        val g = WordLadderGame(puzzle()) { it in list.valid }
        g.submit("BAAAA")
        repeat(10) {
            val step = WordLadderGuide.step(g.state, graph) ?: return@repeat
            g.submit(typed(g, step))
        }
        assertTrue(g.isFinished)
        assertEquals(4, g.state.steps)
        assertNull(WordLadderGuide.step(g.state, graph), "no hint once it is won")
    }
}

class WordLadderRoundTest {
    private var clock = 0L
    private fun round() = WordLadderRound(0, "r1", puzzle(), Language.EN, list) { clock }

    @Test
    fun aRoundIsUntouchedUntilAStepIsTaken() {
        val r = round()
        assertTrue(r.isUntouched)
        r.submit("AAAAZ")
        assertTrue(r.isUntouched, "a refused word is not a step")
        r.submit("CAAAA")
        assertFalse(r.isUntouched)
        assertEquals(GameKind.WordLadder, r.kind)
    }

    @Test
    fun theClockRunsWhilePageIsOnShowAndStopsAtTheWin() {
        val r = round()
        r.onShown()
        clock = 5_000
        assertEquals(5_000L, r.snapshot().durationMs)
        r.submit("CAAAA"); r.submit("CCAAA"); r.submit("CCCAA")
        clock = 9_000
        assertEquals(5_000L, r.snapshot().durationMs, "stopped when the target was reached")
        assertTrue(r.isFinished)
    }

    @Test
    fun aGameThatWasLeftComesBackAsItWas() {
        val r = round()
        r.onShown()
        r.submit("CAAAA"); r.submit("CBAAA")
        clock = 3_000
        r.onHidden()
        val stored = r.toStored()
        val back = assertNotNull(WordLadderRound.restore(0, stored, list) { clock })
        assertEquals("CBAAA", back.snapshot().state.current)
        assertEquals(2, back.snapshot().state.steps)
        assertEquals(3_000L, stored.input.toLong())
    }

    @Test
    fun whatCannotBeReadIsNotRestored() {
        val stored = round().also { it.submit("CAAAA") }.toStored()
        assertNull(WordLadderRound.restore(0, stored.copy(answer = "nonsense"), list) { clock })
        assertNull(WordLadderRound.restore(0, stored.copy(guesses = listOf("CCCCC")), list) { clock })
        assertNull(WordLadderRound.restore(0, stored.copy(guesses = listOf("CAAAZ")), list) { clock })
        assertNull(WordLadderRound.restore(0, stored, null) { clock })
    }

    @Test
    fun aFinishedRoundIsAWinWithItsStepsAndTime() {
        val r = round()
        r.onShown()
        r.submit("CAAAA"); r.submit("CCAAA"); r.submit("CCCAA")
        clock = 4_000
        val done = r.toFinished(10L)
        assertEquals(GameKind.WordLadder, done.game)
        assertEquals(Outcome.WON, done.outcome)
        assertEquals(Mode.ENDLESS, done.mode)
        assertEquals(listOf("3"), done.guesses)
        assertEquals("AAAAACCCAA3", done.answer)
    }
}

class WordLadderListTest {
    @Test
    fun withoutALadderListTheLadderUsesTheValidWords() {
        assertEquals(list.valid, list.ladderNodes)
        assertEquals(list.answers, list.ladderEnds)
    }

    @Test
    fun aLadderListNarrowsTheWordsAndTheEnds() {
        val small = WordList(Language.EN, 5, allWords, allWords, ladder = listOf("AAAAA", "AAAAB", "AAABB", "CCCCC"))
        assertEquals(setOf("AAAAA", "AAAAB", "AAABB", "CCCCC"), small.ladderNodes)
        assertEquals(4, small.ladderEnds.size)
        val g = WordLadderGraph.of(small)
        assertEquals(listOf("AAAAA", "AAAAB", "AAABB"), g.path("AAAAA", "AAABB"))
        assertNull(g.path("AAAAA", "CCCCC"))
    }
}
