package com.mehmtcan.brainscroll.ui.appicon

import androidx.compose.runtime.Composable

/**
 * Not done on iOS yet (docs/decisions.md, "BrainScroll 1.1" F): it waits for the device trial and for the decision whether iOS changes the icon
 * by itself or after a tap of the player (the system shows a box at every change). Until then iOS has no app icon page.
 */
@Composable
actual fun rememberPlatformAppIconSwitcher(): AppIconSwitcher? = null
