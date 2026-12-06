package com.mehmtcan.brainscroll.game.wordle

import brainscroll.shared.generated.resources.Res

private const val WORD_LENGTH = 5

/** The languages that have a `_ladder.txt` file. */
private val LADDER_LANGUAGES = Language.entries.toSet()

/**
 * Reads the bundled word files for [language] from Compose resources (`composeResources/files/words`).
 * `suspend` because resource reads are asynchronous on some platforms; call it from a coroutine.
 */
suspend fun loadWordList(language: Language): WordList {
    val code = when (language) {
        Language.EN -> "en"
        Language.TR -> "tr"
        Language.ES -> "es"
        Language.FR -> "fr"
        Language.PT -> "pt"
        Language.DE -> "de"
        Language.IT -> "it"
    }
    val valid = WordList.parseLines(Res.readBytes("files/words/${code}_valid.txt").decodeToString())
    val answers = WordList.parseLines(Res.readBytes("files/words/${code}_answers.txt").decodeToString())
    // Every language has a list of its own for the word ladder (tools/wordlists/build_ladder.py, build_tr_ladder.py).
    val ladder = if (language in LADDER_LANGUAGES) WordList.parseLines(Res.readBytes("files/words/${code}_ladder.txt").decodeToString()) else emptyList()
    return WordList(language, WORD_LENGTH, valid, answers, ladder)
}
