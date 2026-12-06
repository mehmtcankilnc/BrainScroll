package com.mehmtcan.brainscroll.ui.appicon

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.mehmtcan.brainscroll.stats.StreakIcon

@Composable
actual fun rememberPlatformAppIconSwitcher(): AppIconSwitcher? {
    val context = LocalContext.current.applicationContext
    return remember(context) { AndroidAppIconSwitcher(context) }
}

/**
 * Android changes the icon with one `activity-alias` of MainActivity for each icon (see AndroidManifest.xml): the alias of the icon in
 * use is enabled, the others are not. Turning one on and the others off does not stop the app (DONT_KILL_APP). The new alias is turned
 * on first, so the launcher never has a moment without an entry of the app. Some launchers show the new picture a little late.
 */
class AndroidAppIconSwitcher(private val context: Context) : AppIconSwitcher {
    private val pm: PackageManager get() = context.packageManager

    private fun component(icon: StreakIcon) = ComponentName(context.packageName, "$ALIAS_PREFIX${icon.name}")

    /** An alias that was never switched uses what the manifest says: only the default one is on. */
    private fun isOn(icon: StreakIcon) = when (pm.getComponentEnabledSetting(component(icon))) {
        PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
        PackageManager.COMPONENT_ENABLED_STATE_DISABLED -> false
        else -> icon == StreakIcon.Default
    }

    private fun actual(): StreakIcon = StreakIcon.entries.firstOrNull { isOn(it) } ?: StreakIcon.Default

    /** The icon the screens show: a change that waits for the player to leave the app counts as done. */
    override fun current(): StreakIcon = AppIconDeferral.pending ?: actual()

    /**
     * While the app is open the change only waits ([AppIconDeferral]): turning off the alias the open screen was started from makes
     * Android close the app, which threw the player out of it. It is made when the app goes to the background.
     */
    override fun set(icon: StreakIcon) {
        if (AppIconDeferral.foreground) {
            AppIconDeferral.pending = icon.takeIf { it != actual() }
            return
        }
        AppIconDeferral.pending = null
        apply(icon)
    }

    internal fun apply(icon: StreakIcon) {
        if (isOn(icon) && StreakIcon.entries.none { it != icon && isOn(it) }) return
        pm.setComponentEnabledSetting(component(icon), PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP)
        for (other in StreakIcon.entries) {
            if (other != icon && isOn(other)) {
                pm.setComponentEnabledSetting(component(other), PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
            }
        }
    }

    internal companion object {
        /** The names of the aliases: the package of the app and "Icon" plus the name of the icon (`IconDefault`, `IconExcited`, ...). */
        private const val ALIAS_PREFIX = "com.mehmtcan.brainscroll.Icon"
    }
}

/**
 * Keeps an icon change back while the app is on the screen. The app tells it when it is open ([foreground]) and when it goes to the
 * background ([flush]), which is when the waiting change is made.
 */
object AppIconDeferral {
    @Volatile var foreground = false
    @Volatile internal var pending: StreakIcon? = null

    /** Makes the change that was waiting, if any. Call it when the app leaves the screen. */
    fun flush(context: Context) {
        val icon = pending ?: return
        pending = null
        AndroidAppIconSwitcher(context.applicationContext).apply(icon)
    }
}
