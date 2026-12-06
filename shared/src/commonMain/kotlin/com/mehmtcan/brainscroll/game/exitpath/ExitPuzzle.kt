package com.mehmtcan.brainscroll.game.exitpath

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.GameLevels
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/** A point of the box. The box is [ExitPuzzle.BOX_LENGTH] long (x, from the launch wall to the holes) and 1 wide (y). */
data class ExitPoint(val x: Double, val y: Double)

/** A short slanted bar the ball bounces off: its middle and the angle (degrees) it leans at. */
data class ExitBumper(val cx: Double, val cy: Double, val degrees: Int) {
    val a: ExitPoint get() = ExitPoint(cx - cos(degrees * PI / 180.0) * LENGTH / 2.0, cy - sin(degrees * PI / 180.0) * LENGTH / 2.0)
    val b: ExitPoint get() = ExitPoint(cx + cos(degrees * PI / 180.0) * LENGTH / 2.0, cy + sin(degrees * PI / 180.0) * LENGTH / 2.0)

    companion object {
        const val LENGTH = 0.24
        val ANGLES = listOf(30, 45, 60, 120, 135, 150)
    }
}

/** A round: where the ball is launched and at what angle, the bumpers, and where it goes (the [path] and the hole it leaves by, [answer]). */
data class ExitQuestion(
    val launchY: Double,
    val angle: Double,
    val bumpers: List<ExitBumper>,
    val path: List<ExitPoint>,
    val answer: Int,
    val bumperHits: Int,
    val bounces: Int,
    /** For each bounce point of the [path] (every point but the first and the last), true if it is a bar, false if a wall. */
    val barBounces: List<Boolean>,
)

/**
 * A run of exit path: [rounds] boxes of one [level]'s shape (see [GameLevels.exitPath]). Every box comes from the [seed] and its number
 * (see [question]), so a saved run needs only these numbers. The ball is launched from the left wall and bounces off the walls and the
 * bumpers; it leaves through the right wall, which has [holes] holes. Boxes where the ball grazes a bumper end, a wall corner or a hole
 * border are never made, so the answer is clear to the eye.
 */
class ExitPuzzle(val level: Int, val seed: Int) {
    init {
        require(level in 1..3) { "level $level" }
        require(seed >= 0) { "seed $seed" }
    }

    val shape: GameLevels.ExitShape get() = GameLevels.exitPath(Difficulty.entries[level - 1])
    val rounds: Int get() = shape.rounds

    /** The holes in the far wall: more of them make a right pick less of a guess, so fewer on the easy levels. */
    val holes: Int get() = shape.holes

    private val questions: List<ExitQuestion> by lazy { List(rounds) { make(it) } }

    /** The box of round [round] (from 0). The same run always gives the same boxes. */
    fun question(round: Int): ExitQuestion {
        require(round in 0 until rounds) { "round $round" }
        return questions[round]
    }

    private fun make(round: Int): ExitQuestion {
        val random = Random(seed.toLong() * 7_919L + round + 1)
        val shape = shape
        var tries = 0
        while (true) {
            tries++
            // After a long search the demands on the bumpers are dropped: a box is always made.
            val relaxed = tries > RELAX_AFTER
            val bumpers = scatter(if (relaxed) 1 else shape.bumpers, random)
            val launchY = 0.15 + random.nextDouble() * 0.7
            val angle = (8.0 + random.nextDouble() * 42.0) * PI / 180.0 * (if (random.nextBoolean()) 1 else -1)
            val result = trace(launchY, angle, bumpers) ?: continue
            if (result.exitY <= 0.0 || result.exitY >= 1.0) continue
            val inSlot = result.exitY * holes - floor(result.exitY * holes)
            if (inSlot < 0.18 || inSlot > 0.82) continue
            if (!relaxed && (result.hits < shape.minHits || result.hits > shape.maxHits)) continue
            if (result.bounces > shape.maxBounces + if (relaxed) 4 else 0) continue
            return ExitQuestion(launchY, angle, bumpers, result.points, floor(result.exitY * holes).toInt(), result.hits, result.bounces, result.bars)
        }
    }

    private fun scatter(count: Int, random: Random): List<ExitBumper> {
        val list = ArrayList<ExitBumper>()
        var guard = 0
        while (list.size < count && guard++ < 400) {
            val cx = 0.35 + random.nextDouble() * 0.95
            val cy = 0.15 + random.nextDouble() * 0.7
            val degrees = ExitBumper.ANGLES[random.nextInt(ExitBumper.ANGLES.size)]
            if (list.any { hypot(it.cx - cx, it.cy - cy) < MIN_APART }) continue
            list += ExitBumper(cx, cy, degrees)
        }
        return list
    }

    /** The level and the seed in base 36. */
    fun encode(): String = "$level${seed.toString(36)}"

    override fun equals(other: Any?) = other is ExitPuzzle && level == other.level && seed == other.seed

    override fun hashCode() = 31 * level + seed

    private class Traced(val points: List<ExitPoint>, val hits: Int, val bounces: Int, val exitY: Double, val bars: List<Boolean>)

    private class Hit(val t: Double, val u: Double, val a: ExitPoint, val b: ExitPoint, val bumper: Boolean, val rightWall: Boolean)

    /** Follows the ball from the left wall. Null if it grazes something or never gets out. */
    private fun trace(launchY: Double, angle: Double, bumpers: List<ExitBumper>): Traced? {
        var x = 0.0
        var y = launchY
        var dx = cos(angle)
        var dy = sin(angle)
        val points = arrayListOf(ExitPoint(x, y))
        var hits = 0
        var bounces = 0
        val bars = ArrayList<Boolean>()
        val length = BOX_LENGTH
        val walls = listOf(
            Triple(ExitPoint(0.0, 0.0), ExitPoint(length, 0.0), false),
            Triple(ExitPoint(0.0, 1.0), ExitPoint(length, 1.0), false),
            Triple(ExitPoint(0.0, 0.0), ExitPoint(0.0, 1.0), false),
            Triple(ExitPoint(length, 0.0), ExitPoint(length, 1.0), true),
        )
        repeat(40) {
            var best: Hit? = null
            for ((a, b, right) in walls) {
                val h = cross(x, y, dx, dy, a, b) ?: continue
                if (best == null || h.first < best!!.t) best = Hit(h.first, h.second, a, b, false, right)
            }
            for (bumper in bumpers) {
                val h = cross(x, y, dx, dy, bumper.a, bumper.b) ?: continue
                if (best == null || h.first < best!!.t) best = Hit(h.first, h.second, bumper.a, bumper.b, true, false)
            }
            val hit = best ?: return null
            x += dx * hit.t
            y += dy * hit.t
            points += ExitPoint(x, y)
            var nx = -(hit.b.y - hit.a.y)
            var ny = hit.b.x - hit.a.x
            val nl = hypot(nx, ny)
            nx /= nl
            ny /= nl
            if (abs(dx * nx + dy * ny) < MIN_ANGLE) return null
            if (hit.bumper) {
                if (hit.u < 0.12 || hit.u > 0.88) return null
                hits++
            } else if (hit.rightWall) {
                return Traced(points, hits, bounces, y, bars)
            } else if (hit.u < 0.001 || hit.u > 0.999) {
                return null
            }
            bounces++
            bars += hit.bumper
            val dot = dx * nx + dy * ny
            dx -= 2 * dot * nx
            dy -= 2 * dot * ny
        }
        return null
    }

    /** Where the ray from (px, py) towards (dx, dy) crosses the segment a-b: (distance along the ray, how far along the segment), or null. */
    private fun cross(px: Double, py: Double, dx: Double, dy: Double, a: ExitPoint, b: ExitPoint): Pair<Double, Double>? {
        val ex = b.x - a.x
        val ey = b.y - a.y
        val den = dx * ey - dy * ex
        if (abs(den) < 1e-9) return null
        val t = ((a.x - px) * ey - (a.y - py) * ex) / den
        val u = ((a.x - px) * dy - (a.y - py) * dx) / den
        return if (t > 1e-6 && u in 0.0..1.0) t to u else null
    }

    companion object {
        /** The box is this much longer than it is wide. */
        const val BOX_LENGTH = 1.6

        private const val MIN_APART = 0.3
        private const val MIN_ANGLE = 0.26
        private const val RELAX_AFTER = 20_000

        /** Reads what [encode] wrote. Null if it is not a run (so a saved game of another kind starts a new one). */
        fun decode(text: String): ExitPuzzle? {
            if (text.length < 2) return null
            val level = text[0].digitToIntOrNull() ?: return null
            val seed = text.substring(1).toIntOrNull(36) ?: return null
            return runCatching { ExitPuzzle(level, seed) }.getOrNull()
        }
    }
}
