package com.mehmtcan.brainscroll.ui.share

import androidx.compose.runtime.Composable

/** The desktop build has no share menu; the copy buttons stay. */
@Composable
actual fun rememberPlatformShare(): TextSharer? = null
