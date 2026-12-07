package com.cike.space.campus

import android.content.Context
import android.util.Log
import org.json.JSONObject
import java.time.LocalDate
import java.time.ZoneId

/** Self-contained fictional demo; only debug APKs contain or load the demo asset. */
internal class CampusScheduleSample(
    val items: List<PreviewItem>, val label: String, val startDate: LocalDate?, val startMinute: Int,
) {
    val dates = items.mapNotNull { it.date }.distinct().sorted()
    fun active(time: CampusTime) = items.filter { (it.date == null || it.date == time.date) && time.minute in it.start until it.end }
    fun counts(time: CampusTime) = active(time).groupBy { it.building }.map { (name, rows) ->
        BuildingCounts(name, rows.count { !it.activity }, rows.count { it.activity })
    }
    fun adjacent(date: LocalDate, direction: Int): LocalDate? = if (direction < 0) dates.lastOrNull { it < date } else dates.firstOrNull { it > date }
    companion object {
        fun load(context: Context, debug: Boolean): CampusScheduleSample {
            if (!debug) return CampusScheduleSample(emptyList(), "课程与活动未接入", null, 0)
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
                Log.i("CikeYanyuan", "Built-in fictional demo: ${json.getInt("courseCount")} course offerings, ${json.getInt("activityCount")} activities, ${data.size} dated rows")
                CampusScheduleSample(data, "模拟数据", monday.plusDays(json.getLong("defaultDay")), json.getInt("defaultMinute"))
            } catch (e: Exception) {
                Log.i("CikeYanyuan", "Demo asset unavailable; using small fictional fallback")
                CampusScheduleSample(CampusPreviewSchedule.items, "模拟数据", null, CampusPreviewSchedule.START_MINUTE)
            }
        }
    }
}
