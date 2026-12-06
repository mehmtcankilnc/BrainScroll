package com.mehmtcan.brainscroll.ui.findcountry

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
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
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.a11y_findcountry_map
import brainscroll.shared.generated.resources.a11y_findcountry_restart
import brainscroll.shared.generated.resources.findcountry_go
import brainscroll.shared.generated.resources.findcountry_next
import brainscroll.shared.generated.resources.findcountry_result
import brainscroll.shared.generated.resources.findcountry_right
import brainscroll.shared.generated.resources.findcountry_round
import brainscroll.shared.generated.resources.findcountry_won
import brainscroll.shared.generated.resources.findcountry_wrong
import brainscroll.shared.generated.resources.findcountry_wrong_sea
import brainscroll.shared.generated.resources.result_stat_points
import brainscroll.shared.generated.resources.result_stat_right
import brainscroll.shared.generated.resources.result_stat_time
import com.mehmtcan.brainscroll.daily.formatDuration
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.findcountry.FindGame
import com.mehmtcan.brainscroll.game.findcountry.FindQuestion
import com.mehmtcan.brainscroll.game.findcountry.FindResult
import com.mehmtcan.brainscroll.game.findcountry.FindSnapshot
import com.mehmtcan.brainscroll.game.findcountry.FindStatus
import com.mehmtcan.brainscroll.game.map.MapCountry
import com.mehmtcan.brainscroll.game.map.MapView
import com.mehmtcan.brainscroll.game.map.WorldMap
import com.mehmtcan.brainscroll.game.map.interiorPoint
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

/** The id of the country asked on the page, for tests. */
internal val FindAnswerKey = SemanticsPropertyKey<String>("FindAnswer")
private var SemanticsPropertyReceiver.findAnswer by FindAnswerKey

/** A point inside the country asked, in pixels of the map, as "x,y", for tests (empty if it is not on the screen). */
internal val FindTargetPointKey = SemanticsPropertyKey<String>("FindTargetPoint")
private var SemanticsPropertyReceiver.findTargetPoint by FindTargetPointKey

private val BottomAreaHeight = 100.dp

/** How close to a country a tap still counts as on it: a finger is wider than a small island. */
private val TapTolerance = 14.dp

/**
 * One full-screen page of the feed: the name of a country and a map (a whole continent, a region or a close view of a small country,
 * by the level). The player taps the country. Right or wrong, nothing in between: the page then marks the country (green) and, if
 * another one was tapped, that one (red), until the next question is asked.
 */
@Composable
fun FindCountryPage(
    page: FindSnapshot,
    onRestart: () -> Boolean,
    onSubmit: (String) -> FindResult,
    onNext: () -> Boolean,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val haptics = LocalHaptics.current
    val state = page.state
    val over = state.status != FindStatus.Playing
    val reveal = state.reveal
    val world = GameKind.FindCountry.world
    // While an answer is shown the question is the one that was answered (the state already points at the next one).
    val question = reveal?.question ?: state.question
    val map = state.puzzle.map
    val round = minOf(state.picks.size + if (reveal == null) 1 else 0, state.puzzle.rounds)

    // Long enough to see where the country was before the result card takes the place of the message.
    val status = rememberSettledStatus(if (over) WordleStatus.Won else WordleStatus.Playing, 900L)
    OutcomeHaptics(status, page.id)
    val justFinished = rememberJustFinished(status)

    val answering = reveal == null && !over
    val pickedName = reveal?.pick?.let { map[it]?.name(page.language) }
    val message = when {
        reveal == null -> stringResource(Res.string.findcountry_go)
        reveal.correct -> stringResource(Res.string.findcountry_right)
        pickedName != null -> stringResource(Res.string.findcountry_wrong, pickedName)
        else -> stringResource(Res.string.findcountry_wrong_sea)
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
            text = stringResource(Res.string.findcountry_round, round, state.puzzle.rounds, state.total),
            textColor = if (over) colors.correctFill else colors.textSecondary,
        )
        Spacer(Modifier.height(Spacing.sm))
        BasicText(
            text = question.country.name(page.language),
            modifier = Modifier.testTag("findName"),
            style = type.title.copy(color = colors.textPrimary, textAlign = TextAlign.Center),
            maxLines = 2,
        )
        Spacer(Modifier.height(Spacing.sm))

        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            FindMapView(
                map = map,
                question = question,
                pick = reveal?.pick,
                answered = reveal != null,
                language = page.language,
                onTap = if (answering) { pick -> if (onSubmit(pick) != FindResult.Ignored) haptics.perform(HapticKind.Light) } else null,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Spacer(Modifier.height(Spacing.sm))
        Box(modifier = Modifier.fillMaxWidth().heightIn(min = BottomAreaHeight), contentAlignment = Alignment.Center) {
            if (status != WordleStatus.Playing) {
                FindResultCard(page, isFavorite, onToggleFavorite, Modifier.bounceIn(justFinished))
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    BasicText(
                        text = message,
                        modifier = Modifier
                            .padding(horizontal = Spacing.md)
                            .testTag("findMessage")
                            .semantics { liveRegion = LiveRegionMode.Polite },
                        style = type.body.copy(color = messageColor, textAlign = TextAlign.Center),
                    )
                    if (reveal != null && !over) {
                        ActionButton(stringResource(Res.string.findcountry_next), world, Modifier.testTag("findNext")) {
                            if (onNext()) haptics.perform(HapticKind.Light)
                        }
                    } else if (!over) {
                        val ink = colors.textPrimary
                        RoundIconButton(
                            description = stringResource(Res.string.a11y_findcountry_restart),
                            onClick = { if (onRestart()) haptics.perform(HapticKind.Light) },
                            enabled = state.picks.isNotEmpty(),
                            tag = "findRestart",
                        ) { drawRestart(ink) }
                    }
                }
            }
        }
        Spacer(Modifier.height(Spacing.md))
    }
}

/** A country drawn on the screen: its id and its outline as one path (holes cut out). */
private class DrawnCountry(val country: MapCountry, val path: Path)

/**
 * The map of a question in a rounded panel. The countries are drawn grey on a dark sea; once [answered] the country asked is green
 * and a wrong country tapped is red. A tap on a country (or near one) calls [onTap] with its id, a tap on the sea with [FindGame.SEA];
 * with no [onTap] the map only shows. A map is only tapped, never dragged, so a swipe on it still goes to the next page.
 */
@Composable
internal fun FindMapView(
    map: WorldMap,
    question: FindQuestion,
    pick: String?,
    answered: Boolean,
    onTap: ((String) -> Unit)?,
    language: Language,
    modifier: Modifier = Modifier,
) {
    val colors = BrainScrollTheme.colors
    val world = GameKind.FindCountry.world
    val density = LocalDensity.current
    val tolerance = with(density) { TapTolerance.toPx() }
    val description = stringResource(Res.string.a11y_findcountry_map, question.country.name(language))

    BoxWithConstraints(modifier.clip(Radius.card).background(colors.bgSurface)) {
        val width = with(density) { maxWidth.toPx() }
        val height = with(density) { maxHeight.toPx() }
        val view = remember(question.window, width, height) { MapView(question.window, width, height) }
        val drawn = remember(map, view) {
            map.countries.mapNotNull { country ->
                val path = Path().apply { fillType = PathFillType.EvenOdd }
                var any = false
                for (polygon in country.polygons) {
                    val rings = view.screenRings(polygon) ?: continue
                    for (ring in rings) {
                        var i = 0
                        while (i < ring.size) {
                            if (i == 0) path.moveTo(ring[0], ring[1]) else path.lineTo(ring[i], ring[i + 1])
                            i += 2
                        }
                        path.close()
                        any = true
                    }
                }
                val b = path.getBounds()
                if (any && b.right >= 0f && b.left <= width && b.bottom >= 0f && b.top <= height) DrawnCountry(country, path) else null
            }
        }
        val target = question.country
        val targetPoint = remember(view, target) { view.interiorPoint(target) }
        val land = colors.bgRaised
        val border = colors.bgPage
        val tapped = remember(question) { mutableStateOf<Offset?>(null) }
        var lastTap by tapped
        Canvas(
            Modifier
                .fillMaxSize()
                .testTag("findMap")
                .semantics {
                    contentDescription = description
                    findAnswer = target.id
                    findTargetPoint = targetPoint?.let { "${it.first.toInt()},${it.second.toInt()}" } ?: ""
                }
                .then(
                    if (onTap != null) Modifier.pointerInput(view, map) {
                        detectTapGestures { offset ->
                            lastTap = offset
                            onTap(view.countryAt(map, offset.x, offset.y, tolerance)?.id ?: FindGame.SEA)
                        }
                    } else Modifier,
                ),
        ) {
            for (d in drawn) {
                val fill = when {
                    answered && d.country.id == target.id -> colors.correctFill
                    answered && d.country.id == pick && pick != target.id -> colors.error.copy(alpha = 0.85f)
                    else -> land
                }
                drawPath(d.path, fill)
                drawPath(d.path, border, style = Stroke(width = 1.dp.toPx()))
            }
            if (answered) {
                // A ring around the country asked, so a small one is easy to find after a wrong tap.
                targetPoint?.let { drawCircle(colors.correctFill, radius = 22.dp.toPx(), center = Offset(it.first, it.second), style = Stroke(width = 2.dp.toPx())) }
                if (pick == FindGame.SEA) lastTap?.let { drawCircle(colors.error, radius = 10.dp.toPx(), center = it, style = Stroke(width = 2.dp.toPx())) }
            }
        }
    }
}

@Composable
private fun FindResultCard(page: FindSnapshot, isFavorite: Boolean, onToggleFavorite: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val world = GameKind.FindCountry.world
    val state = page.state

    Box(modifier = modifier.fillMaxWidth().testTag("findResultCard").resultSurface(colors.bgSurface, world, Radius.card).padding(Spacing.lg)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            BasicText(
                text = stringResource(Res.string.findcountry_won),
                modifier = Modifier.padding(horizontal = 36.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = type.title.copy(color = colors.correctFill, textAlign = TextAlign.Center),
            )
            ResultStats(
                summary = stringResource(Res.string.findcountry_result, state.total, state.best),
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

/** A small picture for the thumbnails: a few country shapes side by side, one of them lit. */
@Composable
internal fun FindCountryThumbArt(side: Dp) {
    val colors = BrainScrollTheme.colors
    val world = GameKind.FindCountry.world
    Canvas(Modifier.size(side)) {
        val s = size.width
        fun blob(points: List<Pair<Float, Float>>, fill: Color) {
            val p = Path()
            points.forEachIndexed { i, (x, y) -> if (i == 0) p.moveTo(s * x, s * y) else p.lineTo(s * x, s * y) }
            p.close()
            drawPath(p, fill)
            drawPath(p, colors.bgPage, style = Stroke(width = s * 0.015f))
        }
        val land = colors.textSecondary.copy(alpha = 0.35f)
        blob(listOf(0.12f to 0.30f, 0.38f to 0.18f, 0.52f to 0.34f, 0.46f to 0.62f, 0.22f to 0.70f, 0.10f to 0.50f), land)
        blob(listOf(0.52f to 0.34f, 0.74f to 0.22f, 0.90f to 0.40f, 0.80f to 0.66f, 0.58f to 0.74f, 0.46f to 0.62f), world)
        blob(listOf(0.22f to 0.70f, 0.46f to 0.62f, 0.58f to 0.74f, 0.50f to 0.90f, 0.30f to 0.88f), land)
        drawCircle(colors.textPrimary, radius = s * 0.04f, center = Offset(s * 0.70f, s * 0.46f))
    }
}
