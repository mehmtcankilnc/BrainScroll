package com.mehmtcan.brainscroll.ui.exitpath

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.a11y_exitpath_box
import brainscroll.shared.generated.resources.a11y_exitpath_hole
import brainscroll.shared.generated.resources.a11y_exitpath_restart
import brainscroll.shared.generated.resources.exitpath_go
import brainscroll.shared.generated.resources.exitpath_next
import brainscroll.shared.generated.resources.exitpath_result
import brainscroll.shared.generated.resources.exitpath_right
import brainscroll.shared.generated.resources.exitpath_round
import brainscroll.shared.generated.resources.exitpath_won
import brainscroll.shared.generated.resources.exitpath_wrong
import brainscroll.shared.generated.resources.result_stat_points
import brainscroll.shared.generated.resources.result_stat_right
import brainscroll.shared.generated.resources.result_stat_time
import com.mehmtcan.brainscroll.daily.formatDuration
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.exitpath.ExitPoint
import com.mehmtcan.brainscroll.game.exitpath.ExitPuzzle
import com.mehmtcan.brainscroll.game.exitpath.ExitQuestion
import com.mehmtcan.brainscroll.game.exitpath.ExitResult
import com.mehmtcan.brainscroll.game.exitpath.ExitSnapshot
import com.mehmtcan.brainscroll.game.exitpath.ExitStatus
import com.mehmtcan.brainscroll.game.wordle.WordleStatus
import com.mehmtcan.brainscroll.ui.anglesense.ActionButton
import com.mehmtcan.brainscroll.ui.components.Chip
import com.mehmtcan.brainscroll.ui.components.HeartButton
import com.mehmtcan.brainscroll.ui.components.ResultStatData
import com.mehmtcan.brainscroll.ui.components.ResultStats
import com.mehmtcan.brainscroll.ui.components.RoundIconButton
import com.mehmtcan.brainscroll.game.guide.GuideReason
import com.mehmtcan.brainscroll.ui.feed.LocalGuide
import com.mehmtcan.brainscroll.ui.feed.swipeHintText
import com.mehmtcan.brainscroll.ui.theme.GuideColor
import com.mehmtcan.brainscroll.ui.haptics.HapticKind
import com.mehmtcan.brainscroll.ui.haptics.LocalHaptics
import com.mehmtcan.brainscroll.ui.haptics.OutcomeHaptics
import com.mehmtcan.brainscroll.ui.motion.LocalReduceMotion
import com.mehmtcan.brainscroll.ui.motion.bounceIn
import com.mehmtcan.brainscroll.ui.motion.rememberJustFinished
import com.mehmtcan.brainscroll.ui.motion.rememberSettledStatus
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.Radius
import com.mehmtcan.brainscroll.ui.theme.Spacing
import com.mehmtcan.brainscroll.ui.theme.resultSurface
import com.mehmtcan.brainscroll.ui.theme.world
import com.mehmtcan.brainscroll.ui.tubes.drawRestart
import org.jetbrains.compose.resources.stringResource
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

/** The hole that is the answer of the box on show, for tests. */
internal val ExitAnswerKey = SemanticsPropertyKey<Int>("ExitAnswer")
private var SemanticsPropertyReceiver.exitAnswer by ExitAnswerKey

/** How many stretches of the ball's way are drawn before the answer, for tests. */
internal val ExitLegsKey = SemanticsPropertyKey<Int>("ExitLegs")
private var SemanticsPropertyReceiver.exitLegs by ExitLegsKey

/** How much of the ball's way is drawn after an answer, in percent, for tests. */
internal val ExitDrawnKey = SemanticsPropertyKey<Int>("ExitDrawn")
private var SemanticsPropertyReceiver.exitDrawn by ExitDrawnKey

/** The colour of the bumpers (the bars the ball bounces off). */
internal val BumperColor = Color(0xFFFFB35C)

private val BottomAreaHeight = 100.dp
private val HoleHeight = 48.dp

/**
 * One full-screen page of the feed: a box with a ball ready to be launched from its top edge (the arrow shows where), bars to bounce
 * off and, along the bottom edge, five numbered holes. The player taps the hole the ball will leave by; the page then draws the path
 * and says if it was right, until the next box is asked. The box stays on the screen, so nothing has to be remembered: no start button.
 */
@Composable
fun ExitPathPage(
    page: ExitSnapshot,
    onRestart: () -> Boolean,
    onSubmit: (Int) -> ExitResult,
    onNext: () -> Boolean,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val haptics = LocalHaptics.current
    val reduce = LocalReduceMotion.current
    val state = page.state
    val over = state.status != ExitStatus.Playing
    val reveal = state.reveal
    val world = GameKind.ExitPath.world
    // While an answer is shown the box is the one that was answered (the state already points at the next one).
    val question = reveal?.question ?: state.question
    val round = minOf(state.picks.size + if (reveal == null) 1 else 0, state.puzzle.rounds)

    // The path is drawn after the answer: a moment for the eye to follow it. The result waits until it is drawn.
    // One animation for each box, kept from the moment it is asked to the moment it is answered: the answer adds to the picks, so the
    // number of the box is the picks minus the one being shown (keying on the picks alone made a new animation that started finished).
    val box = state.picks.size - if (reveal != null) 1 else 0
    val progress = remember(page.id, box) { Animatable(if (reveal != null) 1f else 0f) }
    LaunchedEffect(page.id, box, reveal != null) {
        if (reveal == null) {
            progress.snapTo(0f)
        } else if (reduce) {
            progress.snapTo(1f)
        } else if (progress.value < 1f) {
            progress.animateTo(1f, tween(pathMillis(question).toInt(), easing = LinearEasing))
        }
    }

    val status = rememberSettledStatus(if (over) WordleStatus.Won else WordleStatus.Playing, pathMillis(question) + 250L)
    OutcomeHaptics(status, page.id)
    val justFinished = rememberJustFinished(status)

    val answering = reveal == null && !over
    val message = when {
        reveal == null -> stringResource(Res.string.exitpath_go)
        reveal.correct -> stringResource(Res.string.exitpath_right)
        else -> stringResource(Res.string.exitpath_wrong, question.answer + 1)
    }
    val messageColor = when {
        reveal == null -> colors.textSecondary
        reveal.correct -> colors.correctFill
        else -> colors.error
    }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = Spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(Spacing.lg))
        Chip(
            text = stringResource(Res.string.exitpath_round, round, state.puzzle.rounds, state.total),
            textColor = if (over) colors.correctFill else colors.textSecondary,
        )
        Spacer(Modifier.height(Spacing.sm))

        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            ExitBoardView(
                question = question,
                holes = state.puzzle.holes,
                swallowDrags = answering,
                shownLegs = if (reveal == null) state.shownLegs else 0,
                guideLeg = LocalGuide.current?.takeIf { it.reason == GuideReason.ExitLeg && reveal == null }?.numbers?.getOrNull(1),
                pick = reveal?.pick,
                pathProgress = if (reveal != null) progress.value else 0f,
                answered = reveal != null,
                onPick = if (answering) { pick -> if (onSubmit(pick) == ExitResult.Scored) haptics.perform(HapticKind.Medium) } else null,
            )
        }

        Spacer(Modifier.height(Spacing.sm))
        Box(modifier = Modifier.fillMaxWidth().heightIn(min = BottomAreaHeight), contentAlignment = Alignment.Center) {
            if (status != WordleStatus.Playing) {
                ExitResultCard(page, isFavorite, onToggleFavorite, Modifier.bounceIn(justFinished))
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    BasicText(
                        text = message,
                        modifier = Modifier
                            .padding(horizontal = Spacing.md)
                            .testTag("exitMessage")
                            .semantics { liveRegion = LiveRegionMode.Polite },
                        style = type.body.copy(color = messageColor, textAlign = TextAlign.Center),
                    )
                    if (reveal != null && !over) {
                        ActionButton(stringResource(Res.string.exitpath_next), world, Modifier.testTag("exitNext")) {
                            if (onNext()) haptics.perform(HapticKind.Light)
                        }
                    } else if (!over) {
                        val ink = colors.textPrimary
                        RoundIconButton(
                            description = stringResource(Res.string.a11y_exitpath_restart),
                            onClick = { if (onRestart()) haptics.perform(HapticKind.Light) },
                            enabled = state.picks.isNotEmpty(),
                            tag = "exitRestart",
                        ) { drawRestart(ink) }
                    }
                }
            }
        }
        Spacer(Modifier.height(Spacing.md))
    }
}

/** How long drawing the path of [question] takes: longer paths take longer, so the ball keeps about the same speed. */
internal fun pathMillis(question: ExitQuestion): Long = (350L + pathLength(question.path) * 750.0).toLong().coerceIn(600L, 2000L)

/** The length of a path in the units of the box. */
private fun pathLength(points: List<ExitPoint>): Double {
    var total = 0.0
    for (i in 1 until points.size) total += hypot(points[i].x - points[i - 1].x, points[i].y - points[i - 1].y)
    return total
}

/** The path up to [fraction] (0 to 1) of its length: the points so far and where the ball is. */
internal fun partialPath(points: List<ExitPoint>, fraction: Float): List<ExitPoint> {
    if (points.size < 2) return points
    val total = pathLength(points)
    var left = total * fraction.coerceIn(0f, 1f)
    val out = arrayListOf(points[0])
    for (i in 1 until points.size) {
        val a = points[i - 1]
        val b = points[i]
        val length = hypot(b.x - a.x, b.y - a.y)
        if (left >= length) {
            out += b
            left -= length
        } else {
            val f = if (length == 0.0) 0.0 else left / length
            out += ExitPoint(a.x + (b.x - a.x) * f, a.y + (b.y - a.y) * f)
            break
        }
    }
    return out
}

/** How far along the whole path (0 to 1) the point number [index] is. */
internal fun fractionAtPoint(points: List<ExitPoint>, index: Int): Float {
    val total = pathLength(points)
    if (total == 0.0) return 0f
    return (pathLength(points.take(index + 1)) / total).toFloat()
}

/**
 * The box as the player sees it, with its five holes under it. The box is [ExitPuzzle.BOX_LENGTH] long and 1 wide in the rules; it is
 * drawn standing up (the launch wall on top, the holes at the bottom) on the biggest space that fits. The path of the ball is drawn
 * to [pathProgress] (0 to 1 of its length); [pick] is the hole chosen (null before an answer) and [answered] says it is time to
 * mark the right hole too. Holes answer taps only if [onPick] is given. [ring] marks a point of the box (the how-to card uses it).
 */
@Composable
internal fun ExitBoardView(
    question: ExitQuestion,
    pick: Int?,
    pathProgress: Float,
    answered: Boolean,
    onPick: ((Int) -> Unit)?,
    modifier: Modifier = Modifier,
    ring: ExitPoint? = null,
    showPath: Boolean = true,
    holes: Int = 5,
    swallowDrags: Boolean = false,
    shownLegs: Int = 0,
    guideLeg: Int? = null,
) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val world = GameKind.ExitPath.world
    val boxDescription = stringResource(Res.string.a11y_exitpath_box)
    BoxWithConstraints(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val margin = 14.dp
        val availableHeight = maxHeight - HoleHeight - margin * 2
        val boxWidth = min((maxWidth - margin * 2).value, availableHeight.value / ExitPuzzle.BOX_LENGTH.toFloat()).coerceAtLeast(60f).dp
        val boxHeight = boxWidth * ExitPuzzle.BOX_LENGTH.toFloat()
        val wall = colors.textSecondary
        val ink = colors.textPrimary
        val path = if (showPath && pathProgress > 0f) partialPath(question.path, pathProgress) else null
        Column(Modifier.width(boxWidth).semantics { exitAnswer = question.answer }) {
            Canvas(
                Modifier
                    .size(boxWidth, boxHeight)
                    // While the box is being answered, a drag on it is the player tracing the ball with a finger, not a swipe to the
                    // next page: it is swallowed. Only the box itself: the room around it, the holes and the rest of the page still swipe.
                    .then(if (swallowDrags) Modifier.pointerInput(Unit) { detectDragGestures(onDrag = { change, _ -> change.consume() }) } else Modifier)
                    .testTag("exitBoard")
                    .semantics {
                        contentDescription = boxDescription
                        exitLegs = shownLegs
                        exitDrawn = (pathProgress * 100f).toInt()
                    },
            ) {
                drawExitBox(question, path, ring, wall, ink, world, holes, shownLegs, guideLeg)
            }
            Row(Modifier.fillMaxWidth()) {
                for (hole in 0 until holes) {
                    val fill = when {
                        answered && hole == question.answer -> colors.correctFill
                        answered && hole == pick -> colors.error
                        else -> colors.bgRaised
                    }
                    val description = stringResource(Res.string.a11y_exitpath_hole, hole + 1)
                    Box(
                        Modifier
                            .weight(1f)
                            .height(HoleHeight)
                            .padding(horizontal = 3.dp, vertical = 2.dp)
                            .background(fill, RoundedCornerShape(12.dp))
                            .border(1.dp, colors.textSecondary.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .then(if (onPick != null) Modifier.clickable(role = Role.Button) { onPick(hole) } else Modifier)
                            .semantics { contentDescription = description }
                            .testTag("exitHole$hole"),
                        contentAlignment = Alignment.Center,
                    ) {
                        val onFill = if (fill == colors.bgRaised) ink else Color(0xFF14141C)
                        BasicText((hole + 1).toString(), style = type.title.copy(color = onFill))
                    }
                }
            }
        }
    }
}

/**
 * Draws the box on the whole canvas: the walls, the bars, the ball with the arrow it is launched along and, if there is one, the
 * [path] (the box's x runs down the canvas, its y across).
 */
internal fun DrawScope.drawExitBox(question: ExitQuestion, path: List<ExitPoint>?, ring: ExitPoint?, wall: Color, ink: Color, accent: Color, holes: Int, shownLegs: Int, guideLeg: Int?) {
    val w = size.width
    fun at(p: ExitPoint) = Offset((p.y * w).toFloat(), (p.x * w).toFloat())
    val corner = CornerRadius(w * 0.03f)
    drawRoundRect(wall.copy(alpha = 0.10f), Offset.Zero, Size(w, size.height), corner)
    drawRoundRect(wall.copy(alpha = 0.7f), Offset.Zero, Size(w, size.height), corner, style = Stroke(w * 0.012f))
    // The holes are marked on the bottom wall.
    for (i in 1 until holes) {
        val x = w * i / holes
        drawLine(wall.copy(alpha = 0.7f), Offset(x, size.height - w * 0.03f), Offset(x, size.height), strokeWidth = w * 0.012f)
    }
    for (bumper in question.bumpers) {
        drawLine(BumperColor, at(bumper.a), at(bumper.b), strokeWidth = w * 0.032f, cap = StrokeCap.Round)
    }
    // The ball and the arrow it goes along.
    val start = at(ExitPoint(0.0, question.launchY))
    val dir = Offset(sin(question.angle).toFloat(), cos(question.angle).toFloat())
    val tip = Offset(start.x + dir.x * w * 0.2f, start.y + dir.y * w * 0.2f)
    // The stretches of the ball's way that are shown before the answer (the easy level's first one, then one for every hint) are
    // dotted; the stretch the guide just gave is drawn solid in the colour of the guide.
    val dots = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(w * 0.03f, w * 0.03f))
    for (leg in 0 until minOf(shownLegs, question.path.size - 1)) {
        if (leg == guideLeg) continue
        drawLine(accent.copy(alpha = 0.7f), at(question.path[leg]), at(question.path[leg + 1]), strokeWidth = w * 0.014f, cap = StrokeCap.Round, pathEffect = dots)
    }
    if (guideLeg != null && guideLeg in 0 until question.path.size - 1) {
        drawLine(GuideColor, at(question.path[guideLeg]), at(question.path[guideLeg + 1]), strokeWidth = w * 0.022f, cap = StrokeCap.Round)
        drawCircle(GuideColor, radius = w * 0.03f, center = at(question.path[guideLeg + 1]))
    }
    drawLine(accent, start, tip, strokeWidth = w * 0.018f, cap = StrokeCap.Round)
    val side = Offset(-dir.y, dir.x)
    val head = w * 0.035f
    drawLine(accent, tip, Offset(tip.x - dir.x * head + side.x * head * 0.7f, tip.y - dir.y * head + side.y * head * 0.7f), strokeWidth = w * 0.018f, cap = StrokeCap.Round)
    drawLine(accent, tip, Offset(tip.x - dir.x * head - side.x * head * 0.7f, tip.y - dir.y * head - side.y * head * 0.7f), strokeWidth = w * 0.018f, cap = StrokeCap.Round)
    drawCircle(accent, radius = w * 0.032f, center = start)
    if (path != null && path.size >= 2) {
        val line = androidx.compose.ui.graphics.Path()
        path.forEachIndexed { i, p -> val o = at(p); if (i == 0) line.moveTo(o.x, o.y) else line.lineTo(o.x, o.y) }
        drawPath(line, ink, style = Stroke(width = w * 0.012f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(ink, radius = w * 0.022f, center = at(path.last()))
    }
    if (ring != null) drawCircle(ink, radius = w * 0.07f, center = at(ring), style = Stroke(width = w * 0.01f))
}

@Composable
private fun ExitResultCard(page: ExitSnapshot, isFavorite: Boolean, onToggleFavorite: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val world = GameKind.ExitPath.world
    val state = page.state

    Box(modifier = modifier.fillMaxWidth().testTag("exitResultCard").resultSurface(colors.bgSurface, world, Radius.card).padding(Spacing.lg)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            BasicText(
                text = stringResource(Res.string.exitpath_won),
                modifier = Modifier.padding(horizontal = 36.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = type.title.copy(color = colors.correctFill, textAlign = TextAlign.Center),
            )
            ResultStats(
                summary = stringResource(Res.string.exitpath_result, state.total, state.best),
                stats = listOf(
                    ResultStatData(state.total.toString(), stringResource(Res.string.result_stat_points), if (state.total * 10 >= state.best * 8) colors.correctFill else world),
                    ResultStatData("${state.correct}/${state.puzzle.rounds}", stringResource(Res.string.result_stat_right), colors.textSecondary),
                    ResultStatData(formatDuration(page.durationMs), stringResource(Res.string.result_stat_time), world),
                ),
            )
            BasicText(
                text = swipeHintText(),
                style = type.caption.copy(color = colors.textSecondary, textAlign = TextAlign.Center),
            )
        }
        HeartButton(filled = isFavorite, onClick = onToggleFavorite, modifier = Modifier.align(Alignment.TopEnd))
    }
}

/** A small picture for the thumbnails: a box with a bar and the path of a ball bouncing through it. */
@Composable
internal fun ExitPathThumbArt(side: Dp) {
    val colors = BrainScrollTheme.colors
    val world = GameKind.ExitPath.world
    Canvas(Modifier.size(side)) {
        val s = size.width
        val left = s * 0.22f
        val top = s * 0.08f
        val w = s * 0.56f
        val h = s * 0.84f
        drawRoundRect(colors.textSecondary.copy(alpha = 0.12f), Offset(left, top), Size(w, h), CornerRadius(s * 0.04f))
        drawRoundRect(colors.textSecondary.copy(alpha = 0.7f), Offset(left, top), Size(w, h), CornerRadius(s * 0.04f), style = Stroke(s * 0.02f))
        // The bar, then the path: it comes in from the top, hits the bar, meets the wall and goes out through a hole.
        drawLine(BumperColor, Offset(left + w * 0.26f, top + h * 0.31f), Offset(left + w * 0.64f, top + h * 0.50f), strokeWidth = s * 0.05f, cap = StrokeCap.Round)
        val line = androidx.compose.ui.graphics.Path().apply {
            moveTo(left + w * 0.22f, top + h * 0.06f)
            lineTo(left + w * 0.42f, top + h * 0.39f)
            lineTo(left + w * 0.95f, top + h * 0.52f)
            lineTo(left + w * 0.55f, top + h * 0.97f)
        }
        drawPath(line, colors.textPrimary, style = Stroke(width = s * 0.025f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(world, radius = s * 0.05f, center = Offset(left + w * 0.22f, top + h * 0.06f))
    }
}
