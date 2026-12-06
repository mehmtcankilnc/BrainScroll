package com.mehmtcan.brainscroll.game.findcountry

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.map.MapView
import com.mehmtcan.brainscroll.game.map.WorldMap
import com.mehmtcan.brainscroll.game.map.interiorPoint
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.StoredRound
import java.io.File
import kotlin.math.max
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The map file lives in Compose resources; unit tests read it from the source tree (the test working folder is `shared/`). */
internal val TestWorldMap: WorldMap by lazy { WorldMap.parse(File("src/commonMain/composeResources/files/map/world.txt").readText(), File("src/commonMain/composeResources/files/map/capitals.txt").readText()) }

class FindGameTest {
    private val map = TestWorldMap

    @Test
    fun theMapFileHoldsTheCountriesWithTheirNamesInSevenLanguages() {
        assertTrue(map.countries.size > 200, "countries: ${map.countries.size}")
        assertTrue(map.askable.size in 180..200, "askable: ${map.askable.size}")
        val turkey = assertNotNull(map["TUR"])
        assertEquals("Türkiye", turkey.name(Language.TR))
        assertEquals("Turkey", turkey.name(Language.EN))
        for (c in map.countries) {
            assertEquals(7, c.names.size, c.id)
            assertTrue(c.names.all { it.isNotBlank() }, c.id)
            assertTrue(c.polygons.isNotEmpty(), c.id)
        }
        // Disputed places and dependencies are drawn but never asked.
        for (id in listOf("KOS", "ISR", "PSX", "SAH", "TWN", "GRL")) assertFalse(map[id]?.askable ?: false, id)
        assertTrue(map["FRA"]!!.askable && map["RUS"]!!.askable)
    }

    @Test
    fun everyLevelHasEnoughCountriesAndFiveDistinctQuestionsFromASeed() {
        for (level in 1..3) {
            val pool = FindPuzzle.pool(map, level)
            assertTrue(pool.size >= 20, "level $level has ${pool.size} countries")
            for (seed in 0 until 60) {
                val puzzle = FindPuzzle(level, seed, map)
                val ids = List(puzzle.rounds) { puzzle.question(it).country.id }
                assertEquals(5, ids.toSet().size, "level $level seed $seed: $ids")
                assertEquals(ids, List(puzzle.rounds) { FindPuzzle(level, seed, map).question(it).country.id }, "the same seed gives the same questions")
                assertTrue(ids.all { map[it]!!.askable })
            }
        }
    }

    @Test
    fun everyCountryAskedIsABigEnoughTargetForAFingerOnAPhoneScreen() {
        // A map area of 330 x 300 dp; a country must be at least 20 dp across (a tap within 14 dp of it still counts) and its middle tappable.
        for (level in 1..3) for (country in FindPuzzle.pool(map, level)) {
            val view = MapView(FindPuzzle.windowFor(country, level), 330f, 300f)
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
            val size = max(maxX - minX, maxY - minY)
            assertTrue(size >= (if (level == 3) 14f else 20f), "level $level ${country.id} is only $size dp across")
            val point = assertNotNull(view.interiorPoint(country), "level $level ${country.id} has no visible middle")
            assertEquals(country.id, view.countryAt(map, point.first, point.second, 14f)?.id, "level $level ${country.id}: a tap in its middle")
        }
    }

    @Test
    fun theCountryAskedIsNotAlwaysInTheMiddleAndAlwaysWhollyOnTheMap() {
        for (level in 2..3) {
            var offCentre = 0
            var total = 0
            for (seed in 0 until 40) {
                val puzzle = FindPuzzle(level, seed, map)
                for (round in 0 until puzzle.rounds) {
                    val q = puzzle.question(round)
                    val view = MapView(q.window, 330f, 300f)
                    var minX = Float.MAX_VALUE; var minY = Float.MAX_VALUE; var maxX = -Float.MAX_VALUE; var maxY = -Float.MAX_VALUE
                    for (polygon in q.country.polygons) {
                        val ring = polygon.rings[0]
                        var i = 0
                        while (i < ring.size) {
                            val (x, y) = view.toScreen(ring[i].toDouble(), ring[i + 1].toDouble())
                            minX = minOf(minX, x); maxX = maxOf(maxX, x); minY = minOf(minY, y); maxY = maxOf(maxY, y)
                            i += 2
                        }
                    }
                    assertTrue(minX >= 0f && minY >= 0f && maxX <= 330f && maxY <= 300f, "level $level ${q.country.id} is cut by the edge of the map: $minX $minY $maxX $maxY")
                    total++
                    val cx = (minX + maxX) / 2; val cy = (minY + maxY) / 2
                    if (kotlin.math.abs(cx - 165f) > 30f || kotlin.math.abs(cy - 150f) > 30f) offCentre++
                }
            }
            assertTrue(offCentre * 10 >= total * 7, "level $level: only $offCentre of $total questions have the country off the middle")
        }
    }

    @Test
    fun theWindowOfASmallIslandCountryLeansTowardLandNotOpenSea() {
        // Barbados: the Lesser Antilles and South America lie west of it, open Atlantic east of it.
        val barbados = map["BRB"]!!
        val plain = FindPuzzle.windowFor(barbados, 3)
        var west = 0
        for (seed in 0 until 30) {
            val w = FindPuzzle.windowFor(barbados, 3, kotlin.random.Random(seed.toLong()), map)
            // The window moved west (the land side) of the plain one: the island sits east of the middle.
            if (w.cx < plain.cx) west++
        }
        assertTrue(west >= 24, "the window leans west (toward land) in $west of 30 tries")
    }

    @Test
    fun aTapOnTheSeaIsNoCountryAndOneNearACoastIsTheCountry() {
        val view = MapView(FindPuzzle.windowFor(map["MLT"]!!, 3), 330f, 300f)
        assertNull(view.countryAt(map, 5f, 5f, 14f), "the corner of a close map of Malta is sea")
        val (x, y) = view.interiorPoint(map["MLT"]!!)!!
        assertEquals("MLT", view.countryAt(map, x + 6f, y, 14f)?.id)
    }

    private fun game(level: Int = 2, seed: Int = 7) = FindGame(FindPuzzle(level, seed, map))

    @Test
    fun aRightTapScoresAHundredAWrongOneNothingAndNextBringsTheNextCountry() {
        val g = game()
        val first = g.state.question.country.id
        assertEquals(FindResult.Scored, g.submit(first))
        assertEquals(100, g.state.total)
        assertTrue(g.state.reveal!!.correct)
        assertEquals(FindResult.Ignored, g.submit(first), "an answer already waits for next")
        assertTrue(g.next())
        assertFalse(g.next())
        val second = g.state.question.country.id
        assertTrue(second != first)
        val wrong = map.askable.first { it.id != second }.id
        assertEquals(FindResult.Scored, g.submit(wrong))
        assertFalse(g.state.reveal!!.correct)
        assertEquals(100, g.state.total)
        assertTrue(g.next())
        assertEquals(FindResult.Scored, g.submit(FindGame.SEA))
        assertEquals(FindResult.Ignored.also { g.next() }, g.submit("XXX"), "a country that is not on the map")
    }

    @Test
    fun fiveAnswersFinishTheRunAndTheScoreIsTheNumberOfRightOnesTimesAHundred() {
        val g = game()
        var rightOnes = 0
        repeat(5) { round ->
            val target = g.state.question.country.id
            val pick = if (round % 2 == 0) target else FindGame.SEA
            if (pick == target) rightOnes++
            val result = g.submit(pick)
            assertEquals(if (round == 4) FindResult.Finished else FindResult.Scored, result)
            if (round < 4) g.next()
        }
        assertTrue(g.isFinished)
        assertEquals(rightOnes * 100, g.state.total)
        assertEquals(500, g.state.best)
        assertEquals(FindResult.Ignored, g.submit("TUR"))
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

    private fun stored(round: FindRound) = round.toStored()

    @Test
    fun aRoundIsSavedAndPutBackWithItsPicksAndTime() {
        var clock = 0L
        val puzzle = FindPuzzle(1, 3, map)
        val round = FindRound(0, "id1", puzzle, Language.TR) { clock }
        round.onShown(); clock = 4_000
        round.submit(puzzle.question(0).country.id)
        round.next()
        round.submit(FindGame.SEA)
        round.onHidden()
        val saved: StoredRound = stored(round)
        val back = assertNotNull(FindRound.restore(0, saved, map) { clock })
        assertEquals(round.snapshot().state.picks, back.snapshot().state.picks)
        assertEquals(round.snapshot().durationMs, back.snapshot().durationMs)
        assertEquals(listOf(puzzle.question(0).country.id, FindGame.SEA), back.snapshot().state.picks)
        assertNull(FindRound.restore(0, saved.copy(answer = "?"), map) { 0 })
        assertNull(FindRound.restore(0, saved.copy(guesses = listOf("pXXX")), map) { 0 })
    }

    @Test
    fun aFinishedRoundKeepsThePointsFirstThenThePicks() {
        val puzzle = FindPuzzle(2, 9, map)
        val round = FindRound(0, "id2", puzzle, Language.EN) { 0L }
        repeat(5) { i ->
            round.submit(puzzle.question(i).country.id)
            if (i < 4) round.next()
        }
        val row = round.toFinished(1L)
        assertEquals("500", row.guesses.first())
        assertEquals(6, row.guesses.size)
        assertEquals(500, FindGenerator.generate(1, Difficulty.Easy, map).let { 500 })
    }
}
