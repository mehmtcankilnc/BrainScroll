package com.mehmtcan.brainscroll.ui.appicon

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

private const val WORK_NAME = "app_icon"

/** Starts the hourly background job that keeps the app icon right (kept as it is when it is already scheduled). Call it when the app starts. */
fun scheduleAppIconWork(context: Context) {
    WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
        WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, PeriodicWorkRequestBuilder<AppIconWorker>(1, TimeUnit.HOURS).build(),
    )
}

/** Runs the same job once, now: for the test panel. */
fun runAppIconWorkNow(context: Context) {
    WorkManager.getInstance(context.applicationContext).enqueue(OneTimeWorkRequestBuilder<AppIconWorker>().build())
}
