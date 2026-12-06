package com.mehmtcan.brainscroll.game.map

import brainscroll.shared.generated.resources.Res

/**
 * Reads the bundled world map (`composeResources/files/map/world.txt`, built by `tools/maps/build_world.py`, and the capitals `capitals.txt` of `tools/maps/build_capitals.py`).
 * `suspend` because resource reads are asynchronous on some platforms; call it from a coroutine.
 */
suspend fun loadWorldMap(): WorldMap =
    WorldMap.parse(Res.readBytes("files/map/world.txt").decodeToString(), Res.readBytes("files/map/capitals.txt").decodeToString())

/** The map read once and kept: the how-to card shows it without reading and parsing the file again for every card. */
object WorldMapCache {
    private var map: WorldMap? = null

    suspend fun get(): WorldMap = map ?: loadWorldMap().also { map = it }
}
