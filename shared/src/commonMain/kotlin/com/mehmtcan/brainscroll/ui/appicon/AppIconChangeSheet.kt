package com.mehmtcan.brainscroll.ui.appicon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.app_icon_sheet_foot
import brainscroll.shared.generated.resources.app_icon_sheet_ios
import brainscroll.shared.generated.resources.app_icon_sheet_off
import brainscroll.shared.generated.resources.app_icon_sheet_ok
import brainscroll.shared.generated.resources.app_icon_sheet_text
import brainscroll.shared.generated.resources.app_icon_sheet_title
import com.mehmtcan.brainscroll.stats.StreakIcon
import com.mehmtcan.brainscroll.ui.components.AppButton
import com.mehmtcan.brainscroll.ui.components.ForwardChevron
import com.mehmtcan.brainscroll.ui.components.ModalSheet
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.Spacing
import com.mehmtcan.brainscroll.ui.theme.textSoft
import org.jetbrains.compose.resources.stringResource

/**
 * Shown once, right before the icon changes by itself for the first time: what is about to happen, from which icon to which. On iOS it
 * also says, calmly, that the system shows its own small box at every change. "OK" lets it go on; "Turn off" stops the automatic change
 * (nothing changes). Both close the sheet. It is never shown during a game, the tour or over another sheet: the caller picks the moment.
 */
@Composable
fun AppIconChangeSheet(
    from: StreakIcon,
    to: StreakIcon,
    ios: Boolean,
    onOk: () -> Unit,
    onTurnOff: () -> Unit,
    /** The sheet is gone from the screen (after either button, or the dark area, or the back button). */
    onClosed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    // Closing it by the dark area or the back button is not a "no": the sheet was seen and the automatic change is on by default, so it counts as OK.
    var decided by remember { mutableStateOf(false) }
    ModalSheet(onDismiss = { if (!decided) onOk(); onClosed() }, modifier = modifier, tag = "appIconSheet") { close ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md, Alignment.CenterHorizontally)) {
            AppIconThumb(from, 64.dp)
            ForwardChevron(colors.textSoft)
            AppIconThumb(to, 64.dp)
        }
        BasicText(stringResource(Res.string.app_icon_sheet_title), style = type.title.copy(color = colors.textPrimary, textAlign = TextAlign.Center), modifier = Modifier.fillMaxWidth().semantics { heading() })
        BasicText(stringResource(Res.string.app_icon_sheet_text), style = type.body.copy(color = colors.textPrimary, textAlign = TextAlign.Center), modifier = Modifier.fillMaxWidth())
        if (ios) BasicText(stringResource(Res.string.app_icon_sheet_ios), style = type.body.copy(color = colors.textSoft, textAlign = TextAlign.Center), modifier = Modifier.fillMaxWidth().testTag("appIconSheetIos"))
        AppButton(text = stringResource(Res.string.app_icon_sheet_ok), onClick = { decided = true; onOk(); close() }, primary = true, modifier = Modifier.padding(top = Spacing.xs).testTag("appIconOk"))
        AppButton(text = stringResource(Res.string.app_icon_sheet_off), onClick = { decided = true; onTurnOff(); close() }, modifier = Modifier.testTag("appIconOff"))
        BasicText(stringResource(Res.string.app_icon_sheet_foot), style = type.caption.copy(color = colors.textSoft, textAlign = TextAlign.Center), modifier = Modifier.fillMaxWidth())
    }
}
