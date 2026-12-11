package com.mehmtcan.brainscroll.ui

import com.mehmtcan.brainscroll.ui.line.LineReplay
import com.mehmtcan.brainscroll.ui.line.LineReplayScreen
import brainscroll.shared.generated.resources.favorites_count_one
import brainscroll.shared.generated.resources.favorites_count_other
import com.mehmtcan.brainscroll.ui.theme.textSoft
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.background
import com.mehmtcan.brainscroll.stats.Rescue
import com.mehmtcan.brainscroll.ui.pro.LocalOpenPaywall
import com.mehmtcan.brainscroll.ui.pro.PaywallSheet
import com.mehmtcan.brainscroll.ui.pro.PaywallSource
import com.mehmtcan.brainscroll.ui.profile.LookUi
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import brainscroll.shared.generated.resources.back
import com.mehmtcan.brainscroll.ui.theme.Spacing
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.notice_sign_in_failed
import brainscroll.shared.generated.resources.sign_in_reason_apple
import brainscroll.shared.generated.resources.sign_in_reason_email_exists
import brainscroll.shared.generated.resources.sign_in_reason_google
import brainscroll.shared.generated.resources.sign_in_reason_offline
import brainscroll.shared.generated.resources.sign_in_reason_rate_limit
import brainscroll.shared.generated.resources.notice_account_deleted
import brainscroll.shared.generated.resources.notice_delete_failed
import brainscroll.shared.generated.resources.notice_signed_in
import brainscroll.shared.generated.resources.tab_ranks
import brainscroll.shared.generated.resources.notice_username_saved
import brainscroll.shared.generated.resources.notice_username_invalid
import brainscroll.shared.generated.resources.notice_username_not_allowed
import brainscroll.shared.generated.resources.notice_username_taken
import brainscroll.shared.generated.resources.notice_friend_added
import brainscroll.shared.generated.resources.notice_request_sent
import brainscroll.shared.generated.resources.notice_now_friends
import brainscroll.shared.generated.resources.notice_code_not_found
import brainscroll.shared.generated.resources.notice_player_not_found
import brainscroll.shared.generated.resources.notice_is_self
import brainscroll.shared.generated.resources.notice_report_limit
import brainscroll.shared.generated.resources.notice_report_new
import brainscroll.shared.generated.resources.notice_report_sent
import brainscroll.shared.generated.resources.notice_username_assigned
import brainscroll.shared.generated.resources.notice_social_offline
import brainscroll.shared.generated.resources.notice_social_unavailable
import brainscroll.shared.generated.resources.notice_invite_sign_in
import brainscroll.shared.generated.resources.notice_invite_username
import com.mehmtcan.brainscroll.ui.social.RanksScreen
import com.mehmtcan.brainscroll.ui.social.RanksSignIn
import com.mehmtcan.brainscroll.ui.social.SocialEvent
import com.mehmtcan.brainscroll.ui.social.SocialViewModel
import brainscroll.shared.generated.resources.tab_daily
import brainscroll.shared.generated.resources.profile_settings
import brainscroll.shared.generated.resources.favorites_title
import brainscroll.shared.generated.resources.stats_title
import brainscroll.shared.generated.resources.tab_feed
import brainscroll.shared.generated.resources.tab_home
import brainscroll.shared.generated.resources.feed_exit_hint
import brainscroll.shared.generated.resources.badges_title
import brainscroll.shared.generated.resources.tab_profile
import com.mehmtcan.brainscroll.account.AccountEvent
import com.mehmtcan.brainscroll.account.AccountState
import com.mehmtcan.brainscroll.ui.components.ChevronButton
import com.mehmtcan.brainscroll.ui.components.NoticePill
import brainscroll.shared.generated.resources.confirm_cancel
import brainscroll.shared.generated.resources.new_feed_confirm
import brainscroll.shared.generated.resources.new_feed_message
import brainscroll.shared.generated.resources.new_feed_title
import com.mehmtcan.brainscroll.ui.feed.FeedUiState
import com.mehmtcan.brainscroll.ui.components.ConfirmDialog
import com.mehmtcan.brainscroll.game.wordle.FinishedRound
import com.mehmtcan.brainscroll.ui.components.LocalOverlayHost
import com.mehmtcan.brainscroll.ui.components.OverlayHost
import com.mehmtcan.brainscroll.ui.components.OverlayLayers
import com.mehmtcan.brainscroll.ui.appicon.AppIconChangeSheet
import com.mehmtcan.brainscroll.ui.appicon.LocalAppIcon
import com.mehmtcan.brainscroll.ui.profile.AppIconPage
import com.mehmtcan.brainscroll.ui.profile.AppIconUi
import brainscroll.shared.generated.resources.app_icon_title
import com.mehmtcan.brainscroll.telemetry.TelemetryEvent
import com.mehmtcan.brainscroll.ui.daily.DailyScreen
import com.mehmtcan.brainscroll.ui.daily.DailyGameScreen
import com.mehmtcan.brainscroll.ui.daily.DailyGameViewModel
import com.mehmtcan.brainscroll.ui.daily.DailyViewModel
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.ui.home.FeedEditorScreen
import com.mehmtcan.brainscroll.ui.home.HomeScreen
import com.mehmtcan.brainscroll.ui.feed.FeedScreen
import com.mehmtcan.brainscroll.ui.feed.DailyStripUi
import com.mehmtcan.brainscroll.ui.feed.FeedTestFlags
import com.mehmtcan.brainscroll.ui.motion.RareEffect
import com.mehmtcan.brainscroll.ui.motion.durationMillis
import com.mehmtcan.brainscroll.ui.daily.DailyGamePhase
import com.mehmtcan.brainscroll.ui.daily.DailyPhase
import com.mehmtcan.brainscroll.ui.feed.FeedViewModel
import com.mehmtcan.brainscroll.ui.profile.AccountUi
import com.mehmtcan.brainscroll.ui.profile.PrivacyUi
import com.mehmtcan.brainscroll.ui.profile.FavoritesPage
import com.mehmtcan.brainscroll.ui.profile.ProfileScreen
import com.mehmtcan.brainscroll.ui.profile.ProfileTarget
import com.mehmtcan.brainscroll.ui.social.FriendsScreen
import brainscroll.shared.generated.resources.ranks_friends
import com.mehmtcan.brainscroll.ui.profile.SettingsPage
import com.mehmtcan.brainscroll.ui.profile.StatsPage
import com.mehmtcan.brainscroll.ui.haptics.HapticKind
import com.mehmtcan.brainscroll.ui.i18n.AppLanguage
import com.mehmtcan.brainscroll.ui.profile.LanguageUi
import com.mehmtcan.brainscroll.ui.haptics.LocalHaptics
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.COSMETICS_ENABLED
import com.mehmtcan.brainscroll.ui.theme.Radius
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private enum class Tab(val label: StringResource) {
    Home(Res.string.tab_home),
    Feed(Res.string.tab_feed),
    Profile(Res.string.tab_profile),
}

/** Pages that open over the tabs with a back button (docs/decisions.md, Sadeleştirme). They are not tabs. */
private enum class SubPage { Daily, Ranks, Friends, Stats, Favorites, Settings, AppIcon, Badges, FeedEditor, LineReplay }

/** The screen frame: the current tab on top and the bottom tab bar (docs/design.md section 7). */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AppShell(
    viewModel: FeedViewModel,
    dailyViewModel: DailyViewModel,
    dailyGameViewModel: DailyGameViewModel,
    socialViewModel: SocialViewModel,
    appLanguage: AppLanguage? = null,
) {
    val colors = BrainScrollTheme.colors
    // The app opens on the feed, where the puzzles are. A player who has never played yet starts on the home tab, where the short tour is.
    var tab by remember { mutableStateOf(if (viewModel.shouldShowHomeTour()) Tab.Home else Tab.Feed) }
    var subPage by remember { mutableStateOf<SubPage?>(null) }
    // Which screens are used (only the name of the screen, nothing about the player).
    LaunchedEffect(tab, subPage) {
        viewModel.telemetry.event(TelemetryEvent.TabViewed, mapOf("tab" to (subPage ?: tab).name.lowercase()))
    }

    // Sign-in results are shown in a short message above whatever tab is open.
    // Friends and username messages too ([name] fills a %1$s in the text).
    var accountNotice by remember { mutableStateOf<ShellNotice?>(null) }
    // The purchase screen, and the streak the "bring it back" version of it is about (docs/pro-plan.md section 7).
    var paywall by remember { mutableStateOf<PaywallRequest?>(null) }
    val openPaywall: (PaywallSource) -> Unit = { source -> paywall = PaywallRequest(source) }
    // No free guide step left: the player tapped the light bulb, so the purchase screen is asked for.
    LaunchedEffect(viewModel) { viewModel.paywallRequests.collect { openPaywall(it) } }
    // The one paywall that comes by itself: a broken streak that Pro would bring back, offered when the player arrives at a
    // puzzle (the feed, or the daily puzzle) and before one starts. Arriving takes a tap, so never on a cold start.
    LaunchedEffect(tab, subPage) {
        val arrivedAtPuzzle = (subPage == null && tab == Tab.Feed) || subPage == SubPage.Daily
        if (arrivedAtPuzzle && paywall == null) {
            viewModel.rescueOffer()?.let { rescue ->
                viewModel.markRescueShown()
                paywall = PaywallRequest(PaywallSource.StreakRescue, rescue)
            }
        }
    }
    LaunchedEffect(viewModel) {
        viewModel.accountEvents.collect { event ->
            accountNotice = when (event) {
                AccountEvent.SignedIn -> ShellNotice(Res.string.notice_signed_in)
                is AccountEvent.SignInFailed -> ShellNotice(Res.string.notice_sign_in_failed, reason = signInReason(event.detail))
                AccountEvent.AccountDeleted -> ShellNotice(Res.string.notice_account_deleted)
                AccountEvent.DeleteFailed -> ShellNotice(Res.string.notice_delete_failed)
            }
            // A failure stays a little longer so the small print can be read.
            delay(if (event is AccountEvent.SignInFailed) ACCOUNT_NOTICE_FAILED_MILLIS else ACCOUNT_NOTICE_MILLIS)
            accountNotice = null
        }
    }
    LaunchedEffect(socialViewModel) {
        socialViewModel.events.collect { event ->
            // An invite link opens the friends part, where the player sees what happened to it.
            if (event.kind in INVITE_EVENTS) subPage = SubPage.Friends
            accountNotice = ShellNotice(noticeFor(event.kind), name = event.name)
            delay(ACCOUNT_NOTICE_MILLIS)
            accountNotice = null
        }
    }

    // Only the content is pushed away from the status bar. The tab bar below handles the bottom edge itself,
    // so its background can reach the screen edges and sit under the home indicator.
    // What the profile pages show. They are pages over the tabs, so the state is read here.
    val profileState by viewModel.profile.collectAsStateWithLifecycle()
    val guideQuota by viewModel.quota.collectAsStateWithLifecycle()
    val accountState by viewModel.accountState.collectAsStateWithLifecycle()
    val sharing by viewModel.telemetry.enabled.collectAsStateWithLifecycle()
    val soundOn by viewModel.soundEnabled.collectAsStateWithLifecycle()
    // The boards of the game pictures are made in the background as soon as the app opens, so the feed editor does not have to.
    LaunchedEffect(Unit) { com.mehmtcan.brainscroll.ui.home.warmUpThumbnailSamples() }
    val isPro by viewModel.pro.isPro.collectAsStateWithLifecycle()
    val look by viewModel.look.collectAsStateWithLifecycle()
    val social by socialViewModel.ui.collectAsStateWithLifecycle()
    val feedState by viewModel.state.collectAsStateWithLifecycle()
    // The app icon follows the streak: looked at when the app opens, when the streak changes and every few minutes while the app is open
    // (the evening and the midnight come by themselves). On Android a background job looks at it too when the app is closed.
    val appIcon = LocalAppIcon.current
    LaunchedEffect(appIcon, profileState.dayStreak, isPro) {
        if (appIcon != null) {
            while (true) {
                appIcon.refresh(viewModel.dailyFinishedDays(), isPro)
                delay(ICON_CHECK_MILLIS)
            }
        }
    }
    // What the cloud brought in (after signing in to an existing account, for one) may change today's daily result.
    val syncTick by viewModel.syncTick.collectAsStateWithLifecycle()
    LaunchedEffect(syncTick) {
        if (syncTick > 0) {
            dailyGameViewModel.refresh()
            dailyViewModel.onShown()
        }
    }
    // The strip under the bar of the feed: today's puzzle and the day streak. The daily puzzles are looked at when the feed is shown
    // (the home tab does it too), and again when a page over it closes, so the strip is right after the puzzle was played.
    val daily by dailyViewModel.ui.collectAsStateWithLifecycle()
    val dailyGame by dailyGameViewModel.ui.collectAsStateWithLifecycle()
    LaunchedEffect(tab, subPage) {
        if (tab == Tab.Feed && subPage == null) {
            dailyViewModel.onShown()
            dailyGameViewModel.refresh()
        }
    }
    val dailyStrip: DailyStripUi? = run {
        val wordDay = dailyGame.game == GameKind.Word
        // The word puzzle needs the server to say how it went: no strip until it has answered.
        if (FeedTestFlags.stripPending) DailyStripUi(doneToday = false, streak = profileState.dayStreak.current)
        else if (wordDay && daily.phase == DailyPhase.Loading) null
        else DailyStripUi(
            doneToday = if (wordDay) daily.phase == DailyPhase.Finished else dailyGame.phase == DailyGamePhase.Finished,
            streak = profileState.dayStreak.current,
        )
    }
    var replaying by remember { mutableStateOf<FinishedRound?>(null) }
    // One Line is not in the feed, so a favorite of it is played again on a page of its own.
    val lineReplay = remember {
        LineReplay(
            repository = viewModel.repository,
            now = { kotlin.time.Clock.System.now().toEpochMilliseconds() },
            onFinished = { viewModel.refreshProfile(); viewModel.requestSync() },
        )
    }
    val playAgain = { round: FinishedRound ->
        subPage = null
        viewModel.playAgain(round)
        tab = Tab.Feed
    }

    // The system back button (Android, and the back gesture) does what the on-screen back button does: close the page,
    // or leave the feed for the home tab. On the home tab and the other tabs it keeps its usual job.
    // On the feed the first press of back does not leave: a short line says that another press does. Once it has been pressed the
    // handler steps aside, so the second press is the system's (the app closes); if it does not come the line goes away and the
    // player stays in the feed. The player never lands on the home tab by going back.
    var exitHint by remember { mutableStateOf(false) }
    LaunchedEffect(exitHint, tab, subPage) {
        if (exitHint) {
            delay(EXIT_HINT_MILLIS)
            exitHint = false
        }
    }
    LaunchedEffect(tab, subPage) { exitHint = false }
    BackHandler(enabled = subPage != null || (tab == Tab.Feed && !exitHint)) {
        if (subPage != null) subPage = null else exitHint = true
    }

    // The sub pages have no tab bar, so then the content keeps clear of the bottom edge itself. The feed keeps it.
    val showTabBar = subPage == null
    val contentInsets = if (showTabBar) WindowInsetsSides.Top + WindowInsetsSides.Horizontal
    else WindowInsetsSides.Top + WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
    // A new app language builds the screens again, so every text is read in the new language. The tab and the open page stay.
    // The sheets and dialogs are drawn by this host over everything, the tab bar and the system bars included.
    val overlayHost = remember { OverlayHost() }
    key(appLanguage) {
    CompositionLocalProvider(LocalOverlayHost provides overlayHost, LocalOpenPaywall provides openPaywall) {
    Box(Modifier.fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize().background(colors.bgPage)) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(contentInsets)),
        ) {
            if (subPage != null) {
                Column(Modifier.fillMaxSize()) {
                    // The daily page has a header row of its own, so its back button lives there.
                    if (subPage != SubPage.Daily && subPage != SubPage.FeedEditor && subPage != SubPage.LineReplay) {
                        // The title sits next to the back arrow, the same on every page.
                        BackBar(
                            onBack = { subPage = null },
                            subtitle = if (subPage == SubPage.Favorites) {
                                val count = profileState.favorites.size
                                if (count == 1) stringResource(Res.string.favorites_count_one) else stringResource(Res.string.favorites_count_other, count)
                            } else null,
                            title = when (subPage) {
                                SubPage.Ranks -> stringResource(Res.string.tab_ranks)
                                SubPage.Friends -> stringResource(Res.string.ranks_friends)
                                SubPage.Stats -> stringResource(Res.string.stats_title)
                                SubPage.Favorites -> stringResource(Res.string.favorites_title)
                                SubPage.Settings -> stringResource(Res.string.profile_settings)
                                SubPage.AppIcon -> stringResource(Res.string.app_icon_title)
                                SubPage.Badges -> stringResource(Res.string.badges_title)
                                else -> null
                            },
                        )
                    }
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        when (subPage) {
                            SubPage.Daily -> {
                                // The game of the day: the word puzzle has its own screen, every other game plays like in the feed.
                                val dailyGame by dailyGameViewModel.ui.collectAsStateWithLifecycle()
                                if (dailyGame.game == GameKind.Word) DailyScreen(dailyViewModel, onBack = { subPage = null })
                                else DailyGameScreen(dailyGameViewModel, onBack = { subPage = null })
                            }
                            SubPage.Ranks -> RanksScreen(
                                viewModel = socialViewModel,
                                signIn = RanksSignIn(
                                    canSignInWithApple = viewModel.canSignInWithApple,
                                    onSignInWithGoogle = viewModel::signInWithGoogle,
                                    onSignInWithApple = viewModel::signInWithApple,
                                ),
                            )
                            SubPage.Friends -> FriendsScreen(
                                viewModel = socialViewModel,
                                signIn = RanksSignIn(
                                    canSignInWithApple = viewModel.canSignInWithApple,
                                    onSignInWithGoogle = viewModel::signInWithGoogle,
                                    onSignInWithApple = viewModel::signInWithApple,
                                ),
                            )
                            SubPage.FeedEditor -> FeedEditorScreen(
                                feedViewModel = viewModel,
                                onBack = { subPage = null },
                                onStartFeed = {
                                    subPage = null
                                    viewModel.startNewFeed()
                                    tab = Tab.Feed
                                },
                            )
                            SubPage.Stats -> StatsPage(
                                profileState,
                                // The choice only shows once a game has levels.
                                showLevels = viewModel.levelledGames.isNotEmpty(),
                                onLevel = viewModel::setStatsLevel,
                            )
                            SubPage.LineReplay -> LineReplayScreen(lineReplay, onBack = { subPage = SubPage.Favorites })
                            SubPage.Favorites -> FavoritesPage(
                                profileState,
                                // A feed left half done is lost by this, so ask first, but only when there is one.
                                onReplay = { round ->
                                    when {
                                        // The line game plays on a page of its own: it does not touch the feed, so nothing is asked.
                                        round.game == GameKind.Line -> { lineReplay.start(round); subPage = SubPage.LineReplay }
                                        (feedState as? FeedUiState.Ready)?.feed?.hasUnfinished == true -> replaying = round
                                        else -> playAgain(round)
                                    }
                                },
                                // The heart was confirmed: the puzzle is not a favorite any more (the list refreshes with the profile).
                                onRemove = { round -> viewModel.toggleFavorite(round.id) },
                            )
                            SubPage.Settings -> SettingsPage(
                                account = AccountUi(
                                    state = accountState,
                                    canSignInWithApple = viewModel.canSignInWithApple,
                                    backupPending = profileState.backupPending,
                                    onSignInWithGoogle = viewModel::signInWithGoogle,
                                    onSignInWithApple = viewModel::signInWithApple,
                                    onSignOut = viewModel::signOut,
                                    onDeleteAccount = viewModel::deleteAccount,
                                    username = social.username,
                                    onChangeUsername = socialViewModel::saveUsername,
                                ),
                                privacy = PrivacyUi(enabled = sharing, onChange = viewModel.telemetry::setEnabled),
                                language = LanguageUi(selected = appLanguage, onSelect = viewModel::setAppLanguage),
                                sound = PrivacyUi(enabled = soundOn, onChange = viewModel::setSoundEnabled),
                                // Cosmetics are on hold (COSMETICS_ENABLED); nothing to choose where nothing can be bought.
                                look = if (COSMETICS_ENABLED && viewModel.pro.available) LookUi(
                                    look = look,
                                    pro = isPro,
                                    onAccent = viewModel::setAccent,
                                    onAmoled = viewModel::setAmoled,
                                    onPro = { openPaywall(PaywallSource.Theme) },
                                ) else null,
                            )
                            SubPage.Badges -> com.mehmtcan.brainscroll.ui.profile.BadgesPage(profileState.progress, onWear = viewModel::wearBadge)
                            SubPage.AppIcon -> appIcon?.let { controller ->
                                val icon by controller.state.collectAsStateWithLifecycle()
                                AppIconPage(AppIconUi(active = icon.active, auto = icon.auto, chosen = icon.chosen, best = icon.best, onAuto = controller::setAuto, onChoose = controller::choose, ios = controller.showsSystemNotice))
                            }
                            null -> Unit
                        }
                    }
                }
            } else when (tab) {
                Tab.Home -> HomeScreen(
                    feedViewModel = viewModel,
                    dailyViewModel = dailyViewModel,
                    dailyGameViewModel = dailyGameViewModel,
                    socialViewModel = socialViewModel,
                    onOpenDaily = { subPage = SubPage.Daily },
                    onOpenRanks = { subPage = SubPage.Ranks },
                    signIn = RanksSignIn(
                        canSignInWithApple = viewModel.canSignInWithApple,
                        onSignInWithGoogle = viewModel::signInWithGoogle,
                        onSignInWithApple = viewModel::signInWithApple,
                    ),
                    onOpenFeedEditor = { subPage = SubPage.FeedEditor },
                    onStartFeed = {
                        viewModel.startNewFeed()
                        tab = Tab.Feed
                    },
                    onContinueFeed = {
                        viewModel.continueFeed()
                        tab = Tab.Feed
                    },
                )
                Tab.Feed -> FeedScreen(viewModel, onHome = { tab = Tab.Home }, strip = dailyStrip, onOpenDaily = { subPage = SubPage.Daily })
                Tab.Profile -> {
                    // A daily result or a favorite may have changed while another tab was open.
                    LaunchedEffect(Unit) { viewModel.refreshProfile() }
                    // The friends card: refreshed when the tab opens and when the player becomes ready (a name has just been given).
                    LaunchedEffect(social.access) { socialViewModel.refreshFriends() }
                    ProfileScreen(
                        profile = profileState,
                        onWearBadge = viewModel::wearBadge,
                        account = accountState,
                        username = social.username,
                        friends = social.friends,
                        inviteCode = social.inviteCode,
                        showAppIcon = appIcon != null,
                        onPro = openPaywall,
                        telemetry = viewModel.telemetry,
                        signIn = RanksSignIn(
                            canSignInWithApple = viewModel.canSignInWithApple,
                            onSignInWithGoogle = viewModel::signInWithGoogle,
                            onSignInWithApple = viewModel::signInWithApple,
                        ),
                        onOpen = { target ->
                            subPage = when (target) {
                                ProfileTarget.Stats -> SubPage.Stats
                                ProfileTarget.Favorites -> SubPage.Favorites
                                ProfileTarget.Settings -> SubPage.Settings
                                ProfileTarget.Ranks -> SubPage.Ranks
                                ProfileTarget.Friends -> SubPage.Friends
                                ProfileTarget.AppIcon -> SubPage.AppIcon
                                ProfileTarget.Badges -> SubPage.Badges
                            }
                        },
                    )
                }
            }
            accountNotice?.let { notice ->
                val text = if (notice.name != null) stringResource(notice.text, notice.name) else stringResource(notice.text)
                // At the bottom, just over the tab bar, as wide as the cards of the profile.
                NoticePill(text, Modifier.align(Alignment.BottomCenter).padding(horizontal = Spacing.lg, vertical = Spacing.md).fillMaxWidth(), notice.reason?.let { stringResource(it) }, onDismiss = { accountNotice = null })
            }
            if (exitHint) {
                NoticePill(
                    stringResource(Res.string.feed_exit_hint),
                    Modifier.align(Alignment.BottomCenter).padding(horizontal = Spacing.lg, vertical = Spacing.md).fillMaxWidth().testTag("exitHint"),
                    onDismiss = { exitHint = false },
                )
            }
        }
        if (showTabBar) {
            TabBar(selected = tab, onSelect = {
                // A feed left half done is gone on with; with none, a new one is made from the player's choices.
                if (it == Tab.Feed && tab != Tab.Feed) viewModel.openFeedTab()
                tab = it
            })
        }
    }
    replaying?.let { round ->
        ConfirmDialog(
            title = stringResource(Res.string.new_feed_title),
            message = stringResource(Res.string.new_feed_message),
            confirmText = stringResource(Res.string.new_feed_confirm),
            cancelText = stringResource(Res.string.confirm_cancel),
            onConfirm = { replaying = null; playAgain(round) },
            onCancel = { replaying = null },
        )
    }
    paywall?.let { request ->
        PaywallSheet(request.source, onClose = { paywall = null }, telemetry = viewModel.telemetry, rescue = request.rescue, quota = guideQuota, guest = (accountState as? AccountState.SignedIn)?.kind == AccountState.SignedIn.Kind.Anonymous)
    }
    // The first automatic change of the icon is explained first, at a calm moment: on the home tab, with no page, purchase screen or
    // game over it (never during a game or the tour).
    appIcon?.let { controller ->
        val icon by controller.state.collectAsStateWithLifecycle()
        val pending = icon.pending
        if (pending != null && tab == Tab.Home && subPage == null && paywall == null && replaying == null) {
            AppIconChangeSheet(
                from = pending.from, to = pending.to, ios = controller.showsSystemNotice,
                onOk = controller::confirmPending, onTurnOff = controller::declinePending, onClosed = {},
            )
        }
    }
    OverlayLayers(overlayHost)
    // Test tools only: a rare effect played by hand from the settings.
    FeedTestFlags.preview?.let { kind ->
        val token = FeedTestFlags.previewToken
        key(token) {
            RareEffect(kind)
            LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(kind.durationMillis)
                if (FeedTestFlags.previewToken == token) FeedTestFlags.preview = null
            }
        }
    }
    }
    }
    }
}

/** What the purchase screen is open for, and for a streak rescue the streak it is about. */
private class PaywallRequest(val source: PaywallSource, val rescue: Rescue? = null)

private class ShellNotice(val text: StringResource, val name: String? = null, val reason: StringResource? = null)

/** Why a sign-in failed, in words for the player. Codes without a useful explanation say nothing more than "try again". */
private fun signInReason(code: String?): StringResource? = when {
    code == null -> null
    code == "email_exists" || code == "identity_already_exists" -> Res.string.sign_in_reason_email_exists
    code == "offline" -> Res.string.sign_in_reason_offline
    code.contains("rate_limit") -> Res.string.sign_in_reason_rate_limit
    code.startsWith("apple error") -> Res.string.sign_in_reason_apple
    code.startsWith("google error") -> Res.string.sign_in_reason_google
    else -> null
}

private val INVITE_EVENTS = setOf(
    SocialEvent.Kind.InviteNeedsSignIn,
    SocialEvent.Kind.InviteNeedsUsername,
    SocialEvent.Kind.FriendAdded,
    SocialEvent.Kind.CodeNotFound,
)

private fun noticeFor(kind: SocialEvent.Kind): StringResource = when (kind) {
    SocialEvent.Kind.ReportSent -> Res.string.notice_report_sent
    SocialEvent.Kind.ReportLimit -> Res.string.notice_report_limit
    SocialEvent.Kind.ReportTooNew -> Res.string.notice_report_new
    SocialEvent.Kind.UsernameSaved -> Res.string.notice_username_saved
    SocialEvent.Kind.UsernameAssigned -> Res.string.notice_username_assigned
    SocialEvent.Kind.UsernameInvalid -> Res.string.notice_username_invalid
    SocialEvent.Kind.UsernameNotAllowed -> Res.string.notice_username_not_allowed
    SocialEvent.Kind.UsernameTaken -> Res.string.notice_username_taken
    SocialEvent.Kind.FriendAdded -> Res.string.notice_friend_added
    SocialEvent.Kind.RequestSent -> Res.string.notice_request_sent
    SocialEvent.Kind.NowFriends -> Res.string.notice_now_friends
    SocialEvent.Kind.CodeNotFound -> Res.string.notice_code_not_found
    SocialEvent.Kind.PlayerNotFound -> Res.string.notice_player_not_found
    SocialEvent.Kind.IsSelf -> Res.string.notice_is_self
    SocialEvent.Kind.Offline -> Res.string.notice_social_offline
    SocialEvent.Kind.Unavailable -> Res.string.notice_social_unavailable
    SocialEvent.Kind.InviteNeedsSignIn -> Res.string.notice_invite_sign_in
    SocialEvent.Kind.InviteNeedsUsername -> Res.string.notice_invite_username
}

private const val ACCOUNT_NOTICE_MILLIS = 2_500L

/** How long "press back again to exit" stays: a second press within this time closes the app. */
private const val EXIT_HINT_MILLIS = 2_500L
private const val ACCOUNT_NOTICE_FAILED_MILLIS = 6_000L

/**
 * Full-width bar. The background is drawn first and covers the whole width and the bottom safe area
 * (home indicator); only afterwards is the content padded, so the labels stay in the safe area.
 */
@Composable
private fun TabBar(selected: Tab, onSelect: (Tab) -> Unit) {
    val colors = BrainScrollTheme.colors
    val haptics = LocalHaptics.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.bgSurface)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)),
    ) {
        // Thin line on top, so the bar reads as its own surface even where the tones are close.
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(colors.borderSubtle))
        Row(modifier = Modifier.fillMaxWidth().height(TAB_BAR_HEIGHT)) {
            Tab.entries.forEach { tab ->
                val active = tab == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .semantics { this.selected = active }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                            onClick = {
                                if (tab != selected) haptics.perform(HapticKind.Light)
                                onSelect(tab)
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    // The bar has a fixed height: its text grows with the system setting, but stops at 1.3 times.
                    val density = LocalDensity.current
                    CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(TAB_MAX_FONT_SCALE))) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        BasicText(
                            maxLines = 1,
                            softWrap = false,
                            text = stringResource(tab.label),
                            style = BrainScrollTheme.typography.label.copy(
                                color = if (active) colors.textPrimary else colors.textSecondary,
                            ),
                        )
                        // A short bar under the active label: the selected tab is not shown by color alone.
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height(3.dp)
                                .background(if (active) colors.accent else Color.Transparent, Radius.pill),
                        )
                    }
                    }
                }
            }
        }
    }
}

/** The strip above a sub page: a back chevron and, when the page has no title of its own, its name beside it. */
@Composable
private fun BackBar(onBack: () -> Unit, title: String? = null, subtitle: String? = null) {
    val colors = BrainScrollTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = Spacing.sm, end = Spacing.lg, bottom = if (subtitle != null) Spacing.md else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ChevronButton(
            description = stringResource(Res.string.back),
            color = colors.textPrimary,
            onClick = onBack,
            touch = 48.dp,
        )
        if (title != null) {
            Column(Modifier.padding(start = Spacing.xs)) {
                BasicText(
                    text = title,
                    style = BrainScrollTheme.typography.title.copy(color = colors.textPrimary),
                    modifier = Modifier.semantics { heading() },
                )
                if (subtitle != null) {
                    BasicText(subtitle, style = BrainScrollTheme.typography.caption.copy(color = colors.textSoft), modifier = Modifier.testTag("favoritesCount"))
                }
            }
        }
    }
}

private val TAB_BAR_HEIGHT = 56.dp
private const val TAB_MAX_FONT_SCALE = 1.3f

/** How often the open app looks at the streak to keep the icon right (the evening and the midnight come by themselves). */
private const val ICON_CHECK_MILLIS = 5 * 60 * 1000L
