package com.mehmtcan.brainscroll.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.mehmtcan.brainscroll.data.GameRepository
import com.mehmtcan.brainscroll.data.ReminderTexts
import com.mehmtcan.brainscroll.db.BrainScrollDatabase
import com.mehmtcan.brainscroll.ui.reminder.ReminderAsk
import com.mehmtcan.brainscroll.ui.reminder.ReminderController
import com.mehmtcan.brainscroll.ui.reminder.ReminderPlan
import com.mehmtcan.brainscroll.ui.reminder.ReminderPlatform
import com.mehmtcan.brainscroll.ui.reminder.ReminderRow
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** The daily reminder: the switch in the settings, the hour, and the one question after the first win. */
@OptIn(ExperimentalTestApi::class)
class ReminderUiTest {
    private class FakePlatform(var allow: Boolean = true) : ReminderPlatform {
        var plan: ReminderPlan? = null
        var cancelled = 0
        override suspend fun permitted() = allow
        override suspend fun requestPermission() = allow
        override fun schedule(plan: ReminderPlan) { this.plan = plan }
        override fun cancel() { cancelled++ }
        var settingsOpened = 0
        override fun openSettings() { settingsOpened++ }
    }

    private val texts = ReminderTexts("BrainScroll", listOf("body"), listOf("streak {n}"), listOf("back"))

    private fun repository(): GameRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        BrainScrollDatabase.Schema.create(driver)
        return GameRepository(BrainScrollDatabase(driver))
    }

    @Test
    fun theSwitchTurnsItOnAndPlansTheHour() = runComposeUiTest {
        val platform = FakePlatform()
        val controller = ReminderController(repository(), platform).also { it.refresh(texts, doneToday = false, streak = 3) }
        setContent { BrainScrollTheme { Box { ReminderRow(controller) } } }
        onNodeWithTag("reminderHour20").assertDoesNotExist()
        onNodeWithTag("reminderSwitch").performClick()
        waitUntil(timeoutMillis = 2_000) { controller.enabled }
        onNodeWithTag("reminderHour20").performClick()
        assertEquals(20, controller.hour)
        assertEquals(20, platform.plan?.hour)
        assertEquals(3, platform.plan?.streak)
        onNodeWithTag("reminderSwitch").performClick()
        waitUntil(timeoutMillis = 2_000) { !controller.enabled }
        assertEquals(1, platform.cancelled)
    }

    @Test
    fun aRefusedPermissionLeavesItOffAndSaysWhy() = runComposeUiTest {
        val platform = FakePlatform(allow = false)
        val controller = ReminderController(repository(), platform)
        setContent { BrainScrollTheme { Box { ReminderRow(controller) } } }
        onNodeWithTag("reminderSwitch").performClick()
        waitUntil(timeoutMillis = 2_000) { onAllNodes(androidx.compose.ui.test.hasTestTag("reminderDenied")).fetchSemanticsNodes().isNotEmpty() }
        assertFalse(controller.enabled)
        // The system's box is not shown twice, so the way back is a button to the phone's settings of the app.
        onNodeWithTag("reminderOpenSettings").performClick()
        assertEquals(1, platform.settingsOpened)
    }

    @Test
    fun theQuestionComesOnceAfterAWinAndAYesTurnsItOn() = runComposeUiTest {
        val controller = ReminderController(repository(), FakePlatform())
        setContent { BrainScrollTheme { Box { ReminderAsk(controller, won = true, pageId = "p1") } } }
        waitUntil(timeoutMillis = 6_000) { onAllNodes(androidx.compose.ui.test.hasTestTag("reminderYes")).fetchSemanticsNodes().isNotEmpty() }
        onNodeWithTag("reminderYes").assertIsDisplayed().performClick()
        waitUntil(timeoutMillis = 2_000) { controller.enabled }
        assertTrue(controller.asked)
    }

    @Test
    fun noQuestionWithoutAWinOrWhenAskedAlready() = runComposeUiTest {
        val asked = ReminderController(repository(), FakePlatform()).also { it.markAsked() }
        setContent { BrainScrollTheme { Box { ReminderAsk(asked, won = true, pageId = "p1") } } }
        mainClock.advanceTimeBy(5_000)
        onNodeWithTag("reminderYes").assertDoesNotExist()
    }
}
