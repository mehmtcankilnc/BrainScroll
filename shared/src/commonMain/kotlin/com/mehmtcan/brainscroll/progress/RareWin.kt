package com.mehmtcan.brainscroll.progress

import kotlin.random.Random

/** The rare win effects: now and then a won puzzle gets one of these instead of the plain confetti. */
enum class RareWin { GoldRain, Rainbow, Stars, Fireworks, MascotParty }

/** Chance that a win is a rare one. */
const val RARE_WIN_RATE = 0.1

/** Rolls the effect of one win: null for the plain confetti, else one of the four rare ones (each equally likely). */
fun rollRareWin(random: Random = Random.Default, rate: Double = RARE_WIN_RATE): RareWin? =
    if (random.nextDouble() < rate) RareWin.entries[random.nextInt(RareWin.entries.size)] else null
