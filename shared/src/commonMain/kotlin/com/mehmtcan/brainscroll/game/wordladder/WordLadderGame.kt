package com.mehmtcan.brainscroll.game.wordladder

enum class WordLadderStatus { Playing, Won }

enum class WordLadderResult {
    /** Nothing happened: the game is over. */
    Ignored,

    /** The word has fewer than five letters. */
    TooShort,

    /** The word is not one letter away from the word the player stands on (the same word, or more letters changed). */
    NotOneLetter,

    /** The word is not in the word list: nothing changed and no step was used. */
    NotAWord,
    Moved,
    Solved,
}

/** The ladder so far: [chain] is the start word and every word after it; its last word is the one the player stands on. */
data class WordLadderState(val puzzle: WordLadderPuzzle, val chain: List<String>, val status: WordLadderStatus) {
    val current: String get() = chain.last()
    val steps: Int get() = chain.size - 1
}

/** The rules of one ladder. [isWord] says whether a word is accepted. There is no way to lose: the steps are counted against the par. */
class WordLadderGame(private val puzzle: WordLadderPuzzle, private val isWord: (String) -> Boolean) {
    private val chain = arrayListOf(puzzle.start)
    private var won = false

    val isFinished: Boolean get() = won

    val state: WordLadderState get() = WordLadderState(puzzle, chain.toList(), if (won) WordLadderStatus.Won else WordLadderStatus.Playing)

    val canUndo: Boolean get() = !won && chain.size > 1

    /** The player typed [word] as the next word of the ladder. It has to be one letter away from the word the player stands on, and a real word. */
    fun submit(word: String): WordLadderResult {
        val current = chain.last()
        if (won) return WordLadderResult.Ignored
        if (word.length < current.length) return WordLadderResult.TooShort
        if (!WordLadderGraph.oneApart(current, word)) return WordLadderResult.NotOneLetter
        if (!isWord(word)) return WordLadderResult.NotAWord
        val next = word
        chain += next
        if (next == puzzle.target) {
            won = true
            return WordLadderResult.Solved
        }
        return WordLadderResult.Moved
    }

    /** Takes back the last step. Returns false when there is none. */
    fun undo(): Boolean {
        if (!canUndo) return false
        chain.removeAt(chain.lastIndex)
        return true
    }

    /** Goes back to the start word. Returns false when nothing was done (or the game is won). */
    fun restart(): Boolean {
        if (won || chain.size == 1) return false
        chain.subList(1, chain.size).clear()
        return true
    }

    /**
     * Puts back the words a saved game holds (the ones after the start). Returns false when they cannot be a game of this ladder (a step
     * that is not one letter, the target already reached): nothing is changed then.
     */
    fun restore(words: List<String>): Boolean {
        var before = puzzle.start
        for (word in words) {
            if (!WordLadderGraph.oneApart(before, word) || before == puzzle.target) return false
            before = word
        }
        if (before == puzzle.target) return false
        chain.subList(1, chain.size).clear()
        chain += words
        return true
    }
}
