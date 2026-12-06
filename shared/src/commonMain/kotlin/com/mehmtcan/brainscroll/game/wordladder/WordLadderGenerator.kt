package com.mehmtcan.brainscroll.game.wordladder

import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.GameLevels
import com.mehmtcan.brainscroll.game.wordle.WordList
import kotlin.random.Random

/** Makes a ladder from a seed: a start word and a target word of the answer pool, whose shortest chain has the length of the level. */
object WordLadderGenerator {
    private const val TRIES = 60

    fun generate(seed: Int, list: WordList, difficulty: Difficulty): WordLadderPuzzle {
        val shape = GameLevels.wordLadder(difficulty)
        val graph = WordLadderGraph.of(list)
        val random = Random(seed)
        val ends = list.ladderEnds
        var best: WordLadderPuzzle? = null
        repeat(TRIES) {
            val start = ends.random(random)
            val dist = graph.distances(start)
            val fits = ends.filter { (dist[it] ?: 0) in shape.minPar..shape.maxPar }
            if (fits.isNotEmpty()) return WordLadderPuzzle(start, fits.random(random), 0).let { it.copy(par = dist.getValue(it.target)) }
            // Nothing in range from this start: keep the farthest one under the range as a fallback.
            val far = ends.filter { (dist[it] ?: 0) in 1 until shape.minPar }.maxByOrNull { dist.getValue(it) }
            if (far != null && dist.getValue(far) > (best?.par ?: 0)) best = WordLadderPuzzle(start, far, dist.getValue(far))
        }
        return best ?: error("no word ladder fits ${list.language}")
    }
}
