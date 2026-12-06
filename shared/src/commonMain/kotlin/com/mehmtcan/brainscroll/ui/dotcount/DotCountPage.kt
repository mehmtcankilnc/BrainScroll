package com.mehmtcan.brainscroll.ui.dotcount

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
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
import brainscroll.shared.generated.resources.a11y_dotcount_delete
import brainscroll.shared.generated.resources.a11y_dotcount_guess
import brainscroll.shared.generated.resources.a11y_dotcount_hidden
import brainscroll.shared.generated.resources.a11y_dotcount_noguess
import brainscroll.shared.generated.resources.a11y_dotcount_restart
import brainscroll.shared.generated.resources.a11y_dotcount_revealed
import brainscroll.shared.generated.resources.a11y_dotcount_shown
import brainscroll.shared.generated.resources.a11y_dotcount_start
import brainscroll.shared.generated.resources.dotcount_stat_guess
import brainscroll.shared.generated.resources.dotcount_stat_real
import brainscroll.shared.generated.resources.dotcount_exact
import brainscroll.shared.generated.resources.dotcount_feedback
import brainscroll.shared.generated.resources.dotcount_go
import brainscroll.shared.generated.resources.dotcount_next
import brainscroll.shared.generated.resources.dotcount_ok
import brainscroll.shared.generated.resources.dotcount_ready
import brainscroll.shared.generated.resources.dotcount_result
import brainscroll.shared.generated.resources.dotcount_resume
import brainscroll.shared.generated.resources.dotcount_round
import brainscroll.shared.generated.resources.dotcount_start
import brainscroll.shared.generated.resources.dotcount_watch
import brainscroll.shared.generated.resources.dotcount_won
import brainscroll.shared.generated.resources.result_stat_error
import brainscroll.shared.generated.resources.result_stat_points
import brainscroll.shared.generated.resources.result_stat_time
import com.mehmtcan.brainscroll.daily.formatDuration
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.dotcount.Dot
import com.mehmtcan.brainscroll.game.dotcount.DotPuzzle
import com.mehmtcan.brainscroll.game.dotcount.DotQuestion
import com.mehmtcan.brainscroll.game.dotcount.DotResult
import com.mehmtcan.brainscroll.game.dotcount.DotSnapshot
import com.mehmtcan.brainscroll.game.dotcount.DotStatus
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
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

/** What the page is doing: wait for start, show the dots, guess. Read by tests. */
internal val DotPhaseKey = SemanticsPropertyKey<String>("DotPhase")
private var SemanticsPropertyReceiver.dotPhase by DotPhaseKey

/** The number of dots of the picture being asked, and the number typed so far (0 if none), for tests. */
internal val DotCountKey = SemanticsPropertyKey<Int>("DotCount")
private var SemanticsPropertyReceiver.dotCount by DotCountKey
internal val DotTypedKey = SemanticsPropertyKey<Int>("DotTyped")
private var SemanticsPropertyReceiver.dotTyped by DotTypedKey

private enum class Phase { Ready, Show, Guess }

/** The dark text on the buttons of the game's colour. */
private val OnWorld = Color(0xFF10141B)
private const val MaxDigits = 3
private val KeyHeight = 44.dp

/**
 * One full-screen page of the feed: a picture of dots at the top (shown for a moment, then gone), the number the player says under it
 * (typed on a keypad) and OK. After OK the page shows the real number and how many points the guess got, until the next picture is asked.
 * The result card replaces the keypad when the run is over.
 */
@Composable
fun DotCountPage(
    page: DotSnapshot,
    onStart: () -> Boolean,
    onRestart: () -> Boolean,
    onSubmit: (Int) -> DotResult,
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
    val over = state.status != DotStatus.Playing
    val reveal = state.reveal
    val world = GameKind.DotCount.world
    // While a guess is shown the picture is the one that was guessed (the state already points at the next one).
    val question = reveal?.question ?: state.question
    val round = minOf(state.guesses.size + if (reveal == null) 1 else 0, state.puzzle.rounds)

    // The result and the buzz wait a moment so the last guess can be seen.
    val status = rememberSettledStatus(if (over) WordleStatus.Won else WordleStatus.Playing, 900L)
    OutcomeHaptics(status, page.id)
    val justFinished = rememberJustFinished(status)

    // What the page is doing. The dots are shown when the run is started and when the next picture is asked, and only if the page is on the
    // screen: a page that was left in the middle comes back with the dots hidden (the run can be started over to see new ones).
    var phase by remember(page.id) { mutableStateOf(if (state.started) Phase.Guess else Phase.Ready) }
    var handled by remember(page.id) { mutableIntStateOf(state.showToken) }
    var hidden by remember(page.id) { mutableStateOf(state.started) }
    LaunchedEffect(page.onShow, state.showToken, state.status, state.started, state.guesses.size) {
        when {
            over -> phase = Phase.Guess
            !state.started -> {
                hidden = false
                phase = Phase.Ready
            }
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

    // The number being typed: empty for every picture, and OK works once there is one.
    var typed by remember(page.id, state.guesses.size) { mutableStateOf("") }
    fun press(digit: Int) {
        if (typed.length >= MaxDigits) return
        if (typed.isEmpty() && digit == 0) return
        typed += digit.toString()
    }
    val typedNumber = typed.toIntOrNull() ?: 0
    val answering = phase == Phase.Guess && reveal == null && !over
    val dotsVisible = reveal != null || over || phase == Phase.Show

    val message = when {
        reveal != null -> if (reveal.guess == reveal.question.count) stringResource(Res.string.dotcount_exact) else stringResource(Res.string.dotcount_feedback, reveal.guess, reveal.question.count, reveal.score)
        phase == Phase.Ready -> stringResource(Res.string.dotcount_ready)
        phase == Phase.Show -> stringResource(Res.string.dotcount_watch)
        hidden -> stringResource(Res.string.dotcount_resume)
        else -> stringResource(Res.string.dotcount_go)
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
            text = stringResource(Res.string.dotcount_round, round, state.puzzle.rounds, state.total),
            textColor = if (over) colors.correctFill else colors.textSecondary,
        )
        Spacer(Modifier.height(Spacing.md))

        // The picture.
        Panel(
            modifier = Modifier.weight(1f).fillMaxWidth().testTag("dotPanel"),
        ) {
            val description = when {
                reveal != null || over -> stringResource(Res.string.a11y_dotcount_revealed, question.count)
                phase == Phase.Show -> stringResource(Res.string.a11y_dotcount_shown)
                else -> stringResource(Res.string.a11y_dotcount_hidden)
            }
            Box(
                Modifier.fillMaxSize().testTag("dotArea").semantics {
                    contentDescription = description
                    dotPhase = phase.name
                    dotCount = question.count
                },
                contentAlignment = Alignment.Center,
            ) {
                if (dotsVisible) {
                    DotsDrawing(question, dot = world, modifier = Modifier.fillMaxSize())
                } else {
                    BasicText("?", style = type.display.copy(color = colors.textSecondary))
                }
                if (phase == Phase.Ready && !over) {
                    val startDescription = stringResource(Res.string.a11y_dotcount_start)
                    ActionButton(stringResource(Res.string.dotcount_start), world, Modifier.testTag("dotStart").semantics { contentDescription = startDescription }) {
                        if (onStart()) haptics.perform(HapticKind.Medium)
                    }
                }
            }
        }

        Spacer(Modifier.height(Spacing.md))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (status != WordleStatus.Playing) {
                DotResultCard(page, isFavorite, onToggleFavorite, Modifier.bounceIn(justFinished))
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    if (reveal != null) {
                        // After a guess: the three numbers that matter, big, instead of a sentence.
                        val scoreColor = if (reveal.score >= 70) colors.correctFill else if (reveal.score >= 30) colors.textPrimary else colors.error
                        Box(Modifier.testTag("dotMessage").semantics { liveRegion = LiveRegionMode.Polite }) {
                            ResultStats(
                                summary = message,
                                stats = listOf(
                                    ResultStatData(reveal.guess.toString(), stringResource(Res.string.dotcount_stat_guess), colors.textSecondary),
                                    ResultStatData(reveal.question.count.toString(), stringResource(Res.string.dotcount_stat_real), world),
                                    ResultStatData("+${reveal.score}", stringResource(Res.string.result_stat_points), scoreColor),
                                ),
                            )
                        }
                    } else BasicText(
                        text = message,
                        modifier = Modifier
                            .padding(horizontal = Spacing.md)
                            .testTag("dotMessage")
                            .semantics { liveRegion = LiveRegionMode.Polite },
                        style = type.body.copy(color = messageColor, textAlign = TextAlign.Center),
                    )
                    if (reveal != null && !over) {
                        ActionButton(stringResource(Res.string.dotcount_next), world, Modifier.testTag("dotNext")) {
                            if (onNext()) haptics.perform(HapticKind.Light)
                        }
                    } else if (!over) {
                        val ink = colors.textPrimary
                        val typedDescription = if (typed.isEmpty()) stringResource(Res.string.a11y_dotcount_noguess) else stringResource(Res.string.a11y_dotcount_guess, typedNumber)
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 40.dp)
                                .background(colors.bgSurface, RoundedCornerShape(12.dp))
                                .testTag("dotAnswer")
                                .semantics {
                                    contentDescription = typedDescription
                                    dotTyped = typedNumber
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            BasicText(
                                text = if (typed.isEmpty()) "–" else typed,
                                style = type.title.copy(color = if (typed.isEmpty()) colors.textSecondary else colors.textPrimary),
                            )
                        }
                        KeyRow {
                            for (d in 1..5) DigitKey(d, answering) { press(d); haptics.perform(HapticKind.Light) }
                        }
                        KeyRow {
                            for (d in listOf(6, 7, 8, 9, 0)) DigitKey(d, answering) { press(d); haptics.perform(HapticKind.Light) }
                        }
                        KeyRow {
                            val deleteDescription = stringResource(Res.string.a11y_dotcount_delete)
                            KeyBox(Modifier.weight(1f).testTag("dotDelete"), colors.bgRaised, answering && typed.isNotEmpty(), deleteDescription) {
                                typed = typed.dropLast(1)
                                haptics.perform(HapticKind.Light)
                            }
                            Box(Modifier.weight(2f).height(KeyHeight), contentAlignment = Alignment.Center) {
                                val ready = answering && typedNumber in 1..DotPuzzle.MAX_GUESS
                                ActionButton(
                                    stringResource(Res.string.dotcount_ok),
                                    if (ready) world else colors.bgRaised,
                                    Modifier.fillMaxSize().testTag("dotOk"),
                                    enabled = ready,
                                    compact = true,
                                ) {
                                    when (onSubmit(typedNumber)) {
                                        DotResult.Scored -> haptics.perform(HapticKind.Medium)
                                        DotResult.Finished, DotResult.Ignored -> Unit
                                    }
                                }
                            }
                            Box(Modifier.weight(1f).height(KeyHeight), contentAlignment = Alignment.Center) {
                                RoundIconButton(
                                    description = stringResource(Res.string.a11y_dotcount_restart),
                                    onClick = { if (onRestart()) haptics.perform(HapticKind.Light) },
                                    enabled = state.started || state.guesses.isNotEmpty(),
                                    tag = "dotRestart",
                                ) { drawRestart(ink) }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(Spacing.md))
    }
}

@Composable
private fun KeyRow(content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.xs), verticalAlignment = Alignment.CenterVertically, content = content)
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.DigitKey(digit: Int, enabled: Boolean, onPress: () -> Unit) {
    val colors = BrainScrollTheme.colors
    val label = digit.toString()
    KeyBox(Modifier.weight(1f).testTag("dotKey$digit"), colors.bgRaised, enabled, label, text = label, onPress = onPress)
}

/** A key of the pad: a rounded box with a [text] (or a backspace sign) that reads [description] to a screen reader. */
@Composable
private fun KeyBox(modifier: Modifier, color: Color, enabled: Boolean, description: String, text: String = "⌫", onPress: () -> Unit) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    Box(
        modifier = modifier
            .height(KeyHeight)
            .background(color, RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onPress)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        BasicText(text, style = type.title.copy(color = if (enabled) colors.textPrimary else colors.textSecondary))
    }
}

@Composable
private fun Panel(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = BrainScrollTheme.colors
    Column(modifier.background(colors.bgSurface, Radius.card).padding(horizontal = Spacing.md, vertical = Spacing.sm)) {
        Box(Modifier.weight(1f).fillMaxWidth()) { content() }
    }
}

/** The dots of [question] on the biggest square that fits the space, in the middle of it. */
@Composable
internal fun DotsDrawing(question: DotQuestion, dot: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val side = min(size.width, size.height)
        drawDots(question.dots, Offset((size.width - side) / 2f, (size.height - side) / 2f), side, dot)
    }
}

internal fun androidx.compose.ui.graphics.drawscope.DrawScope.drawDots(dots: List<Dot>, origin: Offset, side: Float, color: Color) {
    val radius = side * DOT_RADIUS
    for (d in dots) {
        drawCircle(color, radius, Offset(origin.x + d.x / DotQuestion.SPAN.toFloat() * side, origin.y + d.y / DotQuestion.SPAN.toFloat() * side))
    }
}

/** The radius of a dot, as a part of the side of the square (two dots never come closer than [DotPuzzle.MIN_DISTANCE]). */
private const val DOT_RADIUS = 0.022f

@Composable
private fun ActionButton(label: String, color: Color, modifier: Modifier = Modifier, enabled: Boolean = true, compact: Boolean = false, onClick: () -> Unit) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    Box(
        modifier = modifier
            .background(color, RoundedCornerShape(if (compact) 12.dp else 16.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .then(if (compact) Modifier else Modifier.padding(horizontal = 30.dp, vertical = 12.dp)),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(label, style = type.title.copy(color = if (enabled) OnWorld else colors.textSecondary, textAlign = TextAlign.Center))
    }
}

@Composable
private fun DotResultCard(page: DotSnapshot, isFavorite: Boolean, onToggleFavorite: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val world = GameKind.DotCount.world
    val state = page.state
    val counts = state.guesses.mapIndexed { i, g -> g to state.puzzle.question(i).count }
    val averagePercent = if (counts.isEmpty()) 0 else counts.map { (g, c) -> abs(g - c) * 100.0 / c }.average().roundToInt()

    Box(modifier = modifier.fillMaxWidth().testTag("dotResultCard").resultSurface(colors.bgSurface, world, Radius.card).padding(Spacing.lg)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            BasicText(
                text = stringResource(Res.string.dotcount_won),
                modifier = Modifier.padding(horizontal = 36.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = type.title.copy(color = colors.correctFill, textAlign = TextAlign.Center),
            )
            ResultStats(
                summary = stringResource(Res.string.dotcount_result, state.total, state.best),
                stats = listOf(
                    ResultStatData(state.total.toString(), stringResource(Res.string.result_stat_points), if (state.total * 10 >= state.best * 8) colors.correctFill else world),
                    ResultStatData("$averagePercent%", stringResource(Res.string.result_stat_error), colors.textSecondary),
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

/** A small picture for the thumbnails: a scatter of dots. */
@Composable
internal fun DotCountThumbArt(side: Dp) {
    val world = GameKind.DotCount.world
    Canvas(Modifier.size(side)) {
        drawDots(ThumbDots, Offset.Zero, size.width, world)
    }
}

internal val ThumbDots = listOf(
    Dot(170, 150), Dot(420, 110), Dot(700, 170), Dot(860, 330), Dot(560, 300), Dot(260, 340), Dot(110, 520), Dot(400, 520),
    Dot(690, 520), Dot(880, 640), Dot(220, 700), Dot(520, 700), Dot(760, 820), Dot(380, 870), Dot(130, 880),
)
