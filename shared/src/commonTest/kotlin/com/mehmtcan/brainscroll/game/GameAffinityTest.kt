package com.mehmtcan.brainscroll.game

import com.mehmtcan.brainscroll.game.wordle.EndlessFeed
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.WordList
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** What the feed learns from the pages the player plays and swipes past, and how that changes the next game. */
class GameAffinityTest {

    private val word = GameKind.Word
    private val memory = GameKind.Memory
    private val tubes = GameKind.Tubes

    /** An affinity that has seen enough pages to trust what it learned: 12 pages shown, spread over the other games. */
    private fun warm(vararg extra: Pair<GameKind, GameSignals>): GameAffinity =
        GameAffinity(mapOf(tubes to GameSignals(shown = 12, engaged = 6, finished = 6)) + extra)

    @Test
    fun nothingLearnedYetEveryGameIsEqual() {
        val a = GameAffinity()
        a.record(word, PageOutcome.Skipped)
        // One page is far below the ramp, so the weight is still close to neutral.
        assertTrue(a.weight(word) > 0.9, "weight was ${a.weight(word)}")
        assertEquals(1.0, a.weight(memory), 1e-9)
    }

    @Test
    fun starterGameIsPushedAtTheStartAndFadesOut() {
        val a = GameAffinity(starters = mapOf(word to 4.0))
        assertEquals(4.0, a.weight(word), 1e-9)
        assertEquals(1.0, a.weight(memory), 1e-9)
        // The pages go by with every game left alone (no taste either way): the push fades away to nothing.
        repeat(GameAffinity.STARTER_FADE_PAGES) { a.record(tubes, PageOutcome.Played) }
        assertEquals(1.0, a.weight(word), 1e-9)
    }

    @Test
    fun starterGamePickedMostOftenOnTheOpeningPage() {
        val a = GameAffinity(starters = mapOf(word to 4.0))
        val random = Random(7)
        val picks = List(2000) { a.pick(listOf(word, memory, tubes, GameKind.Mines), null, random, sharpen = 2.0) }
        val share = picks.count { it == word } / 2000.0
        assertTrue(share > 0.6, "starter share was $share")
    }

    @Test
    fun playerTasteStillBeatsTheStarterPush() {
        // A starter game the player skipped over and over ends up rarer than an untouched one, even in the first pages.
        val a = GameAffinity(mapOf(word to GameSignals(shown = 8, engaged = 0, finished = 0, skipStreak = 8)), mapOf(word to 3.0))
        assertTrue(a.weight(word) < a.weight(memory) * 1.5, "word ${a.weight(word)} vs memory ${a.weight(memory)}")
    }

    @Test
    fun oneSkipLowersAGameALittleThreeClearly() {
        val base = warm(word to GameSignals(shown = 10, engaged = 5, finished = 5))
        val before = base.weight(word)
        base.record(word, PageOutcome.Skipped)
        val one = base.weight(word)
        base.record(word, PageOutcome.Skipped)
        base.record(word, PageOutcome.Skipped)
        val three = base.weight(word)
        assertTrue(one < before, "one skip must lower it")
        assertTrue(one > before * 0.7, "one skip is a small step: $before -> $one")
        assertTrue(three < before * 0.6, "three skips are clear: $before -> $three")
    }

    @Test
    fun aGameNeverGoesBelowTheFloor() {
        val a = warm()
        repeat(60) { a.record(memory, PageOutcome.Skipped) }
        assertTrue(a.weight(memory) >= GameAffinity.MIN_WEIGHT)
        assertTrue(a.weight(memory) > 0.0)
    }

    @Test
    fun playingAGameAgainEndsTheSkipStreak() {
        val a = warm()
        repeat(3) { a.record(memory, PageOutcome.Skipped) }
        val low = a.weight(memory)
        a.record(memory, PageOutcome.Played)
        assertEquals(0, a.of(memory).skipStreak)
        assertTrue(a.weight(memory) > low)
    }

    @Test
    fun playedAndFinishedGamesAreLikedMore() {
        val a = warm(word to GameSignals(shown = 10, engaged = 9, finished = 9), memory to GameSignals(shown = 10, engaged = 1, finished = 0))
        assertTrue(a.weight(word) > 1.0)
        assertTrue(a.weight(memory) < 1.0)
        assertTrue(a.weight(word) > a.weight(memory) * 1.8)
    }

    @Test
    fun theNextGameIsNeverTheSameAsThePreviousOneUnlessItIsTheOnlyOne() {
        val a = warm(word to GameSignals(shown = 10, engaged = 10, finished = 10))
        val random = Random(5)
        repeat(300) { assertNotEquals(word, a.pick(listOf(word, memory, tubes), word, random)) }
        assertEquals(word, a.pick(listOf(word), word, random))
    }

    @Test
    fun likedGamesComeMoreOftenButSkippedOnesStillCome() {
        val a = warm(word to GameSignals(shown = 20, engaged = 18, finished = 16), memory to GameSignals(shown = 20, engaged = 1, finished = 0, skipStreak = 4))
        val random = Random(9)
        val counts = mutableMapOf<GameKind, Int>()
        var previous: GameKind? = null
        repeat(3000) { previous = a.pick(listOf(word, memory, tubes), previous, random).also { counts[it] = (counts[it] ?: 0) + 1 } }
        assertTrue(counts.getValue(word) > counts.getValue(memory) * 2, "word ${counts[word]} vs memory ${counts[memory]}")
        assertTrue(counts.getValue(memory) > 100, "a skipped game must still appear: ${counts[memory]}")
    }

    @Test
    fun theFirstPageLeansHarderOnTheFavorite() {
        val a = warm(word to GameSignals(shown = 20, engaged = 18, finished = 16), memory to GameSignals(shown = 20, engaged = 8, finished = 6))
        fun share(sharpen: Double): Double {
            val random = Random(2)
            return (1..4000).count { a.pick(listOf(word, memory), null, random, sharpen = sharpen) == word } / 4000.0
        }
        assertTrue(share(2.0) > share(1.0), "opening share ${share(2.0)} vs normal ${share(1.0)}")
    }

    @Test
    fun whatWasLearnedSurvivesBeingSavedAndLoaded() {
        val a = GameAffinity()
        a.record(word, PageOutcome.Played)
        a.recordFinished(word)
        repeat(2) { a.record(memory, PageOutcome.Skipped) }
        val b = GameAffinity.decode(a.encode())
        assertEquals(a.of(word), b.of(word))
        assertEquals(a.of(memory), b.of(memory))
        assertEquals(a.encode(), b.encode())
    }

    @Test
    fun brokenSavedTextIsIgnored() {
        val b = GameAffinity.decode("nonsense;word:1:x:3:4;;memory:2:1:0:0")
        assertEquals(GameSignals(), b.of(word))
        assertEquals(GameSignals(2, 1, 0, 0), b.of(memory))
        assertEquals(GameSignals(), GameAffinity.decode(null).of(word))
    }

    @Test
    fun everyChangeIsReportedSoItCanBeSaved() {
        var saved: String? = null
        val a = GameAffinity(onChange = { saved = it.encode() })
        a.record(word, PageOutcome.Played)
        assertEquals("${word.id}:1:1:0:0", saved)
    }

    // --- The feed ---

    private val words = listOf("crane", "slate", "ghost", "pound", "apple", "brick")
    private val en = WordList(Language.EN, 5, valid = words, answers = words)
    private var ids = 0

    private fun feed(affinity: GameAffinity?, seed: Int = 1) = EndlessFeed(
        wordLists = mapOf(Language.EN to en),
        startLanguage = Language.EN,
        random = Random(seed),
        newId = { "p${ids++}" },
        games = listOf(word, memory, tubes),
        affinity = affinity,
    )

    private fun feedWithSuggestions(suggested: List<GameKind>, seed: Int = 3) = EndlessFeed(
        wordLists = mapOf(Language.EN to en),
        startLanguage = Language.EN,
        random = Random(seed),
        newId = { "s${ids++}" },
        games = listOf(word, memory),
        affinity = GameAffinity(),
        suggested = suggested,
    )

    @Test
    fun suggestedGameShowsUpNowAndThenButNeverFirst() {
        val f = feedWithSuggestions(listOf(tubes))
        f.ensureSize(400)
        val kinds = f.snapshot().pages.map { it.kind }
        assertNotEquals(tubes, kinds.first())
        val share = kinds.count { it == tubes } / kinds.size.toDouble()
        assertTrue(share in 0.08..0.22, "suggestion share was $share")
    }

    @Test
    fun withoutSuggestionsOnlyTheGamesThatAreOnShowUp() {
        val f = feedWithSuggestions(emptyList())
        f.ensureSize(200)
        assertTrue(f.snapshot().pages.all { it.kind == word || it.kind == memory })
    }

    @Test
    fun switchingSuggestionsOffReplacesTheUntouchedSuggestedPagesAhead() {
        val f = feedWithSuggestions(listOf(tubes))
        f.ensureSize(200)
        assertTrue(f.snapshot().pages.any { it.kind == tubes })
        f.setSuggested(emptyList(), fromIndex = 0)
        assertTrue(f.snapshot().pages.none { it.kind == tubes })
    }

    @Test
    fun withoutAffinityTheOrderStaysTheFixedRoundRobin() {
        val f = feed(null)
        f.ensureSize(6)
        assertEquals(listOf(word, memory, tubes, word, memory, tubes), f.snapshot().pages.map { it.kind })
    }

    @Test
    fun aPageSwipedPastWithoutATouchTeachesASkipButOnlyOnce() {
        val a = GameAffinity()
        val f = feed(a)
        f.ensureSize(3)
        f.pageShown(0)
        f.pageShown(1) // left page 0 untouched
        f.pageShown(0)
        f.pageShown(1) // and again: still one skip
        val first = f.snapshot().pages[0].kind
        assertEquals(1, a.of(first).skipStreak)
        assertEquals(1, a.of(first).shown)
    }

    @Test
    fun theAppGoingToTheBackgroundIsNotASkip() {
        val a = GameAffinity()
        val f = feed(a)
        f.ensureSize(2)
        f.pageShown(0)
        f.pagesHidden()
        assertEquals(0, a.totalShown)
    }

    @Test
    fun aSkippedGameComesLessOftenInALongFeed() {
        // The player always swipes past memory match and plays the rest: memory should become rarer than the others.
        val a = GameAffinity()
        val f = feed(a, seed = 4)
        for (i in 0 until 120) {
            f.ensureSize(i + 2)
            f.pageShown(i)
            val round = f.snapshot().pages[i]
            if (round.kind == word) { f.type(i, 'c') } // touches a word page; other games are swiped past
        }
        val kinds = f.snapshot().pages.map { it.kind }.take(120)
        val memoryShare = kinds.count { it == memory }
        val tubesShare = kinds.count { it == tubes }
        // Tubes is skipped too, so only compare with the game that was played: word.
        val wordShare = kinds.count { it == word }
        assertTrue(wordShare > memoryShare, "word $wordShare vs memory $memoryShare (tubes $tubesShare)")
        assertTrue(memoryShare > 0, "a skipped game must still show up")
    }
}
