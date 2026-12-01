package com.mehmtcan.brainscroll

import androidx.compose.ui.window.ComposeUIViewController
import platform.Foundation.NSBundle

/**
 * The hidden test panel of the app icon is on only in a build made on purpose with `ICON_TEST_PANEL=YES` (Info.plist key
 * `BSIconTestPanel`, set by the "icon_test_panel" box of the iOS workflow). The version of the store is built with NO.
 */
private fun iconTestPanelOn(): Boolean = (NSBundle.mainBundle.objectForInfoDictionaryKey("BSIconTestPanel") as? String) == "YES"

fun MainViewController() = ComposeUIViewController { App(intro = true, iconTestPanel = iconTestPanelOn()) }
