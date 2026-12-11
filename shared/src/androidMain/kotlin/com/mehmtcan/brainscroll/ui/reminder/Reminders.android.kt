package com.mehmtcan.brainscroll.ui.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.Worker
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.mehmtcan.brainscroll.data.DATABASE_FILE
import com.mehmtcan.brainscroll.data.GameRepository
import com.mehmtcan.brainscroll.data.ReminderTexts
import com.mehmtcan.brainscroll.db.BrainScrollDatabase
import com.mehmtcan.brainscroll.game.wordle.Mode
import com.mehmtcan.brainscroll.stats.DayStreaks
import com.mehmtcan.brainscroll.time.IstanbulDay
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

private const val WORK_NAME = "daily_reminder"
private const val CHANNEL_ID = "daily_reminder"
private const val NOTIFICATION_ID = 4101

/** How long after the chosen hour a late run (the phone was asleep) may still show the reminder; later than that it stays quiet. */
private const val LATE_HOURS = 3

@Composable
actual fun rememberPlatformReminders(): ReminderPlatform? {
    val context = LocalContext.current.applicationContext
    return remember(context) { AndroidReminders(context) }
}

/**
 * The activity gives this a way to ask for the notification permission (Android 13 and later: a box of the system; before that nothing
 * has to be asked). It is set by MainActivity, which owns the result callback.
 */
object NotificationPermission {
    @Volatile var request: (((Boolean) -> Unit) -> Unit)? = null
}

class AndroidReminders(private val context: Context) : ReminderPlatform {
    override suspend fun permitted(): Boolean = NotificationManagerCompat.from(context).areNotificationsEnabled()

    override suspend fun requestPermission(): Boolean {
        if (permitted()) return true
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
        val ask = NotificationPermission.request ?: return false
        return suspendCancellableCoroutine { cont -> ask { granted -> if (cont.isActive) cont.resume(granted) } }
    }

    override fun openSettings() {
        val intent = Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    override fun schedule(plan: ReminderPlan) {
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(millisUntil(plan.hour, System.currentTimeMillis()), TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    override fun showNow(texts: ReminderTexts, streak: Int) {
        showReminder(context, texts, streak, daysAway = 0, day = IstanbulDay.dayIndex(System.currentTimeMillis()))
    }

    override fun setQuickActions(remove: QuickAction, play: QuickAction) {
        // The long press on the icon: the same picture as the icon, and each line opens the app.
        val open = Intent(Intent.ACTION_MAIN).setClassName(context.packageName, "com.mehmtcan.brainscroll.MainActivity")
        fun shortcut(id: String, rank: Int, action: QuickAction) = ShortcutInfoCompat.Builder(context, id)
            .setShortLabel(action.title)
            .setLongLabel(action.title + "\n" + action.subtitle)
            .setIcon(IconCompat.createWithResource(context, context.applicationInfo.icon))
            .setIntent(open)
            .setRank(rank)
            .build()
        runCatching { ShortcutManagerCompat.setDynamicShortcuts(context, listOf(shortcut("remove", 0, remove), shortcut("play", 1, play))) }
    }

    override fun cancel() {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    companion object {
        /** Milliseconds from [now] to the next [hour]:00 of the device's clock. */
        internal fun millisUntil(hour: Int, now: Long): Long {
            val at = Calendar.getInstance().apply {
                timeInMillis = now
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= now) add(Calendar.DAY_OF_YEAR, 1)
            }
            return at.timeInMillis - now
        }
    }
}

/**
 * Shows the reminder while the app is closed: only when the daily puzzle of today is not finished yet, with the streak in the words when
 * there is one to lose. It looks at the history when it runs, so a puzzle finished after the reminder was planned stops it.
 */
class ReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val driver = AndroidSqliteDriver(BrainScrollDatabase.Schema, applicationContext, DATABASE_FILE)
        return try {
            val repository = GameRepository(BrainScrollDatabase(driver))
            if (repository.reminderOn() && !tooLate(repository.reminderHour(DEFAULT_REMINDER_HOUR))) {
                val days = repository.history().filter { it.mode == Mode.DAILY }.map { it.dayIndex }
                val today = IstanbulDay.dayIndex(System.currentTimeMillis())
                if (today !in days) {
                    val texts = repository.reminderTexts() ?: return Result.success()
                    val lastPlayed = repository.history().maxOfOrNull { IstanbulDay.dayIndex(it.finishedAt) }
                    showReminder(
                        applicationContext, texts, DayStreaks.compute(days, today, repository.cached()).current,
                        daysAway = lastPlayed?.let { (today - it).toInt() } ?: 0, day = today,
                    )
                }
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        } finally {
            driver.close()
        }
    }

    private fun tooLate(hour: Int): Boolean {
        val now = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return now < hour || now > hour + LATE_HOURS
    }
}

private fun showReminder(context: Context, texts: ReminderTexts, streak: Int, daysAway: Int, day: Long) {
    val manager = NotificationManagerCompat.from(context)
    if (!manager.areNotificationsEnabled()) return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(CHANNEL_ID, texts.title, NotificationManager.IMPORTANCE_DEFAULT)
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }
    val text = texts.pick(streak, daysAway, day)
    val open = context.packageManager.getLaunchIntentForPackage(context.packageName)
    val pending = PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    val icon = context.resources.getIdentifier("ic_stat_reminder", "drawable", context.packageName).takeIf { it != 0 } ?: context.applicationInfo.icon
    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(icon)
        // The picture of the app itself next to the text; the small white bell is only what the status bar needs.
        .setLargeIcon(androidx.core.content.ContextCompat.getDrawable(context, context.applicationInfo.icon)?.toBitmap(192, 192))
        .setColor(0xFF7ED957.toInt())
        .setContentTitle(texts.title)
        .setContentText(text)
        .setContentIntent(pending)
        .setAutoCancel(true)
        .build()
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
    ) manager.notify(NOTIFICATION_ID, notification)
}
