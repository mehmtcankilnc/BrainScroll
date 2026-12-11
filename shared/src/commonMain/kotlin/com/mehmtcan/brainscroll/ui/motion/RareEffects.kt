package com.mehmtcan.brainscroll.ui.motion

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke as StrokeStyle
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.IntSize
import androidx.compose.runtime.mutableStateOf
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.mehmtcan.brainscroll.progress.RareWin
import com.mehmtcan.brainscroll.ui.home.BrainMascot
import com.mehmtcan.brainscroll.ui.home.MascotAccessory
import com.mehmtcan.brainscroll.ui.home.MascotFace
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** How long a rare effect runs at most (the longest particle has gone by then). */
val RareWin.durationMillis: Long
    get() = when (this) {
        RareWin.GoldRain -> 4_400L
        RareWin.Rainbow -> 5_200L
        RareWin.Stars -> 3_400L
        RareWin.Fireworks -> 3_900L
        RareWin.MascotParty -> 3_400L
    }

private enum class Kind { Ribbon, Coin, Dot, Spark, Star, Ring }

private class Particle(
    var x: Float, var y: Float, val color: Color, val kind: Kind,
    var vx: Float = 0f, var vy: Float = 0f, val g: Float = 0f, val drag: Float = 1f,
    var rot: Float = 0f, val vr: Float = 0f, var life: Float = 0f, val max: Float = 3f, val size: Float = 8f,
) {
    var a = 1f
}

private class Spawn(val atMillis: Float, val fn: () -> Unit)

/**
 * The particles of one effect, in dp, stepped 60 times a second like the design demo (same numbers: speeds are dp per step, so a coin
 * thrown at 14 flies 14dp per step). Gold coins and sparks, ribbons from both sides, a star burst with rings, fireworks.
 */
private class Field(val w: Float, val h: Float, val kind: RareWin) {
    val particles = mutableListOf<Particle>()
    val spawns = mutableListOf<Spawn>()
    var elapsedMillis = 0f
    private val rnd = Random.Default
    private fun r(a: Float, b: Float) = a + rnd.nextFloat() * (b - a)

    init {
        when (kind) {
            RareWin.GoldRain -> {
                repeat(70) { particles += Particle(w / 2, h * 0.72f, Color(0xFFFFC83D), Kind.Coin, vx = r(-5f, 5f), vy = r(-14f, -6f), g = 0.32f, rot = r(0f, 6f), vr = r(-0.3f, 0.3f), max = 4.2f, size = r(7f, 11f)) }
                repeat(46) { particles += Particle(r(0f, w), r(0f, h * 0.6f), Color(0xFFFFF3B0), Kind.Spark, vy = r(0.2f, 0.8f), life = -r(0f, 1.6f), max = r(1.2f, 3f), size = r(5f, 11f)) }
            }
            RareWin.Rainbow -> for (side in 0..1) for (i in 0 until 60) {
                val hue = ((i * 29) % 360).toFloat()
                spawns += Spawn(i * 14f) {
                    particles += Particle(if (side == 1) w + 6f else -6f, h * 0.78f, Color.hsl(hue, 0.9f, 0.6f), Kind.Ribbon, vx = (if (side == 1) -1f else 1f) * r(4f, 10f), vy = r(-17f, -8f), g = 0.3f, drag = 0.985f, rot = r(0f, 6f), vr = r(-0.4f, 0.4f), max = 4.2f, size = r(10f, 18f))
                }
            }
            RareWin.Stars, RareWin.MascotParty -> {
                val pal = listOf(Color(0xFFB97CFF), Color(0xFFFF7AD9), Color(0xFF7ADBFF), Color.White)
                repeat(46) { i ->
                    val a = r(0f, 6.28f); val v = r(2f, 9f)
                    particles += Particle(w / 2, h * 0.45f, pal[i % 4], Kind.Star, vx = cos(a) * v, vy = sin(a) * v, g = 0.03f, drag = 0.955f, rot = r(0f, 6f), vr = r(-0.15f, 0.15f), max = 3.2f, size = r(8f, 18f))
                }
                particles += Particle(w / 2, h * 0.45f, Color(0xFFB97CFF), Kind.Ring, max = 1.2f, size = 10f)
                particles += Particle(w / 2, h * 0.45f, Color(0xFFFF7AD9), Kind.Ring, max = 1.6f, size = 6f)
            }
            RareWin.Fireworks -> for (b in 0 until 5) spawns += Spawn(b * 420f) {
                val cx = r(70f, w - 70f); val cy = r(120f, h * 0.5f); val col = Color.hsl(r(0f, 360f), 0.95f, 0.62f)
                for (i in 0 until 46) {
                    val a = i / 46f * 6.28f; val v = r(3.5f, 6.5f)
                    particles += Particle(cx, cy, col, Kind.Dot, vx = cos(a) * v, vy = sin(a) * v, g = 0.06f, drag = 0.95f, max = 1.7f, size = r(2.5f, 4f))
                }
            }
        }
    }

    /** One step of 1/60 s. Returns false when nothing is left to show. */
    fun step(): Boolean {
        val dt = 1f / 60f
        elapsedMillis += dt * 1000f
        spawns.removeAll { s -> (elapsedMillis >= s.atMillis).also { if (it) s.fn() } }
        for (p in particles) {
            p.life += dt
            if (p.life < 0f) continue
            p.vx *= p.drag; p.vy *= p.drag; p.vy += p.g; p.x += p.vx; p.y += p.vy; p.rot += p.vr
            val k = p.life / p.max
            p.a = when {
                p.kind == Kind.Spark -> abs(sin(p.life * 5f))
                p.kind == Kind.Ring -> max(0f, 1f - k)
                k > 0.6f -> max(0f, 1f - (k - 0.6f) / 0.4f)
                else -> 1f
            }
        }
        particles.removeAll { it.life >= it.max }
        return particles.isNotEmpty() || spawns.isNotEmpty()
    }

    /** The golden glow at the start of the gold rain: up to full at 0.7 s, gone at 1.4 s. */
    fun flash(): Float = if (kind != RareWin.GoldRain || elapsedMillis > 1400f) 0f else 1f - abs(elapsedMillis - 700f) / 700f
}

/** A rare win effect, once. Draws nothing with reduced motion (the caller does not roll one then), never takes touches. */
@Composable
fun RareEffect(kind: RareWin, modifier: Modifier = Modifier) {
    val density = LocalDensity.current.density
    var size by remember { mutableStateOf(IntSize.Zero) }
    var frame by remember { mutableIntStateOf(0) }
    var field by remember { mutableStateOf<Field?>(null) }
    LaunchedEffect(size) {
        if (size.width == 0) return@LaunchedEffect
        val f = Field(size.width / density, size.height / density, kind)
        field = f
        var last = withFrameNanos { it }
        var acc = 0f
        while (true) {
            val now = withFrameNanos { it }
            acc += min(0.05f, (now - last) / 1e9f)
            last = now
            var alive = true
            while (acc >= 1f / 60f && alive) { alive = f.step(); acc -= 1f / 60f }
            frame++
            if (!alive) break
        }
    }
    Box(modifier.fillMaxSize().onSizeChanged { size = it }.testTag("rareEffect"), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            frame // redraw every frame
            val f = field ?: return@Canvas
            val flash = f.flash()
            if (flash > 0f) {
                val reach = sqrt((size.width / 2f) * (size.width / 2f) + (size.height * 0.7f) * (size.height * 0.7f)) * 0.6f
                drawRect(
                    Brush.radialGradient(listOf(Color(0xFFFFD84D).copy(alpha = 0.67f * flash), Color.Transparent), Offset(size.width / 2f, size.height * 0.7f), reach),
                )
            }
            withTransform({ scale(density, density, Offset.Zero) }) {
                for (p in f.particles) if (p.life >= 0f && p.a > 0f) drawParticle(p)
            }
        }
        if (kind == RareWin.MascotParty) {
            // The mascot pops in with a bounce, stays, and fades out at the end.
            val t = (field?.elapsedMillis ?: 0f) / kind.durationMillis
            frame
            val pop = (t / 0.18f).coerceIn(0f, 1f)
            val scale = if (pop < 1f) 1.25f * pop else 1f + 0.25f * (1f - ((t - 0.18f) / 0.15f).coerceIn(0f, 1f))
            val fade = if (t > 0.8f) ((1f - t) / 0.2f).coerceIn(0f, 1f) else 1f
            BrainMascot(
                face = MascotFace.Joy,
                accessory = MascotAccessory.PartyHat,
                interactive = false,
                modifier = Modifier.size(180.dp).alpha(fade).graphicsLayer { scaleX = scale; scaleY = scale },
            )
        }
    }
}

private fun DrawScope.drawParticle(p: Particle) {
    val c = p.color.copy(alpha = p.a)
    withTransform({ translate(p.x, p.y); rotate(p.rot * 180f / PI.toFloat(), Offset.Zero) }) {
        when (p.kind) {
            Kind.Ribbon -> drawRect(c, Offset(-p.size / 2f, -1.5f), Size(p.size, 3f))
            Kind.Coin -> {
                val cw = abs(cos(p.rot * 2f)) * p.size + 1.5f
                drawOval(c, Offset(-cw / 2f, -p.size / 2f), Size(cw, p.size))
                drawOval(Color(0xFFB9820F).copy(alpha = p.a), Offset(-cw / 2f, -p.size / 2f), Size(cw, p.size), style = StrokeStyle(1.2f))
            }
            Kind.Dot -> {
                val rad = p.size * (1f - p.life / p.max * 0.5f)
                drawCircle(c.copy(alpha = p.a * 0.22f), rad * 2.4f, Offset.Zero)
                drawCircle(c, rad, Offset.Zero)
            }
            Kind.Spark -> drawPath(starPath(4, p.size, p.size * 0.22f), c)
            Kind.Star -> drawPath(starPath(5, p.size, p.size * 0.45f), c)
            Kind.Ring -> drawCircle(c, p.size + p.life * 260f, Offset.Zero, style = StrokeStyle(4f))
        }
    }
}

private fun starPath(points: Int, outer: Float, inner: Float): Path {
    val path = Path()
    for (k in 0 until points * 2) {
        val rr = if (k % 2 == 1) inner else outer
        val a = k.toFloat() / (points * 2) * 2f * PI.toFloat() - PI.toFloat() / 2f
        val x = cos(a) * rr; val y = sin(a) * rr
        if (k == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
