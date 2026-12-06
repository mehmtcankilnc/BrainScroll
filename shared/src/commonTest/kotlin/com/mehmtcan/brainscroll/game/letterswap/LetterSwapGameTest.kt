package com.mehmtcan.brainscroll.game.letterswap

import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.Mode
import com.mehmtcan.brainscroll.game.wordle.Outcome
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The board as letters A to U, every letter once: A B C D E / F G H / I J K L M / N O P / Q R S T U (the four dots are not cells). */
private const val SOLUTION = "ABCDEFGHIJKLMNOPQRSTU"

private fun puzzle(seed: Int = 7, swaps: Int = 6) = LetterSwapPuzzle(Language.EN, SOLUTION, seed, swaps)

class LetterSwapGridTest {
    @Test
    fun theBoardHasTwentyOneCellsAndSixteenLooseOnes() {
        assertEquals(21, LetterSwapGrid.cells.size)
        assertEquals(16, LetterSwapGrid.movable.size)
        assertEquals(setOf(0, 4, 12, 20, 24), LetterSwapGrid.locked)
        assertTrue(listOf(6, 8, 16, 18).none { LetterSwapGrid.exists(it) }, "the four holes are not cells")
    }

    @Test
    fun sixWordsOfFiveCellsAndTheCrossingsAreInTwoWords() {
        assertEquals(6, LetterSwapGrid.words.size)
        assertTrue(LetterSwapGrid.words.all { it.size == 5 && it.all { cell -> LetterSwapGrid.exists(cell) } })
        assertEquals(2, LetterSwapGrid.wordsOf(12).size)
        assertEquals(2, LetterSwapGrid.wordsOf(0).size)
        assertEquals(1, LetterSwapGrid.wordsOf(1).size)
        assertEquals(1, LetterSwapGrid.wordsOf(5).size)
    }
}

class LetterSwapPuzzleTest {
    @Test
    fun theSameSeedMixesTheSameWayAndTheCornersStay() {
        val a = puzzle(seed = 11, swaps = 8)
        val b = puzzle(seed = 11, swaps = 8)
        assertEquals(a.start, b.start)
        assertNotEquals(SOLUTION, a.start)
        for (cell in LetterSwapGrid.locked) assertEquals(a.solutionBoard[cell], LetterSwapPuzzle.board(a.start)[cell], "cell $cell is fixed")
        assertEquals(SOLUTION.toList().sorted(), a.start.toList().sorted(), "the letters are the same, only moved")
    }

    @Test
    fun aBoardIsSavedAsTextAndComesBack() {
        val a = puzzle(seed = -123456, swaps = 12)
        val text = a.encode()
        assertTrue(text.length <= 32, "the server keeps 32 characters: ${text.length}")
        assertEquals(a, LetterSwapPuzzle.decode(Language.EN, text))
        assertEquals(a.start, LetterSwapPuzzle.decode(Language.EN, text)!!.start)
    }

    @Test
    fun textThatIsNotABoardIsRefused() {
        assertNull(LetterSwapPuzzle.decode(Language.EN, ""))
        assertNull(LetterSwapPuzzle.decode(Language.EN, SOLUTION))
        assertNull(LetterSwapPuzzle.decode(Language.EN, SOLUTION + "zz-0"))
        assertNull(LetterSwapPuzzle.decode(Language.EN, "1".repeat(21) + "a-1"))
        assertNull(LetterSwapPuzzle.decode(Language.EN, SOLUTION + "a-zz"))
    }

    @Test
    fun theParIsTheFewestSwapsAndNeverMoreThanTheSwapsMade() {
        for (seed in 1..40) {
            val p = puzzle(seed, swaps = 3 + seed % 10)
            assertTrue(p.par in 1..p.swaps, "seed $seed par ${p.par} swaps ${p.swaps}")
        }
    }
}

class LetterSwapSolverTest {
    private fun board(text: String) = LetterSwapPuzzle.board(text)

    private fun swapped(text: String, a: Int, b: Int): String {
        val letters = board(text)
        val keep = letters[a]
        letters[a] = letters[b]
        letters[b] = keep
        return LetterSwapPuzzle.text(letters)
    }

    @Test
    fun aSolvedBoardNeedsNoSwap() {
        assertEquals(0, LetterSwapSolver.minSwaps(board(SOLUTION), board(SOLUTION)))
        assertNull(LetterSwapSolver.hint(board(SOLUTION), board(SOLUTION)))
    }

    @Test
    fun oneSwapTwoSwapsAndALoopOfThree() {
        val solution = board(SOLUTION)
        assertEquals(1, LetterSwapSolver.minSwaps(board(swapped(SOLUTION, 1, 2)), solution))
        // Two separate swaps need two.
        assertEquals(2, LetterSwapSolver.minSwaps(board(swapped(swapped(SOLUTION, 1, 2), 5, 7)), solution))
        // Three letters in a loop need two swaps.
        assertEquals(2, LetterSwapSolver.minSwaps(board(swapped(swapped(SOLUTION, 1, 2), 2, 3)), solution))
    }

    /** True if [letters] can be put right with at most [left] swaps of two loose cells: a plain search, no cleverness. */
    private fun withinSwaps(letters: CharArray, solution: CharArray, left: Int): Boolean {
        if (LetterSwapGrid.cells.all { letters[it] == solution[it] }) return true
        if (left == 0) return false
        for (a in LetterSwapGrid.movable) for (b in LetterSwapGrid.movable) {
            if (a >= b || letters[a] == letters[b]) continue
            val keep = letters[a]
            letters[a] = letters[b]
            letters[b] = keep
            val found = withinSwaps(letters, solution, left - 1)
            letters[b] = letters[a]
            letters[a] = keep
            if (found) return true
        }
        return false
    }

    /** The fewest swaps found the slow way, or null when it needs more than [limit]. */
    private fun slowest(start: CharArray, solution: CharArray, limit: Int): Int? = (0..limit).firstOrNull { withinSwaps(start.copyOf(), solution, it) }

    @Test
    fun theSolverAgreesWithASearchAlsoWhenLettersRepeat() {
        // A board where letters repeat: the loose letters of the row words are the same few letters.
        val repeated = "ABCDEAGBIAKLMBOAQBSTU"
        val solution = board(repeated)
        val random = Random(4)
        repeat(60) {
            val letters = solution.copyOf()
            repeat(1 + random.nextInt(3)) {
                val a = LetterSwapGrid.movable[random.nextInt(16)]
                val b = LetterSwapGrid.movable[random.nextInt(16)]
                val keep = letters[a]
                letters[a] = letters[b]
                letters[b] = keep
            }
            val slow = slowest(letters, solution, 3)
            assertNotNull(slow)
            assertEquals(slow, LetterSwapSolver.minSwaps(letters, solution), String(letters))
        }
    }

    @Test
    fun theHintAlwaysLowersTheParByOne() {
        val random = Random(9)
        repeat(60) {
            val p = puzzle(seed = random.nextInt(), swaps = 4 + random.nextInt(11))
            val letters = LetterSwapPuzzle.board(p.start)
            val before = LetterSwapSolver.minSwaps(letters, p.solutionBoard)
            if (before == 0) return@repeat
            val hint = assertNotNull(LetterSwapSolver.hint(letters, p.solutionBoard))
            assertTrue(hint.from in LetterSwapGrid.movable && hint.to in LetterSwapGrid.movable)
            assertEquals(p.solutionBoard[hint.to], letters[hint.from], "the letter that moves belongs where it goes")
            val keep = letters[hint.from]
            letters[hint.from] = letters[hint.to]
            letters[hint.to] = keep
            assertEquals(before - 1, LetterSwapSolver.minSwaps(letters, p.solutionBoard))
        }
    }
}

class LetterSwapGameTest {
    private fun game(p: LetterSwapPuzzle = puzzle()) = LetterSwapGame(p)

    /** The two cells a swap has to use to bring the board one step nearer. */
    private fun nextSwap(g: LetterSwapGame, p: LetterSwapPuzzle) = assertNotNull(LetterSwapSolver.hint(g.state.letters.toCharArray(), p.solutionBoard))

    @Test
    fun aSwapTradesTwoLettersAndCountsAsAMove() {
        val g = game()
        val before = g.state.letters
        assertEquals(LetterSwapResult.Swapped, g.swap(1, 2))
        assertEquals(before[2], g.state.letters[1])
        assertEquals(before[1], g.state.letters[2])
        assertEquals(1, g.state.moves)
    }

    @Test
    fun fixedCellsHolesAndTheSameCellAreIgnored() {
        val g = game()
        val before = g.state
        assertEquals(LetterSwapResult.Ignored, g.swap(0, 1))
        assertEquals(LetterSwapResult.Ignored, g.swap(12, 13))
        assertEquals(LetterSwapResult.Ignored, g.swap(6, 7))
        assertEquals(LetterSwapResult.Ignored, g.swap(1, 1))
        assertEquals(LetterSwapResult.Ignored, g.swap(1, 99))
        assertEquals(before, g.state)
    }

    @Test
    fun undoTakesTheLastSwapBackAndItsMove() {
        val g = game()
        val start = g.state.letters
        assertFalse(g.canUndo)
        g.swap(1, 2)
        g.swap(5, 7)
        assertTrue(g.undo())
        assertEquals(1, g.state.moves)
        assertTrue(g.undo())
        assertEquals(0, g.state.moves)
        assertEquals(start, g.state.letters)
        assertFalse(g.undo())
    }

    @Test
    fun followingTheHintSolvesTheBoardInParSwaps() {
        val p = puzzle(seed = 21, swaps = 9)
        val g = game(p)
        var last = LetterSwapResult.Ignored
        while (!g.isFinished) {
            val s = nextSwap(g, p)
            last = g.swap(s.from, s.to)
        }
        assertEquals(LetterSwapResult.Solved, last)
        assertEquals(p.par, g.state.moves)
        assertEquals(LetterSwapStatus.Won, g.state.status)
        assertEquals(SOLUTION, LetterSwapPuzzle.text(g.state.letters.toCharArray()))
        // A won board takes nothing more.
        assertEquals(LetterSwapResult.Ignored, g.swap(1, 2))
        assertFalse(g.undo())
        assertFalse(g.restart())
    }

    @Test
    fun restartPutsEveryLetterBackAndTheMovesToZero() {
        val p = puzzle()
        val g = game(p)
        assertFalse(g.restart(), "nothing moved yet")
        g.swap(1, 2)
        g.swap(5, 7)
        assertTrue(g.restart())
        assertEquals(p.start, LetterSwapPuzzle.text(g.state.letters.toCharArray()))
        assertEquals(0, g.state.moves)
        assertFalse(g.canUndo)
    }

    @Test
    fun colorsAreRightPlaceInTheWordElsewhereAndNotInTheWord() {
        // Row 0 is A B C D E: put C and B in each other's place and a letter of another word (Z) next to them.
        val letters = board("ACBDEFGHIJKLMNOPQRSTU")
        val colors = LetterSwapColors.of(letters, LetterSwapPuzzle.board(SOLUTION))
        assertEquals(LetterSwapColor.Correct, colors[0])
        assertEquals(LetterSwapColor.Present, colors[1])
        assertEquals(LetterSwapColor.Present, colors[2])
        assertNull(colors[6], "a hole has no colour")
        // Cell 1 is only in the top word: a letter that is in no word of that cell is not in the word.
        val wrong = LetterSwapColors.of(board("AMCDEFGHIJKLBNOPQRSTU"), LetterSwapPuzzle.board(SOLUTION))
        assertEquals(LetterSwapColor.Absent, wrong[1])
    }

    private fun board(text: String) = LetterSwapPuzzle.board(text)

    @Test
    fun aLetterIsOnlyYellowAsOftenAsItsWordHoldsIt() {
        // The solution word is A B C D E; the board has two B in it: only one of them can say "in the word".
        val solution = LetterSwapPuzzle.board("ABCDEFGHIJKLMNOPQRSTU")
        val letters = LetterSwapPuzzle.board("ABBDEFGHIJKLMNOPQRSTU")
        val colors = LetterSwapColors.of(letters, solution)
        assertEquals(LetterSwapColor.Correct, colors[1])
        assertEquals(LetterSwapColor.Absent, colors[2])
    }

    @Test
    fun restoreRefusesWhatCannotBeThisBoard() {
        val p = puzzle()
        assertFalse(game(p).restore(SOLUTION, 3), "a solved board is not a saved game")
        assertFalse(game(p).restore("short", 1))
        assertFalse(game(p).restore(SOLUTION.replace('A', 'Z'), 1), "other letters")
        assertFalse(game(p).restore("BACDEFGHIJKLMNOPQRSTU", 1), "a fixed cell moved")
        val g = game(p)
        assertTrue(g.restore(p.start, 5))
        assertEquals(5, g.state.moves)
    }
}

class LetterSwapRoundTest {
    private var clock = 1_000L
    private fun round(p: LetterSwapPuzzle = puzzle(seed = 5, swaps = 7)) = LetterSwapRound(0, "r1", p, Language.EN) { clock }

    private fun solve(r: LetterSwapRound) {
        while (!r.isFinished) {
            val s = assertNotNull(LetterSwapSolver.hint(r.snapshot().state.letters.toCharArray(), puzzle(seed = 5, swaps = 7).solutionBoard))
            r.swap(s.from, s.to)
        }
    }

    @Test
    fun aRoundIsUntouchedUntilALetterMoves() {
        val r = round()
        assertTrue(r.isUntouched)
        r.swap(1, 2)
        assertFalse(r.isUntouched)
    }

    @Test
    fun theTimeIsTheTimeThePageIsOnShow() {
        val r = round()
        r.onShown()
        clock += 4_000
        r.onHidden()
        clock += 60_000
        r.onShown()
        clock += 1_000
        assertEquals(5_000L, r.snapshot().durationMs)
        r.onHidden()
        assertEquals(5_000L, r.toStored().input.toLong())
    }

    @Test
    fun aGameThatWasLeftComesBackAsItWas() {
        val p = puzzle(seed = 5, swaps = 7)
        val r = round(p)
        r.onShown()
        r.swap(1, 2)
        r.swap(5, 7)
        clock += 2_500
        r.onHidden()
        val stored = r.toStored()
        assertEquals(p.encode(), stored.answer)
        val back = assertNotNull(LetterSwapRound.restore(0, stored, { clock }))
        assertEquals(r.snapshot().state.letters, back.snapshot().state.letters)
        assertEquals(2, back.snapshot().state.moves)
        assertEquals(2_500L, back.snapshot().durationMs)
        assertFalse(back.isUntouched)
    }

    @Test
    fun aSavedGameThatCannotBeReadStartsAgain() {
        val stored = round().toStored()
        assertNull(LetterSwapRound.restore(0, stored.copy(answer = "nonsense"), { clock }))
        assertNull(LetterSwapRound.restore(0, stored.copy(guesses = listOf("x1")), { clock }))
        assertNull(LetterSwapRound.restore(0, stored.copy(guesses = listOf("cZZZ", "n1")), { clock }))
    }

    @Test
    fun aFinishedRoundIsAWinWithItsSwapsAndTime() {
        val r = round()
        r.onShown()
        solve(r)
        clock += 9_000
        val done = r.toFinished(finishedAt = 77L)
        assertEquals(GameKind.LetterSwap, done.game)
        assertEquals(Outcome.WON, done.outcome)
        assertEquals(Mode.ENDLESS, done.mode)
        assertEquals(listOf(r.snapshot().state.moves.toString()), done.guesses)
        assertEquals(r.snapshot().state.puzzle.par, done.guesses.single().toInt())
        assertNotNull(done.durationMs)
    }

    @Test
    fun aResultPlayedAgainStartsFromTheBeginning() {
        val r = round()
        r.onShown()
        solve(r)
        val done = r.toFinished(1L)
        val stored = com.mehmtcan.brainscroll.game.wordle.StoredRound(
            id = done.id, language = done.language, answer = done.answer, guesses = emptyList(), input = "", position = 0, game = GameKind.LetterSwap,
        )
        val again = assertNotNull(LetterSwapRound.restore(0, stored, { clock }))
        assertEquals(r.snapshot().state.puzzle.start, LetterSwapPuzzle.text(again.snapshot().state.letters.toCharArray()))
        assertEquals(0, again.snapshot().state.moves)
    }

    @Test
    fun theGuideGivesASwapUntilTheBoardIsSolved() {
        val r = round()
        val step = assertNotNull(assertNotNull(r.guideTask())())
        assertEquals(2, step.cells.size)
        solve(r)
        assertNull(r.guideTask())
    }
}
