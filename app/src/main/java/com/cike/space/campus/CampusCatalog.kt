package com.cike.space.campus

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

internal data class CampusOption(
    val id: String,
    val name: String,
    val schoolId: String,
    val schoolName: String,
    val schoolShort: String,
    val mapAvailable: Boolean,
    val mapStatus: String,
    val sourceId: String,
    val centerLatitude: Double?,
    val centerLongitude: Double?,
    val bbox: List<Double>?,
) {
    val displayName: String get() = "$schoolShort · $name"
}

internal data class SchoolOption(
    val id: String,
    val name: String,
    val short: String,
    val defaultCampus: String,
    val campuses: List<CampusOption>,
)

internal data class CampusCatalog(val schools: List<SchoolOption>) {
    val campuses: List<CampusOption> get() = schools.flatMap { it.campuses }
    fun campus(id: String): CampusOption? = campuses.firstOrNull { it.id == id }
    fun defaultCampus(): CampusOption = campus("yanyuan") ?: campuses.firstOrNull { it.mapAvailable }
        ?: error("No available campus in catalog")

    companion object {
        fun fromAsset(context: Context): CampusCatalog {
            val json = context.assets.open("campus/campus-catalog.json").bufferedReader().use { it.readText() }
            return fromJson(JSONObject(json))
        }

        fun fromJson(root: JSONObject): CampusCatalog {
            require(root.getInt("schemaVersion") == 1)
            val schoolRows = root.getJSONArray("schools")
            val schools = List(schoolRows.length()) { i ->
                val row = schoolRows.getJSONObject(i)
                val schoolId = row.getString("id")
                val schoolName = row.getString("name")
                val schoolShort = row.optString("short", schoolName)
                val campusRows = row.getJSONArray("campuses")
                val campuses = List(campusRows.length()) { j ->
                    val campus = campusRows.getJSONObject(j)
                    val center = campus.optJSONObject("center")
                    val bboxArray = campus.optJSONArray("bbox")
                    CampusOption(
                        id = campus.getString("id"),
                        name = campus.getString("name"),
                        schoolId = schoolId,
                        schoolName = schoolName,
                        schoolShort = schoolShort,
                        mapAvailable = campus.optBoolean("mapAvailable", campus.optString("mapStatus") == "available"),
                        mapStatus = campus.optString("mapStatus", "prototype"),
                        sourceId = campus.optString("sourceId", campus.getString("id")),
                        centerLatitude = center?.takeIf { it.has("latitude") }?.optDouble("latitude"),
                        centerLongitude = center?.takeIf { it.has("longitude") }?.optDouble("longitude"),
                        bbox = bboxArray?.let { a -> List(a.length()) { k -> a.getDouble(k) }?.takeIf { it.size == 4 } },
                    )
                }
                SchoolOption(
                    id = schoolId,
                    name = schoolName,
                    short = schoolShort,
                    defaultCampus = row.optString("defaultCampus", campuses.firstOrNull()?.id.orEmpty()),
                    campuses = campuses,
                )
            }
            return CampusCatalog(schools)
        }
    }
}
