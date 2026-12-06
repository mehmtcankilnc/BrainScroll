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
import brainscroll.shared.generated.resources.howto_card_findcountry_1
import brainscroll.shared.generated.resources.howto_card_findcountry_2
import brainscroll.shared.generated.resources.howto_card_findcountry_3
import brainscroll.shared.generated.resources.howto_findcountry_start
import brainscroll.shared.generated.resources.howto_findcountry_tech
import brainscroll.shared.generated.resources.howto_title_solve
import brainscroll.shared.generated.resources.howto_title_spoiler
import com.mehmtcan.brainscroll.game.findcountry.FindPuzzle
import com.mehmtcan.brainscroll.game.findcountry.FindQuestion
import com.mehmtcan.brainscroll.game.map.WorldMap
import com.mehmtcan.brainscroll.game.map.WorldMapCache
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.ui.findcountry.FindMapView

/**
 * The card of find the country, drawn with the game's own map. The steps: a name and the map, a right tap (the country turns green),
 * a wrong tap (the country tapped turns red and the right one is ringed), the tip (the neighbours) and where to start (the first step).
 */
internal val FindCountryHowTo = HowToCardContent(
    listOf(
        HowToStep(Res.string.howto_card_findcountry_1, { t -> FindCountryDemo(step = 0, t = t) }),
        HowToStep(Res.string.howto_card_findcountry_2, { t -> FindCountryDemo(step = 1, t = t) }),
        HowToStep(Res.string.howto_card_findcountry_3, { t -> FindCountryDemo(step = 2, t = t) }),
        HowToStep(Res.string.howto_findcountry_tech, { t -> FindCountryDemo(step = 3, t = t) }, title = Res.string.howto_title_solve),
        HowToStep(Res.string.howto_findcountry_start, { t -> FindCountryDemo(step = 4, t = t) }, title = Res.string.howto_title_spoiler, spoiler = true),
    ),
)

@Composable
internal fun FindCountryDemo(step: Int, t: Float) {
    val map: WorldMap? by produceState<WorldMap?>(null) { value = WorldMapCache.get() }
    val loaded = map ?: return
    val poland = loaded["POL"] ?: return
    val question = FindQuestion(poland, FindPuzzle.windowFor(poland, 2))
    val fade = demoFade(t)
    Box(Modifier.fillMaxSize().alpha(fade).padding(2.dp), contentAlignment = Alignment.Center) {
        FindMapView(
            map = loaded,
            question = question,
            pick = when (step) {
                1 -> "POL"
                2 -> "DEU"
                else -> null
            },
            answered = step == 1 || step == 2,
            onTap = null,
            language = Language.EN,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
