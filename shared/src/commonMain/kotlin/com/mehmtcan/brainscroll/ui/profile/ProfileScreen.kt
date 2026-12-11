package com.mehmtcan.brainscroll.ui.profile

import androidx.compose.foundation.layout.offset
import androidx.compose.ui.semantics.selected
import brainscroll.shared.generated.resources.confirm_cancel
import brainscroll.shared.generated.resources.favorites_none_match
import brainscroll.shared.generated.resources.favorites_only_records
import brainscroll.shared.generated.resources.favorites_pill_daily
import brainscroll.shared.generated.resources.favorites_remove_confirm
import brainscroll.shared.generated.resources.favorites_remove_text
import brainscroll.shared.generated.resources.favorites_remove_title
import brainscroll.shared.generated.resources.favorites_sort_fastest
import brainscroll.shared.generated.resources.favorites_sort_oldest
import brainscroll.shared.generated.resources.favorites_sort_recent
import brainscroll.shared.generated.resources.favorites_sort_title
import brainscroll.shared.generated.resources.howto_done
import brainscroll.shared.generated.resources.month_short_1
import brainscroll.shared.generated.resources.month_short_2
import brainscroll.shared.generated.resources.month_short_3
import brainscroll.shared.generated.resources.month_short_4
import brainscroll.shared.generated.resources.month_short_5
import brainscroll.shared.generated.resources.month_short_6
import brainscroll.shared.generated.resources.month_short_7
import brainscroll.shared.generated.resources.month_short_8
import brainscroll.shared.generated.resources.month_short_9
import brainscroll.shared.generated.resources.month_short_10
import brainscroll.shared.generated.resources.month_short_11
import brainscroll.shared.generated.resources.month_short_12
import com.mehmtcan.brainscroll.ui.components.AppSwitch
import com.mehmtcan.brainscroll.ui.components.ConfirmDialog
import com.mehmtcan.brainscroll.ui.components.FilterChip
import com.mehmtcan.brainscroll.ui.components.HeartButton
import org.jetbrains.compose.resources.StringResource
import brainscroll.shared.generated.resources.settings_preferences
import brainscroll.shared.generated.resources.settings_look
import brainscroll.shared.generated.resources.settings_account
import brainscroll.shared.generated.resources.settings_privacy
import androidx.compose.ui.draw.clip
import brainscroll.shared.generated.resources.stats_all_games
import brainscroll.shared.generated.resources.stats_not_played
import brainscroll.shared.generated.resources.stats_played_count
import brainscroll.shared.generated.resources.stats_your_games
import com.mehmtcan.brainscroll.ui.components.PillSegmented
import com.mehmtcan.brainscroll.ui.home.GameThumbnailImage
import androidx.compose.foundation.border
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import brainscroll.shared.generated.resources.profile_edit
import brainscroll.shared.generated.resources.profile_feed_run_hint
import brainscroll.shared.generated.resources.profile_guest_subtitle
import brainscroll.shared.generated.resources.profile_guest_title
import brainscroll.shared.generated.resources.profile_keep_text
import brainscroll.shared.generated.resources.profile_keep_title
import brainscroll.shared.generated.resources.profile_section_activity
import brainscroll.shared.generated.resources.profile_section_social
import brainscroll.shared.generated.resources.profile_sign_in
import brainscroll.shared.generated.resources.sign_in_apple
import brainscroll.shared.generated.resources.sign_in_google
import brainscroll.shared.generated.resources.tab_profile
import brainscroll.shared.generated.resources.unit_day
import brainscroll.shared.generated.resources.unit_days
import com.mehmtcan.brainscroll.ui.components.AppButton
import com.mehmtcan.brainscroll.ui.components.AppleSignInButton
import com.mehmtcan.brainscroll.ui.components.GoogleSignInButton
import com.mehmtcan.brainscroll.ui.components.LineIcon
import com.mehmtcan.brainscroll.ui.components.ModalSheet
import com.mehmtcan.brainscroll.ui.components.PlayerAvatar
import com.mehmtcan.brainscroll.ui.social.RanksSignIn
import com.mehmtcan.brainscroll.ui.theme.textSoft
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.rotate
import com.mehmtcan.brainscroll.ui.motion.Motion
import androidx.compose.foundation.horizontalScroll
import com.mehmtcan.brainscroll.ui.components.AppTextButton
import com.mehmtcan.brainscroll.ui.home.displayName
import brainscroll.shared.generated.resources.favorites_all
import brainscroll.shared.generated.resources.favorites_record
import brainscroll.shared.generated.resources.favorites_replay
import androidx.compose.foundation.background
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import brainscroll.shared.generated.resources.a11y_answer_streak
import brainscroll.shared.generated.resources.a11y_flow_record
import brainscroll.shared.generated.resources.a11y_day_streak
import brainscroll.shared.generated.resources.account_apple
import brainscroll.shared.generated.resources.account_google
import brainscroll.shared.generated.resources.account_guest
import brainscroll.shared.generated.resources.account_guest_hint
import brainscroll.shared.generated.resources.account_offline
import brainscroll.shared.generated.resources.account_offline_short
import brainscroll.shared.generated.resources.backup_done
import brainscroll.shared.generated.resources.backup_pending
import brainscroll.shared.generated.resources.home_streaks_answer
import brainscroll.shared.generated.resources.home_streaks_day
import brainscroll.shared.generated.resources.profile_favorites_hint
import brainscroll.shared.generated.resources.profile_ranks_hint
import brainscroll.shared.generated.resources.profile_settings_hint
import brainscroll.shared.generated.resources.profile_stats_hint
import brainscroll.shared.generated.resources.stat_won
import brainscroll.shared.generated.resources.streak_best
import com.mehmtcan.brainscroll.account.AccountState
import com.mehmtcan.brainscroll.ui.components.ForwardChevron
import com.mehmtcan.brainscroll.ui.daily.FlameIcon
import com.mehmtcan.brainscroll.ui.feed.BoltIcon
import com.mehmtcan.brainscroll.ui.streak.StreakInfoSheet
import com.mehmtcan.brainscroll.ui.streak.StreakKind
import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import brainscroll.shared.generated.resources.profile_settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.mehmtcan.brainscroll.telemetry.NoTelemetry
import com.mehmtcan.brainscroll.telemetry.Telemetry
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mehmtcan.brainscroll.ui.pro.LocalPro
import brainscroll.shared.generated.resources.pro_badge
import brainscroll.shared.generated.resources.profile_get_pro
import com.mehmtcan.brainscroll.ui.pro.PaywallSource
import com.mehmtcan.brainscroll.ui.pro.Crown
import com.mehmtcan.brainscroll.ui.theme.Accent
import com.mehmtcan.brainscroll.ui.theme.LocalBrainScrollColors
import com.mehmtcan.brainscroll.ui.theme.withAccent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.stats_matchsticks
import brainscroll.shared.generated.resources.stats_lasers
import brainscroll.shared.generated.resources.stats_untangle
import brainscroll.shared.generated.resources.stats_codebreaker
import brainscroll.shared.generated.resources.stats_fences
import brainscroll.shared.generated.resources.stats_letterswap
import brainscroll.shared.generated.resources.stat_best_score
import brainscroll.shared.generated.resources.stats_anglesense
import brainscroll.shared.generated.resources.stats_dotcount
import brainscroll.shared.generated.resources.stats_exitpath
import brainscroll.shared.generated.resources.stats_findcountry
import brainscroll.shared.generated.resources.stats_whichcountry
import brainscroll.shared.generated.resources.stats_findcapital
import brainscroll.shared.generated.resources.stats_fillratio
import brainscroll.shared.generated.resources.stats_wordhunt
import brainscroll.shared.generated.resources.favorite_wordhunt_result
import brainscroll.shared.generated.resources.favorite_wordhunt_tag
import brainscroll.shared.generated.resources.stats_wordladder
import brainscroll.shared.generated.resources.stats_mirror
import brainscroll.shared.generated.resources.stats_crosssum
import brainscroll.shared.generated.resources.stats_oddone
import brainscroll.shared.generated.resources.stats_greaterless
import brainscroll.shared.generated.resources.stats_lamps
import brainscroll.shared.generated.resources.stats_lonenumber
import brainscroll.shared.generated.resources.stats_zerosones
import brainscroll.shared.generated.resources.stats_rectangles
import brainscroll.shared.generated.resources.stats_colorseq
import brainscroll.shared.generated.resources.stats_cubefold
import brainscroll.shared.generated.resources.stats_flashgrid
import brainscroll.shared.generated.resources.stat_best_rounds
import brainscroll.shared.generated.resources.favorite_flashgrid_result
import brainscroll.shared.generated.resources.favorite_colorseq_result
import brainscroll.shared.generated.resources.favorite_colorseq_tag
import brainscroll.shared.generated.resources.favorite_cubefold_result
import brainscroll.shared.generated.resources.favorite_cubefold_tag
import brainscroll.shared.generated.resources.favorite_flashgrid_tag
import brainscroll.shared.generated.resources.favorite_lonenumber_result
import brainscroll.shared.generated.resources.favorite_fences_result
import brainscroll.shared.generated.resources.favorite_letterswap_result
import brainscroll.shared.generated.resources.favorite_letterswap_tag
import brainscroll.shared.generated.resources.favorite_anglesense_result
import brainscroll.shared.generated.resources.favorite_anglesense_tag
import brainscroll.shared.generated.resources.favorite_dotcount_result
import brainscroll.shared.generated.resources.favorite_dotcount_tag
import brainscroll.shared.generated.resources.favorite_exitpath_result
import brainscroll.shared.generated.resources.favorite_findcountry_result
import brainscroll.shared.generated.resources.favorite_findcountry_tag
import brainscroll.shared.generated.resources.favorite_whichcountry_result
import brainscroll.shared.generated.resources.favorite_whichcountry_tag
import brainscroll.shared.generated.resources.favorite_findcapital_tag
import brainscroll.shared.generated.resources.favorite_findcapital_result
import brainscroll.shared.generated.resources.favorite_exitpath_tag
import brainscroll.shared.generated.resources.favorite_fillratio_result
import brainscroll.shared.generated.resources.favorite_fillratio_tag
import brainscroll.shared.generated.resources.favorite_wordladder_result
import brainscroll.shared.generated.resources.favorite_wordladder_tag
import brainscroll.shared.generated.resources.favorite_mirror_result
import brainscroll.shared.generated.resources.favorite_mirror_tag
import brainscroll.shared.generated.resources.favorite_oddone_result
import brainscroll.shared.generated.resources.favorite_crosssum_result
import brainscroll.shared.generated.resources.favorite_crosssum_tag
import brainscroll.shared.generated.resources.favorite_oddone_tag
import brainscroll.shared.generated.resources.favorite_fences_tag
import brainscroll.shared.generated.resources.favorite_greaterless_result
import brainscroll.shared.generated.resources.favorite_greaterless_tag
import brainscroll.shared.generated.resources.favorite_lamps_result
import brainscroll.shared.generated.resources.favorite_lamps_tag
import brainscroll.shared.generated.resources.favorite_lonenumber_tag
import brainscroll.shared.generated.resources.favorite_zerosones_result
import brainscroll.shared.generated.resources.favorite_zerosones_tag
import brainscroll.shared.generated.resources.favorite_rectangles_result
import brainscroll.shared.generated.resources.favorite_rectangles_tag
import brainscroll.shared.generated.resources.favorite_codebreaker_result
import brainscroll.shared.generated.resources.favorite_codebreaker_tag
import brainscroll.shared.generated.resources.stats_fruitmath
import brainscroll.shared.generated.resources.favorite_fruitmath_result
import brainscroll.shared.generated.resources.favorite_fruitmath_tag
import brainscroll.shared.generated.resources.favorite_untangle_result
import brainscroll.shared.generated.resources.favorite_untangle_tag
import brainscroll.shared.generated.resources.favorite_lasers_result
import brainscroll.shared.generated.resources.favorite_lasers_tag
import brainscroll.shared.generated.resources.favorite_matchsticks_result
import brainscroll.shared.generated.resources.favorite_matchsticks_tag
import brainscroll.shared.generated.resources.daily_freeze
import brainscroll.shared.generated.resources.favorite_daily_tag
import brainscroll.shared.generated.resources.favorite_lost
import brainscroll.shared.generated.resources.favorite_won
import brainscroll.shared.generated.resources.favorites_empty
import brainscroll.shared.generated.resources.favorites_title
import brainscroll.shared.generated.resources.stat_best_streak
import brainscroll.shared.generated.resources.stat_best_time
import brainscroll.shared.generated.resources.stat_day_streak
import brainscroll.shared.generated.resources.stat_played
import brainscroll.shared.generated.resources.stat_streak
import brainscroll.shared.generated.resources.stat_win_rate
import brainscroll.shared.generated.resources.favorite_memory_result
import brainscroll.shared.generated.resources.favorite_memory_tag
import brainscroll.shared.generated.resources.stat_fewest_moves
import brainscroll.shared.generated.resources.stats_daily
import brainscroll.shared.generated.resources.stats_memory
import brainscroll.shared.generated.resources.stats_tubes
import brainscroll.shared.generated.resources.stats_mines
import brainscroll.shared.generated.resources.stats_sudoku
import brainscroll.shared.generated.resources.stats_lights
import brainscroll.shared.generated.resources.stats_slide
import brainscroll.shared.generated.resources.stats_target
import brainscroll.shared.generated.resources.stat_three_stars
import brainscroll.shared.generated.resources.stats_hanoi
import brainscroll.shared.generated.resources.stats_queens
import brainscroll.shared.generated.resources.stats_tents
import brainscroll.shared.generated.resources.stats_arrows
import brainscroll.shared.generated.resources.stats_axissum
import brainscroll.shared.generated.resources.stats_ballslide
import brainscroll.shared.generated.resources.stats_colorflow
import brainscroll.shared.generated.resources.stats_topicgroups
import brainscroll.shared.generated.resources.ranks_friends
import brainscroll.shared.generated.resources.profile_friends_hint
import brainscroll.shared.generated.resources.app_icon_hint
import brainscroll.shared.generated.resources.app_icon_title
import brainscroll.shared.generated.resources.profile_friends_a11y
import brainscroll.shared.generated.resources.profile_friends_add_name
import brainscroll.shared.generated.resources.profile_friends_empty_text
import brainscroll.shared.generated.resources.profile_friends_invite
import brainscroll.shared.generated.resources.profile_friends_more
import brainscroll.shared.generated.resources.profile_friends_requests
import brainscroll.shared.generated.resources.friends_add
import brainscroll.shared.generated.resources.friends_empty_title
import brainscroll.shared.generated.resources.friends_invite_message
import com.mehmtcan.brainscroll.social.FriendsState
import com.mehmtcan.brainscroll.social.inviteLink
import com.mehmtcan.brainscroll.ui.share.LocalShareText
import brainscroll.shared.generated.resources.favorite_topicgroups_result
import brainscroll.shared.generated.resources.favorite_topicgroups_tag
import brainscroll.shared.generated.resources.favorite_colorflow_result
import brainscroll.shared.generated.resources.favorite_colorflow_tag
import brainscroll.shared.generated.resources.favorite_ballslide_result
import brainscroll.shared.generated.resources.favorite_ballslide_tag
import brainscroll.shared.generated.resources.favorite_axissum_result
import brainscroll.shared.generated.resources.favorite_axissum_tag
import brainscroll.shared.generated.resources.stats_nonogram
import brainscroll.shared.generated.resources.favorite_nonogram_result
import brainscroll.shared.generated.resources.favorite_nonogram_tag
import brainscroll.shared.generated.resources.stat_flawless
import brainscroll.shared.generated.resources.favorite_arrows_result
import brainscroll.shared.generated.resources.favorite_arrows_tag
import brainscroll.shared.generated.resources.stats_blockout
import brainscroll.shared.generated.resources.favorite_blockout_result
import brainscroll.shared.generated.resources.favorite_blockout_tag
import brainscroll.shared.generated.resources.stats_jigsaw
import brainscroll.shared.generated.resources.favorite_jigsaw_result
import brainscroll.shared.generated.resources.favorite_jigsaw_tag
import brainscroll.shared.generated.resources.favorite_tents_result
import brainscroll.shared.generated.resources.favorite_tents_tag
import brainscroll.shared.generated.resources.favorite_queens_result
import brainscroll.shared.generated.resources.favorite_queens_tag
import brainscroll.shared.generated.resources.stats_line
import brainscroll.shared.generated.resources.stats_pipes
import brainscroll.shared.generated.resources.favorite_hanoi_result
import brainscroll.shared.generated.resources.favorite_hanoi_tag
import brainscroll.shared.generated.resources.favorite_line_result
import brainscroll.shared.generated.resources.favorite_line_stars
import brainscroll.shared.generated.resources.favorite_line_tag
import brainscroll.shared.generated.resources.favorite_pipes_result
import brainscroll.shared.generated.resources.favorite_pipes_tag
import brainscroll.shared.generated.resources.favorite_target_result
import brainscroll.shared.generated.resources.favorite_target_tag
import brainscroll.shared.generated.resources.favorite_slide_result
import brainscroll.shared.generated.resources.favorite_slide_tag
import brainscroll.shared.generated.resources.favorite_lights_result
import brainscroll.shared.generated.resources.favorite_lights_tag
import brainscroll.shared.generated.resources.favorite_sudoku_result
import brainscroll.shared.generated.resources.favorite_sudoku_tag
import brainscroll.shared.generated.resources.favorite_mines_result
import brainscroll.shared.generated.resources.favorite_mines_tag
import brainscroll.shared.generated.resources.favorite_tubes_result
import brainscroll.shared.generated.resources.favorite_tubes_tag
import brainscroll.shared.generated.resources.stats_endless
import brainscroll.shared.generated.resources.stats_title
import brainscroll.shared.generated.resources.tab_ranks
import com.mehmtcan.brainscroll.daily.formatDuration
import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.ui.components.SegmentedControl
import com.mehmtcan.brainscroll.ui.home.difficultyName
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.line.lineStars
import com.mehmtcan.brainscroll.game.moveCount
import com.mehmtcan.brainscroll.game.wordle.FinishedRound
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.Mode
import com.mehmtcan.brainscroll.ui.components.Chip
import com.mehmtcan.brainscroll.game.wordle.Outcome
import com.mehmtcan.brainscroll.time.IstanbulDay
import com.mehmtcan.brainscroll.ui.feed.ProfileState
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.Radius
import com.mehmtcan.brainscroll.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/** Where the profile can lead. Each is a page of its own with a back button (docs/decisions.md, Sadeleştirme). */
enum class ProfileTarget { Stats, Favorites, Settings, Ranks, Friends, AppIcon, Badges }

/**
 * The profile tab, top to bottom: the title, who you are (an avatar, the name and a way to edit it; for a guest, a line that
 * asks to sign in), the two streaks with a few words each (tap one to see what it means), three numbers that sum you up, and
 * two groups of lines that lead to the pages: "Your activity" (statistics, favorites, leaderboards) and "Social & settings"
 * (friends, settings). Each line says in a few words what is behind it.
 */
@Composable
fun ProfileScreen(
    profile: ProfileState,
    account: AccountState,
    onOpen: (ProfileTarget) -> Unit,
    modifier: Modifier = Modifier,
    /** The name on the tables, once the player has one. */
    username: String? = null,
    /** Opens the purchase screen from the Pro card. */
    onPro: (PaywallSource) -> Unit = {},
    telemetry: Telemetry = NoTelemetry,
    /**
     * The sign-in choices. The "Sign in" button of a guest opens them in a sheet right on this page where there are two (Google and
     * Apple, on iOS); where there is only Google (Android) it starts the Google sign-in at once. Null: it opens the settings.
     */
    signIn: RanksSignIn? = null,
    /** My friends, for the card under the identity card. Null until they are known (or for a player who cannot have any yet). */
    friends: FriendsState? = null,
    /** My invite code, the one in the invite message. Null until the player has a username. */
    inviteCode: String? = null,
    /** The icon of the home screen can be changed on this device: the row to its page is shown. */
    showAppIcon: Boolean = false,
    /** Puts the accessory of an earned badge on the mascot of the level card (null takes it off). */
    onWearBadge: (com.mehmtcan.brainscroll.progress.Badge?) -> Unit = {},
) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    // The endless numbers already include memory match, so only the daily puzzle is added.
    val played = profile.stats.played + profile.daily.played
    val won = profile.stats.won + profile.daily.won
    var streakInfo by remember { mutableStateOf<StreakKind?>(null) }
    var signInSheet by remember { mutableStateOf(false) }
    val named = (account as? AccountState.SignedIn)?.let { it.kind != AccountState.SignedIn.Kind.Anonymous } == true
    // Signing in worked: the sheet has done its job.
    LaunchedEffect(named) { if (named) signInSheet = false }
    val askSignIn = {
        when {
            // Where Apple is offered too (iOS) there is a choice to make: the sheet. Where only Google is, go straight to it.
            signIn == null -> onOpen(ProfileTarget.Settings)
            signIn.canSignInWithApple -> signInSheet = true
            else -> signIn.onSignInWithGoogle()
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            // On a tablet the cards stay phone-wide in the middle instead of stretching across the screen.
            modifier = Modifier.widthIn(max = 600.dp).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            Spacer(Modifier.height(Spacing.sm))
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicText(
                    text = stringResource(Res.string.tab_profile),
                    style = type.display.copy(color = colors.textPrimary, fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                // The day streak, small, next to the store: it opens the same explanation the big tile did.
                val streakDescription = stringResource(Res.string.a11y_day_streak, profile.dayStreak.current)
                Row(
                    modifier = Modifier
                        .testTag("dayStreakTile")
                        .heightIn(min = 48.dp)
                        .semantics(mergeDescendants = true) { contentDescription = streakDescription }
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button) { streakInfo = StreakKind.Daily }
                        .padding(horizontal = Spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    FlameIcon(colors.streakDay, 20.dp)
                    BasicText(profile.dayStreak.current.toString(), style = type.title.copy(color = colors.streakDay))
                }
                val settingsLabel = stringResource(Res.string.profile_settings)
                Box(
                    modifier = Modifier
                        .testTag("settingsGear")
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button) { onOpen(ProfileTarget.Settings) }
                        .semantics { contentDescription = settingsLabel },
                    contentAlignment = Alignment.Center,
                ) { LineIcon(LineIcon.Gear, colors.textPrimary, size = 26.dp) }
            }
            run {
                val pro = LocalPro.current
                val isPro by pro.isPro.collectAsStateWithLifecycle()
                // One wide button over the card for a player who can still buy Pro (the store icon of the other tabs is not here).
                if (pro.available && !isPro) ProBanner(onOpen = { onPro(PaywallSource.Profile) })
                val signedIn = account as? AccountState.SignedIn
                val provider = when {
                    signedIn == null -> stringResource(Res.string.account_offline_short)
                    signedIn.kind == AccountState.SignedIn.Kind.Google -> stringResource(Res.string.account_google)
                    signedIn.kind == AccountState.SignedIn.Kind.Apple -> stringResource(Res.string.account_apple)
                    else -> stringResource(Res.string.account_guest)
                }
                val name = if (named) username ?: signedIn?.email ?: provider else stringResource(Res.string.profile_guest_title)
                ProfileHero(
                    name = name, named = named, progress = profile.progress,
                    // Only the golden PRO pill of a Pro player: the store icon at the top is the way to buy, so no second "Get Pro" here.
                    pro = { if (pro.available && isPro) ProPill(true, onOpen = { onPro(PaywallSource.Profile) }) },
                )
            }

            // A guest's card stays right under the hero: keeping the games is the thing most worth seeing.
            if (!named) SignInCard(offline = account !is AccountState.SignedIn, onSignIn = askSignIn)

            // The three pages the player comes back to most, one tap away.
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md), modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max)) {
                ShortcutTile(LineIcon.Bars, stringResource(Res.string.stats_title), "tileStats", Modifier.weight(1f).fillMaxHeight()) { onOpen(ProfileTarget.Stats) }
                ShortcutTile(LineIcon.Heart, stringResource(Res.string.favorites_title), "tileFavorites", Modifier.weight(1f).fillMaxHeight()) { onOpen(ProfileTarget.Favorites) }
                ShortcutTile(LineIcon.Trophy, stringResource(Res.string.tab_ranks), "tileRanks", Modifier.weight(1f).fillMaxHeight()) {
                    // The tables are for signed-in players: a guest is asked to sign in instead of seeing them.
                    if (named || account !is AccountState.SignedIn) onOpen(ProfileTarget.Ranks) else askSignIn()
                }
            }

            BadgeRow(
                profile.progress,
                onWear = onWearBadge,
                onOpenAll = { onOpen(ProfileTarget.Badges) },
            )

            // Under the badges on purpose: the card is cut by the bottom bar, which tells that the page goes on.
            if (named) FriendsCard(friends, inviteCode, onOpenFriends = { onOpen(ProfileTarget.Friends) })

            if (showAppIcon) {
                ProfileGroup(stringResource(Res.string.profile_section_social)) {
                    ProfileRow(LineIcon.Sparkle, stringResource(Res.string.app_icon_title), stringResource(Res.string.app_icon_hint), last = true) { onOpen(ProfileTarget.AppIcon) }
                }
            }
            Spacer(Modifier.height(Spacing.xl))
        }
        when (streakInfo) {
            StreakKind.Daily -> StreakInfoSheet(
                StreakKind.Daily,
                current = profile.dayStreak.current,
                best = profile.dayStreak.best,
                freezes = profile.dayStreak.freezesAvailable,
                onClose = { streakInfo = null },
            )
            StreakKind.Win -> StreakInfoSheet(StreakKind.Win, current = null, best = profile.bestFlow, onClose = { streakInfo = null })
            null -> Unit
        }
        if (signInSheet && signIn != null) SignInSheet(signIn, onDismiss = { signInSheet = false })
    }
}

/**
 * The wide, loud "Get Pro" button over the hero card: it should make a player want to look at the store. A band of light sweeps across
 * it every two seconds (parked with reduced motion).
 */
@Composable
private fun ProBanner(onOpen: () -> Unit) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val shine = rememberShine(cycleMillis = 2400)
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Row(
            modifier = Modifier
                .testTag("proCard")
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .clip(Radius.pill)
                .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(colors.accent, androidx.compose.ui.graphics.lerp(colors.accent, Color.White, 0.3f), colors.accent)))
                .shine { shine.value }
                .clickable(role = Role.Button, onClick = onOpen)
                .padding(horizontal = Spacing.lg, vertical = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Crown(width = 30.dp, tint = colors.accentOn)
            Spacer(Modifier.width(Spacing.sm))
            BasicText(stringResource(Res.string.profile_get_pro), style = type.title.copy(color = colors.accentOn, fontWeight = FontWeight.Bold))
        }
    }
}

/**
 * Who is playing, the same for a guest and a signed-in player: an avatar on the left, the name and a line under it. A player with a
 * name gets the avatar made of the first letter of the name and a button to edit the profile at the right edge; a guest gets a
 * plain person and a line about the progress.
 */
@Composable
private fun ProfileHeader(account: AccountState, username: String?, onPro: (PaywallSource) -> Unit) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val pro = LocalPro.current
    val isPro by pro.isPro.collectAsStateWithLifecycle()
    val signedIn = account as? AccountState.SignedIn
    val named = signedIn != null && signedIn.kind != AccountState.SignedIn.Kind.Anonymous
    val provider = when {
        signedIn == null -> stringResource(Res.string.account_offline_short)
        signedIn.kind == AccountState.SignedIn.Kind.Google -> stringResource(Res.string.account_google)
        signedIn.kind == AccountState.SignedIn.Kind.Apple -> stringResource(Res.string.account_apple)
        else -> stringResource(Res.string.account_guest)
    }
    val name = if (named) username ?: signedIn?.email ?: provider else stringResource(Res.string.profile_guest_title)
    Row(
        modifier = Modifier.testTag("accountCard").fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        val avatar: @Composable () -> Unit = {
            if (named) {
                PlayerAvatar(name, 64.dp)
            } else {
                Box(Modifier.size(64.dp).background(colors.bgRaised, CircleShape), contentAlignment = Alignment.Center) {
                    LineIcon(LineIcon.Person, colors.textSoft, size = 32.dp)
                }
            }
        }
        // A Pro player's avatar has a golden ring and a crown.
        if (pro.available && isPro) ProAvatarFrame(avatar) else avatar()
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            BasicText(name, style = type.title.copy(color = colors.textPrimary), maxLines = 2, overflow = TextOverflow.Ellipsis)
            BasicText(
                text = if (named) provider else stringResource(Res.string.profile_guest_subtitle),
                style = type.body.copy(color = colors.textSoft),
            )
            // Pro, right under the name: a golden PRO pill for a Pro player, a green "Get Pro" pill that opens the store for the others.
            // Not drawn where nothing can be bought (desktop, no store keys).
            if (pro.available) ProPill(isPro, onOpen = { onPro(PaywallSource.Profile) }, modifier = Modifier.padding(top = Spacing.sm))
        }
    }
}

/**
 * The guest's card: what signing in gives (the games are kept) and the button that does it. The button opens the sign-in right
 * here; offline there is nothing to press, only the words.
 */
@Composable
private fun SignInCard(offline: Boolean, onSignIn: () -> Unit) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    // With big text the button goes under the words instead of squeezing them into one word per line.
    val stacked = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.2f
    val signInButton: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .testTag("profileSignIn")
                .heightIn(min = 48.dp)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onSignIn),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier.heightIn(min = 36.dp).border(1.5.dp, colors.accent, Radius.pill).padding(horizontal = Spacing.md),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(stringResource(Res.string.profile_sign_in), style = type.label.copy(color = colors.accent))
            }
        }
    }
    val words: @Composable (Modifier) -> Unit = { m ->
        Column(m, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            BasicText(stringResource(Res.string.profile_keep_title), style = type.heading.copy(color = colors.textPrimary))
            BasicText(
                text = stringResource(if (offline) Res.string.account_offline else Res.string.profile_keep_text),
                style = type.caption.copy(color = colors.textSoft),
            )
        }
    }
    Row(
        modifier = Modifier
            .testTag("signInCard")
            .fillMaxWidth()
            .background(colors.bgSurface, Radius.card)
            .padding(horizontal = Spacing.lg, vertical = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        LineIcon(LineIcon.Cloud, colors.textPrimary, size = 28.dp)
        Box(Modifier.width(1.dp).height(40.dp).background(colors.borderSubtle))
        if (stacked) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                words(Modifier)
                if (!offline) signInButton()
            }
        } else {
            words(Modifier.weight(1f))
            if (!offline) signInButton()
        }
    }
}

/**
 * The friends of a signed-in player, right under the identity card. Three looks:
 * - nobody yet: a short invitation, a big "Invite a friend" button that opens the share menu of the device (the message with the
 *   link and the code) and a quieter "Add by username" that opens the friends page;
 * - friends: a strip of up to four avatars ("+N" for the rest) and a "+ Add" button; the card opens the friends page;
 * - not known yet (offline, or no username): a plain line that opens the friends page, which says what to do first.
 * Waiting requests show their number. Where the device has no share menu (the desktop) the invite button opens the friends page,
 * which has the copy buttons.
 */
@Composable
private fun FriendsCard(friends: FriendsState?, inviteCode: String?, onOpenFriends: () -> Unit) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val share = LocalShareText.current
    val message = inviteCode?.let { stringResource(Res.string.friends_invite_message, it, inviteLink(it)) }
    val invite: () -> Unit = if (share != null && message != null) ({ share.share(message) }) else onOpenFriends
    val requests = friends?.incoming?.size ?: 0
    val card = Modifier.testTag("friendsCard").fillMaxWidth().background(colors.bgSurface, Radius.card)

    when {
        friends == null -> Row(
            modifier = card
                .heightIn(min = 64.dp)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onOpenFriends)
                .padding(horizontal = Spacing.lg, vertical = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            LineIcon(LineIcon.People, colors.textPrimary, size = 28.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                BasicText(stringResource(Res.string.ranks_friends), style = type.heading.copy(color = colors.textPrimary))
                BasicText(stringResource(Res.string.profile_friends_hint), style = type.caption.copy(color = colors.textSoft))
            }
            ForwardChevron(colors.textSoft)
        }

        friends.friends.isEmpty() -> Column(
            modifier = card.padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                LineIcon(LineIcon.People, colors.accent, size = 24.dp)
                BasicText(
                    stringResource(Res.string.friends_empty_title),
                    style = type.heading.copy(color = colors.textPrimary),
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
            }
            BasicText(stringResource(Res.string.profile_friends_empty_text), style = type.body.copy(color = colors.textSoft))
            if (requests > 0) RequestsLine(requests, onOpenFriends)
            AppButton(
                text = stringResource(Res.string.profile_friends_invite),
                onClick = invite,
                primary = true,
                modifier = Modifier.testTag("friendsInvite").padding(top = Spacing.xs),
            )
            Box(
                modifier = Modifier
                    .testTag("friendsAddByName")
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onOpenFriends),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(stringResource(Res.string.profile_friends_add_name), style = type.label.copy(color = colors.textSecondary))
            }
        }

        else -> Column(
            modifier = card
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onOpenFriends)
                .padding(horizontal = Spacing.lg, vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            val count = friends.friends.size
            val description = stringResource(Res.string.profile_friends_a11y, count)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                LineIcon(LineIcon.People, colors.textPrimary, size = 28.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    BasicText(stringResource(Res.string.ranks_friends), style = type.heading.copy(color = colors.textPrimary), modifier = Modifier.semantics { heading() })
                    Row(
                        modifier = Modifier.testTag("friendsStrip").semantics(mergeDescendants = true) { contentDescription = description },
                        horizontalArrangement = Arrangement.spacedBy((-8).dp),
                    ) {
                        friends.friends.take(MAX_FRIEND_AVATARS).forEach { PlayerAvatar(it, 32.dp, ring = colors.bgSurface, ringWidth = 2.dp) }
                        if (count > MAX_FRIEND_AVATARS) {
                            Box(Modifier.size(32.dp).background(colors.bgRaised, CircleShape).border(2.dp, colors.bgSurface, CircleShape), contentAlignment = Alignment.Center) {
                                BasicText(stringResource(Res.string.profile_friends_more, count - MAX_FRIEND_AVATARS), style = type.caption.copy(color = colors.textPrimary))
                            }
                        }
                    }
                }
                // The touch area is 48 dp, the pill 36.
                Box(
                    modifier = Modifier
                        .testTag("friendsAdd")
                        .heightIn(min = 48.dp)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = invite),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier.heightIn(min = 36.dp).border(1.5.dp, colors.accent, Radius.pill).padding(horizontal = Spacing.md),
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicText("+ " + stringResource(Res.string.friends_add), style = type.label.copy(color = colors.accent))
                    }
                }
            }
            if (requests > 0) RequestsLine(requests, onOpenFriends)
        }
    }
}

/** "Requests waiting: 2", in the accent color, under the friends; it opens the friends page where they are answered. */
@Composable
private fun RequestsLine(count: Int, onOpen: () -> Unit) {
    BasicText(
        text = stringResource(Res.string.profile_friends_requests, count),
        style = BrainScrollTheme.typography.label.copy(color = BrainScrollTheme.colors.accent),
        modifier = Modifier
            .testTag("friendsRequests")
            .heightIn(min = 32.dp)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onOpen),
    )
}

private const val MAX_FRIEND_AVATARS = 4

/** The sign-in, in a sheet over the profile: Google, and Apple where the device has it. */
@Composable
private fun SignInSheet(signIn: RanksSignIn, onDismiss: () -> Unit) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    ModalSheet(onDismiss = onDismiss, tag = "signInSheet") { close ->
        BasicText(stringResource(Res.string.profile_keep_title), style = type.title.copy(color = colors.textPrimary))
        BasicText(stringResource(Res.string.profile_keep_text), style = type.body.copy(color = colors.textSoft))
        // Apple first and filled, Google under it and a step quieter: the order and weight players know from other apps.
        if (signIn.canSignInWithApple) AppleSignInButton(stringResource(Res.string.sign_in_apple), { close(); signIn.onSignInWithApple() }, Modifier.testTag("signInApple"))
        GoogleSignInButton(stringResource(Res.string.sign_in_google), { close(); signIn.onSignInWithGoogle() }, Modifier.testTag("signInGoogle"))
    }
}

/**
 * One streak: its icon and name, the number now (with its unit) and a few words under it: the best so far for the day streak, what
 * the number counts for the feed record. The whole tile opens the explanation.
 */
@Composable
private fun StreakTile(kind: StreakKind, title: String, current: Int, best: Int?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val accent = if (kind == StreakKind.Daily) colors.streakDay else colors.streakAnswer
    val description = stringResource(if (kind == StreakKind.Daily) Res.string.a11y_day_streak else Res.string.a11y_flow_record, current)
    val unit = stringResource(if (current == 1) Res.string.unit_day else Res.string.unit_days)
    val note = if (best != null) {
        stringResource(Res.string.streak_best, best) + " " + stringResource(if (best == 1) Res.string.unit_day else Res.string.unit_days)
    } else {
        stringResource(Res.string.profile_feed_run_hint)
    }
    Column(
        modifier = modifier
            .testTag(if (kind == StreakKind.Daily) "dayStreakTile" else "winStreakTile")
            .background(colors.bgSurface, Radius.card)
            .semantics(mergeDescendants = true) { contentDescription = description }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onClick)
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            if (kind == StreakKind.Daily) FlameIcon(accent) else BoltIcon(accent)
            BasicText(title, style = type.caption.copy(color = colors.textPrimary), maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            BasicText(current.toString(), style = type.display.copy(color = accent))
            if (kind == StreakKind.Daily) {
                BasicText(unit, style = type.body.copy(color = colors.textSoft), modifier = Modifier.padding(bottom = 6.dp))
            }
        }
        BasicText(note, style = type.caption.copy(color = colors.textSoft))
    }
}

/** A tile that opens a page of the profile: an icon over a name. */
@Composable
private fun ShortcutTile(icon: LineIcon, label: String, tag: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    Column(
        modifier = modifier
            .testTag(tag)
            .background(colors.bgSurface, Radius.card)
            .clip(Radius.card)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = Spacing.md, horizontal = Spacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        LineIcon(icon, colors.textPrimary, size = 28.dp)
        // One line, shrunk until the word fits: "Leaderboards" is long in some languages and on big text.
        var size by remember(label) { mutableStateOf(14f) }
        BasicText(
            label,
            style = type.label.copy(color = colors.textPrimary, textAlign = TextAlign.Center, fontSize = size.sp),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { if (it.hasVisualOverflow && size > 6f) size -= 0.5f },
        )
    }
}

@Composable
private fun SummaryNumber(value: String, label: String, modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        BasicText(value, style = type.display.copy(color = colors.textPrimary), maxLines = 1, softWrap = false)
        BasicText(label, style = type.caption.copy(color = colors.textSoft, textAlign = TextAlign.Center), maxLines = 2)
    }
}

@Composable
private fun SummaryDivider() {
    Box(Modifier.width(1.dp).height(40.dp).background(BrainScrollTheme.colors.borderSubtle))
}

/** A small label over a card that holds a few lines of the list. */
@Composable
internal fun ProfileGroup(label: String, content: @Composable ColumnScope.() -> Unit) {
    val colors = BrainScrollTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        GroupLabel(label)
        Column(Modifier.fillMaxWidth().background(colors.bgSurface, Radius.card)) { content() }
    }
}

/** The small spaced-out label over a group of a page. */
@Composable
internal fun GroupLabel(label: String) {
    BasicText(
        text = label,
        style = BrainScrollTheme.typography.caption.copy(color = BrainScrollTheme.colors.textSoft, letterSpacing = 1.5.sp, fontWeight = FontWeight.Medium),
        modifier = Modifier.padding(horizontal = Spacing.xs),
    )
}

/** A line of a group: an icon, a name with a few words under it, an optional small value and a chevron. A hairline below, except the last. */
@Composable
private fun ProfileRow(icon: LineIcon, title: String, hint: String? = null, value: String? = null, last: Boolean = false, onClick: () -> Unit) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onClick)
                .padding(horizontal = Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            LineIcon(icon, colors.textPrimary, size = 24.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                BasicText(title, style = type.heading.copy(color = colors.textPrimary))
                if (hint != null) BasicText(hint, style = type.caption.copy(color = colors.textSoft))
            }
            if (value != null) BasicText(value, style = type.label.copy(color = colors.textSoft))
            ForwardChevron(colors.textSoft)
        }
        if (!last) Box(Modifier.fillMaxWidth().padding(start = Spacing.lg + 24.dp + Spacing.md).height(1.dp).background(colors.borderSubtle))
    }
}

/**
 * The numbers. At the top the three that sum you up and, when games have levels, the level the numbers below are for (no "all":
 * the best time of an easy board does not belong next to a hard one's, so one level is always chosen). Then "Your games": one
 * card for each game with its own picture, its name and how often it was played; tapping a card opens its numbers. The games that
 * were played come first, the ones that were not follow in the usual order, marked "not played yet". Everything is derived from
 * the saved results.
 */
@Composable
fun StatsPage(
    profile: ProfileState,
    modifier: Modifier = Modifier,
    /** True once a game has levels: the per-game numbers are then for one level at a time. */
    showLevels: Boolean = false,
    onLevel: (Difficulty) -> Unit = {},
) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val daily = profile.daily
    // The endless numbers already include memory match, so only the daily puzzle is added.
    val played = profile.stats.played + profile.daily.played
    val won = profile.stats.won + profile.daily.won
    // Before the first game there is no rate to speak of: a dash, not "0%".
    val rate = if (played == 0) "–" else "${(won.toFloat() / played * 100).roundToInt()}%"

    val playedLabel = stringResource(Res.string.stat_played)
    val winLabel = stringResource(Res.string.stat_win_rate)
    val bestLabel = stringResource(Res.string.stat_best_time)
    val movesLabel = stringResource(Res.string.stat_fewest_moves)
    val flawlessLabel = stringResource(Res.string.stat_flawless)
    fun pct(rate: Float) = "${(rate * 100).roundToInt()}%"
    fun time(ms: Long?) = ms?.let(::formatDuration) ?: "-"
    val levelName = if (showLevels) difficultyName(profile.statsLevel) else null

    fun entry(kind: GameKind, title: String, tag: String, played: Int, vararg tiles: Pair<String, String>) =
        StatEntry(kind, title, tag, played, levelName) { TileGrid(tiles.toList()) }
    // A game of which every result is a win has no rate: how many, the fastest and the fewest moves.
    fun moves(kind: GameKind, title: String, tag: String, played: Int, bestTimeMs: Long?, fewestMoves: Int?) =
        entry(kind, title, tag, played, time(bestTimeMs) to bestLabel, (fewestMoves?.toString() ?: "-") to movesLabel)
    fun timed(kind: GameKind, title: String, tag: String, played: Int, bestTimeMs: Long?) =
        entry(kind, title, tag, played, time(bestTimeMs) to bestLabel)

    // The daily puzzle always comes first: its streak counts days, not answers, and it has a time.
    val dailyEntry = StatEntry(GameKind.Line, stringResource(Res.string.stats_daily), "statsDaily", daily.played, null) {
        StatTiles(
            played = daily.played,
            winRate = daily.winRate,
            streak = profile.dayStreak.current,
            best = profile.dayStreak.best,
            streakLabel = stringResource(Res.string.stat_day_streak),
        )
        daily.bestTimeMs?.let { best ->
            BasicText(
                text = stringResource(Res.string.stat_best_time) + ": " + formatDuration(best),
                style = type.body.copy(color = colors.textPrimary),
            )
        }
        if (profile.dayStreak.freezesAvailable > 0) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                com.mehmtcan.brainscroll.ui.streak.FreezeIcon(active = true, size = 18.dp)
                BasicText(
                    text = stringResource(Res.string.daily_freeze, profile.dayStreak.freezesAvailable),
                    style = type.caption.copy(color = colors.textSoft),
                )
            }
        }
    }
    val games = listOf(
        entry(GameKind.Word, stringResource(Res.string.stats_endless), "statsWord", profile.endless.played,
            pct(profile.endless.winRate) to winLabel),
        entry(GameKind.Memory, stringResource(Res.string.stats_memory), "statsMemory", profile.memory.played,
            pct(profile.memory.winRate) to winLabel,
            time(profile.memory.bestTimeMs) to bestLabel, (profile.memory.fewestMoves?.toString() ?: "-") to movesLabel),
        moves(GameKind.Tubes, stringResource(Res.string.stats_tubes), "statsTubes", profile.tubes.played, profile.tubes.bestTimeMs, profile.tubes.fewestMoves),
        moves(GameKind.Lights, stringResource(Res.string.stats_lights), "statsLights", profile.lights.played, profile.lights.bestTimeMs, profile.lights.fewestMoves),
        moves(GameKind.Slide, stringResource(Res.string.stats_slide), "statsSlide", profile.slide.played, profile.slide.bestTimeMs, profile.slide.fewestMoves),
        moves(GameKind.Target, stringResource(Res.string.stats_target), "statsTarget", profile.target.played, profile.target.bestTimeMs, profile.target.fewestMoves),
        moves(GameKind.Hanoi, stringResource(Res.string.stats_hanoi), "statsHanoi", profile.hanoi.played, profile.hanoi.bestTimeMs, profile.hanoi.fewestMoves),
        timed(GameKind.Jigsaw, stringResource(Res.string.stats_jigsaw), "statsJigsaw", profile.jigsaw.played, profile.jigsaw.bestTimeMs),
        timed(GameKind.Tents, stringResource(Res.string.stats_tents), "statsTents", profile.tents.played, profile.tents.bestTimeMs),
        entry(GameKind.Arrows, stringResource(Res.string.stats_arrows), "statsArrows", profile.arrows.played,
            time(profile.arrows.bestTimeMs) to bestLabel, profile.arrows.flawless.toString() to flawlessLabel),
        entry(GameKind.TopicGroups, stringResource(Res.string.stats_topicgroups), "statsTopicGroups", profile.topicGroups.played,
            time(profile.topicGroups.bestTimeMs) to bestLabel, profile.topicGroups.flawless.toString() to flawlessLabel),
        timed(GameKind.AxisSum, stringResource(Res.string.stats_axissum), "statsAxisSum", profile.axisSum.played, profile.axisSum.bestTimeMs),
        timed(GameKind.BallSlide, stringResource(Res.string.stats_ballslide), "statsBallSlide", profile.ballSlide.played, profile.ballSlide.bestTimeMs),
        timed(GameKind.ColorFlow, stringResource(Res.string.stats_colorflow), "statsColorFlow", profile.colorFlow.played, profile.colorFlow.bestTimeMs),
        entry(GameKind.FruitMath, stringResource(Res.string.stats_fruitmath), "statsFruitMath", profile.fruitMath.played,
            time(profile.fruitMath.bestTimeMs) to bestLabel, profile.fruitMath.flawless.toString() to flawlessLabel),
        entry(GameKind.CubeFold, stringResource(Res.string.stats_cubefold), "statsCubeFold", profile.cubeFold.played,
            (profile.cubeFold.bestRounds?.toString() ?: "-") to stringResource(Res.string.stat_best_rounds)),
        entry(GameKind.ColorSeq, stringResource(Res.string.stats_colorseq), "statsColorSeq", profile.colorSeq.played,
            (profile.colorSeq.bestRounds?.toString() ?: "-") to stringResource(Res.string.stat_best_rounds)),
        entry(GameKind.FlashGrid, stringResource(Res.string.stats_flashgrid), "statsFlashGrid", profile.flashGrid.played,
            (profile.flashGrid.bestRounds?.toString() ?: "-") to stringResource(Res.string.stat_best_rounds)),
        timed(GameKind.Rectangles, stringResource(Res.string.stats_rectangles), "statsRectangles", profile.rectangles.played, profile.rectangles.bestTimeMs),
        timed(GameKind.LoneNumber, stringResource(Res.string.stats_lonenumber), "statsLoneNumber", profile.loneNumber.played, profile.loneNumber.bestTimeMs),
        timed(GameKind.ZerosOnes, stringResource(Res.string.stats_zerosones), "statsZerosOnes", profile.zerosOnes.played, profile.zerosOnes.bestTimeMs),
        timed(GameKind.Lamps, stringResource(Res.string.stats_lamps), "statsLamps", profile.lamps.played, profile.lamps.bestTimeMs),
        timed(GameKind.GreaterLess, stringResource(Res.string.stats_greaterless), "statsGreaterLess", profile.greaterLess.played, profile.greaterLess.bestTimeMs),
        timed(GameKind.Fences, stringResource(Res.string.stats_fences), "statsFences", profile.fences.played, profile.fences.bestTimeMs),
        timed(GameKind.Mirror, stringResource(Res.string.stats_mirror), "statsMirror", profile.mirror.played, profile.mirror.bestTimeMs),
        timed(GameKind.LetterSwap, stringResource(Res.string.stats_letterswap), "statsLetterSwap", profile.letterSwap.played, profile.letterSwap.bestTimeMs),
        timed(GameKind.WordLadder, stringResource(Res.string.stats_wordladder), "statsWordLadder", profile.wordLadder.played, profile.wordLadder.bestTimeMs),
        timed(GameKind.CrossSum, stringResource(Res.string.stats_crosssum), "statsCrossSum", profile.crossSum.played, profile.crossSum.bestTimeMs),
        entry(GameKind.AngleSense, stringResource(Res.string.stats_anglesense), "statsAngleSense", profile.angleSense.played,
            (profile.angleSense.bestScore?.toString() ?: "-") to stringResource(Res.string.stat_best_score)),
        entry(GameKind.DotCount, stringResource(Res.string.stats_dotcount), "statsDotCount", profile.dotCount.played,
            (profile.dotCount.bestScore?.toString() ?: "-") to stringResource(Res.string.stat_best_score)),
        timed(GameKind.WordHunt, stringResource(Res.string.stats_wordhunt), "statsWordHunt", profile.wordHunt.played, profile.wordHunt.bestTimeMs),
        entry(GameKind.ExitPath, stringResource(Res.string.stats_exitpath), "statsExitPath", profile.exitPath.played,
            (profile.exitPath.bestScore?.toString() ?: "-") to stringResource(Res.string.stat_best_score)),
        entry(GameKind.FindCountry, stringResource(Res.string.stats_findcountry), "statsFindCountry", profile.findCountry.played,
            (profile.findCountry.bestScore?.toString() ?: "-") to stringResource(Res.string.stat_best_score)),
        entry(GameKind.WhichCountry, stringResource(Res.string.stats_whichcountry), "statsWhichCountry", profile.whichCountry.played,
            (profile.whichCountry.bestScore?.toString() ?: "-") to stringResource(Res.string.stat_best_score)),
        entry(GameKind.FindCapital, stringResource(Res.string.stats_findcapital), "statsFindCapital", profile.findCapital.played,
            (profile.findCapital.bestScore?.toString() ?: "-") to stringResource(Res.string.stat_best_score)),
        entry(GameKind.FillRatio, stringResource(Res.string.stats_fillratio), "statsFillRatio", profile.fillRatio.played,
            (profile.fillRatio.bestScore?.toString() ?: "-") to stringResource(Res.string.stat_best_score)),
        entry(GameKind.OddOne, stringResource(Res.string.stats_oddone), "statsOddOne", profile.oddOne.played,
            (profile.oddOne.bestRounds?.toString() ?: "-") to stringResource(Res.string.stat_best_rounds)),
        moves(GameKind.CodeBreaker, stringResource(Res.string.stats_codebreaker), "statsCodeBreaker", profile.codeBreaker.played, profile.codeBreaker.bestTimeMs, profile.codeBreaker.fewestMoves),
        timed(GameKind.Untangle, stringResource(Res.string.stats_untangle), "statsUntangle", profile.untangle.played, profile.untangle.bestTimeMs),
        timed(GameKind.Lasers, stringResource(Res.string.stats_lasers), "statsLasers", profile.lasers.played, profile.lasers.bestTimeMs),
        timed(GameKind.Matchsticks, stringResource(Res.string.stats_matchsticks), "statsMatchsticks", profile.matchsticks.played, profile.matchsticks.bestTimeMs),
        timed(GameKind.Nonogram, stringResource(Res.string.stats_nonogram), "statsNonogram", profile.nonogram.played, profile.nonogram.bestTimeMs),
        moves(GameKind.BlockOut, stringResource(Res.string.stats_blockout), "statsBlockOut", profile.blockOut.played, profile.blockOut.bestTimeMs, profile.blockOut.fewestMoves),
        moves(GameKind.Queens, stringResource(Res.string.stats_queens), "statsQueens", profile.queens.played, profile.queens.bestTimeMs, profile.queens.fewestMoves),
        moves(GameKind.Pipes, stringResource(Res.string.stats_pipes), "statsPipes", profile.pipes.played, profile.pipes.bestTimeMs, profile.pipes.fewestMoves),
        // Minesweeper: played, win rate and the fastest win.
        entry(GameKind.Mines, stringResource(Res.string.stats_mines), "statsMines", profile.mines.played,
            pct(profile.mines.winRate) to winLabel, time(profile.mines.bestTimeMs) to bestLabel),
        // A sudoku cannot be lost any more, so it has no win rate: played and the fastest win.
        timed(GameKind.Sudoku, stringResource(Res.string.stats_sudoku), "statsSudoku", profile.sudoku.played, profile.sudoku.bestTimeMs),
    )
    // The ones that were played first (the most played at the top); the rest keep their usual order (the sort is stable).
    val ordered = listOf(dailyEntry) + games.sortedByDescending { it.played }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        item {
            BasicText(
                text = stringResource(Res.string.stats_all_games),
                style = type.caption.copy(color = colors.textSoft, letterSpacing = 1.5.sp, fontWeight = FontWeight.Medium),
                modifier = Modifier.padding(horizontal = Spacing.xs),
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().background(colors.bgSurface, Radius.card).padding(vertical = Spacing.lg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SummaryNumber(played.toString(), playedLabel, Modifier.weight(1f))
                SummaryDivider()
                SummaryNumber(rate, winLabel, Modifier.weight(1f))
                SummaryDivider()
                SummaryNumber(won.toString(), stringResource(Res.string.stat_won), Modifier.weight(1f))
            }
        }

        // The numbers of each game below are for one level: the best time of an easy board does not belong next to a hard one's.
        if (showLevels) {
            item {
                PillSegmented(
                    options = Difficulty.entries.map { difficultyName(it) },
                    selectedIndex = Difficulty.entries.indexOf(profile.statsLevel),
                    onSelect = { onLevel(Difficulty.entries[it]) },
                    modifier = Modifier.testTag("statsLevel"),
                )
            }
        }

        item {
            BasicText(
                text = stringResource(Res.string.stats_your_games),
                style = type.title.copy(color = colors.textPrimary),
                modifier = Modifier.padding(top = Spacing.sm).semantics { heading() },
            )
        }
        items(ordered, key = { it.tag }) { entry -> StatGroup(entry) }
        item { Spacer(Modifier.height(Spacing.xl)) }
    }
}

/** One game of the statistics page: its picture and name, how often it was played, a note, and the numbers [content] shows when opened. */
private class StatEntry(
    val kind: GameKind,
    val title: String,
    val tag: String,
    val played: Int,
    /** The level the numbers are for, when games have levels (shown under the name). */
    val note: String?,
    val content: @Composable ColumnScope.() -> Unit,
)

/**
 * One game on the statistics page, a card of its own: the picture of the game, its name, "12 played" (or "not played yet") and
 * the level, always in view; tapping the card slides open the numbers under a hairline and turns the arrow.
 */
@Composable
private fun StatGroup(entry: StatEntry) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    var open by remember { mutableStateOf(false) }
    val arrow by animateFloatAsState(if (open) -90f else 90f, tween(Motion.BASE, easing = Motion.Standard))
    Column(Modifier.fillMaxWidth().background(colors.bgSurface, Radius.card).testTag(entry.tag)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button) { open = !open }
                .padding(horizontal = Spacing.md, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            GameThumbnailImage(
                entry.kind,
                Language.entries.first(),
                // The pictures are 5:4 (65 x 52): shown at that shape, smaller, and not squeezed into a square. A fixed size: an aspect ratio under the
                // card's intrinsic height made the cards of the favorites several screens tall.
                Modifier.size(width = 65.dp, height = 52.dp).clip(Radius.control).border(1.dp, colors.borderSubtle, Radius.control),
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                BasicText(entry.title, style = type.heading.copy(color = colors.textPrimary))
                BasicText(
                    text = if (entry.played > 0) stringResource(Res.string.stats_played_count, entry.played) else stringResource(Res.string.stats_not_played),
                    style = type.caption.copy(color = colors.textSoft),
                )
                entry.note?.let { BasicText(it, style = type.caption.copy(color = colors.textSoft)) }
            }
            ForwardChevron(colors.textSoft, Modifier.rotate(arrow))
        }
        AnimatedVisibility(
            visible = open,
            enter = expandVertically(tween(Motion.BASE, easing = Motion.Standard)) + fadeIn(tween(Motion.BASE)),
            exit = shrinkVertically(tween(Motion.BASE, easing = Motion.Standard)) + fadeOut(tween(Motion.FAST)),
        ) {
            Column(Modifier.padding(start = Spacing.lg, end = Spacing.lg, bottom = Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(colors.borderSubtle))
                entry.content(this)
            }
        }
    }
}

/** How the list of favorites is ordered. The list the player sees starts with the ones added last. */
private enum class FavoriteSort { Recent, Oldest, Fastest }

/**
 * The finished puzzles the player marked with the heart, one card each: the picture of the game, its name with the level and
 * "daily" beside it, the result and the date, the heart (tap, and after a question the puzzle leaves the list) and "Play
 * again", which starts a new feed with that very puzzle as its first page. A row of pills filters by game (the chosen one is
 * filled green); under it the way the list is ordered, and a button that opens the ordering and the filter for records.
 */
@Composable
fun FavoritesPage(
    profile: ProfileState,
    onReplay: (FinishedRound) -> Unit = {},
    modifier: Modifier = Modifier,
    /** The heart of a card was confirmed: the puzzle is not a favorite any more. */
    onRemove: (FinishedRound) -> Unit = {},
) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    var filter by remember { mutableStateOf<GameKind?>(null) }
    var sort by remember { mutableStateOf(FavoriteSort.Recent) }
    var recordsOnly by remember { mutableStateOf(false) }
    var sheet by remember { mutableStateOf(false) }
    var removing by remember { mutableStateOf<FinishedRound?>(null) }
    val present = GameKind.entries.filter { game -> profile.favorites.any { it.game == game } }
    // A filter whose games were all un-hearted is gone: show everything again.
    val active = filter?.takeIf { it in present }
    val ofGame = if (active == null) profile.favorites else profile.favorites.filter { it.game == active }
    val filtered = if (recordsOnly) ofGame.filter { holdsRecord(profile, it) } else ofGame
    val shown = when (sort) {
        FavoriteSort.Recent -> filtered
        FavoriteSort.Oldest -> filtered.reversed()
        FavoriteSort.Fastest -> filtered.sortedBy { it.durationMs ?: Long.MAX_VALUE }
    }
    val sortName = stringResource(sort.label())

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = Spacing.lg),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(top = Spacing.sm),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        if (profile.favorites.isEmpty()) {
            item {
                BasicText(
                    stringResource(Res.string.favorites_empty),
                    style = type.body.copy(color = colors.textSoft),
                )
            }
        } else {
            if (present.size > 1) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        FilterChip(stringResource(Res.string.favorites_all), active == null, { filter = null }, solid = true)
                        present.forEach { game -> FilterChip(game.displayName(), active == game, { filter = game }, solid = true) }
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    BasicText(
                        text = if (recordsOnly) sortName + " · " + stringResource(Res.string.favorites_only_records) else sortName,
                        style = type.body.copy(color = colors.textSoft),
                        modifier = Modifier.weight(1f).testTag("favoritesSortLabel"),
                    )
                    Box(
                        modifier = Modifier
                            .testTag("favoritesSortButton")
                            .size(48.dp)
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button) { sheet = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        val description = stringResource(Res.string.favorites_sort_title)
                        LineIcon(LineIcon.Sort, colors.textPrimary, Modifier.semantics { contentDescription = description }, size = 24.dp)
                    }
                }
            }
            items(shown, key = { it.id }) { round ->
                FavoriteCard(round, record = holdsRecord(profile, round), onReplay = { onReplay(round) }, onRemove = { removing = round })
            }
            if (shown.isEmpty()) {
                item { BasicText(stringResource(Res.string.favorites_none_match), style = type.body.copy(color = colors.textSoft)) }
            }
        }
        item { Spacer(Modifier.height(Spacing.xl)) }
    }

    removing?.let { round ->
        ConfirmDialog(
            title = stringResource(Res.string.favorites_remove_title),
            message = stringResource(Res.string.favorites_remove_text),
            confirmText = stringResource(Res.string.favorites_remove_confirm),
            cancelText = stringResource(Res.string.confirm_cancel),
            onConfirm = { removing = null; onRemove(round) },
            onCancel = { removing = null },
        )
    }
    if (sheet) {
        ModalSheet(onDismiss = { sheet = false }, tag = "favoritesSortSheet") { close ->
            BasicText(stringResource(Res.string.favorites_sort_title), style = type.title.copy(color = colors.textPrimary))
            FavoriteSort.entries.forEach { option ->
                val chosen = option == sort
                Row(
                    modifier = Modifier
                        .testTag("favoritesSort_" + option.name)
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .semantics { selected = chosen }
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.RadioButton) { sort = option },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicText(stringResource(option.label()), style = type.body.copy(color = if (chosen) colors.correctFill else colors.textPrimary), modifier = Modifier.weight(1f))
                    if (chosen) BasicText("✓", style = type.label.copy(color = colors.correctFill))
                }
            }
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                val title = stringResource(Res.string.favorites_only_records)
                BasicText(title, style = type.body.copy(color = colors.textPrimary), modifier = Modifier.weight(1f))
                AppSwitch(recordsOnly, { recordsOnly = it }, title, Modifier.testTag("favoritesRecordsOnly"))
            }
            AppButton(stringResource(Res.string.howto_done), close, primary = true)
        }
    }
}

private fun FavoriteSort.label(): StringResource = when (this) {
    FavoriteSort.Recent -> Res.string.favorites_sort_recent
    FavoriteSort.Oldest -> Res.string.favorites_sort_oldest
    FavoriteSort.Fastest -> Res.string.favorites_sort_fastest
}

/** True when this won, unassisted puzzle is the fastest of its game (the daily word puzzle has its own best time). */
private fun holdsRecord(profile: ProfileState, round: FinishedRound): Boolean {
    val time = round.durationMs ?: return false
    if (round.outcome != Outcome.WON || round.assisted) return false
    // The best times on the profile are for one level: a puzzle of another level is not compared with them.
    if (!(round.mode == Mode.DAILY && round.game == GameKind.Word) && round.difficulty != profile.statsLevel) return false
    val best = if (round.mode == Mode.DAILY && round.game == GameKind.Word) profile.daily.bestTimeMs else when (round.game) {
        GameKind.Word -> null
        GameKind.Memory -> profile.memory.bestTimeMs
        GameKind.Tubes -> profile.tubes.bestTimeMs
        GameKind.Mines -> profile.mines.bestTimeMs
        GameKind.Sudoku -> profile.sudoku.bestTimeMs
        GameKind.Lights -> profile.lights.bestTimeMs
        GameKind.Slide -> profile.slide.bestTimeMs
        GameKind.Target -> profile.target.bestTimeMs
        GameKind.Pipes -> profile.pipes.bestTimeMs
        GameKind.Hanoi -> profile.hanoi.bestTimeMs
        GameKind.Queens -> profile.queens.bestTimeMs
        GameKind.Tents -> profile.tents.bestTimeMs
        GameKind.Jigsaw -> profile.jigsaw.bestTimeMs
        GameKind.BlockOut -> profile.blockOut.bestTimeMs
        GameKind.Arrows -> profile.arrows.bestTimeMs
        GameKind.Nonogram -> profile.nonogram.bestTimeMs
        GameKind.AxisSum -> profile.axisSum.bestTimeMs
        GameKind.BallSlide -> profile.ballSlide.bestTimeMs
        GameKind.ColorFlow -> profile.colorFlow.bestTimeMs
        GameKind.TopicGroups -> profile.topicGroups.bestTimeMs
        GameKind.Matchsticks -> profile.matchsticks.bestTimeMs
        GameKind.Lasers -> profile.lasers.bestTimeMs
        GameKind.Untangle -> profile.untangle.bestTimeMs
        GameKind.FruitMath -> profile.fruitMath.bestTimeMs
        GameKind.CodeBreaker -> profile.codeBreaker.bestTimeMs
        GameKind.Rectangles -> profile.rectangles.bestTimeMs
        GameKind.FlashGrid -> null
        GameKind.ColorSeq -> null
        GameKind.CubeFold -> null
        GameKind.LoneNumber -> profile.loneNumber.bestTimeMs
        GameKind.ZerosOnes -> profile.zerosOnes.bestTimeMs
        GameKind.Lamps -> profile.lamps.bestTimeMs
        GameKind.GreaterLess -> profile.greaterLess.bestTimeMs
        GameKind.Fences -> profile.fences.bestTimeMs
        GameKind.Mirror -> profile.mirror.bestTimeMs
        GameKind.LetterSwap -> profile.letterSwap.bestTimeMs
        GameKind.WordLadder -> profile.wordLadder.bestTimeMs
        GameKind.OddOne -> null
        GameKind.AngleSense -> null
        GameKind.DotCount -> null
        GameKind.FillRatio -> null
        GameKind.ExitPath -> null
        GameKind.FindCountry -> null
        GameKind.WhichCountry -> null
        GameKind.FindCapital -> null
        GameKind.WordHunt -> profile.wordHunt.bestTimeMs
        GameKind.CrossSum -> profile.crossSum.bestTimeMs
        GameKind.Line -> profile.line.bestTimeMs
    }
    return best != null && time <= best
}


/**
 * The settings, in groups with a small label over each: "Preferences" (the app language and the sound), "Appearance" when there
 * is something to choose, "Account" (who you are, and signing in or out) and "Privacy" (sharing usage data).
 */
@Composable
fun SettingsPage(account: AccountUi, privacy: PrivacyUi, language: LanguageUi, sound: PrivacyUi, modifier: Modifier = Modifier, look: LookUi? = null) {
    val colors = BrainScrollTheme.colors
    // Tapping a locked accent color shows it on the whole page for a moment.
    var preview by remember { mutableStateOf<Accent?>(null) }
    CompositionLocalProvider(LocalBrainScrollColors provides (preview?.let { colors.withAccent(it) } ?: colors)) {
        LazyColumn(
            modifier = modifier.fillMaxSize().padding(horizontal = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            item {
                ProfileGroup(stringResource(Res.string.settings_preferences)) {
                    LanguageRow(language)
                    Box(Modifier.fillMaxWidth().padding(start = Spacing.lg + 24.dp + Spacing.md).height(1.dp).background(colors.borderSubtle))
                    SoundRow(sound)
                    com.mehmtcan.brainscroll.ui.reminder.LocalReminders.current?.let { reminders ->
                        Box(Modifier.fillMaxWidth().padding(start = Spacing.lg + 24.dp + Spacing.md).height(1.dp).background(colors.borderSubtle))
                        com.mehmtcan.brainscroll.ui.reminder.ReminderRow(reminders)
                    }
                }
            }
            if (look != null) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        GroupLabel(stringResource(Res.string.settings_look))
                        LookSection(look, onPreview = { preview = it })
                    }
                }
            }
            item { ProfileGroup(stringResource(Res.string.settings_account)) { AccountSection(account) } }
            item { ProfileGroup(stringResource(Res.string.settings_privacy)) { PrivacyRow(privacy) } }
            // Only where the app was started with the test tools (never in the stores).
            item {
                val tools = com.mehmtcan.brainscroll.ui.appicon.LocalIconTestTools.current
                val controller = com.mehmtcan.brainscroll.ui.appicon.LocalAppIcon.current
                if (tools != null && controller != null) com.mehmtcan.brainscroll.ui.appicon.IconTestPanel(controller, tools)
            }
            item {
                if (com.mehmtcan.brainscroll.ui.appicon.LocalIconTestTools.current != null) com.mehmtcan.brainscroll.ui.feed.FeedTestPanel()
            }
            item { Spacer(Modifier.height(Spacing.xl)) }
        }
    }
}

@Composable
private fun StatTiles(played: Int, winRate: Float, streak: Int, best: Int, streakLabel: String) {
    TileGrid(
        listOf(
            "${(winRate * 100).roundToInt()}%" to stringResource(Res.string.stat_win_rate),
            streak.toString() to streakLabel,
            best.toString() to stringResource(Res.string.stat_best_streak),
        ),
    )
}

/** Value and label pairs in a row with thin bars between them: four in a row, two by two when the player chose big text. */
@Composable
private fun TileGrid(tiles: List<Pair<String, String>>) {
    // Four numbers side by side do not fit when the player chose big text: then two rows of two.
    val perRow = if (LocalDensity.current.fontScale > LARGE_TEXT_SCALE) 2 else 4
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        tiles.chunked(perRow).forEach { row ->
            // IntrinsicSize.Max makes the cells as tall as the tallest one, so the bars between them are as tall as the row.
            Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max), verticalAlignment = Alignment.CenterVertically) {
                row.forEachIndexed { index, (value, label) ->
                    if (index > 0) Box(Modifier.width(1.dp).fillMaxHeight().padding(vertical = Spacing.sm).background(BrainScrollTheme.colors.borderSubtle))
                    StatTile(value, label, Modifier.weight(1f))
                }
            }
        }
    }
}

/** Above this system font scale the layouts switch to roomier arrangements. */
private const val LARGE_TEXT_SCALE = 1.3f

@Composable
private fun StatTile(value: String, label: String, modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    Column(
        modifier = modifier.fillMaxHeight().padding(vertical = Spacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // "100%" does not fit the tile at the big size and would break into two lines: longer values use a smaller size.
        val valueStyle = if (value.length <= 3) type.display else type.title
        BasicText(value, style = valueStyle.copy(color = colors.textPrimary), maxLines = 1, softWrap = false)
        // The label wraps (up to two lines) so big text is never cut off.
        BasicText(label, style = type.caption.copy(color = colors.textSoft, textAlign = TextAlign.Center), maxLines = 2, modifier = Modifier.padding(horizontal = Spacing.xs))
    }
}

/**
 * One favorite as a card, in two bands. The top: the picture of its game, the name (the word, for a word puzzle) with the level and
 * "daily" as small pills, the result, and the heart at the right. The bottom, across the whole card: the date on the left and
 * "Play again" on the right, so the button does not take a tall column of its own and the text has the width beside the picture.
 */
@Composable
private fun FavoriteCard(round: FinishedRound, record: Boolean, onReplay: () -> Unit, onRemove: () -> Unit) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.bgSurface, Radius.card)
            .padding(start = Spacing.md, end = Spacing.md, top = Spacing.md, bottom = Spacing.xs),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            GameThumbnailImage(round.game, round.language, Modifier.size(width = 80.dp, height = 64.dp).clip(Radius.control).border(1.dp, colors.borderSubtle, Radius.control))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                // A flow: the pills sit beside the name when there is room, and drop under it when the name is long (German, Spanish),
                // so the name never gets squeezed into a column of broken words.
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicText(text = favoriteTag(round), style = type.heading.copy(color = colors.textPrimary))
                    if (round.difficulty != Difficulty.Medium) Pill(difficultyName(round.difficulty))
                    if (round.mode == Mode.DAILY) Pill(stringResource(Res.string.favorites_pill_daily))
                }
                if (round.game == GameKind.Word) {
                    BasicText(GameKind.Word.displayName(), style = type.caption.copy(color = colors.textSoft))
                }
                BasicText(favoriteResult(round), style = type.body.copy(color = colors.textSoft))
            }
            HeartButton(filled = true, onClick = onRemove, tint = colors.accent, modifier = Modifier.offset(x = 12.dp, y = (-12).dp))
        }
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                BasicText(favoriteDate(round.dayIndex), style = type.caption.copy(color = colors.textSoft))
                if (record) {
                    BasicText(stringResource(Res.string.favorites_record), style = type.label.copy(color = colors.pendingFill), modifier = Modifier.testTag("favoriteRecord"))
                }
            }
            AppTextButton(stringResource(Res.string.favorites_replay), onReplay, Modifier.testTag("favoriteReplay"))
        }
    }
}

/** A small rounded tag beside a name: the level, or "daily". */
@Composable
private fun Pill(text: String) {
    val colors = BrainScrollTheme.colors
    BasicText(
        text = text,
        style = BrainScrollTheme.typography.caption.copy(color = colors.textSoft),
        maxLines = 1,
        modifier = Modifier
            .background(colors.bgRaised, Radius.pill)
            .border(1.dp, colors.borderSubtle, Radius.pill)
            .padding(horizontal = Spacing.sm, vertical = 2.dp),
    )
}

/** The result line of a favorite: "5 guesses", "9 moves · 00:12", or that it was not solved. */
@Composable
private fun favoriteResult(round: FinishedRound): String {
    val time = formatDuration(round.durationMs ?: 0L)
    return when {
        round.outcome != Outcome.WON -> stringResource(Res.string.favorite_lost)
        round.game == GameKind.Memory -> stringResource(Res.string.favorite_memory_result, round.moveCount, time)
        round.game == GameKind.Tubes -> stringResource(Res.string.favorite_tubes_result, round.moveCount, time)
        round.game == GameKind.Mines -> stringResource(Res.string.favorite_mines_result, time)
        round.game == GameKind.Sudoku -> stringResource(Res.string.favorite_sudoku_result, time)
        round.game == GameKind.Lights -> stringResource(Res.string.favorite_lights_result, round.moveCount, time)
        round.game == GameKind.Slide -> stringResource(Res.string.favorite_slide_result, round.moveCount, time)
        round.game == GameKind.Target -> stringResource(Res.string.favorite_target_result, round.moveCount, time)
        round.game == GameKind.Pipes -> stringResource(Res.string.favorite_pipes_result, round.moveCount, time)
        round.game == GameKind.Hanoi -> stringResource(Res.string.favorite_hanoi_result, round.moveCount, time)
        round.game == GameKind.Queens -> stringResource(Res.string.favorite_queens_result, round.moveCount, time)
        round.game == GameKind.Tents -> stringResource(Res.string.favorite_tents_result, time)
        round.game == GameKind.Jigsaw -> stringResource(Res.string.favorite_jigsaw_result, time)
        round.game == GameKind.BlockOut -> stringResource(Res.string.favorite_blockout_result, round.moveCount, time)
        round.game == GameKind.Nonogram -> stringResource(Res.string.favorite_nonogram_result, time)
        round.game == GameKind.ColorFlow -> stringResource(Res.string.favorite_colorflow_result, round.moveCount, time)
        round.game == GameKind.FruitMath -> stringResource(Res.string.favorite_fruitmath_result, time)
        round.game == GameKind.FlashGrid -> stringResource(Res.string.favorite_flashgrid_result, round.moveCount)
        round.game == GameKind.ColorSeq -> stringResource(Res.string.favorite_colorseq_result, round.moveCount)
        round.game == GameKind.CubeFold -> stringResource(Res.string.favorite_cubefold_result, round.moveCount)
        round.game == GameKind.Rectangles -> stringResource(Res.string.favorite_rectangles_result, time)
        round.game == GameKind.LoneNumber -> stringResource(Res.string.favorite_lonenumber_result, time)
        round.game == GameKind.ZerosOnes -> stringResource(Res.string.favorite_zerosones_result, time)
        round.game == GameKind.Lamps -> stringResource(Res.string.favorite_lamps_result, time)
        round.game == GameKind.GreaterLess -> stringResource(Res.string.favorite_greaterless_result, time)
        round.game == GameKind.Fences -> stringResource(Res.string.favorite_fences_result, time)
        round.game == GameKind.Mirror -> stringResource(Res.string.favorite_mirror_result, time)
        round.game == GameKind.LetterSwap -> stringResource(Res.string.favorite_letterswap_result, round.moveCount, time)
        round.game == GameKind.WordLadder -> stringResource(Res.string.favorite_wordladder_result, round.moveCount, time)
        round.game == GameKind.OddOne -> stringResource(Res.string.favorite_oddone_result, round.moveCount)
        round.game == GameKind.AngleSense -> stringResource(Res.string.favorite_anglesense_result, round.moveCount)
        round.game == GameKind.DotCount -> stringResource(Res.string.favorite_dotcount_result, round.moveCount)
        round.game == GameKind.FillRatio -> stringResource(Res.string.favorite_fillratio_result, round.moveCount)
        round.game == GameKind.ExitPath -> stringResource(Res.string.favorite_exitpath_result, round.moveCount)
        round.game == GameKind.FindCountry -> stringResource(Res.string.favorite_findcountry_result, round.moveCount)
        round.game == GameKind.WhichCountry -> stringResource(Res.string.favorite_whichcountry_result, round.moveCount)
        round.game == GameKind.FindCapital -> stringResource(Res.string.favorite_findcapital_result, round.moveCount)
        round.game == GameKind.WordHunt -> stringResource(Res.string.favorite_wordhunt_result, time)
        round.game == GameKind.CrossSum -> stringResource(Res.string.favorite_crosssum_result, time)
        round.game == GameKind.CodeBreaker -> stringResource(Res.string.favorite_codebreaker_result, round.moveCount, time)
        round.game == GameKind.Untangle -> stringResource(Res.string.favorite_untangle_result, time)
        round.game == GameKind.Lasers -> stringResource(Res.string.favorite_lasers_result, time)
        round.game == GameKind.Matchsticks -> stringResource(Res.string.favorite_matchsticks_result, time)
        round.game == GameKind.BallSlide -> stringResource(Res.string.favorite_ballslide_result, round.moveCount, time)
        round.game == GameKind.AxisSum -> stringResource(Res.string.favorite_axissum_result, round.moveCount, time)
        round.game == GameKind.TopicGroups -> stringResource(Res.string.favorite_topicgroups_result, round.moveCount, time)
        round.game == GameKind.Arrows -> stringResource(Res.string.favorite_arrows_result, round.moveCount, time)
        round.game == GameKind.Line && round.mode == Mode.DAILY -> stringResource(Res.string.favorite_line_stars, round.lineStars, time)
        round.game == GameKind.Line -> stringResource(Res.string.favorite_line_result, round.moveCount, time)
        // A daily word puzzle is timed by the server: its time is said too.
        else -> stringResource(Res.string.favorite_won, round.guesses.size) + (round.durationMs?.takeIf { round.mode == Mode.DAILY }?.let { " · " + formatDuration(it) } ?: "")
    }
}

private val MonthNames = listOf(
    Res.string.month_short_1, Res.string.month_short_2, Res.string.month_short_3, Res.string.month_short_4,
    Res.string.month_short_5, Res.string.month_short_6, Res.string.month_short_7, Res.string.month_short_8,
    Res.string.month_short_9, Res.string.month_short_10, Res.string.month_short_11, Res.string.month_short_12,
)

/** The day as "20 Oct 2026" (or "20 Eki 2026"): the day, the short month in the app language, the year. */
@Composable
private fun favoriteDate(dayIndex: Long): String {
    val (year, month, day) = IstanbulDay.date(dayIndex)
    return "$day ${stringResource(MonthNames[month - 1])} $year"
}

/** The line a favorite starts with: the word of a word puzzle, the name of the game for the others. */
@Composable
private fun favoriteTag(round: FinishedRound): String = when (round.game) {
    GameKind.Word -> round.answer
    GameKind.Memory -> stringResource(Res.string.favorite_memory_tag)
    GameKind.Tubes -> stringResource(Res.string.favorite_tubes_tag)
    GameKind.Mines -> stringResource(Res.string.favorite_mines_tag)
    GameKind.Sudoku -> stringResource(Res.string.favorite_sudoku_tag)
    GameKind.Lights -> stringResource(Res.string.favorite_lights_tag)
    GameKind.Slide -> stringResource(Res.string.favorite_slide_tag)
    GameKind.Target -> stringResource(Res.string.favorite_target_tag)
    GameKind.Pipes -> stringResource(Res.string.favorite_pipes_tag)
    GameKind.Hanoi -> stringResource(Res.string.favorite_hanoi_tag)
    GameKind.Queens -> stringResource(Res.string.favorite_queens_tag)
    GameKind.Tents -> stringResource(Res.string.favorite_tents_tag)
    GameKind.Jigsaw -> stringResource(Res.string.favorite_jigsaw_tag)
    GameKind.BlockOut -> stringResource(Res.string.favorite_blockout_tag)
    GameKind.Arrows -> stringResource(Res.string.favorite_arrows_tag)
    GameKind.Nonogram -> stringResource(Res.string.favorite_nonogram_tag)
    GameKind.AxisSum -> stringResource(Res.string.favorite_axissum_tag)
    GameKind.BallSlide -> stringResource(Res.string.favorite_ballslide_tag)
    GameKind.ColorFlow -> stringResource(Res.string.favorite_colorflow_tag)
    GameKind.TopicGroups -> stringResource(Res.string.favorite_topicgroups_tag)
    GameKind.Matchsticks -> stringResource(Res.string.favorite_matchsticks_tag)
    GameKind.Lasers -> stringResource(Res.string.favorite_lasers_tag)
    GameKind.Untangle -> stringResource(Res.string.favorite_untangle_tag)
    GameKind.FruitMath -> stringResource(Res.string.favorite_fruitmath_tag)
    GameKind.CodeBreaker -> stringResource(Res.string.favorite_codebreaker_tag)
    GameKind.Rectangles -> stringResource(Res.string.favorite_rectangles_tag)
    GameKind.FlashGrid -> stringResource(Res.string.favorite_flashgrid_tag)
    GameKind.ColorSeq -> stringResource(Res.string.favorite_colorseq_tag)
    GameKind.CubeFold -> stringResource(Res.string.favorite_cubefold_tag)
    GameKind.LoneNumber -> stringResource(Res.string.favorite_lonenumber_tag)
    GameKind.ZerosOnes -> stringResource(Res.string.favorite_zerosones_tag)
    GameKind.Lamps -> stringResource(Res.string.favorite_lamps_tag)
    GameKind.GreaterLess -> stringResource(Res.string.favorite_greaterless_tag)
    GameKind.Fences -> stringResource(Res.string.favorite_fences_tag)
    GameKind.Mirror -> stringResource(Res.string.favorite_mirror_tag)
    GameKind.LetterSwap -> stringResource(Res.string.favorite_letterswap_tag)
    GameKind.WordLadder -> stringResource(Res.string.favorite_wordladder_tag)
    GameKind.OddOne -> stringResource(Res.string.favorite_oddone_tag)
    GameKind.AngleSense -> stringResource(Res.string.favorite_anglesense_tag)
    GameKind.DotCount -> stringResource(Res.string.favorite_dotcount_tag)
    GameKind.FillRatio -> stringResource(Res.string.favorite_fillratio_tag)
    GameKind.ExitPath -> stringResource(Res.string.favorite_exitpath_tag)
    GameKind.FindCountry -> stringResource(Res.string.favorite_findcountry_tag)
    GameKind.WhichCountry -> stringResource(Res.string.favorite_whichcountry_tag)
    GameKind.FindCapital -> stringResource(Res.string.favorite_findcapital_tag)
    GameKind.WordHunt -> stringResource(Res.string.favorite_wordhunt_tag)
    GameKind.CrossSum -> stringResource(Res.string.favorite_crosssum_tag)
    GameKind.Line -> stringResource(Res.string.favorite_line_tag)
}
