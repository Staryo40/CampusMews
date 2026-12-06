package com.staryo.campusmews.common.ui.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import campusmews.app.shared.generated.resources.Res
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import org.jetbrains.compose.resources.MissingResourceException
import org.jetbrains.compose.resources.decodeToImageBitmap

const val TILE_PIXELS = 512

// the most tiles kept decoded at once; the far level's (either copy) are always kept for the fallback
private const val CACHE_TILES = 160

// one zoom level of the base map, cut into tiles by Design/style/map_tiles/render_tiles.py
class MapLevel(
    val name: String,
    val dpPerMetre: Float,
    val density: Int,
    val columns: Int,
    val rows: Int,
) {
    // how many metres one full tile covers
    val tileMetres: Float get() = TILE_PIXELS / (density * dpPerMetre)

    // the label-free copy goes under the zone borders, which bring their own names
    fun folder(bare: Boolean): String = if (bare) "${name}_bare" else name
}

object MapLevels {
    val Far = MapLevel("far", 0.5f, 3, 5, 6)
    val Mid = MapLevel("mid", 1f, 2, 7, 8)
    val Near = MapLevel("near", 2f, 2, 13, 15)

    // the level drawn at a zoom, so its pixels are never stretched much
    fun forScale(dpPerMetre: Float): MapLevel =
        when {
            dpPerMetre < 0.75f -> Far
            dpPerMetre < 1.5f -> Mid
            else -> Near
        }
}

data class TileKey(
    val level: String,
    val row: Int,
    val column: Int,
) {
    val path: String get() = "files/map/$level/${row}_$column.webp"
}

// decoded tiles, loaded as they come into view and dropped (oldest first) past the cache size
class TileCache {
    private val tiles = mutableStateMapOf<TileKey, ImageBitmap>()
    private val order = ArrayDeque<TileKey>()

    operator fun get(key: TileKey): ImageBitmap? = tiles[key]

    suspend fun load(keys: List<TileKey>) {
        for (key in keys) {
            if (key in tiles) continue
            val tile =
                try {
                    withContext(Dispatchers.Default) { Res.readBytes(key.path).decodeToImageBitmap() }
                } catch (_: MissingResourceException) {
                    continue
                }
            if (key !in tiles) {
                tiles[key] = tile
                order.addLast(key)
            }
            yield()
        }
        while (order.size > CACHE_TILES) {
            val oldest = order.firstOrNull { !it.level.startsWith(MapLevels.Far.name) } ?: break
            order.remove(oldest)
            tiles.remove(oldest)
        }
    }
}

// the far level is loaded whole up front, in the copy being shown
@Composable
fun rememberTileCache(bare: Boolean): TileCache {
    val cache = remember { TileCache() }

    LaunchedEffect(cache, bare) { cache.load(allTiles(MapLevels.Far, bare)) }
    return cache
}

fun allTiles(
    level: MapLevel,
    bare: Boolean,
): List<TileKey> = (0..<level.rows).flatMap { row -> (0..<level.columns).map { TileKey(level.folder(bare), row, it) } }
