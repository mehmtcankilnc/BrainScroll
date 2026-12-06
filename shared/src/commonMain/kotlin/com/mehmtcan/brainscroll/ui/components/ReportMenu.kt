package com.mehmtcan.brainscroll.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.border
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.confirm_cancel
import brainscroll.shared.generated.resources.report_body
import brainscroll.shared.generated.resources.report_reason_cheat
import brainscroll.shared.generated.resources.report_reason_username
import brainscroll.shared.generated.resources.report_send
import brainscroll.shared.generated.resources.report_title
import com.mehmtcan.brainscroll.social.ReportReason
import com.mehmtcan.brainscroll.ui.haptics.HapticKind
import com.mehmtcan.brainscroll.ui.haptics.LocalHaptics
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.Radius
import com.mehmtcan.brainscroll.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource

/**
 * The three vertical dots at the end of a line of another player: "there is more you can do here". Pressing it asks to report the
 * player. It is 40 dp wide and 48 dp high so a thumb finds it, and soft in colour so it does not draw the eye from the numbers.
 */
@Composable
fun MoreButton(description: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    Box(
        modifier = modifier
            .size(width = 40.dp, height = 48.dp)
            .testTag("reportMore")
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(width = 6.dp, height = 22.dp)) {
            val r = 2.dp.toPx()
            for (i in 0..2) drawCircle(colors.textSecondary, r, Offset(size.width / 2f, size.height * (0.12f + 0.38f * i)))
        }
    }
}

/**
 * Pressing and holding the line does the same as the dots (a shortcut), and a screen reader finds the action in its list of actions for
 * the line, so nobody needs to hit the small dots.
 */
@Composable
fun Modifier.reportable(description: String, onReport: () -> Unit): Modifier {
    val haptics = LocalHaptics.current
    return this
        .pointerInput(onReport) {
            detectTapGestures(onLongPress = {
                haptics.perform(HapticKind.Medium)
                onReport()
            })
        }
        .semantics { customActions = listOf(CustomAccessibilityAction(description) { onReport(); true }) }
}

/**
 * Asks why [name] is reported: cheating, or an inappropriate username. "Send" works once one of the two is chosen. The scrim behind,
 * "Cancel" and the back button close it and nothing is sent.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ReportDialog(name: String, onSend: (ReportReason) -> Unit, onCancel: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    var reason by remember { mutableStateOf<ReportReason?>(null) }
    Overlay {
        BackHandler(enabled = true, onBack = onCancel)
        Box(modifier = modifier.fillMaxSize().testTag("reportDialog")) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onCancel),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = Spacing.lg)
                    .fillMaxWidth()
                    .background(colors.bgSurface, Radius.card)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                    .padding(Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                BasicText(stringResource(Res.string.report_title), style = type.title.copy(color = colors.textPrimary), modifier = Modifier.semantics { heading() })
                BasicText(stringResource(Res.string.report_body, name), style = type.body.copy(color = colors.textSecondary))
                ReasonOption(stringResource(Res.string.report_reason_cheat), reason == ReportReason.Cheat, "reportReasonCheat") { reason = ReportReason.Cheat }
                ReasonOption(stringResource(Res.string.report_reason_username), reason == ReportReason.Username, "reportReasonUsername") { reason = ReportReason.Username }
                val chosen = reason
                AppButton(
                    stringResource(Res.string.report_send),
                    { if (chosen != null) onSend(chosen) },
                    modifier = Modifier.alpha(if (chosen != null) 1f else 0.4f).testTag("reportSend").semantics { if (chosen == null) disabled() },
                    primary = true,
                )
                AppOutlinedButton(stringResource(Res.string.confirm_cancel), onCancel, modifier = Modifier.testTag("reportCancel"))
            }
        }
    }
}

/** One choice of the report: a row with a ring that is filled when it is the chosen one. */
@Composable
private fun ReasonOption(text: String, chosen: Boolean, tag: String, onClick: () -> Unit) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .background(colors.bgRaised, Radius.control)
            .border(if (chosen) 1.5.dp else 1.dp, if (chosen) colors.accent else colors.borderSubtle, Radius.control)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.RadioButton, onClick = onClick)
            .semantics { selected = chosen }
            .padding(horizontal = Spacing.md, vertical = Spacing.sm)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Box(Modifier.size(20.dp).border(2.dp, if (chosen) colors.accent else colors.textSecondary, androidx.compose.foundation.shape.CircleShape), contentAlignment = Alignment.Center) {
            if (chosen) Box(Modifier.size(10.dp).background(colors.accent, androidx.compose.foundation.shape.CircleShape))
        }
        BasicText(text, modifier = Modifier.weight(1f), style = type.body.copy(color = colors.textPrimary))
    }
}
