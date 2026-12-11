package com.mehmtcan.brainscroll.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.graphics.Color
import com.mehmtcan.brainscroll.ui.components.LocalPageXp
import com.mehmtcan.brainscroll.ui.components.PageXp
import com.mehmtcan.brainscroll.ui.components.ResultStatData
import com.mehmtcan.brainscroll.ui.components.ResultStats
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import kotlin.test.Test

/** The XP line of a result card: under the numbers when the puzzle has some, absent otherwise. */
@OptIn(ExperimentalTestApi::class)
class ResultXpUiTest {
    private val stats = listOf(ResultStatData("12", "moves", Color.White), ResultStatData("00:30", "time", Color.White))

    @Test
    fun showsTheXpUnderTheNumbers() = runComposeUiTest {
        setContent {
            BrainScrollTheme {
                CompositionLocalProvider(LocalPageXp provides PageXp(20, null)) { Box { ResultStats("summary", stats) } }
            }
        }
        onNodeWithTag("resultXp").assertIsDisplayed()
        onNode(hasTestTag("resultXp") and hasText("+20 XP", substring = true)).assertIsDisplayed()
    }

    @Test
    fun aLevelUpAddsTheNewLevel() = runComposeUiTest {
        setContent {
            BrainScrollTheme {
                CompositionLocalProvider(LocalPageXp provides PageXp(30, 21)) { Box { ResultStats("summary", stats) } }
            }
        }
        onNode(hasTestTag("resultXp") and hasText("21", substring = true)).assertIsDisplayed()
    }

    @Test
    fun noXpMeansNoLine() = runComposeUiTest {
        setContent { BrainScrollTheme { Box { ResultStats("summary", stats) } } }
        onNodeWithTag("resultXp").assertDoesNotExist()
    }
}
