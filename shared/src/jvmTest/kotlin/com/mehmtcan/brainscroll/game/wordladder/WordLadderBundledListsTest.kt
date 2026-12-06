package com.mehmtcan.brainscroll.game.wordladder

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.GameLevels
import com.mehmtcan.brainscroll.game.guide.WordLadderGuide
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.WordList
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Makes ladders from the real word files of every language: they have the length of their level, are made fast, and the hint leads to the target. */
class WordLadderBundledListsTest {
    private fun list(language: Language): WordList {
        val code = language.name.lowercase()
        fun read(kind: String) = WordList.parseLines(File("src/commonMain/composeResources/files/words/${code}_$kind.txt").readText())
        val ladder = File("src/commonMain/composeResources/files/words/${code}_ladder.txt")
        return WordList(language, 5, read("valid"), read("answers"), if (ladder.isFile) WordList.parseLines(ladder.readText()) else emptyList())
    }

    @Test
    fun everyLanguageMakesLaddersOfEveryLevel() {
        for (language in Language.entries) {
            val words = list(language)
            for (level in Difficulty.entries) {
                val shape = GameLevels.wordLadder(level)
                var slowest = 0L
                repeat(15) { seed ->
                    val started = System.nanoTime()
                    val puzzle = WordLadderGenerator.generate(seed * 7919 + 1, words, level)
                    slowest = maxOf(slowest, (System.nanoTime() - started) / 1_000_000)
                    assertTrue(puzzle.par in shape.minPar..shape.maxPar, "$language $level par ${puzzle.par}")
                    assertTrue(puzzle.start in words.ladderEnds && puzzle.target in words.ladderEnds, "$language: both ends are common words of the ladder")
                    assertEquals(puzzle, WordLadderGenerator.generate(seed * 7919 + 1, words, level), "same seed, same ladder")
                    assertEquals(puzzle, WordLadderPuzzle.decode(language, puzzle.encode()))
                }
                assertTrue(slowest < 2_000, "$language $level took $slowest ms")
            }
        }
    }

    @Test
    fun followingTheHintReachesTheTargetInThePar() {
        for (language in Language.entries) {
            val words = list(language)
            val graph = WordLadderGraph.of(words)
            val puzzle = WordLadderGenerator.generate(11, words, Difficulty.Hard)
            val game = WordLadderGame(puzzle) { it in words.ladderNodes }
            while (!game.isFinished) {
                val step = WordLadderGuide.step(game.state, graph) ?: error("$language: no hint")
                val place = step.cells.single()
                game.submit(game.state.current.substring(0, place) + step.text + game.state.current.substring(place + 1))
            }
            assertEquals(puzzle.par, game.state.steps, language.name)
        }
    }

    @Test
    fun everyLanguageHasALadderListOfItsOwn() {
        for (language in Language.entries) {
            val code = language.name.lowercase()
            assertTrue(File("src/commonMain/composeResources/files/words/${code}_ladder.txt").isFile, "$language has no ladder list")
            val words = list(language)
            assertTrue(words.ladderNodes.size in 1_500..4_000, "$language: ${words.ladderNodes.size} ladder words")
            assertTrue(words.ladderNodes.size < words.valid.size || language == Language.TR, "$language: the ladder list is not wider than the guess list")
            assertTrue(words.ladderEnds.size >= 700, "$language: ${words.ladderEnds.size} ends")
        }
    }

    @Test
    fun theTurkishLadderRunsOnlyThroughDictionaryWords() {
        val words = list(Language.TR)
        val graph = WordLadderGraph.of(words)
        assertTrue("FOSİL" in words.ladderNodes && "DİLEK" in words.ladderNodes)
        assertTrue("FOBİN" !in words.ladderNodes && "DİBİN" !in words.ladderNodes, "odd forms of the big list are not on the ladder")
        for (level in Difficulty.entries) repeat(10) { seed ->
            val puzzle = WordLadderGenerator.generate(seed + 1, words, level)
            val path = graph.path(puzzle.start, puzzle.target) ?: error("no path")
            assertTrue(path.all { it in words.ladderNodes }, "$level $path")
        }
    }
}
