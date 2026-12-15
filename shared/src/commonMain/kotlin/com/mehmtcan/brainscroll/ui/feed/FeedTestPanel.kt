package com.mehmtcan.brainscroll.ui.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import com.mehmtcan.brainscroll.progress.RareWin
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.mehmtcan.brainscroll.ui.components.AppSwitch
import com.mehmtcan.brainscroll.ui.profile.GroupLabel
import com.mehmtcan.brainscroll.ui.profile.ProfileGroup
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.Spacing
import com.mehmtcan.brainscroll.ui.theme.textSoft

/** Switches for trying the feed by hand. Only used where the app is started with the test tools; they change nothing that is saved. */
object FeedTestFlags {
    /** Shows today's puzzle as not played in the strip of the feed, whatever the real state is. The real result is not touched. */
    var stripPending by mutableStateOf(false)

    /** Shows every badge as earned with all its steps (profile and the badge page); the real progress is not touched or saved. */
    var allBadges by mutableStateOf(false)

    /** For the store pictures: the steps each badge shows (1 bronze, 2 silver, 3 gold), every other badge not earned, and the badge worn. Nothing is saved. */
    var badgeTiers: Map<com.mehmtcan.brainscroll.progress.Badge, Int>? = null
    var badgeWorn: com.mehmtcan.brainscroll.progress.Badge? = null

    /** The next win is a rare one (the next variant each time); it switches itself off once used. */
    var nextWinRare by mutableStateOf(false)

    /** Which rare effect comes next when [nextWinRare] is on: they follow each other so one tap after another shows all four. */
    var nextRareIndex = 0

    /** A rare effect played right now over the whole app (set by the buttons of the panel); [previewToken] makes a second tap restart it. */
    var preview by mutableStateOf<RareWin?>(null)
    var previewToken by mutableStateOf(0)

    fun play(kind: RareWin) {
        preview = kind
        previewToken++
    }
}

private fun RareWin.testLabel() = when (this) {
    RareWin.GoldRain -> "Altın yağmuru"
    RareWin.Rainbow -> "Gökkuşağı topları"
    RareWin.Stars -> "Yıldız patlaması"
    RareWin.Fireworks -> "Havai fişek"
    RareWin.MascotParty -> "Maskot partisi"
}

/** The hidden test tools of the feed (settings, bottom, with the icon tools). Turkish only, on purpose: not for players. */
@Composable
fun FeedTestPanel(modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    Column(modifier.testTag("feedTestPanel"), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        GroupLabel("AKIŞ DENEME (YALNIZ TEST)")
        ProfileGroup("") {
            Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Column(Modifier.weight(1f)) {
                        BasicText("Bugünü oynanmamış say", style = type.body.copy(color = colors.textPrimary))
                        BasicText("Yalnız akıştaki şerit değişir; gerçek sonucun ve serin aynen kalır. Uygulama kapanınca sıfırlanır.", style = type.caption.copy(color = colors.textSoft))
                    }
                    AppSwitch(FeedTestFlags.stripPending, { FeedTestFlags.stripPending = it }, "Bugünü oynanmamış say", Modifier.testTag("feedTestStripPending"))
                }
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Column(Modifier.weight(1f)) {
                        BasicText("Bir sonraki kazanma nadir olsun", style = type.body.copy(color = colors.textPrimary))
                        BasicText("Sıradaki bulmacayı çözünce nadir efektlerden biri çıkar (her seferinde bir sonrakisi). Kullanılınca kendiliğinden kapanır.", style = type.caption.copy(color = colors.textSoft))
                    }
                    AppSwitch(FeedTestFlags.nextWinRare, { FeedTestFlags.nextWinRare = it }, "Bir sonraki kazanma nadir olsun", Modifier.testTag("feedTestNextRare"))
                }
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Column(Modifier.weight(1f)) {
                        BasicText("Tüm rozetler açık görünsün", style = type.body.copy(color = colors.textPrimary))
                        BasicText("Profilde ve rozetler sayfasında hepsi tüm kademeleriyle kazanılmış görünür; gerçek ilerlemen değişmez. Uygulama kapanınca sıfırlanır.", style = type.caption.copy(color = colors.textSoft))
                    }
                    AppSwitch(FeedTestFlags.allBadges, { FeedTestFlags.allBadges = it }, "Tüm rozetler açık görünsün", Modifier.testTag("feedTestAllBadges"))
                }
                com.mehmtcan.brainscroll.ui.reminder.LocalReminders.current?.let { reminders ->
                    Box(
                        Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.bgPage)
                            .clickable { reminders.showNow() }
                            .padding(horizontal = Spacing.lg)
                            .testTag("feedTestReminderNow"),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        BasicText("Hatırlatma bildirimini şimdi göster", style = type.body.copy(color = colors.textPrimary))
                    }
                }
                BasicText("Nadir efekti şimdi oynat", style = type.body.copy(color = colors.textPrimary))
                RareWin.entries.forEach { kind ->
                    Box(
                        Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.bgPage)
                            .clickable { FeedTestFlags.play(kind) }
                            .padding(horizontal = Spacing.lg)
                            .testTag("feedTestRare${kind.name}"),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        BasicText(kind.testLabel(), style = type.body.copy(color = colors.textPrimary))
                    }
                }
            }
        }
    }
}
