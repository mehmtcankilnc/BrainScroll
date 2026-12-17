package com.mehmtcan.brainscroll.reels

import com.mehmtcan.brainscroll.game.exitpath.ExitState
import com.mehmtcan.brainscroll.game.exitpath.ExitPuzzle
import com.mehmtcan.brainscroll.game.findcountry.FindPuzzle
import com.mehmtcan.brainscroll.game.whichcountry.WhichPuzzle
import com.mehmtcan.brainscroll.game.Difficulty
import com.mehmtcan.brainscroll.game.letterswap.LetterSwapColor
import com.mehmtcan.brainscroll.game.letterswap.LetterSwapColors
import com.mehmtcan.brainscroll.game.letterswap.LetterSwapGenerator
import com.mehmtcan.brainscroll.game.letterswap.LetterSwapGrid
import com.mehmtcan.brainscroll.game.letterswap.LetterSwapPuzzle
import com.mehmtcan.brainscroll.game.letterswap.LetterSwapSolver
import com.mehmtcan.brainscroll.game.wordle.WordList
import com.mehmtcan.brainscroll.game.wordhunt.WordHuntGenerator
import com.mehmtcan.brainscroll.game.anglesense.AnglePuzzle
import com.mehmtcan.brainscroll.game.fillratio.FillPuzzle
import com.mehmtcan.brainscroll.game.dotcount.DotPuzzle
import com.mehmtcan.brainscroll.game.wordladder.WordLadderGenerator
import com.mehmtcan.brainscroll.game.wordladder.WordLadderGraph
import com.mehmtcan.brainscroll.game.map.MapView
import com.mehmtcan.brainscroll.game.map.WorldMap
import com.mehmtcan.brainscroll.game.map.interiorPoint
import com.mehmtcan.brainscroll.game.wordle.Language
import java.io.File
import kotlin.test.Test

/**
 * Dumps real boards of the app to JSON for the reel scenes (tools/reels/play.html only draws what these files say, it carries no rules).
 * It writes only when GENERATE_REEL_DATA=1 is set (PowerShell: `$env:GENERATE_REEL_DATA=1`), like ThumbnailPngTest. Files go to
 * `tools/reels/data/`. Every game has a function; the candidate seeds are a pool the owner picks from by looking at stills.
 */
class ReelDumpTest {
    private val dir = File("../tools/reels/data")

    private fun enabled() = System.getenv("GENERATE_REEL_DATA") == "1"

    private fun num(v: Double) = "%.5f".format(java.util.Locale.ROOT, v).trimEnd('0').trimEnd('.').ifEmpty { "0" }

    /** Exit path: Hard level (3), seeds 1..[SEEDS]; each seed is a run of 5 boxes. */
    @Test
    fun exitPath() {
        if (!enabled()) return
        dir.mkdirs()
        val runs = (1..EXIT_SEEDS).joinToString(",\n") { seed ->
            val puzzle = ExitPuzzle(3, seed)
            val boxes = (0 until puzzle.rounds).joinToString(",") { r ->
                val q = puzzle.question(r)
                val bumpers = q.bumpers.joinToString(",") { """{"cx":${num(it.cx)},"cy":${num(it.cy)},"degrees":${it.degrees}}""" }
                val path = q.path.joinToString(",") { "[${num(it.x)},${num(it.y)}]" }
                val bars = q.barBounces.joinToString(",")
                """{"launchY":${num(q.launchY)},"angle":${num(q.angle)},"answer":${q.answer},"bumperHits":${q.bumperHits},"bounces":${q.bounces},"bumpers":[$bumpers],"path":[$path],"barBounces":[$bars]}"""
            }
            """{"seed":$seed,"level":3,"holes":${puzzle.holes},"rounds":${puzzle.rounds},"best":${ExitState.POINTS_PER_BOX * puzzle.rounds},"pointsPerBox":${ExitState.POINTS_PER_BOX},"boxLength":${ExitPuzzle.BOX_LENGTH},"bumperLength":${com.mehmtcan.brainscroll.game.exitpath.ExitBumper.LENGTH},"boxes":[$boxes]}"""
        }
        File(dir, "exitpath.json").writeText("[\n$runs\n]\n")
    }


    private fun wordList(language: Language): WordList {
        val code = language.name.lowercase()
        fun read(kind: String) = WordList.parseLines(File("src/commonMain/composeResources/files/words/${code}_$kind.txt").readText())
        return WordList(language, 5, read("valid"), read("answers"))
    }

    /** One board of letter swap as the reel plays it: the board after every swap of a shortest solution, with the colours the app shows. */
    private fun swapJson(language: Language, level: Int, seed: Int, puzzle: LetterSwapPuzzle): String {
        val solution = puzzle.solutionBoard
        var letters = LetterSwapPuzzle.board(puzzle.start)
        fun state(l: CharArray): String {
            val c = LetterSwapColors.of(l, solution)
            val colors = CharArray(LetterSwapGrid.CELLS) { cell ->
                if (!LetterSwapGrid.exists(cell)) '-' else if (cell in LetterSwapGrid.locked) 'G' else when (c[cell]) { LetterSwapColor.Correct -> 'G'; LetterSwapColor.Present -> 'Y'; else -> 'A' }
            }.concatToString()
            return """{"letters":"${l.concatToString()}","colors":"$colors"}"""
        }
        val states = ArrayList<String>(); val swaps = ArrayList<String>()
        states += state(letters)
        while (true) {
            val hint = LetterSwapSolver.hint(letters, solution) ?: break
            val next = letters.copyOf(); next[hint.from] = letters[hint.to]; next[hint.to] = letters[hint.from]
            letters = next; states += state(letters); swaps += "[${hint.from},${hint.to}]"
        }
        check(swaps.size == puzzle.par) { "replay ${swaps.size} != par ${puzzle.par}" }
        return """{"lang":"${language.name.lowercase()}","level":$level,"seed":$seed,"par":${puzzle.par},"words":[${puzzle.solutionWords.joinToString(",") { "\"$it\"" }}],"solution":"${puzzle.solution}","start":"${puzzle.start}","swaps":[${swaps.joinToString(",")}],"states":[${states.joinToString(",")}]}"""
    }

    /** Letter swap boards: `LS_LANGS` (en,tr), `LS_LEVELS` (0 easy, 1 medium, 2 hard), `LS_SEEDS` (comma list) or `LS_SCAN=<n>` seeds 1..n written as a text list (seed, par, words). */
    @Test
    fun letterSwap() {
        if (!enabled()) return
        dir.mkdirs()
        val langs = (System.getenv("LS_LANGS") ?: "en,tr").split(',').map { Language.valueOf(it.uppercase()) }
        val levels = (System.getenv("LS_LEVELS") ?: "0,1").split(',').map { it.toInt() }
        val scan = System.getenv("LS_SCAN")?.toInt()
        val seeds = System.getenv("LS_SEEDS")?.split(',')?.map { it.toInt() }
        val lines = ArrayList<String>(); val json = ArrayList<String>()
        for (language in langs) {
            val list = wordList(language)
            for (level in levels) for (seed in (if (scan != null) (1..scan).toList() else seeds ?: emptyList())) {
                val puzzle = LetterSwapGenerator.generate(seed, list, Difficulty.entries[level])
                if (scan != null) lines += "${language.name.lowercase()} $level $seed ${puzzle.par} ${puzzle.solutionWords.joinToString(" ")}"
                else json += swapJson(language, level, seed, puzzle)
            }
        }
        if (scan != null) File(dir, "letterswap-scan.txt").writeText(lines.joinToString("\n"))
        else File(dir, System.getenv("LS_OUT") ?: "letterswap.json").writeText("[\n" + json.joinToString(",\n") + "\n]\n")
    }

    private fun ladderList(language: Language): WordList {
        val code = language.name.lowercase()
        fun read(kind: String) = WordList.parseLines(File("src/commonMain/composeResources/files/words/${code}_$kind.txt").readText())
        val ladder = File("src/commonMain/composeResources/files/words/${code}_ladder.txt")
        return WordList(language, 5, read("valid"), read("answers"), if (ladder.isFile) WordList.parseLines(ladder.readText()) else emptyList())
    }

    /**
     * Word ladder: `WL_LANGS` (en,tr), `WL_LEVELS` (0 easy, 1 medium, 2 hard), `WL_SEEDS` (comma list) or `WL_SCAN=<n>` (seeds 1..n as a text list). Of all the shortest chains of a ladder the one with the most
     * common words (answers of the language) is dumped, with how many shortest chains there are.
     */
    @Test
    fun wordLadder() {
        if (!enabled()) return
        dir.mkdirs()
        val langs = (System.getenv("WL_LANGS") ?: "en,tr").split(',').map { Language.valueOf(it.uppercase()) }
        val levels = (System.getenv("WL_LEVELS") ?: "1").split(',').map { it.toInt() }
        val scan = System.getenv("WL_SCAN")?.toInt()
        val seeds = System.getenv("WL_SEEDS")?.split(',')?.map { it.toInt() }
        val lines = ArrayList<String>(); val json = ArrayList<String>()
        for (language in langs) {
            val list = ladderList(language)
            val graph = WordLadderGraph.of(list)
            val common = list.answers.toSet()
            for (level in levels) for (seed in (if (scan != null) (1..scan).toList() else seeds ?: emptyList())) {
                val puzzle = WordLadderGenerator.generate(seed, list, Difficulty.entries[level])
                val fromStart = graph.distances(puzzle.start); val fromTarget = graph.distances(puzzle.target)
                val chains = ArrayList<List<String>>()
                fun walk(chain: List<String>) {
                    val last = chain.last()
                    if (last == puzzle.target) { chains += chain; return }
                    for (next in graph.neighbours(last)) if (fromStart[next] == chain.size && fromTarget[next] == puzzle.par - chain.size) walk(chain + next)
                }
                walk(listOf(puzzle.start))
                val best = chains.maxByOrNull { c -> c.count { it in common } }!!
                val allCommon = best.all { it in common }
                if (scan != null) lines += "${language.name.lowercase()} $level $seed ${puzzle.par} ${chains.size} ${if (allCommon) "C" else "-"} ${best.joinToString(" ")}"
                else json += """{"lang":"${language.name.lowercase()}","level":$level,"seed":$seed,"par":${puzzle.par},"chains":${chains.size},"start":"${puzzle.start}","target":"${puzzle.target}","path":[${best.joinToString(",") { "\"$it\"" }}]}"""
            }
        }
        if (scan != null) File(dir, "wordladder-scan.txt").writeText(lines.joinToString("\n"))
        else File(dir, System.getenv("WL_OUT") ?: "wordladder.json").writeText("[\n" + json.joinToString(",\n") + "\n]\n")
    }

    /** Word hunt: `WH_LANGS`, `WH_LEVELS` (0 easy, 1 medium, 2 hard), `WH_SEEDS` or `WH_SCAN=<n>`. Dumps the grid and the path each word was laid on. */
    @Test
    fun wordHunt() {
        if (!enabled()) return
        dir.mkdirs()
        val langs = (System.getenv("WH_LANGS") ?: "en,tr").split(',').map { Language.valueOf(it.uppercase()) }
        val levels = (System.getenv("WH_LEVELS") ?: "1").split(',').map { it.toInt() }
        val scan = System.getenv("WH_SCAN")?.toInt()
        val seeds = System.getenv("WH_SEEDS")?.split(',')?.map { it.toInt() }
        val lines = ArrayList<String>(); val json = ArrayList<String>()
        for (language in langs) for (level in levels) for (seed in (if (scan != null) (1..scan).toList() else seeds ?: emptyList())) {
            val puzzle = WordHuntGenerator.generate(seed, language, Difficulty.entries[level])
            val letters = puzzle.layout.letters
            puzzle.words.forEachIndexed { i, w -> check(puzzle.layout.paths[i].joinToString("") { letters[it].toString() } == w) { "path of $w" } }
            if (scan != null) lines += "${language.name.lowercase()} $level $seed ${puzzle.rows}x${puzzle.cols} ${puzzle.words.size} ${puzzle.title.replace(' ', '_')} ${puzzle.words.joinToString(" ")}"
            else json += """{"lang":"${language.name.lowercase()}","level":$level,"seed":$seed,"title":"${puzzle.title}","rows":${puzzle.rows},"cols":${puzzle.cols},"letters":"$letters","words":[${puzzle.words.indices.joinToString(",") { """{"word":"${puzzle.words[it]}","path":[${puzzle.layout.paths[it].joinToString(",")}]}""" }}]}"""
        }
        if (scan != null) File(dir, "wordhunt-scan.txt").writeText(lines.joinToString("\n"))
        else File(dir, System.getenv("WH_OUT") ?: "wordhunt.json").writeText("[\n" + json.joinToString(",\n") + "\n]\n")
    }

    /** Angle sense: `AN_LEVELS` (1 easy, 2 medium, 3 hard), `AN_SEEDS` or `AN_SCAN=<n>`. Dumps the five angles of a run (degrees, turns, side). */
    @Test
    fun angleSense() {
        if (!enabled()) return
        dir.mkdirs()
        val levels = (System.getenv("AN_LEVELS") ?: "2").split(',').map { it.toInt() }
        val scan = System.getenv("AN_SCAN")?.toInt()
        val seeds = System.getenv("AN_SEEDS")?.split(',')?.map { it.toInt() }
        val lines = ArrayList<String>(); val json = ArrayList<String>()
        for (level in levels) for (seed in (if (scan != null) (0 until scan).toList() else seeds ?: emptyList())) {
            val puzzle = AnglePuzzle(level, seed)
            val qs = (0 until puzzle.rounds).map { puzzle.question(it) }
            if (scan != null) lines += "$level $seed ${qs.joinToString(" ") { it.degrees.toString() }}"
            else json += """{"level":$level,"seed":$seed,"showMs":${puzzle.shape.showMs},"forgive":${puzzle.shape.forgiveDegrees},"questions":[${qs.joinToString(",") { """{"degrees":${it.degrees},"targetTurn":${it.targetTurn},"answerTurn":${it.answerTurn},"mirrored":${it.mirrored}}""" }}]}"""
        }
        if (scan != null) File(dir, "anglesense-scan.txt").writeText(lines.joinToString("\n"))
        else File(dir, System.getenv("AN_OUT") ?: "anglesense.json").writeText("[\n" + json.joinToString(",\n") + "\n]\n")
    }

    /** Fill ratio: `FR_LEVELS` (1 easy, 2 medium, 3 hard), `FR_SEEDS` or `FR_SCAN=<n>`. Dumps the five pictures of a run (kind, real percent, grid cells). */
    @Test
    fun fillRatio() {
        if (!enabled()) return
        dir.mkdirs()
        val levels = (System.getenv("FR_LEVELS") ?: "2").split(',').map { it.toInt() }
        val scan = System.getenv("FR_SCAN")?.toInt()
        val seeds = System.getenv("FR_SEEDS")?.split(',')?.map { it.toInt() }
        val lines = ArrayList<String>(); val json = ArrayList<String>()
        for (level in levels) for (seed in (if (scan != null) (0 until scan).toList() else seeds ?: emptyList())) {
            val puzzle = FillPuzzle(level, seed)
            val qs = (0 until puzzle.rounds).map { puzzle.question(it) }
            if (scan != null) lines += "$level $seed ${qs.joinToString(" ") { "${it.kind.name[0]}${it.percent}" }}"
            else json += """{"level":$level,"seed":$seed,"forgive":${puzzle.shape.forgivePoints},"questions":[${qs.joinToString(",") { """{"kind":"${it.kind.name.lowercase()}","percent":${it.percent},"cells":[${it.cells.sorted().joinToString(",")}]}""" }}]}"""
        }
        if (scan != null) File(dir, "fillratio-scan.txt").writeText(lines.joinToString("\n"))
        else File(dir, System.getenv("FR_OUT") ?: "fillratio.json").writeText("[\n" + json.joinToString(",\n") + "\n]\n")
    }

    /** Dot count: `DC_LEVELS` (1 easy, 2 medium, 3 hard), `DC_SEEDS` or `DC_SCAN=<n>`. Dumps the five pictures of a run (the number and the place of every dot, 0..1000). */
    @Test
    fun dotCount() {
        if (!enabled()) return
        dir.mkdirs()
        val levels = (System.getenv("DC_LEVELS") ?: "2").split(',').map { it.toInt() }
        val scan = System.getenv("DC_SCAN")?.toInt()
        val seeds = System.getenv("DC_SEEDS")?.split(',')?.map { it.toInt() }
        val lines = ArrayList<String>(); val json = ArrayList<String>()
        for (level in levels) for (seed in (if (scan != null) (0 until scan).toList() else seeds ?: emptyList())) {
            val puzzle = DotPuzzle(level, seed)
            val qs = (0 until puzzle.rounds).map { puzzle.question(it) }
            if (scan != null) lines += "$level $seed ${qs.joinToString(" ") { it.count.toString() }}"
            else json += """{"level":$level,"seed":$seed,"showMs":${puzzle.shape.showMs},"forgive":${puzzle.shape.forgivePercent},"questions":[${qs.joinToString(",") { """{"count":${it.count},"dots":[${it.dots.joinToString(",") { d -> "[${d.x},${d.y}]" }}]}""" }}]}"""
        }
        if (scan != null) File(dir, "dotcount-scan.txt").writeText(lines.joinToString("\n"))
        else File(dir, System.getenv("DC_OUT") ?: "dotcount.json").writeText("[\n" + json.joinToString(",\n") + "\n]\n")
    }

    private fun world(): WorldMap {
        val base = File("src/commonMain/composeResources/files/map")
        return WorldMap.parse(File(base, "world.txt").readText(), File(base, "capitals.txt").readText())
    }

    /**
     * Find the country: Medium (2) and Hard (3), seeds 1..[FIND_SEEDS]; each seed is a run of 5 questions. The map is drawn in a [MAP_W] x [MAP_H]
     * pixel area (the scene's map area, dp = px of the 360 x 640 scene). Every country that touches the area is dumped as screen rings (points
     * closer than half a pixel dropped), with the point the app's own tests tap to hit the target.
     */
    @Test
    fun findCountry() {
        if (!enabled()) return
        dir.mkdirs()
        val map = world()
        val runs = ArrayList<String>()
        val seeds = System.getenv("FIND_SEED_LIST")?.split(',')?.map { it.trim().toInt() } ?: (1..FIND_SEEDS).toList()
        val levels = System.getenv("FIND_LEVELS")?.split(',')?.map { it.trim().toInt() } ?: listOf(2, 3)
        for (level in levels) for (seed in seeds) {
            val puzzle = FindPuzzle(level, seed, map)
            val questions = (0 until puzzle.rounds).joinToString(",") { r ->
                val q = puzzle.question(r)
                val view = MapView(q.window, MAP_W, MAP_H)
                val shapes = ArrayList<String>()
                for (c in map.countries) {
                    val rings = ArrayList<String>()
                    var minX = 1e9f; var minY = 1e9f; var maxX = -1e9f; var maxY = -1e9f
                    for (polygon in c.polygons) {
                        val screen = view.screenRings(polygon) ?: continue
                        for (ring in screen) {
                            val pts = ArrayList<String>()
                            var lx = -1e9f; var ly = -1e9f
                            var i = 0
                            while (i < ring.size) {
                                val x = ring[i]; val y = ring[i + 1]
                                minX = minOf(minX, x); maxX = maxOf(maxX, x); minY = minOf(minY, y); maxY = maxOf(maxY, y)
                                if (Math.abs(x - lx) + Math.abs(y - ly) >= 0.5f || i == ring.size - 2) { pts += "${num(x.toDouble())},${num(y.toDouble())}"; lx = x; ly = y }
                                i += 2
                            }
                            rings += "\"" + pts.joinToString(" ") + "\""
                        }
                    }
                    if (rings.isNotEmpty() && maxX >= 0f && minX <= MAP_W && maxY >= 0f && minY <= MAP_H) shapes += """{"id":"${c.id}","rings":[${rings.joinToString(",")}]}"""
                }
                val tap = view.interiorPoint(q.country)
                """{"id":"${q.country.id}","en":"${q.country.name(Language.EN)}","tr":"${q.country.name(Language.TR)}","areaKm2":${q.country.areaKm2},"tap":${if (tap == null) "null" else "[${num(tap.first.toDouble())},${num(tap.second.toDouble())}]"},"shapes":[${shapes.joinToString(",")}]}"""
            }
            runs += """{"seed":$seed,"level":$level,"rounds":${puzzle.rounds},"best":${100 * puzzle.rounds},"mapW":${MAP_W.toInt()},"mapH":${MAP_H.toInt()},"questions":[$questions]}"""
        }
        File(dir, "findcountry.json").writeText("[\n${runs.joinToString(",\n")}\n]\n")
    }

    /**
     * Find the country, Medium level: lists the seeds whose 5 questions are all countries that share a border with another one (so none of them
     * is the lone island of its window, which gives the answer away before the tap). Writes `tools/reels/data/findcountry-scan.txt`.
     */
    @Test
    fun findCountryScan() {
        if (!enabled() || System.getenv("FIND_SCAN") != "1") return
        dir.mkdirs()
        val map = world()
        val owner = HashMap<Long, MutableSet<String>>()
        for (c in map.countries) for (p in c.polygons) for (ring in p.rings.take(1)) {
            var i = 0
            while (i < ring.size) {
                val key = Math.round(ring[i] * 50.0).toLong() * 100_000L + Math.round(ring[i + 1] * 50.0)
                owner.getOrPut(key) { HashSet() } += c.id
                i += 2
            }
        }
        val neighbours = HashMap<String, MutableSet<String>>()
        for (ids in owner.values) if (ids.size > 1) for (a in ids) neighbours.getOrPut(a) { HashSet() }.addAll(ids - a)
        val lines = ArrayList<String>()
        for (seed in 1..SCAN_SEEDS) {
            val puzzle = FindPuzzle(2, seed, map)
            val qs = (0 until puzzle.rounds).map { puzzle.question(it).country }
            if (qs.all { (neighbours[it.id]?.size ?: 0) >= 2 } && qs.map { it.id }.toSet().size == qs.size)
                lines += "$seed " + qs.joinToString(", ") { it.name(Language.EN) }
        }
        File(dir, "findcountry-scan.txt").writeText(lines.joinToString("\n") + "\n")
    }

    /** Which country: the questions of seeds [FIND_SEED_LIST] (default 1..12) at the levels [FIND_LEVELS], with the country's outline in the shape panel (328 x 240) as the page draws it. */
    @Test
    fun whichCountry() {
        if (!enabled()) return
        dir.mkdirs()
        val map = world()
        val seeds = System.getenv("FIND_SEED_LIST")?.split(',')?.map { it.trim().toInt() } ?: (1..FIND_SEEDS).toList()
        val levels = System.getenv("FIND_LEVELS")?.split(',')?.map { it.trim().toInt() } ?: listOf(2, 3)
        val w = WHICH_W; val h = WHICH_H
        val capital = System.getenv("WHICH_CAPITAL") == "1"
        fun label(c: com.mehmtcan.brainscroll.game.map.MapCountry, l: Language) = if (capital) c.capital(l) ?: c.name(l) else c.name(l)
        val runs = ArrayList<String>()
        for (level in levels) for (seed in seeds) {
            val puzzle = WhichPuzzle(level, seed, map, capital)
            val questions = (0 until puzzle.rounds).joinToString(",") { r ->
                val q = puzzle.question(r)
                val view = MapView(q.window, w * 0.86f, h * 0.86f)
                val rings = ArrayList<String>()
                for (polygon in q.country.polygons) {
                    val screen = view.screenRings(polygon) ?: continue
                    for (ring in screen) {
                        val pts = ArrayList<String>()
                        var lx = -1e9f; var ly = -1e9f
                        var i = 0
                        while (i < ring.size) {
                            val x = ring[i] + w * 0.07f; val y = ring[i + 1] + h * 0.07f
                            if (Math.abs(x - lx) + Math.abs(y - ly) >= 0.4f || i == ring.size - 2) { pts += "${num(x.toDouble())},${num(y.toDouble())}"; lx = x; ly = y }
                            i += 2
                        }
                        rings += "\"" + pts.joinToString(" ") + "\""
                    }
                }
                val options = q.options.joinToString(",") { """{"id":"${it.id}","en":"${label(it, Language.EN)}","tr":"${label(it, Language.TR)}","areaKm2":${it.areaKm2}}""" }
                """{"id":"${q.country.id}","en":"${q.country.name(Language.EN)}","tr":"${q.country.name(Language.TR)}","areaKm2":${q.country.areaKm2},"options":[$options],"rings":[${rings.joinToString(",")}]}"""
            }
            runs += """{"seed":$seed,"level":$level,"rounds":${puzzle.rounds},"best":${100 * puzzle.rounds},"panelW":${w.toInt()},"panelH":${h.toInt()},"questions":[$questions]}"""
        }
        File(dir, if (capital) "whichcapital.json" else "whichcountry.json").writeText("[\n${runs.joinToString(",\n")}\n]\n")
    }

    /** Which country: every seed 1..[SCAN_SEEDS] as a line of the countries asked, at levels 2 and 3 (`whichcountry-scan.txt`), to pick runs whose shapes are well known. */
    @Test
    fun whichCountryScan() {
        if (!enabled() || System.getenv("FIND_SCAN") != "1") return
        dir.mkdirs()
        val map = world()
        val lines = ArrayList<String>()
        val capital = System.getenv("WHICH_CAPITAL") == "1"
        for (level in 2..3) for (seed in 1..SCAN_SEEDS) {
            val puzzle = WhichPuzzle(level, seed, map, capital)
            lines += "$level $seed " + (0 until puzzle.rounds).joinToString(", ") { puzzle.question(it).country.name(Language.EN) }
        }
        File(dir, if (capital) "whichcapital-scan.txt" else "whichcountry-scan.txt").writeText(lines.joinToString("\n") + "\n")
    }

    private companion object {
        const val WHICH_W = 328f
        const val WHICH_H = 240f
        const val SCAN_SEEDS = 20000
        const val EXIT_SEEDS = 12
        const val FIND_SEEDS = 12
        const val MAP_W = 328f
        const val MAP_H = 340f
    }
}
