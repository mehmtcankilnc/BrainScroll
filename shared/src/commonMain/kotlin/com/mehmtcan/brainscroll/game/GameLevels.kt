package com.mehmtcan.brainscroll.game

import com.mehmtcan.brainscroll.game.lights.LightsGame
import com.mehmtcan.brainscroll.game.mines.MinesGame
import com.mehmtcan.brainscroll.game.pipes.PipesGenerator
import com.mehmtcan.brainscroll.game.queens.QueensGame
import com.mehmtcan.brainscroll.game.queens.QueensGenerator
import com.mehmtcan.brainscroll.game.slide.SlideGame
import com.mehmtcan.brainscroll.game.arrows.ArrowsGenerator
import com.mehmtcan.brainscroll.game.arrows.ArrowsPuzzle
import com.mehmtcan.brainscroll.game.blockout.BlockOutGenerator
import com.mehmtcan.brainscroll.game.blockout.BlockOutPuzzle
import com.mehmtcan.brainscroll.game.sudoku.JigsawGenerator
import com.mehmtcan.brainscroll.game.sudoku.SudokuGenerator
import com.mehmtcan.brainscroll.game.tents.TentsGenerator
import com.mehmtcan.brainscroll.game.tents.TentsPuzzle
import com.mehmtcan.brainscroll.game.tubes.TubesGame

/**
 * What each level means for the games whose boards are made from a few numbers. Medium is always the
 * value the game had before levels existed. The values are a first guess, tuned on a device (phase 7 of the plan): they are all
 * here so that tuning is one file.
 *
 * Every saved board is written out in full or with these numbers in its answer, so changing a value here does not change a game
 * that was saved earlier.
 */
object GameLevels {
    /** [attempts] guesses, and in [hardMode] every hint found has to be used (see [com.mehmtcan.brainscroll.game.wordle.WordleGame]). */
    data class WordShape(val attempts: Int, val hardMode: Boolean)

    fun word(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> WordShape(7, false)
        Difficulty.Medium -> WordShape(6, false)
        Difficulty.Hard -> WordShape(5, true)
    }

    data class MinesShape(val rows: Int, val cols: Int, val mines: Int)

    fun mines(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> MinesShape(8, 8, 8)
        Difficulty.Medium -> MinesShape(MinesGame.DEFAULT_ROWS, MinesGame.DEFAULT_COLS, MinesGame.DEFAULT_MINES)
        Difficulty.Hard -> MinesShape(9, 9, 18)
    }

    data class LightsShape(val size: Int, val taps: Int)

    fun lights(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> LightsShape(4, 4)
        Difficulty.Medium -> LightsShape(LightsGame.DEFAULT_SIZE, LightsGame.DEFAULT_TAPS)
        Difficulty.Hard -> LightsShape(6, 14)
    }

    data class SlideShape(val cols: Int, val rows: Int, val scramble: Int)

    fun slide(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> SlideShape(3, 3, 40)
        Difficulty.Medium -> SlideShape(SlideGame.DEFAULT_COLS, SlideGame.DEFAULT_ROWS, SlideGame.DEFAULT_SCRAMBLE)
        Difficulty.Hard -> SlideShape(4, 4, 120)
    }

    /**
     * The saved answer of a pipes board is its tiles as hex digits and the table keeps 32 characters, so 5 by 5 (25 digits) is the
     * biggest board there can be: the hard level asks for more taps instead of more tiles.
     */
    data class PipesShape(val size: Int, val minPar: Int)

    fun pipes(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> PipesShape(4, 8)
        Difficulty.Medium -> PipesShape(PipesGenerator.SIZE, PipesGenerator.DEFAULT_MIN_PAR)
        Difficulty.Hard -> PipesShape(PipesGenerator.SIZE, 40)
    }

    data class QueensShape(val size: Int, val locked: Int)

    fun queens(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> QueensShape(QueensGame.DEFAULT_SIZE, 3)
        Difficulty.Medium -> QueensShape(QueensGame.DEFAULT_SIZE, QueensGenerator.DEFAULT_LOCKED)
        Difficulty.Hard -> QueensShape(7, 1)
    }

    /** A board of axis sum: the size, the biggest number on it, and the share of the numbers that have to be erased. */
    data class AxisSumShape(val size: Int, val maxDigit: Int, val eraseShare: Double)

    fun axisSum(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> AxisSumShape(4, 6, 0.38)
        Difficulty.Medium -> AxisSumShape(5, 9, 0.4)
        Difficulty.Hard -> AxisSumShape(6, 9, 0.42)
    }

    /** A board of ball slide: the size, how many walls it has (at least, at most), and how many slides win it at the fewest. */
    data class BallSlideShape(val size: Int, val minWalls: Int, val maxWalls: Int, val minPar: Int, val maxPar: Int)

    fun ballSlide(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> BallSlideShape(4, 2, 4, 3, 5)
        Difficulty.Medium -> BallSlideShape(5, 4, 7, 5, 8)
        Difficulty.Hard -> BallSlideShape(6, 6, 10, 8, 12)
    }

    /** A board of color flow: the size and how many colors (at least, at most). */
    data class FlowShape(val size: Int, val minColors: Int, val maxColors: Int)

    fun colorFlow(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> FlowShape(5, 4, 5)
        Difficulty.Medium -> FlowShape(6, 5, 6)
        Difficulty.Hard -> FlowShape(7, 6, 7)
    }

    /** A board of winding arrows: the size, how many arrows (at least, at most), how long each is, and how many may leave at the start. */
    data class ArrowsShape(
        val size: Int,
        val minArrows: Int,
        val maxArrows: Int,
        val minLength: Int,
        val maxLength: Int,
        val minFree: Int,
        val maxFree: Int,
    )

    fun arrows(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> ArrowsShape(5, 5, 7, 2, 4, 2, 4)
        Difficulty.Medium -> ArrowsShape(ArrowsPuzzle.DEFAULT_SIZE, 7, 9, 3, 5, 2, 4)
        Difficulty.Hard -> ArrowsShape(6, 8, 10, 3, 6, 1, 3)
    }

    /** Given cells of a classic sudoku: every board is still finished by singles alone, so the guide and "no guessing" hold at every level. */
    fun sudokuClues(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> 44
        Difficulty.Medium -> SudokuGenerator.DEFAULT_CLUES
        Difficulty.Hard -> 24
    }

    fun jigsawClues(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> 36
        Difficulty.Medium -> JigsawGenerator.DEFAULT_CLUES
        Difficulty.Hard -> 22
    }

    /** [byLogic]: true is a board plain reasoning finishes, false one that needs more than that, null any (see [TentsGenerator.generate]). */
    data class TentsShape(val size: Int, val tents: Int, val byLogic: Boolean?)

    fun tents(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> TentsShape(5, 6, true)
        Difficulty.Medium -> TentsShape(TentsPuzzle.DEFAULT_SIZE, TentsGenerator.DEFAULT_TENTS, null)
        Difficulty.Hard -> TentsShape(7, 12, false)
    }

    /**
     * Block out stays 5 by 5 at every level: a 6 by 6 board takes the search three quarters of a second to make on a computer and
     * its saved text (36 cells) would not fit the 32 characters of the table. A higher fewest-moves limit makes it hard instead.
     */
    data class BlockOutShape(val size: Int, val minPar: Int)

    fun blockOut(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> BlockOutShape(BlockOutPuzzle.DEFAULT_SIZE, 5)
        Difficulty.Medium -> BlockOutShape(BlockOutPuzzle.DEFAULT_SIZE, BlockOutGenerator.DEFAULT_MIN_PAR)
        Difficulty.Hard -> BlockOutShape(BlockOutPuzzle.DEFAULT_SIZE, 13)
    }

    /**
     * The saved answer of a tubes board is its tubes written out and the table keeps 32 characters: six colors in four-unit tubes
     * (with the two empty ones) are 31, a seventh would not fit.
     */
    data class TubesShape(val colors: Int, val empty: Int)

    fun tubes(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> TubesShape(4, 2)
        Difficulty.Medium -> TubesShape(TubesGame.COLORS, TubesGame.EMPTY_TUBES)
        Difficulty.Hard -> TubesShape(6, 2)
    }

    /**
     * A matchstick sum: whether the result has two digits (`A + B = CD`), and whether the stick that puts it right only moves inside
     * one symbol (a 6 into a 9) instead of going to another one.
     */
    data class MatchShape(val twoDigitResult: Boolean, val sameSymbol: Boolean)

    fun matchsticks(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> MatchShape(twoDigitResult = false, sameSymbol = true)
        Difficulty.Medium -> MatchShape(twoDigitResult = false, sameSymbol = false)
        Difficulty.Hard -> MatchShape(twoDigitResult = true, sameSymbol = false)
    }

    /**
     * A board of laser mirrors: the size, how many mirrors stand on the beam's way, how many more mirrors are in the way of nothing,
     * how many targets there are, and how many mirrors at least have to be turned to win it from the start.
     */
    data class LaserShape(val size: Int, val pathMirrors: Int, val decoys: Int, val targets: Int, val minTurns: Int)

    fun lasers(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> LaserShape(5, 3, 1, 2, 2)
        Difficulty.Medium -> LaserShape(6, 5, 2, 3, 3)
        Difficulty.Hard -> LaserShape(7, 7, 3, 4, 4)
    }

    /** Cube folding: how many cubes there are to choose from and how many questions a run has (a run is saved as these and a seed). */
    data class CubeShape(val options: Int, val rounds: Int)

    fun cubeFold(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> CubeShape(3, 6)
        Difficulty.Medium -> CubeShape(4, 8)
        Difficulty.Hard -> CubeShape(4, 10)
    }

    /** The color sequence: how many buttons, the lights of the first round and of the last (clearing it wins the run), and how long a light takes. */
    data class ColorSeqShape(val buttons: Int, val startLength: Int, val targetLength: Int, val stepMs: Int)

    fun colorSeq(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> ColorSeqShape(4, 1, 6, 800)
        Difficulty.Medium -> ColorSeqShape(4, 1, 9, 550)
        Difficulty.Hard -> ColorSeqShape(6, 1, 12, 400)
    }

    /** The flash grid: the side of the square, the tiles of the first round, and the tiles of the last (clearing it wins the run). */
    data class FlashShape(val size: Int, val startTiles: Int, val maxTiles: Int)

    fun flashGrid(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> FlashShape(3, 3, 6)
        Difficulty.Medium -> FlashShape(4, 3, 9)
        Difficulty.Hard -> FlashShape(5, 4, 13)
    }

    /** Rectangles: the side of the square, the biggest rectangle, and the fewest rectangles (so no board is cut into a few big ones). */
    data class RectShape(val size: Int, val maxArea: Int, val minPieces: Int)

    fun rectangles(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> RectShape(6, 8, 8)
        Difficulty.Medium -> RectShape(7, 10, 10)
        Difficulty.Hard -> RectShape(8, 12, 12)
    }

    /**
     * Cross sums: the size of the white board, how many of its cells are white (the rest are black), and how many digits the board may give
     * the player to start with (a board that needs more is dropped). The biggest board is saved in 32 characters (see CrossPuzzle).
     */
    data class CrossShape(val rows: Int, val columns: Int, val density: Double, val maxGivens: Int, val wantGivens: Int, val attempts: Int)

    fun crossSum(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> CrossShape(4, 4, 0.75, 3, 1, 150)
        Difficulty.Medium -> CrossShape(5, 5, 0.7, 4, 2, 150)
        Difficulty.Hard -> CrossShape(6, 6, 0.7, 4, 2, 200)
    }

    /**
     * Odd one out: the level of the rules and numbers (1 to 3) and how many questions a run has. A run is saved as these two numbers
     * and a seed, so there is no limit from the saved size.
     */
    data class OddShape(val level: Int, val rounds: Int)

    fun oddOne(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> OddShape(1, 8)
        Difficulty.Medium -> OddShape(2, 10)
        Difficulty.Hard -> OddShape(3, 12)
    }

    /**
     * Letter swap: the fewest swaps ([minPar] to [maxPar]) a new board needs. The board has 16 loose letters, so 15 is the most any board
     * can need.
     */
    data class LetterSwapShape(val minPar: Int, val maxPar: Int)

    fun letterSwap(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> LetterSwapShape(6, 8)
        Difficulty.Medium -> LetterSwapShape(9, 11)
        Difficulty.Hard -> LetterSwapShape(12, 14)
    }

    /** Word ladder: the fewest steps ([minPar] to [maxPar]) between the start word and the target of a new ladder. */
    data class WordLadderShape(val minPar: Int, val maxPar: Int)

    fun wordLadder(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> WordLadderShape(3, 3)
        Difficulty.Medium -> WordLadderShape(4, 5)
        Difficulty.Hard -> WordLadderShape(6, 8)
    }

    /**
     * Angle sense: how the target angles of a run are chosen and shown. [step] is the unit the target is a multiple of (1 = any whole
     * degree), [showMs] how long the target stays on screen (0 = it never goes away), [rounds] how many angles a run has. The score of
     * a guess is `100 * max(0, 1 - error / [forgiveDegrees])`, so a run is worth at most `100 * rounds`.
     */
    data class AngleShape(val step: Int, val showMs: Int, val rounds: Int, val forgiveDegrees: Int, val maxDegrees: Int = 180)

    fun angleSense(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> AngleShape(15, 0, 5, 30)
        Difficulty.Medium -> AngleShape(1, 2_000, 5, 30)
        Difficulty.Hard -> AngleShape(1, 700, 5, 30, maxDegrees = 360)
    }

    /**
     * Dot count: how many dots a round shows ([minDots] to [maxDots], one number from the seed), for how long ([showMs]), how many rounds a
     * run has, and how far off the count may be before it scores nothing ([forgivePercent] of the real number). A guess scores
     * `100 * max(0, 1 - relativeError / forgive)`.
     */
    data class DotShape(val minDots: Int, val maxDots: Int, val showMs: Int, val rounds: Int, val forgivePercent: Int)

    fun dotCount(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> DotShape(10, 20, 3_000, 5, 40)
        Difficulty.Medium -> DotShape(25, 40, 1_500, 5, 40)
        Difficulty.Hard -> DotShape(40, 80, 500, 5, 50)
    }

    /**
     * Word hunt: the grid areas a puzzle of the level may have (the words of one topic add up to exactly the area, so the grid has no gap),
     * and how many words it has (fewest to most). Every level draws from all topics: the level is the number of words and the size of the grid.
     * The sizes stop at 42 cells (7 rows of 6): no topic of the catalog has the words for more.
     */
    data class HuntShape(val areas: List<Int>, val minWords: Int, val maxWords: Int)

    fun wordHunt(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> HuntShape(listOf(15, 16, 18, 20, 21), 3, 3)
        Difficulty.Medium -> HuntShape(listOf(20, 21, 24, 25, 28, 30), 4, 5)
        Difficulty.Hard -> HuntShape(listOf(28, 30, 35, 36, 42), 6, 7)
    }

    /** How a fill ratio picture can look. */
    enum class FillKind { Bar, Glass, Pie, Grid }

    /**
     * Fill ratio: the [kinds] of picture a round of the level may have, the unit the real percent is a multiple of ([step]), how many
     * rounds a run has, and how many percent points off a guess may be before it scores nothing ([forgivePoints]). A guess scores
     * `100 * max(0, 1 - error / forgive)`.
     */
    data class FillShape(val kinds: List<FillKind>, val step: Int, val rounds: Int, val forgivePoints: Int)

    fun fillRatio(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> FillShape(listOf(FillKind.Bar, FillKind.Glass), 5, 5, 20)
        Difficulty.Medium -> FillShape(listOf(FillKind.Bar, FillKind.Glass, FillKind.Pie), 1, 5, 12)
        Difficulty.Hard -> FillShape(listOf(FillKind.Pie, FillKind.Grid), 1, 5, 8)
    }

    /**
     * Exit path: how many bumpers a box of the level has, how many of them the ball must hit at least and at most, the most bounces
     * (walls and bumpers together) before it leaves, how many boxes a run has, how many holes the far wall has and whether the first
     * straight leg of the ball is drawn ([firstLeg]: the hardest part of an easy box is only to read the arrow). Few bumpers, bounces
     * and holes are easy to follow by eye.
     */
    data class ExitShape(val bumpers: Int, val minHits: Int, val maxHits: Int, val maxBounces: Int, val rounds: Int, val holes: Int, val firstLeg: Boolean)

    fun exitPath(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> ExitShape(1, 1, 1, 2, 5, 3, true)
        Difficulty.Medium -> ExitShape(2, 1, 2, 5, 5, 4, false)
        Difficulty.Hard -> ExitShape(4, 2, 4, 8, 5, 5, false)
    }

    /**
     * Mirror: the side of the square and the axes a board of the level may have (one is picked from the seed). The side stops at 8: the
     * saved board is one bit a given cell, a few bits for the size and the axis.
     */
    data class MirrorShape(val size: Int, val axes: List<com.mehmtcan.brainscroll.game.mirror.MirrorAxis>)

    fun mirror(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> MirrorShape(4, listOf(com.mehmtcan.brainscroll.game.mirror.MirrorAxis.Vertical))
        Difficulty.Medium -> MirrorShape(6, listOf(com.mehmtcan.brainscroll.game.mirror.MirrorAxis.Vertical, com.mehmtcan.brainscroll.game.mirror.MirrorAxis.Horizontal))
        Difficulty.Hard -> MirrorShape(8, listOf(com.mehmtcan.brainscroll.game.mirror.MirrorAxis.Diagonal, com.mehmtcan.brainscroll.game.mirror.MirrorAxis.Point))
    }

    /**
     * Lone numbers: the side of the square and how many cells are shaded in the answer. The side stops at 7: a board is saved at three
     * bits a cell (see LonePuzzle), and 7 by 7 is the biggest that fits the 32 characters of the saved answer.
     */
    data class LoneShape(val size: Int, val shaded: Int)

    fun loneNumber(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> LoneShape(5, 6)
        Difficulty.Medium -> LoneShape(6, 9)
        Difficulty.Hard -> LoneShape(7, 13)
    }

    /**
     * Zeros and ones: the side of the square, how many cells are given at the most (the generator takes cells away until it gets there) and
     * whether the board may need a try-and-see step (the easy level is done by the rules alone).
     */
    data class BinShape(val size: Int, val given: Int, val lookahead: Boolean = true)

    fun zerosOnes(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> BinShape(6, 18, lookahead = false)
        Difficulty.Medium -> BinShape(8, 24, lookahead = false)
        Difficulty.Hard -> BinShape(10, 30)
    }

    /**
     * Lamps: the side of the square, how many walls, how many of the walls keep a number at the most (the generator takes numbers away until
     * it gets there) and whether the board may need a try-and-see step (the easy level is done by the rules alone). The side stops at 10:
     * a board is saved at one bit a cell and three bits a wall (see LampPuzzle).
     */
    data class LampShape(val size: Int, val walls: Int, val numbers: Int, val lookahead: Boolean = true)

    fun lamps(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> LampShape(5, 5, 4, lookahead = false)
        Difficulty.Medium -> LampShape(7, 10, 6, lookahead = false)
        Difficulty.Hard -> LampShape(10, 20, 6)
    }

    /**
     * Greater and less: the side of the square, how many numbers are given and how many signs there are at the most (the generator takes
     * them away until it gets there) and whether the board may need a try-and-see step (the easy level is done by the rules alone). The
     * side stops at 6 for play: a board is saved at three bits a given number and one bit a sign (see GlPuzzle).
     */
    data class GlShape(val size: Int, val given: Int, val signs: Int, val lookahead: Boolean = true)

    fun greaterLess(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> GlShape(4, 2, 5, lookahead = false)
        Difficulty.Medium -> GlShape(5, 3, 8, lookahead = false)
        Difficulty.Hard -> GlShape(6, 3, 12)
    }

    /**
     * Fences: the side of the square, how many squares keep a number at the most (the generator takes numbers away until it gets there)
     * and whether the board may need a try-and-see step (the easy level is done by the rules alone). A board is saved at one bit a square
     * and two bits a number (see FencePuzzle), so 8 by 8 holds up to 62 numbers.
     */
    data class FenceShape(val size: Int, val clues: Int, val lookahead: Boolean = true)

    fun fences(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> FenceShape(4, 8, lookahead = false)
        Difficulty.Medium -> FenceShape(6, 18, lookahead = false)
        Difficulty.Hard -> FenceShape(8, 26)
    }

    /** A code: how many places, how many colours, and whether a colour may be in it twice. */
    data class CodeShape(val length: Int, val colors: Int, val repeats: Boolean)

    fun codeBreaker(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> CodeShape(4, 5, false)
        Difficulty.Medium -> CodeShape(4, 6, false)
        Difficulty.Hard -> CodeShape(5, 8, true)
    }

    /** A tangle: how many dots, how many lines (at least; more are added to join the dots), and how many pairs of lines cross at the start (at least). */
    data class UntangleShape(val nodes: Int, val edges: Int, val minCrossings: Int)

    fun untangle(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> UntangleShape(7, 11, 4)
        Difficulty.Medium -> UntangleShape(10, 16, 7)
        Difficulty.Hard -> UntangleShape(14, 23, 11)
    }

    /**
     * A board of fruit equations: how many kinds of fruit, the biggest value of a fruit, which kinds of line there are, how many lines at least
     * are not plain sums, how many at least are powers, which forms the last line may have, the biggest total of any line (and answer), and the
     * smallest answer.
     */
    data class FruitShape(
        val fruits: Int,
        val maxValue: Int,
        val kinds: Set<com.mehmtcan.brainscroll.game.fruitmath.FruitLineKind>,
        val special: Int,
        val minPowers: Int,
        val questions: Set<com.mehmtcan.brainscroll.game.fruitmath.FruitQuestionKind>,
        val maxTotal: Int,
        val minAnswer: Int,
    )

    fun fruitMath(difficulty: Difficulty): FruitShape {
        val sum = com.mehmtcan.brainscroll.game.fruitmath.FruitLineKind.Sum
        val product = com.mehmtcan.brainscroll.game.fruitmath.FruitLineKind.Product
        val quotient = com.mehmtcan.brainscroll.game.fruitmath.FruitLineKind.Quotient
        val squarePlus = com.mehmtcan.brainscroll.game.fruitmath.FruitLineKind.SquarePlus
        val squareOnly = com.mehmtcan.brainscroll.game.fruitmath.FruitLineKind.SquareOnly
        val powerOf = com.mehmtcan.brainscroll.game.fruitmath.FruitLineKind.PowerOf
        val powerBase = com.mehmtcan.brainscroll.game.fruitmath.FruitLineKind.PowerBase
        val sumAll = com.mehmtcan.brainscroll.game.fruitmath.FruitQuestionKind.SumAll
        val productPlus = com.mehmtcan.brainscroll.game.fruitmath.FruitQuestionKind.ProductPlus
        val powerOnly = com.mehmtcan.brainscroll.game.fruitmath.FruitQuestionKind.PowerOnly
        return when (difficulty) {
            Difficulty.Easy -> FruitShape(3, 7, setOf(sum), 0, 0, setOf(sumAll), 40, 8)
            Difficulty.Medium -> FruitShape(4, 6, setOf(sum, product), 1, 0, setOf(sumAll), 40, 10)
            Difficulty.Hard -> FruitShape(4, 9, setOf(sum, product, quotient, squarePlus, squareOnly, powerOf, powerBase), 2, 1, setOf(sumAll, productPlus, powerOnly), 99, 12)
        }
    }

    /** How far a find-the-country question is zoomed in: the whole continent, a region around the country, or close on a small one. */
    enum class FindZoom { Continent, Region, Close }

    /** Find the country: how many questions a run has and how the map of each is zoomed (see `FindPuzzle` for which countries each level asks). */
    data class FindShape(val rounds: Int, val zoom: FindZoom)

    fun findCountry(difficulty: Difficulty) = when (difficulty) {
        Difficulty.Easy -> FindShape(5, FindZoom.Continent)
        Difficulty.Medium -> FindShape(5, FindZoom.Region)
        Difficulty.Hard -> FindShape(5, FindZoom.Close)
    }

    /** Which country: how many questions a run has (every level, see `WhichPuzzle` for which countries each level asks). */
    data class WhichShape(val rounds: Int)

    @Suppress("UNUSED_PARAMETER")
    fun whichCountry(difficulty: Difficulty) = WhichShape(5)
}
