package com.mehmtcan.brainscroll.game.wordhunt

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.guide.GuideReason
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.Outcome
import com.mehmtcan.brainscroll.stats.computeWordHuntStats
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WordHuntGameTest {
    private fun puzzle(difficulty: Difficulty = Difficulty.Easy, seed: Int = 11, language: Language = Language.EN) = WordHuntGenerator.generate(seed, language, difficulty)

    @Test
    fun everyLanguageAndLevelHasPlentyOfChoices() {
        for (language in Language.entries) for (d in Difficulty.entries) {
            val n = WordHuntGenerator.choices(language, d).size
            assertTrue(n >= 25, "$language $d has only $n choices")
        }
    }

    @Test
    fun theLayoutFillsTheGridAndLaysEveryWordAsAPath() {
        for (language in Language.entries) for (d in Difficulty.entries) for (seed in 0 until 6) {
            val p = puzzle(d, seed, language)
            val area = p.rows * p.cols
            assertEquals(area, p.words.sumOf { it.length })
            assertEquals(area, p.layout.letters.length)
            assertTrue(p.layout.letters.all { it != ' ' && it != '\u0000' })
            val used = p.layout.paths.flatten()
            assertEquals(area, used.distinct().size, "no gap and no cell twice")
            for ((i, path) in p.layout.paths.withIndex()) {
                assertEquals(p.words[i], path.joinToString("") { p.layout.letters[it].toString() })
                assertTrue(path.zipWithNext().all { (a, b) -> WordHuntLayout.adjacent(a, b, p.cols) })
            }
            assertTrue(area in GameLevelsAreas(d), "$d $area")
            assertTrue(p.words.size in com.mehmtcan.brainscroll.game.GameLevels.wordHunt(d).let { it.minWords..it.maxWords }, "$d ${p.words.size} words")
        }
    }

    private fun GameLevelsAreas(d: Difficulty) = com.mehmtcan.brainscroll.game.GameLevels.wordHunt(d).areas

    @Test
    fun noWordOfTheTopicThatIsNotHiddenCanBeSpelled() {
        for (language in Language.entries) for (seed in 0 until 10) {
            val p = puzzle(Difficulty.Medium, seed, language)
            for (word in p.group.words) {
                if (word in p.words) continue
                assertFalse(WordHuntLayout.traces(p.layout.letters, p.rows, p.cols, word), "$language ${p.title} $word")
                assertFalse(WordHuntLayout.traces(p.layout.letters, p.rows, p.cols, word.reversed()), "$language ${p.title} $word reversed")
            }
        }
    }

    @Test
    fun theSameSeedGivesTheSamePuzzleAndItIsSavedInAFewCharacters() {
        for (d in Difficulty.entries) for (seed in 0 until 10) {
            val a = puzzle(d, seed)
            val b = puzzle(d, seed)
            assertEquals(a.layout.letters, b.layout.letters)
            val back = assertNotNull(WordHuntPuzzle.decode(a.encode()))
            assertEquals(a.layout.letters, back.layout.letters)
            assertEquals(a.words, back.words)
        }
        assertNull(WordHuntPuzzle.decode(""))
        assertNull(WordHuntPuzzle.decode("xx:1:2:3"))
        assertNull(WordHuntPuzzle.decode("en:999:1:1"))
    }

    @Test
    fun aPathThatSpellsAWordFindsItInEitherDirectionAndOnlyOnce() {
        val p = puzzle()
        val game = WordHuntGame(p)
        val path = p.layout.paths[0]
        assertEquals(WordHuntResult.Ignored, game.submit(listOf(path[0])))
        assertEquals(WordHuntResult.Found, game.submit(path.reversed()))
        assertEquals(WordHuntResult.Again, game.submit(path))
        assertEquals(1, game.state.found.size)
        assertEquals(0, game.state.wrong)
    }

    @Test
    fun wrongPathsAreCountedOnlyFromThreeCellsOn() {
        val p = puzzle()
        val game = WordHuntGame(p)
        val a = p.layout.paths[0]
        // Two cells that spell no word: not counted; and a path that is not a path is ignored.
        assertEquals(WordHuntResult.Ignored, game.submit(listOf(0, p.rows * p.cols - 1)))
        val bad = (0 until p.rows * p.cols).first { c -> WordHuntLayout.neighbours(c, p.rows, p.cols).isNotEmpty() }
        val twoWrong = listOf(bad, WordHuntLayout.neighbours(bad, p.rows, p.cols).first())
        if (game.spell(twoWrong).let { p.wordAt(it) } == null) {
            assertEquals(WordHuntResult.Wrong, game.submit(twoWrong))
            assertEquals(0, game.state.wrong)
        }
        assertTrue(a.size >= 3)
        // A cut-off word is wrong and counts.
        val short = a.take(a.size - 1)
        if (p.wordAt(game.spell(short)) == null) {
            assertEquals(WordHuntResult.Wrong, game.submit(short))
            assertEquals(1, game.state.wrong)
        }
    }

    @Test
    fun findingEveryWordWinsAndStartOverClearsEverything() {
        val p = puzzle()
        val game = WordHuntGame(p)
        assertFalse(game.restart())
        for ((i, path) in p.layout.paths.withIndex()) {
            val result = game.submit(path)
            assertEquals(if (i == p.words.size - 1) WordHuntResult.Solved else WordHuntResult.Found, result)
        }
        assertTrue(game.isFinished)
        assertEquals(WordHuntResult.Ignored, game.submit(p.layout.paths[0]))
        assertFalse(game.restart(), "a finished game stays")
        val other = WordHuntGame(p)
        other.submit(p.layout.paths[0])
        assertTrue(other.restart())
        assertTrue(other.state.found.isEmpty())
    }

    @Test
    fun theRoundIsSavedAndRestoredAndFinishesAsATimedWin() {
        val clock = longArrayOf(0)
        val p = puzzle(Difficulty.Medium, 5)
        val round = WordHuntRound(2, "h1", p, Language.EN) { clock[0] }
        round.onShown()
        assertTrue(round.isUntouched)
        round.submit(p.layout.paths[0])
        clock[0] = 4_000
        round.onHidden()
        val stored = round.toStored()
        assertEquals(GameKind.WordHunt, stored.game)
        val back = assertNotNull(WordHuntRound.restore(2, stored, { clock[0] }))
        val snap = back.snapshot() as WordHuntSnapshot
        assertEquals(1, snap.state.found.size)
        assertEquals(4_000L, snap.durationMs)
        assertTrue(snap.started)
        assertNull(WordHuntRound.restore(2, stored.copy(guesses = listOf("fx:1")), { 0L }))
        assertNull(WordHuntRound.restore(2, stored.copy(answer = "?"), { 0L }))
        round.onShown()
        for (path in p.layout.paths.drop(1)) round.submit(path)
        assertTrue(round.isFinished)
        val finished = round.toFinished(9)
        assertEquals(Outcome.WON, finished.outcome)
        assertEquals(listOf("0"), finished.guesses)
        val stats = computeWordHuntStats(listOf(finished))
        assertEquals(1, stats.played)
        assertEquals(4_000L, stats.bestTimeMs)
        assertNull(computeWordHuntStats(emptyList()).bestTimeMs)
    }

    @Test
    fun theGuidePointsAtTheFirstLetterOfAHiddenWord() {
        for (seed in 0 until 20) {
            val p = puzzle(Difficulty.Hard, seed)
            val game = WordHuntGame(p)
            val step = assertNotNull(com.mehmtcan.brainscroll.game.guide.WordHuntGuide.step(game.state))
            assertEquals(GuideReason.WordHuntStart, step.reason)
            val cell = step.cells.single()
            assertTrue(p.layout.paths.any { it.first() == cell })
            assertEquals(p.layout.letters[cell].toString(), step.text)
        }
    }

    @Test
    fun everyLevelIsMadeForManySeedsInEveryLanguage() {
        for (language in Language.entries) for (d in Difficulty.entries) for (seed in 0 until 120) puzzle(d, seed * 31, language)
    }

    @Test
    fun aPageThatWasOnlyLookedAtIsStillUntouchedSoALanguageChangeCanDrawItAgain() {
        val clock = longArrayOf(0)
        val round = WordHuntRound(0, "h9", puzzle(), Language.EN) { clock[0] }
        round.onShown()
        clock[0] = 5_000
        round.onHidden()
        assertTrue(round.isUntouched)
        round.submit(listOf(0, 1, 2))
        assertFalse(round.isUntouched)
    }

    @Test
    fun theTopicOfASeedIsKnownWithoutMakingTheGridAndEasyHasPlentyOfTopics() {
        for (language in Language.entries) {
            for (seed in 0 until 30) assertEquals(puzzle(Difficulty.Easy, seed, language).topic, WordHuntGenerator.topicOf(seed, language, Difficulty.Easy))
            val topics = WordHuntGenerator.choices(language, Difficulty.Easy).map { it.first }.distinct().size
            assertTrue(topics >= 25, "$language easy has $topics topics")
        }
    }

    @Test
    fun withTheStartPickedTheGuideNamesTheNextLetterOfThatWord() {
        for (seed in 0 until 20) {
            val p = puzzle(Difficulty.Medium, seed)
            val state = WordHuntGame(p).state
            val start = assertNotNull(com.mehmtcan.brainscroll.game.guide.WordHuntGuide.step(state)).cells.single()
            val word = p.layout.paths.indexOfFirst { it.first() == start }
            val path = p.layout.paths[word]
            for (k in 1 until path.size) {
                val step = assertNotNull(com.mehmtcan.brainscroll.game.guide.WordHuntGuide.step(state, path.take(k)))
                assertEquals(GuideReason.WordHuntNext, step.reason)
                assertEquals(listOf(path[k]), step.cells)
                assertEquals(k + 1, step.numbers.single())
                assertEquals(p.words[word][k].toString(), step.text)
            }
            // Cells that follow no hidden word's path give the plain first-letter hint again.
            val off = com.mehmtcan.brainscroll.game.guide.WordHuntGuide.step(state, listOf(path.last(), path.first()))
            assertEquals(GuideReason.WordHuntStart, off?.reason)
        }
    }

    @Test
    fun pickingACellChangesTheSnapshotSoTheNextHintIsNotTheOneAlreadyPaidFor() {
        val p = puzzle()
        val round = WordHuntRound(0, "h8", p, Language.EN) { 0L }
        val before = round.snapshot().withoutClock()
        round.select(listOf(p.layout.paths[0].first()))
        assertTrue(before != round.snapshot().withoutClock())
        val step = assertNotNull(round.guideTask()!!())
        assertEquals(GuideReason.WordHuntNext, step.reason)
        round.submit(p.layout.paths[0])
        assertEquals(emptyList(), (round.snapshot() as WordHuntSnapshot).selection)
    }
}
