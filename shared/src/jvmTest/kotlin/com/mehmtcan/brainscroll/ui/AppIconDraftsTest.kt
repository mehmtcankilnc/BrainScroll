package com.mehmtcan.brainscroll.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale as scaleDraw
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.mehmtcan.brainscroll.ui.home.BrainMascot
import com.mehmtcan.brainscroll.ui.home.MascotFace
import com.mehmtcan.brainscroll.ui.home.faceForDifficulty
import com.mehmtcan.brainscroll.ui.motion.LocalReduceMotion
import java.io.File
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image

/**
 * Drafts of the streak app icons (docs/decisions.md, "BrainScroll 1.1" F): the mascot with another face and a few small extras, 1024 x 1024 on the
 * dark icon background, written to `shared/build/app-icon-drafts/`. Nothing here is wired into the app: a draft becomes an icon only
 * once the owner has approved it. Run one draft at a time with `--tests "*AppIconDraftsTest.excited*"`.
 */
@OptIn(ExperimentalTestApi::class)
class AppIconDraftsTest {
    private val background = Color(0xFF121212)
    private val gold = Color(0xFFFFC046)
    private val white = Color(0xFFFFFFFF)

    /** Draws one icon: the mascot at [scale] of the square (moved [down] of it) and [extras] over it, in 1024-pixel units. */
    private fun draft(name: String, face: MascotFace, scale: Float = 1.1f, down: Float = 0f, tint: Float = 0f, outline: Color? = null, extras: DrawScope.() -> Unit = {}) =
        runDesktopComposeUiTest(1100, 1100) {
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(4f, 1f), LocalReduceMotion provides true) {
                    Box(Modifier.requiredSize(256.dp).testTag("icon").background(background), contentAlignment = Alignment.Center) {
                        Box(Modifier.offset(y = (down * 256f).dp).size(256.dp).scale(scale)) {
                            BrainMascot(face = face, tint = tint, interactive = false, outline = outline, modifier = Modifier.size(256.dp))
                        }
                        Canvas(Modifier.size(256.dp)) { scaleTo1024(extras) }
                    }
                }
            }
            waitForIdle()
            val image = onNodeWithTag("icon").captureToImage()
            val dir = File("build/app-icon-drafts").also { it.mkdirs() }
            File(dir, "$name.png").writeBytes(Image.makeFromBitmap(image.asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)!!.bytes)
        }

    private fun DrawScope.scaleTo1024(block: DrawScope.() -> Unit) {
        // The extras are written for a 1024 x 1024 square whatever the size of the canvas.
        scaleDraw(size.minDimension / 1024f, pivot = Offset.Zero) { block() }
    }

    /** A four-pointed sparkle with its middle at [c] and its points [r] away. */
    private fun DrawScope.sparkle(c: Offset, r: Float, color: Color = gold) {
        val k = r * 0.16f
        val p = Path().apply {
            moveTo(c.x, c.y - r)
            cubicTo(c.x + k, c.y - k, c.x + k, c.y - k, c.x + r, c.y)
            cubicTo(c.x + k, c.y + k, c.x + k, c.y + k, c.x, c.y + r)
            cubicTo(c.x - k, c.y + k, c.x - k, c.y + k, c.x - r, c.y)
            cubicTo(c.x - k, c.y - k, c.x - k, c.y - k, c.x, c.y - r)
            close()
        }
        drawPath(p, color)
    }

    /** Short rays around a point, the way a comic shows energy: from [inner] to [outer] away from [c], at the given angles (degrees, 0 = right, 90 = down). */
    private fun DrawScope.rays(c: Offset, inner: Float, outer: Float, degrees: List<Float>, width: Float = 22f, color: Color = gold) {
        for (d in degrees) {
            val a = Math.toRadians(d.toDouble())
            drawLine(color, Offset(c.x + inner * cos(a).toFloat(), c.y + inner * sin(a).toFloat()), Offset(c.x + outer * cos(a).toFloat(), c.y + outer * sin(a).toFloat()), strokeWidth = width, cap = StrokeCap.Round)
        }
    }

    /** The yellow rays, as they were in draft C: kept exactly. */
    private fun DrawScope.excitedRays() {
        rays(Offset(512f, 560f), 400f, 480f, listOf(-90f, -63f, -117f), width = 28f)
        rays(Offset(512f, 560f), 430f, 490f, listOf(-40f, -140f), width = 28f)
    }

    /** Draft C after the owner's notes: bigger eyes, a wider and more open mouth with the pink tongue of draft A, the same rays. */
    private val excitedC2Face = MascotFace(
        browInner = 44f, browOuter = 46f, browLift = -8f, pupil = 4.3f, eyeSize = 1.2f, cheek = 1.5f, cheekDrop = 5f,
        mouthEnd = 77f, mouthControl = 82f, mouthHalf = 12f, mouthOpen = 13f, tongue = 1f,
    )

    @Test
    fun excitedC2() {
        draft("excited_C2_bigger_eyes_wide_mouth_tongue_rays", excitedC2Face, scale = 1.0f, down = 0.1f) { excitedRays() }
        checkNothingIsCut("excited_C2_bigger_eyes_wide_mouth_tongue_rays")
    }

    // ---- Motivated (14 days and more) ----

    private val red = Color(0xFFFF6B5B)
    private val redDark = Color(0xFFC63C2E)
    private val flame = Color(0xFFFF9F43)

    /** A point of the mascot's 120 x 120 drawing on the 1024 square, with the mascot [scale]d and moved [down] of the square. */
    private fun mp(x: Float, y: Float, scale: Float, down: Float) =
        Offset(512f + (x * 1024f / 120f - 512f) * scale, 512f + (y * 1024f / 120f - 512f) * scale + down * 1024f)

    /** The head of the mascot (the circles of `drawBrain`) as one shape, for clipping things to it. */
    private fun headPath(scale: Float, down: Float): Path {
        var path = Path()
        for ((x, y, r) in listOf(
            Triple(40f, 50f, 18f), Triple(34f, 70f, 16f), Triple(52f, 36f, 16f), Triple(80f, 50f, 18f), Triple(86f, 70f, 16f),
            Triple(68f, 36f, 16f), Triple(50f, 80f, 15f), Triple(70f, 80f, 15f), Triple(60f, 58f, 24f),
        )) {
            val c = mp(x, y, scale, down)
            val r2 = r * 1024f / 120f * scale
            path = Path.combine(androidx.compose.ui.graphics.PathOperation.Union, path, Path().apply { addOval(androidx.compose.ui.geometry.Rect(c, r2)) })
        }
        return path
    }

    /** The determined face: brows low on the inside, eyes a little narrowed, a confident open grin. */
    private val determined = MascotFace(
        lid = 0.1f, pupil = 4.2f, eyeSize = 1.1f, browInner = 51f, browOuter = 47f, browLift = -3f,
        cheek = 1.2f, cheekDrop = 4f, mouthEnd = 77f, mouthControl = 85f, mouthTilt = 2f, mouthHalf = 11.5f, mouthOpen = 8f,
    )

    /** A flame as in the streak icon of the app, with its tip at [tip] and [h] tall. */
    private fun DrawScope.flame(tip: Offset, h: Float, color: Color) {
        val w = h * 0.72f
        val x = tip.x - w / 2f
        val y = tip.y
        val p = Path().apply {
            moveTo(x + 0.50f * w, y)
            cubicTo(x + 0.55f * w, y + 0.22f * h, x + 0.82f * w, y + 0.32f * h, x + 0.84f * w, y + 0.62f * h)
            cubicTo(x + 0.86f * w, y + 0.85f * h, x + 0.70f * w, y + h, x + 0.50f * w, y + h)
            cubicTo(x + 0.30f * w, y + h, x + 0.14f * w, y + 0.85f * h, x + 0.16f * w, y + 0.62f * h)
            cubicTo(x + 0.17f * w, y + 0.48f * h, x + 0.26f * w, y + 0.40f * h, x + 0.32f * w, y + 0.30f * h)
            cubicTo(x + 0.36f * w, y + 0.38f * h, x + 0.40f * w, y + 0.42f * h, x + 0.42f * w, y + 0.44f * h)
            cubicTo(x + 0.40f * w, y + 0.28f * h, x + 0.44f * w, y + 0.12f * h, x + 0.50f * w, y)
            close()
        }
        drawPath(p, color)
    }

    /** A lightning bolt of height [h] with its top at [top]. */
    private fun DrawScope.bolt(top: Offset, h: Float, color: Color = gold) {
        val w = h * 0.55f
        val p = Path().apply {
            moveTo(top.x + 0.55f * w, top.y)
            lineTo(top.x - 0.35f * w, top.y + 0.56f * h)
            lineTo(top.x + 0.12f * w, top.y + 0.56f * h)
            lineTo(top.x - 0.20f * w, top.y + h)
            lineTo(top.x + 0.65f * w, top.y + 0.40f * h)
            lineTo(top.x + 0.15f * w, top.y + 0.40f * h)
            close()
        }
        drawPath(p, color)
    }

    private fun motivated(name: String, scale: Float, down: Float, extras: DrawScope.() -> Unit) {
        draft(name, determined, scale = scale, down = down) { extras() }
        checkNothingIsCut(name)
    }

    @Test
    fun motivatedA() = motivated("motivated_A_headband", 1.05f, 0.03f) {
        val s = 1.05f; val d = 0.03f
        // A red sweatband across the forehead, clipped to the head, with its two tails flying off the right side.
        clipPath(headPath(s, d)) {
            drawPath(Path().apply {
                val a = mp(14f, 38f, s, d); val b = mp(106f, 38f, s, d); val c = mp(60f, 45f, s, d)
                moveTo(a.x, a.y); quadraticTo(c.x, c.y, b.x, b.y)
            }, red, style = Stroke(width = 8.5f * 1024f / 120f * s))
        }
        val knot = mp(94f, 42f, s, d)
        drawPath(Path().apply {
            moveTo(knot.x, knot.y); quadraticTo(knot.x + 60f, knot.y - 40f, knot.x + 130f, knot.y - 20f)
        }, redDark, style = Stroke(width = 34f, cap = StrokeCap.Round))
        drawPath(Path().apply {
            moveTo(knot.x, knot.y); quadraticTo(knot.x + 70f, knot.y + 10f, knot.x + 120f, knot.y + 60f)
        }, red, style = Stroke(width = 34f, cap = StrokeCap.Round))
        drawCircle(redDark, 30f, knot)
    }

    @Test
    fun motivatedB() = motivated("motivated_B_flames", 1.0f, 0.1f) {
        flame(Offset(512f, 40f), 250f, flame)
        flame(Offset(512f, 118f), 150f, gold)
        flame(Offset(300f, 130f), 170f, flame)
        flame(Offset(724f, 130f), 170f, flame)
    }

    @Test
    fun motivatedC() = motivated("motivated_C_lightning", 1.0f, 0.1f) {
        bolt(Offset(305f, 115f), 170f)
        bolt(Offset(205f, 215f), 110f)
        bolt(Offset(725f, 115f), 170f)
        bolt(Offset(825f, 215f), 110f)
    }

    // ---- Strong (30 days and more) ----

    /** The steady, cool face: flat low brows, a closed smirk. */
    private val cool = MascotFace(
        pupil = 4f, browInner = 50f, browOuter = 49f, browLift = -2f, cheek = 1.0f, cheekDrop = 4f,
        mouthEnd = 78f, mouthControl = 86f, mouthTilt = 3f, mouthHalf = 10.5f,
    )

    /** Dark sunglasses over the eyes of the mascot: two rounded lenses, a bridge, arms to the sides of the head and a glint on each lens. */
    private fun DrawScope.sunglasses(s: Float, d: Float) {
        val u = 1024f / 120f * s
        val ink = Color(0xFF0B0B0B)
        for (cx in listOf(48f, 72f)) {
            val tl = mp(cx - 11.5f, 53.5f, s, d)
            drawRoundRect(ink, tl, androidx.compose.ui.geometry.Size(23f * u, 18f * u), androidx.compose.ui.geometry.CornerRadius(7f * u))
        }
        drawLine(ink, mp(58f, 58f, s, d), mp(62f, 58f, s, d), strokeWidth = 3.2f * u, cap = StrokeCap.Round)
        drawLine(ink, mp(36.5f, 58f, s, d), mp(26f, 55.5f, s, d), strokeWidth = 3f * u, cap = StrokeCap.Round)
        drawLine(ink, mp(83.5f, 58f, s, d), mp(94f, 55.5f, s, d), strokeWidth = 3f * u, cap = StrokeCap.Round)
        for (cx in listOf(48f, 72f)) {
            drawLine(Color.White.copy(alpha = 0.55f), mp(cx - 7f, 66f, s, d), mp(cx - 2.5f, 57.5f, s, d), strokeWidth = 2.2f * u, cap = StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.55f), mp(cx - 1f, 67f, s, d), mp(cx + 1.5f, 62.5f, s, d), strokeWidth = 2.2f * u, cap = StrokeCap.Round)
        }
    }

    private fun strong(name: String, scale: Float, down: Float, outline: Color? = null, extras: DrawScope.() -> Unit) {
        draft(name, cool, scale = scale, down = down, outline = outline) { extras() }
        checkNothingIsCut(name)
    }

    @Test
    fun strongA() = strong("strong_A_sunglasses", 1.1f, 0.0f) { sunglasses(1.1f, 0.0f) }

    @Test
    fun strongB() = strong("strong_B_sunglasses_sparkles", 1.0f, 0.06f) {
        sunglasses(1.0f, 0.06f)
        sparkle(Offset(235f, 215f), 72f)
        sparkle(Offset(800f, 195f), 56f)
        sparkle(Offset(845f, 340f), 32f)
    }

    @Test
    fun strongC() = strong("strong_C_golden_rim_steady", 1.0f, 0.06f, outline = gold) {
        sparkle(Offset(235f, 215f), 72f)
        sparkle(Offset(800f, 195f), 56f)
        sparkle(Offset(845f, 340f), 32f)
    }

    // ---- At risk (a streak, but today's puzzle is not finished and it is evening) ----

    private val warn = Color(0xFFFF9F43)

    /** The worried face of the mascot, with slightly bigger eyes so the worry reads at small sizes. */
    private val worried = MascotFace.Worried.copy(eyeSize = 1.1f, pupil = 3.6f)

    /** A bold exclamation mark with its top at [top]: a rounded bar and a dot, [h] tall. */
    private fun DrawScope.exclamation(top: Offset, h: Float, color: Color = warn) {
        val w = h * 0.2f
        drawLine(color, top, Offset(top.x, top.y + h * 0.62f), strokeWidth = w, cap = StrokeCap.Round)
        drawCircle(color, w * 0.62f, Offset(top.x, top.y + h * 0.92f))
    }

    /** An alarm clock: a ring, two bells, two hands pointing nearly to the top (time is running out). Middle at [c], [r] big. */
    private fun DrawScope.alarmClock(c: Offset, r: Float, color: Color = warn) {
        for (a in listOf(-135.0, -45.0)) {
            val rad = Math.toRadians(a)
            drawCircle(color, r * 0.3f, Offset(c.x + (r * 1.02f * cos(rad)).toFloat(), c.y + (r * 1.02f * sin(rad)).toFloat()))
        }
        drawCircle(Color(0xFF121212), r, c)
        drawCircle(color, r, c, style = Stroke(width = r * 0.24f))
        drawLine(color, c, Offset(c.x, c.y - r * 0.62f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
        drawLine(color, c, Offset(c.x + r * 0.36f, c.y + r * 0.1f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
        drawCircle(color, r * 0.1f, c)
    }

    private fun atRisk(name: String, scale: Float, down: Float, extras: DrawScope.() -> Unit) {
        draft(name, worried, scale = scale, down = down) { extras() }
        checkNothingIsCut(name)
    }

    @Test
    fun atRiskA() = atRisk("atrisk_A_worried_plain", 1.1f, 0.0f) { }

    @Test
    fun atRiskB() = atRisk("atrisk_B_worried_exclamation", 1.0f, 0.06f) {
        exclamation(Offset(215f, 170f), 150f)
        exclamation(Offset(300f, 140f), 95f)
    }

    @Test
    fun atRiskC() = atRisk("atrisk_C_worried_clock", 1.0f, 0.06f) {
        alarmClock(Offset(250f, 250f), 78f)
    }

    // ---- Broken (the streak was lost): playful, not harsh ----

    private val bodyGreen = Color(0xFF7ED957)

    /** Sulking: brows low on the inside, a small frown, flushed cheeks. */
    private val sulking = MascotFace(
        lid = 0.15f, pupil = 3.8f, browInner = 52f, browOuter = 46f, browLift = -1f, cheek = 1.7f, cheekDrop = 4f,
        mouthEnd = 81f, mouthControl = 75f, mouthHalf = 6.5f,
    )

    /** The pop-up anger mark of comics: four rounded corner strokes around a point, each turned toward it. [r] is the size of the whole mark. */
    private fun DrawScope.angerMark(c: Offset, r: Float, color: Color = red) {
        val gap = r * 0.22f
        val len = r * 0.55f
        for ((sx, sy) in listOf(-1f to -1f, 1f to -1f, -1f to 1f, 1f to 1f)) {
            val corner = Offset(c.x + sx * gap, c.y + sy * gap)
            drawPath(
                Path().apply {
                    moveTo(corner.x, corner.y + sy * len)
                    quadraticTo(corner.x, corner.y, corner.x + sx * len, corner.y)
                },
                color, style = Stroke(width = r * 0.3f, cap = StrokeCap.Round),
            )
        }
    }

    /** A wink: the right eye of the mascot covered with the color of the body and a small happy arc drawn over it. */
    private fun DrawScope.wink(s: Float, d: Float) {
        val u = 1024f / 120f * s
        drawCircle(bodyGreen, 9.6f * u, mp(72f, 62f, s, d))
        val a = mp(65f, 63f, s, d); val b = mp(79f, 63f, s, d); val c = mp(72f, 55f, s, d)
        drawPath(Path().apply { moveTo(a.x, a.y); quadraticTo(c.x, c.y, b.x, b.y) }, Color(0xFF10240A), style = Stroke(width = 3.6f * u, cap = StrokeCap.Round))
    }

    private fun broken(name: String, face: MascotFace, scale: Float, down: Float, tint: Float = 0f, extras: DrawScope.() -> Unit) {
        draft(name, face, scale = scale, down = down, tint = tint) { extras() }
        checkNothingIsCut(name)
    }

    @Test
    fun brokenA() = broken("broken_A_sulking_wink_anger_mark", sulking, 1.0f, 0.06f) {
        wink(1.0f, 0.06f)
        angerMark(Offset(795f, 235f), 85f)
    }

    @Test
    fun brokenB() = broken("broken_B_red_angry_steam", faceForDifficulty(2f).copy(sweat = 0f, cheek = 0.6f), 1.0f, 0.06f, tint = 2f) {
        val white = Color.White.copy(alpha = 0.85f)
        for ((x, y, r) in listOf(Triple(260f, 260f, 32f), Triple(235f, 205f, 24f), Triple(215f, 160f, 16f), Triple(764f, 260f, 32f), Triple(789f, 205f, 24f), Triple(809f, 160f, 16f))) drawCircle(white, r, Offset(x, y))
    }

    @Test
    fun brokenC() = broken("broken_C_hurt_flame_out", MascotFace.Sad.copy(eyeSize = 1.1f), 1.0f, 0.1f) {
        flame(Offset(512f, 135f), 160f, Color(0xFF6A6A6A))
        flame(Offset(512f, 192f), 85f, Color(0xFF4A4A4A))
        // A thin wisp of smoke rising from the dead flame.
        drawPath(Path().apply { moveTo(548f, 128f); cubicTo(585f, 108f, 520f, 88f, 560f, 62f) }, Color(0xFF6A6A6A), style = Stroke(width = 12f, cap = StrokeCap.Round))
    }

    /**
     * Proves the whole picture, rays included, stays where every launcher shows it: on iOS the 1024 square with its rounded corners
     * (and a margin to the edge), on Android the adaptive icon, of which only the middle circle (72 of 108 dp, the largest mask) shows. For
     * Android the picture is made smaller (ANDROID_SCALE) the way the foreground of the adaptive icon will be. Also writes a preview
     * of both with the part that is cut away darkened.
     */
    private fun checkNothingIsCut(name: String) {
        val dir = File("build/app-icon-drafts")
        val src = javax.imageio.ImageIO.read(File(dir, "$name.png"))
        val n = src.width
        val bg = background.toArgb() and 0xFFFFFF
        fun isArt(x: Int, y: Int, img: java.awt.image.BufferedImage): Boolean {
            val c = img.getRGB(x, y)
            val d = (((c shr 16) and 255) - ((bg shr 16) and 255)).let { kotlin.math.abs(it) } +
                kotlin.math.abs(((c shr 8) and 255) - ((bg shr 8) and 255)) + kotlin.math.abs((c and 255) - (bg and 255))
            return d > 24
        }
        // iOS: the art must lie inside the rounded square (radius 22.4% of the side) and keep a margin to the edge.
        val margin = 40
        val radius = 0.224 * n
        var iosOutside = 0
        var minGap = Int.MAX_VALUE
        for (y in 0 until n) for (x in 0 until n) if (isArt(x, y, src)) {
            minGap = minOf(minGap, minOf(x, y, n - 1 - x, n - 1 - y))
            val cx = x.coerceIn(radius.toInt(), n - 1 - radius.toInt()).toDouble()
            val cy = y.coerceIn(radius.toInt(), n - 1 - radius.toInt()).toDouble()
            if (kotlin.math.hypot(x - cx, y - cy) > radius - margin / 2 && (x < radius || x > n - radius) && (y < radius || y > n - radius)) iosOutside++
        }
        // Android: the same art, smaller, inside the circle of 72/108 of the square.
        val android = java.awt.image.BufferedImage(n, n, java.awt.image.BufferedImage.TYPE_INT_ARGB)
        android.createGraphics().apply {
            color = java.awt.Color(bg or (0xFF shl 24)); fillRect(0, 0, n, n)
            setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC)
            val side = (n * ANDROID_SCALE).toInt()
            drawImage(src, (n - side) / 2, (n - side) / 2, side, side, null)
            dispose()
        }
        val circle = n * 72.0 / 108.0 / 2
        var androidOutside = 0
        var farthest = 0.0
        for (y in 0 until n) for (x in 0 until n) if (isArt(x, y, android)) {
            val d = kotlin.math.hypot(x - n / 2.0, y - n / 2.0)
            farthest = maxOf(farthest, d)
            if (d > circle) androidOutside++
        }
        // The preview: the two versions side by side, what is cut away darkened.
        val preview = java.awt.image.BufferedImage(n * 2, n, java.awt.image.BufferedImage.TYPE_INT_ARGB)
        preview.createGraphics().apply {
            drawImage(src, 0, 0, null)
            drawImage(android, n, 0, null)
            color = java.awt.Color(0, 0, 0, 170)
            val outsideIos = java.awt.geom.Area(java.awt.Rectangle(0, 0, n, n)).apply {
                subtract(java.awt.geom.Area(java.awt.geom.RoundRectangle2D.Double(0.0, 0.0, n.toDouble(), n.toDouble(), radius * 2, radius * 2)))
            }
            fill(outsideIos)
            val outsideCircle = java.awt.geom.Area(java.awt.Rectangle(n, 0, n, n)).apply {
                subtract(java.awt.geom.Area(java.awt.geom.Ellipse2D.Double(n + n / 2.0 - circle, n / 2.0 - circle, circle * 2, circle * 2)))
            }
            fill(outsideCircle)
            dispose()
        }
        javax.imageio.ImageIO.write(preview, "png", File(dir, "${name}_mask_check.png"))
        javax.imageio.ImageIO.write(android, "png", File(dir, "${name}_android_foreground.png"))
        println("$name: nearest art to the edge ${minGap}px, iOS pixels cut $iosOutside, Android farthest ${farthest.toInt()}px of ${circle.toInt()}px, cut $androidOutside")
        kotlin.test.assertTrue(minGap >= margin, "the art comes within $minGap px of the edge (needs $margin)")
        kotlin.test.assertEquals(0, iosOutside, "art lies in the rounded corners of the iOS icon")
        kotlin.test.assertEquals(0, androidOutside, "art lies outside the visible circle of the Android adaptive icon")
    }

    private companion object {
        /** The share of the square the picture takes in the foreground of the Android adaptive icon (the rest is margin for the mask). */
        const val ANDROID_SCALE = 0.70f
    }
}
