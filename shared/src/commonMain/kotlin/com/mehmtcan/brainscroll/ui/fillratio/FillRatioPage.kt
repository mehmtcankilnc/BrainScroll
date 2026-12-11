package com.mehmtcan.brainscroll.ui.fillratio

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.a11y_fillratio_less
import brainscroll.shared.generated.resources.a11y_fillratio_more
import brainscroll.shared.generated.resources.a11y_fillratio_picture
import brainscroll.shared.generated.resources.a11y_fillratio_restart
import brainscroll.shared.generated.resources.a11y_fillratio_slider
import brainscroll.shared.generated.resources.fillratio_exact
import brainscroll.shared.generated.resources.fillratio_feedback
import brainscroll.shared.generated.resources.fillratio_go
import brainscroll.shared.generated.resources.fillratio_next
import brainscroll.shared.generated.resources.fillratio_ok
import brainscroll.shared.generated.resources.fillratio_result
import brainscroll.shared.generated.resources.fillratio_round
import brainscroll.shared.generated.resources.fillratio_won
import brainscroll.shared.generated.resources.result_stat_error
import brainscroll.shared.generated.resources.result_stat_points
import brainscroll.shared.generated.resources.result_stat_time
import com.mehmtcan.brainscroll.daily.formatDuration
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.GameLevels
import com.mehmtcan.brainscroll.game.fillratio.FillQuestion
import com.mehmtcan.brainscroll.game.fillratio.FillResult
import com.mehmtcan.brainscroll.game.fillratio.FillSnapshot
import com.mehmtcan.brainscroll.game.fillratio.FillStatus
import com.mehmtcan.brainscroll.game.wordle.WordleStatus
import com.mehmtcan.brainscroll.ui.anglesense.ActionButton
import com.mehmtcan.brainscroll.ui.anglesense.StepButton
import com.mehmtcan.brainscroll.ui.components.Chip
import com.mehmtcan.brainscroll.ui.components.HeartButton
import com.mehmtcan.brainscroll.ui.components.ResultStatData
import com.mehmtcan.brainscroll.ui.components.ResultStats
import com.mehmtcan.brainscroll.ui.components.RoundIconButton
import com.mehmtcan.brainscroll.ui.feed.swipeHintText
import com.mehmtcan.brainscroll.ui.haptics.HapticKind
import com.mehmtcan.brainscroll.ui.haptics.LocalHaptics
import com.mehmtcan.brainscroll.ui.haptics.OutcomeHaptics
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
import kotlin.math.min
import kotlin.math.roundToInt

/** The percent that is really full and the guess that is set, for tests. */
internal val FillTargetKey = SemanticsPropertyKey<Int>("FillTarget")
private var SemanticsPropertyReceiver.fillTarget by FillTargetKey
internal val FillGuessKey = SemanticsPropertyKey<Int>("FillGuess")
private var SemanticsPropertyReceiver.fillGuess by FillGuessKey

private val BottomAreaHeight = 130.dp
private val SliderHeight = 56.dp

/**
 * One full-screen page of the feed: a picture that is part full (a bar, a glass, a circle or a grid of dots), a slider under it where the
 * player sets how many percent of it is full, and OK. After OK the page shows how far off the guess was and how many points it got, until
 * the next picture is asked. The picture stays on the screen: nothing has to be remembered, so there is no start button.
 */
@Composable
fun FillRatioPage(
    page: FillSnapshot,
    onRestart: () -> Boolean,
    onSubmit: (Int) -> FillResult,
    onNext: () -> Boolean,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val haptics = LocalHaptics.current
    val state = page.state
    val over = state.status != FillStatus.Playing
    val reveal = state.reveal
    val world = GameKind.FillRatio.world
    // While a guess is shown the picture is the one that was guessed (the state already points at the next one).
    val question = reveal?.question ?: state.question
    val round = minOf(state.guesses.size + if (reveal == null) 1 else 0, state.puzzle.rounds)

    // The result and the buzz wait a moment so the last guess can be seen.
    val status = rememberSettledStatus(if (over) WordleStatus.Won else WordleStatus.Playing, 900L)
    OutcomeHaptics(status, page.id)
    val justFinished = rememberJustFinished(status)

    // The guess being set: it starts at 0 for every picture, and the player has to move it before OK works. No picture is 0 (or 100)
    // percent, so the start gives nothing away; at 50 a picture of 50 percent was too easy: touch it, come back, OK.
    var guess by remember(page.id, state.guesses.size) { mutableIntStateOf(0) }
    var moved by remember(page.id, state.guesses.size) { mutableStateOf(false) }
    fun setGuess(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        if (clamped != guess) guess = clamped
        moved = true
    }
    val answering = reveal == null && !over
    val shownGuess = reveal?.guess ?: guess

    val message = when {
        reveal != null -> if (reveal.error == 0) stringResource(Res.string.fillratio_exact) else stringResource(Res.string.fillratio_feedback, "${reveal.error}%", reveal.score)
        else -> stringResource(Res.string.fillratio_go)
    }
    val messageColor = when {
        reveal == null -> colors.textSecondary
        reveal.score >= 70 -> colors.correctFill
        reveal.score >= 30 -> colors.textPrimary
        else -> colors.error
    }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = Spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(Spacing.lg))
        Chip(
            text = stringResource(Res.string.fillratio_round, round, state.puzzle.rounds, state.total),
            textColor = if (over) colors.correctFill else colors.textSecondary,
        )
        Spacer(Modifier.height(Spacing.md))

        // The picture to read.
        val description = stringResource(Res.string.a11y_fillratio_picture)
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(colors.bgSurface, Radius.card)
                .padding(Spacing.md)
                .testTag("fillPicture")
                .semantics {
                    contentDescription = description
                    fillTarget = question.percent
                },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawFill(question, world, colors.textSecondary.copy(alpha = 0.22f), colors.textSecondary)
            }
        }

        Spacer(Modifier.height(Spacing.sm))
        val sliderDescription = stringResource(Res.string.a11y_fillratio_slider, shownGuess)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                FillSlider(
                    guess = shownGuess,
                    real = reveal?.question?.percent,
                    accent = world,
                    answering = answering,
                    description = sliderDescription,
                    onSet = { setGuess(it) },
                )
            }
            // The guess in numbers, beside the slider so the picture keeps the room.
            BasicText(
                "$shownGuess%",
                modifier = Modifier.widthIn(min = 64.dp).testTag("fillGuess"),
                style = type.title.copy(color = if (moved || reveal != null || over) world else colors.textSecondary, textAlign = TextAlign.End),
            )
        }

        Spacer(Modifier.height(Spacing.sm))
        Box(modifier = Modifier.fillMaxWidth().heightIn(min = BottomAreaHeight), contentAlignment = Alignment.Center) {
            if (status != WordleStatus.Playing) {
                FillResultCard(page, isFavorite, onToggleFavorite, Modifier.bounceIn(justFinished))
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    BasicText(
                        text = message,
                        modifier = Modifier
                            .padding(horizontal = Spacing.md)
                            .testTag("fillMessage")
                            .semantics { liveRegion = LiveRegionMode.Polite },
                        style = type.body.copy(color = messageColor, textAlign = TextAlign.Center),
                    )
                    if (reveal != null && !over) {
                        ActionButton(stringResource(Res.string.fillratio_next), world, Modifier.testTag("fillNext")) {
                            if (onNext()) haptics.perform(HapticKind.Light)
                        }
                    } else if (!over) {
                        val ink = colors.textPrimary
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                            StepButton("−", stringResource(Res.string.a11y_fillratio_less), answering, "fillLess") { setGuess(guess - it); haptics.perform(HapticKind.Light) }
                            ActionButton(
                                stringResource(Res.string.fillratio_ok),
                                if (answering && moved) world else colors.bgRaised,
                                Modifier.testTag("fillOk"),
                                enabled = answering && moved,
                            ) {
                                when (onSubmit(guess)) {
                                    FillResult.Scored -> haptics.perform(HapticKind.Medium)
                                    FillResult.Finished, FillResult.Ignored -> Unit
                                }
                            }
                            StepButton("+", stringResource(Res.string.a11y_fillratio_more), answering, "fillMore") { setGuess(guess + it); haptics.perform(HapticKind.Light) }
                            RoundIconButton(
                                description = stringResource(Res.string.a11y_fillratio_restart),
                                onClick = { if (onRestart()) haptics.perform(HapticKind.Light) },
                                enabled = state.guesses.isNotEmpty(),
                                tag = "fillRestart",
                            ) { drawRestart(ink) }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(Spacing.md))
    }
}

/**
 * The slider from 0 to 100 percent: a tap or a drag anywhere on it sets the guess. After OK the real percent is marked on it too
 * ([real]).
 */
@Composable
internal fun FillSlider(guess: Int, real: Int?, accent: Color, answering: Boolean, description: String, onSet: (Int) -> Unit) {
    val colors = BrainScrollTheme.colors
    val track = colors.textSecondary.copy(alpha = 0.3f)
    val tick = colors.textSecondary
    val good = colors.correctFill
    Box(
        Modifier
            .fillMaxWidth()
            .height(SliderHeight)
            .testTag("fillSlider")
            .semantics {
                contentDescription = description
                fillGuess = guess
                if (answering) {
                    progressBarRangeInfo = ProgressBarRangeInfo(guess.toFloat(), 0f..100f, 99)
                    setProgress { value ->
                        onSet(value.roundToInt())
                        true
                    }
                }
            }
            .pointerInput(answering) {
                if (!answering) return@pointerInput
                val pad = SliderPad.toPx()
                val set = { x: Float -> onSet(percentAt(x, size.width.toFloat(), pad)) }
                detectDragGestures(onDragStart = { set(it.x) }, onDrag = { change, _ -> set(change.position.x) })
            }
            .pointerInput(answering) {
                if (!answering) return@pointerInput
                val pad = SliderPad.toPx()
                detectTapGestures { at -> onSet(percentAt(at.x, size.width.toFloat(), pad)) }
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val pad = SliderPad.toPx()
            val width = size.width - 2 * pad
            val y = size.height / 2f
            fun x(percent: Int) = pad + width * percent / 100f
            drawLine(track, Offset(pad, y), Offset(pad + width, y), strokeWidth = 8.dp.toPx(), cap = StrokeCap.Round)
            drawLine(accent, Offset(pad, y), Offset(x(guess), y), strokeWidth = 8.dp.toPx(), cap = StrokeCap.Round)
            for (mark in listOf(0, 25, 50, 75, 100)) {
                drawLine(tick, Offset(x(mark), y + 12.dp.toPx()), Offset(x(mark), y + 20.dp.toPx()), strokeWidth = 2.dp.toPx())
            }
            if (real != null) {
                drawLine(good, Offset(x(real), y - 22.dp.toPx()), Offset(x(real), y + 22.dp.toPx()), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
            }
            drawCircle(accent.copy(alpha = 0.35f), radius = 17.dp.toPx(), center = Offset(x(guess), y))
            drawCircle(accent, radius = 11.dp.toPx(), center = Offset(x(guess), y))
        }
    }
}

private val SliderPad = 18.dp

/** The percent a touch at [x] means on a slider [totalWidth] pixels wide, whose ends have [pad] pixels of room each side. */
private fun percentAt(x: Float, totalWidth: Float, pad: Float): Int =
    ((x - pad) / (totalWidth - 2 * pad) * 100f).roundToInt().coerceIn(0, 100)

/**
 * A picture [question] that is part full, on the biggest space that fits, in the middle: [full] is the colour of the full part, [empty] of
 * the rest and [line] of the outline.
 */
internal fun DrawScope.drawFill(question: FillQuestion, full: Color, empty: Color, line: Color) =
    drawFillPicture(question.kind, question.percent, question.cells, full, empty, line)

internal fun DrawScope.drawFillPicture(kind: GameLevels.FillKind, percent: Int, cells: Set<Int>, full: Color, empty: Color, line: Color) {
    val fraction = percent / 100f
    val stroke = Stroke(width = min(size.width, size.height) * 0.012f)
    when (kind) {
        GameLevels.FillKind.Bar -> {
            val width = size.width * 0.96f
            val height = min(size.height * 0.5f, width * 0.32f)
            val origin = Offset((size.width - width) / 2f, (size.height - height) / 2f)
            val corner = CornerRadius(height * 0.18f)
            drawRoundRect(empty, origin, Size(width, height), corner)
            clipRoundRect(origin, Size(width, height), corner) { if (fraction > 0f) drawRect(full, origin, Size(width * fraction, height)) }
            drawRoundRect(line, origin, Size(width, height), corner, style = stroke)
        }
        GameLevels.FillKind.Glass -> {
            val height = size.height * 0.96f
            val width = min(size.width * 0.9f, height * 0.5f)
            val origin = Offset((size.width - width) / 2f, (size.height - height) / 2f)
            val corner = CornerRadius(width * 0.12f)
            drawRoundRect(empty, origin, Size(width, height), corner)
            clipRoundRect(origin, Size(width, height), corner) {
                if (fraction > 0f) drawRect(full, Offset(origin.x, origin.y + height * (1f - fraction)), Size(width, height * fraction))
            }
            drawRoundRect(line, origin, Size(width, height), corner, style = stroke)
        }
        GameLevels.FillKind.Pie -> {
            val side = min(size.width, size.height) * 0.96f
            val origin = Offset((size.width - side) / 2f, (size.height - side) / 2f)
            drawArc(empty, 0f, 360f, true, origin, Size(side, side))
            if (fraction > 0f) drawArc(full, -90f, 360f * fraction, true, origin, Size(side, side))
            drawArc(line, 0f, 360f, false, origin, Size(side, side), style = stroke)
        }
        GameLevels.FillKind.Grid -> {
            val side = min(size.width, size.height) * 0.96f
            val origin = Offset((size.width - side) / 2f, (size.height - side) / 2f)
            val n = FillQuestion.GRID_SIDE
            val cell = side / n
            val gap = cell * 0.12f
            for (i in 0 until n * n) {
                val at = Offset(origin.x + (i % n) * cell + gap / 2f, origin.y + (i / n) * cell + gap / 2f)
                drawRoundRect(if (i in cells) full else empty, at, Size(cell - gap, cell - gap), CornerRadius(cell * 0.18f))
            }
        }
    }
}

/** Runs [block] with the drawing cut to a rounded rectangle, so the full part follows the outline. */
private fun DrawScope.clipRoundRect(origin: Offset, size: Size, corner: CornerRadius, block: DrawScope.() -> Unit) {
    val path = androidx.compose.ui.graphics.Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(origin.x, origin.y, origin.x + size.width, origin.y + size.height, corner)) }
    clipPath(path, block = block)
}

@Composable
private fun FillResultCard(page: FillSnapshot, isFavorite: Boolean, onToggleFavorite: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val world = GameKind.FillRatio.world
    val state = page.state
    val average = if (state.errors.isEmpty()) 0 else (state.errors.sum().toDouble() / state.errors.size).roundToInt()

    Box(modifier = modifier.fillMaxWidth().testTag("fillResultCard").resultSurface(colors.bgSurface, world, Radius.card).padding(Spacing.lg)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            BasicText(
                text = stringResource(Res.string.fillratio_won),
                modifier = Modifier.padding(horizontal = 36.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = type.title.copy(color = colors.correctFill, textAlign = TextAlign.Center),
            )
            ResultStats(
                summary = stringResource(Res.string.fillratio_result, state.total, state.best),
                stats = listOf(
                    ResultStatData(state.total.toString(), stringResource(Res.string.result_stat_points), if (state.total * 10 >= state.best * 8) colors.correctFill else world),
                    ResultStatData("$average%", stringResource(Res.string.result_stat_error), colors.textSecondary),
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

/** A small picture for the thumbnails: a glass about two thirds full next to a pie. */
@Composable
internal fun FillRatioThumbArt(side: Dp) {
    val colors = BrainScrollTheme.colors
    val world = GameKind.FillRatio.world
    Canvas(Modifier.size(side)) {
        val half = size.width / 2f
        val line = colors.textPrimary
        val empty = colors.textSecondary.copy(alpha = 0.25f)
        drawRoundRect(empty, Offset(size.width * 0.12f, size.height * 0.16f), Size(size.width * 0.3f, size.height * 0.68f), CornerRadius(size.width * 0.04f))
        drawRect(world, Offset(size.width * 0.12f, size.height * (0.16f + 0.68f * 0.35f)), Size(size.width * 0.3f, size.height * 0.68f * 0.65f))
        drawRoundRect(line, Offset(size.width * 0.12f, size.height * 0.16f), Size(size.width * 0.3f, size.height * 0.68f), CornerRadius(size.width * 0.04f), style = Stroke(size.width * 0.02f))
        val pie = Size(half * 0.8f, half * 0.8f)
        val at = Offset(half + half * 0.08f, size.height / 2f - pie.height / 2f)
        drawArc(empty, 0f, 360f, true, at, pie)
        drawArc(world, -90f, 360f * 0.4f, true, at, pie)
        drawArc(line, 0f, 360f, false, at, pie, style = Stroke(size.width * 0.02f))
    }
}
