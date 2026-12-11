@file:OptIn(ExperimentalLayoutApi::class)

package com.mehmtcan.brainscroll.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import com.mehmtcan.brainscroll.ui.motion.LocalReduceMotion
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.lerp
import com.mehmtcan.brainscroll.ui.components.AppOutlinedButton
import com.mehmtcan.brainscroll.ui.components.StarCount
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import brainscroll.shared.generated.resources.tour_daily_text
import brainscroll.shared.generated.resources.tour_daily_title
import androidx.compose.ui.platform.LocalDensity
import brainscroll.shared.generated.resources.tour_hint_text
import brainscroll.shared.generated.resources.tour_hint_title
import brainscroll.shared.generated.resources.tour_feed_text
import brainscroll.shared.generated.resources.tour_feed_title
import kotlinx.coroutines.delay
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.a11y_answer_streak
import brainscroll.shared.generated.resources.a11y_day_streak
import brainscroll.shared.generated.resources.app_name
import brainscroll.shared.generated.resources.home_daily_continue
import brainscroll.shared.generated.resources.home_daily_description
import brainscroll.shared.generated.resources.home_daily_solve
import brainscroll.shared.generated.resources.home_daily_done
import brainscroll.shared.generated.resources.home_daily_offline
import brainscroll.shared.generated.resources.home_daily_play
import brainscroll.shared.generated.resources.home_daily_result
import brainscroll.shared.generated.resources.home_daily_title
import brainscroll.shared.generated.resources.home_fastest_all
import brainscroll.shared.generated.resources.home_fastest_empty
import brainscroll.shared.generated.resources.home_fastest_failed
import brainscroll.shared.generated.resources.home_ranks_gate_text
import brainscroll.shared.generated.resources.home_ranks_gate_title
import brainscroll.shared.generated.resources.sign_in_apple
import brainscroll.shared.generated.resources.sign_in_google
import com.mehmtcan.brainscroll.ui.components.AppleSignInButton
import com.mehmtcan.brainscroll.ui.components.GoogleSignInButton
import com.mehmtcan.brainscroll.ui.components.LineIcon
import com.mehmtcan.brainscroll.ui.social.RanksSignIn
import brainscroll.shared.generated.resources.home_fastest_title
import brainscroll.shared.generated.resources.confirm_cancel
import brainscroll.shared.generated.resources.home_continue_feed
import brainscroll.shared.generated.resources.new_feed_confirm
import brainscroll.shared.generated.resources.new_feed_message
import brainscroll.shared.generated.resources.new_feed_title
import com.mehmtcan.brainscroll.ui.components.ConfirmDialog
import brainscroll.shared.generated.resources.home_feed_edit
import brainscroll.shared.generated.resources.home_feed_edit_description
import brainscroll.shared.generated.resources.home_feed_more
import brainscroll.shared.generated.resources.home_feed_title
import brainscroll.shared.generated.resources.home_freeze_badge
import brainscroll.shared.generated.resources.home_start_feed
import brainscroll.shared.generated.resources.home_waiting_today
import brainscroll.shared.generated.resources.ranks_guesses
import brainscroll.shared.generated.resources.ranks_loading
import brainscroll.shared.generated.resources.ranks_you
import com.mehmtcan.brainscroll.daily.formatDuration
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.line.LineScoring
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.social.DailyRow
import com.mehmtcan.brainscroll.ui.components.AppButton
import com.mehmtcan.brainscroll.ui.components.AppTextButton
import com.mehmtcan.brainscroll.ui.components.ForwardChevron
import com.mehmtcan.brainscroll.ui.components.Chip
import com.mehmtcan.brainscroll.ui.daily.DailyPhase
import com.mehmtcan.brainscroll.ui.daily.DailyViewModel
import com.mehmtcan.brainscroll.ui.daily.DailyGamePhase
import com.mehmtcan.brainscroll.ui.line.LineDoneInfo
import com.mehmtcan.brainscroll.ui.daily.DailyGameUi
import com.mehmtcan.brainscroll.ui.daily.DailyGameViewModel
import com.mehmtcan.brainscroll.ui.daily.FlameIcon
import brainscroll.shared.generated.resources.home_daily_description_board
import brainscroll.shared.generated.resources.home_fastest_game
import brainscroll.shared.generated.resources.ranks_moves
import brainscroll.shared.generated.resources.ranks_stars
import com.mehmtcan.brainscroll.ui.feed.BoltIcon
import com.mehmtcan.brainscroll.ui.pro.StoreButton
import com.mehmtcan.brainscroll.ui.streak.StreakInfoSheet
import com.mehmtcan.brainscroll.ui.streak.StreakKind
import com.mehmtcan.brainscroll.ui.feed.FeedUiState
import com.mehmtcan.brainscroll.ui.feed.FeedViewModel
import com.mehmtcan.brainscroll.ui.motion.popOnIncrease
import com.mehmtcan.brainscroll.ui.social.Access
import com.mehmtcan.brainscroll.ui.social.SocialViewModel
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.textSoft
import com.mehmtcan.brainscroll.ui.theme.Radius
import com.mehmtcan.brainscroll.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource

/** How much of a card the tour lights: its title row. */
private val TOUR_STRIP = 56.dp

/** Number of players the "fastest today" preview shows. */
private const val PREVIEW_ROWS = 3

/**
 * The first tab (docs/decisions.md, Sadeleştirme): a thin streak strip, today's puzzle, the feed settings and a short
 * "fastest today" list. Only the puzzle card has a surface; the rest sits on the page. It reads what the other
 * screens own and sends the player on to them.
 */
@Composable
fun HomeScreen(
    feedViewModel: FeedViewModel,
    dailyViewModel: DailyViewModel,
    dailyGameViewModel: DailyGameViewModel,
    socialViewModel: SocialViewModel,
    onOpenDaily: () -> Unit,
    onOpenRanks: () -> Unit,
    onOpenFeedEditor: () -> Unit,
    onStartFeed: () -> Unit,
    onContinueFeed: () -> Unit,
    modifier: Modifier = Modifier,
    /** The sign-in choices; a guest gets them in the card that takes the place of the tables. Null: no card. */
    signIn: RanksSignIn? = null,
) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography

    val feedState by feedViewModel.state.collectAsStateWithLifecycle()
    val profile by feedViewModel.profile.collectAsStateWithLifecycle()
    val enabled by feedViewModel.enabledGames.collectAsStateWithLifecycle()
    val daily by dailyViewModel.ui.collectAsStateWithLifecycle()
    val dailyGame by dailyGameViewModel.ui.collectAsStateWithLifecycle()
    val preview by socialViewModel.preview.collectAsStateWithLifecycle()
    val social by socialViewModel.ui.collectAsStateWithLifecycle()

    val ready = feedState as? FeedUiState.Ready
    val wordLanguage = ready?.feed?.language ?: daily.language

    // Opened: look again quietly (a result or a new day may have come in while another page was open).
    LaunchedEffect(Unit) {
        feedViewModel.refreshProfile()
        dailyViewModel.onShown()
        dailyGameViewModel.refresh()
    }
    LaunchedEffect(wordLanguage) { socialViewModel.loadPreview(wordLanguage) }

    var streakInfo by remember { mutableStateOf<StreakKind?>(null) }
    var confirmNewFeed by remember { mutableStateOf(false) }
    // Starting a new feed forgets a puzzle that was left half done: ask first, but only when there is one to lose.
    val startNewFeed = { if (ready?.feed?.hasUnfinished == true) confirmNewFeed = true else onStartFeed() }

    // The first-run tour: what the daily card and the feed card are, one stop each. Only on a real first start of the app.
    val intro = LocalIntro.current
    var tourStep by remember { mutableStateOf<Int?>(null) }
    var dailyBounds by remember { mutableStateOf<Rect?>(null) }
    var feedBounds by remember { mutableStateOf<Rect?>(null) }
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    val dailyInView = remember { BringIntoViewRequester() }
    val feedInView = remember { BringIntoViewRequester() }
    LaunchedEffect(intro) {
        if (intro && feedViewModel.shouldShowHomeTour()) {
            delay(TOUR_DELAY_MILLIS) // after the opening animation
            feedViewModel.markHomeTourSeen()
            tourStep = 0
        }
    }
    LaunchedEffect(tourStep) {
        when (tourStep) {
            0 -> dailyInView.bringIntoView()
            1 -> feedInView.bringIntoView()
        }
    }

    Box(modifier = modifier.fillMaxSize().onGloballyPositioned { rootOrigin = it.positionInRoot() }) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Spacer(Modifier.height(Spacing.sm))

        StreakStrip(
            dayStreak = profile.dayStreak.current,
            waitingToday = !profile.dailyDoneToday,
            freezeReady = profile.dayStreak.freezesAvailable > 0,
            onDayStreak = { streakInfo = StreakKind.Daily },
        )

        Box(Modifier.bringIntoViewRequester(dailyInView).onGloballyPositioned { dailyBounds = it.boundsInRoot() }) {
            DailyCard(daily.phase, daily.language, dailyGame, onOpenDaily)
        }

        // One main button on the page: today's puzzle until it is done (or cannot be played), then the feed.
        val dailyDone = if (dailyGame.game == GameKind.Word) {
            daily.phase == DailyPhase.Finished || daily.phase == DailyPhase.Offline || daily.phase == DailyPhase.Unavailable
        } else {
            dailyGame.phase == DailyGamePhase.Finished
        }
        Box(Modifier.bringIntoViewRequester(feedInView).onGloballyPositioned { feedBounds = it.boundsInRoot() }) {
        FeedCard(
            emphasized = dailyDone,
            enabled = feedViewModel.availableGames.filter { it in enabled },
            wordLanguage = wordLanguage,
            onEdit = onOpenFeedEditor,
            onStart = startNewFeed,
            // A feed that was left half done can be gone on with; it is not offered when there is none.
            onContinue = onContinueFeed.takeIf { ready?.feed?.hasUnfinished == true },
        )
        }

        // --- Fastest today ---
        if (social.access == Access.Anonymous && signIn != null) {
            // The tables are for signed-in players only: a guest sees no table at all, just the way in.
            RanksGateCard(signIn)
        } else Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                BasicText(
                    text = if (dailyGame.game == GameKind.Word) stringResource(Res.string.home_fastest_title) + " · " + wordLanguage.name
                    else stringResource(Res.string.home_fastest_game, dailyGame.game.displayName()),
                    style = type.heading.copy(color = colors.textPrimary),
                    modifier = Modifier.weight(1f),
                )
                Chip(text = stringResource(Res.string.home_fastest_all), textColor = colors.textPrimary, onClick = onOpenRanks)
            }
            FastestPreview(preview.rows.take(PREVIEW_ROWS), preview.loading, preview.failed, dailyGame.game)
        }
        Spacer(Modifier.height(Spacing.xl))
    }
    tourStep?.let { step ->
        // Only the title strip of a card is lit: the cards say what they are themselves, the tour says what they do not.
        val strip = with(LocalDensity.current) { TOUR_STRIP.toPx() }
        val inBox = { b: Rect? -> b?.translate(-rootOrigin)?.let { Rect(it.left, it.top, it.right, it.top + minOf(it.height, strip)) } }
        val stops = listOf(
            TourStop(inBox(dailyBounds), stringResource(Res.string.tour_daily_title), stringResource(Res.string.tour_daily_text)),
            TourStop(inBox(feedBounds), stringResource(Res.string.tour_feed_title), stringResource(Res.string.tour_feed_text)),
            // The hint belongs to the puzzle pages, not to this one: nothing is lit.
            TourStop(null, stringResource(Res.string.tour_hint_title), stringResource(Res.string.tour_hint_text)),
        )
        TourOverlay(stops, step, onNext = { tourStep = if (step < stops.lastIndex) step + 1 else null }, onSkip = { tourStep = null })
    }
    if (confirmNewFeed) {
        ConfirmDialog(
            title = stringResource(Res.string.new_feed_title),
            message = stringResource(Res.string.new_feed_message),
            confirmText = stringResource(Res.string.new_feed_confirm),
            cancelText = stringResource(Res.string.confirm_cancel),
            onConfirm = { confirmNewFeed = false; onStartFeed() },
            onCancel = { confirmNewFeed = false },
        )
    }
    when (streakInfo) {
        StreakKind.Daily -> StreakInfoSheet(
            StreakKind.Daily,
            current = profile.dayStreak.current,
            best = profile.dayStreak.best,
            freezes = profile.dayStreak.freezesAvailable,
            onClose = { streakInfo = null },
        )
        StreakKind.Win -> Unit
        null -> Unit
    }
    }
}

/** The name of the app and the day streak. A dot beside the streak says today's puzzle is still open. */
@Composable
private fun StreakStrip(dayStreak: Int, waitingToday: Boolean, freezeReady: Boolean, onDayStreak: () -> Unit) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val waiting = stringResource(Res.string.home_waiting_today)
    val dayDescription = stringResource(Res.string.a11y_day_streak, dayStreak) + if (waitingToday) ", $waiting" else ""
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        // The name of the app on the left; the streaks stay in the top right corner.
        BasicText(
            text = stringResource(Res.string.app_name),
            style = type.title.copy(color = colors.textPrimary),
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        // A streak of zero says nothing: the flame appears with the first puzzle that is done.
        val reduce = LocalReduceMotion.current
        AnimatedVisibility(
            visible = dayStreak > 0,
            enter = if (reduce) EnterTransition.None else fadeIn() + scaleIn(initialScale = 0.6f),
            exit = ExitTransition.None,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                modifier = Modifier
                    .testTag("dayStreak")
                    .semantics(mergeDescendants = true) { contentDescription = dayDescription }
                    .heightIn(min = 48.dp)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onDayStreak),
            ) {
                FlameIcon(colors.streakDay)
                Box(Modifier.popOnIncrease(dayStreak)) {
                    BasicText(dayStreak.toString(), style = type.heading.copy(color = colors.streakDay))
                }
                if (waitingToday) Box(Modifier.size(6.dp).background(colors.streakDay, CircleShape))
            }
        }
        if (freezeReady) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                com.mehmtcan.brainscroll.ui.streak.FreezeIcon(active = true, size = 18.dp)
                BasicText(stringResource(Res.string.home_freeze_badge), style = type.caption.copy(color = colors.textSoft))
            }
        }
        // The store sits at the far right; the streak moves a little to the left of it.
        StoreButton()
    }
}

/**
 * Today's puzzle: the picture and the name of the game of the day (every game comes in turn), a line about it and one
 * outlined button. The whole card opens the daily page, whatever the state is. The word puzzle needs a connection, so
 * the card says so when there is none; the other games are played on the device. The language of the word puzzle is the
 * language of the app, shown as a label.
 */
@Composable
private fun DailyCard(phase: DailyPhase, language: Language, gameUi: DailyGameUi, onOpen: () -> Unit) {
    val doneToday = if (gameUi.game == GameKind.Word) phase == DailyPhase.Finished else gameUi.phase == DailyGamePhase.Finished
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val game = gameUi.game
    Column(
        modifier = Modifier
            .testTag("dailyCard")
            .fillMaxWidth()
            // Once today's puzzle is done the card calms down, so the feed button below is the one thing that stands out.
            .background(lerp(colors.bgSurface, colors.correctFill, if (doneToday) 0.07f else 0.16f), Radius.card)
            .border(1.dp, colors.correctFill.copy(alpha = if (doneToday) 0.2f else 0.45f), Radius.card)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onOpen)
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            BasicText(
                stringResource(Res.string.home_daily_title),
                style = type.title.copy(color = colors.textPrimary),
                modifier = Modifier.weight(1f),
            )
            if (game == GameKind.Word) Chip(text = language.nativeName(), textColor = colors.textSoft)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.lg), verticalAlignment = Alignment.CenterVertically) {
            // The picture gives room to the words when the text is set big (the numbers beside it would break into pieces).
            GameThumbnail(game, language, Modifier.size(DAILY_THUMBNAIL / maxOf(1f, LocalDensity.current.fontScale)))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                BasicText(game.displayName(), style = type.heading.copy(color = colors.textPrimary), modifier = Modifier.testTag("dailyCardGame"))
                if (game == GameKind.Word) {
                    when (phase) {
                        DailyPhase.Intro -> {
                            BasicText(stringResource(Res.string.home_daily_description), style = type.body.copy(color = colors.textSoft))
                        }
                        DailyPhase.Playing -> {
                            BasicText(stringResource(Res.string.home_daily_description), style = type.body.copy(color = colors.textSoft))
                        }
                        DailyPhase.Finished -> {
                            BasicText(stringResource(Res.string.home_daily_done), style = type.body.copy(color = colors.textSoft))
                            AppTextButton(stringResource(Res.string.home_daily_result), onOpen)
                        }
                        DailyPhase.Offline, DailyPhase.Unavailable ->
                            BasicText(stringResource(Res.string.home_daily_offline), style = type.body.copy(color = colors.textSoft))
                        DailyPhase.Loading ->
                            BasicText(stringResource(Res.string.ranks_loading), style = type.body.copy(color = colors.textSoft))
                    }
                } else if (gameUi.phase == DailyGamePhase.Finished) {
                    val result = gameUi.result
                    if (game == GameKind.Line && result != null) {
                        LineDoneInfo(result)
                    } else {
                        BasicText(stringResource(Res.string.home_daily_done), style = type.body.copy(color = colors.textSoft))
                    }
                    AppTextButton(stringResource(Res.string.home_daily_result), onOpen)
                } else {
                    BasicText(stringResource(Res.string.home_daily_description_board), style = type.body.copy(color = colors.textSoft))
                }
            }
        }
        // The one filled button of the page while today's puzzle is open.
        val open = if (game == GameKind.Word) phase == DailyPhase.Intro || phase == DailyPhase.Playing else gameUi.phase != DailyGamePhase.Finished
        if (open) {
            val label = if (game == GameKind.Word && phase == DailyPhase.Playing) Res.string.home_daily_continue else Res.string.home_daily_solve
            AppButton(stringResource(label), onOpen, primary = true, modifier = Modifier.testTag("dailyCardButton"))
        }
    }
}

private val DAILY_THUMBNAIL = 128.dp

/** How many games the feed card shows by name before the rest are counted ("+3 games"). */
private const val FEED_PREVIEW = 3

/**
 * The feed in short: the pictures of the first games that are on, a tile for the rest, the language of the word games
 * and the button that starts the feed. Everything that is not "go" opens the feed editor, where the games are chosen.
 */
@Composable
private fun FeedCard(
    /** True once today's puzzle is done: the feed button is then the main one. */
    emphasized: Boolean,
    enabled: List<GameKind>,
    wordLanguage: Language,
    onEdit: () -> Unit,
    onStart: () -> Unit,
    /** Goes on with the feed that was left half done; null when there is none. */
    onContinue: (() -> Unit)?,
) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val shown = enabled.take(FEED_PREVIEW)
    val more = enabled.size - shown.size
    val tileText = when {
        more > 0 -> stringResource(Res.string.home_feed_more, more)
        else -> null
    }
    val editDescription = stringResource(Res.string.home_feed_edit_description)
    // The card is a surface with a layer behind its content that opens the editor: anywhere on the card but the start
    // button (and the thumbnails' own taps) goes to the editor. The content keeps its own accessibility nodes this way.
    Box(
        modifier = Modifier
            .testTag("feedCard")
            .fillMaxWidth(),
    ) {
    Box(
        Modifier
            .testTag("editFeed")
            .matchParentSize()
            .semantics { contentDescription = editDescription }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onEdit),
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        // The title and, at its right, the way to change what is in the feed.
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            BasicText(stringResource(Res.string.home_feed_title), style = type.title.copy(color = colors.textPrimary), modifier = Modifier.weight(1f))
            AppTextButton(stringResource(Res.string.home_feed_edit), onEdit, Modifier.testTag("editFeedLink"))
        }
        // Names may take two lines (long ones in Spanish or German); every slot reserves both so the pictures keep their size.
        // Four equal slots: the pictures of the first games, then a tile for the rest. Empty slots keep the pictures their size.
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), modifier = Modifier.fillMaxWidth()) {
            shown.forEach { game ->
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    GameThumbnail(game, wordLanguage, Modifier.fillMaxWidth().aspectRatio(1f).testTag("feedThumbnail"))
                    BasicText(text = game.displayName(), style = type.caption.copy(color = colors.textSoft, textAlign = TextAlign.Center), minLines = 2, maxLines = 2, modifier = Modifier.fillMaxWidth())
                }
            }
            if (tileText != null) {
                // The text is part of the tile; the line under the pictures stays empty so the tiles are as tall as they are.
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Column(
                        modifier = Modifier
                            .testTag("feedMore")
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(Radius.control)
                            .background(colors.bgRaised),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        BasicText("+", style = type.display.copy(color = colors.textSoft))
                        BasicText(
                            text = tileText,
                            style = type.caption.copy(color = colors.textSoft, textAlign = TextAlign.Center),
                            maxLines = 1,
                        )
                    }
                    BasicText(text = " ", style = type.caption.copy(color = Color.Transparent), minLines = 2, maxLines = 2)
                }
            }
            repeat(FEED_PREVIEW + 1 - shown.size - if (tileText != null) 1 else 0) { Spacer(Modifier.weight(1f)) }
        }
        if (onContinue != null) {
            // The feed that was left is the main button. A new one is started from the editor, which asks first.
            FeedButton(stringResource(Res.string.home_continue_feed), onContinue, emphasized, Modifier.testTag("continueFeed"))
        } else {
            FeedButton(stringResource(Res.string.home_start_feed), onStart, emphasized, Modifier.testTag("startFeedHome"))
        }
    }
    }
}

/** The feed's button: filled when it is the main thing on the page, only an outline while today's puzzle still is. */
@Composable
private fun FeedButton(text: String, onClick: () -> Unit, emphasized: Boolean, modifier: Modifier = Modifier) {
    if (emphasized) AppButton(text, onClick, modifier, primary = true) else AppOutlinedButton(text, onClick, modifier)
}

/** What a guest sees where the tables would be: a loud card that asks for the sign-in the tables need, with the buttons in it. */
@Composable
private fun RanksGateCard(signIn: RanksSignIn) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    Column(
        modifier = Modifier
            .testTag("ranksGateCard")
            .fillMaxWidth()
            .background(lerp(colors.bgSurface, colors.accent, 0.14f), Radius.card)
            .border(1.5.dp, colors.accent.copy(alpha = 0.6f), Radius.card)
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            LineIcon(LineIcon.Trophy, colors.accent, size = 32.dp)
            BasicText(
                text = stringResource(Res.string.home_ranks_gate_title),
                style = type.title.copy(color = colors.textPrimary),
                modifier = Modifier.weight(1f).semantics { heading() },
            )
        }
        BasicText(stringResource(Res.string.home_ranks_gate_text), style = type.body.copy(color = colors.textSoft))
        // Apple first and filled, Google under it and a step quieter: the order and weight players know from other apps.
        if (signIn.canSignInWithApple) AppleSignInButton(stringResource(Res.string.sign_in_apple), signIn.onSignInWithApple, Modifier.testTag("signInApple"))
        GoogleSignInButton(stringResource(Res.string.sign_in_google), signIn.onSignInWithGoogle, Modifier.testTag("signInGoogle"))
    }
}

/** The first few rows of today's speed table. No surface: the rows sit on the page, set apart by hairlines. */
@Composable
private fun FastestPreview(rows: List<DailyRow>, loading: Boolean, failed: Boolean, game: GameKind) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    when {
        rows.isNotEmpty() -> Column {
            rows.forEachIndexed { index, row ->
                if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(colors.borderSubtle))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.sm),
                ) {
                    BasicText(row.rank.toString(), style = type.label.copy(color = colors.textSoft))
                    BasicText(
                        text = if (row.isMe) row.username + " (" + stringResource(Res.string.ranks_you) + ")" else row.username,
                        style = type.body.copy(color = colors.textPrimary),
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                    )
                    if (game == GameKind.Line) {
                        StarCount(row.guesses.coerceIn(0, LineScoring.MAX_STARS))
                    } else {
                        BasicText(
                            text = if (game == GameKind.Word) stringResource(Res.string.ranks_guesses, row.guesses) else stringResource(Res.string.ranks_moves, row.guesses),
                            style = type.label.copy(color = colors.textSoft),
                        )
                    }
                    BasicText(formatDuration(row.durationMs), style = type.label.copy(color = colors.textPrimary))
                }
            }
        }
        loading -> BasicText(stringResource(Res.string.ranks_loading), style = type.body.copy(color = colors.textSoft))
        failed -> BasicText(stringResource(Res.string.home_fastest_failed), style = type.body.copy(color = colors.textSoft))
        else -> BasicText(stringResource(Res.string.home_fastest_empty), style = type.body.copy(color = colors.textSoft))
    }
}

/** The tour starts a little after the opening animation is over. */
private const val TOUR_DELAY_MILLIS = 2_300L
