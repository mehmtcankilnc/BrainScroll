package com.mehmtcan.brainscroll.ui.profile

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brainscroll.shared.generated.resources.*
import com.mehmtcan.brainscroll.progress.Badge
import com.mehmtcan.brainscroll.progress.BadgeProgress
import com.mehmtcan.brainscroll.progress.Level
import com.mehmtcan.brainscroll.progress.Tier
import com.mehmtcan.brainscroll.progress.Rank
import com.mehmtcan.brainscroll.ui.feed.ProgressState
import com.mehmtcan.brainscroll.ui.home.BrainMascot
import com.mehmtcan.brainscroll.ui.home.MascotAccessory
import com.mehmtcan.brainscroll.ui.home.MascotFace
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import com.mehmtcan.brainscroll.ui.theme.Radius
import com.mehmtcan.brainscroll.ui.theme.Spacing
import com.mehmtcan.brainscroll.ui.theme.textSoft
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.ceil

/** How a badge looks: what the mascot wears (or the face it makes when there is no accessory). The ring takes the color of the tier. */
internal class BadgeLook(val accessory: MascotAccessory?, val face: MascotFace)

internal fun Badge.look(): BadgeLook = when (this) {
    Badge.Streak -> BadgeLook(MascotAccessory.Bandana, MascotFace.Joy)
    Badge.DailyCount -> BadgeLook(null, MascotFace.Surprised)
    Badge.FullWeek -> BadgeLook(MascotAccessory.Headphones, MascotFace.Happy)
    Badge.FullMonth -> BadgeLook(MascotAccessory.Santa, MascotFace.Joy)
    Badge.Wins -> BadgeLook(MascotAccessory.TopHat, MascotFace.Happy)
    Badge.HardMaster -> BadgeLook(MascotAccessory.Shades, MascotFace.Happy)
    Badge.SudokuMaster -> BadgeLook(MascotAccessory.Glasses, MascotFace.Idea)
    Badge.WordMaster -> BadgeLook(MascotAccessory.Pencil, MascotFace.Idea)
    Badge.Traveler -> BadgeLook(MascotAccessory.Cap, MascotFace.Happy)
    Badge.FlowMaster -> BadgeLook(MascotAccessory.Bolt, MascotFace.Joy)
    Badge.Explorer -> BadgeLook(MascotAccessory.Chef, MascotFace.Joy)
    Badge.NightOwl -> BadgeLook(null, MascotFace.Sleepy)
    Badge.EarlyBird -> BadgeLook(MascotAccessory.Sun, MascotFace.Happy)
    Badge.WeekendWarrior -> BadgeLook(MascotAccessory.PartyHat, MascotFace.Joy)
    Badge.Leader -> BadgeLook(MascotAccessory.Crown, MascotFace.Joy)
}

/** The color of the ring of a step: bronze, silver, gold. */
internal fun Tier.ringColor(): Color = when (this) {
    Tier.Bronze -> Color(0xFFCD7F32)
    Tier.Silver -> Color(0xFFC0C7D1)
    Tier.Gold -> Color(0xFFFFC83D)
}

private fun Badge.nameRes(): StringResource = when (this) {
    Badge.Streak -> Res.string.badge_streak_name
    Badge.DailyCount -> Res.string.badge_dailycount_name
    Badge.FullWeek -> Res.string.badge_fullweek_name
    Badge.FullMonth -> Res.string.badge_fullmonth_name
    Badge.Wins -> Res.string.badge_wins_name
    Badge.HardMaster -> Res.string.badge_hardmaster_name
    Badge.SudokuMaster -> Res.string.badge_sudokumaster_name
    Badge.WordMaster -> Res.string.badge_wordmaster_name
    Badge.Traveler -> Res.string.badge_traveler_name
    Badge.FlowMaster -> Res.string.badge_flowmaster_name
    Badge.Explorer -> Res.string.badge_explorer_name
    Badge.NightOwl -> Res.string.badge_nightowl_name
    Badge.EarlyBird -> Res.string.badge_earlybird_name
    Badge.WeekendWarrior -> Res.string.badge_weekendwarrior_name
    Badge.Leader -> Res.string.badge_leader_name
}

private fun Badge.hiddenRes(): StringResource = when (this) {
    Badge.Streak -> Res.string.badge_streak_hidden
    Badge.DailyCount -> Res.string.badge_dailycount_hidden
    Badge.FullWeek -> Res.string.badge_fullweek_hidden
    Badge.FullMonth -> Res.string.badge_fullmonth_hidden
    Badge.Wins -> Res.string.badge_wins_hidden
    Badge.HardMaster -> Res.string.badge_hardmaster_hidden
    Badge.SudokuMaster -> Res.string.badge_sudokumaster_hidden
    Badge.WordMaster -> Res.string.badge_wordmaster_hidden
    Badge.Traveler -> Res.string.badge_traveler_hidden
    Badge.FlowMaster -> Res.string.badge_flowmaster_hidden
    Badge.Explorer -> Res.string.badge_explorer_hidden
    Badge.NightOwl -> Res.string.badge_nightowl_hidden
    Badge.EarlyBird -> Res.string.badge_earlybird_hidden
    Badge.WeekendWarrior -> Res.string.badge_weekendwarrior_hidden
    Badge.Leader -> Res.string.badge_leader_hidden
}

private fun Badge.descRes(): StringResource = when (this) {
    Badge.Streak -> Res.string.badge_streak_desc
    Badge.DailyCount -> Res.string.badge_dailycount_desc
    Badge.FullWeek -> Res.string.badge_fullweek_desc
    Badge.FullMonth -> Res.string.badge_fullmonth_desc
    Badge.Wins -> Res.string.badge_wins_desc
    Badge.HardMaster -> Res.string.badge_hardmaster_desc
    Badge.SudokuMaster -> Res.string.badge_sudokumaster_desc
    Badge.WordMaster -> Res.string.badge_wordmaster_desc
    Badge.Traveler -> Res.string.badge_traveler_desc
    Badge.FlowMaster -> Res.string.badge_flowmaster_desc
    Badge.Explorer -> Res.string.badge_explorer_desc
    Badge.NightOwl -> Res.string.badge_nightowl_desc
    Badge.EarlyBird -> Res.string.badge_earlybird_desc
    Badge.WeekendWarrior -> Res.string.badge_weekendwarrior_desc
    Badge.Leader -> Res.string.badge_leader_desc
}

/** The name a badge goes by: its real name once earned, its hidden name until then. A badge that is not earned never gives itself away. */
@Composable
internal fun Badge.shownName(earned: Boolean): String = stringResource(if (earned) nameRes() else hiddenRes())

/** What it takes to earn the step with the target [target], shown only for a badge that is earned. */
@Composable
internal fun Badge.description(target: Int): String = stringResource(descRes(), target)

@Composable
internal fun Tier.label(): String = stringResource(
    when (this) {
        Tier.Bronze -> Res.string.tier_bronze
        Tier.Silver -> Res.string.tier_silver
        Tier.Gold -> Res.string.tier_gold
    },
)

internal fun Rank.nameRes(): StringResource = when (this) {
    Rank.Apprentice -> Res.string.rank_apprentice
    Rank.Journeyman -> Res.string.rank_journeyman
    Rank.Expert -> Res.string.rank_expert
    Rank.Master -> Res.string.rank_master
    Rank.Grandmaster -> Res.string.rank_grandmaster
}

/**
 * The round picture of a badge: a dark disc with a ring in the color of the badge and the mascot inside, wearing the accessory (or making
 * the face) of the badge. A badge that is not earned is a grey ring with a question mark.
 */
@Composable
internal fun BadgeIcon(badge: Badge, tier: Tier?, size: Dp, modifier: Modifier = Modifier, worn: Boolean = false) {
    val colors = BrainScrollTheme.colors
    val look = badge.look()
    val earned = tier != null
    val ring = tier?.ringColor() ?: colors.borderSubtle
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color(0xFF3A3A42), Color(0xFF202024)), center = Offset.Unspecified)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(size)) {
            val w = (if (worn) 4.dp else 3.dp).toPx()
            drawCircle(ring, radius = this.size.minDimension / 2 - w / 2, style = Stroke(w))
        }
        if (earned) {
            BrainMascot(
                face = look.face,
                accessory = look.accessory,
                interactive = false,
                modifier = Modifier.size(size * 0.78f),
            )
        } else {
            BasicText("?", style = BrainScrollTheme.typography.display.copy(color = colors.textSoft, fontSize = (size.value * 0.42f).sp))
        }
    }
}

/**
 * The top card of the profile, who and how far in one: the mascot (wearing the badge the player chose; a signed-in player's initial
 * sits on it), the name with the Pro pill, the level with its title, the XP bar and one line of numbers under it.
 */
@Composable
internal fun ProfileHero(name: String, named: Boolean, progress: ProgressState, pro: @Composable () -> Unit, modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val level = progress.level
    val worn = progress.worn?.look()
    val title = stringResource(level.rank.nameRes())
    val levelText = stringResource(Res.string.level_title, level.number)
    Row(
        modifier = modifier
            .testTag("accountCard")
            .fillMaxWidth()
            .background(colors.bgSurface, Radius.card)
            .padding(Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Box(
            Modifier.size(84.dp).clip(CircleShape).background(Brush.radialGradient(listOf(Color(0xFF3A3A42), Color(0xFF202024)))),
            contentAlignment = Alignment.Center,
        ) {
            BrainMascot(face = worn?.face ?: MascotFace.Happy, accessory = worn?.accessory, modifier = Modifier.size(72.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                BasicText(name, style = type.title.copy(color = colors.textPrimary), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                pro()
            }
            @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.Bottom,
                itemVerticalAlignment = Alignment.Bottom,
            ) {
                BasicText(levelText, style = type.heading.copy(color = colors.textPrimary), modifier = Modifier.testTag("levelNumber"))
                BasicText(title, style = type.caption.copy(color = colors.accent), modifier = Modifier.padding(bottom = 2.dp))
            }
            Spacer(Modifier.height(2.dp))
            XpBar(level.fraction)
            BasicText(
                stringResource(Res.string.level_xp, level.into, level.needed),
                style = type.caption.copy(color = colors.textSoft),
                modifier = Modifier.padding(top = 2.dp).testTag("levelXp"),
            )
        }
    }
}

@Composable
private fun XpBar(fraction: Float) {
    val colors = BrainScrollTheme.colors
    Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(colors.bgRaised)) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(8.dp).clip(CircleShape).background(colors.accent))
    }
}

/**
 * The badges on the profile: the last four earned, and when there are fewer than four the first ones still to earn under their hidden
 * names. A tap on any badge opens its card (what it takes, how far the player is, wear it or not). "All" opens the page of every badge.
 */
@Composable
internal fun BadgeRow(progress: ProgressState, onWear: (Badge?) -> Unit, onOpenAll: () -> Unit, modifier: Modifier = Modifier) {
    @Suppress("NAME_SHADOWING")
    val progress = progress.withTestBadges()
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val all = Badge.entries
    val earned = progress.earned
    // Four to a row; three when the screen is narrow for the text size (a name like "Gentlemen's club" needs room).
    val narrow = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.15f
    val count = if (narrow) 3 else 4
    val shown = (earned.takeLast(count) + all.filter { it !in earned }).take(count)
    var selected by remember { mutableStateOf<Badge?>(null) }
    Column(modifier.testTag("badgeRow"), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            BasicText(
                stringResource(Res.string.badges_section, progress.earnedTiers, progress.totalTiers),
                style = type.label.copy(color = colors.textSoft),
                modifier = Modifier.weight(1f),
            )
            BasicText(
                stringResource(Res.string.badges_all),
                style = type.label.copy(color = colors.accent),
                modifier = Modifier
                    .testTag("badgesAll")
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onOpenAll)
                    .padding(vertical = Spacing.sm),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().background(colors.bgSurface, Radius.card).padding(vertical = Spacing.md, horizontal = Spacing.sm),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            for (badge in shown) {
                BadgeCell(
                    badge, progress.badges[badge] ?: BadgeProgress(0, 1), worn = progress.worn == badge, iconSize = 56.dp,
                    onClick = { selected = badge },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
    selected?.let { badge ->
        BadgeSheet(badge, progress.badges[badge] ?: BadgeProgress(0, 1), worn = progress.worn == badge, onWear = onWear, onClose = { selected = null })
    }
}

/**
 * One badge: its picture, a thin bar of how far it is and its name (the hidden one until it is earned). The bar is right under the
 * picture so that the bars of a row line up; the badge worn by the mascot has a small check on its picture.
 */
@Composable
internal fun BadgeCell(badge: Badge, status: BadgeProgress, worn: Boolean, iconSize: Dp, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val earned = status.done
    val name = badge.shownName(earned)
    Column(
        modifier = modifier
            .testTag("badge_${badge.id}")
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = name },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Box {
            BadgeIcon(badge, status.tier, iconSize, worn = worn)
            if (worn) WornMark(Modifier.align(Alignment.TopEnd), iconSize * 0.3f)
        }
        // The bar sits right under the picture, so the bars of a row line up whatever the names take.
        BadgeBar(status, Modifier.width(iconSize * 0.8f).testTag("badgeBar_${badge.id}"))
        // The name wraps between words, never inside one: the text gets smaller until every word fits on its line.
        var size by remember(name) { mutableStateOf(type.caption.fontSize.value.takeIf { !it.isNaN() } ?: 13f) }
        BasicText(
            name,
            style = type.caption.copy(color = if (earned) colors.textPrimary else colors.textSoft, textAlign = TextAlign.Center, fontSize = size.sp),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 2.dp),
            onTextLayout = { layout ->
                val text = layout.layoutInput.text.text
                val brokeWord = (0 until layout.lineCount - 1).any { line ->
                    val end = layout.getLineEnd(line, visibleEnd = false)
                    end in 1 until text.length && text[end - 1] != ' ' && text[end] != ' '
                }
                if ((brokeWord || layout.hasVisualOverflow) && size > 7f) size -= 0.5f
            },
        )
    }
}

/** A small green disc with a check: the badge the mascot wears. */
@Composable
private fun WornMark(modifier: Modifier, size: Dp) {
    val colors = BrainScrollTheme.colors
    Canvas(modifier.size(size).testTag("wornMark")) {
        val w = this.size.width
        drawCircle(colors.bgPage, radius = w / 2)
        drawCircle(colors.accent, radius = w / 2 - w * 0.08f)
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.28f, w * 0.52f); lineTo(w * 0.44f, w * 0.68f); lineTo(w * 0.74f, w * 0.34f)
        }
        drawPath(path, colors.bgPage, style = Stroke(width = w * 0.12f, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
    }
}

/** A thin bar: how far the player is toward the step being worked on (full when every step is reached). */
@Composable
private fun BadgeBar(status: BadgeProgress, modifier: Modifier = Modifier, height: Dp = 4.dp) {
    val colors = BrainScrollTheme.colors
    val fraction = if (status.maxed) 1f else (status.current.toFloat() / status.target).coerceIn(0f, 1f)
    val fill = if (status.done) (status.nextTier).ringColor() else colors.textSoft
    Box(modifier.height(height).clip(CircleShape).background(colors.bgRaised)) {
        Box(Modifier.fillMaxWidth(fraction).height(height).clip(CircleShape).background(fill))
    }
}

/**
 * The card of one badge, opened by a tap on it: the picture, the name (the hidden one until it is earned), what it takes to reach the
 * step the player is working on, how far they are, the three steps, and the button to wear the badge on the mascot (or take it off).
 */
@Composable
internal fun BadgeSheet(badge: Badge, status: BadgeProgress, worn: Boolean, onWear: (Badge?) -> Unit, onClose: () -> Unit) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    val earned = status.done
    com.mehmtcan.brainscroll.ui.components.ModalSheet(onDismiss = onClose, tag = "badgeSheet") { close ->
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            BadgeIcon(badge, status.tier, 72.dp, worn = worn)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                BasicText(badge.shownName(earned), style = type.title.copy(color = colors.textPrimary), modifier = Modifier.testTag("badgeSheetName"))
                status.tier?.let { BasicText(it.label(), style = type.label.copy(color = it.ringColor())) }
            }
        }
        // What to do: the step being worked on (the last one, once all are reached).
        BasicText(badge.description(status.target), style = type.body.copy(color = colors.textPrimary), modifier = Modifier.testTag("badgeSheetDesc"))
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                BasicText(
                    if (status.maxed) stringResource(Res.string.badge_maxed) else stringResource(Res.string.badge_progress, status.current, status.target),
                    style = type.heading.copy(color = colors.textPrimary),
                    modifier = Modifier.testTag("badgeSheetProgress"),
                )
            }
            BadgeBar(status, Modifier.fillMaxWidth(), height = 8.dp)
        }
        if (status.steps.size > 1) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                status.steps.forEachIndexed { i, step ->
                    val tier = Tier.entries[i.coerceAtMost(2)]
                    val reached = i < status.tiersReached
                    Column(
                        Modifier.weight(1f).background(colors.bgRaised, Radius.card).padding(vertical = Spacing.sm),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        BasicText(tier.label(), style = type.caption.copy(color = if (reached) tier.ringColor() else colors.textSoft))
                        BasicText(step.toString(), style = type.heading.copy(color = if (reached) colors.textPrimary else colors.textSoft))
                    }
                }
            }
        }
        if (earned) {
            com.mehmtcan.brainscroll.ui.components.AppButton(
                text = stringResource(if (worn) Res.string.badge_unwear else Res.string.badge_wear),
                onClick = { onWear(if (worn) null else badge); close() },
                primary = true,
                modifier = Modifier.testTag("badgeWear"),
            )
        }
        com.mehmtcan.brainscroll.ui.components.AppButton(text = stringResource(Res.string.howto_done), onClick = close, primary = !earned)
    }
}

/** With the test switch on, every badge shows as fully earned (all steps); nothing is saved. Otherwise the progress as it is. */
internal fun ProgressState.withTestBadges(): ProgressState {
    if (!com.mehmtcan.brainscroll.ui.feed.FeedTestFlags.allBadges) return this
    return copy(badges = Badge.entries.associateWith { badge ->
        val p = badges[badge] ?: BadgeProgress(0, 1)
        BadgeProgress(p.steps.last(), p.steps)
    })
}

/** The page of every badge: three to a row, big, each with its name, step and bar; a tap opens its card. */
@Composable
fun BadgesPage(progress: ProgressState, onWear: (Badge?) -> Unit, modifier: Modifier = Modifier) {
    @Suppress("NAME_SHADOWING")
    val progress = progress.withTestBadges()
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    var selected by remember { mutableStateOf<Badge?>(null) }
    Box(modifier.fillMaxWidth()) {
        androidx.compose.foundation.lazy.LazyColumn(
            modifier = Modifier.fillMaxWidth().testTag("badgesPage"),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = Spacing.lg, vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            val rows = Badge.entries.chunked(3)
            items(rows.size) { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), modifier = Modifier.fillMaxWidth()) {
                    val cells = rows[row]
                    for (badge in cells) {
                        BadgeCell(
                            badge, progress.badges[badge] ?: BadgeProgress(0, 1), worn = progress.worn == badge, iconSize = 92.dp,
                            onClick = { selected = badge },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(3 - cells.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
    selected?.let { badge ->
        BadgeSheet(badge, progress.badges[badge] ?: BadgeProgress(0, 1), worn = progress.worn == badge, onWear = onWear, onClose = { selected = null })
    }
}
