package com.mehmtcan.brainscroll.ui.howto

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.howto_card_wordhunt_1
import brainscroll.shared.generated.resources.howto_card_wordhunt_2
import brainscroll.shared.generated.resources.howto_card_wordhunt_3
import brainscroll.shared.generated.resources.howto_title_solve
import brainscroll.shared.generated.resources.howto_title_spoiler
import brainscroll.shared.generated.resources.howto_wordhunt_start
import brainscroll.shared.generated.resources.howto_wordhunt_tech
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.wordhunt.WordHuntLayout
import com.mehmtcan.brainscroll.ui.components.LetterTile
import com.mehmtcan.brainscroll.ui.components.TileState
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.Radius
import com.mehmtcan.brainscroll.ui.theme.world
import kotlin.random.Random

/**
 * The card of the word hunt, drawn with the game's own tiles. The steps: the words of a topic are hidden in the letters, a finger draws
 * a path across touching tiles, a word that is found turns green, a word may run either way (the tip), and the first step (where a word begins).
 */
internal val WordHuntHowTo = HowToCardContent(
    listOf(
        HowToStep(Res.string.howto_card_wordhunt_1, { t -> WordHuntDemo(step = 0, t = t) }),
        HowToStep(Res.string.howto_card_wordhunt_2, { t -> WordHuntDemo(step = 1, t = t) }),
        HowToStep(Res.string.howto_card_wordhunt_3, { t -> WordHuntDemo(step = 2, t = t) }),
        HowToStep(Res.string.howto_wordhunt_tech, { t -> WordHuntDemo(step = 3, t = t) }, title = Res.string.howto_title_solve),
        HowToStep(Res.string.howto_wordhunt_start, { t -> WordHuntDemo(step = 4, t = t) }, title = Res.string.howto_title_spoiler, spoiler = true),
    ),
)

private val HuntDemoWords = listOf("BEAR", "LION", "WOLF", "DEER", "FROG")

/** The same grid every time: the five animals laid out by the game's own packer. */
private val HuntDemoLayout: WordHuntLayout by lazy {
    var seed = 1
    var layout: WordHuntLayout? = null
    while (layout == null) layout = WordHuntLayout.make(HuntDemoWords, 5, 4, Random(seed++))
    layout
}

@Composable
internal fun WordHuntDemo(step: Int, t: Float) {
    val colors = BrainScrollTheme.colors
    val world = GameKind.WordHunt.world
    val layout = remember { HuntDemoLayout }
    val fade = demoFade(t)
    // Word 0 is the one drawn; word 1 is shown found in the later steps.
    val first = layout.paths[0]
    val second = layout.paths[1]
    val grow = demoSegment(t, 0.15f, 0.6f)
    val count = (grow * first.size).toInt().coerceIn(if (grow > 0f) 1 else 0, first.size)
    val path: List<Int>
    val found: Set<Int>
    var ring: Int? = null
    when (step) {
        0 -> { path = emptyList(); found = emptySet() }
        1 -> { path = first.take(count); found = emptySet() }
        2 -> {
            val done = t > 0.65f
            path = if (done) emptyList() else first.take(count)
            found = if (done) first.toSet() else emptySet()
        }
        // The tip: a word can be drawn from its last letter just as well.
        3 -> { path = second.reversed().take(count.coerceAtMost(second.size)); found = first.toSet() }
        else -> { path = emptyList(); found = first.toSet(); ring = if (t > 0.3f) second.first() else null }
    }
    BoxWithConstraints(Modifier.fillMaxSize().alpha(fade), contentAlignment = Alignment.Center) {
        val gap = 3.dp
        val cell: Dp = minOf((maxWidth - gap * (layout.cols - 1)) / layout.cols, (maxHeight - gap * (layout.rows - 1)) / layout.rows, 40.dp)
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            for (r in 0 until layout.rows) Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                for (c in 0 until layout.cols) {
                    val i = r * layout.cols + c
                    Box(
                        Modifier.size(cell).then(if (i == ring) Modifier.border(3.dp, colors.textPrimary, Radius.tile) else Modifier),
                        contentAlignment = Alignment.Center,
                    ) {
                        LetterTile(layout.letters[i].toString(), if (i in found) TileState.Correct else TileState.Empty, size = cell)
                        if (i in path) Box(Modifier.size(cell).border(2.5.dp, world, Radius.tile).background(world.copy(alpha = 0.3f), Radius.tile))
                    }
                }
            }
        }
    }
}
