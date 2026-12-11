package com.mehmtcan.brainscroll.ui.reminder

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate
import platform.Foundation.NSURL
import platform.Foundation.timeIntervalSince1970
import com.mehmtcan.brainscroll.data.ReminderTexts
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UIKit.UIApplicationShortcutItem
import platform.UIKit.shortcutItems
import platform.UIKit.setShortcutItems
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter

private const val DAYS_AHEAD = 7
private const val ID_PREFIX = "daily_reminder_"
private const val TEST_ID = "daily_reminder_test"

@Composable
actual fun rememberPlatformReminders(): ReminderPlatform? = remember { IosReminders() }

/**
 * iOS cannot run code at the hour while the app is closed, so the next [DAYS_AHEAD] days are planned as local notifications each time
 * the app looks at the reminder (every start, and every change of the day's state). Today is left out when the daily puzzle is done or
 * the hour has passed. Only the first one that can still come carries the streak: a streak that is missed once is gone for the days after.
 */
class IosReminders : ReminderPlatform {
    private val center get() = UNUserNotificationCenter.currentNotificationCenter()

    override suspend fun permitted(): Boolean = suspendCancellableCoroutine { cont ->
        center.getNotificationSettingsWithCompletionHandler { settings ->
            val status = settings?.authorizationStatus
            if (cont.isActive) cont.resume(status == UNAuthorizationStatusAuthorized || status == UNAuthorizationStatusProvisional)
        }
    }

    override suspend fun requestPermission(): Boolean = suspendCancellableCoroutine { cont ->
        center.requestAuthorizationWithOptions(UNAuthorizationOptionAlert or UNAuthorizationOptionSound) { granted, _ ->
            if (cont.isActive) cont.resume(granted)
        }
    }

    override fun openSettings() {
        val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return
        UIApplication.sharedApplication.openURL(url, options = emptyMap<Any?, Any>(), completionHandler = null)
    }

    override fun schedule(plan: ReminderPlan) {
        cancel()
        val calendar = NSCalendar.currentCalendar
        val now = NSDate()
        var sent = 0
        for (offset in 0 until DAYS_AHEAD) {
            if (offset == 0 && plan.doneToday) continue
            val day = calendar.dateByAddingUnit(NSCalendarUnitDay, offset.toLong(), now, 0u) ?: continue
            val at = calendar.components(NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay, fromDate = day)
            at.hour = plan.hour.toLong()
            at.minute = 0
            val moment = calendar.dateFromComponents(at) ?: continue
            if (moment.timeIntervalSince1970 <= now.timeIntervalSince1970) continue
            val content = UNMutableNotificationContent().apply {
                setTitle(plan.texts.title)
                // The first one that can still come talks about the streak; a day missed ends it, and after two the player is "away".
                val dayNumber = (moment.timeIntervalSince1970 / 86_400.0).toLong()
                setBody(plan.texts.pick(streak = if (sent == 0) plan.streak else 0, daysAway = if (sent >= 2) ReminderTexts.AWAY_DAYS else 0, day = dayNumber))
                setSound(UNNotificationSound.defaultSound)
            }
            sent++
            val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(at, repeats = false)
            center.addNotificationRequest(UNNotificationRequest.requestWithIdentifier("$ID_PREFIX$offset", content, trigger), withCompletionHandler = null)
        }
    }

    override fun showNow(texts: ReminderTexts, streak: Int) {
        val content = UNMutableNotificationContent().apply {
            setTitle(texts.title)
            setBody(texts.pick(streak, daysAway = 0, day = (NSDate().timeIntervalSince1970 / 86_400.0).toLong()))
            setSound(UNNotificationSound.defaultSound)
        }
        // Comes a few seconds later; the app's notification delegate (iOSApp.swift) lets this one show as a banner even while the app is
        // in front. The permission is asked first (no box when it is already given) so the test never fails silently.
        val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(3.0, repeats = false)
        center.requestAuthorizationWithOptions(UNAuthorizationOptionAlert or UNAuthorizationOptionSound) { granted, _ ->
            if (granted) center.addNotificationRequest(UNNotificationRequest.requestWithIdentifier(TEST_ID, content, trigger), withCompletionHandler = null)
        }
    }

    override fun setQuickActions(remove: QuickAction, play: QuickAction) {
        // The lines of the long press on the icon, over the usual ones (the joke about removing the app, then an invitation to play).
        // Both just open the app.
        UIApplication.sharedApplication.shortcutItems = listOf(
            UIApplicationShortcutItem("remove", remove.title, remove.subtitle, null, null),
            UIApplicationShortcutItem("play", play.title, play.subtitle, null, null),
        )
    }

    override fun cancel() {
        center.removePendingNotificationRequestsWithIdentifiers((0 until DAYS_AHEAD).map { "$ID_PREFIX$it" })
    }
}
