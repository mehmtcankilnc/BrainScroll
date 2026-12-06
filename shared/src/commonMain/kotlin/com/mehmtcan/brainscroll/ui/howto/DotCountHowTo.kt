package com.mehmtcan.brainscroll.ui.howto

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.howto_card_dotcount_1
import brainscroll.shared.generated.resources.howto_card_dotcount_2
import brainscroll.shared.generated.resources.howto_card_dotcount_3
import brainscroll.shared.generated.resources.howto_dotcount_start
import brainscroll.shared.generated.resources.howto_dotcount_tech
import brainscroll.shared.generated.resources.howto_title_solve
import brainscroll.shared.generated.resources.howto_title_spoiler
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.dotcount.DotQuestion
import com.mehmtcan.brainscroll.ui.dotcount.ThumbDots
import com.mehmtcan.brainscroll.ui.dotcount.drawDots
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.world
import kotlin.math.min

/**
 * The card of dot count, drawn with the game's own dots and keypad look. The steps: the dots are shown for a moment, they go and a number
 * is typed, the real number and the points, count in stripes (the tip) and count a quarter and multiply (the first step).
 */
internal val DotCountHowTo = HowToCardContent(
    listOf(
        HowToStep(Res.string.howto_card_dotcount_1, { t -> DotCountDemo(step = 0, t = t) }),
        HowToStep(Res.string.howto_card_dotcount_2, { t -> DotCountDemo(step = 1, t = t) }),
        HowToStep(Res.string.howto_card_dotcount_3, { t -> DotCountDemo(step = 2, t = t) }),
        HowToStep(Res.string.howto_dotcount_tech, { t -> DotCountDemo(step = 3, t = t) }, title = Res.string.howto_title_solve),
        HowToStep(Res.string.howto_dotcount_start, { t -> DotCountDemo(step = 4, t = t) }, title = Res.string.howto_title_spoiler, spoiler = true),
    ),
)

@Composable
internal fun DotCountDemo(step: Int, t: Float) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val world = GameKind.DotCount.world
    val fade = demoFade(t)
    Box(Modifier.fillMaxSize().alpha(fade), contentAlignment = Alignment.Center) {
        when (step) {
            // The dots, as the game shows them.
            0 -> Canvas(Modifier.fillMaxSize()) { drawSquare(world, colors.textSecondary, highlight = false) }
            // The dots are gone; the number is typed (the display and the keys of the game).
            1 -> Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BasicText("?", style = type.display.copy(color = colors.textSecondary))
                val typed = when {
                    t < 0.3f -> ""
                    t < 0.55f -> "1"
                    else -> "15"
                }
                Box(
                    Modifier.fillMaxWidth(0.7f).heightIn(min = 36.dp).background(colors.bgSurface, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) { BasicText(if (typed.isEmpty()) "–" else typed, style = type.title.copy(color = if (typed.isEmpty()) colors.textSecondary else colors.textPrimary)) }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (d in 1..5) Box(Modifier.size(width = 36.dp, height = 30.dp).background(colors.bgRaised, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                        BasicText(d.toString(), style = type.body.copy(color = colors.textPrimary))
                    }
                }
            }
            // The real number against the guess, and the points.
            2 -> Box(Modifier.fillMaxSize()) {
                Canvas(Modifier.fillMaxSize()) { drawSquare(world, colors.textSecondary, highlight = false) }
                Column(Modifier.align(Alignment.TopEnd).padding(4.dp), horizontalAlignment = Alignment.End) {
                    BasicText("13 → 15", style = type.title.copy(color = colors.textPrimary))
                    BasicText("+67", style = type.title.copy(color = colors.correctFill))
                }
            }
            // The tip: cut the square into stripes and count one stripe at a time.
            3 -> Box(Modifier.fillMaxSize()) {
                Canvas(Modifier.fillMaxSize()) { drawSquare(world, colors.textSecondary, highlight = false, stripes = demoSegment(t, 0.1f, 0.4f)) }
                Box(Modifier.align(Alignment.TopEnd).padding(4.dp)) {
                    if (t > 0.45f) BasicText("5 + 5 + 5", style = type.title.copy(color = colors.textPrimary))
                }
            }
            // The first step: count one quarter and multiply.
            else -> Box(Modifier.fillMaxSize()) {
                Canvas(Modifier.fillMaxSize()) { drawSquare(world, colors.textSecondary, highlight = true, stripes = 0f, quarter = demoSegment(t, 0.1f, 0.4f)) }
                Box(Modifier.align(Alignment.TopEnd).padding(4.dp)) {
                    if (t > 0.45f) BasicText("4 × 4", style = type.title.copy(color = colors.textPrimary))
                }
            }
        }
    }
}

/** The dots on the biggest square that fits, with the stripes (3 of them) or a quarter marked as far as they are drawn. */
private fun DrawScope.drawSquare(
    dot: androidx.compose.ui.graphics.Color,
    line: androidx.compose.ui.graphics.Color,
    highlight: Boolean,
    stripes: Float = 0f,
    quarter: Float = 0f,
) {
    val side = min(size.width, size.height) * 0.95f
    val origin = Offset((size.width - side) / 2f, (size.height - side) / 2f)
    val dash = PathEffect.dashPathEffect(floatArrayOf(side * 0.025f, side * 0.02f))
    val stroke = Stroke(width = side * 0.008f, pathEffect = dash)
    if (stripes > 0f) {
        // Two cuts that split the dots into three stripes of the same number.
        val xs = ThumbDots.map { it.x }.sorted()
        val cuts = listOf((xs[4] + xs[5]) / 2, (xs[9] + xs[10]) / 2)
        for (x in cuts) {
            val px = origin.x + x / DotQuestion.SPAN.toFloat() * side
            drawLine(line, Offset(px, origin.y), Offset(px, origin.y + side * stripes), strokeWidth = side * 0.008f, pathEffect = dash)
        }
    }
    if (highlight) {
        val half = side / 2f
        drawLine(line, Offset(origin.x + half, origin.y), Offset(origin.x + half, origin.y + side * quarter), strokeWidth = side * 0.008f, pathEffect = dash)
        drawLine(line, Offset(origin.x, origin.y + half), Offset(origin.x + side * quarter, origin.y + half), strokeWidth = side * 0.008f, pathEffect = dash)
    }
    drawDots(ThumbDots, origin, side, dot)
}
