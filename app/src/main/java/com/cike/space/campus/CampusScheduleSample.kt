package com.cike.space.campus

import android.content.Context
import android.util.Log
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeParseException

/** Event rows from CIKE public data; courses remain empty until a real course feed is connected. */
internal data class PreviewItem(
    val building: String,
    val title: String,
    val activity: Boolean,
    val start: Int,
    val end: Int,
    val date: LocalDate? = null,
    val room: String = "",
    val endDate: LocalDate? = date,
    val allDay: Boolean = false,
    val sourceUrl: String? = null,
    val category: String? = null,
)

internal data class BuildingCounts(val building: String, val courses: Int, val activities: Int) {
    val label get() = listOf(building.substringBefore("（"), courses.takeIf { it > 0 }, activities.takeIf { it > 0 }).filterNotNull().joinToString(" · ")
}

internal class CampusScheduleSample(
    val items: List<PreviewItem>,
    val label: String,
    val startDate: LocalDate?,
    val startMinute: Int,
) {
    val dates: List<LocalDate> = items.flatMap { row ->
        val start = row.date ?: return@flatMap emptyList()
        val end = (row.endDate ?: start).coerceAtMost(start.plusDays(365))
        generateSequence(start) { day -> if (day < end) day.plusDays(1) else null }.toList()
    }.distinct().sorted()

    fun active(time: CampusTime): List<PreviewItem> = items.filter { row ->
        val startDate = row.date ?: return@filter false
        val endDate = row.endDate ?: startDate
        if (time.date.isBefore(startDate) || time.date.isAfter(endDate)) return@filter false
        if (row.allDay) return@filter true
        when (time.date) {
            startDate -> time.minute >= row.start && (time.date != endDate || time.minute < row.end)
            endDate -> time.minute < row.end
            else -> true
        }
    }

    fun counts(time: CampusTime): List<BuildingCounts> = active(time).groupBy { it.building }.map { (name, rows) ->
        BuildingCounts(name, rows.count { !it.activity }, rows.count { it.activity })
    }

    fun adjacent(date: LocalDate, direction: Int): LocalDate? =
        if (direction < 0) dates.lastOrNull { it < date } else dates.firstOrNull { it > date }

    companion object {
        fun fromEvents(json: String, buildingNames: List<String>, sourceLabel: String): CampusScheduleSample {
            val root = JSONObject(json)
            require(root.optInt("schemaVersion") == 1)
            val known = buildingNames.distinct()
            val rows = root.optJSONArray("events")
            val parsed = mutableListOf<PreviewItem>()
            if (rows != null) for (i in 0 until rows.length()) {
                val event = rows.optJSONObject(i) ?: continue
                if (event.optBoolean("withdrawn", false)) continue
                val place = event.optJSONObject("place") ?: continue
                val rawBuilding = place.optString("buildingName", "").trim()
                val building = resolveBuilding(rawBuilding, known) ?: continue
                val startRaw = event.optString("start", "").takeIf { it.isNotBlank() } ?: continue
                val start = parseTime(startRaw) ?: continue
                val allDay = event.optBoolean("allDay", false)
                val endRaw = event.optString("end", "").takeIf { it.isNotBlank() }
                val end = endRaw?.let(::parseTime)
                val endDate = if (allDay) {
                    end?.first ?: parseDate(event.optString("endDate", "")) ?: start.first
                } else end?.first ?: start.first
                val startMinute = if (allDay) 0 else start.second
                val endMinute = if (allDay) 1439 else end?.second ?: (start.second + 90).coerceAtMost(1439)
                parsed += PreviewItem(
                    building = building,
                    title = event.optString("title", "校园活动"),
                    activity = true,
                    start = startMinute,
                    end = endMinute,
                    date = start.first,
                    room = event.optJSONObject("location")?.optString("raw", "") ?: "",
                    endDate = endDate,
                    allDay = allDay,
                    sourceUrl = event.optString("sourceUrl", "").takeIf { it.isNotBlank() && it != "null" },
                    category = event.optString("category", "").takeIf { it.isNotBlank() && it != "null" },
                )
            }
            val startDate = parsed.minOfOrNull { it.date ?: LocalDate.now(ZoneId.of("Asia/Shanghai")) }
            return CampusScheduleSample(parsed, "$sourceLabel · 活动", startDate, 0)
        }

        fun load(context: Context, debug: Boolean): CampusScheduleSample {
            if (!debug) return CampusScheduleSample(emptyList(), "暂无活动数据", null, 0)
            return try {
                val json = JSONObject(context.assets.open("campus/demo-schedule.json").bufferedReader().use { it.readText() })
                require(json.getInt("schema") == 1 && json.getBoolean("synthetic"))
                val today = LocalDate.now(ZoneId.of("Asia/Shanghai"))
                val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
                val rows = json.getJSONArray("items")
                val data = List(rows.length()) { i ->
                    val r = rows.getJSONObject(i)
                    PreviewItem(r.getString("building"), r.getString("title"), r.getBoolean("activity"), r.getInt("start"), r.getInt("end"), monday.plusDays(r.getLong("day")), r.optString("room"))
                }.filter { it.start in 0..1439 && it.end in 1..1440 && it.end > it.start }
                require(data.size == 210 && data.count { !it.activity } == 150 && data.count { it.activity } == 60)
                Log.i("CikeYanyuan", "Built-in fictional demo loaded: ${data.size} rows")
                CampusScheduleSample(data, "模拟数据", monday.plusDays(json.getLong("defaultDay")), json.getInt("defaultMinute"))
            } catch (e: Exception) {
                Log.i("CikeYanyuan", "Debug demo asset unavailable; no synthetic production data", e)
                CampusScheduleSample(CampusPreviewSchedule.items, "模拟数据", null, CampusPreviewSchedule.START_MINUTE)
            }
        }

        private fun resolveBuilding(raw: String, known: List<String>): String? {
            if (raw.isBlank()) return null
            known.firstOrNull { it == raw }?.let { return it }
            val normalized = raw.removePrefix("北京大学").replace("校区", "").trim()
            known.firstOrNull { it == normalized }?.let { return it }
            val matches = known.filter { name -> normalized.contains(name) || name.contains(normalized) }
            return matches.singleOrNull()
        }

        private fun parseTime(value: String): Pair<LocalDate, Int>? {
            runCatching {
                val time = OffsetDateTime.parse(value).atZoneSameInstant(ZoneId.of("Asia/Shanghai"))
                return time.toLocalDate() to (time.hour * 60 + time.minute)
            }
            runCatching {
                val time = LocalDateTime.parse(value).atZone(ZoneId.of("Asia/Shanghai"))
                return time.toLocalDate() to (time.hour * 60 + time.minute)
            }
            parseDate(value)?.let { return it to 0 }
            return null
        }

        private fun parseDate(value: String): LocalDate? = runCatching { LocalDate.parse(value.take(10)) }.getOrNull()
    }
}
