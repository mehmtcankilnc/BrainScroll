package com.mehmtcan.brainscroll.ui.share

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

/** Hands a piece of text to the system share menu (WhatsApp, Messages, ...). */
fun interface TextSharer {
    fun share(text: String)
}

/**
 * The native share menu of this device, or null where there is none (the desktop build): the screens then leave the share button
 * out and keep the copy buttons. The app provides the real one; tests provide a recording one.
 */
val LocalShareText = staticCompositionLocalOf<TextSharer?> { null }

/** The share menu of the platform: `Intent.ACTION_SEND` on Android, `UIActivityViewController` on iOS, nothing on the desktop. */
@Composable
expect fun rememberPlatformShare(): TextSharer?
