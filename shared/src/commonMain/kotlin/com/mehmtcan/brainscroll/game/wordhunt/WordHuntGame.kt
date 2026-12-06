package com.mehmtcan.brainscroll.game.wordhunt

/** Playing: words are still hidden. Won: all of them were found (there is no losing). */
enum class WordHuntStatus { Playing, Won }

/** What a path did. */
enum class WordHuntResult {
    /** Nothing changed (a run that is over, fewer than two cells, cells that are not a path). */
    Ignored,

    /** The path spells a hidden word that was not found yet. */
    Found,

    /** The path spells a word that was found already. */
    Again,

    /** The path spells no hidden word. */
    Wrong,

    /** The path found the last word: the puzzle is solved. */
    Solved,
}

/** A word that was found: which one (its place in [WordHuntPuzzle.words]) and the cells of the path the player drew. */
data class FoundWord(val word: Int, val cells: List<Int>)

/** The picture of the puzzle for the UI. */
data class WordHuntState(
    val puzzle: WordHuntPuzzle,
    val found: List<FoundWord>,
    /** The paths of three cells or more that spelled no word. Not shown to the player; kept with the result. */
    val wrong: Int,
    val status: WordHuntStatus,
) {
    /** The cells of the words found. */
    val foundCells: Set<Int> get() = found.flatMapTo(HashSet()) { it.cells }

    /** The words (places in [WordHuntPuzzle.words]) that are still hidden. */
    val hidden: List<Int> get() = puzzle.words.indices.filter { w -> found.none { it.word == w } }
}

/**
 * The rules of the word hunt, free of UI and time. A path is a list of cells, each next to the one before and none twice; if the letters
 * on it, read either way, spell a hidden word, the word is found. Any path that spells it counts, not only the one the word was laid on.
 * Finding every word ends the puzzle. There is no losing and no limit; paths that spell nothing are only counted.
 */
class WordHuntGame(val puzzle: WordHuntPuzzle) {
    private val found = ArrayList<FoundWord>()
    private var wrong = 0
    private var status = WordHuntStatus.Playing

    val isFinished: Boolean get() = status != WordHuntStatus.Playing

    val state: WordHuntState get() = WordHuntState(puzzle, found.toList(), wrong, status)

    /** True when [cells] is a path: at least two cells of the grid, each next to the one before, none twice. */
    fun isPath(cells: List<Int>): Boolean {
        if (cells.size < 2 || cells.distinct().size != cells.size) return false
        val area = puzzle.rows * puzzle.cols
        if (cells.any { it !in 0 until area }) return false
        return cells.zipWithNext().all { (a, b) -> WordHuntLayout.adjacent(a, b, puzzle.cols) }
    }

    /** The letters on [cells], in order. */
    fun spell(cells: List<Int>): String = cells.map { puzzle.layout.letters[it] }.joinToString("")

    fun submit(cells: List<Int>): WordHuntResult {
        if (isFinished || !isPath(cells)) return WordHuntResult.Ignored
        val word = puzzle.wordAt(spell(cells))
        if (word == null) {
            if (cells.size >= 3) wrong++
            return WordHuntResult.Wrong
        }
        if (found.any { it.word == word }) return WordHuntResult.Again
        found += FoundWord(word, cells)
        if (found.size == puzzle.words.size) {
            status = WordHuntStatus.Won
            return WordHuntResult.Solved
        }
        return WordHuntResult.Found
    }

    /** Takes every found word back. False if nothing was found or tried yet, or the puzzle is over. */
    fun restart(): Boolean {
        if (isFinished || (found.isEmpty() && wrong == 0)) return false
        found.clear()
        wrong = 0
        return true
    }

    /** Puts back a saved game: the [saved] words with their paths and the number of [wrongTries]. False if they do not fit the puzzle. */
    fun restore(saved: List<FoundWord>, wrongTries: Int): Boolean {
        if (wrongTries < 0 || saved.size >= puzzle.words.size || saved.map { it.word }.distinct().size != saved.size) return false
        for (f in saved) {
            if (f.word !in puzzle.words.indices || !isPath(f.cells) || puzzle.wordAt(spell(f.cells)) != f.word) return false
        }
        found.clear()
        found += saved
        wrong = wrongTries
        return true
    }
}
