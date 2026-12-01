package com.mehmtcan.brainscroll.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.mehmtcan.brainscroll.ui.home.nativeName
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * The round flag in the top right corner of a word puzzle: the language of the puzzles. A tap opens a small menu right under it,
 * anchored to the flag (a popup, not a sheet and not centered): every language with its flag and its own name, the one that is on
 * ticked. With many languages the list scrolls. Choosing one closes the menu. The flags are drawn, not emoji, so they look the same
 * on every device.
 */
@Composable
fun LanguageFlagButton(
    language: Language,
    description: String,
    languages: List<Language>,
    onSelect: (Language) -> Unit,
    modifier: Modifier = Modifier,
    /** The puzzle on this page was started (or is over): the flag only shows its language, it has no menu and is drawn paler. */
    locked: Boolean = false,
) {
    var open by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .testTag(if (locked) "languageFlagLocked" else "languageFlag")
            .size(48.dp)
            .semantics { contentDescription = description }
            .then(
                if (locked) Modifier
                else Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.DropdownList) { open = !open },
            ),
        contentAlignment = Alignment.Center,
    ) {
        LanguageFlag(language, 38.dp, if (locked) Modifier.alpha(0.5f) else Modifier)
        if (open && !locked) {
            val gap = with(LocalDensity.current) { 52.dp.roundToPx() }
            Popup(
                alignment = Alignment.TopEnd,
                offset = IntOffset(0, gap),
                onDismissRequest = { open = false },
                properties = PopupProperties(focusable = true),
            ) {
                LanguageMenu(language, languages) { chosen ->
                    open = false
                    if (chosen != language) onSelect(chosen)
                }
            }
        }
    }
}

@Composable
private fun LanguageMenu(current: Language, languages: List<Language>, onChoose: (Language) -> Unit) {
    val colors = BrainScrollTheme.colors
    val type = BrainScrollTheme.typography
    Column(
        Modifier
            .testTag("languageMenu")
            .widthIn(min = 200.dp, max = 280.dp)
            .heightIn(max = 360.dp)
            .shadow(8.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(colors.bgRaised)
            .border(1.dp, colors.borderSubtle, RoundedCornerShape(16.dp))
            .verticalScroll(rememberScrollState()),
    ) {
        languages.forEach { language ->
            val chosen = language == current
            Row(
                Modifier
                    .testTag("languageOption_" + language.name)
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .semantics { selected = chosen }
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.RadioButton) { onChoose(language) }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LanguageFlag(language, 28.dp)
                BasicText(
                    language.nativeName(),
                    style = type.body.copy(color = if (chosen) colors.correctFill else colors.textPrimary),
                    modifier = Modifier.weight(1f),
                )
                if (chosen) BasicText("✓", style = type.label.copy(color = colors.correctFill))
            }
        }
    }
}

/** The round flag of a language, with its thin ring. */
@Composable
fun LanguageFlag(language: Language, size: Dp, modifier: Modifier = Modifier) {
    val colors = BrainScrollTheme.colors
    Box(modifier.size(size)) {
        Canvas(Modifier.size(size).clip(CircleShape)) {
            when (language) {
                Language.TR -> drawTurkey()
                Language.EN -> drawBritain()
                Language.ES -> drawSpain()
                Language.FR -> drawFrance()
                Language.PT -> drawBrazil()
                Language.DE -> drawGermany()
                Language.IT -> drawItaly()
            }
        }
        Box(Modifier.size(size).border(2.dp, colors.borderStrong.copy(alpha = 0.6f), CircleShape))
    }
}

private fun DrawScope.drawTurkey() {
    val red = Color(0xFFE30A17)
    drawRect(red)
    val r = size.minDimension
    // The crescent: a white disc with a smaller red disc cut into it, then the star.
    drawCircle(Color.White, radius = r * 0.26f, center = Offset(r * 0.43f, r * 0.5f))
    drawCircle(red, radius = r * 0.21f, center = Offset(r * 0.49f, r * 0.5f))
    val star = Path()
    val c = Offset(r * 0.66f, r * 0.5f)
    val outer = r * 0.1f
    val inner = outer * 0.4f
    for (i in 0 until 10) {
        val radius = if (i % 2 == 0) outer else inner
        val angle = (-90.0 + i * 36.0) * PI / 180.0
        val x = c.x + radius * cos(angle).toFloat()
        val y = c.y + radius * sin(angle).toFloat()
        if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
    }
    star.close()
    drawPath(star, Color.White)
}

private fun DrawScope.drawFrance() {
    // Blue, white, red in three equal bands from the hoist.
    val w = size.width
    drawRect(Color(0xFF0055A4), Offset(0f, 0f), Size(w / 3f, size.height))
    drawRect(Color.White, Offset(w / 3f, 0f), Size(w / 3f, size.height))
    drawRect(Color(0xFFEF4135), Offset(w * 2f / 3f, 0f), Size(w / 3f + 1f, size.height))
}

private fun DrawScope.drawGermany() {
    // Black, red, gold in three equal bands from the top.
    val h = size.height
    drawRect(Color(0xFF000000), Offset(0f, 0f), Size(size.width, h / 3f))
    drawRect(Color(0xFFDD0000), Offset(0f, h / 3f), Size(size.width, h / 3f))
    drawRect(Color(0xFFFFCE00), Offset(0f, h * 2f / 3f), Size(size.width, h / 3f + 1f))
}

private fun DrawScope.drawItaly() {
    // Green, white, red in three equal bands from the hoist.
    val w = size.width
    drawRect(Color(0xFF009246), Offset(0f, 0f), Size(w / 3f, size.height))
    drawRect(Color.White, Offset(w / 3f, 0f), Size(w / 3f, size.height))
    drawRect(Color(0xFFCE2B37), Offset(w * 2f / 3f, 0f), Size(w / 3f + 1f, size.height))
}

private fun DrawScope.drawBrazil() {
    // Green field, a yellow diamond and a blue disc.
    val w = size.width
    val h = size.height
    drawRect(Color(0xFF009C3B))
    val diamond = Path().apply {
        moveTo(w * 0.5f, h * 0.1f)
        lineTo(w * 0.92f, h * 0.5f)
        lineTo(w * 0.5f, h * 0.9f)
        lineTo(w * 0.08f, h * 0.5f)
        close()
    }
    drawPath(diamond, Color(0xFFFFDF00))
    drawCircle(Color(0xFF002776), radius = h * 0.22f, center = Offset(w * 0.5f, h * 0.5f))
    drawLine(Color.White, Offset(w * 0.3f, h * 0.52f), Offset(w * 0.7f, h * 0.44f), strokeWidth = h * 0.035f)
}

private fun DrawScope.drawSpain() {
    // Red, a yellow band twice as tall, red.
    val h = size.height
    drawRect(Color(0xFFAA151B))
    drawRect(Color(0xFFF1BF00), Offset(0f, h * 0.25f), Size(size.width, h * 0.5f))
}

private fun DrawScope.drawBritain() {
    val blue = Color(0xFF012169)
    val red = Color(0xFFC8102E)
    val w = size.width
    val h = size.height
    drawRect(blue)
    drawLine(Color.White, Offset(0f, 0f), Offset(w, h), strokeWidth = w * 0.2f)
    drawLine(Color.White, Offset(w, 0f), Offset(0f, h), strokeWidth = w * 0.2f)
    drawLine(red, Offset(0f, 0f), Offset(w, h), strokeWidth = w * 0.07f)
    drawLine(red, Offset(w, 0f), Offset(0f, h), strokeWidth = w * 0.07f)
    drawRect(Color.White, Offset(w * 0.4f, 0f), Size(w * 0.2f, h))
    drawRect(Color.White, Offset(0f, h * 0.4f), Size(w, h * 0.2f))
    drawRect(red, Offset(w * 0.45f, 0f), Size(w * 0.1f, h))
    drawRect(red, Offset(0f, h * 0.45f), Size(w, h * 0.1f))
}
