package com.mehmtcan.brainscroll.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.runComposeUiTest
import com.mehmtcan.brainscroll.stats.StreakIcon
import com.mehmtcan.brainscroll.ui.appicon.AppIconController
import com.mehmtcan.brainscroll.ui.appicon.AppIconStore
import com.mehmtcan.brainscroll.ui.appicon.AppIconSwitcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The app icon inside the real app: the row on the profile, the page, the sheet before the first change. */
@OptIn(ExperimentalTestApi::class)
class AppIconWiringUiTest {
    private class Store(override var auto: Boolean = true, override var chosen: StreakIcon? = null, override var sheetAnswered: Boolean = false) : AppIconStore

    private class Switcher(var icon: StreakIcon = StreakIcon.Default) : AppIconSwitcher {
        val sets = mutableListOf<StreakIcon>()
        override fun current() = icon
        override fun set(icon: StreakIcon) { this.icon = icon; sets += icon }
    }

    private fun controller(store: Store, switcher: Switcher) =
        AppIconController(store, switcher, nowMillis = { 1_800_000_000_000L })

    private fun androidx.compose.ui.test.ComposeUiTest.has(tag: String) = onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun withoutAControllerThereIsNoRowAndNoPage() = runComposeUiTest {
        start(openFeed = false)
        openTab("Profil", "Profile")
        waitForIdle()
        assertTrue(!hasAnyText("Uygulama simgesi", "App icon"), "the desktop cannot change its icon")
    }

    @Test
    fun theProfileHasARowThatOpensThePageWithTheIconsAndTheSwitch() = runComposeUiTest {
        val store = Store(sheetAnswered = true)
        start(openFeed = false, appIcon = controller(store, Switcher()))
        openProfilePage("Uygulama simgesi", "App icon")
        waitUntil(timeoutMillis = 5_000) { has("appIconPage") }
        snap("940_app_icon_page")
        for (icon in listOf("Default", "Excited", "Motivated", "Strong")) assertTrue(has("appIcon_$icon"), "row $icon")
        assertTrue(has("appIconAuto"))
    }

    @Test
    fun theSwitchTurnsTheAutomaticChangeOffAndALockedIconDoesNothing() = runComposeUiTest {
        val store = Store(sheetAnswered = true)
        val switcher = Switcher()
        start(openFeed = false, appIcon = controller(store, switcher))
        openProfilePage("Uygulama simgesi", "App icon")
        waitUntil(timeoutMillis = 5_000) { has("appIconPage") }

        onNodeWithTag("appIcon_Strong").performClick() // locked: no best streak yet
        waitForIdle()
        assertEquals(emptyList(), switcher.sets)
        assertTrue(store.auto)

        onNodeWithTag("appIconAuto").performClick()
        waitForIdle()
        assertEquals(false, store.auto)
    }

    @Test
    fun theFirstChangeIsExplainedOnTheHomeTabAndOkLetsItGo() = runComposeUiTest {
        // The phone shows the excited icon while the player has no streak: the icon has to go back, which is a first change.
        val store = Store(sheetAnswered = false)
        val switcher = Switcher(StreakIcon.Excited)
        start(openFeed = false, appIcon = controller(store, switcher))
        waitUntil(timeoutMillis = 5_000) { has("appIconSheet") }
        snap("941_app_icon_sheet_in_app")
        assertEquals(emptyList(), switcher.sets, "nothing changed before the answer")

        onNodeWithTag("appIconOk").performClick()
        waitUntil(timeoutMillis = 5_000) { switcher.sets.isNotEmpty() }
        assertEquals(listOf(StreakIcon.Default), switcher.sets)
        assertTrue(store.sheetAnswered)
    }

    @Test
    fun turnOffInTheSheetKeepsTheIconAndSwitchesTheAutomaticChangeOff() = runComposeUiTest {
        val store = Store(sheetAnswered = false)
        val switcher = Switcher(StreakIcon.Excited)
        start(openFeed = false, appIcon = controller(store, switcher))
        waitUntil(timeoutMillis = 5_000) { has("appIconSheet") }
        onNodeWithTag("appIconOff").performClick()
        waitForIdle()
        assertEquals(false, store.auto)
        assertEquals(emptyList(), switcher.sets)
        assertEquals(StreakIcon.Excited, switcher.icon)
    }

    @Test
    fun theTestPanelIsOnlyThereWhenAskedForAndChangesTheIconAtOnce() = runComposeUiTest {
        val store = Store(sheetAnswered = true)
        val switcher = Switcher()
        start(openFeed = false, appIcon = controller(store, switcher), iconTestPanel = true)
        openProfilePage("Ayarlar", "Settings")
        waitUntil(timeoutMillis = 5_000) { has("iconTestPanel") || onAllNodes(androidx.compose.ui.test.hasScrollAction()).fetchSemanticsNodes().isNotEmpty() }
        onNode(androidx.compose.ui.test.hasScrollAction()).performScrollToNode(androidx.compose.ui.test.hasTestTag("iconTestApply"))
        snap("942_icon_test_panel")
        onNodeWithTag("iconTestStreak14").performClick()
        onNodeWithTag("iconTestApply").performClick()
        waitForIdle()
        assertEquals(StreakIcon.Motivated, switcher.icon)
    }

    @Test
    fun withoutTheTestToolsTheSettingsHaveNoPanel() = runComposeUiTest {
        start(openFeed = false, appIcon = controller(Store(sheetAnswered = true), Switcher()))
        openProfilePage("Ayarlar", "Settings")
        waitForIdle()
        assertTrue(!has("iconTestPanel"))
    }
}
