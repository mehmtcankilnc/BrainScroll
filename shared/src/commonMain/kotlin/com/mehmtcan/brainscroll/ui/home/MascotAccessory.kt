package com.mehmtcan.brainscroll.ui.home

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser

/**
 * What the mascot can wear. Each one is a badge of the profile (see `Badge`): the badge is the thing the player earned, this is only
 * the picture. They are drawn in the same 120 x 120 space as the head, on top of it.
 */
enum class MascotAccessory { Bandana, Headphones, TopHat, PartyHat, Santa, Shades, Glasses, Crown, Cap, Chef, Bolt, Pencil, Sun }

private val pathCache = HashMap<String, Path>()

/** An SVG path string as a [Path] (cached: the strings are fixed). */
private fun svg(d: String): Path = pathCache.getOrPut(d) { PathParser().parsePathString(d).toPath() }

private fun c(hex: Long) = Color(0xFF000000 or hex)

/** Draws [accessory] over the head; [u] is the size of one unit of the 120 x 120 space in pixels. */
internal fun DrawScope.drawAccessory(accessory: MascotAccessory, u: Float) {
    scale(u, u, pivot = Offset.Zero) {
        fun fill(d: String, color: Color) = drawPath(svg(d), color)
        fun line(d: String, color: Color, width: Float, join: StrokeJoin = StrokeJoin.Round) =
            drawPath(svg(d), color, style = Stroke(width = width, cap = StrokeCap.Round, join = join))
        fun dot(x: Float, y: Float, r: Float, color: Color) = drawCircle(color, r, Offset(x, y))
        fun box(x: Float, y: Float, w: Float, h: Float, r: Float, color: Color) =
            drawRoundRect(color, Offset(x, y), Size(w, h), CornerRadius(r, r))
        val ink = c(0x111111)
        when (accessory) {
            MascotAccessory.Bandana -> {
                fill("M22 44 Q60 30 98 44 L97 53 Q60 40 23 53Z", c(0xE5483A))
                for ((x, y) in listOf(34f to 45f, 48f to 42f, 62f to 41.5f, 76f to 43f, 88f to 46f)) dot(x, y, 1.8f, Color.White)
                fill("M94 46 L108 40 L106 52Z", c(0xE5483A))
                fill("M94 48 L106 58 L99 60Z", c(0xC93A2E))
            }
            MascotAccessory.Headphones -> {
                line("M20 64 Q18 14 60 14 Q102 14 100 64", c(0xB8BCC8), 5.5f)
                box(11f, 52f, 15f, 26f, 7f, c(0x4DB5FF))
                box(94f, 52f, 15f, 26f, 7f, c(0x4DB5FF))
                box(14f, 56f, 5f, 18f, 2.5f, Color.White.copy(alpha = 0.33f))
                box(101f, 56f, 5f, 18f, 2.5f, Color.White.copy(alpha = 0.33f))
            }
            MascotAccessory.TopHat -> {
                box(32f, 24f, 56f, 7f, 3.5f, c(0x6B6F7A))
                box(41f, -2f, 38f, 28f, 3f, c(0x585C68))
                drawRect(c(0xE5483A), Offset(41f, 17f), Size(38f, 6f))
            }
            MascotAccessory.PartyHat -> rotate(-10f, pivot = Offset(60f, 28f)) {
                fill("M60 -8 L42 30 L78 30Z", c(0xB97CFF))
                line("M52 12 L68 12 M47 22 L73 22", Color.White.copy(alpha = 0.8f), 3f)
                dot(60f, -8f, 5f, c(0xFFD84D))
                box(40f, 28f, 40f, 5f, 2.5f, c(0x8F55DD))
            }
            MascotAccessory.Santa -> {
                fill("M36 32 Q36 6 62 4 Q86 6 84 32Z", c(0xE5483A))
                box(31f, 26f, 58f, 12f, 6f, Color.White)
                dot(66f, 3f, 7f, Color.White)
            }
            MascotAccessory.Shades -> {
                line("M34 55 H86", ink, 3f)
                box(34f, 54f, 24f, 15f, 6f, ink)
                box(62f, 54f, 24f, 15f, 6f, ink)
                line("M38 58 l6 -2 M66 58 l6 -2", Color.White.copy(alpha = 0.4f), 2f)
                line("M32 57 L22 52 M88 57 L98 52", ink, 3f)
            }
            MascotAccessory.Glasses -> {
                val frame = c(0x222222)
                for (x in listOf(48f, 72f)) {
                    dot(x, 62f, 11.5f, Color.White.copy(alpha = 0.13f))
                    drawCircle(frame, 11.5f, Offset(x, 62f), style = Stroke(width = 3f))
                }
                line("M59.5 61 Q60 58 60.5 61", frame, 3f)
                line("M36.5 60 L28 56 M83.5 60 L92 56", frame, 3f)
            }
            MascotAccessory.Crown -> {
                fill("M42 28 L40 6 L52 17 L60 2 L68 17 L80 6 L78 28Z", c(0xFFC83D))
                line("M42 28 L40 6 L52 17 L60 2 L68 17 L80 6 L78 28Z", c(0xC98F10), 2f)
                dot(60f, 14f, 2.6f, c(0xE5483A))
                dot(46f, 22f, 2f, c(0x4DB5FF))
                dot(74f, 22f, 2f, c(0x4DB5FF))
            }
            MascotAccessory.Cap -> {
                fill("M38 34 Q38 8 60 8 Q82 8 82 34Z", c(0x3B82F6))
                fill("M58 32 Q90 28 102 38 Q82 42 58 36Z", c(0x2563C4))
                dot(60f, 8f, 3f, c(0x2563C4))
            }
            MascotAccessory.Bolt -> {
                fill("M68 -6 L46 22 L58 22 L50 42 L76 12 L63 12Z", c(0xFFD84D))
                line("M68 -6 L46 22 L58 22 L50 42 L76 12 L63 12Z", c(0xE8A92B), 2f)
            }
            MascotAccessory.Pencil -> rotate(32f, pivot = Offset(92f, 26f)) {
                // A pencil stuck behind the ear: eraser, metal band, yellow body, wood and lead.
                box(87.5f, 2f, 9f, 7f, 3f, c(0xFF7AA8))
                drawRect(c(0xB8BCC8), Offset(87.5f, 8f), Size(9f, 4f))
                drawRect(c(0xFFD84D), Offset(87.5f, 12f), Size(9f, 28f))
                drawRect(c(0xE8A92B), Offset(92f, 12f), Size(1.6f, 28f))
                fill("M87.5 40 L96.5 40 L92 49Z", c(0xF3D9A8))
                fill("M90.2 45.4 L93.8 45.4 L92 49Z", ink)
            }
            MascotAccessory.Sun -> {
                // Rays over the head with a round sun in the middle.
                for (k in 0 until 9) {
                    val a = (180f + k * 22.5f) * kotlin.math.PI.toFloat() / 180f
                    val dx = kotlin.math.cos(a); val dy = kotlin.math.sin(a)
                    line("M${60f + dx * 17f} ${16f + dy * 17f} L${60f + dx * 25f} ${16f + dy * 25f}", c(0xFFC83D), 3.4f)
                }
                dot(60f, 16f, 12f, c(0xFFD84D))
                drawCircle(c(0xE8A92B), 12f, Offset(60f, 16f), style = Stroke(width = 1.6f))
            }
            MascotAccessory.Chef -> {
                dot(46f, 12f, 11f, Color.White)
                dot(60f, 5f, 12f, Color.White)
                dot(74f, 12f, 11f, Color.White)
                box(40f, 14f, 40f, 20f, 3f, Color.White)
                drawRoundRect(c(0xDDDDDD), Offset(40f, 14f), Size(40f, 20f), CornerRadius(3f, 3f), style = Stroke(width = 1f))
            }
        }
    }
}
