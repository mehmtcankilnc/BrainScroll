package com.mehmtcan.brainscroll.ui

import com.mehmtcan.brainscroll.ui.i18n.AppLanguage
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Every language of the app has every text of the English file, with the same places for the numbers and names
 * (`%1$d`, `%2$s`), and none is empty. A new language is one more `values-xx` folder and one more [AppLanguage].
 */
class TranslationsTest {
    private val resources = File("src/commonMain/composeResources")
    private val entry = Regex("""<string name="([^"]+)"[^>]*>(.*?)</string>""", RegexOption.DOT_MATCHES_ALL)
    private val placeholder = Regex("""%\d\$[sd]|%[sd]""")

    private fun texts(folder: String): Map<String, String> =
        entry.findAll(File(resources, "$folder/strings.xml").readText()).associate { it.groupValues[1] to it.groupValues[2] }

    /** The resource folder of a language tag: "es" is `values-es`, "pt-BR" is `values-pt-rBR`. */
    private fun folderOf(tag: String): String =
        if ('-' in tag) "values-" + tag.substringBefore('-') + "-r" + tag.substringAfter('-') else "values-$tag"

    @Test
    fun everyLanguageOfTheAppHasItsOwnTexts() {
        for (language in AppLanguage.entries) {
            if (language == AppLanguage.EN) continue
            assertTrue(File(resources, folderOf(language.tag) + "/strings.xml").exists(), "${language.tag} has a strings file")
        }
    }

    @Test
    fun everyFolderHasTheSameTextsAsEnglishWithTheSamePlaceholders() {
        val english = texts("values")
        val folders = resources.listFiles { f -> f.isDirectory && f.name.startsWith("values-") && File(f, "strings.xml").exists() }!!.map { it.name }
        assertTrue(folders.isNotEmpty())
        for (folder in folders) {
            val other = texts(folder)
            assertEquals(english.keys, other.keys, "$folder has exactly the keys of English")
            for ((name, text) in english) {
                val translated = other.getValue(name)
                assertTrue(translated.isNotBlank() || text.isBlank(), "$folder $name is not empty")
                assertEquals(
                    placeholder.findAll(text).map { it.value }.sorted().toList(),
                    placeholder.findAll(translated).map { it.value }.sorted().toList(),
                    "$folder $name keeps the places of the numbers and names",
                )
            }
        }
    }
}
