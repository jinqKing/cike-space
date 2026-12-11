package com.cike.space.campus

import android.content.res.AssetManager
import android.os.SystemClock
import android.util.Log
import androidx.compose.runtime.withFrameNanos
import com.pico.spatial.core.ecs.Entity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive

/** Packaged models for the main Yanyuan tabletop, in order of preference. */
internal class YanyuanTabletopModel(assets: AssetManager) {
    private val hasLegacyModel = LEGACY_FILE in assets.list("campus").orEmpty()
    private val hasTiledModel = assets.list(TILED_DIR).orEmpty().toSet()
        .containsAll(buildingTiles + TERRAIN_FILE)

    data class Loaded(
        val root: Entity,
        val is3d: Boolean,
        val terrain: Entity? = null,
    )

    suspend fun load(): Loaded {
        if (hasTiledModel) {
            val terrain = loadOptional("asset://$TILED_DIR/$TERRAIN_FILE")
            if (terrain != null) {
                val root = Entity().apply { addChild(terrain) }
                return Loaded(root, is3d = true, terrain = terrain)
            }
        }
        return loadFallback()
    }

    suspend fun attachBuildings(model: Loaded) {
        val terrain = model.terrain ?: return
        val buildings = Entity().also { model.root.addChild(it) }
        val started = SystemClock.elapsedRealtime()
        try {
            buildingTiles.forEachIndexed { index, file ->
                buildings.addChild(loadEntity("asset://$TILED_DIR/$file"))
                Log.i(TAG, "Yanyuan building tile ${index + 1}/${buildingTiles.size} attached: $file")
                // Present the attached tile before starting the next native import.
                withFrameNanos { }
                delay(150)
            }
            Log.i(TAG, "Yanyuan tabletop ready: ${buildingTiles.size} building tiles in ${SystemClock.elapsedRealtime() - started}ms")
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            Log.w(TAG, "Could not complete Yanyuan building tiles", failure)
            buildings.destroy(true)
            val fallback = try {
                loadFallback()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (fallbackFailure: Exception) {
                Log.e(TAG, "Could not load the Yanyuan fallback", fallbackFailure)
                return
            }
            if (!fallback.is3d) CampusHudLayer.placeMapBehindUi(fallback.root)
            model.root.addChild(fallback.root)
            terrain.destroy(true)
        }
    }

    private suspend fun loadFallback(): Loaded {
        if (hasLegacyModel) {
            val legacy = loadOptional("asset://campus/$LEGACY_FILE")
            if (legacy != null) return Loaded(legacy, is3d = true)
        }
        return Loaded(loadEntity("asset://campus/yanyuan-flat.glb"), is3d = false)
    }

    private suspend fun loadOptional(uri: String): Entity? = try {
        loadEntity(uri)
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (failure: Exception) {
        Log.w(TAG, "Could not load $uri", failure)
        null
    }

    private suspend fun loadEntity(uri: String): Entity {
        val entity = Entity.loadSuspend(uri)
        val coroutine = currentCoroutineContext()
        if (!coroutine.isActive) {
            entity.destroy(true)
            coroutine.ensureActive()
        }
        return entity
    }

    private companion object {
        const val TAG = "YanyuanTabletopModel"
        const val TILED_DIR = "campus/yanyuan-tabletop"
        const val TERRAIN_FILE = "environment.glb"
        const val LEGACY_FILE = "yanyuan-v1-pico-runtime.glb"

        val buildingTiles = listOf(
            "tile-01-x0-z2.glb",
            "tile-02-x1-z2.glb",
            "tile-03-x2-z2.glb",
            "tile-04-x0-z0.glb",
            "tile-05-x0-z1.glb",
            "tile-06-x1-z0.glb",
            "tile-07-x1-z1.glb",
            "tile-08-x2-z0.glb",
            "tile-09-x2-z1.glb",
        )
    }
}
