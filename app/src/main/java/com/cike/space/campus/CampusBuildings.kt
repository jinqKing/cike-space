package com.cike.space.campus

import android.content.Context
import com.pico.spatial.core.math.Vector3
import org.json.JSONObject

internal data class CampusBuilding(
    val name: String,
    val outline: List<Vector3>,
    val triangles: List<Int>,
) {
    private val minX = outline.minOf { it.x }
    private val maxX = outline.maxOf { it.x }
    private val minZ = outline.minOf { it.z }
    private val maxZ = outline.maxOf { it.z }

    val anchor: Vector3
        get() = Vector3((minX + maxX) / 2, outline.first().y, (minZ + maxZ) / 2)

    fun contains(point: Vector3): Boolean {
        if (point.x < minX || point.x > maxX || point.z < minZ || point.z > maxZ) return false
        for (index in triangles.indices step 3) {
            val a = outline[triangles[index]]
            val b = outline[triangles[index + 1]]
            val c = outline[triangles[index + 2]]
            if (edge(a, b, point) <= 0 && edge(b, c, point) <= 0 && edge(c, a, point) <= 0) return true
        }
        return false
    }

    private fun edge(a: Vector3, b: Vector3, point: Vector3): Float =
        (b.x - a.x) * (point.z - a.z) - (b.z - a.z) * (point.x - a.x)
}

internal data class CampusMap(val size: Vector3, val buildings: List<CampusBuilding>, val renderLayers: List<CampusRenderLayer> = emptyList()) {
    fun pick(point: Vector3): CampusBuilding? = buildings.lastOrNull { it.contains(point) }
}

internal fun readCampusMap(context: Context): CampusMap {
    val index = context.assets.open("campus/yanyuan-flat-buildings.json").bufferedReader().use {
        JSONObject(it.readText())
    }
    val size = Vector3(
        index.getDouble("width").toFloat(),
        index.getDouble("surface").toFloat(),
        index.getDouble("depth").toFloat(),
    )
    val records = index.getJSONArray("buildings")
    val buildings = List(records.length()) { i ->
        val record = records.getJSONObject(i)
        val vertices = record.getJSONArray("vertices")
        val indices = record.getJSONArray("indices")
        val outline = List(vertices.length()) { j ->
            val point = vertices.getJSONArray(j)
            Vector3(point.getDouble(0).toFloat(), size.y + 0.002f, point.getDouble(1).toFloat())
        }
        CampusBuilding(record.getString("name"), outline, List(indices.length(), indices::getInt))
    }
    return CampusMap(size, buildings)
}
