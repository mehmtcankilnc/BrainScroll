package com.mehmtcan.brainscroll.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.getOrNull
import com.mehmtcan.brainscroll.progress.Badge
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.mehmtcan.brainscroll.account.AccountState
import com.mehmtcan.brainscroll.account.FakeAccountService
import com.mehmtcan.brainscroll.data.GameRepository
import com.mehmtcan.brainscroll.data.prepareDatabase
import com.mehmtcan.brainscroll.db.BrainScrollDatabase
import com.mehmtcan.brainscroll.game.GameKind
import com.mehmtcan.brainscroll.game.LEVELLED_GAMES
import com.mehmtcan.brainscroll.game.wordle.FinishedRound
import com.mehmtcan.brainscroll.game.wordle.Language
import com.mehmtcan.brainscroll.game.wordle.Mode
import com.mehmtcan.brainscroll.game.wordle.Outcome
import com.mehmtcan.brainscroll.social.DailyRow
import com.mehmtcan.brainscroll.social.FakeSocialApi
import com.mehmtcan.brainscroll.social.FriendsState
import com.mehmtcan.brainscroll.social.StreakRow
import com.mehmtcan.brainscroll.time.IstanbulDay
import com.mehmtcan.brainscroll.ui.home.BrainMascot
import com.mehmtcan.brainscroll.ui.home.MascotFace
import com.mehmtcan.brainscroll.ui.home.faceForDifficulty
import com.mehmtcan.brainscroll.ui.motion.LocalReduceMotion
import com.mehmtcan.brainscroll.ui.theme.BrainScrollTheme
import java.io.File
import java.util.Locale
import brainscroll.shared.generated.resources.Res
import brainscroll.shared.generated.resources.back
import brainscroll.shared.generated.resources.home_fastest_all
import brainscroll.shared.generated.resources.tab_feed
import brainscroll.shared.generated.resources.tab_home
import brainscroll.shared.generated.resources.tab_profile
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image as SkiaImage

/**
 * Draws the App Store screenshots: a real screen of the app (from the same headless run the UI tests use) inside an iPhone, on a colored
 * background with a headline. 1320 x 2868 px, the size of a 6.9" iPhone. Written to `shared/build/store-shots/<language>/`.
 * Run it when the app or the texts change, one language per Gradle run (the language of the app is read once per process):
 * `--tests "*StoreScreenshotsTest.en*"` and then `--tests "*StoreScreenshotsTest.tr*"`.
 *
 * It only draws when the environment variable GENERATE_STORE_SHOTS=1 is set (PowerShell: `$env:GENERATE_STORE_SHOTS=1`). It sets the default
 * language of the whole JVM and never puts it back, so in a normal full test run it would leave the later tests (Sudoku, Target, Topic Groups,
 * the tour...) in the wrong language and make them fail.
 */
@OptIn(ExperimentalTestApi::class)
class StoreScreenshotsTest {

    // The size of the picture and of the phone's screen, in dp (3 pixels per dp).
    private val width = 440
    private val height = 956
    private val statusBar = 54

    private fun save(language: String, name: String, image: ImageBitmap) {
        val dir = File("build/store-shots/$language").also { it.mkdirs() }
        File(dir, "$name.png").writeBytes(SkiaImage.makeFromBitmap(image.asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)!!.bytes)
    }

    /** A real screen of the app at the size of the phone (440 x 956 dp at 3 pixels per dp), with room for the status bar above. */
    private fun appScreen(
        language: String,
        games: List<GameKind>,
        cloud: TestCloud = TestCloud(),
        levelledGames: Set<GameKind> = emptySet(),
        history: Boolean = false,
        dailyGame: (Long) -> GameKind = { GameKind.Word },
        prepare: ComposeUiTest.() -> Unit = {},
    ): ImageBitmap {
        Locale.setDefault(Locale.forLanguageTag(if (language == "pt") "pt-BR" else language))
        // The tabs and links have names of this language: the test helpers look for them too.
        otherLanguageLabels = kotlinx.coroutines.runBlocking {
            mapOf(
                "Feed" to getString(Res.string.tab_feed), "Profile" to getString(Res.string.tab_profile), "Home" to getString(Res.string.tab_home),
                "See all" to getString(Res.string.home_fastest_all), "Back" to getString(Res.string.back),
            )
        }
        System.setProperty("brainscroll.database", if (history) seededDatabase().path else ":memory:")
        var shot: ImageBitmap? = null
        try {
            runDesktopComposeUiTest(width * 3 + 100, height * 3 + 100) {
                start(cloud, games = games, openFeed = false, levelledGames = levelledGames, screen = width to height, density = 3f, reduceMotion = true, topInset = statusBar, dailyGame = dailyGame)
                waitForIdle()
                prepare()
                waitForIdle()
                shot = onRoot().captureToImage()
            }
        } finally {
            otherLanguageLabels = emptyMap()
            System.clearProperty("brainscroll.database")
        }
        return shot!!
    }

    /** A database with a player who has played for a while: twelve daily puzzles in a row up to yesterday, and many puzzles of the feed. */
    private fun seededDatabase(): File {
        val file = File.createTempFile("brainscroll-store-shots", ".db").also { it.deleteOnExit() }
        val driver = JdbcSqliteDriver("jdbc:sqlite:${file.absolutePath}")
        prepareDatabase(driver)
        val repo = GameRepository(BrainScrollDatabase(driver))
        val today = IstanbulDay.dayIndex(System.currentTimeMillis())
        for (k in 1..12) {
            repo.finish(
                FinishedRound(
                    id = "daily-$k", mode = Mode.DAILY, language = Language.EN, answer = "CRANE", guesses = listOf("SLATE", "CRANE"),
                    outcome = Outcome.WON, finishedAt = IstanbulDay.startOfDay(today - k) + 9 * 3_600_000L, durationMs = 38_000L + k * 900L,
                ),
            )
        }
        val kinds = listOf(GameKind.Sudoku, GameKind.Tubes, GameKind.Memory, GameKind.Nonogram, GameKind.Word, GameKind.Lights, GameKind.Slide)
        for (i in 0 until 93) {
            repo.finish(
                FinishedRound(
                    id = "feed-$i", mode = Mode.ENDLESS, language = Language.EN, answer = "CRANE", guesses = listOf("SLATE", "CRANE"),
                    outcome = if (i % 9 == 4) Outcome.LOST else Outcome.WON,
                    finishedAt = IstanbulDay.startOfDay(today - 1 - (i % 11)) + (10 + i % 8) * 3_600_000L, game = kinds[i % kinds.size],
                ),
            )
        }
        repo.saveBestFlow(14)
        driver.close()
        return file
    }

    private val titanium = Brush.linearGradient(listOf(Color(0xFFD9DADD), Color(0xFF8E8F93), Color(0xFFC9CACD), Color(0xFF6C6D71)))

    /** The clock, signal, wifi and battery of an iPhone, in white, over the top of the screen. */
    @Composable
    private fun StatusBarIcons() {
        Box(Modifier.fillMaxWidth().height(44.dp)) {
            BasicText(
                "9:41",
                style = TextStyle(color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold),
                modifier = Modifier.align(Alignment.TopStart).padding(start = 36.dp, top = 15.dp),
            )
            Canvas(Modifier.align(Alignment.TopEnd).padding(end = 26.dp, top = 18.dp).size(width = 66.dp, height = 14.dp)) {
                val bar = 3.dp.toPx()
                val gap = 1.6.dp.toPx()
                for (i in 0..3) {
                    val h = (4.5f + i * 2.8f).dp.toPx()
                    drawRoundRect(Color.White, Offset(i * (bar + gap), size.height - h), Size(bar, h), CornerRadius(1.dp.toPx()))
                }
                // The wifi fan of iOS: a small filled wedge and two arcs around it, all from the same point.
                val cx = 30.dp.toPx()
                val cy = size.height + 1.2.dp.toPx()
                val wedge = 5.2.dp.toPx()
                drawArc(Color.White, 227f, 86f, true, Offset(cx - wedge, cy - wedge), Size(2 * wedge, 2 * wedge))
                for (r in listOf(9f, 13.2f)) {
                    val rr = r.dp.toPx()
                    drawArc(Color.White, 226f, 88f, false, Offset(cx - rr, cy - rr), Size(2 * rr, 2 * rr), style = Stroke(2.3.dp.toPx(), cap = StrokeCap.Round))
                }
                val bx = 42.dp.toPx()
                drawRoundRect(Color.White.copy(alpha = 0.45f), Offset(bx, 1.5.dp.toPx()), Size(22.dp.toPx(), 11.dp.toPx()), CornerRadius(3.5.dp.toPx()), style = Stroke(1.dp.toPx()))
                drawRoundRect(Color.White, Offset(bx + 1.6.dp.toPx(), 3.1.dp.toPx()), Size(17.5.dp.toPx(), 7.8.dp.toPx()), CornerRadius(2.2.dp.toPx()))
                drawRoundRect(Color.White.copy(alpha = 0.5f), Offset(bx + 23.2.dp.toPx(), 5.1.dp.toPx()), Size(1.8.dp.toPx(), 4.dp.toPx()), CornerRadius(1.dp.toPx()))
            }
        }
    }

    /** An iPhone with a titanium rim, a thin black bezel, the Dynamic Island and a status bar, showing [screen]. */
    @Composable
    private fun Phone(screen: ImageBitmap, modifier: Modifier = Modifier) {
        val outer = 56.dp
        Box(modifier.requiredWidth(364.dp)) {
            // The buttons on the sides, behind the rim.
            for ((y, h) in listOf(118 to 26, 166 to 46, 224 to 46)) {
                Box(Modifier.offset(x = (-3).dp, y = y.dp).size(width = 6.dp, height = h.dp).clip(RoundedCornerShape(3.dp)).background(titanium))
            }
            Box(Modifier.align(Alignment.TopEnd).offset(x = 3.dp, y = 190.dp).size(width = 6.dp, height = 76.dp).clip(RoundedCornerShape(3.dp)).background(titanium))
            Box(
                Modifier
                    .fillMaxWidth()
                    .shadow(34.dp, RoundedCornerShape(outer), ambientColor = Color.Black, spotColor = Color.Black)
                    .clip(RoundedCornerShape(outer))
                    .background(titanium)
                    .padding(2.5.dp)
                    .clip(RoundedCornerShape(outer - 2.5.dp))
                    .background(Color.Black)
                    .padding(6.dp),
            ) {
                Box(Modifier.clip(RoundedCornerShape(outer - 8.5.dp))) {
                    Image(bitmap = screen, contentDescription = null, contentScale = ContentScale.FillWidth, modifier = Modifier.fillMaxWidth())
                    // The status bar takes its color from the first row of the app, stretched up, so there is no seam between them.
                    Canvas(Modifier.fillMaxWidth().aspectRatio(width.toFloat() / statusBar)) {
                        drawImage(
                            screen,
                            srcOffset = IntOffset(0, statusBar * 3),
                            srcSize = IntSize(screen.width, 1),
                            dstSize = IntSize(size.width.toInt() + 1, size.height.toInt() + 1),
                        )
                    }
                    StatusBarIcons()
                    Box(
                        Modifier.align(Alignment.TopCenter).padding(top = 11.dp).size(width = 96.dp, height = 28.dp)
                            .clip(RoundedCornerShape(14.dp)).background(Color.Black),
                    )
                    // A faint reflection across the glass.
                    Box(Modifier.glare())
                }
            }
        }
    }

    private fun Modifier.glare(): Modifier =
        this.fillMaxSize().background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.10f), Color.Transparent, Color.Transparent), start = Offset(0f, 0f), end = Offset(900f, 1400f)))

    private fun frame(language: String, name: String, background: List<Color>, ink: Color, headline: String, screen: ImageBitmap, mascotFace: MascotFace) {
        val longest = headline.lines().maxOf { it.length }
        val headlineSize = minOf(44f, 392f / (longest * 0.56f))
        runDesktopComposeUiTest(width * 3 + 100, height * 3 + 100) {
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(3f, 1f), LocalReduceMotion provides true) {
                    BrainScrollTheme {
                        Box(Modifier.requiredSize(width.dp, height.dp).testTag("frame").background(Brush.verticalGradient(background))) {
                            // Soft round shapes behind everything.
                            Box(Modifier.offset(x = (-110).dp, y = 560.dp).size(320.dp).clip(RoundedCornerShape(160.dp)).background(Color.White.copy(alpha = 0.14f)))
                            Box(Modifier.offset(x = 310.dp, y = 90.dp).size(240.dp).clip(RoundedCornerShape(120.dp)).background(Color.White.copy(alpha = 0.12f)))
                            BasicText(
                                headline,
                                style = TextStyle(color = ink, fontSize = headlineSize.sp, lineHeight = (headlineSize * 1.1f).sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center),
                                modifier = Modifier.fillMaxWidth().padding(top = 62.dp, start = 20.dp, end = 20.dp),
                            )
                            // The phone starts below the headline and runs off the bottom of the picture.
                            Phone(screen, Modifier.align(Alignment.TopCenter).offset(y = 268.dp))
                            // The mascot sits on the top edge of the phone, with a dark rim so it stands out from any color.
                            BrainMascot(
                                face = mascotFace,
                                modifier = Modifier.align(Alignment.TopStart).offset(x = 296.dp, y = 176.dp).size(112.dp).graphicsLayer { rotationZ = 10f },
                                interactive = false,
                                outline = Color(0xFF14110A),
                            )
                        }
                    }
                }
            }
            waitForIdle()
            save(language, name, onNodeWithTag("frame").captureToImage())
        }
    }

    /** The editor picture: these come first so the zoomed rows show them (the row on top stays visible above the zoom). */
    private val editorFirst = listOf(
        GameKind.FillRatio, GameKind.WordHunt, GameKind.DotCount,
        GameKind.TopicGroups, GameKind.WhichCountry, GameKind.AngleSense,
        GameKind.WordLadder, GameKind.Mines, GameKind.Sudoku,
    )

    private val allGames = listOf(
        GameKind.Word, GameKind.Memory, GameKind.Tubes, GameKind.Mines, GameKind.Sudoku, GameKind.Lights, GameKind.Slide, GameKind.Target, GameKind.Pipes,
        GameKind.Hanoi, GameKind.Queens, GameKind.Tents, GameKind.Jigsaw, GameKind.BlockOut, GameKind.Arrows, GameKind.Nonogram, GameKind.AxisSum,
        GameKind.BallSlide, GameKind.ColorFlow, GameKind.TopicGroups, GameKind.Matchsticks, GameKind.Lasers, GameKind.Untangle, GameKind.FruitMath,
        GameKind.CodeBreaker, GameKind.Rectangles, GameKind.FlashGrid, GameKind.LoneNumber, GameKind.ZerosOnes, GameKind.Lamps, GameKind.GreaterLess,
        GameKind.Fences, GameKind.Mirror, GameKind.OddOne, GameKind.CrossSum, GameKind.ColorSeq, GameKind.CubeFold,
        GameKind.LetterSwap, GameKind.WordLadder, GameKind.AngleSense, GameKind.DotCount, GameKind.FillRatio, GameKind.WordHunt, GameKind.ExitPath,
        GameKind.FindCountry, GameKind.WhichCountry, GameKind.FindCapital,
    )

    // The players of the tables: invented names, no real people (App Store guideline 2.3.9).
    private fun tableFor(language: String): List<DailyRow> {
        val n = names(language)
        return listOf(
            DailyRow(1, n[0], 3, 31_400), DailyRow(2, n[1], 3, 38_900), DailyRow(3, n[2], 4, 44_200, isMe = true),
            DailyRow(4, n[3], 4, 52_100), DailyRow(5, n[4], 3, 57_800), DailyRow(6, n[5], 5, 63_300), DailyRow(7, n[6], 4, 70_900),
        )
    }

    // Common names of the language of the picture; the third is the player.
    private fun names(language: String) = when (language) {
        "tr" -> listOf("kaan", "elif", "mehmet", "arda", "zeynep", "emre", "ela")
        "es" -> listOf("pablo", "lucia", "carlos", "sofia", "diego", "marta", "elena")
        "fr" -> listOf("lucas", "emma", "hugo", "jade", "louis", "lea", "jules")
        "pt" -> listOf("pedro", "julia", "lucas", "bia", "gabriel", "laura", "davi")
        "de" -> listOf("lukas", "emma", "jonas", "mia", "leon", "anna", "finn")
        "it" -> listOf("luca", "giulia", "marco", "sofia", "matteo", "chiara", "enzo")
        else -> listOf("liam", "emma", "matt", "noah", "olivia", "james", "ava")
    }

    // The table of One Line, the daily puzzle: the number is the stars (3 at most) and the time.
    private fun lineTableFor(language: String): List<DailyRow> {
        val n = names(language)
        return listOf(
            DailyRow(1, n[0], 3, 41_200), DailyRow(2, n[1], 3, 48_700), DailyRow(3, n[2], 3, 55_900, isMe = true),
            DailyRow(4, n[3], 2, 61_400), DailyRow(5, n[4], 2, 70_300),
        )
    }

    private fun memberCloud(language: String, withFriends: Boolean = false): TestCloud {
        val n = names(language)
        return TestCloud(
            account = FakeAccountService(AccountState.SignedIn("user-1", AccountState.SignedIn.Kind.Google, "${n[2]}@example.com")),
            social = FakeSocialApi(
                member = true, username = n[2], speedToday = tableFor(language), gameToday = lineTableFor(language),
                streaksCurrent = listOf(StreakRow(1, n[1], 41), StreakRow(2, n[0], 28), StreakRow(3, n[2], 12)),
                // The profile of the last picture shows the friends card with friends in it (five: four faces and "+1").
                friendsState = if (withFriends) FriendsState(friends = listOf(n[0], n[1], n[3], n[4], n[5])) else FriendsState(),
            ),
        )
    }

    private class Look(val colors: List<Color>, val ink: Color, val face: MascotFace)

    private val looks = mapOf(
        1 to Look(listOf(Color(0xFFFFD23F), Color(0xFFFF9F1C)), Color(0xFF1A1200), MascotFace.Happy),
        2 to Look(listOf(Color(0xFF84F5C8), Color(0xFF1FBF8F)), Color(0xFF05291F), MascotFace.Joy),
        3 to Look(listOf(Color(0xFFB9A0FF), Color(0xFF7B4DFF)), Color.White, MascotFace.Surprised),
        4 to Look(listOf(Color(0xFF86D8FF), Color(0xFF2E8BFF)), Color(0xFF051E3D), MascotFace.Idea),
        5 to Look(listOf(Color(0xFFFF9A8A), Color(0xFFFF4D6D)), Color(0xFF2B0710), faceForDifficulty(1f)),
        6 to Look(listOf(Color(0xFFFFA3E3), Color(0xFFE64DB5)), Color(0xFF38052E), MascotFace.Joy),
        7 to Look(listOf(Color(0xFFFFB84D), Color(0xFFFF5A36)), Color(0xFF2B0D00), MascotFace.Happy),
    )

    private val headlines = mapOf(
        "en" to mapOf(
            1 to "Less doomscroll,\nmore brainscroll.",
            2 to "47 games.\nOne endless feed.",
            3 to "Same puzzle.\nWho's fastest?",
            4 to "Stuck? Get a hint\nthat explains.",
            5 to "Easy, medium or\nbrain-melting?",
            6 to "Beat your friends.\nClimb the ranks.",
            7 to "Collect badges,\ndress your mascot.",
        ),
        "tr" to mapOf(
            1 to "Daha az doomscroll,\ndaha çok brainscroll.",
            2 to "47 oyun.\nTek bitmeyen akış.",
            3 to "Aynı bulmaca.\nEn hızlı kim?",
            4 to "Takıldın mı? İpucu\nnedenini de anlatır.",
            5 to "Kolay mı, orta mı,\nbeyin eriten mi?",
            6 to "Arkadaşlarını geç,\nsıralamada yüksel.",
            7 to "Rozet topla,\nmaskotunu giydir.",
        ),
        // Written for each language, not translated word for word. The register is the one of the app's texts (tú, tu, du, você).
        "es" to mapOf(
            1 to "Menos doomscroll,\nmás brainscroll.",
            2 to "47 juegos.\nUn feed sin fin.",
            3 to "El mismo puzle.\n¿Quién es más rápido?",
            4 to "¿Atascado? Una pista\nque explica el porqué.",
            5 to "¿Fácil, medio o\nque derrite el cerebro?",
            6 to "Gana a tus amigos.\nSube en la clasificación.",
            7 to "Reúne insignias,\nviste a tu mascota.",
        ),
        "fr" to mapOf(
            1 to "Moins de doomscroll,\nplus de brainscroll.",
            2 to "47 jeux.\nUn feed sans fin.",
            3 to "Même puzzle.\nQui est le plus rapide ?",
            4 to "Bloqué ? Un indice\nqui explique pourquoi.",
            5 to "Facile, moyen ou\ncerveau en fusion ?",
            6 to "Bats tes amis.\nGrimpe au classement.",
            7 to "Gagne des badges,\nhabille ta mascotte.",
        ),
        "pt" to mapOf(
            1 to "Menos doomscroll,\nmais brainscroll.",
            2 to "47 jogos.\nUm feed sem fim.",
            3 to "O mesmo desafio.\nQuem é mais rápido?",
            4 to "Travou? Uma dica\nque explica o porquê.",
            5 to "Fácil, médio ou\nderrete-cérebro?",
            6 to "Vença seus amigos.\nSuba na classificação.",
            7 to "Ganhe emblemas,\nvista seu mascote.",
        ),
        "de" to mapOf(
            1 to "Weniger Doomscroll,\nmehr Brainscroll.",
            2 to "47 Spiele.\nEin endloser Feed.",
            3 to "Dasselbe Rätsel.\nWer ist am schnellsten?",
            4 to "Festgefahren? Ein Tipp,\nder erklärt, warum.",
            5 to "Leicht, mittel oder\nhirnschmelzend?",
            6 to "Schlag deine Freunde.\nSteig in der Rangliste auf.",
            7 to "Sammle Abzeichen,\nzieh dein Maskottchen an.",
        ),
        "it" to mapOf(
            1 to "Meno doomscroll,\npiù brainscroll.",
            2 to "47 giochi.\nUn feed senza fine.",
            3 to "Stesso puzzle.\nChi è il più veloce?",
            4 to "Bloccato? Un indizio\nche spiega il perché.",
            5 to "Facile, medio o\ncervello in tilt?",
            6 to "Batti i tuoi amici.\nScala la classifica.",
            7 to "Colleziona distintivi,\nvesti la mascotte.",
        ),
    )

    private fun screenFor(language: String, n: Int, level: String = "Medium"): ImageBitmap = when (n) {
        1 -> appScreen(language, listOf(GameKind.BlockOut)) { openTab("Akış", "Feed"); waitForIdle() }
        // The first step of the feed editor: every game with its picture.
        2 -> appScreen(language, editorFirst + allGames.filter { it !in editorFirst }) {
            onNodeWithTag("editFeedLink").performClick()
            waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("editorList").fetchSemanticsNodes().isNotEmpty() }
        }
        // The home page: today's puzzle, the streak and the fastest players of today.
        3 -> appScreen(language, allGames, memberCloud(language), history = true, dailyGame = { GameKind.Line }) {
            // From 1.3 the app opens on the feed; this picture shows the home tab.
            goHome()
            waitUntil(timeoutMillis = 10_000) { hasAnyText(names(language)[0]) }
        }
        // A hint on a sudoku: the ring and the reason.
        4 -> appScreen(language, listOf(GameKind.Sudoku)) {
            openTab("Akış", "Feed")
            waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("sudokuCell").fetchSemanticsNodes().isNotEmpty() }
            onAllNodesWithTag("guideButton")[0].performClick()
            waitUntil(timeoutMillis = 60_000) { onAllNodesWithTag("guideBanner").fetchSemanticsNodes().isNotEmpty() }
            // Long sentences (Spanish, German, Portuguese, Italian) need the banner to finish growing before the picture is taken: wait until
            // its height has stayed the same for a while (it grows with real time too, so only the test clock is not enough).
            var previous = -1
            var stable = 0
            for (i in 0 until 80) {
                mainClock.advanceTimeBy(100)
                waitForIdle()
                Thread.sleep(40)
                val h = onNodeWithTag("guideBanner").fetchSemanticsNode().size.height
                if (h == previous) {
                    if (++stable >= 5) break
                } else {
                    stable = 0
                    previous = h
                }
            }
        }
        // The second step of the editor: the level, set to the middle (the easy and hard mascots are added beside it in the picture).
        5 -> appScreen(language, allGames, levelledGames = LEVELLED_GAMES) {
            onNodeWithTag("editFeedLink").performClick()
            waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("editorNext").fetchSemanticsNodes().isNotEmpty() }
            onNodeWithTag("editorNext").performClick()
            waitUntil(timeoutMillis = 10_000) { onAllNodesWithTag("difficultySlider").fetchSemanticsNodes().isNotEmpty() }
            onNodeWithTag("level_$level").performClick()
            mainClock.advanceTimeBy(900)
        }
        // The ranks tab.
        6 -> appScreen(language, listOf(GameKind.Word), memberCloud(language)) {
            openTab("Sıralama", "Ranks")
            waitUntil(timeoutMillis = 10_000) { hasAnyText(names(language)[0]) }
        }
        // The profile with a streak.
        7 -> {
            // Level and badges: three gold steps and one silver, and the big mascot wears one of them (nothing of this is saved).
            val flags = com.mehmtcan.brainscroll.ui.feed.FeedTestFlags
            flags.badgeTiers = mapOf(Badge.Streak to 2, Badge.FullMonth to 3, Badge.Traveler to 3, Badge.Explorer to 3)
            flags.badgeWorn = Badge.FullMonth
            try {
                appScreen(language, allGames, memberCloud(language, withFriends = true), history = true) {
                    openTab("Profil", "Profile")
                    mainClock.advanceTimeBy(1_500)
                }
            } finally {
                flags.badgeTiers = null
                flags.badgeWorn = null
            }
        }
        else -> error("no screenshot $n")
    }

    /** The generator is off in a normal test run (see the note above the class). */
    private fun enabled() = System.getenv("GENERATE_STORE_SHOTS") == "1"

    private fun shot(language: String, n: Int) {
        if (!enabled()) return
        val look = looks.getValue(n)
        val name = n.toString() + "_" + listOf("", "hero", "games", "daily", "hint", "difficulty", "ranks", "streak")[n]
        frame(language, name, look.colors, Color(0xFF14110A), headlines.getValue(language).getValue(n), screenFor(language, n), look.face)
    }

    /** Spare first pictures: the same frame with another game in the feed. */
    private fun heroVariant(language: String, game: GameKind, name: String, guesses: List<String> = emptyList(), after: ComposeUiTest.() -> Unit = {}) {
        if (!enabled()) return
        val look = looks.getValue(1)
        val screen = appScreen(language, listOf(game)) {
            openTab("Akış", "Feed")
            waitForIdle()
            // A few guesses make the word puzzle look played instead of empty.
            for (word in guesses) {
                // The enter key has the name of the language (the shared helper knows only ENTER and GİR).
                val enterLabel = mapOf("fr" to "ENTRÉE", "it" to "INVIO")[language]
                if (enterLabel == null) typeWord(word) else { word.forEach { key(it) }; onAllNodesWithText(enterLabel)[0].performClick() }
                waitForIdle()
                mainClock.advanceTimeBy(1_500)
            }
            after()
        }
        frame(language, "1_hero_$name", look.colors, Color(0xFF14110A), headlines.getValue(language).getValue(1), screen, look.face)
    }

    @Test fun trHeroWord() = heroVariant("tr", GameKind.Word, "word", listOf("KALEM", "BİLET"))
    /** The board is random, but the words are numbered by group (word w is in group w / 4): find the first group. */
    private fun ComposeUiTest.solveFirstTopicGroup() {
        waitUntil(timeoutMillis = 5_000) { onAllNodesWithTag("topicTile").fetchSemanticsNodes().isNotEmpty() }
        for (w in 0..3) {
            val tiles = onAllNodesWithTag("topicTile")
            val index = tiles.fetchSemanticsNodes().indexOfFirst { it.config.getOrNull(com.mehmtcan.brainscroll.ui.topicgroups.TopicGroupsWord) == w }
            tiles[index].performClick()
            mainClock.advanceTimeBy(60)
            waitForIdle()
        }
        mainClock.advanceTimeBy(2_000)
        waitForIdle()
    }

    @Test fun trHeroTopic() = heroVariant("tr", GameKind.TopicGroups, "topic", after = { solveFirstTopicGroup() })
    @Test fun enHeroWord() = heroVariant("en", GameKind.Word, "word", listOf("CRANE", "SLATE"))
    @Test fun enHeroTopic() = heroVariant("en", GameKind.TopicGroups, "topic", after = { solveFirstTopicGroup() })
    @Test fun esHeroWord() = heroVariant("es", GameKind.Word, "word", listOf("MUNDO", "CAMPO"))
    @Test fun esHeroTopic() = heroVariant("es", GameKind.TopicGroups, "topic", after = { solveFirstTopicGroup() })
    @Test fun frHeroWord() = heroVariant("fr", GameKind.Word, "word", listOf("AMOUR", "TERRE"))
    @Test fun frHeroTopic() = heroVariant("fr", GameKind.TopicGroups, "topic", after = { solveFirstTopicGroup() })
    @Test fun deHeroWord() = heroVariant("de", GameKind.Word, "word", listOf("TISCH", "BLUME"))
    @Test fun deHeroTopic() = heroVariant("de", GameKind.TopicGroups, "topic", after = { solveFirstTopicGroup() })
    @Test fun ptHeroWord() = heroVariant("pt", GameKind.Word, "word", listOf("TEMPO", "AMIGO"))
    @Test fun ptHeroTopic() = heroVariant("pt", GameKind.TopicGroups, "topic", after = { solveFirstTopicGroup() })
    @Test fun itHeroWord() = heroVariant("it", GameKind.Word, "word", listOf("AMORE", "TERRA"))
    @Test fun itHeroTopic() = heroVariant("it", GameKind.TopicGroups, "topic", after = { solveFirstTopicGroup() })

    private fun levelShot(language: String, level: String) {
        if (!enabled()) return
        val look = looks.getValue(5)
        frame(language, "5_difficulty_" + level.lowercase(), look.colors, Color(0xFF14110A), headlines.getValue(language).getValue(5), screenFor(language, 5, level), look.face)
    }

    @Test fun enEasy() = levelShot("en", "Easy")
    @Test fun enHard() = levelShot("en", "Hard")
    @Test fun trEasy() = levelShot("tr", "Easy")
    @Test fun trHard() = levelShot("tr", "Hard")
    @Test fun en1() = shot("en", 1)
    @Test fun en2() = shot("en", 2)
    @Test fun en3() = shot("en", 3)
    @Test fun en4() = shot("en", 4)
    @Test fun en5() = shot("en", 5)
    @Test fun en6() = shot("en", 6)
    @Test fun en7() = shot("en", 7)
    @Test fun tr1() = shot("tr", 1)
    @Test fun tr2() = shot("tr", 2)
    @Test fun tr3() = shot("tr", 3)
    @Test fun tr4() = shot("tr", 4)
    @Test fun tr5() = shot("tr", 5)
    @Test fun tr6() = shot("tr", 6)
    @Test fun tr7() = shot("tr", 7)
    @Test fun esEasy() = levelShot("es", "Easy")
    @Test fun esHard() = levelShot("es", "Hard")
    @Test fun es1() = shot("es", 1)
    @Test fun es2() = shot("es", 2)
    @Test fun es3() = shot("es", 3)
    @Test fun es4() = shot("es", 4)
    @Test fun es5() = shot("es", 5)
    @Test fun es6() = shot("es", 6)
    @Test fun es7() = shot("es", 7)
    @Test fun frEasy() = levelShot("fr", "Easy")
    @Test fun frHard() = levelShot("fr", "Hard")
    @Test fun fr1() = shot("fr", 1)
    @Test fun fr2() = shot("fr", 2)
    @Test fun fr3() = shot("fr", 3)
    @Test fun fr4() = shot("fr", 4)
    @Test fun fr5() = shot("fr", 5)
    @Test fun fr6() = shot("fr", 6)
    @Test fun fr7() = shot("fr", 7)
    @Test fun ptEasy() = levelShot("pt", "Easy")
    @Test fun ptHard() = levelShot("pt", "Hard")
    @Test fun pt1() = shot("pt", 1)
    @Test fun pt2() = shot("pt", 2)
    @Test fun pt3() = shot("pt", 3)
    @Test fun pt4() = shot("pt", 4)
    @Test fun pt5() = shot("pt", 5)
    @Test fun pt6() = shot("pt", 6)
    @Test fun pt7() = shot("pt", 7)
    @Test fun deEasy() = levelShot("de", "Easy")
    @Test fun deHard() = levelShot("de", "Hard")
    @Test fun de1() = shot("de", 1)
    @Test fun de2() = shot("de", 2)
    @Test fun de3() = shot("de", 3)
    @Test fun de4() = shot("de", 4)
    @Test fun de5() = shot("de", 5)
    @Test fun de6() = shot("de", 6)
    @Test fun de7() = shot("de", 7)
    @Test fun itEasy() = levelShot("it", "Easy")
    @Test fun itHard() = levelShot("it", "Hard")
    @Test fun it1() = shot("it", 1)
    @Test fun it2() = shot("it", 2)
    @Test fun it3() = shot("it", 3)
    @Test fun it4() = shot("it", 4)
    @Test fun it5() = shot("it", 5)
    @Test fun it6() = shot("it", 6)
    @Test fun it7() = shot("it", 7)
}
