package com.cike.space.campus

import com.pico.spatial.core.math.Vector3
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min

internal data class CampusRenderLayer(
    val name: String,
    val vertices: List<Vector3>,
    val triangles: List<Int>,
    val color: Int,
)

/** Converts the CIKE campus GeoJSON into one lightweight mesh per visual layer plus building hit regions. */
internal object CampusMapParser {
    private data class GeoPoint(val longitude: Double, val latitude: Double)
    private data class Bounds(var west: Double = Double.POSITIVE_INFINITY, var south: Double = Double.POSITIVE_INFINITY,
                              var east: Double = Double.NEGATIVE_INFINITY, var north: Double = Double.NEGATIVE_INFINITY) {
        fun include(point: GeoPoint) {
            west = min(west, point.longitude); east = max(east, point.longitude)
            south = min(south, point.latitude); north = max(north, point.latitude)
        }
        fun valid() = west.isFinite() && south.isFinite() && east > west && north > south
    }
    private class LayerBuilder(val name: String, val color: Int) {
        val vertices = mutableListOf<Vector3>()
        val indices = mutableListOf<Int>()
        fun addPolygon(points: List<Vector3>, triangles: List<Int>) {
            if (points.size < 3 || triangles.isEmpty()) return
            val offset = vertices.size
            vertices.addAll(points)
            triangles.forEach { indices += offset + it }
        }
        fun addRoad(points: List<Vector3>, width: Float) {
            for (i in 0 until points.lastIndex) {
                val a = points[i]; val b = points[i + 1]
                val dx = b.x - a.x; val dz = b.z - a.z
                val length = kotlin.math.hypot(dx, dz)
                if (length < 0.0001f) continue
                val nx = -dz / length * width * 0.5f
                val nz = dx / length * width * 0.5f
                val base = vertices.size
                vertices += Vector3(a.x + nx, 0.006f, a.z + nz)
                vertices += Vector3(b.x + nx, 0.006f, b.z + nz)
                vertices += Vector3(b.x - nx, 0.006f, b.z - nz)
                vertices += Vector3(a.x - nx, 0.006f, a.z - nz)
                // Clockwise in X/Z yields an upward-facing surface in the PICO right-handed frame.
                indices += listOf(base, base + 1, base + 2, base, base + 2, base + 3)
            }
        }
    }

    fun parse(campus: CampusOption, geoJson: String): CampusMap {
        val root = JSONObject(geoJson)
        require(root.optString("type") == "FeatureCollection")
        val features = root.getJSONArray("features")
        val bounds = campus.bbox?.takeIf { it.size == 4 }?.let { Bounds(it[0], it[1], it[2], it[3]) } ?: Bounds()
        if (!bounds.valid()) collectBounds(features, bounds)
        require(bounds.valid()) { "Campus map has no usable geographic bounds" }
        val centerLat = (bounds.south + bounds.north) * 0.5
        val centerLon = (bounds.west + bounds.east) * 0.5
        val widthMeters = (bounds.east - bounds.west) * 111_320.0 * cos(Math.toRadians(centerLat)).coerceAtLeast(0.05)
        val depthMeters = (bounds.north - bounds.south) * 111_320.0
        val fit = (1.15 / max(widthMeters, depthMeters).coerceAtLeast(1.0)).toFloat()
        val width = (widthMeters * fit).toFloat()
        val depth = (depthMeters * fit).toFloat()
        fun local(point: GeoPoint, y: Float): Vector3 = Vector3(
            ((point.longitude - centerLon) * 111_320.0 * cos(Math.toRadians(centerLat)) * fit).toFloat(),
            y,
            ((centerLat - point.latitude) * 111_320.0 * fit).toFloat(),
        )

        val builders = linkedMapOf<String, LayerBuilder>()
        fun layer(name: String, color: Int): LayerBuilder = builders.getOrPut(name) { LayerBuilder(name, color) }
        val buildings = mutableListOf<CampusBuilding>()
        val background = layer("background", 0xFFF2F0EA.toInt())
        background.addPolygon(
            listOf(
                Vector3(-width / 2, -0.008f, -depth / 2), Vector3(-width / 2, -0.008f, depth / 2),
                Vector3(width / 2, -0.008f, depth / 2), Vector3(width / 2, -0.008f, -depth / 2),
            ), listOf(0, 1, 2, 0, 2, 3),
        )

        for (i in 0 until features.length()) {
            val feature = features.optJSONObject(i) ?: continue
            val properties = feature.optJSONObject("properties") ?: JSONObject()
            val layerName = properties.optString("layer", "")
            val geometry = feature.optJSONObject("geometry") ?: continue
            val type = geometry.optString("type")
            val coordinates = geometry.optJSONArray("coordinates") ?: continue
            when (type) {
                "Polygon" -> addPolygonFeature(coordinates, layerName, properties, ::local, ::layer, buildings)
                "MultiPolygon" -> for (j in 0 until coordinates.length()) {
                    coordinates.optJSONArray(j)?.let { addPolygonFeature(it, layerName, properties, ::local, ::layer, buildings) }
                }
                "LineString" -> if (layerName == "roads" || layerName == "boundary") {
                    val points = readLine(coordinates).map { local(it, 0.006f) }
                    layer(if (layerName == "boundary") "boundary" else "roads", if (layerName == "boundary") 0xFF827A6D.toInt() else 0xFFC8C0B4.toInt()).addRoad(points, if (layerName == "boundary") 0.0035f else 0.0022f)
                }
                "MultiLineString" -> if (layerName == "roads" || layerName == "boundary") {
                    for (j in 0 until coordinates.length()) {
                        val points = readLine(coordinates.optJSONArray(j) ?: JSONArray()).map { local(it, 0.006f) }
                        layer(if (layerName == "boundary") "boundary" else "roads", if (layerName == "boundary") 0xFF827A6D.toInt() else 0xFFC8C0B4.toInt()).addRoad(points, if (layerName == "boundary") 0.0035f else 0.0022f)
                    }
                }
            }
        }
        val ordered = listOf("background", "greenery", "water", "sports", "buildings", "roads", "boundary")
        val renderLayers = ordered.mapNotNull { builders[it] }.filter { it.vertices.isNotEmpty() && it.indices.isNotEmpty() }
            .map { CampusRenderLayer(it.name, it.vertices.toList(), it.indices.toList(), it.color) }
        return CampusMap(Vector3(width, 0.005f, depth), buildings, renderLayers)
    }

    private fun addPolygonFeature(
        rings: JSONArray,
        layerName: String,
        properties: JSONObject,
        local: (GeoPoint, Float) -> Vector3,
        layer: (String, Int) -> LayerBuilder,
        buildings: MutableList<CampusBuilding>,
    ) {
        val ring = rings.optJSONArray(0) ?: return // Inner rings are intentionally omitted from the first lightweight renderer.
        val geographic = readLine(ring).let { points -> if (points.size > 1 && points.first() == points.last()) points.dropLast(1) else points }
        if (geographic.size < 3) return
        val height = when (layerName) {
            "buildings" -> 0.012f
            "water" -> 0.001f
            "greenery" -> -0.002f
            "sports" -> 0.002f
            else -> 0f
        }
        val points = geographic.map { local(it, height) }
        val triangles = triangulateClockwise(points)
        if (triangles.isEmpty()) return
        val category = properties.optString("category", "building")
        val color = when (layerName) {
            "buildings" -> when (category) {
                "teaching", "college_department" -> 0xFFC9B792.toInt()
                "research_lab" -> 0xFFC6C9B7.toInt()
                "library", "culture_venue" -> 0xFFC7C0DA.toInt()
                "sports" -> 0xFFB8C9A4.toInt()
                "dining" -> 0xFFD7B69A.toInt()
                "dormitory", "residential_guest" -> 0xFFD7C8BC.toInt()
                "medical", "health_service" -> 0xFFD8B7B5.toInt()
                "administration" -> 0xFFCBD1D5.toInt()
                else -> 0xFFD7D1C5.toInt()
            }
            "greenery" -> 0xFFD9E2CB.toInt()
            "water" -> 0xFFB8DBEA.toInt()
            "sports" -> 0xFFB8C9A4.toInt()
            else -> 0xFFD7D1C5.toInt()
        }
        val group = when (layerName) {
            "buildings" -> "buildings"
            "greenery", "water", "sports" -> layerName
            else -> return
        }
        layer(group, color).addPolygon(points, triangles)
        if (layerName == "buildings") {
            val name = properties.optString("name", "").trim()
            if (name.isNotEmpty()) buildings += CampusBuilding(name, points, triangles)
        }
    }

    private fun readLine(array: JSONArray): List<GeoPoint> = List(array.length()) { i ->
        val point = array.getJSONArray(i)
        GeoPoint(point.getDouble(0), point.getDouble(1))
    }

    private fun collectBounds(features: JSONArray, bounds: Bounds) {
        fun visit(value: Any?) {
            when (value) {
                is JSONArray -> {
                    if (value.length() >= 2 && value.opt(0) is Number && value.opt(1) is Number) {
                        bounds.include(GeoPoint(value.getDouble(0), value.getDouble(1)))
                    } else for (i in 0 until value.length()) visit(value.opt(i))
                }
            }
        }
        for (i in 0 until features.length()) {
            val geometry = features.optJSONObject(i)?.optJSONObject("geometry") ?: continue
            visit(geometry.opt("coordinates"))
        }
    }

    private fun triangulateClockwise(points: List<Vector3>): List<Int> {
        if (points.size < 3) return emptyList()
        val area = points.indices.sumOf { i ->
            val a = points[i]; val b = points[(i + 1) % points.size]
            (a.x.toDouble() * b.z - b.x.toDouble() * a.z)
        }
        val order = if (area < 0.0) points.indices.toMutableList() else points.indices.reversed().toMutableList()
        val triangles = mutableListOf<Int>()
        var guard = 0
        while (order.size > 2 && guard++ < points.size * points.size) {
            var clipped = false
            for (i in order.indices) {
                val prev = order[(i - 1 + order.size) % order.size]
                val current = order[i]
                val next = order[(i + 1) % order.size]
                val a = points[prev]; val b = points[current]; val c = points[next]
                if (cross(a, b, c) >= -1e-9f) continue
                val contains = order.any { candidate ->
                    candidate != prev && candidate != current && candidate != next && insideTriangle(points[candidate], a, b, c)
                }
                if (contains) continue
                triangles += prev; triangles += current; triangles += next
                order.removeAt(i)
                clipped = true
                break
            }
            if (!clipped) break
        }
        if (order.size == 3) triangles.addAll(order)
        if (triangles.isEmpty() && points.size >= 3) {
            for (i in 1 until points.lastIndex) {
                if (area < 0.0) { triangles += 0; triangles += i; triangles += i + 1 }
                else { triangles += 0; triangles += i + 1; triangles += i }
            }
        }
        return triangles
    }

    private fun cross(a: Vector3, b: Vector3, c: Vector3): Float =
        (b.x - a.x) * (c.z - a.z) - (b.z - a.z) * (c.x - a.x)

    private fun insideTriangle(p: Vector3, a: Vector3, b: Vector3, c: Vector3): Boolean {
        val ab = cross(a, b, p); val bc = cross(b, c, p); val ca = cross(c, a, p)
        return ab <= 1e-7f && bc <= 1e-7f && ca <= 1e-7f
    }
}
