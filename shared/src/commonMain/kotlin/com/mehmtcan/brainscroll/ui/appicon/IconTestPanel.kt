package com.mehmtcan.brainscroll.ui.appicon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.mehmtcan.brainscroll.ui.components.AppButton
import com.mehmtcan.brainscroll.ui.components.AppSwitch
import com.mehmtcan.brainscroll.ui.components.FilterChip
import com.mehmtcan.brainscroll.ui.profile.GroupLabel
import com.mehmtcan.brainscroll.ui.profile.ProfileGroup
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.Spacing
import com.mehmtcan.brainscroll.ui.theme.textSoft

/**
 * The hidden test tools of the app icon: set the streak, "played today", "missed a day" and the evening by hand and see the icon change at
 * once, so a 14 or 30 day streak can be tried without waiting for the days. Not for players: it exists only where the app is started with
 * these tools (debug builds, or a test build made on purpose), never in the version of the stores. The texts are Turkish only on purpose.
 */
class IconTestTools(
    /** Runs the background job once now (Android); null where there is none. */
    val runBackgroundNow: (() -> Unit)? = null,
    /** The real finished days and Pro answer, which the panel hands back when it is cleared. */
    val realDays: () -> Collection<Long>,
    val isPro: () -> Boolean,
)

/** Where the app was started with the test tools; null for everyone else. */
val LocalIconTestTools = compositionLocalOf<IconTestTools?> { null }

@Composable
fun IconTestPanel(controller: AppIconController, tools: IconTestTools, modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    var streak by remember { mutableStateOf(5) }
    var played by remember { mutableStateOf(true) }
    var missed by remember { mutableStateOf(false) }
    var evening by remember { mutableStateOf(false) }
    val state by controller.state.collectAsStateWithLifecycle()
    Column(modifier.testTag("iconTestPanel"), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        GroupLabel("SİMGE DENEME (YALNIZ TEST)")
        ProfileGroup("") {
            Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                BasicText("Şu an: ${state.active.name}, en iyi seri ${state.best}", style = type.caption.copy(color = colors.textSoft))
                BasicText("Seri (gün)", style = type.label.copy(color = colors.textPrimary))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    for (n in listOf(0, 3, 5, 14, 30)) FilterChip(n.toString(), selected = streak == n, onClick = { streak = n }, solid = true, modifier = Modifier.testTag("iconTestStreak$n"))
                }
                SwitchLine("Bugün oynandı", played) { played = it }
                SwitchLine("Dün kaçırıldı (dondurma yok)", missed) { missed = it }
                SwitchLine("Akşam (18:00 sonrası)", evening) { evening = it }
                AppButton("Uygula", onClick = { controller.applyScenario(IconScenario(streak, played, missed, evening), tools.realDays(), tools.isPro()) }, primary = true, modifier = Modifier.testTag("iconTestApply"))
                AppButton("Gerçek veriye dön", onClick = { controller.applyScenario(null, tools.realDays(), tools.isPro()) }, modifier = Modifier.testTag("iconTestClear"))
                AppButton("Açıklama sayfasını yeniden göster", onClick = { controller.resetSheet(tools.realDays(), tools.isPro()) }, modifier = Modifier.testTag("iconTestSheet"))
                tools.runBackgroundNow?.let { run -> AppButton("Arka plan işini şimdi çalıştır", onClick = run, modifier = Modifier.testTag("iconTestWork")) }
            }
        }
    }
}

@Composable
private fun SwitchLine(text: String, on: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
        BasicText(text, style = BrainScrollTheme.typography.body.copy(color = BrainScrollTheme.colors.textPrimary), modifier = Modifier.weight(1f))
        AppSwitch(on, onChange, text)
    }
}
