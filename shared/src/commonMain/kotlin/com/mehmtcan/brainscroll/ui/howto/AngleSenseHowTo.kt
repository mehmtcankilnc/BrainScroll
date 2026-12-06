package com.mehmtcan.brainscroll.ui.howto

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.howto_anglesense_start
import brainscroll.shared.generated.resources.howto_anglesense_tech
import brainscroll.shared.generated.resources.howto_card_anglesense_1
import brainscroll.shared.generated.resources.howto_card_anglesense_2
import brainscroll.shared.generated.resources.howto_card_anglesense_3
import brainscroll.shared.generated.resources.howto_title_solve
import brainscroll.shared.generated.resources.howto_title_spoiler
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.ui.anglesense.drawAngle
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.world
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * The card of angle sense, drawn with the game's own angle drawing: the target angle on the left and the player's empty corner on the right
 * (the game has them one above the other; side by side they fit the picture). The steps: copy the opening, turn the arm with a finger, the
 * points (how far off), compare with a right angle, and the first guess.
 */
internal val AngleSenseHowTo = HowToCardContent(
    listOf(
        HowToStep(Res.string.howto_card_anglesense_1, { t -> AngleSenseDemo(step = 0, t = t) }),
        HowToStep(Res.string.howto_card_anglesense_2, { t -> AngleSenseDemo(step = 1, t = t) }),
        HowToStep(Res.string.howto_card_anglesense_3, { t -> AngleSenseDemo(step = 2, t = t) }),
        HowToStep(Res.string.howto_anglesense_tech, { t -> AngleSenseDemo(step = 3, t = t) }, title = Res.string.howto_title_solve),
        HowToStep(Res.string.howto_anglesense_start, { t -> AngleSenseDemo(step = 4, t = t) }, title = Res.string.howto_title_spoiler, spoiler = true),
    ),
)

private const val TARGET_DEGREES = 58
private const val TARGET_TURN = -10f
private const val ANSWER_TURN = 170f

@Composable
internal fun AngleSenseDemo(step: Int, t: Float) {
    val colors = BrainScrollTheme.colors
    val world = GameKind.AngleSense.world
    val fade = demoFade(t)
    val hand = rememberHandPainter()
    Canvas(Modifier.fillMaxSize().alpha(fade)) {
        val radius = min(size.width * 0.24f, size.height * 0.42f)
        val left = Offset(size.width * 0.27f, size.height * 0.68f)
        val right = Offset(size.width * 0.73f, size.height * 0.68f)
        val fill = world.copy(alpha = 0.28f)
        when (step) {
            // The target, and the empty corner of the player.
            0 -> {
                drawAngle(left, radius, TARGET_TURN, TARGET_DEGREES.toFloat(), true, colors.textPrimary, colors.textSecondary, fill)
                drawAngle(right, radius, ANSWER_TURN, 0f, false, world, colors.textSecondary, fill)
            }
            // The arm is turned with a finger until the opening is the same.
            1 -> {
                val sweep = demoEase(demoSegment(t, 0.18f, 0.7f))
                val degrees = TARGET_DEGREES * sweep
                drawAngle(left, radius, TARGET_TURN, TARGET_DEGREES.toFloat(), true, colors.textPrimary, colors.textSecondary, fill)
                drawAngle(right, radius, ANSWER_TURN, degrees, false, world, colors.textSecondary, fill, handle = true)
                val tip = Offset(
                    right.x + radius * cos(((ANSWER_TURN + degrees) * kotlin.math.PI / 180.0)).toFloat(),
                    right.y + radius * sin(((ANSWER_TURN + degrees) * kotlin.math.PI / 180.0)).toFloat(),
                )
                drawHandCursor(hand, tip, radius * 0.5f, if (t in 0.1f..0.2f) demoSegment(t, 0.1f, 0.2f) else 0f, alpha = fade)
            }
            // A guess a few degrees off: the green dashed line is where the arm should have been.
            2 -> {
                drawAngle(left, radius, TARGET_TURN, TARGET_DEGREES.toFloat(), true, colors.textPrimary, colors.textSecondary, fill)
                drawAngle(right, radius, ANSWER_TURN, (TARGET_DEGREES + 7).toFloat(), false, world, colors.textSecondary, fill, mark = colors.correctFill to TARGET_DEGREES, handle = true)
            }
            // Compare with a right angle: the dashed line is 90 degrees, and the angle is clearly less than that.
            3 -> {
                val center = Offset(size.width * 0.5f, size.height * 0.7f)
                drawAngle(center, min(size.width * 0.3f, size.height * 0.55f), TARGET_TURN, 90f, true, Color.Transparent, colors.textSecondary, Color.Transparent, mark = colors.textSecondary to 90)
                drawAngle(center, min(size.width * 0.3f, size.height * 0.55f), TARGET_TURN, 38f, true, colors.textPrimary, colors.textSecondary, fill)
            }
            // The first guess: half of a right angle, then adjust.
            else -> {
                val center = Offset(size.width * 0.5f, size.height * 0.7f)
                val r = min(size.width * 0.3f, size.height * 0.55f)
                drawAngle(center, r, TARGET_TURN, 45f, true, Color.Transparent, colors.textSecondary, Color.Transparent, mark = colors.correctFill to 45)
                drawAngle(center, r, TARGET_TURN, 52f, true, colors.textPrimary, colors.textSecondary, fill)
            }
        }
    }
}
