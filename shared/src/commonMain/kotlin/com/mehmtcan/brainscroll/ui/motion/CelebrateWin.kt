package com.mehmtcan.brainscroll.ui.motion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.mehmtcan.brainscroll.game.PageSnapshot
import com.mehmtcan.brainscroll.progress.RareWin
import com.mehmtcan.brainscroll.progress.rollRareWin
import com.mehmtcan.brainscroll.ui.feed.FeedTestFlags
import com.mehmtcan.brainscroll.ui.theme.world
import kotlinx.coroutines.delay

private const val CONFETTI_MILLIS = 2_300L
private const val SCROLL_LOCK_CAP_MILLIS = 1_500L

/**
 * Throws confetti once when [current] is won while it is on screen and its page has finished showing the win (see
 * [WinSignal]): not for a puzzle that is shown again already won (restored, scrolled back to). Put it over the page; it draws nothing otherwise and never takes touches.
 */
@Composable
fun CelebrateWin(current: PageSnapshot, signal: WinSignal? = LocalWinSignal.current, onRare: (RareWin) -> Unit = {}) {
    val reduce = LocalReduceMotion.current
    val seenPlaying = remember { mutableSetOf<String>() }
    val celebrated = remember { mutableSetOf<String>() }
    var confettiFor by remember { mutableStateOf<String?>(null) }
    var rare by remember { mutableStateOf<RareWin?>(null) }
    if (!current.isFinished) seenPlaying += current.id
    // Not before the page itself says its win is on show (the last disk has landed, the last tile has turned).
    val shown = signal?.isShown(current.id) ?: true
    // From the winning move on, the feed does not scroll until the finger that made it is lifted (the screen lets go then; the cap
    // is only for a finger that never comes up). The confetti is not waited for.
    LaunchedEffect(current.id, current.isWon) {
        if (current.isWon && current.id in seenPlaying && current.id !in celebrated) {
            signal?.scrollLocked = true
            try {
                delay(SCROLL_LOCK_CAP_MILLIS)
            } finally {
                signal?.scrollLocked = false
            }
        }
    }
    LaunchedEffect(current.id, current.isWon, shown) {
        if (current.isWon && shown && current.id in seenPlaying && celebrated.add(current.id)) {
            // Now and then the win is a rare one (not with reduced motion: there is nothing to show then).
            val forced = FeedTestFlags.nextWinRare
            val roll = when {
                reduce -> null
                forced -> RareWin.entries[FeedTestFlags.nextRareIndex++ % RareWin.entries.size].also { FeedTestFlags.nextWinRare = false }
                else -> rollRareWin()
            }
            if (roll != null) {
                rare = roll
                onRare(roll)
                delay(roll.durationMillis)
                rare = null
            } else {
                confettiFor = current.id
                delay(CONFETTI_MILLIS)
                confettiFor = null
            }
        }
    }
    rare?.let { RareEffect(it) }
    confettiFor?.let { id -> key(id) { Confetti(world = current.kind.world) } }
}
