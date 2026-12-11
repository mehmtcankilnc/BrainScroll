package com.mehmtcan.brainscroll

import android.Manifest
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.mehmtcan.brainscroll.account.CurrentActivity
import com.mehmtcan.brainscroll.account.DeepLinkInbox
import com.mehmtcan.brainscroll.ui.appicon.AppIconDeferral
import com.mehmtcan.brainscroll.ui.appicon.runAppIconWorkNow
import com.mehmtcan.brainscroll.ui.appicon.scheduleAppIconWork
import com.mehmtcan.brainscroll.ui.reminder.NotificationPermission

class MainActivity : ComponentActivity() {
    /** Whoever asked for the notification permission is waiting for the answer here. */
    private var notificationAnswer: ((Boolean) -> Unit)? = null
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationAnswer?.invoke(granted)
        notificationAnswer = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // The app is dark-only for now, so force dark system bars (light icons)
        // instead of following the device's light/dark mode.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        CurrentActivity.set(this)
        NotificationPermission.request = { answer ->
            notificationAnswer = answer
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        AppIconDeferral.foreground = true

        // Only on a real start. After a rotation the same intent is still here, and a login code works once.
        if (savedInstanceState == null) deliverLoginLink(intent)

        // The background job that keeps the app icon right while the app is closed.
        scheduleAppIconWork(applicationContext)
        val debuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        setContent {
            App(
                intro = savedInstanceState == null,
                iconTestPanel = debuggable || BuildConfig.ICON_TEST_PANEL,
                runIconWorkNow = { runAppIconWorkNow(applicationContext) },
            )
        }
    }

    override fun onStart() {
        super.onStart()
        AppIconDeferral.foreground = true
    }

    override fun onStop() {
        // An icon change waits until the app is out of sight: making it while the screen is open closes the app.
        AppIconDeferral.foreground = false
        if (!isChangingConfigurations) AppIconDeferral.flush(applicationContext)
        super.onStop()
    }

    override fun onDestroy() {
        if (CurrentActivity.get() === this) CurrentActivity.set(null)
        NotificationPermission.request = null
        super.onDestroy()
    }

    // singleTop: the browser brings the player back through the login link into the running activity.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        deliverLoginLink(intent)
    }

    private fun deliverLoginLink(intent: Intent?) {
        intent?.dataString?.let(DeepLinkInbox::deliver)
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}