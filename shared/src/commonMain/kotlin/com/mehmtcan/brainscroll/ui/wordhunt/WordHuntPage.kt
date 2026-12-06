package com.mehmtcan.brainscroll.ui.wordhunt

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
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
import brainscroll.shared.generated.resources.a11y_wordhunt_board
import brainscroll.shared.generated.resources.a11y_wordhunt_clear
import brainscroll.shared.generated.resources.a11y_wordhunt_found
import brainscroll.shared.generated.resources.a11y_wordhunt_restart
import brainscroll.shared.generated.resources.a11y_wordhunt_selected
import brainscroll.shared.generated.resources.result_stat_time
import brainscroll.shared.generated.resources.result_stat_words
import brainscroll.shared.generated.resources.wordhunt_found
import brainscroll.shared.generated.resources.wordhunt_hint
import brainscroll.shared.generated.resources.wordhunt_ok
import brainscroll.shared.generated.resources.wordhunt_result
import brainscroll.shared.generated.resources.wordhunt_won
import com.mehmtcan.brainscroll.daily.formatDuration
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.wordhunt.WordHuntLayout
import com.mehmtcan.brainscroll.game.wordhunt.WordHuntResult
import com.mehmtcan.brainscroll.game.wordhunt.WordHuntSnapshot
import com.mehmtcan.brainscroll.game.wordhunt.WordHuntStatus
import com.mehmtcan.brainscroll.game.wordle.WordleStatus
import com.mehmtcan.brainscroll.ui.components.Chip
import com.mehmtcan.brainscroll.ui.components.HeartButton
import com.mehmtcan.brainscroll.ui.components.LanguageFlagButton
import com.mehmtcan.brainscroll.ui.components.ResultStatData
import com.mehmtcan.brainscroll.ui.components.ResultStats
import com.mehmtcan.brainscroll.ui.components.RoundIconButton
import com.mehmtcan.brainscroll.ui.feed.GuideMark
import com.mehmtcan.brainscroll.ui.feed.isGuideEvidence
import com.mehmtcan.brainscroll.ui.feed.isGuided
import com.mehmtcan.brainscroll.ui.feed.swipeHintText
import com.mehmtcan.brainscroll.ui.haptics.HapticKind
import com.mehmtcan.brainscroll.ui.haptics.LocalHaptics
import com.mehmtcan.brainscroll.ui.haptics.OutcomeHaptics
import com.mehmtcan.brainscroll.ui.motion.LocalReduceMotion
import com.mehmtcan.brainscroll.ui.motion.Motion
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
import com.mehmtcan.brainscroll.ui.anglesense.ActionButton
import com.mehmtcan.brainscroll.ui.wordle.LanguageSwitch
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

/** The same height as the other games, so the board does not jump between them. */
private val BottomAreaHeight = 84.dp
private val CellGap = 4.dp
private val MaxCell = 56.dp

/** The letter of a tile, for tests. */
internal val WordHuntLetterKey = SemanticsPropertyKey<String>("WordHuntLetter")
private var SemanticsPropertyReceiver.huntLetter by WordHuntLetterKey

/** Whether the tile is on the path being drawn, for tests. */
internal val WordHuntOnPathKey = SemanticsPropertyKey<Boolean>("WordHuntOnPath")
private var SemanticsPropertyReceiver.huntOnPath by WordHuntOnPathKey

/** Whether the tile belongs to a word that was found, for tests. */
internal val WordHuntFoundKey = SemanticsPropertyKey<Boolean>("WordHuntFound")
private var SemanticsPropertyReceiver.huntFound by WordHuntFoundKey

/**
 * One full-screen page of the feed: the words found, the topic, the board of letters and the current word with its buttons. A path is
 * drawn with a finger across touching tiles (also the diagonals), or tap by tap and then OK; it counts if the letters spell a hidden word of
 * the topic, in either direction. The result takes the place of the buttons when the last word is found. There is no way to lose.
 */
@Composable
fun WordHuntPage(
    page: WordHuntSnapshot,
    onSubmit: (List<Int>) -> WordHuntResult,
    /** The path being drawn changed: the feed keeps it so a hint can name the next letter. */
    onSelect: (List<Int>) -> Unit,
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
    val puzzle = state.puzzle
    val won = state.status == WordHuntStatus.Won
    val firstId = remember { page.id }
    val renew = remember(page.id) { Animatable(if (page.id == firstId && !growIn) 1f else if (reduceMotion) 0.3f else 0f) }
    LaunchedEffect(page.id) {
        if (renew.value < 1f) renew.animateTo(1f, if (reduceMotion) tween(Motion.FAST) else tween(Motion.SLOW, easing = Motion.Overshoot))
    }

    var path by remember(page.id) { mutableStateOf(emptyList<Int>()) }
    // The cells of a path that spelled nothing stay marked for a moment.
    var wrongCells by remember(page.id) { mutableStateOf(emptySet<Int>()) }
    var wrongTick by remember(page.id) { mutableStateOf(0) }
    LaunchedEffect(wrongTick) {
        if (wrongTick > 0) {
            delay(380)
            wrongCells = emptySet()
        }
    }
    // The cells of the word just found pop for a moment.
    var popped by remember(page.id) { mutableStateOf(emptySet<Int>()) }
    var popTick by remember(page.id) { mutableStateOf(0) }
    LaunchedEffect(popTick) {
        if (popTick > 0) {
            delay(200)
            popped = emptySet()
        }
    }

    val submit = rememberUpdatedState(onSubmit)
    val select = rememberUpdatedState(onSelect)
    LaunchedEffect(path) { select.value(path) }
    fun send(cells: List<Int>) {
        path = emptyList()
        if (cells.size < 2) return
        when (submit.value(cells)) {
            WordHuntResult.Found, WordHuntResult.Solved -> {
                popped = cells.toSet()
                popTick++
                haptics.perform(HapticKind.Medium)
            }
            WordHuntResult.Again -> haptics.perform(HapticKind.Light)
            WordHuntResult.Wrong -> {
                wrongCells = cells.toSet()
                wrongTick++
                haptics.perform(HapticKind.Warning)
            }
            WordHuntResult.Ignored -> Unit
        }
    }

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
                    text = stringResource(Res.string.wordhunt_found, state.found.size, puzzle.words.size),
                    textColor = if (won) colors.correctFill else colors.textSecondary,
                )
            }
            if (languageSwitch != null) LanguageFlagButton(languageSwitch.language, languageSwitch.description, languageSwitch.languages, languageSwitch.onSelect, locked = languageSwitch.locked)
        }
        BasicText(
            text = puzzle.title,
            modifier = Modifier.testTag("wordHuntTopic"),
            style = type.title.copy(color = colors.textPrimary, textAlign = TextAlign.Center),
            maxLines = 1,
        )
        Spacer(Modifier.height(Spacing.xs))
        WordSlots(page)
        Spacer(Modifier.height(Spacing.sm))

        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            val rows = puzzle.rows
            val cols = puzzle.cols
            val cell: Dp = minOf(MaxCell, (maxWidth - CellGap * (cols - 1)) / cols, (maxHeight - CellGap * (rows - 1)) / rows)
            val density = LocalDensity.current
            val cellPx = with(density) { cell.toPx() }
            val gapPx = with(density) { CellGap.toPx() }
            val description = stringResource(Res.string.a11y_wordhunt_board, state.found.size, puzzle.words.size)
            val foundText = stringResource(Res.string.a11y_wordhunt_found)
            val selectedText = stringResource(Res.string.a11y_wordhunt_selected)
            val foundCells = state.foundCells
            val pathNow = rememberUpdatedState(path)

            /** The cell under a point, or null in a gap or near the edge of a cell (so a diagonal move does not catch the cell beside it). */
            fun cellAt(p: Offset): Int? {
                val step = cellPx + gapPx
                val column = (p.x / step).toInt()
                val row = (p.y / step).toInt()
                if (p.x < 0f || p.y < 0f || column !in 0 until cols || row !in 0 until rows) return null
                val inX = p.x - column * step
                val inY = p.y - row * step
                val margin = cellPx * 0.12f
                if (inX < margin || inX > cellPx - margin || inY < margin || inY > cellPx - margin) return null
                return row * cols + column
            }

            fun extend(cell: Int) {
                val now = pathNow.value
                val last = now.lastOrNull()
                path = when {
                    last == null -> listOf(cell)
                    cell == last -> now
                    now.size >= 2 && cell == now[now.size - 2] -> now.dropLast(1)
                    cell in now -> now
                    WordHuntLayout.adjacent(last, cell, cols) -> now + cell
                    else -> now
                }
            }

            Column(
                modifier = Modifier
                    .testTag("wordHuntBoard")
                    .graphicsLayer {
                        val g = 0.85f + 0.15f * renew.value
                        scaleX = g
                        scaleY = g
                        alpha = renew.value.coerceIn(0f, 1f)
                    }
                    .semantics { contentDescription = description }
                    .pointerInput(page.id, won, cellPx, gapPx) {
                        if (won) return@pointerInput
                        detectDragGestures(
                            onDragStart = { start ->
                                path = emptyList()
                                cellAt(start)?.let { extend(it) }
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                cellAt(change.position)?.let { extend(it) }
                            },
                            onDragEnd = { send(pathNow.value) },
                            onDragCancel = { path = emptyList() },
                        )
                    },
                verticalArrangement = Arrangement.spacedBy(CellGap),
            ) {
                for (row in 0 until rows) {
                    Row(horizontalArrangement = Arrangement.spacedBy(CellGap)) {
                        for (column in 0 until cols) {
                            val index = row * cols + column
                            val isFound = index in foundCells
                            val onPath = index in path
                            GuideMark(isGuided(index) && !won, Radius.tile, evidence = isGuideEvidence(index) && !won) {
                                HuntTile(
                                    letter = puzzle.layout.letters[index].toString(),
                                    found = isFound,
                                    onPath = onPath,
                                    wrong = index in wrongCells,
                                    popped = index in popped,
                                    size = cell,
                                    playing = !won,
                                    stateText = when {
                                        onPath -> selectedText
                                        isFound -> foundText
                                        else -> ""
                                    },
                                    onClick = {
                                        val now = path
                                        val last = now.lastOrNull()
                                        when {
                                            last == null -> path = listOf(index)
                                            index == last -> path = now.dropLast(1)
                                            index in now -> Unit
                                            WordHuntLayout.adjacent(last, index, cols) -> path = now + index
                                            else -> path = listOf(index)
                                        }
                                        haptics.perform(HapticKind.Light)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(Spacing.sm))
        Box(modifier = Modifier.fillMaxWidth().heightIn(min = BottomAreaHeight), contentAlignment = Alignment.Center) {
            if (status == WordleStatus.Won) {
                WordHuntResultCard(page, isFavorite, onToggleFavorite, Modifier.bounceIn(justFinished))
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    val spelled = path.joinToString("") { puzzle.layout.letters[it].toString() }
                    Box(Modifier.heightIn(min = 28.dp), contentAlignment = Alignment.Center) {
                        BasicText(
                            text = spelled.ifEmpty { stringResource(Res.string.wordhunt_hint) },
                            modifier = Modifier.testTag("wordHuntCurrent"),
                            style = if (spelled.isEmpty()) type.body.copy(color = colors.textSecondary, textAlign = TextAlign.Center)
                            else type.title.copy(color = colors.textPrimary, textAlign = TextAlign.Center),
                            maxLines = 1,
                        )
                    }
                    val ink = colors.textPrimary
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md), verticalAlignment = Alignment.CenterVertically) {
                        // Clear and OK are for building a word by taps; a finger drag sends the word when it lifts, so they only show then.
                        if (path.isNotEmpty()) {
                            RoundIconButton(
                                description = stringResource(Res.string.a11y_wordhunt_clear),
                                onClick = { path = emptyList() },
                                enabled = path.isNotEmpty(),
                                tag = "wordHuntClear",
                            ) { drawUndo(ink) }
                            ActionButton(
                                label = stringResource(Res.string.wordhunt_ok),
                                color = GameKind.WordHunt.world,
                                modifier = Modifier.testTag("wordHuntOk"),
                                enabled = path.size >= 2,
                                onClick = { send(path) },
                            )
                        }
                        RoundIconButton(
                            description = stringResource(Res.string.a11y_wordhunt_restart),
                            onClick = {
                                path = emptyList()
                                if (onRestart()) haptics.perform(HapticKind.Light)
                            },
                            enabled = state.found.isNotEmpty() || state.wrong > 0,
                            tag = "wordHuntRestart",
                        ) { drawRestart(ink) }
                    }
                }
            }
        }
        Spacer(Modifier.height(Spacing.md))
    }
}

/**
 * The words of the topic, one under the other: a found one in spaced letters (green), a hidden one as underscores, one for each letter.
 * A hunt with more than three words goes in two columns so the board keeps its room on a short screen.
 */
@Composable
private fun WordSlots(page: WordHuntSnapshot) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val puzzle = page.state.puzzle
    val density = LocalDensity.current
    val foundWords = page.state.found.map { it.word }.toSet()
    val columns = if (puzzle.words.size > 3) puzzle.words.indices.chunked((puzzle.words.size + 1) / 2) else listOf(puzzle.words.indices.toList())
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xl), verticalAlignment = Alignment.Top) {
        for (column in columns) Column(horizontalAlignment = Alignment.CenterHorizontally) {
            for (w in column) {
                val isFound = w in foundWords
                val word = puzzle.words[w]
                BasicText(
                    text = if (isFound) word.toList().joinToString(" ") else List(word.length) { "_" }.joinToString(" "),
                    modifier = Modifier.testTag("wordHuntSlot"),
                    maxLines = 1,
                    softWrap = false,
                    // Sized by the screen and not by the text size setting: the slots only show how many letters a word has, and on a
                    // short screen with big text three lines of them would take the room of the board.
                    style = type.body.copy(color = if (isFound) colors.correctFill else colors.textSecondary, fontSize = with(density) { 15.dp.toSp() }, lineHeight = with(density) { 19.dp.toSp() }),
                )
            }
        }
    }
}

/** One tile: the letter tile of the word puzzle; green when part of a word found, ringed and veiled in the game colour on the path. */
@Composable
private fun HuntTile(
    letter: String,
    found: Boolean,
    onPath: Boolean,
    wrong: Boolean,
    popped: Boolean,
    size: Dp,
    playing: Boolean,
    stateText: String,
    onClick: () -> Unit,
) {
    val colors = BrainScrollTheme.colors
    val world = GameKind.WordHunt.world
    val extraBorder = if (LocalHighContrast.current) 1f else 0f
    val scale by animateFloatAsState(
        targetValue = if (popped) 1.12f else if (onPath) 1.08f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "wordHuntTile",
    )
    Box(
        modifier = Modifier
            .size(size)
            .scale(scale)
            .testTag("wordHuntTile")
            .semantics(mergeDescendants = true) {
                huntLetter = letter
                huntOnPath = onPath
                huntFound = found
                if (stateText.isNotEmpty()) stateDescription = stateText
                role = Role.Button
            }
            .then(
                if (playing) Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onClick)
                else Modifier,
            )
            .then(if (onPath) Modifier.border((3.5f + extraBorder).dp, world, Radius.tile) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        // The tile of the word puzzle, drawn here so the letter follows the size of the cell and not the text size setting: on a short screen
        // with big text the cells are small and a scaled letter would run out of them.
        val density = LocalDensity.current
        val fill = when {
            wrong -> colors.absentFill
            found -> colors.correctFill
            else -> colors.bgSurface.copy(alpha = 0.75f)
        }
        val ink = when {
            wrong -> colors.absentOn
            found -> colors.correctOn
            else -> colors.textPrimary
        }
        Box(
            Modifier.size(size)
                .background(fill, Radius.tile)
                .then(if (!found && !wrong) Modifier.border(2.dp, colors.borderStrong.copy(alpha = 0.4f), Radius.tile) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(text = letter, style = BrainScrollTheme.typography.tile.copy(color = ink, fontSize = with(density) { (size * 0.52f).toSp() }))
        }
        if (onPath) Box(Modifier.size(size).background(world.copy(alpha = 0.3f), Radius.tile))
    }
}

@Composable
private fun WordHuntResultCard(page: WordHuntSnapshot, isFavorite: Boolean, onToggleFavorite: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val world = GameKind.WordHunt.world
    val words = page.state.puzzle.words.size
    val time = formatDuration(page.durationMs)

    Box(modifier = modifier.fillMaxWidth().testTag("wordHuntResultCard").resultSurface(colors.bgSurface, world, Radius.card).padding(Spacing.lg)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            BasicText(
                text = stringResource(Res.string.wordhunt_won),
                modifier = Modifier.padding(horizontal = 36.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = type.title.copy(color = colors.correctFill, textAlign = TextAlign.Center),
            )
            ResultStats(
                summary = stringResource(Res.string.wordhunt_result, words, time),
                stats = listOf(
                    ResultStatData(words.toString(), stringResource(Res.string.result_stat_words), colors.correctFill),
                    ResultStatData(time, stringResource(Res.string.result_stat_time), world),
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

/** A small picture for the thumbnails: a grid of tiles with a path across some of them. */
@Composable
internal fun WordHuntThumbArt(side: Dp) {
    val colors = BrainScrollTheme.colors
    val world = GameKind.WordHunt.world
    Canvas(Modifier.size(side)) {
        val n = 4
        val gap = size.width * 0.05f
        val cell = (size.width - gap * (n - 1)) / n
        val path = listOf(0 to 1, 1 to 1, 2 to 2, 2 to 3)
        for (r in 0 until n) for (c in 0 until n) {
            val on = (r to c) in path
            drawRoundRect(
                color = if (on) world.copy(alpha = 0.9f) else colors.textSecondary.copy(alpha = 0.22f),
                topLeft = Offset(c * (cell + gap), r * (cell + gap)),
                size = Size(cell, cell),
                cornerRadius = CornerRadius(cell * 0.22f),
            )
        }
        // One stroke with round joins, so the corners of the line meet exactly.
        val line = androidx.compose.ui.graphics.Path()
        path.forEachIndexed { i, (r, c) ->
            val x = c * (cell + gap) + cell / 2
            val y = r * (cell + gap) + cell / 2
            if (i == 0) line.moveTo(x, y) else line.lineTo(x, y)
        }
        drawPath(
            line,
            color = colors.textPrimary.copy(alpha = 0.85f),
            style = Stroke(width = cell * 0.16f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
