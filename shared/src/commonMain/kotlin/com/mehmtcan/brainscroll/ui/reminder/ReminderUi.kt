package com.mehmtcan.brainscroll.ui.reminder

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.reminder_ask
import brainscroll.shared.generated.resources.reminder_ask_no
import brainscroll.shared.generated.resources.reminder_ask_yes
import brainscroll.shared.generated.resources.reminder_denied
import brainscroll.shared.generated.resources.reminder_hour
import brainscroll.shared.generated.resources.reminder_open_settings
import brainscroll.shared.generated.resources.reminder_setting
import com.mehmtcan.brainscroll.ui.components.AppButton
import com.mehmtcan.brainscroll.ui.components.AppSwitch
import com.mehmtcan.brainscroll.ui.components.AppTextButton
import com.mehmtcan.brainscroll.ui.components.LineIcon
import com.mehmtcan.brainscroll.ui.components.ModalSheet
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.Radius
import com.mehmtcan.brainscroll.ui.theme.Spacing
import com.mehmtcan.brainscroll.ui.theme.textSoft
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

private const val ASK_DELAY_MILLIS = 3_000L

/**
 * Keeps the plan of the reminders right: whenever the words, the hour or how today is going change, the platform is told. Put it once
 * where the app's state is known.
 */
@Composable
fun ReminderSync(controller: ReminderController?, doneToday: Boolean, streak: Int) {
    if (controller == null) return
    val texts = reminderTexts()
    val (remove, play) = quickActions(streak)
    LaunchedEffect(texts.title, texts.plain, texts.streak, texts.back, doneToday, streak) { controller.refresh(texts, doneToday, streak) }
    LaunchedEffect(remove.title, remove.subtitle, play.title, play.subtitle) { controller.setQuickActions(remove, play) }
}

/**
 * The one question about the reminder, a few moments after the player's first solved puzzle (the win and its XP are on show first). It
 * is asked once, whatever the answer: the system's own permission box is only shown after a yes, and the settings keep the switch.
 */
@Composable
fun ReminderAsk(controller: ReminderController?, won: Boolean, pageId: String) {
    if (controller == null) return
    var show by remember { mutableStateOf(false) }
    // Made here and not inside the sheet: the sheet is gone as soon as it is closed, and the answer of the system's permission box
    // comes after that (a scope of the sheet would be cancelled before the reminder was turned on).
    val scope = rememberCoroutineScope()
    LaunchedEffect(pageId, won) {
        if (won && !controller.asked) {
            delay(ASK_DELAY_MILLIS)
            // Asked once: the answer is not needed to count it, so a sheet that was swiped away is not asked again either.
            if (!controller.asked) {
                controller.markAsked()
                show = true
            }
        }
    }
    if (!show) return
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    ModalSheet(onDismiss = { show = false }, tag = "reminderSheet") { close ->
        BasicText(
            stringResource(Res.string.reminder_setting),
            style = type.title.copy(color = colors.textPrimary, textAlign = TextAlign.Center),
            modifier = Modifier.fillMaxWidth(),
        )
        BasicText(
            stringResource(Res.string.reminder_ask),
            style = type.body.copy(color = colors.textSecondary, textAlign = TextAlign.Center),
            modifier = Modifier.fillMaxWidth(),
        )
        AppButton(
            stringResource(Res.string.reminder_ask_yes),
            onClick = { scope.launch { controller.enable() }; close() },
            primary = true,
            modifier = Modifier.testTag("reminderYes"),
        )
        // Small and quiet on purpose: the choice we hope for is the button above, the refusal is only a way out.
        BasicText(
            stringResource(Res.string.reminder_ask_no),
            style = type.caption.copy(color = colors.textSoft, textAlign = TextAlign.Center),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .heightIn(min = 44.dp)
                .clickable(role = Role.Button, onClick = close)
                .padding(horizontal = Spacing.lg, vertical = Spacing.sm)
                .testTag("reminderNo"),
        )
    }
}

/** The line of the settings: the switch, and under it (while on) the hour to pick. */
@Composable
fun ReminderRow(controller: ReminderController, modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val scope = rememberCoroutineScope()
    var denied by remember { mutableStateOf(false) }
    val title = stringResource(Res.string.reminder_setting)
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            LineIcon(LineIcon.Message, colors.textPrimary, size = 24.dp)
            BasicText(title, style = type.heading.copy(color = colors.textPrimary), modifier = Modifier.weight(1f))
            AppSwitch(
                controller.enabled,
                { on ->
                    if (on) scope.launch { denied = !controller.enable() } else { denied = false; controller.disable() }
                },
                title,
                Modifier.testTag("reminderSwitch"),
            )
        }
        if (denied) {
            BasicText(
                stringResource(Res.string.reminder_denied),
                style = type.caption.copy(color = colors.textSecondary),
                modifier = Modifier.padding(horizontal = Spacing.lg).padding(bottom = Spacing.xs).testTag("reminderDenied"),
            )
            // The system's box cannot be shown again after a refusal, so the way back is the phone's own settings of the app.
            AppTextButton(
                stringResource(Res.string.reminder_open_settings),
                onClick = { controller.openSettings() },
                modifier = Modifier.padding(horizontal = Spacing.sm).padding(bottom = Spacing.sm).testTag("reminderOpenSettings"),
            )
        }
        if (controller.enabled) {
            Column(Modifier.padding(horizontal = Spacing.lg).padding(bottom = Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                BasicText(stringResource(Res.string.reminder_hour), style = type.caption.copy(color = colors.textSecondary))
                // A big font does not fit six times in a row: the chips go on to a second line, and the time never breaks in two.
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    REMINDER_HOURS.forEach { h ->
                        val on = h == controller.hour
                        BasicText(
                            "${h.toString().padStart(2, '0')}:00",
                            softWrap = false,
                            maxLines = 1,
                            style = type.label.copy(color = if (on) colors.accentOn else colors.textPrimary, textAlign = TextAlign.Center),
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .widthIn(min = 56.dp)
                                .background(if (on) colors.accent else colors.bgRaised, Radius.control)
                                .clickable(role = Role.RadioButton) { controller.chooseHour(h) }
                                .padding(horizontal = Spacing.sm, vertical = Spacing.sm)
                                .testTag("reminderHour$h"),
                        )
                    }
                }
            }
        }
    }
}
