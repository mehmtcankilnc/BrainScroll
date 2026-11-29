package com.mehmtcan.brainscroll.ui.share

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGRectMake
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController
import platform.UIKit.popoverPresentationController

/** The iOS share sheet (`UIActivityViewController`), shown over whatever screen is on top. */
@Composable
actual fun rememberPlatformShare(): TextSharer? = remember { TextSharer { text -> presentShareSheet(text) } }

@OptIn(ExperimentalForeignApi::class)
private fun presentShareSheet(text: String) {
    var top: UIViewController = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return
    while (true) top = top.presentedViewController ?: break
    val sheet = UIActivityViewController(activityItems = listOf(text), applicationActivities = null)
    // On an iPad the sheet is a popover and needs somewhere to point at: the middle of the screen.
    sheet.popoverPresentationController?.let { popover ->
        popover.sourceView = top.view
        popover.sourceRect = top.view.bounds.useContents { CGRectMake(size.width / 2.0, size.height / 2.0, 0.0, 0.0) }
    }
    top.presentViewController(sheet, animated = true, completion = null)
}
