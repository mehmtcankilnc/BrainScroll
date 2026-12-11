package com.mehmtcan.brainscroll.progress

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.wordle.FinishedRound
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.Mode
import com.mehmtcan.brainscroll.game.wordle.Outcome
import com.mehmtcan.brainscroll.time.IstanbulDay
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** XP, levels, ranks and badges: all worked out from the history of finished puzzles. */
class ProgressionTest {

    private var n = 0

    private fun round(
        game: GameKind = GameKind.Word,
        outcome: Outcome = Outcome.WON,
        mode: Mode = Mode.ENDLESS,
        level: Difficulty = Difficulty.Medium,
        assisted: Boolean = false,
        at: Long = 1_000_000_000_000L,
    ) = FinishedRound(
        id = "r${n++}", mode = mode, language = Language.EN, answer = "x", guesses = emptyList(),
        outcome = outcome, finishedAt = at, game = game, assisted = assisted, difficulty = level,
    )

    private fun facts(history: List<FinishedRound>, streak: Int = 0, games: Set<GameKind> = setOf(GameKind.Word, GameKind.Memory), leader: Boolean = false) =
        BadgeFacts(history, streak, games, leader)

    // --- XP ---

    @Test
    fun aHarderWinIsWorthMore() {
        assertEquals(15, Xp.forRound(round(level = Difficulty.Easy)))
        assertEquals(20, Xp.forRound(round(level = Difficulty.Medium)))
        assertEquals(30, Xp.forRound(round(level = Difficulty.Hard)))
    }

    @Test
    fun aLossIsWorthNothingAndAGuidedPuzzleLittle() {
        assertEquals(0, Xp.forRound(round(outcome = Outcome.LOST)))
        assertEquals(5, Xp.forRound(round(assisted = true)))
    }

    @Test
    fun aSolvedDailyPuzzleGetsABonusOnEveryLevel() {
        assertEquals(15 + 40, Xp.forRound(round(mode = Mode.DAILY, level = Difficulty.Easy)))
        assertEquals(20 + 40, Xp.forRound(round(mode = Mode.DAILY)))
        assertEquals(30 + 40, Xp.forRound(round(mode = Mode.DAILY, level = Difficulty.Hard)))
        assertEquals(0, Xp.forRound(round(mode = Mode.DAILY, outcome = Outcome.LOST)))
    }

    @Test
    fun theTotalIsTheSumOfTheHistory() {
        assertEquals(15 + 20 + 5, Xp.total(listOf(round(level = Difficulty.Easy), round(), round(assisted = true), round(outcome = Outcome.LOST))))
        assertEquals(0, Xp.total(emptyList()))
    }

    // --- Levels ---

    @Test
    fun levelsStartAtOneAndAskForALittleMoreEachTime() {
        assertEquals(Level(1, 0, 120), Level.of(0))
        assertEquals(Level(1, 119, 120), Level.of(119))
        assertEquals(Level(2, 0, 140), Level.of(120))
        assertEquals(Level(3, 0, 160), Level.of(260))
        assertEquals(Level(1, 0, 120), Level.of(-5))
    }

    @Test
    fun theStepGrowsByTwentyUpToLevelNineAndByFiftyAfterIt() {
        assertEquals(listOf(120, 140, 160, 180, 200, 220, 240, 260, 280), (1..9).map { Level.needed(it) })
        assertEquals(listOf(330, 380, 430), (10..12).map { Level.needed(it) })
        // Level 10 is reached after 1 800 XP: the sum of the first nine.
        assertEquals(10, Level.of(1_800).number)
        assertEquals(9, Level.of(1_799).number)
    }

    @Test
    fun theFractionIsHowFarIntoTheLevel() {
        assertEquals(0.5f, Level.of(60).let { Level(it.number, 50, 100) }.fraction, 1e-6f)
        assertTrue(Level.of(150).fraction in 0f..1f)
    }

    @Test
    fun aLevelNeverGoesBackWhenXpGrows() {
        var last = 1
        for (xp in 0..20_000 step 7) {
            val level = Level.of(xp).number
            assertTrue(level >= last)
            last = level
        }
    }

    @Test
    fun ranksFollowTheLevelBands() {
        assertEquals(Rank.Apprentice, Rank.of(1))
        assertEquals(Rank.Apprentice, Rank.of(4))
        assertEquals(Rank.Journeyman, Rank.of(5))
        assertEquals(Rank.Expert, Rank.of(10))
        assertEquals(Rank.Master, Rank.of(20))
        assertEquals(Rank.Grandmaster, Rank.of(99))
    }

    // --- Badges ---

    private fun daily(day: Long, hour: Int = 12) = round(mode = Mode.DAILY, at = IstanbulDay.startOfDay(day) + hour * 3_600_000L)

    @Test
    fun nothingIsEarnedWithoutAHistory() {
        assertTrue(Badge.earned(facts(emptyList())).isEmpty())
    }

    @Test
    fun aBadgeHasThreeTiersAndTheHighestReachedCounts() {
        val p = { n: Int -> Badge.Streak.progress(facts(emptyList(), streak = n)) }
        assertEquals(null, p(6).tier)
        assertEquals(Tier.Bronze, p(7).tier)
        assertEquals(Tier.Bronze, p(29).tier)
        assertEquals(Tier.Silver, p(30).tier)
        assertEquals(Tier.Gold, p(100).tier)
        assertTrue(p(100).maxed)
        // The step being worked on: the next one, or the last once everything is reached.
        assertEquals(30, p(7).target)
        assertEquals(7, p(7).reachedTarget)
        assertEquals(100, p(500).target)
        assertFalse(p(6).done)
        assertTrue(p(7).done)
    }

    @Test
    fun guidedPuzzlesCountForNoBadge() {
        val history = List(49) { round(assisted = true) } + List(49) { round() }
        assertEquals(49, Badge.Wins.progress(facts(history)).current)
        assertFalse(Badge.Wins.earned(facts(history)))
        assertTrue(Badge.Wins.earned(facts(history + round())))
    }

    @Test
    fun winsNeedWinsNotLosses() {
        val history = List(49) { round() } + List(50) { round(outcome = Outcome.LOST) }
        assertEquals(49, Badge.Wins.progress(facts(history)).current)
    }

    @Test
    fun hardMasterCountsOnlyHardWins() {
        val history = List(24) { round(level = Difficulty.Hard) } + List(30) { round(level = Difficulty.Easy) }
        assertFalse(Badge.HardMaster.earned(facts(history)))
        assertTrue(Badge.HardMaster.earned(facts(history + round(level = Difficulty.Hard))))
    }

    @Test
    fun gameBadgesCountTheirOwnGamesOnly() {
        val sudoku = List(20) { round(game = GameKind.Sudoku) }
        assertTrue(Badge.SudokuMaster.earned(facts(sudoku)))
        assertFalse(Badge.SudokuMaster.earned(facts(sudoku.drop(1))))
        val words = List(25) { round(game = GameKind.Word) }
        assertTrue(Badge.WordMaster.earned(facts(words)))
        assertFalse(Badge.WordMaster.earned(facts(words.drop(1))))
        val maps = List(5) { round(game = GameKind.FindCountry) } + List(5) { round(game = GameKind.WhichCountry) } + List(5) { round(game = GameKind.FindCapital) }
        assertTrue(Badge.Traveler.earned(facts(maps)))
        assertFalse(Badge.Traveler.earned(facts(maps.drop(1))))
    }

    @Test
    fun explorerHasTenTwentyFiveAndAllAsItsSteps() {
        val feed = GameKind.entries.take(47).toSet()
        val tried = { n: Int -> GameKind.entries.take(n).map { round(game = it) } }
        assertEquals(listOf(10, 25, feed.size), Badge.Explorer.progress(facts(emptyList(), games = feed)).steps)
        assertEquals(Tier.Silver, Badge.Explorer.progress(facts(tried(25), games = feed)).tier)
        // A small feed has fewer steps: only "all" is left.
        val small = setOf(GameKind.Word, GameKind.Memory, GameKind.Tubes)
        val some = listOf(round(game = GameKind.Word), round(game = GameKind.Memory, outcome = Outcome.LOST))
        assertEquals(BadgeProgress(2, 3), Badge.Explorer.progress(facts(some, games = small)))
        assertTrue(Badge.Explorer.earned(facts(some + round(game = GameKind.Tubes), games = small)))
    }

    @Test
    fun nightOwlAndEarlyBirdCountPuzzlesBySmallHourOfIstanbul() {
        val day = 20_000L
        val at = { hour: Int -> IstanbulDay.startOfDay(day) + hour * 3_600_000L + 600_000L }
        val night = { hour: Int -> Badge.NightOwl.progress(facts(listOf(round(at = at(hour))))).current }
        val early = { hour: Int -> Badge.EarlyBird.progress(facts(listOf(round(at = at(hour))))).current }
        assertEquals(1, night(0)); assertEquals(1, night(4)); assertEquals(0, night(5)); assertEquals(0, night(23))
        assertEquals(0, early(4)); assertEquals(1, early(5)); assertEquals(1, early(8)); assertEquals(0, early(9))
        // Five of them make the bronze step.
        assertTrue(Badge.NightOwl.earned(facts(List(5) { round(at = at(2)) })))
        assertFalse(Badge.NightOwl.earned(facts(List(4) { round(at = at(2)) })))
    }

    @Test
    fun dailyCountCountsDailyPuzzlesOnTheirOwn() {
        val daily = List(24) { round(mode = Mode.DAILY) }
        assertFalse(Badge.DailyCount.earned(facts(daily)))
        assertTrue(Badge.DailyCount.earned(facts(daily + round(mode = Mode.DAILY, outcome = Outcome.LOST))))
        assertFalse(Badge.DailyCount.earned(facts(daily + round(mode = Mode.DAILY, assisted = true))))
    }

    @Test
    fun weekdaysCountFromMondayAndDayZeroIsAThursday() {
        assertEquals(3, BadgeFacts.weekdayOf(0))
        assertEquals(0, BadgeFacts.weekdayOf(4))
        assertEquals(6, BadgeFacts.weekdayOf(10))
        assertEquals(BadgeFacts.weekOf(4), BadgeFacts.weekOf(10))
        assertTrue(BadgeFacts.weekOf(11) > BadgeFacts.weekOf(10))
    }

    @Test
    fun fullWeekNeedsAllSevenDaysFromMondayToSunday() {
        val monday = 20_000L - BadgeFacts.weekdayOf(20_000L) // a Monday
        val week = (0..6).map { daily(monday + it) }
        assertTrue(Badge.FullWeek.earned(facts(week)))
        assertFalse(Badge.FullWeek.earned(facts(week.drop(1))))
        // Seven days in a row that cross two weeks are not a full week.
        assertFalse(Badge.FullWeek.earned(facts((3..9).map { daily(monday + it) })))
        // Two full weeks: still bronze (one step is 1, the next 4).
        assertEquals(2, Badge.FullWeek.progress(facts(week + (7..13).map { daily(monday + it) })).current)
    }

    @Test
    fun fullMonthNeedsEveryDayOfACalendarMonth() {
        // February 2026 has 28 days: 2026-02-01 is day index 20_485.
        val feb = IstanbulDay.date(20_485L)
        assertEquals(Triple(2026, 2, 1), feb)
        val all = (0 until 28).map { daily(20_485L + it) }
        assertTrue(Badge.FullMonth.earned(facts(all)))
        assertFalse(Badge.FullMonth.earned(facts(all.drop(1))))
        assertEquals(29, BadgeFacts.daysInMonth(2028, 2))
        assertEquals(28, BadgeFacts.daysInMonth(2100, 2))
        assertEquals(30, BadgeFacts.daysInMonth(2026, 4))
    }

    @Test
    fun weekendWarriorNeedsBothSaturdayAndSundayOfOneWeekend() {
        val saturday = 20_000L - BadgeFacts.weekdayOf(20_000L) + 5
        val weekend = { n: Int -> listOf(daily(saturday + 7L * n), daily(saturday + 7L * n + 1)) }
        assertEquals(2, Badge.WeekendWarrior.progress(facts(weekend(0) + weekend(1))).current)
        assertTrue(Badge.WeekendWarrior.earned(facts(weekend(0) + weekend(1))))
        assertFalse(Badge.WeekendWarrior.earned(facts(weekend(0))))
        // A Sunday and the Saturday after it are two different weekends, not one.
        assertEquals(0, Badge.WeekendWarrior.progress(facts(listOf(daily(saturday + 1), daily(saturday + 7)))).current)
    }

    @Test
    fun leaderComesFromOutside() {
        assertFalse(Badge.Leader.earned(facts(emptyList())))
        assertTrue(Badge.Leader.earned(facts(emptyList(), leader = true)))
        assertEquals(Tier.Gold, Badge.Leader.progress(facts(emptyList(), leader = true)).tier)
    }

    @Test
    fun everyBadgeHasAUniqueId() {
        assertEquals(Badge.entries.size, Badge.entries.map { it.id }.toSet().size)
        assertEquals(15, Badge.entries.size)
    }

    @Test
    fun flowMasterNeedsFifteenInARow() {
        val facts = { n: Int -> BadgeFacts(emptyList(), 0, emptySet(), bestFlow = n) }
        assertEquals(false, Badge.FlowMaster.earned(facts(14)))
        assertEquals(true, Badge.FlowMaster.earned(facts(15)))
    }
}
