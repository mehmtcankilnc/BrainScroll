package com.mehmtcan.brainscroll.ui.letterswap

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.mehmtcan.brainscroll.ui.wordle.LanguageSwitch
import com.mehmtcan.brainscroll.ui.motion.Motion
import com.mehmtcan.brainscroll.ui.motion.LocalReduceMotion
import com.mehmtcan.brainscroll.ui.components.LanguageFlagButton
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.a11y_letterswap_board
import brainscroll.shared.generated.resources.a11y_letterswap_fixed
import brainscroll.shared.generated.resources.a11y_letterswap_restart
import brainscroll.shared.generated.resources.a11y_letterswap_selected
import brainscroll.shared.generated.resources.a11y_letterswap_undo
import brainscroll.shared.generated.resources.letterswap_hint
import brainscroll.shared.generated.resources.letterswap_result
import brainscroll.shared.generated.resources.letterswap_swaps
import brainscroll.shared.generated.resources.letterswap_won
import brainscroll.shared.generated.resources.result_stat_fewest
import brainscroll.shared.generated.resources.result_stat_swaps
import brainscroll.shared.generated.resources.result_stat_time
import com.mehmtcan.brainscroll.daily.formatDuration
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.letterswap.LetterSwapColor
import com.mehmtcan.brainscroll.game.letterswap.LetterSwapGrid
import com.mehmtcan.brainscroll.game.letterswap.LetterSwapResult
import com.mehmtcan.brainscroll.game.letterswap.LetterSwapSnapshot
import com.mehmtcan.brainscroll.game.letterswap.LetterSwapStatus
import com.mehmtcan.brainscroll.game.wordle.WordleStatus
import com.mehmtcan.brainscroll.ui.components.Chip
import com.mehmtcan.brainscroll.ui.components.HeartButton
import com.mehmtcan.brainscroll.ui.components.LetterTile
import com.mehmtcan.brainscroll.ui.components.ResultStatData
import com.mehmtcan.brainscroll.ui.components.ResultStats
import com.mehmtcan.brainscroll.ui.components.RoundIconButton
import com.mehmtcan.brainscroll.ui.components.TileState
import com.mehmtcan.brainscroll.ui.feed.GuideMark
import com.mehmtcan.brainscroll.ui.feed.isGuideEvidence
import com.mehmtcan.brainscroll.ui.feed.isGuided
import com.mehmtcan.brainscroll.ui.feed.swipeHintText
import com.mehmtcan.brainscroll.ui.haptics.HapticKind
import com.mehmtcan.brainscroll.ui.haptics.LocalHaptics
import com.mehmtcan.brainscroll.ui.haptics.OutcomeHaptics
import com.mehmtcan.brainscroll.ui.motion.bounceIn
import com.mehmtcan.brainscroll.ui.motion.rememberJustFinished
import com.mehmtcan.brainscroll.ui.motion.rememberSettledStatus
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.LocalHighContrast
import com.mehmtcan.brainscroll.ui.theme.Radius
import com.mehmtcan.brainscroll.ui.theme.Spacing
import com.mehmtcan.brainscroll.ui.theme.resultSurface
import com.mehmtcan.brainscroll.ui.theme.world
import com.mehmtcan.brainscroll.ui.tubes.drawRestart
import com.mehmtcan.brainscroll.ui.tubes.drawUndo
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

/** At least this high, the same as the other games, so the board does not jump between them. */
private val BottomAreaHeight = 152.dp
private val CellGap = 5.dp
private val MaxCell = 60.dp

/** The letter of a tile, for tests. */
internal val LetterSwapLetterKey = SemanticsPropertyKey<String>("LetterSwapLetter")
private var SemanticsPropertyReceiver.swapLetter by LetterSwapLetterKey

/** Whether the tile is the one picked to swap, for tests. */
internal val LetterSwapSelectedKey = SemanticsPropertyKey<Boolean>("LetterSwapSelected")
private var SemanticsPropertyReceiver.swapSelected by LetterSwapSelectedKey

/** True for a tile that is fixed in place (a corner or the middle), for tests. */
internal val LetterSwapFixedKey = SemanticsPropertyKey<Boolean>("LetterSwapFixed")
private var SemanticsPropertyReceiver.swapFixed by LetterSwapFixedKey

/**
 * One full-screen page of the feed: the swaps made and the fewest possible, the board of 21 letters (tap a letter, then another: they trade
 * places), and the undo and restart buttons. The result takes the place of the hint and the buttons when every letter is home. The tiles are the
 * ones of the word puzzle (green right place, yellow ring in the word but elsewhere, grey not in the word); the five letters that never move
 * carry a small dot.
 */
@Composable
fun LetterSwapPage(
    page: LetterSwapSnapshot,
    onSwap: (Int, Int) -> LetterSwapResult,
    onUndo: () -> Boolean,
    onRestart: () -> Boolean,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    /** The language flag in the top right corner; null when the page has none. */
    languageSwitch: LanguageSwitch? = null,
    /** The page was made again by a language choice and has just appeared: it grows in. */
    growIn: Boolean = false,
) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val haptics = LocalHaptics.current
    val reduceMotion = LocalReduceMotion.current
    val state = page.state
    // When the language is switched on this page the board is made again: it grows in. A page that is merely shown does not.
    val firstId = remember { page.id }
    val renew = remember(page.id) { Animatable(if (page.id == firstId && !growIn) 1f else if (reduceMotion) 0.3f else 0f) }
    LaunchedEffect(page.id) {
        if (renew.value < 1f) renew.animateTo(1f, if (reduceMotion) tween(Motion.FAST) else tween(Motion.SLOW, easing = Motion.Overshoot))
    }
    val won = state.status == LetterSwapStatus.Won
    var selected by remember(page.id) { mutableStateOf<Int?>(null) }
    // The two tiles that just traded places pop for a moment.
    var popped by remember(page.id) { mutableStateOf(emptySet<Int>()) }
    var popTick by remember(page.id) { mutableStateOf(0) }
    LaunchedEffect(popTick) {
        if (popTick > 0) {
            delay(180)
            popped = emptySet()
        }
    }

    // The result and the buzz wait a moment so the last swap can be seen.
    val status = rememberSettledStatus(if (won) WordleStatus.Won else WordleStatus.Playing, 350L)
    OutcomeHaptics(status, page.id)
    val justFinished = rememberJustFinished(status)

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = Spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                Chip(
                    text = stringResource(Res.string.letterswap_swaps, state.moves, state.puzzle.par),
                    textColor = if (won) colors.correctFill else colors.textSecondary,
                )
            }
            if (languageSwitch != null) LanguageFlagButton(languageSwitch.language, languageSwitch.description, languageSwitch.languages, languageSwitch.onSelect, locked = languageSwitch.locked)
        }
        Spacer(Modifier.height(Spacing.sm))

        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            val n = LetterSwapGrid.SIZE
            val cellSize: Dp = minOf(MaxCell, (maxWidth - CellGap * (n - 1)) / n, (maxHeight - CellGap * (n - 1)) / n)
            val description = stringResource(Res.string.a11y_letterswap_board, state.moves, state.puzzle.par)
            val fixedText = stringResource(Res.string.a11y_letterswap_fixed)
            val selectedText = stringResource(Res.string.a11y_letterswap_selected)
            Column(
                modifier = Modifier
                    .testTag("letterSwapBoard")
                    .graphicsLayer {
                        val g = 0.85f + 0.15f * renew.value
                        scaleX = g
                        scaleY = g
                        alpha = renew.value.coerceIn(0f, 1f)
                    }
                    .semantics { contentDescription = description },
                verticalArrangement = Arrangement.spacedBy(CellGap),
            ) {
                for (row in 0 until n) {
                    Row(horizontalArrangement = Arrangement.spacedBy(CellGap)) {
                        for (column in 0 until n) {
                            val cell = row * n + column
                            if (!LetterSwapGrid.exists(cell)) {
                                Spacer(Modifier.size(cellSize))
                                continue
                            }
                            val fixed = cell in LetterSwapGrid.locked
                            val color = state.colors[cell] ?: LetterSwapColor.Absent
                            val isSelected = selected == cell
                            GuideMark(isGuided(cell) && !won, Radius.tile, evidence = isGuideEvidence(cell) && !won) {
                                SwapTile(
                                    letter = state.letters[cell].toString(),
                                    color = if (fixed) LetterSwapColor.Correct else color,
                                    fixed = fixed,
                                    selected = isSelected,
                                    popped = cell in popped,
                                    size = cellSize,
                                    playing = !won,
                                    stateText = when {
                                        fixed -> fixedText
                                        isSelected -> selectedText
                                        else -> ""
                                    },
                                    onClick = {
                                        val first = selected
                                        when {
                                            fixed -> haptics.perform(HapticKind.Warning)
                                            first == null -> {
                                                selected = cell
                                                haptics.perform(HapticKind.Light)
                                            }
                                            first == cell -> selected = null
                                            else -> {
                                                selected = null
                                                when (onSwap(first, cell)) {
                                                    LetterSwapResult.Swapped -> {
                                                        popped = setOf(first, cell)
                                                        popTick++
                                                        haptics.perform(HapticKind.Medium)
                                                    }
                                                    LetterSwapResult.Solved -> {
                                                        popped = setOf(first, cell)
                                                        popTick++
                                                    }
                                                    LetterSwapResult.Ignored -> Unit
                                                }
                                            }
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(Spacing.md))
        Box(modifier = Modifier.fillMaxWidth().heightIn(min = BottomAreaHeight), contentAlignment = Alignment.Center) {
            if (status == WordleStatus.Won) {
                LetterSwapResultCard(page, isFavorite, onToggleFavorite, Modifier.bounceIn(justFinished))
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    BasicText(
                        text = stringResource(Res.string.letterswap_hint),
                        style = type.body.copy(color = colors.textSecondary, textAlign = TextAlign.Center),
                    )
                    val ink = colors.textPrimary
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                        RoundIconButton(
                            description = stringResource(Res.string.a11y_letterswap_undo),
                            onClick = {
                                selected = null
                                if (onUndo()) haptics.perform(HapticKind.Light)
                            },
                            enabled = page.canUndo,
                            tag = "letterSwapUndo",
                        ) { drawUndo(ink) }
                        RoundIconButton(
                            description = stringResource(Res.string.a11y_letterswap_restart),
                            onClick = {
                                selected = null
                                if (onRestart()) haptics.perform(HapticKind.Light)
                            },
                            enabled = state.moves > 0,
                            tag = "letterSwapRestart",
                        ) { drawRestart(ink) }
                    }
                }
            }
        }
        Spacer(Modifier.height(Spacing.md))
    }
}

/** One tile: the tile of the word puzzle, a ring of the colour of the game around the picked one, and a dot on a fixed one. */
@Composable
private fun SwapTile(
    letter: String,
    color: LetterSwapColor,
    fixed: Boolean,
    selected: Boolean,
    popped: Boolean,
    size: Dp,
    playing: Boolean,
    stateText: String,
    onClick: () -> Unit,
) {
    val colors = BrainScrollTheme.colors
    val world = GameKind.LetterSwap.world
    val extraBorder = if (LocalHighContrast.current) 1f else 0f
    val scale by animateFloatAsState(
        targetValue = if (popped) 1.12f else if (selected) 1.1f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "letterSwapTile",
    )
    Box(
        modifier = Modifier
            .size(size)
            .scale(scale)
            .testTag("letterSwapTile")
            .semantics(mergeDescendants = true) {
                swapLetter = letter
                swapSelected = selected
                swapFixed = fixed
                if (stateText.isNotEmpty()) stateDescription = stateText
                role = Role.Button
            }
            .then(
                if (playing) Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onClick)
                else Modifier,
            )
            .then(if (selected) Modifier.border((4f + extraBorder).dp, colors.textPrimary, Radius.tile) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        LetterTile(
            letter = letter,
            state = when (color) {
                LetterSwapColor.Correct -> TileState.Correct
                LetterSwapColor.Present -> TileState.Pending
                LetterSwapColor.Absent -> TileState.Absent
            },
            size = size,
        )
        if (selected) {
            // A veil over the picked tile, so it is told apart from a ringed (yellow) one at a glance.
            Box(Modifier.size(size).background(colors.textPrimary.copy(alpha = 0.22f), Radius.tile))
        }
        if (fixed) {
            // A padlock in the corner and a frame inside the tile: this letter never moves.
            val ink = colors.correctOn.copy(alpha = 0.85f)
            Canvas(Modifier.size(size)) {
                val w = this.size.width
                val frame = w * 0.07f
                drawRoundRect(ink.copy(alpha = 0.55f), topLeft = Offset(frame, frame), size = Size(w - 2 * frame, w - 2 * frame), cornerRadius = CornerRadius(w * 0.12f), style = Stroke(w * 0.035f))
                val bodyW = w * 0.2f
                val bodyH = w * 0.15f
                val left = w * 0.66f
                val top = w * 0.2f
                drawArc(ink, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(left + bodyW * 0.17f, top - bodyH * 0.55f), size = Size(bodyW * 0.66f, bodyH * 1.1f), style = Stroke(w * 0.03f))
                drawRoundRect(ink, topLeft = Offset(left, top), size = Size(bodyW, bodyH), cornerRadius = CornerRadius(w * 0.03f))
            }
        }
    }
}

@Composable
private fun LetterSwapResultCard(page: LetterSwapSnapshot, isFavorite: Boolean, onToggleFavorite: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val world = GameKind.LetterSwap.world
    val moves = page.state.moves
    val par = page.state.puzzle.par

    Box(modifier = modifier.fillMaxWidth().testTag("letterSwapResultCard").resultSurface(colors.bgSurface, world, Radius.card).padding(Spacing.lg)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            BasicText(
                text = stringResource(Res.string.letterswap_won),
                modifier = Modifier.padding(horizontal = 36.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = type.title.copy(color = colors.correctFill, textAlign = TextAlign.Center),
            )
            ResultStats(
                summary = stringResource(Res.string.letterswap_result, moves, par, formatDuration(page.durationMs)),
                stats = listOf(
                    ResultStatData(moves.toString(), stringResource(Res.string.result_stat_swaps), if (moves <= par) colors.correctFill else world),
                    ResultStatData(par.toString(), stringResource(Res.string.result_stat_fewest), colors.textSecondary),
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
