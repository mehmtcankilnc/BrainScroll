package com.mehmtcan.brainscroll.ui.wordladder

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.a11y_wordladder_board
import brainscroll.shared.generated.resources.a11y_wordladder_restart
import brainscroll.shared.generated.resources.a11y_wordladder_typed
import brainscroll.shared.generated.resources.key_enter
import brainscroll.shared.generated.resources.wordladder_onestep
import brainscroll.shared.generated.resources.wordladder_short
import brainscroll.shared.generated.resources.a11y_wordladder_undo
import brainscroll.shared.generated.resources.result_stat_fewest
import brainscroll.shared.generated.resources.result_stat_steps
import brainscroll.shared.generated.resources.result_stat_time
import brainscroll.shared.generated.resources.wordladder_hint
import brainscroll.shared.generated.resources.wordladder_result
import brainscroll.shared.generated.resources.wordladder_steps
import brainscroll.shared.generated.resources.wordladder_target
import brainscroll.shared.generated.resources.wordladder_unknown
import brainscroll.shared.generated.resources.wordladder_won
import com.mehmtcan.brainscroll.daily.formatDuration
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.wordladder.WordLadderResult
import com.mehmtcan.brainscroll.game.wordladder.WordLadderSnapshot
import com.mehmtcan.brainscroll.game.wordladder.WordLadderStatus
import com.mehmtcan.brainscroll.game.wordle.WordleStatus
import com.mehmtcan.brainscroll.ui.components.Chip
import com.mehmtcan.brainscroll.ui.components.HeartButton
import com.mehmtcan.brainscroll.ui.components.LanguageFlagButton
import com.mehmtcan.brainscroll.ui.components.LetterTile
import com.mehmtcan.brainscroll.ui.components.ResultStatData
import com.mehmtcan.brainscroll.ui.components.ResultStats
import com.mehmtcan.brainscroll.ui.components.RoundIconButton
import com.mehmtcan.brainscroll.ui.components.TileState
import com.mehmtcan.brainscroll.ui.feed.GuideMark
import com.mehmtcan.brainscroll.ui.feed.isGuided
import com.mehmtcan.brainscroll.ui.feed.swipeHintText
import com.mehmtcan.brainscroll.ui.haptics.HapticKind
import com.mehmtcan.brainscroll.ui.haptics.LocalHaptics
import com.mehmtcan.brainscroll.ui.haptics.OutcomeHaptics
import com.mehmtcan.brainscroll.ui.motion.LocalReduceMotion
import com.mehmtcan.brainscroll.ui.motion.Motion
import com.mehmtcan.brainscroll.ui.motion.bounceIn
import com.mehmtcan.brainscroll.ui.motion.popOnAppear
import com.mehmtcan.brainscroll.ui.motion.rememberJustFinished
import com.mehmtcan.brainscroll.ui.motion.rememberSettledStatus
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.Radius
import com.mehmtcan.brainscroll.ui.theme.Spacing
import com.mehmtcan.brainscroll.ui.theme.resultSurface
import com.mehmtcan.brainscroll.ui.theme.world
import com.mehmtcan.brainscroll.ui.tubes.drawRestart
import com.mehmtcan.brainscroll.ui.tubes.drawUndo
import com.mehmtcan.brainscroll.ui.wordle.LanguageSwitch
import com.mehmtcan.brainscroll.ui.wordle.WordleKeyboard
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val TileGap = 5.dp
private val MaxTile = 56.dp
private val OldTile = 38.dp
private val TargetTile = 34.dp
/** At least this high, the same as the word puzzle, so the page does not jump between them. */
private val BottomAreaHeight = 230.dp

/** The letters typed so far in the input row, for tests. */
internal val WordLadderLetterKey = SemanticsPropertyKey<String>("WordLadderLetter")
private var SemanticsPropertyReceiver.ladderLetter by WordLadderLetterKey

/**
 * One full-screen page of the feed: the steps made and the fewest possible, the target word, the ladder of words so far (the first is the
 * start word, the last one is the word the player stands on), the row where the next word is typed with the keyboard of the word puzzle, and
 * the undo and restart buttons. A letter of a word is green when the target has the same letter in the same place. The result takes the
 * place of the keyboard when the target is reached.
 */
@Composable
fun WordLadderPage(
    page: WordLadderSnapshot,
    onSubmit: (String) -> WordLadderResult,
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
    val won = state.status == WordLadderStatus.Won
    val target = state.puzzle.target
    // The word being typed. It starts again after every step, an undo and a restart.
    var typed by remember(page.id, state.steps) { mutableStateOf("") }
    var message by remember(page.id) { mutableStateOf<StringResource?>(null) }
    var messageTick by remember(page.id) { mutableStateOf(0) }
    LaunchedEffect(messageTick) {
        if (messageTick > 0) {
            delay(1_800)
            message = null
        }
    }
    fun say(text: StringResource) {
        message = text
        messageTick++
        haptics.perform(HapticKind.Warning)
    }

    // When the language is switched on this page the ladder is made again: it grows in. A page that is merely shown does not.
    val firstId = remember { page.id }
    val renew = remember(page.id) { Animatable(if (page.id == firstId && !growIn) 1f else if (reduceMotion) 0.3f else 0f) }
    LaunchedEffect(page.id) {
        if (renew.value < 1f) renew.animateTo(1f, if (reduceMotion) tween(Motion.FAST) else tween(Motion.SLOW, easing = Motion.Overshoot))
    }

    // A step forward flips the new word in and shrinks the old one into the ladder; undo, restart and a page that is only shown do not.
    val lastSize = remember(page.id) { intArrayOf(state.chain.size) }
    val grew = state.chain.size > lastSize[0]
    SideEffect { lastSize[0] = state.chain.size }

    // The result and the buzz wait a moment so the last step can be seen.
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
                    text = stringResource(Res.string.wordladder_steps, state.steps, state.puzzle.par),
                    textColor = if (won) colors.correctFill else colors.textSecondary,
                )
            }
            if (languageSwitch != null) LanguageFlagButton(languageSwitch.language, languageSwitch.description, languageSwitch.languages, languageSwitch.onSelect, locked = languageSwitch.locked)
        }
        Spacer(Modifier.height(Spacing.sm))

        val boardDescription = stringResource(Res.string.a11y_wordladder_board, state.puzzle.start, target, state.steps, state.puzzle.par)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .graphicsLayer {
                    val g = 0.85f + 0.15f * renew.value
                    scaleX = g
                    scaleY = g
                    alpha = renew.value.coerceIn(0f, 1f)
                }
                .testTag("wordLadderBoard")
                .semantics { contentDescription = boardDescription },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // The target.
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                BasicText(stringResource(Res.string.wordladder_target), style = type.caption.copy(color = colors.textSecondary))
                Row(horizontalArrangement = Arrangement.spacedBy(TileGap), modifier = Modifier.testTag("wordLadderTarget")) {
                    target.forEach { LetterTile(it.toString(), TileState.Correct, size = TargetTile) }
                }
            }
            Spacer(Modifier.height(Spacing.md))

            // The ladder: the words before the one the player stands on scroll in the room that is left; that word and the row the
            // next word is typed in stay on show under them.
            BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
                val tile: Dp = minOf(MaxTile, (maxWidth - TileGap * 4) / 5)
                val last = state.chain.lastIndex
                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                    val scroll = rememberScrollState()
                    LaunchedEffect(state.chain.size) { scroll.animateScrollTo(scroll.maxValue) }
                    Box(Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(scroll), contentAlignment = Alignment.TopCenter) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(TileGap)) {
                            state.chain.take(last).forEachIndexed { index, word ->
                                key(index, word) {
                                    OldRow(word, target, from = tile, shrink = grew && index == last - 1 && !reduceMotion)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(TileGap))
                    // The word the player stands on.
                    Row(horizontalArrangement = Arrangement.spacedBy(TileGap), modifier = Modifier.testTag("wordLadderCurrent")) {
                        key(state.chain.size) {
                            state.current.forEachIndexed { place, letter ->
                                GuideMark(isGuided(place) && !won, Radius.tile) {
                                    FlipTile(letter.toString(), if (letter == target[place]) TileState.Correct else TileState.Filled, animate = grew && !reduceMotion, delayMillis = place * Motion.FLIP_STAGGER, size = tile)
                                }
                            }
                        }
                    }
                    if (!won) {
                        // The row of the next word: what was typed so far, then empty boxes.
                        Spacer(Modifier.height(TileGap))
                        val typedDescription = stringResource(Res.string.a11y_wordladder_typed, typed)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(TileGap),
                            modifier = Modifier.testTag("wordLadderInput").semantics { contentDescription = typedDescription; ladderLetter = typed },
                        ) {
                            repeat(5) { place ->
                                val letter = typed.getOrNull(place)
                                LetterTile(letter?.toString() ?: "", if (letter == null) TileState.Empty else TileState.Filled, modifier = Modifier.popOnAppear(letter != null), size = tile)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(Spacing.sm))
        Column(Modifier.fillMaxWidth().heightIn(min = BottomAreaHeight), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            if (won) {
                WordLadderResultCard(page, isFavorite, onToggleFavorite, Modifier.bounceIn(justFinished))
            } else {
                val ink = colors.textPrimary
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    RoundIconButton(
                        description = stringResource(Res.string.a11y_wordladder_undo),
                        onClick = { if (onUndo()) haptics.perform(HapticKind.Light) },
                        enabled = page.canUndo,
                        tag = "wordLadderUndo",
                    ) { drawUndo(ink) }
                    val shown = message
                    BasicText(
                        text = stringResource(shown ?: Res.string.wordladder_hint),
                        style = type.caption.copy(color = if (shown != null) colors.error else colors.textSecondary, textAlign = TextAlign.Center),
                        modifier = Modifier.weight(1f).padding(horizontal = Spacing.sm).semantics { liveRegion = LiveRegionMode.Polite },
                    )
                    RoundIconButton(
                        description = stringResource(Res.string.a11y_wordladder_restart),
                        onClick = { if (onRestart()) haptics.perform(HapticKind.Light) },
                        enabled = state.steps > 0,
                        tag = "wordLadderRestart",
                    ) { drawRestart(ink) }
                }
                Spacer(Modifier.height(Spacing.xs))
                WordleKeyboard(
                    language = page.language,
                    letterStates = emptyMap(),
                    enterLabel = stringResource(Res.string.key_enter),
                    onLetter = { if (typed.length < 5) typed += it },
                    onBackspace = { typed = typed.dropLast(1) },
                    onEnter = {
                        when (onSubmit(typed)) {
                            WordLadderResult.TooShort -> say(Res.string.wordladder_short)
                            WordLadderResult.NotOneLetter -> say(Res.string.wordladder_onestep)
                            WordLadderResult.NotAWord -> say(Res.string.wordladder_unknown)
                            WordLadderResult.Moved -> haptics.perform(HapticKind.Medium)
                            else -> Unit
                        }
                    },
                )
            }
        }
        Spacer(Modifier.height(Spacing.md))
    }
}

/** A word of the ladder that is left behind: smaller and a little dimmer. With [shrink] it was the current word a moment ago and gets small. */
@Composable
private fun OldRow(word: String, target: String, from: Dp, shrink: Boolean) {
    val progress = remember { Animatable(if (shrink) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (progress.value < 1f) progress.animateTo(1f, tween(Motion.SLOW, easing = Motion.Standard))
    }
    val p = progress.value
    Row(horizontalArrangement = Arrangement.spacedBy(TileGap), modifier = Modifier.alpha(1f - 0.22f * p).testTag("wordLadderOldRow")) {
        word.forEachIndexed { place, letter ->
            LetterTile(letter.toString(), if (letter == target[place]) TileState.Correct else TileState.Filled, size = lerp(from, OldTile, p))
        }
    }
}

/** A tile of the word the player just reached: like a guess of the word puzzle, it turns edge-on and shows its colour on the other side. */
@Composable
private fun FlipTile(letter: String, result: TileState, animate: Boolean, delayMillis: Int, size: Dp) {
    if (!animate) {
        LetterTile(letter, result, size = size)
        return
    }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(delayMillis.toLong())
        progress.animateTo(1f, tween(Motion.FLIP, easing = Motion.Standard))
    }
    val p = progress.value
    LetterTile(
        letter = letter,
        state = if (p < 0.5f) TileState.Filled else result,
        modifier = Modifier.graphicsLayer {
            rotationX = if (p < 0.5f) p * 180f else (p - 1f) * 180f
            cameraDistance = 12f * density
        },
        size = size,
    )
}

@Composable
private fun WordLadderResultCard(page: WordLadderSnapshot, isFavorite: Boolean, onToggleFavorite: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val world = GameKind.WordLadder.world
    val steps = page.state.steps
    val par = page.state.puzzle.par

    Box(modifier = modifier.fillMaxWidth().testTag("wordLadderResultCard").resultSurface(colors.bgSurface, world, Radius.card).padding(Spacing.lg)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            BasicText(
                text = stringResource(Res.string.wordladder_won),
                modifier = Modifier.padding(horizontal = 36.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = type.title.copy(color = colors.correctFill, textAlign = TextAlign.Center),
            )
            ResultStats(
                summary = stringResource(Res.string.wordladder_result, steps, par, formatDuration(page.durationMs)),
                stats = listOf(
                    ResultStatData(steps.toString(), stringResource(Res.string.result_stat_steps), if (steps <= par) colors.correctFill else world),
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
