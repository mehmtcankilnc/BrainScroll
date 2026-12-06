package com.mehmtcan.brainscroll.ui.howto

import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.howto_card_letterswap_1
import brainscroll.shared.generated.resources.howto_card_letterswap_2
import brainscroll.shared.generated.resources.howto_letterswap_colors
import brainscroll.shared.generated.resources.howto_letterswap_cross
import brainscroll.shared.generated.resources.howto_letterswap_start
import brainscroll.shared.generated.resources.howto_title_solve
import brainscroll.shared.generated.resources.howto_title_spoiler
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.ui.theme.world

// The board of the pictures, as it is when it is solved (every letter different, so a word is easy to follow):
//   A B C D E
//   F . G . H
//   I J K L M
//   N . O . P
//   Q R S T U
// The four dots are not cells; the corners and the middle (A E K Q U) are fixed and carry a padlock, like in the game.
private val Solved = listOf("ABCDE", "F.G.H", "IJKLM", "N.O.P", "QRSTU")
private val Fixed = setOf(0 to 0, 0 to 4, 2 to 2, 4 to 0, 4 to 4)

/** The waffle board with [mixed] letters (by row and column) in the place of the right ones. */
private fun waffle(mixed: Map<Pair<Int, Int>, String> = emptyMap(), script: DemoSceneBuilder.() -> Unit) = demoScene(5, 5, focus = GameKind.LetterSwap.world) {
    for (r in 0 until 5) for (c in 0 until 5) {
        val letter = mixed[r to c] ?: Solved[r][c].toString()
        when {
            letter == "." -> set(r, c, SceneFill.Clue)
            r to c in Fixed -> set(r, c, SceneFill.Given, letter, mark = SceneMark.Lock)
            else -> set(r, c, SceneFill.Given, letter)
        }
    }
    script()
}

private fun DemoSceneBuilder.board() = (0 until 5).flatMap { r -> (0 until 5).filter { Solved[r][it] != '.' }.map { c -> cell(r, c) } }

/** Goal: two letters are in the wrong boxes; swapping them puts all six words right. */
internal val LetterSwapGoalScene = waffle(mapOf((2 to 1) to "R", (4 to 1) to "J")) {
    val wrong = listOf(cell(2, 1), cell(4, 1))
    tint(0.04f, 0.52f, SceneRole.Good, board() - wrong.toSet())
    tint(0.04f, 0.52f, SceneRole.Absent, wrong)
    tap(0.24f, 2, 1)
    tap(0.4f, 4, 1)
    place(0.52f, 2, 1, "J", fill = SceneFill.Given)
    place(0.52f, 4, 1, "R", fill = SceneFill.Given)
    tint(0.58f, 0.94f, SceneRole.Good, board())
}

/** Swapping: tap a letter, tap another one: they trade places. The padlocked letters never move. */
internal val LetterSwapTapScene = waffle(mapOf((0 to 1) to "C", (0 to 2) to "B")) {
    tint(0.04f, 0.5f, SceneRole.Present, listOf(cell(0, 1), cell(0, 2)))
    tap(0.2f, 0, 1)
    tap(0.38f, 0, 2)
    place(0.5f, 0, 1, "B", fill = SceneFill.Given)
    place(0.5f, 0, 2, "C", fill = SceneFill.Given)
    tint(0.56f, 0.94f, SceneRole.Good, rowCells(0))
}

/** Colours: green is the right box, a ring means the letter is in this word but belongs in another box, grey means it is not in this word. */
internal val LetterSwapColorsScene = waffle(mapOf((0 to 1) to "C", (0 to 2) to "B", (2 to 1) to "Z")) {
    tint(0.04f, 0.94f, SceneRole.Good, listOf(cell(0, 0), cell(0, 3), cell(0, 4)))
    tint(0.04f, 0.94f, SceneRole.Present, listOf(cell(0, 1), cell(0, 2)))
    tint(0.04f, 0.94f, SceneRole.Absent, listOf(cell(2, 1)))
    ring(0.1f, 0.5f, SceneRole.Evidence, 0 to 1, 0 to 2)
}

/** Technique: a letter where two words cross has to fit both words. */
internal val LetterSwapCrossScene = waffle {
    tint(0.04f, 0.94f, SceneRole.Focus, rowCells(0))
    tint(0.04f, 0.94f, SceneRole.Focus, (0 until 5).map { cell(it, 2) })
    ring(0.1f, 0.94f, SceneRole.Target, 0 to 2)
}

/** First step: the fixed letters are the first and last letters of the words, so start with the word between two of them. */
internal val LetterSwapStartScene = waffle {
    ring(0.06f, 0.94f, SceneRole.Evidence, 0 to 0, 0 to 4, 4 to 0, 4 to 4, 2 to 2)
    tint(0.4f, 0.94f, SceneRole.Focus, rowCells(0))
    ring(0.5f, 0.94f, SceneRole.Target, 0 to 1, 0 to 2, 0 to 3)
}

/**
 * The steps of the letter swap card: the goal, how to swap, what the colours say, the letters where two words cross, and the first step. The
 * pictures are scenes with the letters A to U (every letter once, so a word is easy to follow): the cells with a padlock are the fixed ones, the
 * colours are the ones of the word puzzle.
 */
internal val LetterSwapHowTo = HowToCardContent(
    listOf(
        sceneStep(Res.string.howto_card_letterswap_1, LetterSwapGoalScene),
        sceneStep(Res.string.howto_card_letterswap_2, LetterSwapTapScene),
        sceneStep(Res.string.howto_letterswap_colors, LetterSwapColorsScene, title = Res.string.howto_title_solve),
        sceneStep(Res.string.howto_letterswap_cross, LetterSwapCrossScene, title = Res.string.howto_title_solve),
        sceneStep(Res.string.howto_letterswap_start, LetterSwapStartScene, title = Res.string.howto_title_spoiler, spoiler = true),
    ),
)

/** Every picture of this file, with a name for the screenshots of the tests. */
internal val LetterSwapScenes: List<Pair<String, DemoScene>> by lazy {
    listOf(
        "letterswap_goal" to LetterSwapGoalScene, "letterswap_tap" to LetterSwapTapScene, "letterswap_colors" to LetterSwapColorsScene,
        "letterswap_cross" to LetterSwapCrossScene, "letterswap_start" to LetterSwapStartScene,
    )
}
