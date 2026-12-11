package com.mehmtcan.brainscroll.ui.feed

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.feed_strip_done_sub
import brainscroll.shared.generated.resources.feed_strip_keep
import brainscroll.shared.generated.resources.feed_strip_start
import brainscroll.shared.generated.resources.feed_strip_waiting
import brainscroll.shared.generated.resources.home_daily_done
import brainscroll.shared.generated.resources.home_daily_play
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.Radius
import com.mehmtcan.brainscroll.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource

/** What the strip under the feed bar says about today's puzzle: whether it is done and how long the day streak is. */
data class DailyStripUi(val doneToday: Boolean, val streak: Int)

/**
 * A thin strip under the bar of the feed: "Today's puzzle is waiting" with a button, or, once it is done, a calm line with the
 * streak. The whole strip opens the daily puzzle. It is there so the daily puzzle is one tap away from the feed, where the player
 * spends the time.
 */
@Composable
fun DailyStrip(ui: DailyStripUi, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val done = ui.doneToday
    val title = stringResource(if (done) Res.string.home_daily_done else Res.string.feed_strip_waiting)
    val subtitle = when {
        done -> stringResource(Res.string.feed_strip_done_sub, ui.streak)
        ui.streak > 0 -> stringResource(Res.string.feed_strip_keep, ui.streak)
        else -> stringResource(Res.string.feed_strip_start)
    }
    Row(
        modifier = modifier
            .testTag(if (done) "dailyStripDone" else "dailyStrip")
            .padding(horizontal = Spacing.md)
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            // Once done it calms down: a dim surface, no button.
            .background(lerp(colors.bgSurface, colors.correctFill, if (done) 0.05f else 0.16f), Radius.card)
            .border(1.dp, colors.correctFill.copy(alpha = if (done) 0.18f else 0.45f), Radius.card)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onOpen)
            .padding(start = Spacing.md, end = Spacing.sm, top = Spacing.xs, bottom = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        StripMark(done)
        Column(Modifier.weight(1f)) {
            BasicText(title, style = type.label.copy(color = colors.textPrimary), maxLines = 1, overflow = TextOverflow.Ellipsis)
            BasicText(subtitle, style = type.caption.copy(color = colors.textSecondary), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (!done) {
            Box(
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .background(colors.accent, Radius.pill)
                    .padding(horizontal = Spacing.lg),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(stringResource(Res.string.home_daily_play), style = type.label.copy(color = colors.accentOn))
            }
        }
    }
}

/** The small mark at the start of the strip: a check in a circle when done, a ring with a dot while it waits. */
@Composable
private fun StripMark(done: Boolean) {
    val colors = BrainScrollTheme.colors
    Canvas(Modifier.size(20.dp)) {
        val ink = colors.correctFill
        val stroke = 2.dp.toPx()
        val c = Offset(size.width / 2, size.height / 2)
        val r = size.minDimension / 2 - stroke / 2
        if (done) {
            drawCircle(ink, r, c)
            val s = size.minDimension
            drawLine(colors.bgPage, Offset(s * 0.28f, s * 0.52f), Offset(s * 0.44f, s * 0.67f), stroke, StrokeCap.Round)
            drawLine(colors.bgPage, Offset(s * 0.44f, s * 0.67f), Offset(s * 0.74f, s * 0.35f), stroke, StrokeCap.Round)
        } else {
            drawCircle(ink, r, c, style = Stroke(stroke))
            drawCircle(ink, r * 0.45f, c)
        }
    }
}
