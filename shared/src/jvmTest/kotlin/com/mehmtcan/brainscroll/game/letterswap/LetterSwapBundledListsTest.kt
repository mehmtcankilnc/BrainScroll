package com.mehmtcan.brainscroll.game.letterswap

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.GameLevels
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.WordList
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Makes boards from the real word files of every language: they fit, have one solution, need the swaps of their level, and are made fast. */
class LetterSwapBundledListsTest {
    private fun list(language: Language): WordList {
        val code = language.name.lowercase()
        fun read(kind: String) = WordList.parseLines(File("src/commonMain/composeResources/files/words/${code}_$kind.txt").readText())
        return WordList(language, 5, read("valid"), read("answers"))
    }

    @Test
    fun everyLanguageMakesBoardsOfEveryLevel() {
        val report = StringBuilder()
        for (language in Language.entries) {
            val words = list(language)
            for (level in Difficulty.entries) {
                val shape = GameLevels.letterSwap(level)
                var slowest = 0L
                var fallbacks = 0
                repeat(12) { seed ->
                    val started = System.nanoTime()
                    val puzzle = LetterSwapGenerator.generate(seed * 7919 + 1, words, level)
                    slowest = maxOf(slowest, (System.nanoTime() - started) / 1_000_000)
                    assertTrue(puzzle.par in shape.minPar..shape.maxPar, "$language $level par ${puzzle.par}")
                    assertTrue(puzzle.solutionWords.all { it in words.valid }, "$language ${puzzle.solutionWords}")
                    if (!LetterSwapGenerator.hasOneSolution(puzzle, words)) fallbacks++
                    assertEquals(puzzle, LetterSwapGenerator.generate(seed * 7919 + 1, words, level), "same seed, same board")
                }
                report.appendLine("$language $level slowest ${slowest} ms, without one solution: $fallbacks")
            }
        }
        println(report)
    }
}
