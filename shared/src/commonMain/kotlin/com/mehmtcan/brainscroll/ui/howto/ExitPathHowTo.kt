package com.mehmtcan.brainscroll.ui.howto

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.howto_card_exitpath_1
import brainscroll.shared.generated.resources.howto_card_exitpath_2
import brainscroll.shared.generated.resources.howto_card_exitpath_3
import brainscroll.shared.generated.resources.howto_exitpath_start
import brainscroll.shared.generated.resources.howto_exitpath_tech
import brainscroll.shared.generated.resources.howto_title_solve
import brainscroll.shared.generated.resources.howto_title_spoiler
import com.mehmtcan.brainscroll.game.exitpath.ExitPuzzle
import com.mehmtcan.brainscroll.ui.exitpath.ExitBoardView
import com.mehmtcan.brainscroll.ui.exitpath.fractionAtPoint

/**
 * The card of exit path, drawn with the game's own box and holes. The steps: a ball ready to be launched, its path as it bounces, the
 * answer against the holes, the first bounce (the tip) and where to start (the first step).
 */
internal val ExitPathHowTo = HowToCardContent(
    listOf(
        HowToStep(Res.string.howto_card_exitpath_1, { t -> ExitPathDemo(step = 0, t = t) }),
        HowToStep(Res.string.howto_card_exitpath_2, { t -> ExitPathDemo(step = 1, t = t) }),
        HowToStep(Res.string.howto_card_exitpath_3, { t -> ExitPathDemo(step = 2, t = t) }),
        HowToStep(Res.string.howto_exitpath_tech, { t -> ExitPathDemo(step = 3, t = t) }, title = Res.string.howto_title_solve),
        HowToStep(Res.string.howto_exitpath_start, { t -> ExitPathDemo(step = 4, t = t) }, title = Res.string.howto_title_spoiler, spoiler = true),
    ),
)

/** A real box of the game (the medium level) used for every step, so the card shows what the page shows. */
private val DemoQuestion by lazy { ExitPuzzle(2, 11).question(0) }

@Composable
internal fun ExitPathDemo(step: Int, t: Float) {
    val question = DemoQuestion
    val path = question.path
    val fade = demoFade(t)
    // How far along its path the ball is, and which point is marked, for each step.
    val firstBounce = fractionAtPoint(path, 1)
    val secondBounce = fractionAtPoint(path, minOf(2, path.size - 1))
    val progress = when (step) {
        0 -> 0f
        1 -> demoEase(demoSegment(t, 0.1f, 0.85f))
        2 -> 1f
        3 -> firstBounce * demoEase(demoSegment(t, 0.1f, 0.6f))
        else -> secondBounce * demoEase(demoSegment(t, 0.1f, 0.7f))
    }
    Box(Modifier.fillMaxSize().alpha(fade).padding(2.dp), contentAlignment = Alignment.Center) {
        ExitBoardView(
            question = question,
            pick = if (step == 2) question.answer else null,
            pathProgress = progress,
            answered = step == 2,
            onPick = null,
            ring = if (step >= 3) path.getOrNull(1) else null,
        )
    }
}
