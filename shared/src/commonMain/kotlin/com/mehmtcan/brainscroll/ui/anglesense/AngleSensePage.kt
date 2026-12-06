package com.mehmtcan.brainscroll.ui.anglesense

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.a11y_anglesense_answer
import brainscroll.shared.generated.resources.a11y_anglesense_hidden
import brainscroll.shared.generated.resources.a11y_anglesense_less
import brainscroll.shared.generated.resources.a11y_anglesense_more
import brainscroll.shared.generated.resources.a11y_anglesense_restart
import brainscroll.shared.generated.resources.a11y_anglesense_start
import brainscroll.shared.generated.resources.a11y_anglesense_target
import brainscroll.shared.generated.resources.anglesense_exact
import brainscroll.shared.generated.resources.anglesense_feedback
import brainscroll.shared.generated.resources.anglesense_go
import brainscroll.shared.generated.resources.anglesense_next
import brainscroll.shared.generated.resources.anglesense_ok
import brainscroll.shared.generated.resources.anglesense_ready
import brainscroll.shared.generated.resources.anglesense_result
import brainscroll.shared.generated.resources.anglesense_resume
import brainscroll.shared.generated.resources.anglesense_round
import brainscroll.shared.generated.resources.anglesense_start
import brainscroll.shared.generated.resources.anglesense_target
import brainscroll.shared.generated.resources.anglesense_watch
import brainscroll.shared.generated.resources.anglesense_won
import brainscroll.shared.generated.resources.anglesense_yours
import brainscroll.shared.generated.resources.result_stat_error
import brainscroll.shared.generated.resources.result_stat_points
import brainscroll.shared.generated.resources.result_stat_time
import com.mehmtcan.brainscroll.daily.formatDuration
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.anglesense.AngleResult
import com.mehmtcan.brainscroll.game.anglesense.AngleSnapshot
import com.mehmtcan.brainscroll.game.anglesense.AngleStatus
import com.mehmtcan.brainscroll.game.wordle.WordleStatus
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
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** What the page is doing: wait for start, show the target, guess. Read by tests. */
internal val AnglePhaseKey = SemanticsPropertyKey<String>("AnglePhase")
private var SemanticsPropertyReceiver.anglePhase by AnglePhaseKey

/** The degrees of the angle being asked and of the guess that is set, for tests. */
internal val AngleTargetKey = SemanticsPropertyKey<Int>("AngleTarget")
private var SemanticsPropertyReceiver.angleTarget by AngleTargetKey
internal val AngleGuessKey = SemanticsPropertyKey<Int>("AngleGuess")
private var SemanticsPropertyReceiver.angleGuess by AngleGuessKey

private enum class Phase { Ready, Show, Guess }

/** The dark text on the buttons of the game's colour. */
private val OnWorld = Color(0xFF1B1B10)
private val MaxPanel = 220.dp
/** Holding a step button waits this long, then moves [HoldStep] degrees every [HoldRepeatMs]. */
private const val HoldDelayMs = 400L
private const val HoldRepeatMs = 130L
private const val HoldStep = 5
/** At least this high; a result card that needs more (big text) makes the panels smaller. */
private val BottomAreaHeight = 150.dp

/**
 * One full-screen page of the feed: the angle to copy at the top (it stays for the easy level, is shown for a moment on the others), the
 * empty corner under it where the player turns an arm to the same opening (drag anywhere, or the one degree buttons), and OK. After OK the
 * page shows how far off the guess was and how many points it got, until the next angle is asked. The result card replaces the buttons when
 * the run is over.
 */
@Composable
fun AngleSensePage(
    page: AngleSnapshot,
    onStart: () -> Boolean,
    onRestart: () -> Boolean,
    onSubmit: (Int) -> AngleResult,
    onNext: () -> Boolean,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val haptics = LocalHaptics.current
    val state = page.state
    val shape = state.puzzle.shape
    val stays = shape.showMs == 0
    val over = state.status != AngleStatus.Playing
    val reveal = state.reveal
    val world = GameKind.AngleSense.world
    // While a guess is shown the angle is the one that was guessed (the state already points at the next one).
    val question = reveal?.question ?: state.question
    val round = minOf(state.errors.size + if (reveal == null) 1 else 0, state.puzzle.rounds)

    // The result and the buzz wait a moment so the last guess can be seen.
    val status = rememberSettledStatus(if (over) WordleStatus.Won else WordleStatus.Playing, 900L)
    OutcomeHaptics(status, page.id)
    val justFinished = rememberJustFinished(status)

    // What the page is doing. The target is shown when the run is started and when the next angle is asked, and only if the page is on the
    // screen: a page that was left in the middle comes back with the target hidden (the run can be started over to see new ones).
    var phase by remember(page.id) { mutableStateOf(if (state.started) Phase.Guess else Phase.Ready) }
    var handled by remember(page.id) { mutableIntStateOf(state.showToken) }
    var hidden by remember(page.id) { mutableStateOf(state.started && !stays) }
    LaunchedEffect(page.onShow, state.showToken, state.status, state.started, state.errors.size) {
        when {
            over -> phase = Phase.Guess
            !state.started -> {
                hidden = false
                phase = Phase.Ready
            }
            stays -> phase = Phase.Guess
            state.showToken == handled -> phase = Phase.Guess
            !page.onShow -> {
                handled = state.showToken
                hidden = true
                phase = Phase.Guess
            }
            else -> {
                handled = state.showToken
                hidden = false
                phase = Phase.Show
                delay(shape.showMs.toLong())
                phase = Phase.Guess
            }
        }
    }

    // The guess being set: it starts closed on the fixed ray for every angle, and the player has to move it before OK works.
    var guess by remember(page.id, state.errors.size) { mutableIntStateOf(0) }
    var moved by remember(page.id, state.errors.size) { mutableStateOf(false) }
    // The arm can be turned to either side of the fixed line: the angle counts the same (120 up is 120 down). It starts on the side the
    // target opens to and follows the finger; the side of a guess that was sent is kept for the reveal.
    // On the level with wide angles (more than 180) there is one way to turn: the way the target opens, as the pie shows.
    val wide = shape.maxDegrees > 180
    var side by remember(page.id, state.errors.size) { mutableStateOf(state.question.mirrored) }
    var revealSide by remember(page.id) { mutableStateOf(false) }
    val shownSide = if (reveal != null) revealSide else side
    fun setGuess(degrees: Int, toSide: Boolean = side) {
        side = if (wide) state.question.mirrored else toSide
        val clamped = degrees.coerceIn(0, shape.maxDegrees)
        if (clamped != guess) guess = clamped
        moved = true
    }
    val answering = phase == Phase.Guess && reveal == null && !over
    val targetVisible = reveal != null || over || stays || phase == Phase.Show
    val shownGuess = reveal?.guess ?: guess

    val message = when {
        reveal != null -> if (reveal.error == 0) stringResource(Res.string.anglesense_exact) else stringResource(Res.string.anglesense_feedback, reveal.error, reveal.score)
        phase == Phase.Ready -> stringResource(Res.string.anglesense_ready)
        phase == Phase.Show -> stringResource(Res.string.anglesense_watch)
        hidden -> stringResource(Res.string.anglesense_resume)
        else -> stringResource(Res.string.anglesense_go)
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
            text = stringResource(Res.string.anglesense_round, round, state.puzzle.rounds, state.total),
            textColor = if (over) colors.correctFill else colors.textSecondary,
        )
        Spacer(Modifier.height(Spacing.md))

        Column(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            // The angle to copy.
            Panel(
                title = stringResource(Res.string.anglesense_target),
                value = if (targetVisible) "${question.degrees}°" else null,
                accent = world,
                modifier = Modifier.weight(1f).testTag("angleTarget"),
            ) {
                val description = if (targetVisible) stringResource(Res.string.a11y_anglesense_target, question.degrees) else stringResource(Res.string.a11y_anglesense_hidden)
                Box(
                    Modifier.fillMaxSize().testTag("angleTargetArea").semantics {
                        contentDescription = description
                        anglePhase = phase.name
                        angleTarget = question.degrees
                    },
                    contentAlignment = Alignment.Center,
                ) {
                    if (targetVisible) {
                        AngleDrawing(question.targetTurn, question.degrees, question.mirrored, arm = colors.textPrimary, fixed = colors.textSecondary, fill = world.copy(alpha = 0.28f), mark = null)
                    } else {
                        BasicText("?", style = type.display.copy(color = colors.textSecondary))
                    }
                    if (phase == Phase.Ready && !over) {
                        val startDescription = stringResource(Res.string.a11y_anglesense_start)
                        ActionButton(stringResource(Res.string.anglesense_start), world, Modifier.testTag("angleStart").semantics { contentDescription = startDescription }) {
                            if (onStart()) haptics.perform(HapticKind.Medium)
                        }
                    }
                }
            }
            // The corner of the player.
            Panel(
                title = stringResource(Res.string.anglesense_yours),
                // The guess stays unwritten while it is being set: the player has to feel the angle. It shows once OK is pressed.
                value = if (reveal != null || over) "$shownGuess°" else null,
                accent = colors.textPrimary,
                modifier = Modifier.weight(1f).testTag("angleAnswer"),
            ) {
                val description = stringResource(Res.string.a11y_anglesense_answer, shownGuess)
                Box(
                    Modifier
                        .fillMaxSize()
                        .testTag("angleAnswerArea")
                        .semantics {
                            contentDescription = description
                            angleGuess = shownGuess
                            if (answering) {
                                progressBarRangeInfo = ProgressBarRangeInfo(shownGuess.toFloat(), 0f..shape.maxDegrees.toFloat(), shape.maxDegrees - 1)
                                setProgress { value ->
                                    setGuess(value.roundToInt())
                                    true
                                }
                            }
                        }
                        .pointerInput(answering, question.answerTurn) {
                            if (!answering) return@pointerInput
                            val set = { at: Offset ->
                                val (degrees, toSide) = degreesAt(at, Offset(size.width / 2f, size.height / 2f), question.answerTurn, if (wide) question.mirrored else null)
                                setGuess(degrees, toSide)
                            }
                            detectDragGestures(onDragStart = { set(it) }, onDrag = { change, _ -> set(change.position) })
                        }
                        .pointerInput(answering, question.answerTurn) {
                            if (!answering) return@pointerInput
                            detectTapGestures { at ->
                                val (degrees, toSide) = degreesAt(at, Offset(size.width / 2f, size.height / 2f), question.answerTurn, if (wide) question.mirrored else null)
                                setGuess(degrees, toSide)
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    AngleDrawing(
                        turn = question.answerTurn,
                        degrees = shownGuess,
                        mirrored = shownSide,
                        arm = world,
                        fixed = colors.textSecondary,
                        fill = world.copy(alpha = 0.28f),
                        mark = if (reveal != null) colors.correctFill to question.degrees else null,
                        handle = answering || reveal != null,
                    )
                }
            }
        }

        Spacer(Modifier.height(Spacing.md))
        Box(modifier = Modifier.fillMaxWidth().heightIn(min = BottomAreaHeight), contentAlignment = Alignment.Center) {
            if (status != WordleStatus.Playing) {
                AngleResultCard(page, isFavorite, onToggleFavorite, Modifier.bounceIn(justFinished))
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    BasicText(
                        text = message,
                        modifier = Modifier
                            .padding(horizontal = Spacing.md)
                            .testTag("angleMessage")
                            .semantics { liveRegion = LiveRegionMode.Polite },
                        style = type.body.copy(color = messageColor, textAlign = TextAlign.Center),
                    )
                    if (reveal != null && !over) {
                        ActionButton(stringResource(Res.string.anglesense_next), world, Modifier.testTag("angleNext")) {
                            if (onNext()) haptics.perform(HapticKind.Light)
                        }
                    } else if (!over) {
                        val ink = colors.textPrimary
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                            StepButton("−", stringResource(Res.string.a11y_anglesense_less), answering, "angleLess") { setGuess(guess - it); haptics.perform(HapticKind.Light) }
                            ActionButton(
                                stringResource(Res.string.anglesense_ok),
                                if (answering && moved) world else colors.bgRaised,
                                Modifier.testTag("angleOk"),
                                enabled = answering && moved,
                            ) {
                                revealSide = side
                                when (onSubmit(guess)) {
                                    AngleResult.Scored -> haptics.perform(HapticKind.Medium)
                                    AngleResult.Finished, AngleResult.Ignored -> Unit
                                }
                            }
                            StepButton("+", stringResource(Res.string.a11y_anglesense_more), answering, "angleMore") { setGuess(guess + it); haptics.perform(HapticKind.Light) }
                            RoundIconButton(
                                description = stringResource(Res.string.a11y_anglesense_restart),
                                onClick = { if (onRestart()) haptics.perform(HapticKind.Light) },
                                enabled = (state.started && !stays) || state.errors.isNotEmpty(),
                                tag = "angleRestart",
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
 * What a touch at [at] means for a corner at [center] whose fixed ray points at [turn]: how wide the opening is (0 to 180) and whether the
 * arm is on the counter-clockwise side (true) or the clockwise side of the fixed line. Either side gives the same angle.
 * With [onlySide] set (the level with wide angles) the angle is measured to that side only, from 0 to 360.
 */
private fun degreesAt(at: Offset, center: Offset, turn: Int, onlySide: Boolean? = null): Pair<Int, Boolean> {
    val theta = atan2(at.y - center.y, at.x - center.x) * 180.0 / PI
    if (onlySide != null) {
        val around = ((if (onlySide) turn - theta else theta - turn) % 360 + 360) % 360
        return around.roundToInt().coerceIn(0, 360) to onlySide
    }
    var relative = theta - turn
    while (relative > 180) relative -= 360
    while (relative <= -180) relative += 360
    return kotlin.math.abs(relative).roundToInt().coerceIn(0, 180) to (relative < 0)
}

@Composable
private fun Panel(title: String, value: String?, accent: Color, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    Column(modifier.fillMaxWidth().background(colors.bgSurface, Radius.card).padding(horizontal = Spacing.md, vertical = Spacing.sm)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            BasicText(title, style = type.title.copy(color = accent))
            if (value != null) BasicText(value, style = type.title.copy(color = accent))
        }
        Box(Modifier.weight(1f).fillMaxWidth()) { content() }
    }
}

/** An angle drawn in the middle of the space it has: the fixed ray, the arm, the opening between them and, for a mark, the angle it should have been. */
@Composable
internal fun AngleDrawing(
    turn: Int,
    degrees: Int,
    mirrored: Boolean,
    arm: Color,
    fixed: Color,
    fill: Color,
    mark: Pair<Color, Int>?,
    handle: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.fillMaxSize()) {
        drawAngle(center, min(size.width, size.height) * 0.42f, turn.toFloat(), degrees.toFloat(), mirrored, arm, fixed, fill, mark, handle)
    }
}

internal fun DrawScope.drawAngle(
    center: Offset,
    radius: Float,
    turn: Float,
    degrees: Float,
    mirrored: Boolean,
    arm: Color,
    fixed: Color,
    fill: Color,
    mark: Pair<Color, Int>? = null,
    handle: Boolean = false,
) {
    val stroke = radius * 0.05f
    fun end(direction: Float) = Offset(center.x + radius * cos((direction * PI / 180.0)).toFloat(), center.y + radius * sin((direction * PI / 180.0)).toFloat())
    val side = if (mirrored) -1f else 1f
    val armDirection = turn + side * degrees
    // The opening, as a pie, so the size of the angle can be seen as an area too.
    val arcRadius = radius * 0.55f
    drawArc(
        color = fill,
        startAngle = if (mirrored) turn - degrees else turn,
        sweepAngle = degrees,
        useCenter = true,
        topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
        size = Size(arcRadius * 2, arcRadius * 2),
    )
    if (mark != null) {
        val markEnd = end(turn + side * mark.second)
        drawLine(mark.first, center, markEnd, strokeWidth = stroke, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(stroke * 3, stroke * 2)))
    }
    drawLine(fixed, center, end(turn), strokeWidth = stroke, cap = StrokeCap.Round)
    drawLine(arm, center, end(armDirection), strokeWidth = stroke * 1.4f, cap = StrokeCap.Round)
    drawCircle(arm, radius = stroke * 1.6f, center = center)
    if (handle) {
        val tip = end(armDirection)
        drawCircle(arm.copy(alpha = 0.35f), radius = stroke * 4f, center = tip)
        drawCircle(arm, radius = stroke * 2.2f, center = tip)
    }
}

@Composable
internal fun ActionButton(label: String, color: Color, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    Box(
        modifier = modifier
            .background(if (enabled) color else colors.bgRaised, RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 30.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(label, style = type.title.copy(color = if (enabled) OnWorld else colors.textSecondary, textAlign = TextAlign.Center))
    }
}

@Composable
internal fun StepButton(symbol: String, description: String, enabled: Boolean, tag: String, onStep: (Int) -> Unit) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val step by rememberUpdatedState(onStep)
    Box(
        modifier = Modifier
            .size(48.dp)
            .testTag(tag)
            .background(colors.bgRaised, RoundedCornerShape(14.dp))
            // A tap is one degree; holding the button goes on in fives until it is let go.
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                coroutineScope {
                    detectTapGestures(
                        onPress = {
                            var held = false
                            val repeat = launch {
                                delay(HoldDelayMs)
                                held = true
                                while (true) {
                                    step(HoldStep)
                                    delay(HoldRepeatMs)
                                }
                            }
                            val released = tryAwaitRelease()
                            repeat.cancel()
                            if (released && !held) step(1)
                        },
                    )
                }
            }
            .semantics {
                contentDescription = description
                role = Role.Button
                if (enabled) onClick(label = description) {
                    step(1)
                    true
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        BasicText(symbol, style = type.title.copy(color = if (enabled) colors.textPrimary else colors.textSecondary))
    }
}

@Composable
private fun AngleResultCard(page: AngleSnapshot, isFavorite: Boolean, onToggleFavorite: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val world = GameKind.AngleSense.world
    val state = page.state
    val average = if (state.errors.isEmpty()) 0 else (state.errors.sum().toDouble() / state.errors.size).roundToInt()

    Box(modifier = modifier.fillMaxWidth().testTag("angleResultCard").resultSurface(colors.bgSurface, world, Radius.card).padding(Spacing.lg)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            BasicText(
                text = stringResource(Res.string.anglesense_won),
                modifier = Modifier.padding(horizontal = 36.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = type.title.copy(color = colors.correctFill, textAlign = TextAlign.Center),
            )
            ResultStats(
                summary = stringResource(Res.string.anglesense_result, state.total, state.best),
                stats = listOf(
                    ResultStatData(state.total.toString(), stringResource(Res.string.result_stat_points), if (state.total * 10 >= state.best * 8) colors.correctFill else world),
                    ResultStatData("$average°", stringResource(Res.string.result_stat_error), colors.textSecondary),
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

/** A small picture for the thumbnails: an opening of about 55 degrees with its arc. */
@Composable
internal fun AngleSenseThumbArt(side: Dp) {
    val colors = BrainScrollTheme.colors
    val world = GameKind.AngleSense.world
    Canvas(Modifier.size(side)) {
        drawAngle(
            center = Offset(size.width * 0.28f, size.height * 0.68f),
            radius = size.width * 0.62f,
            turn = -8f,
            degrees = 58f,
            mirrored = true,
            arm = world,
            fixed = colors.textPrimary,
            fill = world.copy(alpha = 0.32f),
        )
    }
}
