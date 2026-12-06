package com.mehmtcan.brainscroll.ui.howto

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.a11y_fillratio_slider
import brainscroll.shared.generated.resources.howto_card_fillratio_1
import brainscroll.shared.generated.resources.howto_card_fillratio_2
import brainscroll.shared.generated.resources.howto_card_fillratio_3
import brainscroll.shared.generated.resources.howto_fillratio_start
import brainscroll.shared.generated.resources.howto_fillratio_tech
import brainscroll.shared.generated.resources.howto_title_solve
import brainscroll.shared.generated.resources.howto_title_spoiler
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.GameLevels
import com.mehmtcan.brainscroll.ui.fillratio.FillSlider
import com.mehmtcan.brainscroll.ui.fillratio.drawFillPicture
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.world
import org.jetbrains.compose.resources.stringResource

/**
 * The card of fill ratio, drawn with the game's own pictures and slider. The steps: a picture that is part full, the slider set to a
 * guess, the real percent against the guess and the points, the marks to compare with (the tip), and half or not (the first step).
 */
internal val FillRatioHowTo = HowToCardContent(
    listOf(
        HowToStep(Res.string.howto_card_fillratio_1, { t -> FillRatioDemo(step = 0, t = t) }),
        HowToStep(Res.string.howto_card_fillratio_2, { t -> FillRatioDemo(step = 1, t = t) }),
        HowToStep(Res.string.howto_card_fillratio_3, { t -> FillRatioDemo(step = 2, t = t) }),
        HowToStep(Res.string.howto_fillratio_tech, { t -> FillRatioDemo(step = 3, t = t) }, title = Res.string.howto_title_solve),
        HowToStep(Res.string.howto_fillratio_start, { t -> FillRatioDemo(step = 4, t = t) }, title = Res.string.howto_title_spoiler, spoiler = true),
    ),
)

private const val DemoPercent = 62

@Composable
internal fun FillRatioDemo(step: Int, t: Float) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val world = GameKind.FillRatio.world
    val empty = colors.textSecondary.copy(alpha = 0.22f)
    val fade = demoFade(t)
    Box(Modifier.fillMaxSize().alpha(fade), contentAlignment = Alignment.Center) {
        when (step) {
            // A picture that is part full.
            0 -> Canvas(Modifier.fillMaxSize().padding(8.dp)) {
                drawFillPicture(GameLevels.FillKind.Glass, DemoPercent, emptySet(), world, empty, colors.textSecondary)
            }
            // The slider is set to a guess.
            1 -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly, horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.weight(1f).fillMaxWidth().padding(4.dp)) {
                    Canvas(Modifier.fillMaxSize()) { drawFillPicture(GameLevels.FillKind.Bar, DemoPercent, emptySet(), world, empty, colors.textSecondary) }
                }
                val guess = (demoSegment(t, 0.1f, 0.6f) * 60f).toInt()
                BasicText("$guess%", style = type.title.copy(color = world))
                FillSlider(guess, null, world, answering = false, description = stringResource(Res.string.a11y_fillratio_slider, guess), onSet = {})
            }
            // The real percent against the guess, and the points.
            2 -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly, horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    BasicText("60% → $DemoPercent%", style = type.title.copy(color = colors.textPrimary))
                    BasicText("+83", style = type.title.copy(color = colors.correctFill))
                }
                Box(Modifier.weight(1f).fillMaxWidth().padding(4.dp)) {
                    Canvas(Modifier.fillMaxSize()) { drawFillPicture(GameLevels.FillKind.Pie, DemoPercent, emptySet(), world, empty, colors.textSecondary) }
                }
                FillSlider(60, DemoPercent, world, answering = false, description = "", onSet = {})
            }
            // The tip: the marks to compare with.
            3 -> Canvas(Modifier.fillMaxSize().padding(8.dp)) {
                drawFillPicture(GameLevels.FillKind.Pie, DemoPercent, emptySet(), world, empty, colors.textSecondary)
                drawMarks(colors.textPrimary, demoSegment(t, 0.1f, 0.5f))
            }
            // The first step: more or less than half?
            else -> Canvas(Modifier.fillMaxSize().padding(8.dp)) {
                drawFillPicture(GameLevels.FillKind.Glass, DemoPercent, emptySet(), world, empty, colors.textSecondary)
                val height = size.height * 0.96f
                val width = minOf(size.width * 0.9f, height * 0.5f)
                val left = (size.width - width) / 2f
                val y = (size.height - height) / 2f + height / 2f
                val dash = PathEffect.dashPathEffect(floatArrayOf(width * 0.08f, width * 0.06f))
                drawLine(colors.textPrimary, Offset(left - width * 0.25f, y), Offset(left - width * 0.25f + (width * 1.5f) * demoSegment(t, 0.1f, 0.5f), y), strokeWidth = width * 0.025f, pathEffect = dash)
            }
        }
    }
}

/** The lines of a quarter, a half and three quarters through the middle of a pie, drawn as far as [progress] (0 to 1). */
private fun DrawScope.drawMarks(color: Color, progress: Float) {
    val side = minOf(size.width, size.height) * 0.96f
    val c = Offset(size.width / 2f, size.height / 2f)
    val r = side / 2f * progress
    val dash = PathEffect.dashPathEffect(floatArrayOf(side * 0.03f, side * 0.025f))
    // Up (0), right (25), down (50) and left (75), clockwise from the top.
    for (d in listOf(Offset(0f, -1f), Offset(1f, 0f), Offset(0f, 1f), Offset(-1f, 0f))) {
        drawLine(color, c, Offset(c.x + d.x * r, c.y + d.y * r), strokeWidth = side * 0.012f, pathEffect = dash)
    }
}
