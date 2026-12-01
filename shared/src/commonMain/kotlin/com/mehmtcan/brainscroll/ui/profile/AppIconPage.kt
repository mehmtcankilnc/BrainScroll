package com.mehmtcan.brainscroll.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.app_icon_auto
import brainscroll.shared.generated.resources.app_icon_auto_hint
import brainscroll.shared.generated.resources.app_icon_auto_hint_ios
import brainscroll.shared.generated.resources.app_icon_auto_ios
import brainscroll.shared.generated.resources.app_icon_hint_default
import brainscroll.shared.generated.resources.app_icon_hint_excited
import brainscroll.shared.generated.resources.app_icon_hint_motivated
import brainscroll.shared.generated.resources.app_icon_hint_strong
import brainscroll.shared.generated.resources.app_icon_now
import brainscroll.shared.generated.resources.app_icon_section_auto
import brainscroll.shared.generated.resources.app_icon_section_icons
import brainscroll.shared.generated.resources.app_icon_unlock_excited
import brainscroll.shared.generated.resources.app_icon_unlock_motivated
import brainscroll.shared.generated.resources.app_icon_unlock_strong
import com.mehmtcan.brainscroll.stats.StreakIcon
import com.mehmtcan.brainscroll.ui.appicon.AppIconThumb
import com.mehmtcan.brainscroll.ui.appicon.label
import com.mehmtcan.brainscroll.ui.components.AppSwitch
import com.mehmtcan.brainscroll.ui.components.LineIcon
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.Spacing
import com.mehmtcan.brainscroll.ui.theme.textSoft
import org.jetbrains.compose.resources.stringResource

/** What the "App icon" page shows and does. */
class AppIconUi(
    /** The icon on the home screen of the phone right now. */
    val active: StreakIcon,
    /** The change follows the streak by itself. Off: [chosen] stays. */
    val auto: Boolean,
    /** The icon the player picked by hand (only counts while [auto] is off). */
    val chosen: StreakIcon,
    /** The best streak ever: it unlocks the icons of 5, 14 and 30 days for good. */
    val best: Int,
    val onAuto: (Boolean) -> Unit,
    val onChoose: (StreakIcon) -> Unit,
    /** iOS: the change is the player's choice (off at first) and its text says that the system shows a short notice at every change. */
    val ios: Boolean = false,
)

/** The icons a player can pick by hand, in the order of the list, with the streak that unlocks each. */
private val Collection = listOf(
    StreakIcon.Default to 0,
    StreakIcon.Excited to StreakIcon.EXCITED_AT,
    StreakIcon.Motivated to StreakIcon.MOTIVATED_AT,
    StreakIcon.Strong to StreakIcon.STRONG_AT,
)

/**
 * The settings page of the app icon, in the groups and rows of the other settings pages: one group with the switch (the current icon
 * on its left), one with the icons that can be picked, as rows with a hairline between them. A locked one is dim and says what unlocks
 * it. The "in danger" and "streak lost" icons come by themselves and are simply not in the list.
 */
@Composable
fun AppIconPage(ui: AppIconUi, modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val selected = if (ui.auto) ui.active else ui.chosen
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = Spacing.lg).testTag("appIconPage"),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        item {
            ProfileGroup(stringResource(Res.string.app_icon_section_auto)) {
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(horizontal = Spacing.lg, vertical = Spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    AppIconThumb(ui.active, 44.dp, Modifier.testTag("appIconActive"))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        BasicText(stringResource(if (ui.ios) Res.string.app_icon_auto_ios else Res.string.app_icon_auto), style = type.heading.copy(color = colors.textPrimary))
                        BasicText(stringResource(if (ui.ios) Res.string.app_icon_auto_hint_ios else Res.string.app_icon_auto_hint), style = type.caption.copy(color = colors.textSoft))
                    }
                    AppSwitch(ui.auto, ui.onAuto, stringResource(if (ui.ios) Res.string.app_icon_auto_ios else Res.string.app_icon_auto), Modifier.testTag("appIconAuto"))
                }
            }
        }
        item {
            ProfileGroup(stringResource(Res.string.app_icon_section_icons)) {
                Collection.forEachIndexed { index, (icon, needs) ->
                    val locked = ui.best < needs
                    IconRow(
                        icon = icon,
                        hint = stringResource(
                            when {
                                locked -> when (icon) {
                                    StreakIcon.Excited -> Res.string.app_icon_unlock_excited
                                    StreakIcon.Motivated -> Res.string.app_icon_unlock_motivated
                                    else -> Res.string.app_icon_unlock_strong
                                }
                                icon == selected && ui.auto -> Res.string.app_icon_now
                                else -> when (icon) {
                                    StreakIcon.Default -> Res.string.app_icon_hint_default
                                    StreakIcon.Excited -> Res.string.app_icon_hint_excited
                                    StreakIcon.Motivated -> Res.string.app_icon_hint_motivated
                                    else -> Res.string.app_icon_hint_strong
                                }
                            },
                        ),
                        locked = locked,
                        selected = icon == selected,
                        last = index == Collection.lastIndex,
                        onClick = { ui.onChoose(icon) },
                    )
                }
            }
        }
        item { Spacer(Modifier.height(Spacing.xl)) }
    }
}

/** One icon of the list: its picture, its name and a line, and a tick when it is the one in use. A locked row does nothing when tapped. */
@Composable
private fun IconRow(icon: StreakIcon, hint: String, locked: Boolean, selected: Boolean, last: Boolean, onClick: () -> Unit) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .testTag("appIcon_${icon.name}")
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .then(if (locked) Modifier else Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onClick))
                .padding(horizontal = Spacing.lg, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Box(Modifier.alpha(if (locked) 0.35f else 1f)) { AppIconThumb(icon, 48.dp) }
            Column(Modifier.weight(1f).alpha(if (locked) 0.6f else 1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                BasicText(stringResource(icon.label()), style = type.heading.copy(color = colors.textPrimary))
                BasicText(hint, style = type.caption.copy(color = if (selected) colors.accent else colors.textSoft))
            }
            if (selected) LineIcon(LineIcon.Check, colors.accent, size = 24.dp)
        }
        if (!last) Box(Modifier.fillMaxWidth().padding(start = Spacing.lg + 48.dp + Spacing.md).height(1.dp).background(colors.borderSubtle))
    }
}
