package com.mehmtcan.brainscroll.ui.streak

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.Palette
import com.mehmtcan.brainscroll.ui.theme.textSoft
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The blue of the streak freeze, in the same place everywhere (the sheet, the home badge, the profile line). */
internal val FreezeBlue = Palette.Blue500

/**
 * The streak freeze: a snowflake of six arms, each with a small pair of branches, drawn in the thin rounded line of the
 * other icons. [active] (at least one freeze in hand) is blue with a soft glow behind it; otherwise it is a dim grey.
 */
@Composable
internal fun FreezeIcon(active: Boolean, modifier: Modifier = Modifier, size: Dp = 24.dp) {
    val color = if (active) FreezeBlue else BrainScrollTheme.colors.textSoft.copy(alpha = 0.55f)
    Canvas(modifier.size(size)) {
        val u = this.size.minDimension / 24f
        val c = Offset(12f * u, 12f * u)
        if (active) drawCircle(FreezeBlue.copy(alpha = 0.18f), radius = 11.5f * u, center = c)
        val stroke = Stroke(width = 1.7f * u, cap = StrokeCap.Round)
        for (i in 0 until 6) {
            val a = i * PI / 3 - PI / 2
            val dx = cos(a).toFloat()
            val dy = sin(a).toFloat()
            val tip = Offset(c.x + 9f * u * dx, c.y + 9f * u * dy)
            drawLine(color, c, tip, strokeWidth = stroke.width, cap = StrokeCap.Round)
            // A pair of short branches, a little before the tip, opening outward.
            val base = Offset(c.x + 5.6f * u * dx, c.y + 5.6f * u * dy)
            for (side in listOf(-1, 1)) {
                val b = a + side * PI / 4
                drawLine(
                    color, base,
                    Offset(base.x + 2.8f * u * cos(b).toFloat(), base.y + 2.8f * u * sin(b).toFloat()),
                    strokeWidth = stroke.width, cap = StrokeCap.Round,
                )
            }
        }
    }
}
