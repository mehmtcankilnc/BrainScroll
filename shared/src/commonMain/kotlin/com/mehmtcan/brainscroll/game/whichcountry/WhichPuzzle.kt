package com.mehmtcan.brainscroll.game.whichcountry

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.GameLevels
import com.mehmtcan.brainscroll.game.map.MapCountry
import com.mehmtcan.brainscroll.game.map.MapProjection
import com.mehmtcan.brainscroll.game.map.MapWindow
import com.mehmtcan.brainscroll.game.map.WorldMap
import com.mehmtcan.brainscroll.game.wordle.Language
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/** A question: the country shown alone, the four names to choose from (the right one among them) and the window the country fills. */
class WhichQuestion(val country: MapCountry, val options: List<MapCountry>, val window: MapWindow)

/**
 * A run of which country: [rounds] countries of one [level], from the [seed]. A country is drawn alone, with nothing around it, and
 * the player picks its name from four. The wrong names are countries of the same continent that are about as big (a small island is
 * not offered beside a giant, so size gives nothing away). Only countries whose outline alone is a fair picture ([MapCountry.silhouette])
 * are asked; the level is the size:
 *  - easy: a big country (300 000 square kilometres and more);
 *  - medium: a middle-sized one;
 *  - hard: a small one (under 20 000 square kilometres, islands included).
 * The countries come from the map file only, so a saved run needs just the level and the seed.
 *
 * With [capital] set the player is asked the capital instead of the country (find the capital): the same shapes and the same four countries,
 * but the four choices are their capitals, and only countries with one in `capitals.txt` are asked or offered.
 */
class WhichPuzzle(val level: Int, val seed: Int, val map: WorldMap, val capital: Boolean = false) {
    init {
        require(level in 1..3) { "level $level" }
        require(seed >= 0) { "seed $seed" }
    }

    val shape: GameLevels.WhichShape get() = GameLevels.whichCountry(Difficulty.entries[level - 1])
    val rounds: Int get() = shape.rounds

    private val questions: List<WhichQuestion> by lazy {
        val order = pool(map, level, capital).shuffled(Random(seed.toLong() * 7_919L + 29))
        List(rounds) { i ->
            val country = order[i % order.size]
            WhichQuestion(country, optionsFor(map, country, Random(seed.toLong() * 104_729L + i), capital), windowFor(country))
        }
    }

    /** The question of round [round] (from 0). The same run always gives the same questions. */
    fun question(round: Int): WhichQuestion {
        require(round in 0 until rounds) { "round $round" }
        return questions[round]
    }

    /** What the choices of [country] say: its name, or its capital in a capital run. */
    fun label(country: MapCountry, language: Language): String =
        if (capital) country.capital(language) ?: country.name(language) else country.name(language)

    /** The level and the seed in base 36. */
    fun encode(): String = "$level${seed.toString(36)}"

    override fun equals(other: Any?) = other is WhichPuzzle && level == other.level && seed == other.seed && map === other.map && capital == other.capital

    override fun hashCode() = 31 * (31 * level + seed) + if (capital) 1 else 0

    companion object {
        private const val BIG_KM2 = 300_000
        private const val SMALL_KM2 = 20_000
        private const val MIN_KM2 = 100

        /** How many of the nearest sizes the wrong names are drawn from. */
        private const val NEAR = 9

        /** The countries a level may ask. */
        fun pool(map: WorldMap, level: Int, capital: Boolean = false): List<MapCountry> = map.countries.filter { c ->
            c.askable && c.silhouette && (!capital || c.capitals != null) && when (level) {
                1 -> c.areaKm2 >= BIG_KM2
                2 -> c.areaKm2 in SMALL_KM2 until BIG_KM2
                else -> c.areaKm2 in MIN_KM2 until SMALL_KM2
            }
        }

        /** The country alone, a little room around it. */
        fun windowFor(country: MapCountry): MapWindow {
            val projection = MapProjection(country.centerLon, country.centerLat)
            var minX = 1e9; var minY = 1e9; var maxX = -1e9; var maxY = -1e9
            for (p in country.polygons) {
                val ring = p.rings.firstOrNull() ?: continue
                var i = 0
                while (i < ring.size) {
                    val lon = ring[i].toDouble(); val lat = ring[i + 1].toDouble()
                    if (projection.isNear(lon, lat)) {
                        val (x, y) = projection.project(lon, lat)
                        minX = min(minX, x); maxX = max(maxX, x); minY = min(minY, y); maxY = max(maxY, y)
                    }
                    i += 2
                }
            }
            val half = max(max(maxX - minX, maxY - minY) / 2, 1e-4) * 1.1
            return MapWindow(country.centerLon, country.centerLat, (minX + maxX) / 2, (minY + maxY) / 2, half, half)
        }

        /** Four names for [country] in a fixed order for the [random]: the right one and three of about its size on its continent. */
        fun optionsFor(map: WorldMap, country: MapCountry, random: Random, capital: Boolean = false): List<MapCountry> {
            fun gap(c: MapCountry) = abs(ln(c.areaKm2.toDouble().coerceAtLeast(1.0)) - ln(country.areaKm2.toDouble().coerceAtLeast(1.0)))
            val others = map.countries.filter { it.askable && it.id != country.id && (!capital || it.capitals != null) }
            val sameContinent = others.filter { it.continent == country.continent }.sortedBy { gap(it) }
            val wrong = ArrayList<MapCountry>()
            wrong += sameContinent.take(NEAR).shuffled(random).take(3)
            if (wrong.size < 3) wrong += others.filter { it !in wrong }.sortedBy { gap(it) }.take(NEAR).shuffled(random).take(3 - wrong.size)
            return (wrong + country).shuffled(random)
        }

        /** Reads what [encode] wrote. Null if it is not a run (so a saved game of another kind starts a new one). */
        fun decode(text: String, map: WorldMap, capital: Boolean = false): WhichPuzzle? {
            if (text.length < 2) return null
            val level = text[0].digitToIntOrNull() ?: return null
            val seed = text.substring(1).toIntOrNull(36) ?: return null
            return runCatching { WhichPuzzle(level, seed, map, capital) }.getOrNull()
        }
    }
}
