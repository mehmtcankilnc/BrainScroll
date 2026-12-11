package com.mehmtcan.brainscroll.game.wordle

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.PagePlan
import com.mehmtcan.brainscroll.game.PendingRound
import com.mehmtcan.brainscroll.game.GameLevels
import com.mehmtcan.brainscroll.game.FeedRound
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.GameAffinity
import com.mehmtcan.brainscroll.game.PageOutcome
import com.mehmtcan.brainscroll.game.PageSnapshot
import com.mehmtcan.brainscroll.game.memory.FlipResult
import com.mehmtcan.brainscroll.game.hanoi.HanoiGenerator
import com.mehmtcan.brainscroll.game.hanoi.HanoiResult
import com.mehmtcan.brainscroll.game.hanoi.HanoiRound
import com.mehmtcan.brainscroll.game.queens.QueensGenerator
import com.mehmtcan.brainscroll.game.queens.QueensResult
import com.mehmtcan.brainscroll.game.queens.QueensRound
import com.mehmtcan.brainscroll.game.blockout.BlockOutGenerator
import com.mehmtcan.brainscroll.game.blockout.BlockOutResult
import com.mehmtcan.brainscroll.game.blockout.BlockOutRound
import com.mehmtcan.brainscroll.game.nonogram.NonogramGenerator
import com.mehmtcan.brainscroll.game.nonogram.NonogramResult
import com.mehmtcan.brainscroll.game.nonogram.NonogramRound
import com.mehmtcan.brainscroll.game.arrows.ArrowsGenerator
import com.mehmtcan.brainscroll.game.axissum.AxisSumGenerator
import com.mehmtcan.brainscroll.game.axissum.AxisSumResult
import com.mehmtcan.brainscroll.game.axissum.AxisSumRound
import com.mehmtcan.brainscroll.game.ballslide.BallSlideGenerator
import com.mehmtcan.brainscroll.game.ballslide.BallSlideResult
import com.mehmtcan.brainscroll.game.ballslide.BallSlideRound
import com.mehmtcan.brainscroll.game.colorflow.FlowGenerator
import com.mehmtcan.brainscroll.game.colorflow.FlowResult
import com.mehmtcan.brainscroll.game.colorflow.FlowRound
import com.mehmtcan.brainscroll.game.fruitmath.FruitGenerator
import com.mehmtcan.brainscroll.game.fruitmath.FruitResult
import com.mehmtcan.brainscroll.game.fruitmath.FruitRound
import com.mehmtcan.brainscroll.game.codebreaker.CodeGenerator
import com.mehmtcan.brainscroll.game.codebreaker.CodeResult
import com.mehmtcan.brainscroll.game.codebreaker.CodeRound
import com.mehmtcan.brainscroll.game.fences.FenceGenerator
import com.mehmtcan.brainscroll.game.fences.FenceResult
import com.mehmtcan.brainscroll.game.fences.FenceRound
import com.mehmtcan.brainscroll.game.crosssum.CrossGenerator
import com.mehmtcan.brainscroll.game.crosssum.CrossResult
import com.mehmtcan.brainscroll.game.crosssum.CrossRound
import com.mehmtcan.brainscroll.game.letterswap.LetterSwapGenerator
import com.mehmtcan.brainscroll.game.letterswap.LetterSwapResult
import com.mehmtcan.brainscroll.game.letterswap.LetterSwapRound
import com.mehmtcan.brainscroll.game.anglesense.AngleGenerator
import com.mehmtcan.brainscroll.game.anglesense.AngleResult
import com.mehmtcan.brainscroll.game.anglesense.AngleRound
import com.mehmtcan.brainscroll.game.dotcount.DotGenerator
import com.mehmtcan.brainscroll.game.dotcount.DotResult
import com.mehmtcan.brainscroll.game.dotcount.DotRound
import com.mehmtcan.brainscroll.game.exitpath.ExitGenerator
import com.mehmtcan.brainscroll.game.exitpath.ExitResult
import com.mehmtcan.brainscroll.game.exitpath.ExitRound
import com.mehmtcan.brainscroll.game.findcountry.FindGenerator
import com.mehmtcan.brainscroll.game.findcountry.FindResult
import com.mehmtcan.brainscroll.game.findcountry.FindRound
import com.mehmtcan.brainscroll.game.whichcountry.WhichGenerator
import com.mehmtcan.brainscroll.game.whichcountry.WhichResult
import com.mehmtcan.brainscroll.game.whichcountry.WhichRound
import com.mehmtcan.brainscroll.game.map.WorldMap
import com.mehmtcan.brainscroll.game.fillratio.FillGenerator
import com.mehmtcan.brainscroll.game.fillratio.FillResult
import com.mehmtcan.brainscroll.game.fillratio.FillRound
import com.mehmtcan.brainscroll.game.wordladder.WordLadderGenerator
import com.mehmtcan.brainscroll.game.wordladder.WordLadderResult
import com.mehmtcan.brainscroll.game.wordladder.WordLadderRound
import com.mehmtcan.brainscroll.game.wordhunt.WordHuntGenerator
import com.mehmtcan.brainscroll.game.wordhunt.WordHuntResult
import com.mehmtcan.brainscroll.game.wordhunt.WordHuntRound
import com.mehmtcan.brainscroll.game.mirror.MirrorGenerator
import com.mehmtcan.brainscroll.game.mirror.MirrorResult
import com.mehmtcan.brainscroll.game.mirror.MirrorRound
import com.mehmtcan.brainscroll.game.oddone.OddGenerator
import com.mehmtcan.brainscroll.game.oddone.OddResult
import com.mehmtcan.brainscroll.game.oddone.OddRound
import com.mehmtcan.brainscroll.game.greaterless.GlGenerator
import com.mehmtcan.brainscroll.game.greaterless.GlResult
import com.mehmtcan.brainscroll.game.greaterless.GlRound
import com.mehmtcan.brainscroll.game.lamps.LampGenerator
import com.mehmtcan.brainscroll.game.lamps.LampResult
import com.mehmtcan.brainscroll.game.lamps.LampRound
import com.mehmtcan.brainscroll.game.lonenumber.LoneGenerator
import com.mehmtcan.brainscroll.game.lonenumber.LoneResult
import com.mehmtcan.brainscroll.game.lonenumber.LoneRound
import com.mehmtcan.brainscroll.game.zerosones.BinGenerator
import com.mehmtcan.brainscroll.game.zerosones.BinResult
import com.mehmtcan.brainscroll.game.zerosones.BinRound
import com.mehmtcan.brainscroll.game.rectangles.Rect
import com.mehmtcan.brainscroll.game.flashgrid.FlashGenerator
import com.mehmtcan.brainscroll.game.colorseq.ColorSeqGenerator
import com.mehmtcan.brainscroll.game.cubefold.CubeFoldGenerator
import com.mehmtcan.brainscroll.game.cubefold.CubeFoldRound
import com.mehmtcan.brainscroll.game.cubefold.CubeResult
import com.mehmtcan.brainscroll.game.colorseq.ColorSeqResult
import com.mehmtcan.brainscroll.game.colorseq.ColorSeqRound
import com.mehmtcan.brainscroll.game.flashgrid.FlashResult
import com.mehmtcan.brainscroll.game.flashgrid.FlashRound
import com.mehmtcan.brainscroll.game.rectangles.RectGenerator
import com.mehmtcan.brainscroll.game.rectangles.RectResult
import com.mehmtcan.brainscroll.game.rectangles.RectRound
import com.mehmtcan.brainscroll.game.lasers.LaserGenerator
import com.mehmtcan.brainscroll.game.untangle.UntangleGenerator
import com.mehmtcan.brainscroll.game.untangle.UntangleResult
import com.mehmtcan.brainscroll.game.untangle.UntangleRound
import com.mehmtcan.brainscroll.game.lasers.LaserResult
import com.mehmtcan.brainscroll.game.lasers.LaserRound
import com.mehmtcan.brainscroll.game.matchsticks.MatchGenerator
import com.mehmtcan.brainscroll.game.matchsticks.MatchMove
import com.mehmtcan.brainscroll.game.matchsticks.MatchResult
import com.mehmtcan.brainscroll.game.matchsticks.MatchRound
import com.mehmtcan.brainscroll.game.topicgroups.TopicGroupsGenerator
import com.mehmtcan.brainscroll.game.topicgroups.TopicGroupsResult
import com.mehmtcan.brainscroll.game.topicgroups.TopicGroupsRound
import com.mehmtcan.brainscroll.game.arrows.ArrowsResult
import com.mehmtcan.brainscroll.game.arrows.ArrowsRound
import com.mehmtcan.brainscroll.game.tents.TentsGenerator
import com.mehmtcan.brainscroll.game.tents.TentsResult
import com.mehmtcan.brainscroll.game.tents.TentsRound
import com.mehmtcan.brainscroll.game.lights.LightsResult
import com.mehmtcan.brainscroll.game.lights.LightsRound
import com.mehmtcan.brainscroll.game.line.LineGenerator
import com.mehmtcan.brainscroll.game.line.LinePuzzle
import com.mehmtcan.brainscroll.game.line.LineResult
import com.mehmtcan.brainscroll.game.line.LineRound
import com.mehmtcan.brainscroll.game.mines.MinesResult
import com.mehmtcan.brainscroll.game.pipes.PipesGenerator
import com.mehmtcan.brainscroll.game.pipes.PipesResult
import com.mehmtcan.brainscroll.game.pipes.PipesRound
import com.mehmtcan.brainscroll.game.mines.MinesRound
import com.mehmtcan.brainscroll.game.memory.MemoryGame
import com.mehmtcan.brainscroll.game.memory.MemoryRound
import com.mehmtcan.brainscroll.game.tubes.PourResult
import com.mehmtcan.brainscroll.game.tubes.TubesGame
import com.mehmtcan.brainscroll.game.slide.SlideResult
import com.mehmtcan.brainscroll.game.slide.SlideRound
import com.mehmtcan.brainscroll.game.sudoku.SudokuResult
import com.mehmtcan.brainscroll.game.target.Op
import com.mehmtcan.brainscroll.game.target.TargetGenerator
import com.mehmtcan.brainscroll.game.target.TargetResult
import com.mehmtcan.brainscroll.game.target.TargetRound
import com.mehmtcan.brainscroll.game.sudoku.SudokuRound
import com.mehmtcan.brainscroll.game.sudoku.SudokuVariant
import com.mehmtcan.brainscroll.game.tubes.TubesRound
import kotlin.random.Random

/** Everything the feed screen draws. */
data class FeedSnapshot(
    /** One entry per page of the feed, in order, whatever the game of that page. */
    val pages: List<PageSnapshot>,
    /** The language of the pages of other games and the first of [wordLanguages]. */
    val language: Language,
    /** The languages the word puzzles of this feed come in, one or more. */
    val wordLanguages: List<Language>,
    /** Puzzles solved in this feed without the guide, all games together. Nothing but a new feed (or a new start of the app) resets it: a loss, or leaving a puzzle unfinished, does not. */
    val solvedCount: Int,
    /** A puzzle was started and not finished: there is a feed to go on with. */
    val hasUnfinished: Boolean,
    /** The level of each page, in the order of [pages]. */
    val difficulties: List<Difficulty> = emptyList(),
) {
    /**
     * The word puzzles among the pages, in order. This is the same as [pages] in a feed that only has word puzzles,
     * which is what most of the word puzzle tests use.
     */
    val rounds: List<RoundSnapshot> get() = pages.filterIsInstance<RoundSnapshot>()
}

/**
 * The endless feed, generated locally (docs/decisions.md). Its pages are different games, in the order of [games]
 * (word puzzle, memory match, word puzzle, ...).
 *
 * Rules:
 * - Answer streak: +1 for a win, back to 0 for a loss, in any game. Leaving a puzzle unfinished does not break it.
 * - Word answers do not repeat until the whole pool of that language has been used.
 * - The word puzzles come in one or more languages ([setWordLanguages]); with several, each puzzle gets one of them
 *   at random. The other games do not use a language.
 */
class EndlessFeed(
    private val wordLists: Map<Language, WordList>,
    startLanguage: Language,
    private val random: Random = Random.Default,
    private val store: FeedStore = NoFeedStore,
    /** Unfinished puzzles from an earlier run. They become the first pages, in their saved order. */
    restored: List<StoredRound> = emptyList(),
    /** How many puzzles were already solved in this flow when the feed was made (a feed that goes on after the last page was finished). */
    startSolved: Int = 0,
    private val now: () -> Long = { 0L },
    private val newId: () -> String = { Random.nextLong().toULong().toString(16) },
    /** The games of the feed and their order: each page is followed by the next game in this list, round and round. */
    games: List<GameKind> = listOf(GameKind.Word),
    /** The languages of the word puzzles; each new word puzzle is in one of them, chosen at random. */
    startLanguages: List<Language> = listOf(startLanguage),
    /** The level of each game's new boards; a game that is not in the map is medium. */
    difficulties: Map<GameKind, Difficulty> = emptyMap(),
    /** Makes the board of a new one-line page. The daily puzzle gives the board of its day; the default is a random 5x5 one. */
    private val lineBoard: (Random) -> LinePuzzle = { LineGenerator.generate(it.nextLong(), size = 5, checkpoints = 4) },
    /**
     * When true a new page is first only a [PendingRound]: the feed decides everything about it, and the board is made later by the
     * caller (see [takePlans], [build] and [fill]), on another thread if it likes. When false (the default) the board is made on the spot.
     */
    private val buildInBackground: Boolean = false,
    /** The countries of the map games (find the country); empty where no such game is in the feed. */
    private val worldMap: WorldMap = WorldMap.Empty,
    /**
     * What the feed has learned about the games the player likes. With it the next game is chosen by weighted dice, and the
     * pages the player leaves behind teach it; without it (the default) the games come one after the other in the order of [games].
     */
    private val affinity: GameAffinity? = null,
    /**
     * Games the player did not switch on that may still show up now and then as suggestions (only with [affinity]; the ones the
     * player seems to like come more often). Empty: only the games that are on.
     */
    suggested: List<GameKind> = emptyList(),
) {
    private var suggested: List<GameKind> = suggested

    /** Every game this feed can show, in order. [games] is the part of it the player switched on. */
    private val allGames: List<GameKind> = games
    private var games: List<GameKind> = games

    private var levels: Map<GameKind, Difficulty> = difficulties

    /** The level each round was made for, by round id. A round restored from storage keeps the level it was saved with. */
    private val roundLevels = mutableMapOf<String, Difficulty>()

    private val rounds = mutableListOf<FeedRound>()

    /** The plans of the pages that wait for their board (see [buildInBackground]), in the order they were made. */
    private val pendingPlans = mutableListOf<PagePlan>()
    private val counted = mutableSetOf<Int>()

    /** Rounds that were played again from the history: their result is kept, but a win does not raise [solvedCount]. */
    private val replays = mutableSetOf<String>()
    private val bags = mutableMapOf<Language, ArrayDeque<String>>()

    /** The page that is on the screen, or null while the feed is not (see [pageShown]). */
    private var shownPage: Int? = null

    var wordLanguages: List<Language> = startLanguages.ifEmpty { listOf(startLanguage) }
        private set

    /** The language for everything that is not a word puzzle: the first of [wordLanguages]. */
    val language: Language get() = wordLanguages.first()
    var solvedCount = startSolved
        private set
    val size: Int get() = rounds.size

    init {
        if (GameKind.Word in games) wordLanguages.forEach { require(wordLists.containsKey(it)) { "no word list for $it" } }
        require(games.isNotEmpty()) { "a feed needs at least one game" }
        for (stored in restored) {
            val round: FeedRound? = when (stored.game) {
                GameKind.Word -> wordLists[stored.language]?.let { WordleRound.restore(rounds.size, stored, it) }
                GameKind.Memory -> MemoryRound.restore(rounds.size, stored, now)
                GameKind.Tubes -> TubesRound.restore(rounds.size, stored, now)
                GameKind.Mines -> MinesRound.restore(rounds.size, stored, now)
                GameKind.Sudoku, GameKind.Jigsaw -> SudokuRound.restore(rounds.size, stored, now)
                GameKind.Lights -> LightsRound.restore(rounds.size, stored, now)
                GameKind.Slide -> SlideRound.restore(rounds.size, stored, now)
                GameKind.Target -> TargetRound.restore(rounds.size, stored, now)
                GameKind.Pipes -> PipesRound.restore(rounds.size, stored, now)
                GameKind.Hanoi -> HanoiRound.restore(rounds.size, stored, now)
                GameKind.Queens -> QueensRound.restore(rounds.size, stored, now)
                GameKind.Tents -> TentsRound.restore(rounds.size, stored, now)
                GameKind.BlockOut -> BlockOutRound.restore(rounds.size, stored, now)
                GameKind.Arrows -> ArrowsRound.restore(rounds.size, stored, now)
                GameKind.Nonogram -> NonogramRound.restore(rounds.size, stored, now)
                GameKind.AxisSum -> AxisSumRound.restore(rounds.size, stored, now)
                GameKind.BallSlide -> BallSlideRound.restore(rounds.size, stored, now)
                GameKind.ColorFlow -> FlowRound.restore(rounds.size, stored, now)
                GameKind.TopicGroups -> TopicGroupsRound.restore(rounds.size, stored, now)
                GameKind.Matchsticks -> MatchRound.restore(rounds.size, stored, now)
                GameKind.Lasers -> LaserRound.restore(rounds.size, stored, now)
                GameKind.Untangle -> UntangleRound.restore(rounds.size, stored, now)
                GameKind.FruitMath -> FruitRound.restore(rounds.size, stored, now)
                GameKind.CodeBreaker -> CodeRound.restore(rounds.size, stored, now)
                GameKind.Rectangles -> RectRound.restore(rounds.size, stored, now)
                GameKind.FlashGrid -> FlashRound.restore(rounds.size, stored, now)
                GameKind.LoneNumber -> LoneRound.restore(rounds.size, stored, now)
                GameKind.ZerosOnes -> BinRound.restore(rounds.size, stored, now)
                GameKind.Lamps -> LampRound.restore(rounds.size, stored, now)
                GameKind.GreaterLess -> GlRound.restore(rounds.size, stored, now)
                GameKind.Fences -> FenceRound.restore(rounds.size, stored, now)
                GameKind.Mirror -> MirrorRound.restore(rounds.size, stored, now)
                GameKind.OddOne -> OddRound.restore(rounds.size, stored, now)
                GameKind.ColorSeq -> ColorSeqRound.restore(rounds.size, stored, now)
                GameKind.CubeFold -> CubeFoldRound.restore(rounds.size, stored, now)
                GameKind.LetterSwap -> LetterSwapRound.restore(rounds.size, stored, now)
                GameKind.WordLadder -> WordLadderRound.restore(rounds.size, stored, wordLists[stored.language], now)
                GameKind.AngleSense -> AngleRound.restore(rounds.size, stored, now)
                GameKind.DotCount -> DotRound.restore(rounds.size, stored, now)
                GameKind.FillRatio -> FillRound.restore(rounds.size, stored, now)
                GameKind.WordHunt -> WordHuntRound.restore(rounds.size, stored, now)
                GameKind.ExitPath -> ExitRound.restore(rounds.size, stored, now)
                GameKind.FindCountry -> FindRound.restore(rounds.size, stored, worldMap, now)
                GameKind.WhichCountry, GameKind.FindCapital -> WhichRound.restore(rounds.size, stored, worldMap, now)
                GameKind.CrossSum -> CrossRound.restore(rounds.size, stored, now)
                GameKind.Line -> LineRound.restore(rounds.size, stored, now)
            }
            if (round != null) {
                rounds += round
                roundLevels[round.id] = stored.difficulty
            }
        }
        // Rounds restored from storage were re-numbered from 0, so save them again with their new position.
        rounds.forEach { persist(it) }
    }

    /** Makes sure rounds `0 until count` exist. */
    fun ensureSize(count: Int) {
        while (rounds.size < count) rounds += newRound(rounds.size, nextKind())
    }

    /**
     * The game of the next page: the one after the game of the last page in [games], round and round. Going by the
     * last page (not by the page number) keeps the order right after a restart, when only the started puzzles are
     * brought back and they are numbered again from zero.
     */
    private fun nextKind(): GameKind = chooseKind(rounds.lastOrNull()?.kind, rounds.takeLast(RECENT_PAGES).map { it.kind }, opening = rounds.isEmpty())

    private fun kindAfter(previous: GameKind?): GameKind = chooseKind(previous, emptyList(), opening = previous == null)

    /** With [affinity] a weighted draw (the first page of a feed leans harder on what the player likes); without it the next game of the list. */
    private fun chooseKind(previous: GameKind?, recent: List<GameKind>, opening: Boolean): GameKind {
        if (affinity != null) {
            // Now and then a game the player did not switch on, but never as the first page of a feed.
            if (suggested.isNotEmpty() && !opening && random.nextDouble() < SUGGESTION_RATE) {
                return affinity.pick(suggested, previous, random, recent)
            }
            return affinity.pick(games, previous, random, recent, sharpen = if (opening) OPENING_SHARPEN else 1.0)
        }
        if (previous == null) return games.first()
        val at = games.indexOf(previous)
        return if (at < 0) games.first() else games[(at + 1) % games.size]
    }

    /** Marks the round [id] as played again from the history (a favorite): its win leaves the solved count as it is. */
    fun markAsReplay(id: String) {
        replays += id
    }

    /** The level of the new boards of [kind]. */
    fun difficultyOf(kind: GameKind): Difficulty = levels[kind] ?: Difficulty.DEFAULT

    /**
     * Changes the level of the boards of [kind] that come from now on. Pages of that game from [fromIndex] on that were not
     * touched and were made for another level are drawn again; started and finished pages stay as they are.
     */
    fun setDifficulty(kind: GameKind, difficulty: Difficulty, fromIndex: Int) {
        if (difficultyOf(kind) == difficulty) return
        levels = levels + (kind to difficulty)
        for (i in fromIndex.coerceAtLeast(0) until rounds.size) {
            val round = rounds[i]
            if (round.kind == kind && round.isUntouched && !round.assisted && levelOf(round) != difficulty) rounds[i] = newRound(i, kind)
        }
    }

    private fun levelOf(round: FeedRound): Difficulty = roundLevels[round.id] ?: Difficulty.DEFAULT

    private fun stored(round: FeedRound): StoredRound = round.toStored().copy(difficulty = levelOf(round))

    /** The games that are switched on, in feed order. */
    val enabledGames: List<GameKind> get() = games

    /**
     * Switches games on or off for the pages that are still to come. Pages from [fromIndex] on that were not touched
     * and belong to a game that is now off are replaced; started and finished pages stay as they are.
     * At least one game stays on: an empty [enabled] (or one with no known game) changes nothing.
     */
    fun setEnabledGames(enabled: Set<GameKind>, fromIndex: Int) {
        val next = allGames.filter { it in enabled }
        if (next.isEmpty() || next == games) return
        games = next
        for (i in fromIndex.coerceAtLeast(0) until rounds.size) {
            val round = rounds[i]
            if (round.isUntouched && !round.assisted && round.kind !in games && round.kind !in suggested) {
                rounds[i] = newRound(i, kindAfter(rounds.getOrNull(i - 1)?.kind))
            }
        }
    }

    /**
     * Sets the games that may be suggested besides the ones that are on (see the constructor). Untouched pages from [fromIndex] on
     * of a game that is neither on nor suggested any more are replaced.
     */
    fun setSuggested(list: List<GameKind>, fromIndex: Int) {
        if (list == suggested) return
        suggested = list
        for (i in fromIndex.coerceAtLeast(0) until rounds.size) {
            val round = rounds[i]
            if (round.isUntouched && !round.assisted && round.kind !in games && round.kind !in suggested) {
                rounds[i] = newRound(i, kindAfter(rounds.getOrNull(i - 1)?.kind))
            }
        }
    }

    /**
     * Changes the languages of the word puzzles that come from now on. Word pages from [fromIndex] on that were not
     * touched and are in a language that is now off are drawn again; puzzles that were started keep the language they
     * began in. An empty [languages] (or one with no known language) changes nothing.
     */
    fun setWordLanguages(languages: Set<Language>, fromIndex: Int) {
        val next = Language.entries.filter { it in languages && wordLists.containsKey(it) }
        if (next.isEmpty() || next == wordLanguages) return
        wordLanguages = next
        for (i in fromIndex.coerceAtLeast(0) until rounds.size) {
            val round = rounds[i]
            if (round is WordleRound && round.isUntouched && !round.assisted && round.language !in next) rounds[i] = newRound(i, GameKind.Word)
            if (round is TopicGroupsRound && round.isUntouched && !round.assisted && round.language !in next) rounds[i] = newRound(i, GameKind.TopicGroups)
            if (round is LetterSwapRound && round.isUntouched && !round.assisted && round.language !in next) rounds[i] = newRound(i, GameKind.LetterSwap)
            if (round is WordLadderRound && round.isUntouched && !round.assisted && round.language !in next) rounds[i] = newRound(i, GameKind.WordLadder)
            if (round is WordHuntRound && round.isUntouched && !round.assisted && round.language !in next) rounds[i] = newRound(i, GameKind.WordHunt)
            // A page that is still being made was planned in a language that is now off.
            if (round is PendingRound && round.plan.wordLanguage != null && round.plan.wordLanguage !in next) rounds[i] = newRound(i, round.kind)
        }
    }

    /** The same for a feed with one word language. */
    fun setWordLanguage(newLanguage: Language, fromIndex: Int) = setWordLanguages(setOf(newLanguage), fromIndex)

    // --- Word puzzle actions (ignored on a page of another game) ---

    fun type(index: Int, letter: Char) {
        val round = rounds[index] as? WordleRound ?: return
        round.type(letter)
        persist(round)
    }

    fun backspace(index: Int) {
        val round = rounds[index] as? WordleRound ?: return
        round.backspace()
        persist(round)
    }

    fun submit(index: Int) {
        val round = rounds[index] as? WordleRound ?: return
        round.submit()
        afterMove(index, round)
    }

    // --- Memory match actions (ignored on a page of another game) ---

    /** Turns over card [card] of the memory board on page [index]. */
    fun flip(index: Int, card: Int): FlipResult {
        val round = rounds[index] as? MemoryRound ?: return FlipResult.Ignored
        val result = round.flip(card)
        if (result != FlipResult.Ignored) afterMove(index, round)
        return result
    }

    /** Hides the mismatched pair of the memory board on page [index] (the screen calls this after its short pause). */
    fun closeMismatch(index: Int) {
        (rounds[index] as? MemoryRound)?.closeMismatch()
    }

    // --- Color tubes actions (ignored on a page of another game) ---

    /** Pours tube [from] into tube [to] on the tubes board of page [index]. */
    fun pour(index: Int, from: Int, to: Int): PourResult {
        val round = rounds[index] as? TubesRound ?: return PourResult.Ignored
        val result = round.pour(from, to)
        if (result != PourResult.Ignored) afterMove(index, round)
        return result
    }

    /** Takes back the last pour on page [index]. Returns false when there was nothing to take back. */
    fun undo(index: Int): Boolean {
        val round = rounds[index] as? TubesRound ?: return false
        return round.undo().also { if (it) persist(round) }
    }

    /** Puts the tubes of page [index] back as they were at the start. Returns false when nothing had changed. */
    fun restart(index: Int): Boolean {
        val round = rounds[index] as? TubesRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Minesweeper actions (ignored on a page of another game) ---

    /** Opens [cell] on the minesweeper board of page [index]. */
    fun openCell(index: Int, cell: Int): MinesResult {
        val round = rounds[index] as? MinesRound ?: return MinesResult.Ignored
        val result = round.open(cell)
        if (result != MinesResult.Ignored) afterMove(index, round)
        return result
    }

    /** Flags or unflags [cell] on page [index]. Returns false when that was not possible. */
    fun flagCell(index: Int, cell: Int): Boolean {
        val round = rounds[index] as? MinesRound ?: return false
        return round.flag(cell).also { if (it) persist(round) }
    }

    /** Opens the neighbors of the open number [cell] that are not flagged, when its flags match its number. */
    fun chordCell(index: Int, cell: Int): MinesResult {
        val round = rounds[index] as? MinesRound ?: return MinesResult.Ignored
        val result = round.chord(cell)
        if (result != MinesResult.Ignored) afterMove(index, round)
        return result
    }

    // --- Lights Out actions (ignored on a page of another game) ---

    /** Taps [cell] on the Lights Out board of page [index]. */
    fun tapLight(index: Int, cell: Int): LightsResult {
        val round = rounds[index] as? LightsRound ?: return LightsResult.Ignored
        val result = round.tap(cell)
        if (result != LightsResult.Ignored) afterMove(index, round)
        return result
    }

    /** Puts the lights of page [index] back as they were at the start. Returns false when nothing had changed. */
    fun restartLights(index: Int): Boolean {
        val round = rounds[index] as? LightsRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Sliding puzzle actions (ignored on a page of another game) ---

    /** Taps the tile in [cell] on the sliding puzzle of page [index]. */
    fun slideTile(index: Int, cell: Int): SlideResult {
        val round = rounds[index] as? SlideRound ?: return SlideResult.Ignored
        val result = round.slide(cell)
        if (result != SlideResult.Ignored) afterMove(index, round)
        return result
    }

    /** Puts the tiles of page [index] back as they were at the start. Returns false when nothing had changed. */
    fun restartSlide(index: Int): Boolean {
        val round = rounds[index] as? SlideRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Target number actions (ignored on a page of another game) ---

    /** Combines the numbers [firstId] and [secondId] with [op] on the target number game of page [index]. */
    fun combineNumbers(index: Int, firstId: Int, op: Op, secondId: Int): TargetResult {
        val round = rounds[index] as? TargetRound ?: return TargetResult.Ignored
        val result = round.combine(firstId, op, secondId)
        if (result != TargetResult.Ignored) afterMove(index, round)
        return result
    }

    /** What [firstId] [op] [secondId] would give on page [index], or null if it is not a move. Changes nothing. */
    fun previewNumbers(index: Int, firstId: Int, op: Op, secondId: Int): Int? =
        (rounds[index] as? TargetRound)?.preview(firstId, op, secondId)

    /** Takes back the last operation on page [index]. Returns false when there was nothing to take back. */
    fun undoNumbers(index: Int): Boolean {
        val round = rounds[index] as? TargetRound ?: return false
        return round.undo().also { if (it) persist(round) }
    }

    /** Puts the numbers of page [index] back as they were at the start. Returns false when nothing had been done. */
    fun restartNumbers(index: Int): Boolean {
        val round = rounds[index] as? TargetRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Pipes actions (ignored on a page of another game) ---

    /** Turns the tile in [cell] on the pipes board of page [index]. */
    fun turnPipe(index: Int, cell: Int): PipesResult {
        val round = rounds[index] as? PipesRound ?: return PipesResult.Ignored
        val result = round.tap(cell)
        if (result != PipesResult.Ignored) afterMove(index, round)
        return result
    }

    /** Puts the tiles of page [index] back as they were at the start. Returns false when nothing had changed. */
    fun restartPipes(index: Int): Boolean {
        val round = rounds[index] as? PipesRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Hanoi actions (ignored on a page of another game) ---

    /** Moves the top disk of tower [from] onto tower [to] on the Hanoi board of page [index]. */
    fun moveDisk(index: Int, from: Int, to: Int): HanoiResult {
        val round = rounds[index] as? HanoiRound ?: return HanoiResult.Ignored
        val result = round.move(from, to)
        if (result != HanoiResult.Ignored) afterMove(index, round)
        return result
    }

    /** Puts the disks of page [index] back as they were at the start. Returns false when nothing had changed. */
    fun restartHanoi(index: Int): Boolean {
        val round = rounds[index] as? HanoiRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Queens actions (ignored on a page of another game) ---

    /** Taps [cell] on the queens board of page [index]: puts a queen there or takes the player's queen away. */
    fun toggleQueen(index: Int, cell: Int): QueensResult {
        val round = rounds[index] as? QueensRound ?: return QueensResult.Ignored
        val result = round.toggle(cell)
        if (result != QueensResult.Ignored) afterMove(index, round)
        return result
    }

    /** Takes away the queens the player put on page [index]. Returns false when there were none. */
    fun restartQueens(index: Int): Boolean {
        val round = rounds[index] as? QueensRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Tents actions (ignored on a page of another game) ---

    /** Taps [cell] on the tents board of page [index]: empty, tent, grass, empty. */
    fun tapTent(index: Int, cell: Int): TentsResult {
        val round = rounds[index] as? TentsRound ?: return TentsResult.Ignored
        val result = round.tap(cell)
        if (result != TentsResult.Ignored) afterMove(index, round)
        return result
    }

    /** Clears the marks on page [index]. Returns false when there were none. */
    fun restartTents(index: Int): Boolean {
        val round = rounds[index] as? TentsRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Arrow escape actions (ignored on a page of another game) ---

    /** Taps [cell] on the arrow escape board of page [index]: the arrow leaves, or it is a mistake. */
    fun tapArrow(index: Int, cell: Int): ArrowsResult {
        val round = rounds[index] as? ArrowsRound ?: return ArrowsResult.Ignored
        val result = round.tap(cell)
        if (result != ArrowsResult.Ignored) afterMove(index, round)
        return result
    }

    /** Puts the arrows of page [index] back. Returns false when none had left. */
    fun restartArrows(index: Int): Boolean {
        val round = rounds[index] as? ArrowsRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Axis sum actions (ignored on a page of another game) ---

    /** Taps [cell] on the axis sum board of page [index]: the number is erased, or brought back. */
    fun tapAxisSum(index: Int, cell: Int): AxisSumResult {
        val round = rounds[index] as? AxisSumRound ?: return AxisSumResult.Ignored
        val result = round.tap(cell)
        if (result != AxisSumResult.Ignored) afterMove(index, round)
        return result
    }

    /** Brings the numbers of page [index] back. Returns false when none was erased. */
    fun restartAxisSum(index: Int): Boolean {
        val round = rounds[index] as? AxisSumRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Ball slide actions (ignored on a page of another game) ---

    /** Slides the ball of page [index] in direction [dir] (see BallDir). */
    fun slideBall(index: Int, dir: Int): BallSlideResult {
        val round = rounds[index] as? BallSlideRound ?: return BallSlideResult.Ignored
        val result = round.slide(dir)
        if (result != BallSlideResult.Ignored) afterMove(index, round)
        return result
    }

    /** Takes the last slide of page [index] back. Returns false when there is none. */
    fun undoBall(index: Int): Boolean {
        val round = rounds[index] as? BallSlideRound ?: return false
        return round.undo().also { if (it) persist(round) }
    }

    /** Puts the ball of page [index] on its start again. Returns false when nothing was done yet. */
    fun restartBall(index: Int): Boolean {
        val round = rounds[index] as? BallSlideRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Color flow actions (ignored on a page of another game) ---

    /** A stroke begins on [cell] of the color flow board of page [index]. Returns false if it cannot begin there. */
    fun startFlow(index: Int, cell: Int): Boolean = (rounds[index] as? FlowRound)?.start(cell) ?: false

    /** The finger of the stroke on page [index] moves on to [cell]. Returns true if the board changed. */
    fun extendFlow(index: Int, cell: Int): Boolean = (rounds[index] as? FlowRound)?.extend(cell) ?: false

    /** The finger of the stroke on page [index] is lifted: the stroke counts, and the board is saved or finished. */
    fun endFlow(index: Int): FlowResult {
        val round = rounds[index] as? FlowRound ?: return FlowResult.Ignored
        val result = round.end()
        if (result != FlowResult.Ignored) afterMove(index, round)
        return result
    }

    /** Clears the paths of page [index]. Returns false when there were none. */
    fun restartFlow(index: Int): Boolean {
        val round = rounds[index] as? FlowRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Fruit equations actions (ignored on a page of another game) ---

    /** Gives [answer] for the last line of the fruit equations board of page [index]. */
    fun submitFruit(index: Int, answer: Int): FruitResult {
        val round = rounds[index] as? FruitRound ?: return FruitResult.Ignored
        val result = round.submit(answer)
        if (result != FruitResult.Ignored) afterMove(index, round)
        return result
    }

    // --- Flash grid actions (ignored on a page of another game) ---

    /** Start is pressed on the flash grid of page [index]: the first round is lit. Returns false if it was started already. */
    fun startFlash(index: Int): Boolean {
        val round = rounds[index] as? FlashRound ?: return false
        return round.start().also { if (it) persist(round) }
    }

    /** The flash grid of page [index] is started over with other tiles. Returns false if there was nothing to start over. */
    fun restartFlash(index: Int): Boolean {
        val round = rounds[index] as? FlashRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    /** Touches tile [tile] of the flash grid on page [index]. */
    fun tapFlashTile(index: Int, tile: Int): FlashResult {
        val round = rounds[index] as? FlashRound ?: return FlashResult.Ignored
        val result = round.tap(tile)
        if (result != FlashResult.Ignored) afterMove(index, round)
        return result
    }

    // --- Cube folding actions (ignored on a page of another game) ---

    /** Picks the cube at [pick] of the question of the cube folding run on page [index]. */
    fun pickCube(index: Int, pick: Int): CubeResult {
        val round = rounds[index] as? CubeFoldRound ?: return CubeResult.Ignored
        val result = round.pick(pick)
        if (result != CubeResult.Ignored) afterMove(index, round)
        return result
    }

    // --- Color sequence actions (ignored on a page of another game) ---

    /** Start is pressed on the color sequence of page [index]: the first round is played. Returns false if it was started already. */
    fun startColorSeq(index: Int): Boolean {
        val round = rounds[index] as? ColorSeqRound ?: return false
        return round.start().also { if (it) persist(round) }
    }

    /** The color sequence of page [index] is started over with other lights. Returns false if there was nothing to start over. */
    fun restartColorSeq(index: Int): Boolean {
        val round = rounds[index] as? ColorSeqRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    /** Touches button [button] of the color sequence on page [index]. */
    fun tapColorButton(index: Int, button: Int): ColorSeqResult {
        val round = rounds[index] as? ColorSeqRound ?: return ColorSeqResult.Ignored
        val result = round.tap(button)
        if (result != ColorSeqResult.Ignored) afterMove(index, round)
        return result
    }

    // --- Rectangles actions (ignored on a page of another game) ---

    /** Lays [rect] on the rectangles board of page [index]. */
    fun placeRect(index: Int, rect: Rect): RectResult {
        val round = rounds[index] as? RectRound ?: return RectResult.Ignored
        val result = round.place(rect)
        if (result == RectResult.Placed || result == RectResult.Solved) afterMove(index, round)
        return result
    }

    /** Takes off the rectangle over the cell ([column], [row]) of page [index]. Returns true if there was one. */
    fun removeRect(index: Int, column: Int, row: Int): Boolean {
        val round = rounds[index] as? RectRound ?: return false
        return round.remove(column, row).also { if (it) persist(round) }
    }

    /** Takes every rectangle off page [index]. Returns false when there were none. */
    fun restartRects(index: Int): Boolean {
        val round = rounds[index] as? RectRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Lone number actions (ignored on a page of another game) ---

    /** Taps the cell number [cell] of the lone number board of page [index]. */
    fun tapLone(index: Int, cell: Int): LoneResult {
        val round = rounds[index] as? LoneRound ?: return LoneResult.Ignored
        val result = round.tap(cell)
        if (result != LoneResult.Ignored && result != LoneResult.Rejected) afterMove(index, round)
        return result
    }

    /** Takes every mark off page [index]. Returns false when there were none. */
    fun restartLone(index: Int): Boolean {
        val round = rounds[index] as? LoneRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Fences actions (ignored on a page of another game) ---

    /** Taps the edge number [edge] of the fences board of page [index]. */
    fun tapFence(index: Int, edge: Int): FenceResult {
        val round = rounds[index] as? FenceRound ?: return FenceResult.Ignored
        val result = round.tap(edge)
        if (result != FenceResult.Ignored) afterMove(index, round)
        return result
    }

    /** Takes every mark off page [index]. Returns false when there were none. */
    fun restartFences(index: Int): Boolean {
        val round = rounds[index] as? FenceRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Mirror actions (ignored on a page of another game) ---

    /** Taps the cell number [cell] of the mirror board of page [index]. */
    fun tapMirror(index: Int, cell: Int): MirrorResult {
        val round = rounds[index] as? MirrorRound ?: return MirrorResult.Ignored
        val result = round.tap(cell)
        if (result != MirrorResult.Ignored) afterMove(index, round)
        return result
    }

    /** Empties the half to fill of page [index]. Returns false when nothing was painted. */
    fun restartMirror(index: Int): Boolean {
        val round = rounds[index] as? MirrorRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Letter swap actions (ignored on a page of another game) ---

    /** Swaps the letters of the cells [a] and [b] of the letter swap board of page [index]. */
    fun swapLetters(index: Int, a: Int, b: Int): LetterSwapResult {
        val round = rounds[index] as? LetterSwapRound ?: return LetterSwapResult.Ignored
        val result = round.swap(a, b)
        if (result != LetterSwapResult.Ignored) afterMove(index, round)
        return result
    }

    /** Takes back the last swap of page [index]. Returns false when there was none. */
    fun undoLetterSwap(index: Int): Boolean {
        val round = rounds[index] as? LetterSwapRound ?: return false
        return round.undo().also { if (it) persist(round) }
    }

    /** Puts the letters of page [index] back as they were at the start. Returns false when nothing was moved. */
    fun restartLetterSwap(index: Int): Boolean {
        val round = rounds[index] as? LetterSwapRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Word ladder actions (ignored on a page of another game) ---

    /** The player of the word ladder of page [index] typed [word] as the next word. */
    fun submitLadderWord(index: Int, word: String): WordLadderResult {
        val round = rounds[index] as? WordLadderRound ?: return WordLadderResult.Ignored
        val result = round.submit(word)
        if (result == WordLadderResult.Moved || result == WordLadderResult.Solved) afterMove(index, round)
        return result
    }

    /** Takes back the last step of page [index]. Returns false when there was none. */
    fun undoWordLadder(index: Int): Boolean {
        val round = rounds[index] as? WordLadderRound ?: return false
        return round.undo().also { if (it) persist(round) }
    }

    /** Goes back to the start word on page [index]. Returns false when nothing was done. */
    fun restartWordLadder(index: Int): Boolean {
        val round = rounds[index] as? WordLadderRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Angle sense actions (ignored on a page of another game) ---

    /** The angle sense run of page [index] is started: the first target is shown. Returns false if it was started already. */
    fun startAngle(index: Int): Boolean {
        val round = rounds[index] as? AngleRound ?: return false
        return round.start().also { if (it) persist(round) }
    }

    /** The angle sense run of page [index] is started over with other angles. Returns false if there was nothing to start over. */
    fun restartAngle(index: Int): Boolean {
        val round = rounds[index] as? AngleRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    /** Scores the guess of [degrees] of the angle sense run of page [index]. */
    fun submitAngle(index: Int, degrees: Int): AngleResult {
        val round = rounds[index] as? AngleRound ?: return AngleResult.Ignored
        val result = round.submit(degrees)
        if (result != AngleResult.Ignored) afterMove(index, round)
        return result
    }

    /** Brings the next angle of the run of page [index]. Returns false if no guess is waiting. */
    fun nextAngle(index: Int): Boolean {
        val round = rounds[index] as? AngleRound ?: return false
        return round.next().also { if (it) persist(round) }
    }

    // --- Dot count actions (ignored on a page of another game) ---

    /** The dot count run of page [index] is started: the first picture is shown. Returns false if it was started already. */
    fun startDots(index: Int): Boolean {
        val round = rounds[index] as? DotRound ?: return false
        return round.start().also { if (it) persist(round) }
    }

    /** The dot count run of page [index] is started over with other pictures. Returns false if there was nothing to start over. */
    fun restartDots(index: Int): Boolean {
        val round = rounds[index] as? DotRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    /** Scores the guess of [number] dots of the dot count run of page [index]. */
    fun submitDots(index: Int, number: Int): DotResult {
        val round = rounds[index] as? DotRound ?: return DotResult.Ignored
        val result = round.submit(number)
        if (result != DotResult.Ignored) afterMove(index, round)
        return result
    }

    /** Brings the next picture of the run of page [index]. Returns false if no guess is waiting. */
    fun nextDots(index: Int): Boolean {
        val round = rounds[index] as? DotRound ?: return false
        return round.next().also { if (it) persist(round) }
    }

    // --- Word hunt actions (ignored on a page of another game) ---

    /** The player drew [cells] on the word hunt of page [index]. */
    fun submitHuntPath(index: Int, cells: List<Int>): WordHuntResult {
        val round = rounds[index] as? WordHuntRound ?: return WordHuntResult.Ignored
        val result = round.submit(cells)
        if (result != WordHuntResult.Ignored) afterMove(index, round)
        return result
    }

    /** The page shows [cells] as the path being drawn (not sent yet): a hint will name the next letter of it. */
    fun selectHuntPath(index: Int, cells: List<Int>) {
        (rounds[index] as? WordHuntRound)?.select(cells)
    }

    /** Takes the found words of page [index] back. Returns false when there was nothing. */
    fun restartHunt(index: Int): Boolean {
        val round = rounds[index] as? WordHuntRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Fill ratio actions (ignored on a page of another game) ---

    /** The fill ratio run of page [index] is started over with other pictures. Returns false if there was nothing to start over. */
    fun restartFill(index: Int): Boolean {
        val round = rounds[index] as? FillRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    /** Scores the guess of [percent] of the fill ratio run of page [index]. */
    fun submitFill(index: Int, percent: Int): FillResult {
        val round = rounds[index] as? FillRound ?: return FillResult.Ignored
        val result = round.submit(percent)
        if (result != FillResult.Ignored) afterMove(index, round)
        return result
    }

    /** Brings the next picture of the run of page [index]. Returns false if no guess is waiting. */
    fun nextFill(index: Int): Boolean {
        val round = rounds[index] as? FillRound ?: return false
        return round.next().also { if (it) persist(round) }
    }

    // --- Exit path actions (ignored on a page of another game) ---

    /** The exit path run of page [index] is started over with other boxes. Returns false if there was nothing to start over. */
    fun restartExit(index: Int): Boolean {
        val round = rounds[index] as? ExitRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    /** Answers the box of the exit path run of page [index] with the hole [pick]. */
    fun submitExit(index: Int, pick: Int): ExitResult {
        val round = rounds[index] as? ExitRound ?: return ExitResult.Ignored
        val result = round.submit(pick)
        if (result != ExitResult.Ignored) afterMove(index, round)
        return result
    }

    /** Brings the next box of the run of page [index]. Returns false if no answer is waiting. */
    fun nextExit(index: Int): Boolean {
        val round = rounds[index] as? ExitRound ?: return false
        return round.next().also { if (it) persist(round) }
    }

    // --- Find the country actions (ignored on a page of another game) ---

    /** The find the country run of page [index] is started over with other questions. Returns false if there was nothing to start over. */
    fun restartFind(index: Int): Boolean {
        val round = rounds[index] as? FindRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    /** Answers the question of the find the country run of page [index] with the country [pick] (an id from the map, or the sea). */
    fun submitFind(index: Int, pick: String): FindResult {
        val round = rounds[index] as? FindRound ?: return FindResult.Ignored
        val result = round.submit(pick)
        if (result != FindResult.Ignored) afterMove(index, round)
        return result
    }

    /** Brings the next question of the run of page [index]. Returns false if no answer is waiting. */
    fun nextFind(index: Int): Boolean {
        val round = rounds[index] as? FindRound ?: return false
        return round.next().also { if (it) persist(round) }
    }

    // --- Which country actions (ignored on a page of another game) ---

    /** The which country run of page [index] is started over with other questions. Returns false if there was nothing to start over. */
    fun restartWhich(index: Int): Boolean {
        val round = rounds[index] as? WhichRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    /** Answers the question of the which country run of page [index] with the country [pick] (the id of one of the four). */
    fun submitWhich(index: Int, pick: String): WhichResult {
        val round = rounds[index] as? WhichRound ?: return WhichResult.Ignored
        val result = round.submit(pick)
        if (result != WhichResult.Ignored) afterMove(index, round)
        return result
    }

    /** Brings the next question of the run of page [index]. Returns false if no answer is waiting. */
    fun nextWhich(index: Int): Boolean {
        val round = rounds[index] as? WhichRound ?: return false
        return round.next().also { if (it) persist(round) }
    }

    // --- Odd one out actions (ignored on a page of another game) ---

    /** Picks the number at [pick] of the question of the odd one out run on page [index]. */
    fun pickOdd(index: Int, pick: Int): OddResult {
        val round = rounds[index] as? OddRound ?: return OddResult.Ignored
        val result = round.pick(pick)
        if (result != OddResult.Ignored) afterMove(index, round)
        return result
    }

    // --- Cross sums actions (ignored on a page of another game) ---

    /** Puts [digit] (0 empties the cell) in the cell number [cell] of the cross sums board of page [index]. */
    fun putCross(index: Int, cell: Int, digit: Int): CrossResult {
        val round = rounds[index] as? CrossRound ?: return CrossResult.Ignored
        val result = round.put(cell, digit)
        if (result != CrossResult.Ignored) afterMove(index, round)
        return result
    }

    /** Takes every digit the player put out of page [index]. Returns false when there were none. */
    fun restartCross(index: Int): Boolean {
        val round = rounds[index] as? CrossRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Greater and less actions (ignored on a page of another game) ---

    /** Puts [value] (0 empties the cell) in the cell number [cell] of the greater and less board of page [index]. */
    fun putGl(index: Int, cell: Int, value: Int): GlResult {
        val round = rounds[index] as? GlRound ?: return GlResult.Ignored
        val result = round.put(cell, value)
        if (result != GlResult.Ignored) afterMove(index, round)
        return result
    }

    /** Empties every cell the player filled on page [index]. Returns false when there were none. */
    fun restartGl(index: Int): Boolean {
        val round = rounds[index] as? GlRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Lamps actions (ignored on a page of another game) ---

    /** Taps the cell number [cell] of the lamps board of page [index]. */
    fun tapLamp(index: Int, cell: Int): LampResult {
        val round = rounds[index] as? LampRound ?: return LampResult.Ignored
        val result = round.tap(cell)
        if (result != LampResult.Ignored) afterMove(index, round)
        return result
    }

    /** Takes every mark off page [index]. Returns false when there were none. */
    fun restartLamps(index: Int): Boolean {
        val round = rounds[index] as? LampRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Zeros and ones actions (ignored on a page of another game) ---

    /** Taps the cell number [cell] of the zeros and ones board of page [index]. */
    fun tapBin(index: Int, cell: Int): BinResult {
        val round = rounds[index] as? BinRound ?: return BinResult.Ignored
        val result = round.tap(cell)
        if (result != BinResult.Ignored) afterMove(index, round)
        return result
    }

    /** Empties every digit the player put on page [index]. Returns false when there were none. */
    fun restartBin(index: Int): Boolean {
        val round = rounds[index] as? BinRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Code breaker actions (ignored on a page of another game) ---

    /** Gives [guess] on the code breaker board of page [index]. */
    fun submitCode(index: Int, guess: List<Int>): CodeResult {
        val round = rounds[index] as? CodeRound ?: return CodeResult.Ignored
        val result = round.submit(guess)
        if (result != CodeResult.Ignored) afterMove(index, round)
        return result
    }

    // --- Untangle actions (ignored on a page of another game) ---

    /** Dot [node] of the tangle of page [index] is at ([x], [y]) while the finger is down. Returns true if the dot moved. */
    fun moveNode(index: Int, node: Int, x: Int, y: Int): Boolean = (rounds[index] as? UntangleRound)?.move(node, x, y) ?: false

    /** The finger of the drag on page [index] is lifted: the drag counts, and the board is saved or finished. */
    fun dropNode(index: Int): UntangleResult {
        val round = rounds[index] as? UntangleRound ?: return UntangleResult.Ignored
        val result = round.drop()
        if (result != UntangleResult.Ignored) afterMove(index, round)
        return result
    }

    /** Puts the dots of page [index] back where the board was given. Returns false when they already lie so. */
    fun restartUntangle(index: Int): Boolean {
        val round = rounds[index] as? UntangleRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Laser mirror actions (ignored on a page of another game) ---

    /** Turns the mirror on [cell] of the laser board of page [index]. */
    fun turnMirror(index: Int, cell: Int): LaserResult {
        val round = rounds[index] as? LaserRound ?: return LaserResult.Ignored
        val result = round.turn(cell)
        if (result != LaserResult.Ignored) afterMove(index, round)
        return result
    }

    /** Puts every mirror of page [index] back as the board was given. Returns false when they already stand so. */
    fun restartLasers(index: Int): Boolean {
        val round = rounds[index] as? LaserRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Matchstick actions (ignored on a page of another game) ---

    /** Takes a stick and lays it on another place on the matchstick sum of page [index]. */
    fun moveStick(index: Int, move: MatchMove): MatchResult {
        val round = rounds[index] as? MatchRound ?: return MatchResult.Ignored
        val result = round.move(move)
        if (result != MatchResult.Ignored) afterMove(index, round)
        return result
    }

    /** Puts the stick of page [index] back after a wrong move. Returns false when no stick was off its place. */
    fun undoStick(index: Int): Boolean {
        val round = rounds[index] as? MatchRound ?: return false
        return round.undo().also { if (it) persist(round) }
    }

    // --- Word groups actions (ignored on a page of another game) ---

    /** Taps [word] of the word groups board of page [index]: the word is picked, put back, or the four picked are checked. */
    fun tapTopicWord(index: Int, word: Int): TopicGroupsResult {
        val round = rounds[index] as? TopicGroupsRound ?: return TopicGroupsResult.Ignored
        val result = round.tap(word)
        if (result != TopicGroupsResult.Ignored) afterMove(index, round)
        return result
    }

    /** Mixes up the words of the word groups board of page [index] that are not found yet. Returns false when there is nothing to mix. */
    fun shuffleTopicWords(index: Int): Boolean {
        val round = rounds[index] as? TopicGroupsRound ?: return false
        return round.shuffle().also { if (it) persist(round) }
    }

    /** Puts the picked words of page [index] back. Returns false when none was picked. */
    fun clearTopicSelection(index: Int): Boolean {
        val round = rounds[index] as? TopicGroupsRound ?: return false
        return round.clearSelection().also { if (it) persist(round) }
    }

    // --- Mini nonogram actions (ignored on a page of another game) ---

    /** Sets the cells from [from] to [to] (on one row or column) of the nonogram board of page [index] to [value]. */
    fun paintNonogram(index: Int, from: Int, to: Int, value: Int): NonogramResult {
        val round = rounds[index] as? NonogramRound ?: return NonogramResult.Ignored
        val result = round.paint(from, to, value)
        if (result != NonogramResult.Ignored) afterMove(index, round)
        return result
    }

    /** Clears the board of page [index]. Returns false when it was clear. */
    fun restartNonogram(index: Int): Boolean {
        val round = rounds[index] as? NonogramRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- Block out actions (ignored on a page of another game) ---

    /** Slides [piece] of the block out board of page [index] to the place [to]. */
    fun slideBlock(index: Int, piece: Int, to: Int): BlockOutResult {
        val round = rounds[index] as? BlockOutRound ?: return BlockOutResult.Ignored
        val result = round.move(piece, to)
        if (result != BlockOutResult.Ignored) afterMove(index, round)
        return result
    }

    /** Puts the pieces of page [index] back as they were at the start. Returns false when nothing had moved. */
    fun restartBlockOut(index: Int): Boolean {
        val round = rounds[index] as? BlockOutRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    // --- One-line actions (ignored on a page of another game) ---

    /** A finger moving over [cell] on the one-line board of page [index]. */
    fun dragLine(index: Int, cell: Int): LineResult {
        val round = rounds[index] as? LineRound ?: return LineResult.Ignored
        val result = round.drag(cell)
        if (result != LineResult.Ignored) afterMove(index, round)
        return result
    }

    /** A tap on [cell] on the one-line board of page [index]. */
    fun tapLine(index: Int, cell: Int): LineResult {
        val round = rounds[index] as? LineRound ?: return LineResult.Ignored
        val result = round.tap(cell)
        if (result != LineResult.Ignored) afterMove(index, round)
        return result
    }

    /** Takes the last cell off the line of page [index]. Returns false when there was nothing to take off. */
    fun undoLine(index: Int): Boolean {
        val round = rounds[index] as? LineRound ?: return false
        return round.undo().also { if (it) persist(round) }
    }

    /** Clears the line of page [index]. Returns false when it had not begun. */
    fun restartLine(index: Int): Boolean {
        val round = rounds[index] as? LineRound ?: return false
        return round.restart().also { if (it) persist(round) }
    }

    /** The next cells of the line of page [index], or null when there is no hint to give (it costs a star when it is given). */
    fun hintLine(index: Int): List<Int>? {
        val round = rounds[index] as? LineRound ?: return null
        return round.showHint().also { if (it != null) persist(round) }
    }

    // --- Sudoku actions (ignored on a page of another game) ---

    /** Puts [digit] in [cell] of the sudoku board of page [index]. A wrong digit is a mistake; the third one loses. */
    fun placeDigit(index: Int, cell: Int, digit: Int): SudokuResult {
        val round = rounds[index] as? SudokuRound ?: return SudokuResult.Ignored
        val result = round.place(cell, digit)
        if (result != SudokuResult.Ignored) afterMove(index, round)
        return result
    }

    /** Switches the pencil note [digit] on or off in [cell] of page [index]. */
    fun toggleNote(index: Int, cell: Int, digit: Int): SudokuResult {
        val round = rounds[index] as? SudokuRound ?: return SudokuResult.Ignored
        return round.toggleNote(cell, digit).also { if (it != SudokuResult.Ignored) persist(round) }
    }

    /** Takes back a wrong digit or the notes of [cell] on page [index]. */
    fun eraseCell(index: Int, cell: Int): SudokuResult {
        val round = rounds[index] as? SudokuRound ?: return SudokuResult.Ignored
        return round.erase(cell).also { if (it != SudokuResult.Ignored) persist(round) }
    }

    /** After a move: a round that just ended becomes a result (once), anything else is saved as progress. */
    private fun afterMove(index: Int, round: FeedRound) {
        if (round.isFinished && counted.add(index)) {
            round.onHidden() // the clock stops when the board is over
            val result = round.toFinished(finishedAt = now()).copy(difficulty = levelOf(round))
            // Only a win without the guide counts; a loss or a guided puzzle leaves the number as it is.
            if (!result.assisted && result.outcome == Outcome.WON && round.id !in replays) solvedCount++
            store.finish(result)
        } else {
            persist(round)
        }
    }

    /** The next step of the guide for page [index] as work to run anywhere, or null if the puzzle is over. */
    fun guideTask(index: Int): com.mehmtcan.brainscroll.game.guide.GuideTask? = rounds.getOrNull(index)?.guideTask()

    /**
     * The guide gave a step for page [index]: from now on the puzzle is neutral (no streak, no statistics) and is saved
     * so, also when it was not started yet.
     */
    fun markGuided(index: Int) {
        val round = rounds.getOrNull(index) ?: return
        if (round is PendingRound || round.isFinished) return
        round.onGuideGiven()
        if (!round.assisted) round.markAssisted()
        store.saveProgress(stored(round))
    }

    /** True if the guide of page [index] goes on to a next step each time it is asked (see [FeedRound.guideAdvances]). */
    fun guideAdvances(index: Int): Boolean = rounds.getOrNull(index)?.guideAdvances == true

    /** The page [index] is on the screen now: the page that was on show before it is left, and the clock of a timed game starts. */
    fun pageShown(index: Int) {
        if (shownPage != index) shownPage?.let { leave(it, moved = true) }
        shownPage = index
        rounds.getOrNull(index)?.onShown()
    }

    /** The feed is not on the screen any more (another tab, the app in the background): the page that was on show is left. */
    fun pagesHidden() {
        shownPage?.let { leave(it, moved = false) }
        shownPage = null
    }

    /** The clock of the round on page [index] stops, and what it has counted is saved. */
    private fun leave(index: Int, moved: Boolean) {
        val round = rounds.getOrNull(index) ?: return
        round.onHidden()
        learnFrom(round, moved)
        // A page that was not touched is not saved (a puzzle that was only looked at is not worth a place in the store).
        if (!round.isUntouched) persist(round)
    }

    /** The pages that already taught [affinity] something: a page counts once as played, once as finished, and once as skipped. */
    private val taught = mutableSetOf<String>()

    /**
     * The player left [round] behind. A page that was touched is "played" (and "finished" once its puzzle is); a page that was
     * swiped past without a touch is "skipped", but only when the player moved to another page ([moved]): the app going to the
     * background is not a skip. A page that is still being made, or was finished earlier and only looked at again, teaches nothing.
     */
    private fun learnFrom(round: FeedRound, moved: Boolean) {
        val a = affinity ?: return
        if (round is PendingRound || round.id in replays) return
        val kind = round.kind
        if (!round.isUntouched) {
            if (taught.add("played:${round.id}")) a.record(kind, PageOutcome.Played)
            if (round.isFinished && taught.add("finished:${round.id}")) a.recordFinished(kind)
        } else if (moved && !round.isFinished && taught.add("skipped:${round.id}")) {
            a.record(kind, PageOutcome.Skipped)
        }
    }

    /** The first page whose puzzle was started and is not finished, or null. The feed "to go on with". */
    fun firstUnfinishedIndex(): Int? = rounds.indexOfFirst { !it.isUntouched && !it.isFinished }.takeIf { it >= 0 }

    /** True once the player did something on a page. */
    val hasStarted: Boolean get() = rounds.any { !it.isUntouched }

    fun snapshot() = FeedSnapshot(
        pages = rounds.map { it.snapshot() },
        language = language,
        wordLanguages = wordLanguages,
        solvedCount = solvedCount,
        hasUnfinished = firstUnfinishedIndex() != null,
        difficulties = rounds.map { levelOf(it) },
    )

    /** A new page of [kind], made for the level chosen for that game: the board at once, or a [PendingRound] when it is made later. */
    private fun newRound(index: Int, kind: GameKind): FeedRound {
        val plan = plan(index, kind)
        roundLevels[plan.id] = plan.level
        if (!buildInBackground) return build(plan)
        pendingPlans += plan
        return PendingRound(plan)
    }

    /**
     * Everything about a new page that uses the feed's shared state (its random numbers, the bag of word answers, its id): the board
     * itself is made from the plan alone, see [build]. A word puzzle has no seed: its answer is drawn here.
     */
    private fun plan(index: Int, kind: GameKind): PagePlan {
        val level = difficultyOf(kind)
        return when (kind) {
            GameKind.Word -> {
                val wordLanguage = wordLanguages.random(random)
                PagePlan(index, newId(), kind, 0, level, language, wordLanguage, nextAnswer(wordLists.getValue(wordLanguage)))
            }
            GameKind.WordHunt -> {
                // The topic of a hunt is not one of the last few: with a short list of topics a plain draw repeats them too often.
                val wordLanguage = wordLanguages.random(random)
                val made = rounds.filterIsInstance<WordHuntRound>().map { it.language to it.topic }
                // Pages still being made count too: they are the newest ones.
                val waiting = rounds.filterIsInstance<PendingRound>().map { it.plan }.filter { it.kind == GameKind.WordHunt }
                    .map { it.wordLanguage!! to WordHuntGenerator.topicOf(it.seed, it.wordLanguage, it.level) }
                val recent = (made + waiting).takeLast(RECENT_TOPICS).toSet()
                var seed = random.nextInt()
                for (attempt in 0 until 40) {
                    if ((wordLanguage to WordHuntGenerator.topicOf(seed, wordLanguage, level)) !in recent) break
                    seed = random.nextInt()
                }
                PagePlan(index, newId(), kind, seed, level, language, wordLanguage, null)
            }
            GameKind.TopicGroups, GameKind.LetterSwap, GameKind.WordLadder -> {
                val seed = random.nextInt()
                PagePlan(index, newId(), kind, seed, level, language, wordLanguages.random(random), null)
            }
            else -> PagePlan(index, newId(), kind, random.nextInt(), level, language, null, null)
        }
    }

    /** The plans of the pages that were made as [PendingRound]s since the last call, oldest first. They are given out once. */
    fun takePlans(): List<PagePlan> = pendingPlans.toList().also { pendingPlans.clear() }

    /**
     * Makes the board of [plan]. It reads nothing that changes and changes nothing of the feed, so it can run on any thread, also while
     * the feed goes on being used on another. Give the result to [fill].
     */
    fun build(plan: PagePlan): FeedRound = buildRound(plan)

    /**
     * Puts the finished [round] in the place of the pending page it was made for. Returns false (and does nothing) when that page is not
     * pending any more (the choices changed and it was drawn again, or the feed was left): the round is simply dropped.
     */
    fun fill(plan: PagePlan, round: FeedRound): Boolean {
        val at = rounds.indexOfFirst { it.id == plan.id }
        if (at < 0 || rounds[at] !is PendingRound) return false
        rounds[at] = round
        // The page was on the screen while its board was made: its clock starts now.
        if (shownPage == at) round.onShown()
        return true
    }

    /** True while some page waits for its board. */
    val hasPending: Boolean get() = rounds.any { it is PendingRound }

    private fun buildRound(p: PagePlan): FeedRound {
        val index = p.index
        val level = p.level
        val language = p.language
        val random = Random(p.seed)
        return when (p.kind) {
            GameKind.Word -> {
                val list = wordLists.getValue(p.wordLanguage!!)
                GameLevels.word(level).let { WordleRound(index, WordleGame(list, p.answer!!, it.attempts, it.hardMode), list, p.id) }
            }
            GameKind.Memory -> MemoryRound(index, p.id, MemoryGame.newLayout(random, level), language, now)
            GameKind.Tubes -> GameLevels.tubes(level).let { TubesRound(index, p.id, TubesGame.newLayout(random, it.colors, empty = it.empty), language, now) }
            GameKind.Mines -> GameLevels.mines(level).let { MinesRound(index, p.id, p.seed, language, now, it.rows, it.cols, it.mines) }
            GameKind.Sudoku -> SudokuRound(index, p.id, p.seed, language, now, GameLevels.sudokuClues(level))
            GameKind.Jigsaw -> SudokuRound(index, p.id, p.seed, language, now, GameLevels.jigsawClues(level), SudokuVariant.Jigsaw)
            GameKind.Lights -> GameLevels.lights(level).let { LightsRound(index, p.id, p.seed, language, now, it.size, it.taps) }
            GameKind.Slide -> GameLevels.slide(level).let { SlideRound(index, p.id, p.seed, language, now, it.cols, it.rows, it.scramble) }
            GameKind.Target -> TargetGenerator.generate(p.seed, level).let { TargetRound(index, p.id, it.numbers, it.target, language, now, it.par) }
            GameKind.Pipes -> GameLevels.pipes(level).let { PipesGenerator.generate(p.seed, it.size, it.minPar) }.let { PipesRound(index, p.id, it.start.toList(), language, now, it.par) }
            GameKind.Hanoi -> HanoiGenerator.generate(p.seed, level).let { HanoiRound(index, p.id, it.start.toList(), it.goal, language, now, it.par) }
            GameKind.Queens -> GameLevels.queens(level).let { QueensGenerator.generate(p.seed, it.size, it.locked) }.let { QueensRound(index, p.id, it.size, it.locked, language, now) }
            GameKind.Tents -> TentsRound(index, p.id, TentsGenerator.generate(p.seed, level), language, now)
            GameKind.BlockOut -> GameLevels.blockOut(level).let { BlockOutGenerator.generate(p.seed, it.size, it.minPar) }.let { BlockOutRound(index, p.id, it.puzzle, language, now, it.par) }
            GameKind.Arrows -> ArrowsRound(index, p.id, ArrowsGenerator.generate(p.seed, level), language, now)
            GameKind.Nonogram -> NonogramRound(index, p.id, NonogramGenerator.generate(p.seed, level), language, now)
            GameKind.AxisSum -> AxisSumRound(index, p.id, AxisSumGenerator.generate(p.seed, level), language, now)
            GameKind.ColorFlow -> FlowGenerator.generate(p.seed, level).let { FlowRound(index, p.id, it.puzzle, language, now) }
            GameKind.TopicGroups -> TopicGroupsRound(index, p.id, TopicGroupsGenerator.generate(p.seed, p.wordLanguage!!, level), now)
            GameKind.Matchsticks -> MatchGenerator.generate(p.seed, level).let { MatchRound(index, p.id, it.puzzle, language, now) }
            GameKind.Lasers -> LaserGenerator.generate(p.seed, level).let { LaserRound(index, p.id, it.puzzle, language, now) }
            GameKind.Untangle -> UntangleGenerator.generate(p.seed, level).let { UntangleRound(index, p.id, it.puzzle, language, now) }
            GameKind.FruitMath -> FruitGenerator.generate(p.seed, level).let { FruitRound(index, p.id, it, language, now) }
            GameKind.CodeBreaker -> CodeGenerator.generate(p.seed, level).let { CodeRound(index, p.id, it, language, now) }
            GameKind.FlashGrid -> FlashGenerator.generate(p.seed, level).let { FlashRound(index, p.id, it, language, now) }
            GameKind.Fences -> FenceGenerator.generate(p.seed, level).let { FenceRound(index, p.id, it, language, now) }
            GameKind.Mirror -> MirrorGenerator.generate(p.seed, level).let { MirrorRound(index, p.id, it, language, now) }
            GameKind.OddOne -> OddGenerator.generate(p.seed, level).let { OddRound(index, p.id, it, language, now) }
            GameKind.ColorSeq -> ColorSeqGenerator.generate(p.seed, level).let { ColorSeqRound(index, p.id, it, language, now) }
            GameKind.CubeFold -> CubeFoldGenerator.generate(p.seed, level).let { CubeFoldRound(index, p.id, it, language, now) }
            GameKind.LetterSwap -> LetterSwapGenerator.generate(p.seed, wordLists.getValue(p.wordLanguage!!), level).let { LetterSwapRound(index, p.id, it, p.wordLanguage!!, now) }
            GameKind.WordLadder -> wordLists.getValue(p.wordLanguage!!).let { list -> WordLadderGenerator.generate(p.seed, list, level).let { WordLadderRound(index, p.id, it, p.wordLanguage!!, list, now) } }
            GameKind.AngleSense -> AngleGenerator.generate(p.seed, level).let { AngleRound(index, p.id, it, language, now) }
            GameKind.DotCount -> DotGenerator.generate(p.seed, level).let { DotRound(index, p.id, it, language, now) }
            GameKind.FillRatio -> FillGenerator.generate(p.seed, level).let { FillRound(index, p.id, it, language, now) }
            GameKind.WordHunt -> WordHuntGenerator.generate(p.seed, p.wordLanguage!!, level).let { WordHuntRound(index, p.id, it, p.wordLanguage!!, now) }
            GameKind.ExitPath -> ExitGenerator.generate(p.seed, level).let { ExitRound(index, p.id, it, language, now) }
            GameKind.FindCountry -> FindGenerator.generate(p.seed, level, worldMap).let { FindRound(index, p.id, it, language, now) }
            GameKind.WhichCountry -> WhichGenerator.generate(p.seed, level, worldMap).let { WhichRound(index, p.id, it, language, now) }
            GameKind.FindCapital -> WhichGenerator.generate(p.seed, level, worldMap, capital = true).let { WhichRound(index, p.id, it, language, now) }
            GameKind.CrossSum -> CrossGenerator.generate(p.seed, level).let { CrossRound(index, p.id, it, language, now) }
            GameKind.GreaterLess -> GlGenerator.generate(p.seed, level).let { GlRound(index, p.id, it, language, now) }
            GameKind.Lamps -> LampGenerator.generate(p.seed, level).let { LampRound(index, p.id, it, language, now) }
            GameKind.ZerosOnes -> BinGenerator.generate(p.seed, level).let { BinRound(index, p.id, it, language, now) }
            GameKind.LoneNumber -> LoneGenerator.generate(p.seed, level).let { LoneRound(index, p.id, it, language, now) }
            GameKind.Rectangles -> RectGenerator.generate(p.seed, level).let { RectRound(index, p.id, it, language, now) }
            GameKind.BallSlide -> BallSlideGenerator.generate(p.seed, level).let { BallSlideRound(index, p.id, it.puzzle, it.par, language, now) }
            GameKind.Line -> LineRound(index, p.id, lineBoard(random), language, now)
        }
    }

    /** Keeps the store in step with a round: untouched rounds are not worth saving, started ones are. */
    private fun persist(round: FeedRound) {
        when {
            round.isFinished -> Unit // `finish` already moved it to the history
            round.isUntouched -> store.deleteProgress(round.id)
            else -> store.saveProgress(stored(round))
        }
    }

    /** Draws from a shuffled bag so answers only repeat after the whole pool was used. */
    private fun nextAnswer(list: WordList): String {
        val bag = bags.getOrPut(list.language) { ArrayDeque() }
        if (bag.isEmpty()) bag.addAll(list.answers.shuffled(random))
        return bag.removeFirst()
    }
}

/** How many of the latest word hunts a new one must differ from in topic. */
private const val RECENT_TOPICS = 6

/** The games of this many last pages count for half when the next game is drawn (see [GameAffinity.pick]). */
private const val RECENT_PAGES = 3

/** The first page of a new feed leans harder on the games the player likes (see [GameAffinity.pick]). */
private const val OPENING_SHARPEN = 2.0

/** How often a page is a suggested game instead of one of the games that are on: about one page in seven. */
private const val SUGGESTION_RATE = 0.15
