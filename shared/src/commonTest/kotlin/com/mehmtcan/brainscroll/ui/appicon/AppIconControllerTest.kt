package com.mehmtcan.brainscroll.ui.appicon

import com.mehmtcan.brainscroll.stats.StreakIcon
import com.mehmtcan.brainscroll.time.IstanbulDay
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class AppIconControllerTest {
    private class Store(override var auto: Boolean = true, override var chosen: StreakIcon? = null, override var sheetAnswered: Boolean = false) : AppIconStore

    private class Switcher(var icon: StreakIcon = StreakIcon.Default, override val showsSystemNotice: Boolean = true) : AppIconSwitcher {
        val sets = mutableListOf<StreakIcon>()
        override fun current() = icon
        override fun set(icon: StreakIcon) { this.icon = icon; sets += icon }
    }

    private val day = 20_000L
    private var now = IstanbulDay.startOfDay(day) + 9 * 3_600_000L // 09:00

    private fun controller(store: Store, switcher: Switcher) = AppIconController(store, switcher, nowMillis = { now })

    private fun run(length: Int, lastDay: Long = day - 1) = (lastDay - length + 1..lastDay).toList()

    @Test
    fun onIosNothingChangesUntilThePlayerTurnsTheSwitchOn() {
        // iOS starts with the automatic change off (the system box follows every change), so no sheet is needed either.
        val store = Store(auto = false); val switcher = Switcher(); val c = controller(store, switcher)
        c.refresh(run(6), isPro = false)
        assertEquals(emptyList(), switcher.sets)
        assertNull(c.state.value.pending)

        c.setAuto(true)
        assertEquals(listOf(StreakIcon.Excited), switcher.sets)
        assertNull(c.state.value.pending, "turning the switch on is the player's own act: no sheet")
        assertEquals(true, store.auto)
    }

    @Test
    fun theFirstAutomaticChangeWaitsForTheSheetAndOkLetsItGo() {
        val store = Store(); val switcher = Switcher(); val c = controller(store, switcher)
        c.refresh(run(6), isPro = false)
        assertEquals(emptyList(), switcher.sets, "nothing changed before the player has seen the explanation")
        val pending = assertNotNull(c.state.value.pending)
        assertEquals(StreakIcon.Default, pending.from); assertEquals(StreakIcon.Excited, pending.to)

        c.confirmPending()
        assertEquals(listOf(StreakIcon.Excited), switcher.sets)
        assertNull(c.state.value.pending)
        assertEquals(true, store.sheetAnswered)

        // The next change needs no sheet.
        c.refresh(run(15), isPro = false)
        assertEquals(listOf(StreakIcon.Excited, StreakIcon.Motivated), switcher.sets)
    }

    @Test
    fun turnOffStopsTheAutomaticChangeAndChangesNothing() {
        val store = Store(); val switcher = Switcher(); val c = controller(store, switcher)
        c.refresh(run(6), isPro = false)
        c.declinePending()
        assertEquals(false, store.auto)
        assertEquals(emptyList(), switcher.sets)
        assertEquals(StreakIcon.Default, switcher.icon)
        // Later refreshes keep the picked (here: default) icon even with a big streak.
        c.refresh(run(40), isPro = false)
        assertEquals(emptyList(), switcher.sets)
    }

    @Test
    fun anUpdatedPlayerWithAnOldStreakGetsTheSheetFirstToo() {
        val store = Store(); val switcher = Switcher(); val c = controller(store, switcher)
        c.refresh(run(35), isPro = false)
        assertEquals(StreakIcon.Strong, c.state.value.pending?.to)
    }

    @Test
    fun theIconIsNotTouchedWhenItIsAlreadyRight() {
        val store = Store(sheetAnswered = true); val switcher = Switcher(StreakIcon.Excited); val c = controller(store, switcher)
        c.refresh(run(6), isPro = false)
        c.refresh(run(7), isPro = false)
        assertEquals(emptyList(), switcher.sets)
    }

    @Test
    fun pickingAnIconIsOneTapAndTurnsTheAutomaticChangeOff() {
        val store = Store(sheetAnswered = true); val switcher = Switcher(StreakIcon.Motivated); val c = controller(store, switcher)
        c.refresh(run(16), isPro = false) // best 16: excited and motivated are unlocked
        c.choose(StreakIcon.Excited)
        assertEquals(listOf(StreakIcon.Excited), switcher.sets)
        assertEquals(false, store.auto)
        assertEquals(StreakIcon.Excited, c.state.value.chosen)
    }

    @Test
    fun aLockedIconCannotBePickedAndTheDangerIconsCannotEither() {
        val store = Store(sheetAnswered = true); val switcher = Switcher(StreakIcon.Motivated); val c = controller(store, switcher)
        c.refresh(run(16), isPro = false)
        c.choose(StreakIcon.Strong)
        c.choose(StreakIcon.AtRisk)
        c.choose(StreakIcon.Broken)
        assertEquals(emptyList(), switcher.sets)
        assertEquals(true, store.auto, "a refused pick changes nothing")
    }

    @Test
    fun theBestStreakUnlocksForGoodEvenAfterTheStreakBroke() {
        val store = Store(auto = false, chosen = StreakIcon.Strong, sheetAnswered = true); val switcher = Switcher(StreakIcon.Strong)
        val c = controller(store, switcher)
        // 31 days, then a long break: the streak is 0 now, but the best streak was 31.
        c.refresh(run(31, lastDay = day - 20), isPro = false)
        assertEquals(31, c.state.value.best)
        assertEquals(emptyList(), switcher.sets, "the strong icon stays for a player who picked it")
    }

    @Test
    fun turningTheSwitchOnAgainFollowsTheStreakWithoutASheet() {
        val store = Store(auto = false, chosen = StreakIcon.Default, sheetAnswered = true); val switcher = Switcher(StreakIcon.Default)
        val c = controller(store, switcher)
        c.refresh(run(20), isPro = false)
        assertEquals(emptyList(), switcher.sets)
        c.setAuto(true)
        assertEquals(listOf(StreakIcon.Motivated), switcher.sets)
        assertNull(c.state.value.pending)
    }

    @Test
    fun inTheEveningWithAStreakTheDangerIconComesAndGoesBackAfterThePuzzle() {
        val store = Store(sheetAnswered = true); val switcher = Switcher(StreakIcon.Excited); val c = controller(store, switcher)
        now = IstanbulDay.startOfDay(day) + 19 * 3_600_000L
        c.refresh(run(8), isPro = false)
        assertEquals(StreakIcon.AtRisk, switcher.icon)
        c.refresh(run(9, lastDay = day), isPro = false) // today's puzzle is finished
        assertEquals(StreakIcon.Excited, switcher.icon)
    }

    @Test
    fun theTestPanelScenariosShowEveryIcon() {
        val store = Store(sheetAnswered = true); val switcher = Switcher(); val c = controller(store, switcher)
        fun show(s: IconScenario) = c.applyScenario(s, emptyList(), false).let { switcher.icon }
        assertEquals(StreakIcon.Excited, show(IconScenario(streak = 5, playedToday = true, missedDay = false, evening = false)))
        assertEquals(StreakIcon.Motivated, show(IconScenario(14, playedToday = true, missedDay = false, evening = false)))
        assertEquals(StreakIcon.Strong, show(IconScenario(30, playedToday = true, missedDay = false, evening = false)))
        assertEquals(StreakIcon.AtRisk, show(IconScenario(8, playedToday = false, missedDay = false, evening = true)))
        assertEquals(StreakIcon.Broken, show(IconScenario(10, playedToday = false, missedDay = true, evening = false)))
        assertEquals(StreakIcon.Default, show(IconScenario(0, playedToday = false, missedDay = false, evening = true)))
        // Back to the real data: no days, so the plain icon.
        c.applyScenario(null, emptyList(), false)
        assertEquals(StreakIcon.Default, switcher.icon)
    }

    @Test
    fun resetSheetAsksAgainOnTheNextChange() {
        val store = Store(sheetAnswered = true); val switcher = Switcher(); val c = controller(store, switcher)
        c.resetSheet(run(6), isPro = false)
        assertNotNull(c.state.value.pending, "the sheet is due again")
        assertEquals(emptyList(), switcher.sets)
    }
}
