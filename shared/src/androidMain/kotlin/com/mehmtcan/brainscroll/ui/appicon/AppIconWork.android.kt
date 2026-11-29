package com.mehmtcan.brainscroll.ui.appicon

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.mehmtcan.brainscroll.data.DATABASE_FILE
import com.mehmtcan.brainscroll.data.GameRepository
import com.mehmtcan.brainscroll.db.BrainScrollDatabase
import com.mehmtcan.brainscroll.game.wordle.Mode

/**
 * Keeps the icon right while the app is closed (the evening "in danger" icon, the midnight "streak lost" one, the way back after a
 * puzzle is finished). It looks at the streak the way the open app does ([AppIconController.refresh]); the first change still waits for
 * the player's answer to the explaining sheet, so a background run never changes the icon before the player has seen it.
 */
class AppIconWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val driver = AndroidSqliteDriver(BrainScrollDatabase.Schema, applicationContext, DATABASE_FILE)
        return try {
            val repository = GameRepository(BrainScrollDatabase(driver))
            val controller = AppIconController(repository.appIconStore(), AndroidAppIconSwitcher(applicationContext)) { System.currentTimeMillis() }
            controller.refresh(repository.history().filter { it.mode == Mode.DAILY }.map { it.dayIndex }, repository.cached())
            Result.success()
        } catch (e: Exception) {
            // The database may be busy while the app writes to it: try again later.
            Result.retry()
        } finally {
            driver.close()
        }
    }
}
