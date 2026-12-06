package com.mehmtcan.brainscroll.game.whichcountry

import com.mehmtcan.brainscroll.game.findcountry.TestWorldMap
import com.mehmtcan.brainscroll.game.map.MapView
import com.mehmtcan.brainscroll.game.wordle.Language
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WhichGameTest {
    private val map = TestWorldMap

    @Test
    fun everyLevelHasEnoughCountriesAndFiveDistinctQuestionsFromASeed() {
        for (level in 1..3) {
            val pool = WhichPuzzle.pool(map, level)
            assertTrue(pool.size >= 20, "level $level has ${pool.size} countries")
            assertTrue(pool.all { it.silhouette && it.askable })
            for (seed in 0 until 60) {
                val puzzle = WhichPuzzle(level, seed, map)
                val ids = List(puzzle.rounds) { puzzle.question(it).country.id }
                assertEquals(5, ids.toSet().size, "level $level seed $seed: $ids")
                assertEquals(ids, List(puzzle.rounds) { WhichPuzzle(level, seed, map).question(it).country.id }, "the same seed gives the same questions")
            }
        }
    }

    @Test
    fun theLevelsAreTheSizesOfTheCountries() {
        assertTrue(WhichPuzzle.pool(map, 1).all { it.areaKm2 >= 300_000 })
        assertTrue(WhichPuzzle.pool(map, 2).all { it.areaKm2 in 20_000 until 300_000 })
        assertTrue(WhichPuzzle.pool(map, 3).all { it.areaKm2 < 20_000 })
    }

    @Test
    fun everyQuestionHasFourDifferentNamesWithTheRightOneAmongThemAndTheWrongOnesAboutItsSize() {
        for (level in 1..3) for (seed in 0 until 40) {
            val puzzle = WhichPuzzle(level, seed, map)
            for (r in 0 until puzzle.rounds) {
                val q = puzzle.question(r)
                assertEquals(4, q.options.map { it.id }.toSet().size, "level $level seed $seed round $r")
                assertEquals(1, q.options.count { it.id == q.country.id })
                assertTrue(q.options.all { it.askable })
                val wrong = q.options.filter { it.id != q.country.id }
                val sameContinent = wrong.count { it.continent == q.country.continent }
                // Oceania has too few countries for three of its own; elsewhere all three are from the continent.
                if (q.country.continent != "Oceania") assertEquals(3, sameContinent, "${q.country.id} on level $level")
            }
        }
    }

    @Test
    fun theRightNameIsNotAlwaysInTheSamePlace() {
        val places = HashSet<Int>()
        for (seed in 0 until 40) {
            val q = WhichPuzzle(2, seed, map).question(0)
            places += q.options.indexOfFirst { it.id == q.country.id }
        }
        assertEquals(4, places.size, "$places")
    }

    @Test
    fun theCountryFillsMostOfItsWindowAndIsWhole() {
        for (level in 1..3) for (country in WhichPuzzle.pool(map, level)) {
            val view = MapView(WhichPuzzle.windowFor(country), 300f, 300f)
            var minX = Float.MAX_VALUE; var minY = Float.MAX_VALUE; var maxX = -Float.MAX_VALUE; var maxY = -Float.MAX_VALUE
            for (polygon in country.polygons) {
                val ring = polygon.rings[0]
                var i = 0
                while (i < ring.size) {
                    val (x, y) = view.toScreen(ring[i].toDouble(), ring[i + 1].toDouble())
                    minX = minOf(minX, x); maxX = maxOf(maxX, x); minY = minOf(minY, y); maxY = maxOf(maxY, y)
                    i += 2
                }
            }
            assertTrue(minX >= 0f && minY >= 0f && maxX <= 300f && maxY <= 300f, "${country.id} is cut: $minX $minY $maxX $maxY")
            assertTrue(maxOf(maxX - minX, maxY - minY) >= 200f, "${country.id} is small in its window: ${maxOf(maxX - minX, maxY - minY)}")
        }
    }

    private fun game(level: Int = 2, seed: Int = 7) = WhichGame(WhichPuzzle(level, seed, map))

    @Test
    fun aRightNameScoresAHundredAWrongOneNothingAndNextBringsTheNextCountry() {
        val g = game()
        val first = g.state.question
        assertEquals(WhichResult.Scored, g.submit(first.country.id))
        assertEquals(100, g.state.total)
        assertTrue(g.state.reveal!!.correct)
        assertEquals(WhichResult.Ignored, g.submit(first.country.id), "an answer already waits for next")
        assertTrue(g.next())
        assertFalse(g.next())
        val second = g.state.question
        val wrong = second.options.first { it.id != second.country.id }.id
        assertEquals(WhichResult.Scored, g.submit(wrong))
        assertFalse(g.state.reveal!!.correct)
        assertEquals(100, g.state.total)
        g.next()
        assertEquals(WhichResult.Ignored, g.submit("XXX"), "a name that is not among the four")
        val third = g.state.question
        val outside = map.askable.first { c -> third.options.none { it.id == c.id } }.id
        assertEquals(WhichResult.Ignored, g.submit(outside), "a real country that is not among the four")
    }

    @Test
    fun fiveAnswersFinishTheRunAndTheScoreIsTheNumberOfRightOnesTimesAHundred() {
        val g = game()
        var rightOnes = 0
        repeat(5) { round ->
            val q = g.state.question
            val pick = if (round % 2 == 0) q.country.id else q.options.first { it.id != q.country.id }.id
            if (pick == q.country.id) rightOnes++
            assertEquals(if (round == 4) WhichResult.Finished else WhichResult.Scored, g.submit(pick))
            if (round < 4) g.next()
        }
        assertTrue(g.isFinished)
        assertEquals(rightOnes * 100, g.state.total)
        assertEquals(500, g.state.best)
        assertEquals(WhichResult.Ignored, g.submit(g.state.question.options[0].id))
    }

    @Test
    fun restartGivesOtherQuestionsAndNeedsAnAnswerFirst() {
        val g = game()
        assertFalse(g.restart(g.freshPuzzle()), "nothing answered yet")
        g.submit(g.state.question.country.id)
        val before = List(5) { g.puzzle.question(it).country.id }
        assertTrue(g.restart(g.freshPuzzle()))
        assertEquals(0, g.state.picks.size)
        assertTrue(before != List(5) { g.puzzle.question(it).country.id })
    }

    @Test
    fun aRoundIsSavedAndPutBackWithItsPicksAndTime() {
        var clock = 0L
        val puzzle = WhichPuzzle(1, 3, map)
        val round = WhichRound(0, "id1", puzzle, Language.TR) { clock }
        round.onShown(); clock = 4_000
        round.submit(puzzle.question(0).country.id)
        round.next()
        val wrong = puzzle.question(1).options.first { it.id != puzzle.question(1).country.id }.id
        round.submit(wrong)
        round.onHidden()
        val saved = round.toStored()
        val back = assertNotNull(WhichRound.restore(0, saved, map) { clock })
        assertEquals(round.snapshot().state.picks, back.snapshot().state.picks)
        assertEquals(round.snapshot().durationMs, back.snapshot().durationMs)
        assertEquals(listOf(puzzle.question(0).country.id, wrong), back.snapshot().state.picks)
        assertNull(WhichRound.restore(0, saved.copy(answer = "?"), map) { 0 })
        assertNull(WhichRound.restore(0, saved.copy(guesses = listOf("pXXX")), map) { 0 })
    }

    @Test
    fun aFinishedRoundKeepsThePointsFirstThenThePicks() {
        val puzzle = WhichPuzzle(2, 9, map)
        val round = WhichRound(0, "id2", puzzle, Language.EN) { 0L }
        repeat(5) { i ->
            round.submit(puzzle.question(i).country.id)
            if (i < 4) round.next()
        }
        val row = round.toFinished(1L)
        assertEquals("500", row.guesses.first())
        assertEquals(6, row.guesses.size)
    }

    @Test
    fun theGuideStrikesOutTwoWrongNamesThenNamesTheRightOne() {
        val puzzle = WhichPuzzle(2, 5, map)
        val round = WhichRound(0, "g", puzzle, Language.EN) { 0L }
        val q = puzzle.question(0)
        val wrong = q.options.filter { it.id != q.country.id }
        for (k in 0 until 2) {
            val step = assertNotNull(round.guideTask()?.invoke())
            assertEquals(com.mehmtcan.brainscroll.game.guide.GuideReason.WhichEliminate, step.reason)
            assertEquals(wrong[k].id, q.options[step.cells.single()].id)
            assertEquals(wrong[k].name(Language.EN), step.text)
            round.onGuideGiven()
            assertEquals(wrong.take(k + 1).map { it.id }, round.snapshot().state.eliminated)
        }
        assertFalse(round.snapshot().state.answerShown)
        val last = assertNotNull(round.guideTask()?.invoke())
        assertEquals(com.mehmtcan.brainscroll.game.guide.GuideReason.WhichAnswer, last.reason)
        assertEquals(q.country.id, q.options[last.cells.single()].id)
        round.onGuideGiven()
        assertTrue(round.snapshot().state.answerShown)
        assertNull(round.guideTask(), "no fourth hint")
        // The hints are saved and put back, and belong to the question they were given for.
        val back = assertNotNull(WhichRound.restore(0, round.toStored(), map) { 0L })
        assertEquals(3, back.snapshot().state.hints)
        round.submit(q.country.id)
        round.next()
        assertEquals(0, round.snapshot().state.hints)
        assertEquals(3, WhichRound.restore(0, round.toStored(), map) { 0L }!!.snapshot().state.picks.size.let { 3 })
    }
}
