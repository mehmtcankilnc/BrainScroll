package com.mehmtcan.brainscroll.game.map

import com.mehmtcan.brainscroll.game.wordle.Language
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/** One polygon of a country: the outline first, then its holes. Each ring is `[lon0, lat0, lon1, lat1, ...]` in degrees. */
class MapPolygon(val rings: List<FloatArray>)

/**
 * A country of the baked world map (`files/map/world.txt`, built by `tools/maps/build_world.py` from Natural Earth).
 * [askable] countries are the ones a game may ask for; the others are only drawn as neighbours (disputed or dependent places).
 * [silhouette] says the country alone is a fair picture to name (see the build script).
 */
class MapCountry(
    val id: String,
    val continent: String,
    val askable: Boolean,
    val areaKm2: Int,
    val names: List<String>,
    val silhouette: Boolean,
    val polygons: List<MapPolygon>,
    /** The capital in the seven languages (`files/map/capitals.txt`), or null for a country the capital game does not ask. */
    val capitals: List<String>? = null,
) {
    private fun index(language: Language): Int = when (language) {
        Language.EN -> 0
        Language.TR -> 1
        Language.ES -> 2
        Language.FR -> 3
        Language.PT -> 4
        Language.DE -> 5
        Language.IT -> 6
    }

    fun name(language: Language): String = names[index(language)]

    /** The name of the capital in [language], or null if this country has none in the file. */
    fun capital(language: Language): String? = capitals?.get(index(language))

    private val box: DoubleArray by lazy {
        var minLon = 1e9; var minLat = 1e9; var maxLon = -1e9; var maxLat = -1e9
        for (p in polygons) for (ring in p.rings.take(1)) {
            var i = 0
            while (i < ring.size) {
                minLon = min(minLon, ring[i].toDouble()); maxLon = max(maxLon, ring[i].toDouble())
                minLat = min(minLat, ring[i + 1].toDouble()); maxLat = max(maxLat, ring[i + 1].toDouble())
                i += 2
            }
        }
        doubleArrayOf(minLon, minLat, maxLon, maxLat)
    }

    /** The middle of the country's bounding box, longitude then latitude. */
    val centerLon: Double get() = (box[0] + box[2]) / 2
    val centerLat: Double get() = (box[1] + box[3]) / 2

    /**
     * How big the country is when drawn alone, in degrees of arc on the globe (its longer side seen from its own middle). Used to decide
     * how far to zoom so the country is a tappable size.
     */
    val extentDegrees: Double by lazy {
        val projection = MapProjection(centerLon, centerLat)
        var minX = 1e9; var minY = 1e9; var maxX = -1e9; var maxY = -1e9
        for (p in polygons) for (ring in p.rings.take(1)) {
            var i = 0
            while (i < ring.size) {
                val (x, y) = projection.project(ring[i].toDouble(), ring[i + 1].toDouble())
                minX = min(minX, x); maxX = max(maxX, x); minY = min(minY, y); maxY = max(maxY, y)
                i += 2
            }
        }
        max(maxX - minX, maxY - minY) * 180.0 / PI
    }
}

/** The countries of the map, in the order of the file (by their three-letter id). */
class WorldMap(val countries: List<MapCountry>) {
    private val byId: Map<String, MapCountry> = countries.associateBy { it.id }

    operator fun get(id: String): MapCountry? = byId[id]

    fun contains(id: String): Boolean = id in byId

    val askable: List<MapCountry> get() = countries.filter { it.askable }

    companion object {
        val Empty = WorldMap(emptyList())

        /**
         * Reads the text of `world.txt`; [capitalsText] is `capitals.txt` (one line a country: `id|EN|TR|ES|FR|PT|DE|IT`), empty when the
         * capitals are not needed.
         */
        fun parse(text: String, capitalsText: String = ""): WorldMap {
            val capitalOf = HashMap<String, List<String>>()
            for (line in capitalsText.lineSequence()) {
                val parts = line.split('|')
                if (parts.size == 8) capitalOf[parts[0]] = parts.subList(1, 8)
            }
            val countries = ArrayList<MapCountry>()
            var head: List<String>? = null
            var polygons = ArrayList<MapPolygon>()
            var rings = ArrayList<FloatArray>()
            fun closePolygon() {
                if (rings.isNotEmpty()) polygons += MapPolygon(rings)
                rings = ArrayList()
            }
            fun closeCountry() {
                closePolygon()
                val h = head ?: return
                countries += MapCountry(
                    id = h[1], continent = h[2], askable = h[3] == "P", areaKm2 = h[4].toInt(), names = h.subList(6, 13),
                    silhouette = h[13] == "1", polygons = polygons, capitals = capitalOf[h[1]],
                )
                polygons = ArrayList()
            }
            for (line in text.lineSequence()) {
                when {
                    line.startsWith("C|") -> { closeCountry(); head = line.split('|') }
                    line == "P" -> closePolygon()
                    line.startsWith("R|") -> {
                        val pairs = line.substring(2).split(' ')
                        val ring = FloatArray(pairs.size * 2)
                        for ((i, pair) in pairs.withIndex()) {
                            val comma = pair.indexOf(',')
                            ring[i * 2] = pair.substring(0, comma).toFloat()
                            ring[i * 2 + 1] = pair.substring(comma + 1).toFloat()
                        }
                        rings += ring
                    }
                }
            }
            closeCountry()
            return WorldMap(countries)
        }
    }
}

/** Lambert azimuthal equal-area projection centred on ([lon0], [lat0]) degrees, on the unit sphere. x grows east, y grows north. */
class MapProjection(lon0: Double, lat0: Double) {
    private val l0 = lon0 * PI / 180.0
    private val sinF0 = sin(lat0 * PI / 180.0)
    private val cosF0 = cos(lat0 * PI / 180.0)

    /** True if the point is on the near side of the globe (well within 90 degrees of the centre); beyond it the projection blows up. */
    fun isNear(lon: Double, lat: Double): Boolean {
        val l = lon * PI / 180.0
        val f = lat * PI / 180.0
        return sinF0 * sin(f) + cosF0 * cos(f) * cos(l - l0) > 0.05
    }

    fun project(lon: Double, lat: Double): Pair<Double, Double> {
        val l = lon * PI / 180.0
        val f = lat * PI / 180.0
        val cosC = sinF0 * sin(f) + cosF0 * cos(f) * cos(l - l0)
        val k = sqrt(2.0 / (1.0 + cosC).coerceAtLeast(1e-9))
        return Pair(k * cos(f) * sin(l - l0), k * (cosF0 * sin(f) - sinF0 * cos(f) * cos(l - l0)))
    }
}

/**
 * The part of the map a question shows: the [projection] and the box it fills, `[cx - halfW, cx + halfW] x [cy - halfH, cy + halfH]`
 * in projected units.
 */
class MapWindow(lon0: Double, lat0: Double, val cx: Double, val cy: Double, val halfW: Double, val halfH: Double) {
    val projection = MapProjection(lon0, lat0)

    companion object {
        /** A square window [spanDegrees] across (of arc), centred on a point. */
        fun centered(lon: Double, lat: Double, spanDegrees: Double): MapWindow {
            val half = spanDegrees * PI / 360.0
            return MapWindow(lon, lat, 0.0, 0.0, half, half)
        }

        /** The smallest window that holds a longitude/latitude box. */
        fun ofBox(minLon: Double, minLat: Double, maxLon: Double, maxLat: Double): MapWindow {
            val lon0 = (minLon + maxLon) / 2
            val lat0 = (minLat + maxLat) / 2
            val projection = MapProjection(lon0, lat0)
            var minX = 1e9; var minY = 1e9; var maxX = -1e9; var maxY = -1e9
            for (i in 0..12) for (j in 0..12) {
                val (x, y) = projection.project(minLon + (maxLon - minLon) * i / 12, minLat + (maxLat - minLat) * j / 12)
                minX = min(minX, x); maxX = max(maxX, x); minY = min(minY, y); maxY = max(maxY, y)
            }
            return MapWindow(lon0, lat0, (minX + maxX) / 2, (minY + maxY) / 2, (maxX - minX) / 2, (maxY - minY) / 2)
        }
    }
}

/** A [window] fitted to a drawing area of [width] x [height] pixels: the window is centred and scaled to fit, keeping its shape. */
class MapView(val window: MapWindow, val width: Float, val height: Float) {
    val scale: Double = min(width / (2 * window.halfW), height / (2 * window.halfH))

    fun toScreen(lon: Double, lat: Double): Pair<Float, Float> {
        val (x, y) = window.projection.project(lon, lat)
        return Pair((width / 2 + (x - window.cx) * scale).toFloat(), (height / 2 - (y - window.cy) * scale).toFloat())
    }

    /**
     * The rings of [polygon] on the screen, or null if any point of it is on the far side of the globe (such a polygon is nowhere near the
     * window and its projection is meaningless).
     */
    fun screenRings(polygon: MapPolygon): List<FloatArray>? {
        val out = ArrayList<FloatArray>(polygon.rings.size)
        for (ring in polygon.rings) {
            val screen = FloatArray(ring.size)
            var i = 0
            while (i < ring.size) {
                if (!window.projection.isNear(ring[i].toDouble(), ring[i + 1].toDouble())) return null
                val (sx, sy) = toScreen(ring[i].toDouble(), ring[i + 1].toDouble())
                screen[i] = sx; screen[i + 1] = sy
                i += 2
            }
            out += screen
        }
        return out
    }

    /**
     * The country under the point ([x], [y]) in pixels, or null for the sea. A tap that misses every country by less than [tolerance]
     * pixels goes to the nearest country (a finger is wider than a small island).
     */
    fun countryAt(map: WorldMap, x: Float, y: Float, tolerance: Float): MapCountry? {
        var best: MapCountry? = null
        var bestDistance = Double.MAX_VALUE
        for (country in map.countries) {
            for (polygon in country.polygons) {
                val screen = screenRings(polygon) ?: continue
                if (insideEvenOdd(screen, x, y)) return country
                val edge = distanceToRing(screen[0], x, y)
                if (edge < bestDistance) { bestDistance = edge; best = country }
            }
        }
        return if (bestDistance <= tolerance) best else null
    }

    private fun insideEvenOdd(rings: List<FloatArray>, x: Float, y: Float): Boolean {
        var inside = false
        for (ring in rings) {
            var j = ring.size - 2
            var i = 0
            while (i < ring.size) {
                val xi = ring[i]; val yi = ring[i + 1]; val xj = ring[j]; val yj = ring[j + 1]
                if ((yi > y) != (yj > y) && x < (xj - xi) * (y - yi) / (yj - yi) + xi) inside = !inside
                j = i
                i += 2
            }
        }
        return inside
    }

    private fun distanceToRing(ring: FloatArray, x: Float, y: Float): Double {
        var best = Double.MAX_VALUE
        var i = 0
        while (i + 3 < ring.size) {
            val d = distanceToSegment(x, y, ring[i], ring[i + 1], ring[i + 2], ring[i + 3])
            if (d < best) best = d
            i += 2
        }
        return best
    }

    private fun distanceToSegment(px: Float, py: Float, ax: Float, ay: Float, bx: Float, by: Float): Double {
        val dx = bx - ax; val dy = by - ay
        val len2 = dx * dx + dy * dy
        val t = if (len2 == 0f) 0f else (((px - ax) * dx + (py - ay) * dy) / len2).coerceIn(0f, 1f)
        return hypot((px - (ax + t * dx)).toDouble(), (py - (ay + t * dy)).toDouble())
    }
}

/**
 * A point inside [country] on the screen, as `(x, y)` pixels, or null if the country is off the screen: the middle of the widest stretch
 * of the biggest polygon along its middle line. Tests use it to tap a country.
 */
fun MapView.interiorPoint(country: MapCountry): Pair<Float, Float>? {
    var best: Pair<Float, Float>? = null
    var bestWidth = 0f
    for (polygon in country.polygons) {
        val outline = screenRings(polygon)?.firstOrNull() ?: continue
        val xs = FloatArray(outline.size / 2) { outline[it * 2] }
        val ys = FloatArray(outline.size / 2) { outline[it * 2 + 1] }
        val minY = ys.min(); val maxY = ys.max()
        for (step in 1..7) {
            val y = minY + (maxY - minY) * step / 8
            val crossings = ArrayList<Float>()
            for (i in xs.indices) {
                val j = (i + 1) % xs.size
                if ((ys[i] > y) != (ys[j] > y)) crossings += xs[i] + (y - ys[i]) / (ys[j] - ys[i]) * (xs[j] - xs[i])
            }
            crossings.sort()
            var k = 0
            while (k + 1 < crossings.size) {
                val a = crossings[k]; val b = crossings[k + 1]
                val mid = (a + b) / 2
                if (b - a > bestWidth && mid in 0f..width && y in 0f..height) { bestWidth = b - a; best = Pair(mid, y) }
                k += 2
            }
        }
    }
    return best
}
