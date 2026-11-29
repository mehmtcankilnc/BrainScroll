package com.mehmtcan.brainscroll.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.ui.home.GameThumbnail
import com.mehmtcan.brainscroll.ui.home.warmUpThumbnailSamples
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import java.io.File
import kotlinx.coroutines.runBlocking
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import kotlin.test.Test

/**
 * The game pictures at a large size (960 x 768 px, the ones of the app are 360 x 288), for the store pictures that show them big
 * (the header). Written to `shared/build/store-thumbs/thumb_<game>.png` when the environment variable GENERATE_STORE_THUMBS=1 is set.
 */
@OptIn(ExperimentalTestApi::class)
class StoreThumbsExportTest {

    @Test
    fun export() = runComposeUiTest {
        if (System.getenv("GENERATE_STORE_THUMBS") != "1") return@runComposeUiTest
        runBlocking { warmUpThumbnailSamples() }
        val dir = File("build/store-thumbs").also { it.mkdirs() }
        val names = GameKind.entries.flatMap { kind ->
            if (kind == GameKind.Word) Language.entries.map { "thumb_word_${it.name.lowercase()}" to (kind to it) }
            else listOf("thumb_${kind.id}" to (kind to Language.TR))
        }
        var current by mutableStateOf(names.first().second)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(8f)) {
                BrainScrollTheme {
                    Box(Modifier.size(120.dp, 96.dp).testTag("thumb")) {
                        GameThumbnail(current.first, current.second, Modifier.size(120.dp, 96.dp))
                    }
                }
            }
        }
        for ((name, pick) in names) {
            current = pick
            waitForIdle()
            val image = onNodeWithTag("thumb").captureToImage()
            File(dir, "$name.png").writeBytes(Image.makeFromBitmap(image.asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)!!.bytes)
        }
    }
}
