package com.mehmtcan.brainscroll.ui.howto

import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.howto_card_findcapital_1
import brainscroll.shared.generated.resources.howto_card_findcapital_2
import brainscroll.shared.generated.resources.howto_card_findcapital_3
import brainscroll.shared.generated.resources.howto_findcapital_start
import brainscroll.shared.generated.resources.howto_findcapital_tech
import brainscroll.shared.generated.resources.howto_title_solve
import brainscroll.shared.generated.resources.howto_title_spoiler
import com.mehmtcan.brainscroll.game.GameKind

/**
 * The card of find the capital, drawn with the same shape view as which country (see [WhichCountryHowTo]), here with Turkey: a country
 * alone, a right capital (the country turns green), a wrong one (red), the tip (name the country first) and where to start.
 */
internal val FindCapitalHowTo = HowToCardContent(
    listOf(
        HowToStep(Res.string.howto_card_findcapital_1, { t -> FindCapitalDemo(step = 0, t = t) }),
        HowToStep(Res.string.howto_card_findcapital_2, { t -> FindCapitalDemo(step = 1, t = t) }),
        HowToStep(Res.string.howto_card_findcapital_3, { t -> FindCapitalDemo(step = 2, t = t) }),
        HowToStep(Res.string.howto_findcapital_tech, { t -> FindCapitalDemo(step = 3, t = t) }, title = Res.string.howto_title_solve),
        HowToStep(Res.string.howto_findcapital_start, { t -> FindCapitalDemo(step = 4, t = t) }, title = Res.string.howto_title_spoiler, spoiler = true),
    ),
)

@androidx.compose.runtime.Composable
internal fun FindCapitalDemo(step: Int, t: Float) = WhichCountryDemo(step = step, t = t, countryId = "TUR", kind = GameKind.FindCapital)
