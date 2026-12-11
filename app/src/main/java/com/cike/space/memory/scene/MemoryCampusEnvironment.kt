package com.cike.space.memory.scene

import android.content.Context
import android.util.Log
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.math.Vector3

internal data class CampusLocalPoint(val x: Float, val z: Float)

/** WGS84 -> the metric X-east/Y-up/Z-south coordinate system of Yanyuan V1. */
internal object MemoryCampusCoordinates {
    private const val ORIGIN_LONGITUDE = 116.304
    private const val ORIGIN_LATITUDE = 39.992
    private const val METERS_PER_LONGITUDE_DEGREE = 85403.82148988487
    private const val METERS_PER_LATITUDE_DEGREE = 111034.47884251377

    val defaultEntryPoint = CampusLocalPoint(0f, 0f)

    fun fromWgs84(latitude: Double, longitude: Double): CampusLocalPoint = CampusLocalPoint(
        x = ((longitude - ORIGIN_LONGITUDE) * METERS_PER_LONGITUDE_DEGREE).toFloat(),
        z = ((ORIGIN_LATITUDE - latitude) * METERS_PER_LATITUDE_DEGREE).toFloat(),
    )
}

/** Loads the PICO-safe single-far-LOD campus preview and restores its metric world transform. */
internal object MemoryCampusEnvironment {
    private const val TAG = "MemoryCampusEnvironment"
    private const val ASSET_URI = "asset://campus/yanyuan-v1-pico-runtime.glb"
    private const val ASSET_PATH = "campus/yanyuan-v1-pico-runtime.glb"
    private const val FLAT_ASSET_URI = "asset://campus/yanyuan-flat.glb"
    private const val FLAT_ASSET_PATH = "campus/yanyuan-flat.glb"

    // Inverse of the exact runtime scale/offset recorded in yanyuan-v1-pico-runtime.json.
    private const val SCALE_X = 0.0007074950844980776f
    private const val SCALE_Y = 0.0007102907984517515f
    private const val SCALE_Z = 0.0007102907984517515f
    private const val OFFSET_X = 0.0006042278255335987f
    private const val OFFSET_Z = -0.022871362045407295f

    fun isAvailable(context: Context): Boolean = runCatching {
        context.assets.open(ASSET_PATH).use { }
    }.onFailure { failure ->
        Log.w(TAG, "Bundled Yanyuan model is not readable at $ASSET_PATH", failure)
    }.isSuccess

    fun isFlatAvailable(context: Context): Boolean = runCatching {
        context.assets.open(FLAT_ASSET_PATH).use { }
    }.onFailure { failure ->
        Log.w(TAG, "Bundled Yanyuan flat map is not readable at $FLAT_ASSET_PATH", failure)
    }.isSuccess

    suspend fun loadFlat(context: Context): Entity? {
        if (!isFlatAvailable(context)) return null
        val model = Entity.loadSuspend(FLAT_ASSET_URI)
        Log.i(TAG, "Loaded Yanyuan 2D campus map from $FLAT_ASSET_URI")
        return Entity().apply {
            setName("YanyuanMemory2DMap")
            addChild(model)
        }
    }

    suspend fun load(context: Context): Entity? {
        if (!isAvailable(context)) return null
        val model = try {
            Entity.loadSuspend(ASSET_URI)
        } catch (failure: Exception) {
            Log.e(TAG, "PICO Entity loader failed for $ASSET_URI", failure)
            throw failure
        }
        Log.i(TAG, "Loaded PICO runtime campus model from $ASSET_URI")
        model.components[TransformComponent::class.java]?.apply {
            setScaleVector(Vector3(1f / SCALE_X, 1f / SCALE_Y, 1f / SCALE_Z))
            setPosition(Vector3(-OFFSET_X / SCALE_X, 0f, -OFFSET_Z / SCALE_Z))
        }
        return Entity().apply {
            setName("YanyuanMemoryEnvironment")
            addChild(model)
        }
    }

    fun focusTransform(point: CampusLocalPoint): Vector3 = Vector3(-point.x, 0f, -point.z)
}
