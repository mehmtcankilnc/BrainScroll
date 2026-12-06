package com.mehmtcan.brainscroll.game.findcountry

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.GameLevels
import com.mehmtcan.brainscroll.game.map.MapCountry
import com.mehmtcan.brainscroll.game.map.MapProjection
import com.mehmtcan.brainscroll.game.map.MapWindow
import com.mehmtcan.brainscroll.game.map.WorldMap
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/** The continent windows of the easy level: a longitude/latitude box for each continent of the map file. */
internal object ContinentWindows {
    private val boxes = mapOf(
        "Europe" to doubleArrayOf(-25.0, 34.0, 45.0, 72.0),
        "Asia" to doubleArrayOf(25.0, -12.0, 150.0, 72.0),
        "Africa" to doubleArrayOf(-20.0, -36.0, 55.0, 38.0),
        "North America" to doubleArrayOf(-170.0, 7.0, -52.0, 72.0),
        "South America" to doubleArrayOf(-83.0, -57.0, -33.0, 13.0),
        "Oceania" to doubleArrayOf(110.0, -48.0, 180.0, 2.0),
    )
    private val windows = HashMap<String, MapWindow>()

    fun of(continent: String): MapWindow? = boxes[continent]?.let { b -> windows.getOrPut(continent) { MapWindow.ofBox(b[0], b[1], b[2], b[3]) } }
}

/** A question: the country to find and the part of the map that is shown. */
class FindQuestion(val country: MapCountry, val window: MapWindow)

/**
 * A run of find the country: [rounds] countries of one [level], from the [seed]. The player is told a name and taps the country on the
 * map. Which countries a level asks depends on how big they come out on the screen, so every one is a fair target for a finger:
 *  - easy: a country that is big enough to tap on a map of its whole continent (Brazil, Egypt, Sweden), shown on that map;
 *  - medium: a smaller one, on a window around it a few times its own size, so its neighbours show;
 *  - hard: a small country (under 20 000 square kilometres), on a close window.
 * Disputed and dependent places are never asked; they are drawn as plain neighbours. The countries come from the map file only, so a saved
 * run needs just the level and the seed.
 */
class FindPuzzle(val level: Int, val seed: Int, val map: WorldMap) {
    init {
        require(level in 1..3) { "level $level" }
        require(seed >= 0) { "seed $seed" }
    }

    val shape: GameLevels.FindShape get() = GameLevels.findCountry(Difficulty.entries[level - 1])
    val rounds: Int get() = shape.rounds

    private val questions: List<FindQuestion> by lazy {
        val pool = pool(map, level)
        val order = pool.shuffled(Random(seed.toLong() * 7_919L + 13))
        List(rounds) { i -> order[i % order.size].let { FindQuestion(it, windowFor(it, level, Random(seed.toLong() * 104_729L + i), map)) } }
    }

    /** The question of round [round] (from 0). The same run always gives the same questions. */
    fun question(round: Int): FindQuestion {
        require(round in 0 until rounds) { "round $round" }
        return questions[round]
    }

    /** The level and the seed in base 36. */
    fun encode(): String = "$level${seed.toString(36)}"

    override fun equals(other: Any?) = other is FindPuzzle && level == other.level && seed == other.seed && map === other.map

    override fun hashCode() = 31 * level + seed

    companion object {
        /** The size of the map area on a phone, in dp, that decides how big a country comes out (see [EASY_DP]). */
        private const val AREA_WIDTH_DP = 330.0
        private const val AREA_HEIGHT_DP = 300.0

        /** A country that comes out at least this many dp across on the map of its continent is big enough to tap there. */
        private const val EASY_DP = 48.0

        private fun inEasyPool(country: MapCountry): Boolean {
            val window = ContinentWindows.of(country.continent) ?: return false
            val scale = min(AREA_WIDTH_DP / (2 * window.halfW), AREA_HEIGHT_DP / (2 * window.halfH))
            return country.extentDegrees * PI / 180.0 * scale >= EASY_DP
        }

        /** The countries a level may ask. */
        fun pool(map: WorldMap, level: Int): List<MapCountry> = map.countries.filter { c ->
            c.askable && when (level) {
                1 -> inEasyPool(c)
                2 -> !inEasyPool(c) && c.areaKm2 >= SMALL_KM2
                else -> c.areaKm2 in MIN_KM2 until SMALL_KM2 && c.silhouette && c.extentDegrees * AREA_HEIGHT_DP / hardSpan(c) >= HARD_DP
            }
        }

        /** An outline projected on a window: its box and its area, to tell how much land a window holds. */
        private class Flat(val minX: Double, val minY: Double, val maxX: Double, val maxY: Double, val area: Double)

        private fun flatten(map: WorldMap, projection: MapProjection): List<Flat> {
            val out = ArrayList<Flat>()
            for (c in map.countries) for (p in c.polygons) {
                val ring = p.rings.firstOrNull() ?: continue
                var minX = 1e9; var minY = 1e9; var maxX = -1e9; var maxY = -1e9
                var far = false
                val xs = DoubleArray(ring.size / 2); val ys = DoubleArray(ring.size / 2)
                for (i in xs.indices) {
                    val lon = ring[i * 2].toDouble(); val lat = ring[i * 2 + 1].toDouble()
                    if (!projection.isNear(lon, lat)) { far = true; break }
                    val (x, y) = projection.project(lon, lat)
                    xs[i] = x; ys[i] = y
                    minX = min(minX, x); maxX = max(maxX, x); minY = min(minY, y); maxY = max(maxY, y)
                }
                if (far) continue
                var a = 0.0
                for (i in xs.indices) { val j = (i + 1) % xs.size; a += xs[i] * ys[j] - xs[j] * ys[i] }
                out += Flat(minX, minY, maxX, maxY, kotlin.math.abs(a) / 2)
            }
            return out
        }

        /** How much land a window holds: each outline's area, in proportion to how much of its box the window covers. */
        private fun landIn(flats: List<Flat>, cx: Double, cy: Double, half: Double): Double {
            var sum = 0.0
            for (f in flats) {
                val w = min(f.maxX, cx + half) - max(f.minX, cx - half)
                val h = min(f.maxY, cy + half) - max(f.minY, cy - half)
                if (w <= 0 || h <= 0) continue
                val box = (f.maxX - f.minX) * (f.maxY - f.minY)
                sum += if (box <= 0) 0.0 else f.area * (w * h / box)
            }
            return sum
        }

        /**
         * The window of a question about [country] on [level]. With a [random] the window is moved off the country (the country stays whole
         * inside, with a margin), so the answer is not the thing in the middle of the map; with the [map] too, the move is the one of several
         * random tries that puts the most land in the window (not a sea with the country on its edge).
         */
        fun windowFor(country: MapCountry, level: Int, random: Random? = null, map: WorldMap? = null): MapWindow {
            if (level == 1) return ContinentWindows.of(country.continent) ?: MapWindow.centered(country.centerLon, country.centerLat, 60.0)
            val span = if (level == 2) min(40.0, max(8.0, country.extentDegrees * 5)) else hardSpan(country)
            if (random == null) return MapWindow.centered(country.centerLon, country.centerLat, span)
            // How far the country's middle may sit from the middle of the window: half the window less half the country and a margin.
            val room = ((span - country.extentDegrees) / 2 - span * 0.1).coerceAtLeast(0.0) * PI / 180.0
            val half = span * PI / 360.0
            var bestDx = (random.nextDouble() * 2 - 1) * room
            var bestDy = (random.nextDouble() * 2 - 1) * room
            if (map != null && room > 0.0) {
                val flats = flatten(map, MapProjection(country.centerLon, country.centerLat))
                var best = landIn(flats, bestDx, bestDy, half)
                repeat(TRIES) {
                    val dx = (random.nextDouble() * 2 - 1) * room
                    val dy = (random.nextDouble() * 2 - 1) * room
                    val land = landIn(flats, dx, dy, half)
                    if (land > best) { best = land; bestDx = dx; bestDy = dy }
                }
            }
            return MapWindow(country.centerLon, country.centerLat, bestDx, bestDy, half, half)
        }

        /**
         * The hard window: far enough out to show the neighbours (a country comes out only 16 to 25 dp across), and the smallest ones, which
         * would be a speck even on the closest such window, are not asked ([HARD_DP]).
         */
        private fun hardSpan(country: MapCountry): Double = min(18.0, max(6.0, country.extentDegrees * 14))

        private const val HARD_DP = 14.0

        /** How many random moves of the window are tried for the one with the most land. */
        private const val TRIES = 24

        private const val SMALL_KM2 = 20_000
        private const val MIN_KM2 = 100

        /** Reads what [encode] wrote. Null if it is not a run (so a saved game of another kind starts a new one). */
        fun decode(text: String, map: WorldMap): FindPuzzle? {
            if (text.length < 2) return null
            val level = text[0].digitToIntOrNull() ?: return null
            val seed = text.substring(1).toIntOrNull(36) ?: return null
            return runCatching { FindPuzzle(level, seed, map) }.getOrNull()
        }
    }
}
