package com.mehmtcan.brainscroll.ui.daily

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mehmtcan.brainscroll.daily.DailyApi
import com.mehmtcan.brainscroll.daily.DailyException
import com.mehmtcan.brainscroll.data.GameRepository
import com.mehmtcan.brainscroll.game.FeedRound
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.PageSnapshot
import com.mehmtcan.brainscroll.game.daily.dailyGameId
import com.mehmtcan.brainscroll.game.hanoi.HanoiResult
import com.mehmtcan.brainscroll.game.queens.QueensResult
import com.mehmtcan.brainscroll.game.arrows.ArrowsResult
import com.mehmtcan.brainscroll.game.axissum.AxisSumResult
import com.mehmtcan.brainscroll.game.ballslide.BallSlideResult
import com.mehmtcan.brainscroll.game.colorflow.FlowResult
import com.mehmtcan.brainscroll.game.fruitmath.FruitResult
import com.mehmtcan.brainscroll.game.lasers.LaserResult
import com.mehmtcan.brainscroll.game.untangle.UntangleResult
import com.mehmtcan.brainscroll.game.codebreaker.CodeResult
import com.mehmtcan.brainscroll.game.fences.FenceResult
import com.mehmtcan.brainscroll.game.crosssum.CrossResult
import com.mehmtcan.brainscroll.game.letterswap.LetterSwapResult
import com.mehmtcan.brainscroll.game.wordladder.WordLadderResult
import com.mehmtcan.brainscroll.game.mirror.MirrorResult
import com.mehmtcan.brainscroll.game.anglesense.AngleResult
import com.mehmtcan.brainscroll.game.dotcount.DotResult
import com.mehmtcan.brainscroll.game.exitpath.ExitResult
import com.mehmtcan.brainscroll.game.findcountry.FindResult
import com.mehmtcan.brainscroll.game.whichcountry.WhichResult
import com.mehmtcan.brainscroll.game.fillratio.FillResult
import com.mehmtcan.brainscroll.game.wordhunt.WordHuntResult
import com.mehmtcan.brainscroll.game.oddone.OddResult
import com.mehmtcan.brainscroll.game.greaterless.GlResult
import com.mehmtcan.brainscroll.game.lamps.LampResult
import com.mehmtcan.brainscroll.game.lonenumber.LoneResult
import com.mehmtcan.brainscroll.game.zerosones.BinResult
import com.mehmtcan.brainscroll.game.rectangles.Rect
import com.mehmtcan.brainscroll.game.colorseq.ColorSeqResult
import com.mehmtcan.brainscroll.game.cubefold.CubeResult
import com.mehmtcan.brainscroll.game.flashgrid.FlashResult
import com.mehmtcan.brainscroll.game.rectangles.RectResult
import com.mehmtcan.brainscroll.game.matchsticks.MatchMove
import com.mehmtcan.brainscroll.game.matchsticks.MatchResult
import com.mehmtcan.brainscroll.game.topicgroups.TopicGroupsResult
import com.mehmtcan.brainscroll.game.nonogram.NonogramResult
import com.mehmtcan.brainscroll.game.blockout.BlockOutResult
import com.mehmtcan.brainscroll.game.tents.TentsResult
import com.mehmtcan.brainscroll.game.lights.LightsResult
import com.mehmtcan.brainscroll.game.line.LinePuzzle
import com.mehmtcan.brainscroll.game.line.LineResult
import com.mehmtcan.brainscroll.game.line.LineRound
import com.mehmtcan.brainscroll.game.line.LineSchedule
import com.mehmtcan.brainscroll.game.line.LineScoring
import com.mehmtcan.brainscroll.game.line.LineSnapshot
import com.mehmtcan.brainscroll.game.memory.FlipResult
import com.mehmtcan.brainscroll.game.mines.MinesResult
import com.mehmtcan.brainscroll.game.moveCount
import com.mehmtcan.brainscroll.game.pipes.PipesResult
import com.mehmtcan.brainscroll.game.slide.SlideResult
import com.mehmtcan.brainscroll.game.sudoku.SudokuResult
import com.mehmtcan.brainscroll.game.target.Op
import com.mehmtcan.brainscroll.game.target.TargetResult
import com.mehmtcan.brainscroll.game.tubes.PourResult
import com.mehmtcan.brainscroll.game.wordle.EndlessFeed
import com.mehmtcan.brainscroll.game.wordle.FeedStore
import com.mehmtcan.brainscroll.game.wordle.FinishedRound
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.Mode
import com.mehmtcan.brainscroll.game.wordle.StoredRound
import com.mehmtcan.brainscroll.stats.DayStreak
import com.mehmtcan.brainscroll.stats.DayStreaks
import com.mehmtcan.brainscroll.ui.pro.NoPro
import com.mehmtcan.brainscroll.ui.pro.ProState
import kotlinx.coroutines.flow.drop
import com.mehmtcan.brainscroll.time.IstanbulDay
import com.mehmtcan.brainscroll.ui.feed.FeedActions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

/** Where the daily puzzle of a game other than the word puzzle stands. */
enum class DailyGamePhase {
    /** Not started, or started and not finished. The board is on screen. */
    Playing,

    /** Done today. */
    Finished,
}

/**
 * What the daily screen and the home card show for the daily puzzle when today's game is not the word puzzle.
 * [page] is the live board, null when the puzzle was finished before the app was started this time: then only the
 * [result] is known, a finished board is not kept.
 */
data class DailyGameUi(
    val day: Long,
    val game: GameKind,
    val phase: DailyGamePhase,
    val page: PageSnapshot?,
    val result: FinishedRound?,
    val dayStreak: DayStreak,
    val favoriteIds: Set<String>,
)

/**
 * The daily puzzle of the days when the game is not the word puzzle ([gameOf] says which game a day has). The board is
 * built from the day number, so everyone gets the same one, and the time is measured here; nothing is secret, so no
 * server is needed to play, even offline. When a puzzle ends, its result is kept on the device, counts for the day
 * streak, and is sent to the server for the speed tables as soon as there is a connection.
 *
 * It runs the puzzle on a small [EndlessFeed] of one page, so every game plays exactly as in the feed, and it
 * implements [FeedActions] so the same screens of the games are used.
 */
class DailyGameViewModel(
    private val repository: GameRepository,
    private val api: DailyApi,
    /** True while there is an account session: without one the result stays on the device. */
    private val signedIn: StateFlow<Boolean>,
    private val now: () -> Long,
    private val gameOf: (Long) -> GameKind,
    /** The language the results are saved with. The game itself has none. */
    private val language: () -> Language,
    private val onLocalChange: () -> Unit = {},
    private val pro: ProState = NoPro,
) : ViewModel(), FeedActions {

    private var feed: EndlessFeed? = null
    private var feedId: String? = null

    /** The finished one-line board of today, drawn again for a puzzle that was solved before the app was opened this time. */
    private var solved: LineSnapshot? = null
    /** True while the screen of the game is in front: the clock of the board runs only then. */
    private var resumed = false
    private val handled = mutableSetOf<String>()
    private val sending = mutableSetOf<String>()

    private val _ui = MutableStateFlow(snapshot())
    val ui: StateFlow<DailyGameUi> = _ui

    init {
        refresh()
        viewModelScope.launch { signedIn.collect { if (it) sendPending() } }
        viewModelScope.launch { pro.isPro.drop(1).collect { publish() } }
    }

    /** Looks again: a new day brings a new game and a new board. Cheap, called whenever a screen is shown. */
    fun refresh() {
        val day = IstanbulDay.dayIndex(now())
        val game = gameOf(day)
        val id = dailyGameId(day, game)
        if (game != GameKind.Word && id != feedId) {
            feedId = id
            solved = null
            feed = null
            val result = repository.history().firstOrNull { it.id == id }
            when {
                result != null -> if (game == GameKind.Line) showSolvedLine(day, id, result)
                // A new one-line board takes a moment to make (the biggest ones a good part of a second on a phone): off the
                // screen's thread. A board that was started is read from storage and needs no making.
                game == GameKind.Line && repository.unfinishedDailyRound(id) == null -> makeLine(day, id)
                else -> feed = buildFeed(day, game, id)
            }
        }
        startClock()
        publish()
        sendPending()
    }

    /** The screen of the game came to the front: the clock of the board starts (or goes on), so the time of looking at it counts. */
    fun onResumed() {
        resumed = true
        startClock()
    }

    /** The screen left the front (another screen, the app in the background): the clock stops and what it counted is saved. */
    fun onPaused() {
        resumed = false
        feed?.pagesHidden()
    }

    private fun startClock() {
        if (resumed) feed?.pageShown(0)
    }

    private fun makeLine(day: Long, id: String) {
        viewModelScope.launch {
            val puzzle = withContext(Dispatchers.Default) { LineSchedule.puzzleFor(day) }
            if (feedId == id && feed == null) {
                feed = buildFeed(day, GameKind.Line, id, puzzle)
                startClock()
                publish()
            }
        }
    }

    /** Draws today's board again, solved, from the board of its day. */
    private fun showSolvedLine(day: Long, id: String, result: FinishedRound) {
        viewModelScope.launch {
            val page = withContext(Dispatchers.Default) {
                val puzzle = LineSchedule.puzzleFor(day)
                val round = LineRound(0, id, puzzle, result.language)
                for (cell in puzzle.solution) round.drag(cell)
                val snapshot = round.snapshot()
                val code = result.guesses.firstOrNull()?.toIntOrNull() ?: 1
                snapshot.copy(
                    durationMs = result.durationMs ?: 0L,
                    state = snapshot.state.copy(undos = LineScoring.undosOf(code), hintsUsed = LineScoring.hintsOf(code)),
                )
            }
            if (feedId == id) {
                solved = page
                publish()
            }
        }
    }

    private fun buildFeed(day: Long, game: GameKind, id: String, line: LinePuzzle? = null): EndlessFeed {
        val stored = repository.unfinishedDailyRound(id)
        val store = object : FeedStore {
            override fun saveProgress(round: StoredRound) = repository.saveProgress(round)
            override fun deleteProgress(id: String) = repository.deleteProgress(id)
            override fun finish(result: FinishedRound) {
                // A daily one-line result keeps the score code (from the undos and the hints) as its only guess: that is what the server and the stars use.
                val guesses = if (game == GameKind.Line) {
                    listOf(LineScoring.encode(result.guesses.getOrNull(1)?.toIntOrNull() ?: 0, result.guesses.getOrNull(2)?.toIntOrNull() ?: 0).toString())
                } else {
                    result.guesses
                }
                repository.finish(result.copy(mode = Mode.DAILY, puzzleDay = day, guesses = guesses))
            }
        }
        return EndlessFeed(
            wordLists = emptyMap(),
            startLanguage = language(),
            // The same board for everyone: the first (and only) one drawn from this day's numbers.
            random = Random(day * 1_000_003L + game.ordinal),
            store = store,
            restored = listOfNotNull(stored),
            now = now,
            newId = { id },
            games = listOf(game),
            lineBoard = { line ?: LineSchedule.puzzleFor(day) },
        ).also { it.ensureSize(1) }
    }

    // --- The result goes to the server ---

    /** Sends today's result if it is not sent yet and there is a session. Quiet when it cannot. */
    private fun sendPending() {
        val id = feedId ?: return
        if (!signedIn.value || repository.dailyResultSent(id)) return
        val result = repository.history().firstOrNull { it.id == id } ?: return
        val duration = result.durationMs ?: return
        // Two looks at the same moment must not send it twice.
        if (!sending.add(id)) return
        viewModelScope.launch {
            try {
                api.submitGameResult(result.game, result.outcome, result.moveCount.coerceAtLeast(1), duration, result.language)
                repository.markDailyResultSent(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: DailyException) {
                // The server finds the result implausible: asking again would not change that.
                if (e is DailyException.InvalidGuess) repository.markDailyResultSent(id)
            } finally {
                sending.remove(id)
            }
        }
    }

    // --- Playing (FeedActions) ---

    /** Runs a move on the board and tells the screen. A puzzle that just ended is counted once. */
    private fun <T> act(default: T, move: (EndlessFeed) -> T): T {
        val f = feed ?: return default
        val result = move(f)
        val page = f.snapshot().pages.firstOrNull()
        val id = feedId
        if (page != null && page.isFinished && id != null && handled.add(id)) {
            publish()
            onLocalChange()
            sendPending()
        } else {
            publish()
        }
        return result
    }

    // The word puzzle has its own screen and flow; its actions do nothing here.
    override fun type(page: Int, letter: Char) = Unit
    override fun backspace(page: Int) = Unit
    override fun submit(page: Int) = Unit

    override fun flip(page: Int, card: Int): FlipResult = act(FlipResult.Ignored) { it.flip(0, card) }
    override fun closeMismatch(page: Int) = act(Unit) { it.closeMismatch(0) }
    override fun pour(page: Int, from: Int, to: Int): PourResult = act(PourResult.Ignored) { it.pour(0, from, to) }
    override fun undo(page: Int): Boolean = act(false) { it.undo(0) }
    override fun restart(page: Int): Boolean = act(false) { it.restart(0) }
    override fun openCell(page: Int, cell: Int): MinesResult = act(MinesResult.Ignored) { it.openCell(0, cell) }
    override fun flagCell(page: Int, cell: Int): Boolean = act(false) { it.flagCell(0, cell) }
    override fun chordCell(page: Int, cell: Int): MinesResult = act(MinesResult.Ignored) { it.chordCell(0, cell) }
    override fun tapLight(page: Int, cell: Int): LightsResult = act(LightsResult.Ignored) { it.tapLight(0, cell) }
    override fun restartLights(page: Int): Boolean = act(false) { it.restartLights(0) }
    override fun slideTile(page: Int, cell: Int): SlideResult = act(SlideResult.Ignored) { it.slideTile(0, cell) }
    override fun restartSlide(page: Int): Boolean = act(false) { it.restartSlide(0) }
    override fun combineNumbers(page: Int, firstId: Int, op: Op, secondId: Int): TargetResult =
        act(TargetResult.Ignored) { it.combineNumbers(0, firstId, op, secondId) }
    override fun previewNumbers(page: Int, firstId: Int, op: Op, secondId: Int): Int? = feed?.previewNumbers(0, firstId, op, secondId)
    override fun undoNumbers(page: Int): Boolean = act(false) { it.undoNumbers(0) }
    override fun restartNumbers(page: Int): Boolean = act(false) { it.restartNumbers(0) }
    override fun turnPipe(page: Int, cell: Int): PipesResult = act(PipesResult.Ignored) { it.turnPipe(0, cell) }
    override fun restartPipes(page: Int): Boolean = act(false) { it.restartPipes(0) }
    override fun moveDisk(page: Int, from: Int, to: Int): HanoiResult = act(HanoiResult.Ignored) { it.moveDisk(0, from, to) }
    override fun restartHanoi(page: Int): Boolean = act(false) { it.restartHanoi(0) }
    override fun toggleQueen(page: Int, cell: Int): QueensResult = act(QueensResult.Ignored) { it.toggleQueen(0, cell) }
    override fun restartQueens(page: Int): Boolean = act(false) { it.restartQueens(0) }
    override fun tapTent(page: Int, cell: Int): TentsResult = act(TentsResult.Ignored) { it.tapTent(0, cell) }
    override fun restartTents(page: Int): Boolean = act(false) { it.restartTents(0) }
    override fun slideBlock(page: Int, piece: Int, to: Int): BlockOutResult = act(BlockOutResult.Ignored) { it.slideBlock(0, piece, to) }
    override fun restartBlockOut(page: Int): Boolean = act(false) { it.restartBlockOut(0) }
    override fun tapArrow(page: Int, cell: Int): ArrowsResult = act(ArrowsResult.Ignored) { it.tapArrow(0, cell) }
    override fun restartArrows(page: Int): Boolean = act(false) { it.restartArrows(0) }
    override fun tapAxisSum(page: Int, cell: Int): AxisSumResult = act(AxisSumResult.Ignored) { it.tapAxisSum(0, cell) }
    override fun restartAxisSum(page: Int): Boolean = act(false) { it.restartAxisSum(0) }
    override fun slideBall(page: Int, dir: Int): BallSlideResult = act(BallSlideResult.Ignored) { it.slideBall(0, dir) }
    override fun undoBall(page: Int): Boolean = act(false) { it.undoBall(0) }
    override fun restartBall(page: Int): Boolean = act(false) { it.restartBall(0) }
    override fun startFlow(page: Int, cell: Int): Boolean = act(false) { it.startFlow(0, cell) }
    override fun extendFlow(page: Int, cell: Int): Boolean = act(false) { it.extendFlow(0, cell) }
    override fun endFlow(page: Int): FlowResult = act(FlowResult.Ignored) { it.endFlow(0) }
    override fun restartFlow(page: Int): Boolean = act(false) { it.restartFlow(0) }
    override fun moveStick(page: Int, move: MatchMove): MatchResult = act(MatchResult.Ignored) { it.moveStick(0, move) }
    override fun undoStick(page: Int): Boolean = act(false) { it.undoStick(0) }
    override fun turnMirror(page: Int, cell: Int): LaserResult = act(LaserResult.Ignored) { it.turnMirror(0, cell) }
    override fun restartLasers(page: Int): Boolean = act(false) { it.restartLasers(0) }
    override fun moveNode(page: Int, node: Int, x: Int, y: Int): Boolean = act(false) { it.moveNode(0, node, x, y) }
    override fun dropNode(page: Int): UntangleResult = act(UntangleResult.Ignored) { it.dropNode(0) }
    override fun restartUntangle(page: Int): Boolean = act(false) { it.restartUntangle(0) }
    override fun submitFruit(page: Int, answer: Int): FruitResult = act(FruitResult.Ignored) { it.submitFruit(0, answer) }
    override fun submitCode(page: Int, guess: List<Int>): CodeResult = act(CodeResult.Ignored) { it.submitCode(0, guess) }
    override fun placeRect(page: Int, rect: Rect): RectResult = act(RectResult.Ignored) { it.placeRect(0, rect) }
    override fun tapFlashTile(page: Int, tile: Int): FlashResult = act(FlashResult.Ignored) { it.tapFlashTile(0, tile) }
    override fun startFlash(page: Int): Boolean = act(false) { it.startFlash(0) }
    override fun restartFlash(page: Int): Boolean = act(false) { it.restartFlash(0) }
    override fun pickCube(page: Int, pick: Int): CubeResult = act(CubeResult.Ignored) { it.pickCube(0, pick) }
    override fun startColorSeq(page: Int): Boolean = act(false) { it.startColorSeq(0) }
    override fun restartColorSeq(page: Int): Boolean = act(false) { it.restartColorSeq(0) }
    override fun tapColorButton(page: Int, button: Int): ColorSeqResult = act(ColorSeqResult.Ignored) { it.tapColorButton(0, button) }
    override fun removeRect(page: Int, column: Int, row: Int): Boolean = act(false) { it.removeRect(0, column, row) }
    override fun restartRects(page: Int): Boolean = act(false) { it.restartRects(0) }
    override fun tapLoneCell(page: Int, cell: Int): LoneResult = act(LoneResult.Ignored) { it.tapLone(0, cell) }
    override fun restartLone(page: Int): Boolean = act(false) { it.restartLone(0) }
    override fun tapBinCell(page: Int, cell: Int): BinResult = act(BinResult.Ignored) { it.tapBin(0, cell) }
    override fun restartBin(page: Int): Boolean = act(false) { it.restartBin(0) }
    override fun tapLampCell(page: Int, cell: Int): LampResult = act(LampResult.Ignored) { it.tapLamp(0, cell) }
    override fun restartLamps(page: Int): Boolean = act(false) { it.restartLamps(0) }
    override fun putGlNumber(page: Int, cell: Int, value: Int): GlResult = act(GlResult.Ignored) { it.putGl(0, cell, value) }
    override fun restartGl(page: Int): Boolean = act(false) { it.restartGl(0) }
    override fun tapFenceEdge(page: Int, edge: Int): FenceResult = act(FenceResult.Ignored) { it.tapFence(0, edge) }
    override fun restartFences(page: Int): Boolean = act(false) { it.restartFences(0) }
    override fun tapMirrorCell(page: Int, cell: Int): MirrorResult = act(MirrorResult.Ignored) { it.tapMirror(0, cell) }
    override fun restartMirror(page: Int): Boolean = act(false) { it.restartMirror(0) }
    override fun swapLetters(page: Int, a: Int, b: Int): LetterSwapResult = act(LetterSwapResult.Ignored) { it.swapLetters(0, a, b) }
    override fun undoLetterSwap(page: Int): Boolean = act(false) { it.undoLetterSwap(0) }
    override fun restartLetterSwap(page: Int): Boolean = act(false) { it.restartLetterSwap(0) }
    override fun submitLadderWord(page: Int, word: String): WordLadderResult = act(WordLadderResult.Ignored) { it.submitLadderWord(0, word) }
    override fun undoWordLadder(page: Int): Boolean = act(false) { it.undoWordLadder(0) }
    override fun restartWordLadder(page: Int): Boolean = act(false) { it.restartWordLadder(0) }
    override fun pickOdd(page: Int, pick: Int): OddResult = act(OddResult.Ignored) { it.pickOdd(0, pick) }
    override fun startAngle(page: Int): Boolean = act(false) { it.startAngle(0) }
    override fun restartAngle(page: Int): Boolean = act(false) { it.restartAngle(0) }
    override fun submitAngle(page: Int, degrees: Int): AngleResult = act(AngleResult.Ignored) { it.submitAngle(0, degrees) }
    override fun nextAngle(page: Int): Boolean = act(false) { it.nextAngle(0) }
    override fun startDots(page: Int): Boolean = act(false) { it.startDots(0) }
    override fun restartDots(page: Int): Boolean = act(false) { it.restartDots(0) }
    override fun submitDots(page: Int, number: Int): DotResult = act(DotResult.Ignored) { it.submitDots(0, number) }
    override fun nextDots(page: Int): Boolean = act(false) { it.nextDots(0) }
    override fun restartFill(page: Int): Boolean = act(false) { it.restartFill(0) }
    override fun submitHuntPath(page: Int, cells: List<Int>): WordHuntResult = act(WordHuntResult.Ignored) { it.submitHuntPath(0, cells) }
    override fun selectHuntPath(page: Int, cells: List<Int>) { act(Unit) { it.selectHuntPath(0, cells) } }
    override fun restartHunt(page: Int): Boolean = act(false) { it.restartHunt(0) }
    override fun submitFill(page: Int, percent: Int): FillResult = act(FillResult.Ignored) { it.submitFill(0, percent) }
    override fun nextFill(page: Int): Boolean = act(false) { it.nextFill(0) }
    override fun restartExit(page: Int): Boolean = act(false) { it.restartExit(0) }
    override fun submitExit(page: Int, pick: Int): ExitResult = act(ExitResult.Ignored) { it.submitExit(0, pick) }
    override fun nextExit(page: Int): Boolean = act(false) { it.nextExit(0) }
    override fun restartFind(page: Int): Boolean = act(false) { it.restartFind(0) }
    override fun submitFind(page: Int, pick: String): FindResult = act(FindResult.Ignored) { it.submitFind(0, pick) }
    override fun nextFind(page: Int): Boolean = act(false) { it.nextFind(0) }
    override fun restartWhich(page: Int): Boolean = act(false) { it.restartWhich(0) }
    override fun submitWhich(page: Int, pick: String): WhichResult = act(WhichResult.Ignored) { it.submitWhich(0, pick) }
    override fun nextWhich(page: Int): Boolean = act(false) { it.nextWhich(0) }
    override fun putCrossDigit(page: Int, cell: Int, digit: Int): CrossResult = act(CrossResult.Ignored) { it.putCross(0, cell, digit) }
    override fun restartCross(page: Int): Boolean = act(false) { it.restartCross(0) }
    override fun tapTopicWord(page: Int, word: Int): TopicGroupsResult = act(TopicGroupsResult.Ignored) { it.tapTopicWord(0, word) }
    override fun shuffleTopicWords(page: Int): Boolean = act(false) { it.shuffleTopicWords(0) }
    override fun clearTopicSelection(page: Int): Boolean = act(false) { it.clearTopicSelection(0) }
    override fun paintNonogram(page: Int, from: Int, to: Int, value: Int): NonogramResult = act(NonogramResult.Ignored) { it.paintNonogram(0, from, to, value) }
    override fun restartNonogram(page: Int): Boolean = act(false) { it.restartNonogram(0) }
    override fun dragLine(page: Int, cell: Int): LineResult = act(LineResult.Ignored) { it.dragLine(0, cell) }
    override fun tapLine(page: Int, cell: Int): LineResult = act(LineResult.Ignored) { it.tapLine(0, cell) }
    override fun undoLine(page: Int): Boolean = act(false) { it.undoLine(0) }
    override fun restartLine(page: Int): Boolean = act(false) { it.restartLine(0) }
    override fun hintLine(page: Int): List<Int>? = act(null) { it.hintLine(0) }
    override fun placeDigit(page: Int, cell: Int, digit: Int): SudokuResult = act(SudokuResult.Ignored) { it.placeDigit(0, cell, digit) }
    override fun toggleNote(page: Int, cell: Int, digit: Int): SudokuResult = act(SudokuResult.Ignored) { it.toggleNote(0, cell, digit) }
    override fun eraseCell(page: Int, cell: Int): SudokuResult = act(SudokuResult.Ignored) { it.eraseCell(0, cell) }

    /** The heart on the result of today's puzzle. */
    override fun toggleFavorite(resultId: String) {
        repository.setFavorite(resultId, !repository.isFavorite(resultId), now())
        publish()
        onLocalChange()
    }

    private fun publish() {
        _ui.value = snapshot()
    }

    private fun snapshot(): DailyGameUi {
        val today = IstanbulDay.dayIndex(now())
        val game = gameOf(today)
        val id = dailyGameId(today, game)
        val history = repository.history()
        val result = history.firstOrNull { it.id == id }
        val page = feed?.snapshot()?.pages?.firstOrNull() ?: solved?.takeIf { result != null }
        return DailyGameUi(
            day = today,
            game = game,
            phase = if (result != null || page?.isFinished == true) DailyGamePhase.Finished else DailyGamePhase.Playing,
            page = page,
            result = result,
            dayStreak = DayStreaks.compute(history.filter { it.mode == Mode.DAILY }.map { it.dayIndex }, today, pro.isPro.value),
            favoriteIds = repository.favoriteResults().map { it.id }.toSet(),
        )
    }
}
