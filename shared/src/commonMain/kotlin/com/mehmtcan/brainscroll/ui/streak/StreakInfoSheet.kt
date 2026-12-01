package com.mehmtcan.brainscroll.ui.streak

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import brainscroll.shared.generated.resources.streak_daily_3_pro
import brainscroll.shared.generated.resources.streak_pro_button
import brainscroll.shared.generated.resources.streak_pro_hint
import com.mehmtcan.brainscroll.ui.pro.LocalOpenPaywall
import com.mehmtcan.brainscroll.ui.pro.LocalPro
import com.mehmtcan.brainscroll.ui.pro.PaywallSource
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.streak_freeze_label
import androidx.compose.ui.semantics.contentDescription
import brainscroll.shared.generated.resources.howto_done
import brainscroll.shared.generated.resources.streak_best
import brainscroll.shared.generated.resources.streak_daily_1
import brainscroll.shared.generated.resources.streak_daily_2
import brainscroll.shared.generated.resources.streak_daily_3
import brainscroll.shared.generated.resources.streak_daily_title
import brainscroll.shared.generated.resources.streak_now
import brainscroll.shared.generated.resources.streak_win_1
import brainscroll.shared.generated.resources.streak_win_2
import brainscroll.shared.generated.resources.streak_win_3
import brainscroll.shared.generated.resources.streak_win_4
import brainscroll.shared.generated.resources.streak_win_title
import com.mehmtcan.brainscroll.ui.components.AppButton
import com.mehmtcan.brainscroll.ui.components.ModalSheet
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.Radius
import com.mehmtcan.brainscroll.ui.theme.Spacing
import com.mehmtcan.brainscroll.ui.theme.textSoft
import org.jetbrains.compose.resources.stringResource

/** The two streaks of the app. They are different things, so each has its own explanation. */
enum class StreakKind { Daily, Win }

/**
 * What a streak means, as a panel over the page in the same style as the rules of a game: where the number comes from,
 * what breaks it, and how far it has come. It slides up like the rules; the dark area behind it, the "Got it" button or the
 * system back button closes it.
 */
@Composable
fun StreakInfoSheet(kind: StreakKind, current: Int?, best: Int, onClose: () -> Unit, modifier: Modifier = Modifier, freezes: Int = 0) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val accent = if (kind == StreakKind.Daily) colors.streakDay else colors.streakAnswer
    val title = stringResource(if (kind == StreakKind.Daily) Res.string.streak_daily_title else Res.string.streak_win_title)
    val pro = LocalPro.current
    val isPro by pro.isPro.collectAsStateWithLifecycle()
    val openPaywall = LocalOpenPaywall.current
    val lines = if (kind == StreakKind.Daily) {
        listOf(Res.string.streak_daily_1, Res.string.streak_daily_2, if (isPro) Res.string.streak_daily_3_pro else Res.string.streak_daily_3)
    } else {
        listOf(Res.string.streak_win_1, Res.string.streak_win_2, Res.string.streak_win_3, Res.string.streak_win_4)
    }

    ModalSheet(onDismiss = onClose, modifier = modifier, tag = "streakSheet") { close ->
        val titleText = @Composable { BasicText(title, style = type.title.copy(color = accent), modifier = Modifier.semantics { heading() }) }
        if (kind != StreakKind.Daily) {
            titleText()
        } else {
            // The freezes in hand, where they are seen at once: the blue snowflake with the number, and what it is.
            val badge = @Composable {
                val label = stringResource(Res.string.streak_freeze_label)
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.testTag("streakFreezes").semantics(mergeDescendants = true) { contentDescription = "$label: $freezes" },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        FreezeIcon(active = freezes > 0, size = 28.dp)
                        BasicText(freezes.toString(), style = type.title.copy(color = if (freezes > 0) FreezeBlue else colors.textSoft))
                    }
                    BasicText(label, style = type.caption.copy(color = colors.textSoft))
                }
            }
            // At the largest text sizes the badge drops under the title (right aligned) instead of squeezing it into broken words.
            if (LocalDensity.current.fontScale > 1.3f) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Box(Modifier.fillMaxWidth()) { titleText() }
                    badge()
                }
            } else {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Box(Modifier.weight(1f)) { titleText() }
                    badge()
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.lg)) {
            if (current != null) BasicText(stringResource(Res.string.streak_now, current), style = type.heading.copy(color = colors.textPrimary), modifier = Modifier.testTag("streakNow"))
            BasicText(stringResource(Res.string.streak_best, best), style = type.heading.copy(color = colors.textSecondary))
        }
        lines.forEachIndexed { index, line ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                Box(Modifier.size(24.dp).background(colors.bgRaised, CircleShape), contentAlignment = Alignment.Center) {
                    BasicText((index + 1).toString(), style = type.label.copy(color = colors.textPrimary))
                }
                BasicText(stringResource(line), style = type.body.copy(color = colors.textPrimary), modifier = Modifier.weight(1f))
            }
        }
        // The way to Pro from here is a button the player taps; the sheet never opens it by itself.
        // It is the main button then, and "Got it" sits under it as the quiet one; with no Pro button "Got it" is the main one.
        val showPro = kind == StreakKind.Daily && pro.available && !isPro
        if (showPro) {
            BasicText(stringResource(Res.string.streak_pro_hint), style = type.label.copy(color = colors.textSecondary))
            AppButton(
                text = stringResource(Res.string.streak_pro_button),
                onClick = { close(); openPaywall(PaywallSource.Streak) },
                primary = true,
                modifier = Modifier.testTag("streakPro"),
            )
        }
        AppButton(text = stringResource(Res.string.howto_done), onClick = close, primary = !showPro, modifier = Modifier.padding(top = Spacing.xs))
    }
}
