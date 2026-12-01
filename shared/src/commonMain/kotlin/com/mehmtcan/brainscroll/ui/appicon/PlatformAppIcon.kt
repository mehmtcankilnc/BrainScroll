package com.mehmtcan.brainscroll.ui.appicon

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import com.mehmtcan.brainscroll.data.GameRepository
import com.mehmtcan.brainscroll.stats.StreakIcon

/**
 * The way to change the home screen icon on this device, or null where it cannot be changed (the desktop; iOS until its part is done):
 * the screens then leave the app icon page out.
 */
@Composable
expect fun rememberPlatformAppIconSwitcher(): AppIconSwitcher?

/** The controller of the app icon, or null where the icon cannot be changed. The app provides it; screens only look at its state. */
val LocalAppIcon = compositionLocalOf<AppIconController?> { null }

/** The app icon choices of the player, kept in the settings table of the app. */
fun GameRepository.appIconStore(autoByDefault: Boolean = true): AppIconStore = object : AppIconStore {
    override var auto: Boolean
        get() = appIconAuto(autoByDefault)
        set(value) = setAppIconAuto(value)

    override var chosen: StreakIcon?
        get() = appIconChosen()?.let { name -> StreakIcon.entries.firstOrNull { it.name == name } }
        set(value) = setAppIconChosen(value?.name)

    override var sheetAnswered: Boolean
        get() = appIconSheetAnswered()
        set(value) = setAppIconSheetAnswered(value)
}
