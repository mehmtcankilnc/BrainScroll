package com.mehmtcan.brainscroll.game.exitpath

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.guide.GuideReason
import com.mehmtcan.brainscroll.game.moveCount
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.Outcome
import com.mehmtcan.brainscroll.stats.computeExitStats
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ExitGameTest {
    private fun run(level: Int = 2, seed: Int = 4242) = ExitPuzzle(level, seed)

    @Test
    fun everyBoxFollowsTheShapeOfItsLevelAndLeavesByAClearHole() {
        for (level in 1..3) for (seed in 0 until 120) {
            val p = run(level, seed)
            val shape = p.shape
            for (round in 0 until p.rounds) {
                val q = p.question(round)
                assertTrue(q.answer in 0 until p.holes, "$level $seed $round")
                assertTrue(q.bumpers.size <= shape.bumpers)
                assertTrue(q.bumperHits in shape.minHits..shape.maxHits, "$level $seed $round hits ${q.bumperHits}")
                assertTrue(q.bounces <= shape.maxBounces, "$level $seed $round bounces ${q.bounces}")
                val end = q.path.last()
                assertEquals(ExitPuzzle.BOX_LENGTH, end.x, 1e-9, "the path ends on the far wall")
                assertEquals(q.answer, (end.y * p.holes).toInt(), "the hole is where the path ends")
                val inHole = end.y * p.holes - (end.y * p.holes).toInt()
                assertTrue(inHole in 0.18..0.82, "a clear hole, not a border: $inHole")
                assertTrue(q.path.all { it.y in -1e-9..1.0 + 1e-9 && it.x in -1e-9..ExitPuzzle.BOX_LENGTH + 1e-9 }, "the path stays in the box")
                assertEquals(q, ExitPuzzle(level, seed).question(round), "the same run shows the same boxes")
            }
        }
    }

    @Test
    fun theLevelsGetHarder() {
        fun hits(level: Int) = (0 until 60).sumOf { s -> run(level, s).question(0).bumperHits }
        assertTrue(hits(1) < hits(2) && hits(2) < hits(3), "more bars hit on harder levels")
        for (level in 1..3) assertEquals(5, run(level).rounds)
        for (d in Difficulty.entries) assertEquals(d.ordinal + 1, ExitGenerator.generate(7, d).level)
    }

    @Test
    fun everyLevelMakesARunQuickly() {
        for (level in 1..3) {
            val started = kotlin.time.TimeSource.Monotonic.markNow()
            for (seed in 0 until 40) { val p = run(level, seed); repeat(p.rounds) { p.question(it) } }
            val ms = started.elapsedNow().inWholeMilliseconds
            assertTrue(ms < 3_000, "level $level: 40 runs took $ms ms")
        }
    }

    @Test
    fun theGameHasLevelsToChooseOnTheEditScreen() {
        assertTrue(GameKind.ExitPath in com.mehmtcan.brainscroll.game.LEVELLED_GAMES)
    }

    @Test
    fun theRunIsSavedAndReadBackInAFewCharacters() {
        for (d in Difficulty.entries) for (seed in 0 until 50) {
            val p = ExitGenerator.generate(seed, d)
            assertTrue(p.encode().length <= 8, p.encode())
            assertEquals(p, ExitPuzzle.decode(p.encode()))
        }
        assertNull(ExitPuzzle.decode(""))
        assertNull(ExitPuzzle.decode("9abc"))
        assertNull(ExitPuzzle.decode("1"))
        assertTrue(runCatching { ExitPuzzle(0, 1) }.isFailure)
        assertTrue(runCatching { ExitPuzzle(2, -1) }.isFailure)
    }

    @Test
    fun aRightPickScoresAHundredAWrongOneNothingAndNextBringsTheNextBox() {
        val p = run()
        val game = ExitGame(p)
        val answer = p.question(0).answer
        assertEquals(ExitResult.Ignored, game.submit(-1))
        assertEquals(ExitResult.Ignored, game.submit(p.holes))
        assertEquals(ExitResult.Scored, game.submit(answer))
        assertTrue(assertNotNull(game.state.reveal).correct)
        assertEquals(100, game.state.total)
        assertEquals(ExitResult.Ignored, game.submit(answer), "the answer waits for next")
        assertTrue(game.next())
        assertFalse(game.next())
        val wrong = (p.question(1).answer + 1) % p.holes
        assertEquals(ExitResult.Scored, game.submit(wrong))
        assertFalse(assertNotNull(game.state.reveal).correct)
        assertEquals(100, game.state.total, "a wrong pick adds nothing")
        assertEquals(listOf(true, false), game.state.rights)
    }

    @Test
    fun theFifthAnswerEndsTheRunAndAPerfectRunIsFiveHundred() {
        val p = run(3)
        val game = ExitGame(p)
        repeat(5) { r ->
            val result = game.submit(p.question(r).answer)
            if (r < 4) { assertEquals(ExitResult.Scored, result); game.next() } else assertEquals(ExitResult.Finished, result)
        }
        assertTrue(game.isFinished)
        assertEquals(500, game.state.total)
        assertEquals(500, game.state.best)
        assertEquals(ExitResult.Ignored, game.submit(1))
        assertFalse(game.restart(game.freshPuzzle()), "a finished run stays as it is")
    }

    @Test
    fun startingOverGivesOtherBoxesAndNeedsSomethingToStartOver() {
        val game = ExitGame(run())
        assertFalse(game.restart(game.freshPuzzle()), "nothing was answered")
        game.submit(2)
        val before = game.puzzle
        assertTrue(game.restart(game.freshPuzzle()))
        assertTrue(game.puzzle != before)
        assertTrue(game.state.picks.isEmpty())
        assertNull(game.state.reveal)
    }

    @Test
    fun aSavedRunComesBack() {
        val game = ExitGame(run(3))
        assertTrue(game.restore(listOf(1, 4)))
        assertEquals(listOf(1, 4), game.state.picks)
        assertFalse(game.restore(listOf(1, 2, 3, 4, 0)), "a full run is not a run in the middle")
        assertFalse(game.restore(listOf(9)), "a hole that does not exist")
    }

    @Test
    fun theRoundSavesItsRunAndComesBackWithTheTimeAndTheAssist() {
        var clock = 1_000L
        val round = ExitRound(0, "x1", run(), Language.EN) { clock }
        assertTrue(round.isUntouched)
        round.onShown()
        clock += 4_000
        round.submit(2)
        round.next()
        round.markAssisted()
        round.onHidden()
        assertFalse(round.isUntouched)
        val stored = round.toStored()
        assertEquals(GameKind.ExitPath, stored.game)
        assertEquals(listOf("p2"), stored.guesses)
        val back = assertNotNull(ExitRound.restore(3, stored) { clock })
        assertEquals(4_000L, back.snapshot().durationMs)
        assertEquals(listOf(2), back.snapshot().state.picks)
        assertTrue(back.assisted)
        assertNull(ExitRound.restore(0, stored.copy(answer = "")) { 0L })
        assertNull(ExitRound.restore(0, stored.copy(guesses = listOf("q1"))) { 0L })
    }

    @Test
    fun theFinishedRowKeepsThePointsFirstAndTheStatsTakeTheBestRun() {
        fun finished(correct: Int): com.mehmtcan.brainscroll.game.wordle.FinishedRound {
            val p = run(2, 9 + correct)
            val round = ExitRound(0, "r$correct", p, Language.EN)
            repeat(5) { r ->
                val answer = p.question(r).answer
                round.submit(if (r < correct) answer else (answer + 1) % p.holes)
                round.next()
            }
            return round.toFinished(1L)
        }
        val low = finished(2)
        val high = finished(4)
        assertEquals(Outcome.WON, low.outcome)
        assertEquals("200", low.guesses.first())
        assertEquals(200, low.moveCount)
        assertEquals(400, high.moveCount)
        val stats = computeExitStats(listOf(low, high))
        assertEquals(2, stats.played)
        assertEquals(400, stats.bestScore)
        assertNull(computeExitStats(emptyList()).bestScore)
    }

    @Test
    fun theGuideShowsOneMoreStretchEachTimeAndNeverMoreThanThePathHas() {
        for (level in 1..3) for (seed in 0 until 30) {
            val p = run(level, seed)
            val round = ExitRound(0, "g$level$seed", p, Language.EN)
            val q = p.question(0)
            val legs = q.path.size - 1
            val first = if (p.shape.firstLeg) 1 else 0
            assertEquals(first, round.snapshot().state.shownLegs, "the easy level starts with its first stretch")
            for (hint in first until legs) {
                val step = assertNotNull(round.guideTask()).invoke()
                assertNotNull(step)
                assertEquals(GuideReason.ExitLeg, step.reason)
                assertEquals(hint, step.numbers[1], "the stretch the step is about")
                assertEquals(q.answer + 1, step.numbers[0])
                val expected = when {
                    hint == legs - 1 -> 2
                    q.barBounces[hint] -> 0
                    else -> 1
                }
                assertEquals(expected, step.rule, "the stretch ends on a bar (0), a wall (1) or the hole (2)")
                val before = round.snapshot().withoutClock()
                round.onGuideGiven()
                assertEquals(hint + 1, round.snapshot().state.shownLegs)
                assertTrue(round.snapshot().withoutClock() != before, "the page changes, so the next ask is a new step")
            }
            assertNull(round.guideTask(), "all of the way is shown: nothing left to say")
        }
    }

    @Test
    fun theGuideKeepsAskingAndIsGoneOnceTheBoxIsAnswered() {
        val round = ExitRound(0, "ga", run(), Language.EN)
        assertTrue(round.guideAdvances)
        round.onGuideGiven()
        round.submit(0)
        assertNull(round.guideTask(), "an answered box has no step")
        assertEquals(round.snapshot().state.question.path.size - 1, round.snapshot().state.shownLegs, "an answered box shows all of its way")
    }

    @Test
    fun theStretchesTheGuideGaveAreSavedAndComeBack() {
        val round = ExitRound(0, "gs", run(2, 5), Language.EN)
        round.onGuideGiven()
        round.submit(1)
        round.next()
        round.onGuideGiven()
        if (round.snapshot().state.shownLegs < round.snapshot().state.question.path.size - 1) round.onGuideGiven()
        val stored = round.toStored()
        assertTrue(stored.guesses.any { it.startsWith("h") }, stored.guesses.toString())
        val back = assertNotNull(ExitRound.restore(0, stored) { 0L })
        assertEquals(round.snapshot().state.shownLegs, back.snapshot().state.shownLegs)
        assertEquals(round.snapshot().state.hintLegs, back.snapshot().state.hintLegs)
        assertNull(ExitRound.restore(0, stored.copy(guesses = listOf("h0"))) { 0L })
        assertNull(ExitRound.restore(0, stored.copy(guesses = listOf("h9:1"))) { 0L })
    }
}
