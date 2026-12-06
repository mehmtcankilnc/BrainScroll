package com.mehmtcan.brainscroll.game.whichcountry

import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.guide.GuideReason
import com.mehmtcan.brainscroll.game.findcountry.TestWorldMap
import com.mehmtcan.brainscroll.game.wordle.Language
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Find the capital: the run of which country with the capitals as the four choices. */
class FindCapitalGameTest {
    private val map = TestWorldMap

    @Test
    fun everyLevelHasEnoughCountriesWithACapital() {
        for (level in 1..3) {
            val pool = WhichPuzzle.pool(map, level, capital = true)
            assertTrue(pool.size >= 15, "level $level has ${pool.size} countries")
            assertTrue(pool.all { it.capitals != null && it.silhouette && it.askable })
        }
    }

    @Test
    fun theCapitalsAreKnownInSevenLanguagesAndNoTwoCountriesShareOne() {
        val withCapital = map.askable.filter { it.capitals != null }
        assertTrue(withCapital.size >= 170, "${withCapital.size} countries have a capital")
        for (language in Language.entries) {
            val names = withCapital.map { it.capital(language) }
            assertTrue(names.all { !it.isNullOrBlank() && '|' !in it }, "$language has an empty name")
            val twice = names.groupBy { it }.filterValues { it.size > 1 }.keys
            assertTrue(twice.isEmpty(), "$language: two countries with the capital $twice")
        }
    }

    @Test
    fun theCapitalsAreTheRightOnesForCountriesTheOldFileGotWrong() {
        fun capital(id: String) = map[id]!!.capital(Language.EN)
        assertEquals("Ankara", capital("TUR"))
        assertEquals("Dodoma", capital("TZA"))
        assertEquals("Porto-Novo", capital("BEN"))
        assertEquals("Astana", capital("KAZ"))
        assertEquals("Juba", capital("SDS"))
        assertEquals("Roma", map["ITA"]!!.capital(Language.TR))
        for (id in listOf("ZAF", "BOL", "CIV", "LKA", "SWZ")) assertNull(map[id]?.capitals, "$id has more than one capital")
    }

    @Test
    fun everyQuestionHasFourDifferentCapitalsInEveryLanguageWithTheRightOneAmongThem() {
        for (level in 1..3) for (seed in 0 until 40) {
            val puzzle = WhichPuzzle(level, seed, map, capital = true)
            for (r in 0 until puzzle.rounds) {
                val q = puzzle.question(r)
                assertTrue(q.options.all { it.capitals != null }, "level $level seed $seed round $r offers a country without a capital")
                assertEquals(1, q.options.count { it.id == q.country.id })
                for (language in Language.entries) {
                    assertEquals(4, q.options.map { puzzle.label(it, language) }.toSet().size, "${q.country.id} in $language")
                }
            }
        }
    }

    @Test
    fun aRunAsksCountriesNotTheCountryRunsAndAnAnswerStillScoresAHundred() {
        val capitalRun = WhichPuzzle(2, 11, map, capital = true)
        val q = capitalRun.question(0)
        assertEquals(q.country.capital(Language.EN), capitalRun.label(q.country, Language.EN))
        val countryRun = WhichPuzzle(2, 11, map)
        assertEquals(q.country.name(Language.EN), countryRun.label(q.country, Language.EN))
        val game = WhichGame(capitalRun)
        game.submit(q.country.id)
        assertEquals(100, game.state.total)
        assertTrue(game.freshPuzzle().capital, "a run started over is still a capital run")
    }

    @Test
    fun aCapitalRoundIsItsOwnGameSavedAndPutBack() {
        val puzzle = WhichPuzzle(1, 4, map, capital = true)
        val round = WhichRound(0, "c1", puzzle, Language.TR) { 0L }
        assertEquals(GameKind.FindCapital, round.kind)
        assertEquals(GameKind.FindCapital, round.snapshot().kind)
        round.submit(puzzle.question(0).country.id)
        val saved = round.toStored()
        assertEquals(GameKind.FindCapital, saved.game)
        val back = assertNotNull(WhichRound.restore(0, saved, map) { 0L })
        assertEquals(GameKind.FindCapital, back.kind)
        assertTrue(back.snapshot().state.puzzle.capital)
        assertEquals(GameKind.FindCapital, round.toFinished(1L).game)
        // The same text read as a country run is a country run (its four names may differ, so only the kind is checked).
        assertTrue(!assertNotNull(WhichPuzzle.decode(saved.answer, map)).capital)
    }

    @Test
    fun theGuideNamesTheCountryThenStrikesTwoWrongCapitalsThenShowsTheRightOne() {
        val puzzle = WhichPuzzle(2, 5, map, capital = true)
        val round = WhichRound(0, "g", puzzle, Language.EN) { 0L }
        val q = puzzle.question(0)
        val wrong = q.options.filter { it.id != q.country.id }
        val first = assertNotNull(round.guideTask()?.invoke())
        assertEquals(GuideReason.WhichCountryName, first.reason)
        assertEquals(q.country.name(Language.EN), first.text)
        assertTrue(!round.snapshot().state.countryShown)
        round.onGuideGiven()
        assertTrue(round.snapshot().state.countryShown)
        assertTrue(round.snapshot().state.eliminated.isEmpty(), "naming the country strikes nothing")
        for (k in 0 until 2) {
            val step = assertNotNull(round.guideTask()?.invoke())
            assertEquals(GuideReason.WhichEliminate, step.reason)
            assertEquals(wrong[k].capital(Language.EN), step.text, "the guide names the capital, not the country")
            round.onGuideGiven()
            assertEquals(wrong.take(k + 1).map { it.id }, round.snapshot().state.eliminated)
        }
        assertTrue(!round.snapshot().state.answerShown)
        val last = assertNotNull(round.guideTask()?.invoke())
        assertEquals(GuideReason.WhichAnswer, last.reason)
        assertEquals(q.country.capital(Language.EN), last.text)
        round.onGuideGiven()
        assertTrue(round.snapshot().state.answerShown)
        assertNull(round.guideTask(), "no fifth hint")
        val back = assertNotNull(WhichRound.restore(0, round.toStored(), map) { 0L })
        assertEquals(4, back.snapshot().state.hints)
        assertTrue(back.snapshot().state.countryShown)
    }
}
