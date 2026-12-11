package com.mehmtcan.brainscroll.ui.whichcountry

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.a11y_findcapital_shape
import brainscroll.shared.generated.resources.a11y_whichcountry_restart
import brainscroll.shared.generated.resources.a11y_whichcountry_shape
import brainscroll.shared.generated.resources.result_stat_points
import brainscroll.shared.generated.resources.result_stat_right
import brainscroll.shared.generated.resources.result_stat_time
import brainscroll.shared.generated.resources.findcapital_go
import brainscroll.shared.generated.resources.whichcountry_go
import brainscroll.shared.generated.resources.whichcountry_next
import brainscroll.shared.generated.resources.whichcountry_result
import brainscroll.shared.generated.resources.whichcountry_right
import brainscroll.shared.generated.resources.whichcountry_round
import brainscroll.shared.generated.resources.whichcountry_won
import brainscroll.shared.generated.resources.whichcountry_wrong
import com.mehmtcan.brainscroll.daily.formatDuration
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.map.MapView
import com.mehmtcan.brainscroll.game.whichcountry.WhichQuestion
import com.mehmtcan.brainscroll.game.whichcountry.WhichResult
import com.mehmtcan.brainscroll.game.whichcountry.WhichSnapshot
import com.mehmtcan.brainscroll.game.whichcountry.WhichStatus
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.WordleStatus
import com.mehmtcan.brainscroll.ui.anglesense.ActionButton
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

/** The id of the country shown on the page, for tests. */
internal val WhichAnswerKey = SemanticsPropertyKey<String>("WhichAnswer")
private var SemanticsPropertyReceiver.whichAnswer by WhichAnswerKey

private val BottomAreaHeight = 64.dp

/**
 * One full-screen page of the feed: a country drawn alone (its outline, nothing around it) and four names. The player picks one.
 * Right or wrong, nothing in between: the page then turns the country green or red and marks the right name until the next question.
 */
@Composable
fun WhichCountryPage(
    page: WhichSnapshot,
    onRestart: () -> Boolean,
    onSubmit: (String) -> WhichResult,
    onNext: () -> Boolean,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val haptics = LocalHaptics.current
    val state = page.state
    val over = state.status != WhichStatus.Playing
    val reveal = state.reveal
    val world = page.kind.world
    // While an answer is shown the question is the one that was answered (the state already points at the next one).
    val question = reveal?.question ?: state.question
    val round = minOf(state.picks.size + if (reveal == null) 1 else 0, state.puzzle.rounds)

    // Long enough to see the right name before the result card takes the place of the message.
    val status = rememberSettledStatus(if (over) WordleStatus.Won else WordleStatus.Playing, 900L)
    OutcomeHaptics(status, page.id)
    val justFinished = rememberJustFinished(status)

    val answering = reveal == null && !over
    val message = when {
        reveal == null -> stringResource(if (state.puzzle.capital) Res.string.findcapital_go else Res.string.whichcountry_go)
        reveal.correct -> stringResource(Res.string.whichcountry_right)
        else -> stringResource(Res.string.whichcountry_wrong, state.puzzle.label(question.country, page.language))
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
            text = stringResource(Res.string.whichcountry_round, round, state.puzzle.rounds, state.total),
            textColor = if (over) colors.correctFill else colors.textSecondary,
        )
        // What to do is at the top, big and in the colour of the game: the capital and the country games look alike, and under the names
        // it was too easy to take for a caption of the answers.
        if (reveal == null && !over) {
            Spacer(Modifier.height(Spacing.sm))
            BasicText(
                text = message,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("whichMessage")
                    .semantics { liveRegion = LiveRegionMode.Polite },
                style = type.title.copy(color = world, textAlign = TextAlign.Center),
            )
        }
        Spacer(Modifier.height(Spacing.sm))

        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            WhichShapeView(question = question, reveal = reveal?.correct, modifier = Modifier.fillMaxSize(), kind = page.kind, countryName = if (state.countryShown) question.country.name(page.language) else null)
        }

        Spacer(Modifier.height(Spacing.sm))
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            for (pair in question.options.chunked(2)) {
                // Both names of a row are as tall as the taller one, whether a name takes one line or two.
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    for (option in pair) {
                        OptionButton(
                            name = state.puzzle.label(option, page.language),
                            tag = "whichOption_${option.id}",
                            fill = when {
                                reveal != null && option.id == question.country.id -> colors.correctFill
                                reveal != null && option.id == reveal.pick -> colors.error.copy(alpha = 0.85f)
                                else -> colors.bgSurface
                            },
                            textColor = if (reveal != null && (option.id == question.country.id || option.id == reveal.pick)) Color.White else colors.textPrimary,
                            dim = (reveal != null && option.id != question.country.id && option.id != reveal.pick) || (reveal == null && option.id in state.eliminated),
                            ring = reveal == null && state.answerShown && option.id == question.country.id,
                            onClick = if (answering && option.id !in state.eliminated) ({ if (onSubmit(option.id) != WhichResult.Ignored) haptics.perform(HapticKind.Light) }) else null,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(Spacing.sm))
        Box(modifier = Modifier.fillMaxWidth().heightIn(min = BottomAreaHeight), contentAlignment = Alignment.Center) {
            if (status != WordleStatus.Playing) {
                WhichResultCard(page, isFavorite, onToggleFavorite, Modifier.bounceIn(justFinished))
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    if (reveal != null) {
                        BasicText(
                            text = message,
                            modifier = Modifier
                                .padding(horizontal = Spacing.md)
                                .testTag("whichMessage")
                                .semantics { liveRegion = LiveRegionMode.Polite },
                            style = type.body.copy(color = messageColor, textAlign = TextAlign.Center),
                        )
                    }
                    if (reveal != null && !over) {
                        ActionButton(stringResource(Res.string.whichcountry_next), world, Modifier.testTag("whichNext")) {
                            if (onNext()) haptics.perform(HapticKind.Light)
                        }
                    } else if (!over) {
                        val ink = colors.textPrimary
                        RoundIconButton(
                            description = stringResource(Res.string.a11y_whichcountry_restart),
                            onClick = { if (onRestart()) haptics.perform(HapticKind.Light) },
                            enabled = state.picks.isNotEmpty(),
                            tag = "whichRestart",
                        ) { drawRestart(ink) }
                    }
                }
            }
        }
        Spacer(Modifier.height(Spacing.md))
    }
}

/** One of the four names. With no [onClick] (an answer is shown) the button only shows; [dim] fades the names that are neither right nor chosen. */
@Composable
private fun OptionButton(name: String, tag: String, fill: Color, textColor: Color, dim: Boolean, ring: Boolean, onClick: (() -> Unit)?, modifier: Modifier = Modifier) {
    val type = BrainScrollTheme.typography
    val ringColor = BrainScrollTheme.colors.correctFill
    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .testTag(tag)
            .clip(RoundedCornerShape(16.dp))
            .background(fill)
            .then(if (ring) Modifier.border(3.dp, ringColor, RoundedCornerShape(16.dp)) else Modifier)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier.semantics { role = Role.Button })
            .padding(horizontal = Spacing.sm, vertical = Spacing.sm),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = name,
            style = type.body.copy(color = if (dim) textColor.copy(alpha = 0.45f) else textColor, textAlign = TextAlign.Center),
            maxLines = 2,
        )
    }
}

/**
 * The country of a question alone in a rounded panel, as big as the panel allows. [reveal] is null while the question is open (the
 * country is in the colour of the game); after the answer it is green if the name was right, red if not.
 */
@Composable
internal fun WhichShapeView(question: WhichQuestion, reveal: Boolean?, modifier: Modifier = Modifier, kind: GameKind = GameKind.WhichCountry, countryName: String? = null) {
    val colors = BrainScrollTheme.colors
    val world = kind.world
    val density = LocalDensity.current
    val description = stringResource(if (kind == GameKind.FindCapital) Res.string.a11y_findcapital_shape else Res.string.a11y_whichcountry_shape)

    BoxWithConstraints(modifier.clip(Radius.card).background(colors.bgSurface)) {
        val width = with(density) { maxWidth.toPx() }
        val height = with(density) { maxHeight.toPx() }
        val path = remember(question, width, height) {
            val view = MapView(question.window, width * 0.86f, height * 0.86f)
            val dx = width * 0.07f
            val dy = height * 0.07f
            Path().apply {
                fillType = PathFillType.EvenOdd
                for (polygon in question.country.polygons) {
                    val rings = view.screenRings(polygon) ?: continue
                    for (ring in rings) {
                        var i = 0
                        while (i < ring.size) {
                            if (i == 0) moveTo(ring[0] + dx, ring[1] + dy) else lineTo(ring[i] + dx, ring[i + 1] + dy)
                            i += 2
                        }
                        close()
                    }
                }
            }
        }
        val fill = when (reveal) {
            null -> world
            true -> colors.correctFill
            false -> colors.error.copy(alpha = 0.85f)
        }
        Canvas(
            Modifier
                .fillMaxSize()
                .testTag("whichShape")
                .semantics {
                    contentDescription = description
                    whichAnswer = question.country.id
                },
        ) {
            drawPath(path, fill)
            drawPath(path, colors.bgPage, style = Stroke(width = 1.dp.toPx()))
        }
        // The guide's first hint in a capital run: the name of the country, written over the shape.
        if (countryName != null) {
            BasicText(
                text = countryName,
                modifier = Modifier
                    .align(Alignment.Center)
                    .testTag("whichCountryName")
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.bgPage.copy(alpha = 0.78f))
                    .padding(horizontal = Spacing.md, vertical = Spacing.xs),
                style = BrainScrollTheme.typography.title.copy(color = colors.textPrimary, textAlign = TextAlign.Center),
            )
        }
    }
}

@Composable
private fun WhichResultCard(page: WhichSnapshot, isFavorite: Boolean, onToggleFavorite: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val world = page.kind.world
    val state = page.state

    Box(modifier = modifier.fillMaxWidth().testTag("whichResultCard").resultSurface(colors.bgSurface, world, Radius.card).padding(Spacing.lg)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            BasicText(
                text = stringResource(Res.string.whichcountry_won),
                modifier = Modifier.padding(horizontal = 36.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = type.title.copy(color = colors.correctFill, textAlign = TextAlign.Center),
            )
            ResultStats(
                summary = stringResource(Res.string.whichcountry_result, state.total, state.best),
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

/** A small picture for the thumbnails: one outline alone, with four dots (the names) under it. */
@Composable
internal fun WhichCountryThumbArt(side: Dp, capital: Boolean = false) {
    val colors = BrainScrollTheme.colors
    val world = (if (capital) GameKind.FindCapital else GameKind.WhichCountry).world
    Canvas(Modifier.size(side)) {
        val s = size.width
        val p = Path()
        // A wide, low outline up top; the four names under it with a margin all round.
        listOf(0.18f to 0.22f, 0.40f to 0.10f, 0.62f to 0.12f, 0.82f to 0.24f, 0.76f to 0.36f, 0.60f to 0.46f, 0.40f to 0.42f, 0.24f to 0.40f)
            .forEachIndexed { i, (x, y) -> if (i == 0) p.moveTo(s * x, s * y) else p.lineTo(s * x, s * y) }
        p.close()
        drawPath(p, world)
        drawPath(p, colors.bgPage, style = Stroke(width = s * 0.015f))
        // The capital game marks the capital: a dot with a ring on the outline.
        if (capital) {
            drawCircle(colors.bgPage, radius = s * 0.055f, center = androidx.compose.ui.geometry.Offset(s * 0.5f, s * 0.26f))
            drawCircle(colors.correctFill, radius = s * 0.032f, center = androidx.compose.ui.geometry.Offset(s * 0.5f, s * 0.26f))
        }
        val w = s * 0.38f
        val h = s * 0.12f
        for (row in 0..1) for (col in 0..1) {
            val x = s * 0.10f + col * (w + s * 0.04f)
            val y = s * 0.58f + row * (h + s * 0.04f)
            drawRoundRect(
                if (row == 0 && col == 1) colors.correctFill else colors.textSecondary.copy(alpha = 0.35f),
                topLeft = androidx.compose.ui.geometry.Offset(x, y),
                size = androidx.compose.ui.geometry.Size(w, h),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.04f),
            )
        }
    }
}
