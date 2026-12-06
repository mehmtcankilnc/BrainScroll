package com.mehmtcan.brainscroll.game.fillratio

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.GameLevels
import com.mehmtcan.brainscroll.game.moveCount
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.Outcome
import com.mehmtcan.brainscroll.stats.computeFillStats
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FillGameTest {
    private fun run(level: Int = 2, seed: Int = 4242) = FillPuzzle(level, seed)

    @Test
    fun everyPictureIsInRangeOfTheLevelsShapeAndGridsHoldExactlyThePercent() {
        for (level in 1..3) for (seed in 0 until 80) {
            val p = run(level, seed)
            for (round in 0 until p.rounds) {
                val q = p.question(round)
                assertTrue(q.percent in FillPuzzle.MIN_PERCENT..FillPuzzle.MAX_PERCENT, "$level $seed $round ${q.percent}")
                assertEquals(0, q.percent % p.shape.step, "the step of the level")
                assertTrue(q.kind in p.shape.kinds)
                if (q.kind == GameLevels.FillKind.Grid) {
                    assertEquals(q.percent, q.cells.size, "a grid of 100 cells has as many full ones as the percent")
                    assertTrue(q.cells.all { it in 0 until FillQuestion.GRID_CELLS })
                } else assertTrue(q.cells.isEmpty())
                assertEquals(q, FillPuzzle(level, seed).question(round), "the same run shows the same pictures")
            }
        }
    }

    @Test
    fun twoPicturesInARunDifferInPercentAndLook() {
        for (level in 1..3) for (seed in 0 until 200) {
            val p = run(level, seed)
            for (round in 1 until p.rounds) {
                assertTrue(kotlin.math.abs(p.question(round).percent - p.question(round - 1).percent) >= FillPuzzle.MIN_GAP, "$level $seed $round")
                assertTrue(p.question(round).kind != p.question(round - 1).kind, "$level $seed $round: the same look twice")
            }
        }
    }

    @Test
    fun theLevelsHaveTheShapesTheyAreMeantFor() {
        assertEquals(5, run(1).shape.step)
        assertEquals(1, run(3).shape.step)
        assertTrue(GameLevels.FillKind.Grid in run(3).shape.kinds)
        assertFalse(GameLevels.FillKind.Grid in run(1).shape.kinds)
        for (level in 1..3) assertEquals(5, run(level).rounds)
        assertTrue(run(1).shape.forgivePoints > run(3).shape.forgivePoints, "harder levels forgive less")
        for (d in Difficulty.entries) assertEquals(d.ordinal + 1, FillGenerator.generate(7, d).level)
    }

    @Test
    fun theGameHasLevelsToChooseOnTheEditScreen() {
        assertTrue(GameKind.FillRatio in com.mehmtcan.brainscroll.game.LEVELLED_GAMES)
        assertTrue(GameKind.DotCount in com.mehmtcan.brainscroll.game.LEVELLED_GAMES)
        assertTrue(GameKind.AngleSense in com.mehmtcan.brainscroll.game.LEVELLED_GAMES)
    }

    @Test
    fun theScoreFallsFromAHundredToNothingAndNeverGoesUp() {
        assertEquals(100, FillScore.of(0, 12))
        assertEquals(50, FillScore.of(6, 12))
        assertEquals(0, FillScore.of(12, 12))
        assertEquals(0, FillScore.of(60, 12))
        assertTrue((0 until 20).all { FillScore.of(it, 12) >= FillScore.of(it + 1, 12) })
    }

    @Test
    fun theRunIsSavedAndReadBackInAFewCharacters() {
        for (d in Difficulty.entries) for (seed in 0 until 50) {
            val p = FillGenerator.generate(seed, d)
            assertTrue(p.encode().length <= 8, p.encode())
            assertEquals(p, FillPuzzle.decode(p.encode()))
        }
        assertNull(FillPuzzle.decode(""))
        assertNull(FillPuzzle.decode("9abc"))
        assertNull(FillPuzzle.decode("1"))
        assertTrue(runCatching { FillPuzzle(0, 1) }.isFailure)
        assertTrue(runCatching { FillPuzzle(2, -1) }.isFailure)
    }

    @Test
    fun aGuessIsScoredNextBringsTheNextPictureAndBadNumbersAreIgnored() {
        val p = run()
        val game = FillGame(p)
        val first = p.question(0).percent
        assertEquals(FillResult.Ignored, game.submit(-1))
        assertEquals(FillResult.Ignored, game.submit(101))
        assertEquals(FillResult.Scored, game.submit(first + 4))
        val reveal = assertNotNull(game.state.reveal)
        assertEquals(first, reveal.question.percent)
        assertEquals(4, reveal.error)
        assertEquals(FillScore.of(4, p.shape.forgivePoints), reveal.score)
        assertEquals(FillResult.Ignored, game.submit(first), "the answer waits for next")
        assertTrue(game.next())
        assertFalse(game.next())
        assertEquals(1, game.state.guesses.size)
        assertEquals(p.question(1), game.state.question)
    }

    @Test
    fun theFifthGuessEndsTheRunAndAPerfectRunIsFiveHundred() {
        val p = run(3)
        val game = FillGame(p)
        repeat(5) { r ->
            val result = game.submit(p.question(r).percent)
            if (r < 4) { assertEquals(FillResult.Scored, result); game.next() } else assertEquals(FillResult.Finished, result)
        }
        assertTrue(game.isFinished)
        assertEquals(500, game.state.total)
        assertEquals(500, game.state.best)
        assertEquals(FillResult.Ignored, game.submit(10))
        assertFalse(game.restart(game.freshPuzzle()), "a finished run stays as it is")
    }

    @Test
    fun startingOverGivesOtherPicturesAndNeedsSomethingToStartOver() {
        val game = FillGame(run())
        assertFalse(game.restart(game.freshPuzzle()), "nothing was guessed")
        game.submit(50)
        val before = game.puzzle
        assertTrue(game.restart(game.freshPuzzle()))
        assertTrue(game.puzzle != before)
        assertTrue(game.state.guesses.isEmpty())
        assertNull(game.state.reveal)
    }

    @Test
    fun aSavedRunComesBack() {
        val game = FillGame(run(3))
        assertTrue(game.restore(listOf(40, 55)))
        assertEquals(listOf(40, 55), game.state.guesses)
        assertEquals(FillResult.Scored, game.submit(60))
        assertFalse(FillGame(run(3)).restore(listOf(1, 2, 3, 4, 5)), "a full run would have been over")
        assertFalse(FillGame(run(3)).restore(listOf(101)))
        assertFalse(FillGame(run(3)).restore(listOf(-1)))
    }

    @Test
    fun theRoundIsSavedAndRestoredInTheMiddleOfARun() {
        val clock = longArrayOf(0)
        val p = run()
        val round = FillRound(3, "f1", p, Language.EN) { clock[0] }
        round.onShown()
        assertTrue(round.isUntouched)
        round.submit(p.question(0).percent + 2)
        round.next()
        clock[0] = 7_000
        round.onHidden()
        val stored = round.toStored()
        assertEquals(listOf("g${p.question(0).percent + 2}"), stored.guesses)
        assertEquals(GameKind.FillRatio, stored.game)
        val back = assertNotNull(FillRound.restore(3, stored, { clock[0] }))
        val snapshot = back.snapshot() as FillSnapshot
        assertEquals(listOf(p.question(0).percent + 2), snapshot.state.guesses)
        assertEquals(7_000L, snapshot.durationMs)
        assertFalse(back.isUntouched)
        assertNull(FillRound.restore(3, stored.copy(guesses = listOf("zzz")), { 0L }))
        assertNull(FillRound.restore(3, stored.copy(answer = "?"), { 0L }))
        assertNull(FillRound.restore(3, stored.copy(guesses = listOf("g5", "g5", "g5", "g5", "g5")), { 0L }))
    }

    @Test
    fun aFinishedRunKeepsThePointsFirstAndRanksByThem() {
        val p = run(1)
        val round = FillRound(0, "f2", p, Language.EN) { 0L }
        repeat(5) { r ->
            round.submit(p.question(r).percent)
            round.next()
        }
        assertTrue(round.isFinished)
        val finished = round.toFinished(1_000)
        assertEquals(Outcome.WON, finished.outcome)
        assertEquals(GameKind.FillRatio, finished.game)
        assertEquals("500", finished.guesses.first())
        assertEquals(6, finished.guesses.size)
        assertEquals(500, finished.moveCount)
        assertEquals(500, computeFillStats(listOf(finished)).bestScore)
        assertEquals(1, computeFillStats(listOf(finished)).played)
        assertNull(computeFillStats(emptyList()).bestScore)
    }

    @Test
    fun theGuideIsNotOnOnPurpose() {
        assertNull(FillRound(0, "f3", run(2), Language.EN) { 0L }.guideTask())
    }
}
