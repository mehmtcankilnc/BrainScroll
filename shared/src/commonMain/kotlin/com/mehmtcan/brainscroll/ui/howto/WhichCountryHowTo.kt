package com.mehmtcan.brainscroll.ui.howto

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.howto_card_whichcountry_1
import brainscroll.shared.generated.resources.howto_card_whichcountry_2
import brainscroll.shared.generated.resources.howto_card_whichcountry_3
import brainscroll.shared.generated.resources.howto_title_solve
import brainscroll.shared.generated.resources.howto_title_spoiler
import brainscroll.shared.generated.resources.howto_whichcountry_start
import brainscroll.shared.generated.resources.howto_whichcountry_tech
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.map.WorldMap
import com.mehmtcan.brainscroll.game.map.WorldMapCache
import com.mehmtcan.brainscroll.game.whichcountry.WhichPuzzle
import com.mehmtcan.brainscroll.game.whichcountry.WhichQuestion
import com.mehmtcan.brainscroll.ui.whichcountry.WhichShapeView
import kotlin.random.Random

/**
 * The card of which country, drawn with the game's own shape view. The steps: a country alone and four names, a right name (the
 * country turns green), a wrong one (it turns red), the tip (the wrong names are about the same size, so look at the shape) and where to start.
 */
internal val WhichCountryHowTo = HowToCardContent(
    listOf(
        HowToStep(Res.string.howto_card_whichcountry_1, { t -> WhichCountryDemo(step = 0, t = t) }),
        HowToStep(Res.string.howto_card_whichcountry_2, { t -> WhichCountryDemo(step = 1, t = t) }),
        HowToStep(Res.string.howto_card_whichcountry_3, { t -> WhichCountryDemo(step = 2, t = t) }),
        HowToStep(Res.string.howto_whichcountry_tech, { t -> WhichCountryDemo(step = 3, t = t) }, title = Res.string.howto_title_solve),
        HowToStep(Res.string.howto_whichcountry_start, { t -> WhichCountryDemo(step = 4, t = t) }, title = Res.string.howto_title_spoiler, spoiler = true),
    ),
)

@Composable
internal fun WhichCountryDemo(step: Int, t: Float, countryId: String = "ITA", kind: GameKind = GameKind.WhichCountry) {
    val map: WorldMap? by produceState<WorldMap?>(null) { value = WorldMapCache.get() }
    val loaded = map ?: return
    val italy = loaded[countryId] ?: return
    val question = WhichQuestion(italy, WhichPuzzle.optionsFor(loaded, italy, Random(1)), WhichPuzzle.windowFor(italy))
    val fade = demoFade(t)
    Box(Modifier.fillMaxSize().alpha(fade).padding(2.dp), contentAlignment = Alignment.Center) {
        WhichShapeView(
            question = question,
            reveal = when (step) {
                1 -> true
                2 -> false
                else -> null
            },
            modifier = Modifier.fillMaxSize(),
            kind = kind,
        )
    }
}
