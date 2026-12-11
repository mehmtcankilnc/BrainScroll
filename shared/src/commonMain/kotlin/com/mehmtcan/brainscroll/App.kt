package com.mehmtcan.brainscroll

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mehmtcan.brainscroll.ui.i18n.AppLanguage
import com.mehmtcan.brainscroll.ui.i18n.applyAppLocale
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mehmtcan.brainscroll.cloud.CloudServicesFactory
import com.mehmtcan.brainscroll.cloud.supabaseServices
import com.mehmtcan.brainscroll.data.GameRepository
import com.mehmtcan.brainscroll.data.rememberDriverProvider
import com.mehmtcan.brainscroll.db.BrainScrollDatabase
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.LEVELLED_GAMES
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.ui.AppShell
import com.mehmtcan.brainscroll.time.IstanbulDay
import com.mehmtcan.brainscroll.ui.daily.DailyGameViewModel
import com.mehmtcan.brainscroll.ui.home.LocalIntro
import com.mehmtcan.brainscroll.ui.home.SplashOverlay
import com.mehmtcan.brainscroll.ui.daily.DailyViewModel
import com.mehmtcan.brainscroll.ui.haptics.Haptics
import com.mehmtcan.brainscroll.ui.haptics.LocalHaptics
import com.mehmtcan.brainscroll.ui.haptics.rememberPlatformHaptics
import com.mehmtcan.brainscroll.ui.motion.LocalReduceMotion
import com.mehmtcan.brainscroll.ui.motion.rememberReduceMotion
import com.mehmtcan.brainscroll.telemetry.rememberPlatformInfo
import com.mehmtcan.brainscroll.ui.feed.FeedViewModel
import com.mehmtcan.brainscroll.ui.social.SocialViewModel
import com.mehmtcan.brainscroll.ui.sound.LocalSoundEffects
import com.mehmtcan.brainscroll.ui.sound.rememberSoundEffects
import com.mehmtcan.brainscroll.ui.pro.LocalPro
import com.mehmtcan.brainscroll.ui.appicon.AppIconController
import com.mehmtcan.brainscroll.ui.appicon.IconTestTools
import com.mehmtcan.brainscroll.ui.appicon.LocalAppIcon
import com.mehmtcan.brainscroll.ui.appicon.LocalIconTestTools
import com.mehmtcan.brainscroll.ui.reminder.LocalReminders
import com.mehmtcan.brainscroll.ui.reminder.ReminderController
import com.mehmtcan.brainscroll.ui.reminder.ReminderSync
import com.mehmtcan.brainscroll.ui.reminder.rememberPlatformReminders
import com.mehmtcan.brainscroll.ui.appicon.appIconStore
import com.mehmtcan.brainscroll.ui.appicon.rememberPlatformAppIconSwitcher
import com.mehmtcan.brainscroll.ui.share.LocalShareText
import com.mehmtcan.brainscroll.ui.share.rememberPlatformShare
import com.mehmtcan.brainscroll.ui.pro.StoreBilling
import com.mehmtcan.brainscroll.ui.pro.createStoreBilling
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.rememberHighContrast
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
@Composable
@Preview
fun App(cloudServices: CloudServicesFactory = ::supabaseServices, haptics: Haptics? = null,
    reduceMotion: Boolean? = null,
    highContrast: Boolean? = null,
    /** The games in the feed, in order. Tests can ask for just one. */
    /** Which game is the daily puzzle on a day (by day number). The app always plays One Line; tests fix another game. */
    dailyGame: (Long) -> GameKind = { GameKind.Line },
    games: List<GameKind> = listOf(GameKind.Word, GameKind.Memory, GameKind.Tubes, GameKind.Mines, GameKind.Sudoku, GameKind.Lights, GameKind.Slide, GameKind.Target, GameKind.Pipes, GameKind.Hanoi, GameKind.Queens, GameKind.Tents, GameKind.Jigsaw, GameKind.BlockOut, GameKind.Arrows, GameKind.Nonogram, GameKind.AxisSum, GameKind.BallSlide, GameKind.ColorFlow, GameKind.TopicGroups, GameKind.Matchsticks, GameKind.Lasers, GameKind.Untangle, GameKind.FruitMath, GameKind.CodeBreaker, GameKind.Rectangles, GameKind.FlashGrid, GameKind.LoneNumber, GameKind.ZerosOnes, GameKind.Lamps, GameKind.GreaterLess, GameKind.Fences, GameKind.Mirror, GameKind.OddOne, GameKind.CrossSum, GameKind.ColorSeq, GameKind.CubeFold, GameKind.LetterSwap, GameKind.WordLadder, GameKind.AngleSense, GameKind.DotCount, GameKind.FillRatio, GameKind.WordHunt, GameKind.ExitPath, GameKind.FindCountry, GameKind.WhichCountry, GameKind.FindCapital),
    /** The games that offer a level choice. Tests can ask for a set before every game has levels. */
    levelledGames: Set<GameKind> = LEVELLED_GAMES,
    /** The store behind Pro. Tests pass a fake one; null means free with nothing to buy. */
    store: () -> StoreBilling? = ::createStoreBilling,
    /** Whether new boards are made in the background (the app) or on the spot (tests that look at the screen right away). */
    buildInBackground: Boolean = true,
    /** A real start of the app: the mascot's opening animation and the first-run tour. Tests leave it off so nothing covers the screen. */
    intro: Boolean = false,
    /** The hidden test tools of the app icon (settings, bottom). Only a debug build or a test build made on purpose passes true. */
    iconTestPanel: Boolean = false,
    /** Runs the Android background job of the app icon once, for the test panel. */
    runIconWorkNow: (() -> Unit)? = null,
) {
    // Tests pass their own haptics to see when the phone would buzz.
    CompositionLocalProvider(
        LocalHaptics provides (haptics ?: rememberPlatformHaptics()),
        LocalReduceMotion provides (reduceMotion ?: rememberReduceMotion()),
    ) {
        // The puzzles start in the device language (Turkish or English) unless the player chose one before.
        val deviceLanguage = AppLanguage.forDevice(Locale.current.language).wordLanguage
        val driverProvider = rememberDriverProvider()
        val platformInfo = rememberPlatformInfo()
        val storeBilling = remember { store() }
        val feedViewModel = viewModel {
            FeedViewModel(
                repository = GameRepository(BrainScrollDatabase(driverProvider.create())),
                deviceLanguage = deviceLanguage,
                now = { Clock.System.now().toEpochMilliseconds() },
                cloudServices = cloudServices,
                platformInfo = platformInfo,
                games = games,
                levelledGames = levelledGames,
                billing = storeBilling,
                buildInBackground = buildInBackground,
            )
        }
        // The daily puzzle shares the database and the account with the feed, so it is built from what the feed owns.
        val dailyViewModel = viewModel {
            DailyViewModel(
                api = feedViewModel.dailyApi,
                repository = feedViewModel.repository,
                signedIn = feedViewModel.signedIn,
                initialLanguage = feedViewModel.resolvedAppLanguage,
                now = { Clock.System.now().toEpochMilliseconds() },
                onLocalChange = feedViewModel::requestSync,
                telemetry = feedViewModel.telemetry,
                pro = feedViewModel.pro,
            )
        }
        // The daily puzzle of the days when it is not the word puzzle: played on the device, sent to the server after.
        val dailyGameViewModel = viewModel {
            DailyGameViewModel(
                repository = feedViewModel.repository,
                api = feedViewModel.dailyApi,
                signedIn = feedViewModel.signedIn,
                now = { Clock.System.now().toEpochMilliseconds() },
                gameOf = dailyGame,
                language = { feedViewModel.resolvedAppLanguage },
                onLocalChange = feedViewModel::requestSync,
                pro = feedViewModel.pro,
            )
        }
        // The ranks tab uses the same account and database, and gets the invite codes the feed receives through links.
        val socialViewModel = viewModel {
            SocialViewModel(
                api = feedViewModel.socialApi,
                repository = feedViewModel.repository,
                accountState = feedViewModel.accountState,
                initialLanguage = feedViewModel.resolvedAppLanguage,
                invites = feedViewModel.inviteCodes,
                telemetry = feedViewModel.telemetry,
                todayGame = { dailyGame(IstanbulDay.dayIndex(Clock.System.now().toEpochMilliseconds())) },
            )
        }
        // The texts follow the app language: set before anything is composed, and the screens are built again on a change.
        val appLanguage by feedViewModel.appLanguage.collectAsStateWithLifecycle()
        remember(appLanguage) { applyAppLocale(appLanguage) }
        LaunchedEffect(appLanguage) {
            // The daily puzzle is in the app language; the speed tables start on it too.
            dailyViewModel.selectLanguage(feedViewModel.resolvedAppLanguage)
        }
        val soundOn by feedViewModel.soundEnabled.collectAsStateWithLifecycle()
        val sounds = rememberSoundEffects(soundOn)
        val isPro by feedViewModel.pro.isPro.collectAsStateWithLifecycle()
        val look by feedViewModel.look.collectAsStateWithLifecycle()
        val shown = look.forPro(isPro)
        BrainScrollTheme(highContrast = highContrast ?: rememberHighContrast(), accent = shown.accent, amoled = shown.amoled) {
        // A test may provide its own share menu around the app; otherwise the one of the device.
        val platformShare = rememberPlatformShare()
        val share = LocalShareText.current ?: platformShare
        // The icon of the home screen follows the streak where the device allows it (Android); a test may provide its own controller.
        val iconSwitcher = rememberPlatformAppIconSwitcher()
        val builtIcon = remember(iconSwitcher) {
            iconSwitcher?.let { AppIconController(feedViewModel.repository.appIconStore(it.autoByDefault), it, nowMillis = { Clock.System.now().toEpochMilliseconds() }) }
        }
        val appIcon = LocalAppIcon.current ?: builtIcon
        // The daily reminder of the device (not on the desktop): planned from the history, asked once after the first solved puzzle.
        val reminderPlatform = rememberPlatformReminders()
        val reminders = remember(reminderPlatform) { reminderPlatform?.let { ReminderController(feedViewModel.repository, it) } }
        val reminderProfile by feedViewModel.profile.collectAsStateWithLifecycle()
        ReminderSync(reminders, reminderProfile.dailyDoneToday, reminderProfile.dayStreak.current)
        CompositionLocalProvider(LocalSoundEffects provides sounds, LocalPro provides feedViewModel.pro, LocalIntro provides intro, LocalShareText provides share, LocalAppIcon provides appIcon, LocalReminders provides reminders,
            LocalIconTestTools provides if (iconTestPanel) IconTestTools(runIconWorkNow, realDays = { feedViewModel.dailyFinishedDays() }, isPro = { feedViewModel.pro.isPro.value }) else null) {
            Box {
                AppShell(feedViewModel, dailyViewModel, dailyGameViewModel, socialViewModel, appLanguage)
                var splashDone by remember { mutableStateOf(!intro) }
                if (!splashDone) SplashOverlay { splashDone = true }
            }
        }
        }
    }
}
