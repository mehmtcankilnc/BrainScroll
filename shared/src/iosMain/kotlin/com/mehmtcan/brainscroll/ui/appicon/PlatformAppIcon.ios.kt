package com.mehmtcan.brainscroll.ui.appicon

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.mehmtcan.brainscroll.stats.StreakIcon
import platform.Foundation.NSError
import platform.UIKit.UIApplication
// These three belong to a category of UIApplication, so Kotlin/Native offers them as extensions that must be imported one by one.
import platform.UIKit.alternateIconName
import platform.UIKit.setAlternateIconName
import platform.UIKit.supportsAlternateIcons

@Composable
actual fun rememberPlatformAppIconSwitcher(): AppIconSwitcher? = remember { IosAppIconSwitcher() }.takeIf { it.supported }

/**
 * iOS changes the icon with `UIApplication.setAlternateIconName`, only while the app is in front, and the system shows its own small
 * box at every change (the app cannot hide it). The alternate icons are the `Icon<Name>` sets of the asset catalog, listed in the
 * `ASSETCATALOG_COMPILER_ALTERNATE_APPICON_NAMES` build setting; the plain mascot is the main icon (name null). Because of the box the
 * change is the player's choice: [autoByDefault] is false, so nothing changes until they turn it on or pick an icon themselves.
 */
class IosAppIconSwitcher : AppIconSwitcher {
    override val showsSystemNotice: Boolean = true
    override val autoByDefault: Boolean = false

    val supported: Boolean get() = UIApplication.sharedApplication.supportsAlternateIcons

    /** The icon asked for and not yet confirmed by the system (the name of the application updates when the change is done). */
    private var requested: StreakIcon? = null

    private fun nameOf(icon: StreakIcon): String? = if (icon == StreakIcon.Default) null else "Icon${icon.name}"

    override fun current(): StreakIcon {
        requested?.let { return it }
        val name = UIApplication.sharedApplication.alternateIconName ?: return StreakIcon.Default
        return StreakIcon.entries.firstOrNull { nameOf(it) == name } ?: StreakIcon.Default
    }

    override fun set(icon: StreakIcon) {
        if (current() == icon) return
        requested = icon
        UIApplication.sharedApplication.setAlternateIconName(nameOf(icon), { error: NSError? ->
            // Done (or refused, for example when the player leaves the app at once): the system's answer counts from here on.
            requested = null
            if (error != null) println("App icon change failed: ${error.localizedDescription}")
        })
    }
}
