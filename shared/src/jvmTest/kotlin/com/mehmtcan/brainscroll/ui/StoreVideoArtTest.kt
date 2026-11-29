package com.mehmtcan.brainscroll.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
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
import com.mehmtcan.brainscroll.ui.motion.LocalReduceMotion
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import java.io.File
import kotlin.test.Test
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image as SkiaImage

/**
 * Draws the mascot with arms and legs in a few poses, on a transparent background, for the store videos
 * (`shared/build/store-video/mascot_<pose>.png`, 880 x 1000 px). Run it when the look of the mascot changes.
 */
@OptIn(ExperimentalTestApi::class)
class StoreVideoArtTest {

    private val ink = Color(0xFF14110A)
    private val skin = Color(0xFF7ED957)

    /** One limb: a bent line from the shoulder (or hip) to the hand (or foot), drawn as an outline with the body color inside. */
    private fun DrawScope.limb(a: Offset, b: Offset, c: Offset, hand: Float, width: Float = 22f) {
        val path = Path().apply { moveTo(a.x, a.y); quadraticTo(b.x, b.y, c.x, c.y) }
        drawPath(path, ink, style = Stroke(width = width + 10f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(path, skin, style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(ink, hand + 5f, c)
        drawCircle(skin, hand, c)
    }

    private fun DrawScope.foot(at: Offset) {
        drawOval(ink, Offset(at.x - 34f, at.y - 15f), androidx.compose.ui.geometry.Size(68f, 32f))
        drawOval(skin, Offset(at.x - 29f, at.y - 11f), androidx.compose.ui.geometry.Size(58f, 24f))
    }

    private fun DrawScope.legs() {
        limb(Offset(170f, 270f), Offset(165f, 320f), Offset(168f, 350f), 0f, 20f)
        limb(Offset(260f, 270f), Offset(265f, 320f), Offset(262f, 350f), 0f, 20f)
        foot(Offset(158f, 358f))
        foot(Offset(272f, 358f))
    }

    @Composable
    private fun Pose(pose: String, face: MascotFace) {
        // 440 x 500 dp; the body is 300 dp wide.
        Box(Modifier.size(440.dp, 500.dp)) {
            Canvas(Modifier.size(440.dp, 500.dp)) {
                val d = size.width / 440f
                scale(d, d, pivot = Offset.Zero) {
                    if (!pose.startsWith("head")) legs()
                    when (pose) {
                        "head", "headJoy", "headSurprised", "headIdea", "headMedium" -> Unit
                        "wave" -> {
                            limb(Offset(120f, 190f), Offset(40f, 230f), Offset(50f, 270f), 17f)
                            limb(Offset(322f, 180f), Offset(410f, 140f), Offset(400f, 70f), 17f)
                        }
                        "open" -> {
                            limb(Offset(120f, 190f), Offset(40f, 200f), Offset(30f, 250f), 17f)
                            limb(Offset(322f, 190f), Offset(400f, 200f), Offset(410f, 250f), 17f)
                        }
                        "point" -> {
                            limb(Offset(120f, 190f), Offset(40f, 230f), Offset(50f, 275f), 17f)
                            limb(Offset(322f, 185f), Offset(390f, 190f), Offset(412f, 165f), 17f)
                        }
                        "idea" -> {
                            limb(Offset(120f, 190f), Offset(40f, 230f), Offset(50f, 275f), 17f)
                            limb(Offset(322f, 185f), Offset(405f, 170f), Offset(395f, 95f), 17f)
                        }
                        "flex" -> {
                            limb(Offset(120f, 185f), Offset(30f, 170f), Offset(50f, 105f), 17f)
                            limb(Offset(322f, 185f), Offset(410f, 170f), Offset(390f, 105f), 17f)
                        }
                        else -> { // cheer
                            limb(Offset(120f, 185f), Offset(30f, 140f), Offset(40f, 60f), 17f)
                            limb(Offset(322f, 185f), Offset(410f, 140f), Offset(400f, 60f), 17f)
                        }
                    }
                }
            }
            BrainMascot(face = face, modifier = Modifier.offset(70.dp, 30.dp).size(300.dp), interactive = false, outline = ink)
        }
    }

    private fun export(pose: String, face: MascotFace) = runDesktopComposeUiTest(1000, 1100) {
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(2f, 1f), LocalReduceMotion provides true) {
                BrainScrollTheme {
                    Box(Modifier.requiredSize(440.dp, 500.dp).testTag("art")) { Pose(pose, face) }
                }
            }
        }
        waitForIdle()
        val image = onNodeWithTag("art").captureToImage()
        val dir = File("build/store-video").also { it.mkdirs() }
        File(dir, "mascot_$pose.png").writeBytes(SkiaImage.makeFromBitmap(image.asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)!!.bytes)
    }

    @Test fun head() = export("head", MascotFace.Happy)
    @Test fun headJoy() = export("headJoy", MascotFace.Joy).also { }
    @Test fun headSurprised() = export("headSurprised", MascotFace.Surprised)
    @Test fun headIdea() = export("headIdea", MascotFace.Idea)
    @Test fun headMedium() = export("headMedium", com.mehmtcan.brainscroll.ui.home.faceForDifficulty(1f))
    @Test fun wave() = export("wave", MascotFace.Happy)
    @Test fun open() = export("open", MascotFace.Joy)
    @Test fun point() = export("point", MascotFace.Surprised)
    @Test fun idea() = export("idea", MascotFace.Idea)
    @Test fun flex() = export("flex", MascotFace.Happy)
    @Test fun cheer() = export("cheer", MascotFace.Joy)
}
