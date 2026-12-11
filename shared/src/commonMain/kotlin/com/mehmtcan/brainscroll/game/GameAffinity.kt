package com.mehmtcan.brainscroll.game

import kotlin.math.pow
import kotlin.random.Random

/** What one game has been to the player so far: pages shown, pages played, puzzles finished, and skips in a row. */
data class GameSignals(
    /** Pages of this game that were shown and then left behind. */
    val shown: Int = 0,
    /** Of those, the ones the player touched. */
    val engaged: Int = 0,
    /** Of those, the ones that were finished (won or lost). */
    val finished: Int = 0,
    /** Pages of this game swiped past without a touch, one after the other. Playing the game again sets it to 0. */
    val skipStreak: Int = 0,
)

/** What happened to a page when the player left it. */
enum class PageOutcome { Skipped, Played }

/**
 * What the feed has learned about which games the player likes, and the dice it rolls to choose the next game.
 *
 * Everything stays on the device. The signals are only counts per game: a page that was swiped past without a touch,
 * a page that was played, a puzzle that was finished. [weight] turns them into a number (1 is neutral):
 * - Playing a game and finishing its puzzles raises it; swiping past it lowers it.
 * - One skip lowers a game a little, three in a row clearly. Playing it once puts the streak of skips back to zero.
 * - A game never goes below [MIN_WEIGHT], so it always has a chance to come back.
 * - The first [RAMP_PAGES] pages count for less and less: with nothing learned yet every game is equal.
 *
 * [onChange] is called after every change, so the caller can save [encode].
 */
class GameAffinity(
    initial: Map<GameKind, GameSignals> = emptyMap(),
    /** Games to show more often to a new player, each with how many times likelier it is at the very start (see [FEED_STARTERS]). */
    private val starters: Map<GameKind, Double> = emptyMap(),
    private val onChange: (GameAffinity) -> Unit = {},
) {
    private val signals = initial.toMutableMap()

    fun of(kind: GameKind): GameSignals = signals[kind] ?: GameSignals()

    /** Pages that were shown and left, all games together. */
    val totalShown: Int get() = signals.values.sumOf { it.shown }

    /** A page of [kind] was left behind: [PageOutcome.Skipped] if the player never touched it, [PageOutcome.Played] if they did. */
    fun record(kind: GameKind, outcome: PageOutcome) {
        val s = of(kind)
        signals[kind] = when (outcome) {
            PageOutcome.Skipped -> s.copy(shown = s.shown + 1, skipStreak = s.skipStreak + 1)
            PageOutcome.Played -> s.copy(shown = s.shown + 1, engaged = s.engaged + 1, skipStreak = 0)
        }
        onChange(this)
    }

    /** A puzzle of [kind] was finished (won or lost). */
    fun recordFinished(kind: GameKind) {
        val s = of(kind)
        signals[kind] = s.copy(finished = s.finished + 1)
        onChange(this)
    }

    /** How much the player seems to like [kind]: 1 is neutral, more is liked, less is skipped. Never below [MIN_WEIGHT]. */
    fun weight(kind: GameKind): Double {
        val s = of(kind)
        // Smoothed rates: with no history they are the neutral 0.5, so a single page cannot swing the weight far.
        val engage = (s.engaged + 1.0) / (s.shown + 2.0)
        val complete = (s.finished + 1.0) / (s.engaged + 2.0)
        val like = (0.5 + engage + 0.3 * complete) / NEUTRAL_LIKE
        val raw = like * skipPenalty(s.skipStreak)
        // Little has been learned yet: blend toward 1.
        val learned = (totalShown.toDouble() / RAMP_PAGES).coerceAtMost(1.0)
        val learnedWeight = (1.0 + (raw - 1.0) * learned).coerceAtLeast(MIN_WEIGHT)
        return learnedWeight * starterBoost(kind)
    }

    /**
     * How much a starter game is pushed: its full factor with nothing learned yet, fading to 1 over [STARTER_FADE_PAGES] pages,
     * so a new player meets the chosen games first and the player's own taste takes over later.
     */
    private fun starterBoost(kind: GameKind): Double {
        val factor = starters[kind] ?: return 1.0
        val fade = (1.0 - totalShown.toDouble() / STARTER_FADE_PAGES).coerceIn(0.0, 1.0)
        return 1.0 + (factor - 1.0) * fade
    }

    /**
     * The next game among [candidates]. The game of the page before ([previous]) is not chosen again unless it is the only
     * one; the games of the last [recent] pages count for half. [sharpen] above 1 makes the liked games stand out even more
     * (the first page of a new feed uses it, so the games the player plays most come first).
     */
    fun pick(candidates: List<GameKind>, previous: GameKind?, random: Random, recent: List<GameKind> = emptyList(), sharpen: Double = 1.0): GameKind {
        require(candidates.isNotEmpty()) { "no game to choose from" }
        val pool = candidates.filter { it != previous }.ifEmpty { candidates }
        val weights = pool.map { kind ->
            var w = weight(kind).pow(sharpen)
            if (kind in recent) w *= 0.5
            w
        }
        var roll = random.nextDouble() * weights.sum()
        for (i in pool.indices) {
            roll -= weights[i]
            if (roll < 0) return pool[i]
        }
        return pool.last()
    }

    /** The signals as text for the settings table: `game:shown:engaged:finished:skipStreak` entries separated by `;`. */
    fun encode(): String = signals.entries
        .filter { it.value != GameSignals() }
        .joinToString(";") { (k, s) -> "${k.id}:${s.shown}:${s.engaged}:${s.finished}:${s.skipStreak}" }

    /** Forgets everything the feed has learned. */
    fun reset() {
        signals.clear()
        onChange(this)
    }

    private fun skipPenalty(streak: Int): Double = when {
        streak <= 0 -> 1.0
        streak == 1 -> 0.9
        streak == 2 -> 0.75
        streak == 3 -> 0.5
        streak == 4 -> 0.35
        else -> 0.25
    }

    companion object {
        /** A game never gets less than this, so it can always come back. */
        const val MIN_WEIGHT = 0.12

        /** How many pages the feed needs to have seen before it fully trusts what it learned. */
        const val RAMP_PAGES = 10

        /** Over how many pages the push of the starter games fades out. */
        const val STARTER_FADE_PAGES = 40

        /** The [like] value of a game with no history, to divide by so that it comes out as 1. */
        private const val NEUTRAL_LIKE = 1.15

        /** Reads what [encode] wrote. Unknown games and broken entries are skipped. */
        fun decode(text: String?, starters: Map<GameKind, Double> = emptyMap(), onChange: (GameAffinity) -> Unit = {}): GameAffinity {
            val map = mutableMapOf<GameKind, GameSignals>()
            for (entry in text.orEmpty().split(";")) {
                val p = entry.split(":")
                val kind = GameKind.fromId(p.getOrNull(0).orEmpty()) ?: continue
                val n = p.drop(1).mapNotNull { it.toIntOrNull() }
                if (n.size != 4) continue
                map[kind] = GameSignals(n[0], n[1], n[2], n[3])
            }
            return GameAffinity(map, starters, onChange)
        }
    }
}

/**
 * The games a new player should meet first, for example the ones the Reels and ads push. Each number says how many times
 * likelier the game is than a normal one at the very start; the push fades over [GameAffinity.STARTER_FADE_PAGES] pages
 * and the player's own taste replaces it. Add or remove lines here; an empty map means every game starts equal.
 */
val FEED_STARTERS: Map<GameKind, Double> = mapOf(
    GameKind.Word to 4.0,
    GameKind.TopicGroups to 4.0,
    GameKind.WordLadder to 4.0,
    GameKind.LetterSwap to 4.0,
    GameKind.DotCount to 4.0,
    GameKind.AngleSense to 4.0,
    GameKind.FindCountry to 4.0,
    GameKind.WhichCountry to 4.0,
    GameKind.Rectangles to 4.0,
    GameKind.Queens to 4.0,
    GameKind.WordHunt to 4.0,
    GameKind.FillRatio to 4.0,
    GameKind.Mines to 4.0,
)
