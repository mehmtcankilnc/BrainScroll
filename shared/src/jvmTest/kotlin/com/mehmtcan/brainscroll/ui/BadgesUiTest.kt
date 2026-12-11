package com.mehmtcan.brainscroll.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.badge_wins_hidden
import brainscroll.shared.generated.resources.badge_wins_name
import brainscroll.shared.generated.resources.badge_streak_name
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.mehmtcan.brainscroll.progress.Badge
import com.mehmtcan.brainscroll.progress.BadgeProgress
import com.mehmtcan.brainscroll.ui.feed.ProgressState
import com.mehmtcan.brainscroll.ui.profile.BadgesPage
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import kotlin.test.Test
import kotlin.test.assertEquals

/** The badge page: an earned badge shows its real name, one that is not earned only its hidden name. */
@OptIn(ExperimentalTestApi::class)
class BadgesUiTest {

    @Test
    fun lockedBadgesStayUnderTheirHiddenNames() = runComposeUiTest {
        var worn: Badge? = null
        val progress = ProgressState(
            badges = Badge.entries.associateWith { if (it == Badge.Streak) BadgeProgress(7, listOf(7, 30, 100)) else BadgeProgress(0, listOf(5, 10)) },
        )
        setContent { BrainScrollTheme { Box(Modifier.fillMaxSize()) { BadgesPage(progress, onWear = { worn = it }) } } }
        fun shows(tag: String, text: String) = onNode(hasTestTag(tag) and hasText(text, substring = true))
        val real = runBlocking { getString(Res.string.badge_streak_name) }
        val lockedReal = runBlocking { getString(Res.string.badge_wins_name) }
        val lockedHidden = runBlocking { getString(Res.string.badge_wins_hidden) }
        shows("badge_streak", real).assertIsDisplayed()
        // Not earned: the hidden name, never the real one.
        shows("badge_wins", lockedHidden).assertIsDisplayed()
        onNode(hasTestTag("badge_wins") and hasText(lockedReal, substring = true)).assertDoesNotExist()

        // A tap opens the card: the real name for an earned badge, the hidden one for a badge not earned yet (never the real one).
        onNodeWithTag("badge_streak").performClick()
        onNodeWithTag("badgeSheet").assertIsDisplayed()
        onNode(hasTestTag("badgeSheetName") and hasText(real, substring = true), useUnmergedTree = true).assertIsDisplayed()
        onNodeWithTag("badgeSheetProgress", useUnmergedTree = true).assertIsDisplayed()
        onNodeWithTag("badgeWear", useUnmergedTree = true).performClick()
        assertEquals(Badge.Streak, worn)
        waitForIdle()
        onNodeWithTag("badge_wins").performClick()
        onNode(hasTestTag("badgeSheetName") and hasText(lockedHidden, substring = true), useUnmergedTree = true).assertIsDisplayed()
        onNode(hasTestTag("badgeSheetName") and hasText(lockedReal, substring = true), useUnmergedTree = true).assertDoesNotExist()
        // Nothing to wear for a badge that is not earned.
        onNodeWithTag("badgeWear", useUnmergedTree = true).assertDoesNotExist()
    }
}
