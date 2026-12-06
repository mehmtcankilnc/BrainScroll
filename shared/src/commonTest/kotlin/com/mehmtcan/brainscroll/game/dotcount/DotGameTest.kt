package com.mehmtcan.brainscroll.game.dotcount

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.moveCount
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.Outcome
import com.mehmtcan.brainscroll.stats.computeDotStats
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DotGameTest {
    private fun run(level: Int = 2, seed: Int = 4242) = DotPuzzle(level, seed)

    @Test
    fun everyPictureHasItsCountInRangeAndNoDotTouchesAnother() {
        for (level in 1..3) for (seed in 0 until 40) {
            val p = run(level, seed)
            for (round in 0 until p.rounds) {
                val q = p.question(round)
                assertTrue(q.count in p.shape.minDots..p.shape.maxDots, "$level $seed $round ${q.count}")
                assertEquals(q.count, q.dots.size)
                for (i in q.dots.indices) {
                    val a = q.dots[i]
                    assertTrue(a.x in DotPuzzle.MARGIN..DotQuestion.SPAN - DotPuzzle.MARGIN && a.y in DotPuzzle.MARGIN..DotQuestion.SPAN - DotPuzzle.MARGIN)
                    for (j in 0 until i) {
                        val b = q.dots[j]
                        val d2 = (a.x - b.x) * (a.x - b.x) + (a.y - b.y) * (a.y - b.y)
                        assertTrue(d2 >= DotPuzzle.MIN_DISTANCE * DotPuzzle.MIN_DISTANCE, "dots $i and $j touch at level $level seed $seed")
                    }
                }
                assertEquals(q, DotPuzzle(level, seed).question(round), "the same run shows the same pictures")
            }
        }
    }

    @Test
    fun twoPicturesInARunNeverHaveNearlyTheSameCount() {
        for (level in 1..3) for (seed in 0 until 200) {
            val p = run(level, seed)
            for (round in 1 until p.rounds) {
                assertTrue(kotlin.math.abs(p.question(round).count - p.question(round - 1).count) >= DotPuzzle.MIN_GAP, "$level $seed $round")
            }
        }
    }

    @Test
    fun theLevelsHaveTheShapesTheyAreMeantFor() {
        assertEquals(3_000, run(1).shape.showMs)
        assertEquals(500, run(3).shape.showMs)
        assertEquals(10..20, run(1).shape.minDots..run(1).shape.maxDots)
        assertEquals(40..80, run(3).shape.minDots..run(3).shape.maxDots)
        for (level in 1..3) assertEquals(5, run(level).rounds)
        for (d in Difficulty.entries) assertEquals(d.ordinal + 1, DotGenerator.generate(7, d).level)
    }

    @Test
    fun theScoreFallsWithTheRelativeErrorAndNeverGoesUp() {
        assertEquals(100, DotScore.of(20, 20, 40))
        assertEquals(50, DotScore.of(24, 20, 40), "20 percent off is half of 40 percent")
        assertEquals(0, DotScore.of(28, 20, 40))
        assertEquals(0, DotScore.of(200, 20, 40))
        assertEquals(DotScore.of(16, 20, 40), DotScore.of(24, 20, 40), "too few and too many are the same")
        assertTrue((20..60).all { DotScore.of(it, 20, 40) >= DotScore.of(it + 1, 20, 40) })
    }

    @Test
    fun theRunIsSavedAndReadBackInAFewCharacters() {
        for (d in Difficulty.entries) for (seed in 0 until 50) {
            val p = DotGenerator.generate(seed, d)
            assertTrue(p.encode().length <= 8, p.encode())
            assertEquals(p, DotPuzzle.decode(p.encode()))
        }
        assertNull(DotPuzzle.decode(""))
        assertNull(DotPuzzle.decode("9abc"))
        assertNull(DotPuzzle.decode("1"))
        assertTrue(runCatching { DotPuzzle(0, 1) }.isFailure)
        assertTrue(runCatching { DotPuzzle(2, -1) }.isFailure)
    }

    @Test
    fun aGuessNeedsStartAndNextBringsTheNextPicture() {
        val p = run()
        val game = DotGame(p)
        assertEquals(DotResult.Ignored, game.submit(20), "not started")
        assertTrue(game.start())
        assertFalse(game.start())
        assertEquals(1, game.state.showToken)
        val first = p.question(0).count
        assertEquals(DotResult.Scored, game.submit(first + 4))
        val reveal = assertNotNull(game.state.reveal)
        assertEquals(first, reveal.question.count)
        assertEquals(DotScore.of(first + 4, first, 40), reveal.score)
        assertEquals(DotResult.Ignored, game.submit(first), "the answer waits for next")
        assertTrue(game.next())
        assertEquals(2, game.state.showToken)
        assertFalse(game.next())
        assertEquals(DotResult.Ignored, game.submit(0))
        assertEquals(DotResult.Ignored, game.submit(1000))
    }

    @Test
    fun theFifthGuessEndsTheRunAndAPerfectRunIsFiveHundred() {
        val p = run(3)
        val game = DotGame(p)
        game.start()
        repeat(5) { r ->
            val result = game.submit(p.question(r).count)
            if (r < 4) { assertEquals(DotResult.Scored, result); game.next() } else assertEquals(DotResult.Finished, result)
        }
        assertTrue(game.isFinished)
        assertEquals(500, game.state.total)
        assertEquals(500, game.state.best)
        assertEquals(DotResult.Ignored, game.submit(10))
        assertFalse(game.restart(game.freshPuzzle()), "a finished run stays as it is")
    }

    @Test
    fun startingOverGivesOtherPicturesAndStartsFromNothing() {
        val game = DotGame(run())
        assertFalse(game.restart(game.freshPuzzle()), "nothing was started")
        game.start()
        val before = game.puzzle
        assertTrue(game.restart(game.freshPuzzle()))
        assertTrue(game.puzzle != before)
        assertFalse(game.state.started)
        assertTrue(game.state.guesses.isEmpty())
    }

    @Test
    fun aSavedRunComesBackWithoutShowingTheDotsAgain() {
        val game = DotGame(run(3))
        assertTrue(game.restore(listOf(40, 55), true))
        assertEquals(listOf(40, 55), game.state.guesses)
        assertEquals(0, game.state.showToken, "nothing is shown on its own")
        assertEquals(DotResult.Scored, game.submit(60))
        assertFalse(DotGame(run(3)).restore(listOf(1, 2, 3, 4, 5), true))
        assertFalse(DotGame(run(3)).restore(listOf(10), false))
        assertFalse(DotGame(run(3)).restore(listOf(0), true))
        assertFalse(DotGame(run(3)).restore(listOf(1000), true))
    }

    @Test
    fun theRoundIsSavedAndRestoredInTheMiddleOfARun() {
        val clock = longArrayOf(0)
        val p = run()
        val round = DotRound(3, "d1", p, Language.EN) { clock[0] }
        round.onShown()
        assertTrue(round.isUntouched)
        round.start()
        round.submit(p.question(0).count + 2)
        round.next()
        clock[0] = 7_000
        round.onHidden()
        val stored = round.toStored()
        assertEquals(listOf("g${p.question(0).count + 2}", "s1"), stored.guesses)
        assertEquals(GameKind.DotCount, stored.game)
        val back = assertNotNull(DotRound.restore(3, stored, { clock[0] }))
        val snapshot = back.snapshot() as DotSnapshot
        assertEquals(listOf(p.question(0).count + 2), snapshot.state.guesses)
        assertEquals(7_000L, snapshot.durationMs)
        assertFalse(back.isUntouched)
        assertNull(DotRound.restore(3, stored.copy(guesses = listOf("zzz")), { 0L }))
        assertNull(DotRound.restore(3, stored.copy(answer = "?"), { 0L }))
        assertNull(DotRound.restore(3, stored.copy(guesses = listOf("g5", "g5", "g5", "g5", "g5", "s1")), { 0L }))
    }

    @Test
    fun aFinishedRunKeepsThePointsFirstAndRanksByThem() {
        val p = run(1)
        val round = DotRound(0, "d2", p, Language.EN) { 0L }
        round.start()
        repeat(5) { r ->
            round.submit(p.question(r).count)
            round.next()
        }
        assertTrue(round.isFinished)
        val finished = round.toFinished(1_000)
        assertEquals(Outcome.WON, finished.outcome)
        assertEquals(GameKind.DotCount, finished.game)
        assertEquals("500", finished.guesses.first())
        assertEquals(6, finished.guesses.size)
        assertEquals(500, finished.moveCount)
        assertEquals(500, computeDotStats(listOf(finished)).bestScore)
        assertEquals(1, computeDotStats(listOf(finished)).played)
        assertNull(computeDotStats(emptyList()).bestScore)
    }

    @Test
    fun theGuideIsNotOnOnPurpose() {
        assertNull(DotRound(0, "d3", run(2), Language.EN) { 0L }.guideTask())
    }
}
