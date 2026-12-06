package com.mehmtcan.brainscroll.game.anglesense

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.moveCount
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.Outcome
import com.mehmtcan.brainscroll.stats.computeAngleStats
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AngleGameTest {
    private fun run(level: Int = 2, seed: Int = 4242) = AnglePuzzle(level, seed)

    @Test
    fun everyAngleIsInRangeAndOnlyDependsOnTheSeed() {
        for (level in 1..3) {
            val p = run(level)
            for (round in 0 until p.rounds) {
                val q = p.question(round)
                assertTrue(q.degrees in 10..170 || (level == 3 && q.degrees in 190..350), "$level $round ${q.degrees}")
                if (level == 1) assertEquals(0, q.degrees % 15, "easy angles are multiples of 15")
                assertEquals(q, AnglePuzzle(level, p.seed).question(round), "the same run asks the same angles")
            }
        }
        assertTrue((0 until 30).any { run(2, it).question(0).degrees != run(2, 4242).question(0).degrees }, "other seeds ask other angles")
    }

    @Test
    fun theLinesOfThePlayersCornerNeverLieAlongTheTargetsLines() {
        for (level in 1..3) for (seed in 0 until 400) {
            val p = run(level, seed)
            for (round in 0 until p.rounds) {
                val q = p.question(round)
                val targetArm = q.targetTurn + if (q.mirrored) -q.degrees else q.degrees
                val gap = AnglePuzzle.lineGap(listOf(q.targetTurn, targetArm), listOf(q.answerTurn, q.answerTurn + q.degrees, q.answerTurn - q.degrees))
                assertTrue(gap >= AnglePuzzle.MIN_LINE_GAP, "level $level seed $seed round $round: only $gap degrees apart")
            }
        }
    }

    @Test
    fun theHardLevelAlsoAsksWideAngles() {
        val all = (0 until 200).flatMap { seed -> val p = run(3, seed); (0 until p.rounds).map { p.question(it).degrees } }
        assertTrue(all.any { it > 180 }, "some are wide")
        assertTrue(all.any { it < 180 }, "some are narrow")
        assertTrue(all.none { it in 171..189 }, "none is near a straight line")
        val game = AngleGame(run(3))
        game.start()
        assertEquals(AngleResult.Scored, game.submit(300))
        assertEquals(AngleResult.Ignored, AngleGame(run(2)).also { it.start() }.submit(300))
    }

    @Test
    fun theEasyLevelNeverAsksTheSameAngleTwiceInARow() {
        for (seed in 0 until 300) {
            val p = run(1, seed)
            for (round in 1 until p.rounds) assertTrue(p.question(round).degrees != p.question(round - 1).degrees, "seed $seed round $round")
        }
    }

    @Test
    fun theLevelsHaveTheShapesTheyAreMeantFor() {
        assertEquals(0, run(1).shape.showMs, "the easy target stays on screen")
        assertEquals(2_000, run(2).shape.showMs)
        assertEquals(700, run(3).shape.showMs)
        for (level in 1..3) assertEquals(5, run(level).rounds)
        for (d in Difficulty.entries) assertEquals(d.ordinal + 1, AngleGenerator.generate(7, d).level)
    }

    @Test
    fun theScoreFallsFromAHundredToNothingAtThirtyDegrees() {
        assertEquals(100, AngleScore.of(0, 30))
        assertEquals(50, AngleScore.of(15, 30))
        assertEquals(0, AngleScore.of(30, 30))
        assertEquals(0, AngleScore.of(90, 30))
        assertTrue((0 until 30).all { AngleScore.of(it, 30) >= AngleScore.of(it + 1, 30) }, "never goes up with a bigger error")
    }

    @Test
    fun theRunIsSavedAndReadBackInAFewCharacters() {
        for (d in Difficulty.entries) for (seed in 0 until 50) {
            val p = AngleGenerator.generate(seed, d)
            assertTrue(p.encode().length <= 8, p.encode())
            assertEquals(p, AnglePuzzle.decode(p.encode()))
        }
        assertNull(AnglePuzzle.decode(""))
        assertNull(AnglePuzzle.decode("9abc"))
        assertNull(AnglePuzzle.decode("1"))
    }

    @Test
    fun aRunThatCannotBeIsRefused() {
        assertTrue(runCatching { AnglePuzzle(0, 1) }.isFailure)
        assertTrue(runCatching { AnglePuzzle(4, 1) }.isFailure)
        assertTrue(runCatching { AnglePuzzle(2, -1) }.isFailure)
    }

    @Test
    fun aGuessNeedsStartAtTheLevelsThatHideTheTarget() {
        val game = AngleGame(run(2))
        assertEquals(AngleResult.Ignored, game.submit(60), "not started")
        assertTrue(game.start())
        assertFalse(game.start(), "started already")
        assertEquals(1, game.state.showToken)
        assertEquals(AngleResult.Scored, game.submit(60))
        val easy = AngleGame(run(1))
        assertTrue(easy.state.started, "the easy target stays, so there is nothing to wait for")
        assertFalse(easy.start())
        assertEquals(AngleResult.Scored, easy.submit(60))
    }

    @Test
    fun aGuessIsScoredAndNextBringsTheNextAngle() {
        val p = run(2)
        val game = AngleGame(p)
        game.start()
        val first = p.question(0).degrees
        assertEquals(AngleResult.Scored, game.submit(first + 10))
        val reveal = assertNotNull(game.state.reveal)
        assertEquals(10, reveal.error)
        assertEquals(AngleScore.of(10, 30), reveal.score)
        assertEquals(first, reveal.question.degrees)
        assertEquals(AngleResult.Ignored, game.submit(first), "the answer waits for next")
        val token = game.state.showToken
        assertTrue(game.next())
        assertEquals(token + 1, game.state.showToken, "the target of the next angle is shown")
        assertNull(game.state.reveal)
        assertFalse(game.next(), "nothing is waiting")
        assertEquals(AngleResult.Ignored, game.submit(181))
        assertEquals(AngleResult.Ignored, game.submit(-1))
    }

    @Test
    fun theFifthGuessEndsTheRunAndSumsThePoints() {
        val p = run(3)
        val game = AngleGame(p)
        game.start()
        var expected = 0
        for (round in 0 until 5) {
            val guess = (p.question(round).degrees + round * 4).coerceAtMost(360)
            expected += AngleScore.of(kotlin.math.abs(guess - p.question(round).degrees), 30)
            val result = game.submit(guess)
            if (round < 4) {
                assertEquals(AngleResult.Scored, result)
                game.next()
            } else {
                assertEquals(AngleResult.Finished, result)
            }
        }
        assertTrue(game.isFinished)
        assertEquals(AngleStatus.Won, game.state.status)
        assertEquals(expected, game.state.total)
        assertEquals(500, game.state.best)
        assertEquals(AngleResult.Ignored, game.submit(10))
        assertFalse(game.restart(game.freshPuzzle()), "a finished run stays as it is")
    }

    @Test
    fun aPerfectRunScoresFiveHundred() {
        val p = run(1)
        val game = AngleGame(p)
        repeat(5) { round ->
            game.submit(p.question(round).degrees)
            game.next()
        }
        assertEquals(500, game.state.total)
    }

    @Test
    fun startingOverGivesOtherAnglesAndStartsFromNothing() {
        val game = AngleGame(run(2))
        assertFalse(game.restart(game.freshPuzzle()), "nothing was started")
        game.start()
        val before = game.puzzle
        assertTrue(game.restart(game.freshPuzzle()))
        assertTrue(game.puzzle != before, "other angles")
        assertFalse(game.state.started, "start has to be pressed again")
        assertTrue(game.state.errors.isEmpty())
        val easy = AngleGame(run(1))
        assertFalse(easy.restart(easy.freshPuzzle()), "an easy run that was not touched has nothing to start over")
        easy.submit(30)
        assertTrue(easy.restart(easy.freshPuzzle()))
        assertTrue(easy.state.started)
        assertTrue(easy.state.errors.isEmpty())
    }

    @Test
    fun aSavedRunComesBackWithoutShowingTheTargetAgain() {
        val game = AngleGame(run(3))
        assertTrue(game.restore(listOf(4, 12), true))
        assertEquals(listOf(4, 12), game.state.errors)
        assertTrue(game.state.started)
        assertEquals(0, game.state.showToken, "nothing is shown on its own")
        assertEquals(AngleResult.Scored, game.submit(90))
        assertFalse(AngleGame(run(3)).restore(listOf(1, 2, 3, 4, 5), true), "a full run would have been over")
        assertFalse(AngleGame(run(3)).restore(listOf(1), false), "errors with no start")
        assertFalse(AngleGame(run(3)).restore(listOf(400), true))
        assertFalse(AngleGame(run(2)).restore(listOf(200), true), "only the hardest level has errors past 180")
        assertTrue(AngleGame(run(1)).restore(listOf(3), false), "the easy level needs no start")
    }

    // --- The round of the feed ---

    @Test
    fun theRoundIsSavedAndRestoredInTheMiddleOfARun() {
        val clock = longArrayOf(0)
        val p = run(2)
        val round = AngleRound(3, "x1", p, Language.EN) { clock[0] }
        round.onShown()
        assertTrue(round.isUntouched)
        round.start()
        round.submit(p.question(0).degrees + 5)
        round.next()
        clock[0] = 7_000
        round.onHidden()
        val stored = round.toStored()
        assertEquals(listOf("e5", "s1"), stored.guesses)
        assertEquals(GameKind.AngleSense, stored.game)
        val back = assertNotNull(AngleRound.restore(3, stored, { clock[0] }))
        val state = (back.snapshot() as AngleSnapshot).state
        assertEquals(listOf(5), state.errors)
        assertTrue(state.started)
        assertEquals(7_000L, (back.snapshot() as AngleSnapshot).durationMs)
        assertFalse(back.isUntouched)
        assertNull(AngleRound.restore(3, stored.copy(guesses = listOf("zzz")), { 0L }))
        assertNull(AngleRound.restore(3, stored.copy(answer = "?"), { 0L }))
        assertNull(AngleRound.restore(3, stored.copy(guesses = listOf("e5", "e5", "e5", "e5", "e5", "s1")), { 0L }))
    }

    @Test
    fun aFinishedRunKeepsThePointsFirstAndRanksByThem() {
        val p = run(1)
        val round = AngleRound(0, "x2", p, Language.EN) { 0L }
        repeat(5) { r ->
            round.submit(p.question(r).degrees + if (r == 0) 6 else 0)
            round.next()
        }
        assertTrue(round.isFinished)
        val finished = round.toFinished(1_000)
        assertEquals(Outcome.WON, finished.outcome)
        assertEquals(GameKind.AngleSense, finished.game)
        assertEquals(listOf("480", "6", "0", "0", "0", "0"), finished.guesses)
        assertEquals(480, finished.moveCount, "the points are what the table ranks")
        assertTrue(finished.guesses.joinToString(",").length <= 256)
        assertEquals(480, computeAngleStats(listOf(finished)).bestScore)
        assertEquals(1, computeAngleStats(listOf(finished)).played)
        assertNull(computeAngleStats(emptyList()).bestScore)
    }

    @Test
    fun theGuideIsNotOnOnPurpose() {
        assertNull(AngleRound(0, "x3", run(2), Language.EN) { 0L }.guideTask())
    }
}
