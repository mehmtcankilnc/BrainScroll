package com.mehmtcan.brainscroll.ui.appicon

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.app_icon_at_risk
import brainscroll.shared.generated.resources.app_icon_broken
import brainscroll.shared.generated.resources.app_icon_default
import brainscroll.shared.generated.resources.app_icon_excited
import brainscroll.shared.generated.resources.app_icon_motivated
import brainscroll.shared.generated.resources.app_icon_strong
import brainscroll.shared.generated.resources.appicon_atrisk
import brainscroll.shared.generated.resources.appicon_broken
import brainscroll.shared.generated.resources.appicon_excited
import brainscroll.shared.generated.resources.appicon_motivated
import brainscroll.shared.generated.resources.appicon_normal
import brainscroll.shared.generated.resources.appicon_strong
import com.mehmtcan.brainscroll.stats.StreakIcon
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource

/** The picture of an app icon, 256 px (the real icons are 1024 px and live in the platform projects). */
internal fun StreakIcon.drawable(): DrawableResource = when (this) {
    StreakIcon.Default -> Res.drawable.appicon_normal
    StreakIcon.Excited -> Res.drawable.appicon_excited
    StreakIcon.Motivated -> Res.drawable.appicon_motivated
    StreakIcon.Strong -> Res.drawable.appicon_strong
    StreakIcon.AtRisk -> Res.drawable.appicon_atrisk
    StreakIcon.Broken -> Res.drawable.appicon_broken
}

/** The name of an icon, as the player reads it. */
internal fun StreakIcon.label(): StringResource = when (this) {
    StreakIcon.Default -> Res.string.app_icon_default
    StreakIcon.Excited -> Res.string.app_icon_excited
    StreakIcon.Motivated -> Res.string.app_icon_motivated
    StreakIcon.Strong -> Res.string.app_icon_strong
    StreakIcon.AtRisk -> Res.string.app_icon_at_risk
    StreakIcon.Broken -> Res.string.app_icon_broken
}

/** An app icon as it looks on a home screen: the picture with the rounded corners of an iOS icon. */
@Composable
internal fun AppIconThumb(icon: StreakIcon, size: Dp, modifier: Modifier = Modifier) {
    Image(painterResource(icon.drawable()), null, modifier.size(size).clip(RoundedCornerShape(size * 0.224f)))
}
