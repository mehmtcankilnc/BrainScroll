package com.mehmtcan.brainscroll.ui.appicon

import com.mehmtcan.brainscroll.stats.DayStreaks
import com.mehmtcan.brainscroll.stats.StreakIcon
import com.mehmtcan.brainscroll.time.IstanbulDay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** The app icon of the phone: what is on the home screen now, and how to change it. One implementation per platform. */
interface AppIconSwitcher {
    /** The icon on the home screen right now. */
    fun current(): StreakIcon

    /** Puts [icon] on the home screen. On iOS the system shows its own small box about it, on Android nothing is shown. */
    fun set(icon: StreakIcon)

    /** True on iOS: the system box follows every change, so the first change is explained in a sheet first. */
    val showsSystemNotice: Boolean get() = false

    /**
     * Whether the icon follows the streak from the first start. False on iOS: every change shows a system box, so the change starts only
     * when the player turns it on (Settings > App icon), after reading what it is.
     */
    val autoByDefault: Boolean get() = true
}

/** What the controller keeps between runs (the settings table of the app). */
interface AppIconStore {
    /** The icon follows the streak by itself. On until the player turns it off. */
    var auto: Boolean

    /** The icon the player picked by hand. */
    var chosen: StreakIcon?

    /** The sheet that explains the automatic change has been answered once. */
    var sheetAnswered: Boolean
}

/**
 * A made-up streak for the hidden test panel: [streak] days in a row, [playedToday], a [missedDay] that no freeze covers (the streak
 * is then gone: the "streak lost" icon), and the [evening]. Days and clock are made relative to the real today.
 */
data class IconScenario(val streak: Int, val playedToday: Boolean, val missedDay: Boolean, val evening: Boolean) {
    internal fun days(today: Long): List<Long> {
        if (streak <= 0) return emptyList()
        val last = when {
            missedDay -> today - 2
            playedToday -> today
            else -> today - 1
        }
        return (last - streak + 1..last).toList()
    }

    internal fun nowMillis(today: Long) = IstanbulDay.startOfDay(today) + (if (evening) 19 else 9) * 3_600_000L
}

/** What the screens show. */
data class AppIconState(
    val active: StreakIcon,
    val auto: Boolean,
    val chosen: StreakIcon,
    /** The best streak ever: it unlocks the 5, 14 and 30 day icons for good. */
    val best: Int,
    /** The first automatic change is waiting for the player's answer to the explaining sheet. Nothing has changed on the phone yet. */
    val pending: Pending? = null,
) {
    data class Pending(val from: StreakIcon, val to: StreakIcon)
}

/**
 * Decides which icon is on the home screen and changes it (docs/decisions.md, "BrainScroll 1.1" F). Automatic (the default): the icon of
 * [StreakIcon.forPlayer]. Manual: the icon the player picked, if the best streak has unlocked it. The first automatic change is held
 * back until the player has answered the explaining sheet (OK: it goes on; Turn off: the automatic change is off and nothing changes).
 * The pick of the player is a tap of their own, so it changes the icon at once and needs no sheet.
 *
 * Call [refresh] when the app opens and after a daily puzzle is finished. It never changes the icon when it is already right.
 */
class AppIconController(
    private val store: AppIconStore,
    private val switcher: AppIconSwitcher,
    private val nowMillis: () -> Long,
) {
    private val _state = MutableStateFlow(snapshot(best = 0, pending = null))
    val state: StateFlow<AppIconState> = _state

    /** iOS shows a box of its own at every change: the sheet then says so. */
    val showsSystemNotice: Boolean get() = switcher.showsSystemNotice

    private var days: Collection<Long> = emptyList()
    private var pro = false

    /** Set by the hidden test panel: the controller then ignores the real streak and the real clock until it is cleared. */
    private var scenario: IconScenario? = null

    private fun snapshot(best: Int, pending: AppIconState.Pending?) = AppIconState(
        active = switcher.current(),
        auto = store.auto,
        chosen = store.chosen ?: StreakIcon.Default,
        best = best,
        pending = pending,
    )

    /** The icons a player may pick by hand, and the best streak that unlocks each one for good. */
    private fun unlocked(icon: StreakIcon, best: Int) = when (icon) {
        StreakIcon.Default -> true
        StreakIcon.Excited -> best >= StreakIcon.EXCITED_AT
        StreakIcon.Motivated -> best >= StreakIcon.MOTIVATED_AT
        StreakIcon.Strong -> best >= StreakIcon.STRONG_AT
        else -> false // "in danger" and "streak lost" only come by themselves
    }

    /** Looks at the streak now and, if the icon is not the right one, changes it (or holds the first change back for the sheet). */
    fun refresh(finishedDays: Collection<Long>, isPro: Boolean) {
        val realToday = IstanbulDay.dayIndex(nowMillis())
        val made = scenario
        days = made?.days(realToday) ?: finishedDays
        pro = isPro
        val now = made?.nowMillis(realToday) ?: nowMillis()
        val today = IstanbulDay.dayIndex(now)
        val best = DayStreaks.compute(days, today, pro).best
        val desired = if (store.auto) {
            StreakIcon.forPlayer(days, now, pro)
        } else {
            (store.chosen ?: StreakIcon.Default).takeIf { unlocked(it, best) } ?: StreakIcon.Default
        }
        val current = switcher.current()
        if (desired == current) {
            _state.value = snapshot(best, pending = null)
            return
        }
        // The first automatic change is explained before it happens.
        if (store.auto && !store.sheetAnswered) {
            _state.value = snapshot(best, pending = AppIconState.Pending(from = current, to = desired))
            return
        }
        switcher.set(desired)
        _state.value = snapshot(best, pending = null)
    }

    /** The test panel: look at a made-up streak and change the icon at once (the automatic change must be on). */
    fun applyScenario(made: IconScenario?, finishedDays: Collection<Long>, isPro: Boolean) {
        scenario = made
        refresh(finishedDays, isPro)
    }

    /** The test panel: show the explaining sheet again, as on a first change. */
    fun resetSheet(finishedDays: Collection<Long>, isPro: Boolean) {
        store.sheetAnswered = false
        store.auto = true
        refresh(finishedDays, isPro)
    }

    /** "OK" on the sheet: the change goes on and the sheet is not shown again. */
    fun confirmPending() {
        store.sheetAnswered = true
        refresh(days, pro)
    }

    /** "Turn off" on the sheet: no automatic change, nothing changes now. */
    fun declinePending() {
        store.sheetAnswered = true
        store.auto = false
        store.chosen = switcher.current().takeIf { it == StreakIcon.Default || it == StreakIcon.Excited || it == StreakIcon.Motivated || it == StreakIcon.Strong }
        // Nothing is changed now: the icon on the phone stays as it is until the player picks another one.
        _state.value = snapshot(_state.value.best, pending = null)
    }

    /** The switch on the settings page. Turning it on is the player's own act, so no sheet is needed. */
    fun setAuto(on: Boolean) {
        store.auto = on
        if (on) store.sheetAnswered = true
        refresh(days, pro)
    }

    /** A pick from the list: the player's own tap, so the icon changes at once and the automatic change is off. A locked icon does nothing. */
    fun choose(icon: StreakIcon) {
        val best = _state.value.best
        if (!unlocked(icon, best)) return
        store.auto = false
        store.chosen = icon
        refresh(days, pro)
    }
}
