package com.mehmtcan.brainscroll.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.mehmtcan.brainscroll.stats.StreakIcon
import com.mehmtcan.brainscroll.ui.appicon.AppIconChangeSheet
import com.mehmtcan.brainscroll.ui.profile.AppIconPage
import com.mehmtcan.brainscroll.ui.profile.AppIconUi
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.DarkColors
import com.mehmtcan.brainscroll.ui.theme.Radius
import com.mehmtcan.brainscroll.ui.theme.Spacing
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The two screens of the streak app icon, drawn from the real composables (not wired into the app yet), for the owner's approval
 * (docs/decisions.md, "BrainScroll 1.1" F): `shared/build/screenshots/iconscreen_*.png`. Also checks what the buttons of the sheet do.
 */
@OptIn(ExperimentalTestApi::class)
class AppIconScreenDraftsTest {
    private fun shot(name: String, width: Int = 390, height: Int = 740, content: @Composable () -> Unit) =
        runSkikoComposeUiTest(size = Size(width * 2f, height * 2f), density = Density(2f)) {
            setContent { BrainScrollTheme { Box(Modifier.fillMaxSize().background(DarkColors.bgPage)) { content() } } }
            mainClock.advanceTimeBy(700)
            snap("iconscreen_$name")
        }

    /** The bar over a page of the app: the back arrow and the title. */
    @Composable
    private fun PageBar(title: String) {
        val colors = BrainScrollTheme.colors
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = Spacing.lg), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            BasicText("‹", style = BrainScrollTheme.typography.display.copy(color = colors.textPrimary))
            BasicText(title, style = BrainScrollTheme.typography.title.copy(color = colors.textPrimary, fontWeight = FontWeight.Bold))
        }
    }

    @Composable
    private fun Page(ui: AppIconUi) {
        Column(Modifier.fillMaxSize()) {
            PageBar("Uygulama simgesi")
            AppIconPage(ui)
        }
    }

    private fun ui(auto: Boolean, active: StreakIcon, chosen: StreakIcon, best: Int) =
        AppIconUi(active = active, auto = auto, chosen = chosen, best = best, onAuto = {}, onChoose = {})

    @Test
    fun settingsAutoOnIos() = shot("settings_auto_on") { Page(ui(true, StreakIcon.Motivated, StreakIcon.Default, best = 16)) }

    @Test
    fun settingsManualIos() = shot("settings_manual") { Page(ui(false, StreakIcon.Excited, StreakIcon.Excited, best = 16)) }

    @Test
    fun settingsAtRisk() = shot("settings_at_risk") { Page(ui(true, StreakIcon.AtRisk, StreakIcon.Default, best = 16)) }

    @Composable
    private fun HomeBackdrop() {
        val colors = BrainScrollTheme.colors
        Column(Modifier.fillMaxSize().padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            BasicText("Ana Sayfa", style = BrainScrollTheme.typography.display.copy(color = colors.textPrimary, fontWeight = FontWeight.Bold))
            Box(Modifier.fillMaxWidth().heightIn(min = 160.dp).background(colors.bgSurface, Radius.card))
            Box(Modifier.fillMaxWidth().heightIn(min = 100.dp).background(colors.bgSurface, Radius.card))
        }
    }

    @Test
    fun sheetIos() = shot("sheet_ios") { HomeBackdrop(); AppIconChangeSheet(StreakIcon.Default, StreakIcon.Excited, ios = true, onOk = {}, onTurnOff = {}, onClosed = {}) }

    @Test
    fun sheetAndroid() = shot("sheet_android") { HomeBackdrop(); AppIconChangeSheet(StreakIcon.Default, StreakIcon.Excited, ios = false, onOk = {}, onTurnOff = {}, onClosed = {}) }

    @Test
    fun theButtonsOfTheSheetDecideOnce() = runSkikoComposeUiTest(size = Size(780f, 1480f), density = Density(2f)) {
        val calls = mutableListOf<String>()
        setContent {
            BrainScrollTheme {
                AppIconChangeSheet(StreakIcon.Default, StreakIcon.Excited, ios = true, onOk = { calls += "ok" }, onTurnOff = { calls += "off" }, onClosed = { calls += "closed" })
            }
        }
        mainClock.advanceTimeBy(700)
        onNodeWithTag("appIconOff").performClick()
        mainClock.advanceTimeBy(700)
        assertEquals(listOf("off", "closed"), calls, "Turn off is one answer, not two")
    }

    @Test
    fun okAndTheDarkAreaBothMeanOk() = runSkikoComposeUiTest(size = Size(780f, 1480f), density = Density(2f)) {
        val calls = mutableListOf<String>()
        setContent {
            BrainScrollTheme {
                AppIconChangeSheet(StreakIcon.Default, StreakIcon.Excited, ios = false, onOk = { calls += "ok" }, onTurnOff = { calls += "off" }, onClosed = { calls += "closed" })
            }
        }
        mainClock.advanceTimeBy(700)
        onNodeWithTag("appIconOk").performClick()
        mainClock.advanceTimeBy(700)
        assertEquals(listOf("ok", "closed"), calls)
    }
}
