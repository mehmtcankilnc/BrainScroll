package com.mehmtcan.brainscroll.ui.reminder

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.qa_play
import brainscroll.shared.generated.resources.qa_play_sub
import brainscroll.shared.generated.resources.qa_remove
import brainscroll.shared.generated.resources.qa_remove_sub
import brainscroll.shared.generated.resources.qa_remove_sub_streak
import brainscroll.shared.generated.resources.reminder_back
import brainscroll.shared.generated.resources.reminder_plain
import brainscroll.shared.generated.resources.reminder_streak
import brainscroll.shared.generated.resources.reminder_title
import com.mehmtcan.brainscroll.data.GameRepository
import com.mehmtcan.brainscroll.data.ReminderTexts
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

/** The hour a reminder comes at until the player picks one. */
const val DEFAULT_REMINDER_HOUR = 19

/** The hours the player can pick from. */
val REMINDER_HOURS = listOf(9, 13, 18, 19, 20, 21)

/** One quick action of the app icon (what shows when the icon is pressed and held): a line and a smaller one under it. */
class QuickAction(val title: String, val subtitle: String)

/** What the platform needs to plan the reminders: when, what to say, and how today is going (iOS plans ahead, Android looks again when it comes). */
class ReminderPlan(val hour: Int, val texts: ReminderTexts, val doneToday: Boolean, val streak: Int)

/** The part of the daily reminder that belongs to the device: the permission, and showing a notification at the hour. */
interface ReminderPlatform {
    /** Whether the device lets the app show notifications now. */
    suspend fun permitted(): Boolean

    /** Asks the player (the system's own box, once); true when it is allowed. Where no question is needed it is true at once. */
    suspend fun requestPermission(): Boolean

    /**
     * Opens the phone's own settings of this app's notifications. The system's permission box is shown only once (iOS, and Android 13+
     * after two refusals), so after a "no" this is the only way to turn them on.
     */
    fun openSettings() {}

    /** Plans the reminders again from [plan] (what was planned before is dropped). */
    fun schedule(plan: ReminderPlan)

    fun cancel()

    /** Shows the reminder right now, as it will look when it comes (for the test tools). */
    fun showNow(texts: ReminderTexts, streak: Int) {}

    /** The two lines that show when the app icon is pressed and held (the second opens the app like the icon does). */
    fun setQuickActions(remove: QuickAction, play: QuickAction) {}
}

/** The platform's reminders, or null where there are none (the desktop). */
@Composable
expect fun rememberPlatformReminders(): ReminderPlatform?

val LocalReminders = compositionLocalOf<ReminderController?> { null }

/**
 * The daily reminder of the player: whether it is on, at what hour, whether they were asked. It keeps the choice in the settings table
 * and tells the platform to plan or drop the notifications; the screens only look at its state.
 */
class ReminderController(private val repository: GameRepository, private val platform: ReminderPlatform) {
    var enabled by mutableStateOf(repository.reminderOn())
        private set
    var hour by mutableStateOf(repository.reminderHour(DEFAULT_REMINDER_HOUR))
        private set
    var asked by mutableStateOf(repository.reminderAsked())
        private set
    private var last: Triple<ReminderTexts, Boolean, Int>? = null

    /** The card was shown: it is never shown again. */
    fun markAsked() {
        asked = true
        repository.setReminderAsked(true)
    }

    /** Turns the reminder on after the system's permission box; false (and nothing changes) when the player said no. */
    suspend fun enable(): Boolean {
        if (!platform.requestPermission()) return false
        enabled = true
        repository.setReminderOn(true)
        plan()
        return true
    }

    /** Opens the phone's notification settings of the app (after the system's box was refused it cannot be shown again). */
    fun openSettings() = platform.openSettings()

    fun disable() {
        enabled = false
        repository.setReminderOn(false)
        platform.cancel()
    }

    fun chooseHour(value: Int) {
        hour = value
        repository.setReminderHour(value)
        plan()
    }

    /** Called whenever the words or how today is going change: the plan is made again. */
    fun refresh(texts: ReminderTexts, doneToday: Boolean, streak: Int) {
        last = Triple(texts, doneToday, streak)
        repository.setReminderTexts(texts)
        if (enabled) plan()
    }

    /** The two lines of the app icon's long press, in the app language (the streak is in the first when there is one). */
    fun setQuickActions(remove: QuickAction, play: QuickAction) = platform.setQuickActions(remove, play)

    /** For the test tools: the reminder as it would come, now (the streak the player has). */
    fun showNow() {
        val (texts, _, streak) = last ?: return
        platform.showNow(texts, streak)
    }

    private fun plan() {
        val (texts, done, streak) = last ?: return
        platform.schedule(ReminderPlan(hour, texts, done, streak))
    }
}

/** The words of the reminder in the app language. */
@Composable
fun reminderTexts(): ReminderTexts = ReminderTexts(
    title = stringResource(Res.string.reminder_title),
    plain = stringArrayResource(Res.array.reminder_plain),
    streak = stringArrayResource(Res.array.reminder_streak),
    back = stringArrayResource(Res.array.reminder_back),
)

/** The lines of the long press on the app icon: the first one is the joke about removing the app (it knows the streak), the second invites to a puzzle. */
@Composable
fun quickActions(streak: Int): Pair<QuickAction, QuickAction> {
    val sub = if (streak > 0) stringResource(Res.string.qa_remove_sub_streak, streak) else stringResource(Res.string.qa_remove_sub)
    return QuickAction(stringResource(Res.string.qa_remove), sub) to QuickAction(stringResource(Res.string.qa_play), stringResource(Res.string.qa_play_sub))
}
