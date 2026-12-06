package com.mehmtcan.brainscroll.ui.howto

import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.howto_card_wordladder_1
import brainscroll.shared.generated.resources.howto_card_wordladder_2
import brainscroll.shared.generated.resources.howto_title_solve
import brainscroll.shared.generated.resources.howto_title_spoiler
import brainscroll.shared.generated.resources.howto_wordladder_back
import brainscroll.shared.generated.resources.howto_wordladder_match
import brainscroll.shared.generated.resources.howto_wordladder_start
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.ui.theme.world

// Letters stand for any word, so the pictures are right in every language (as in the word puzzle). The ladder of the pictures:
//   A B C D E   the start
//   A B X D E   place 3 changes
//   A B X Y E   place 4 changes
//   A B X Y Z   place 5 changes: the target
private val Ladder = listOf("ABCDE", "ABXDE", "ABXYE", "ABXYZ")
private const val TARGET = "ABXYZ"

private fun ladderScene(rows: Int, script: DemoSceneBuilder.() -> Unit) = demoScene(rows, 5, focus = GameKind.WordLadder.world, script = script)

private fun DemoSceneBuilder.word(row: Int, letters: String) = letters.forEachIndexed { c, ch -> set(row, c, SceneFill.Given, ch.toString()) }

/** The place of row [row] where the letter is not the one of the row above. */
private fun changed(row: Int) = Ladder[row].indices.first { Ladder[row][it] != Ladder[row - 1][it] }

/** Goal: from the start word to the target, one letter at a time. Every word on the way is a real word. */
internal val WordLadderGoalScene = ladderScene(4) {
    word(0, Ladder[0])
    for (row in 1..3) {
        val place = changed(row)
        for (c in 0 until 5) place(0.1f + row * 0.22f + c * 0.02f, row, c, Ladder[row][c].toString(), fill = SceneFill.Given)
        ring(0.14f + row * 0.22f, 0.7f + row * 0.08f, SceneRole.Evidence, row to place)
    }
    tint(0.82f, 0.94f, SceneRole.Good, rowCells(3))
}

/** The next word: it is typed in the row under the word, and it differs from it in exactly one letter. */
internal val WordLadderTapScene = ladderScene(2) {
    word(0, Ladder[0])
    for (c in 0 until 5) place(0.2f + c * 0.1f, 1, c, Ladder[1][c].toString(), fill = SceneFill.Given)
    ring(0.78f, 0.94f, SceneRole.Evidence, 0 to changed(1), 1 to changed(1))
}

/** Colours: a letter is green when the target has the same letter in the same place. */
internal val WordLadderMatchScene = ladderScene(4) {
    word(0, TARGET)
    word(1, Ladder[0])
    word(2, Ladder[1])
    word(3, Ladder[2])
    tint(0.04f, 0.94f, SceneRole.Good, rowCells(0))
    tint(0.2f, 0.94f, SceneRole.Good, listOf(cell(1, 0), cell(1, 1)))
    tint(0.4f, 0.94f, SceneRole.Good, listOf(cell(2, 0), cell(2, 1), cell(2, 2)))
    tint(0.6f, 0.94f, SceneRole.Good, listOf(cell(3, 0), cell(3, 1), cell(3, 2), cell(3, 3)))
}

/** Technique: think backwards from the target; the words that lead into it are the words to reach. */
internal val WordLadderBackScene = ladderScene(4) {
    word(0, Ladder[3])
    word(1, Ladder[2])
    word(2, Ladder[1])
    word(3, Ladder[0])
    tint(0.04f, 0.94f, SceneRole.Good, rowCells(0))
    ring(0.2f, 0.94f, SceneRole.Evidence, 1 to changed(3))
    ring(0.45f, 0.94f, SceneRole.Evidence, 2 to changed(2))
    ring(0.7f, 0.94f, SceneRole.Evidence, 3 to changed(1))
}

/** First step: put a letter of the target in its place, if the new word is real. */
internal val WordLadderStartScene = ladderScene(2) {
    word(0, Ladder[0])
    word(1, TARGET)
    tint(0.04f, 0.94f, SceneRole.Good, rowCells(1))
    tint(0.04f, 0.94f, SceneRole.Good, listOf(cell(0, 0), cell(0, 1)))
    val place = changed(1)
    ring(0.3f, 0.94f, SceneRole.Target, 0 to place)
    ring(0.3f, 0.94f, SceneRole.Evidence, 1 to place)
}

/**
 * The steps of the word ladder card: the goal, how to change a letter, what the green says, thinking backwards, and the first step. The
 * pictures use letters in the place of words, so they are right in every language.
 */
internal val WordLadderHowTo = HowToCardContent(
    listOf(
        sceneStep(Res.string.howto_card_wordladder_1, WordLadderGoalScene),
        sceneStep(Res.string.howto_card_wordladder_2, WordLadderTapScene),
        sceneStep(Res.string.howto_wordladder_match, WordLadderMatchScene, title = Res.string.howto_title_solve),
        sceneStep(Res.string.howto_wordladder_back, WordLadderBackScene, title = Res.string.howto_title_solve),
        sceneStep(Res.string.howto_wordladder_start, WordLadderStartScene, title = Res.string.howto_title_spoiler, spoiler = true),
    ),
)

/** Every picture of this file, with a name for the screenshots of the tests. */
internal val WordLadderScenes: List<Pair<String, DemoScene>> by lazy {
    listOf(
        "wordladder_goal" to WordLadderGoalScene, "wordladder_tap" to WordLadderTapScene, "wordladder_match" to WordLadderMatchScene,
        "wordladder_back" to WordLadderBackScene, "wordladder_start" to WordLadderStartScene,
    )
}
