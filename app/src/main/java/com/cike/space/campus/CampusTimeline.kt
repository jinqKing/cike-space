package com.cike.space.campus

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale
import kotlin.math.roundToInt

internal const val LAST_MINUTE = 1439
internal data class CampusTime(val date: LocalDate, val minute: Int)

internal class CampusTimeline {
    var selected by mutableStateOf(now())
        private set
    var live by mutableStateOf(true)
        private set
    fun showPreview(date: LocalDate? = null, minute: Int = CampusPreviewSchedule.START_MINUTE) { live = false; selected = CampusTime(date ?: now().date, minute.coerceIn(0, LAST_MINUTE)) }
    fun changeDate(date: LocalDate) { live = false; selected = selected.copy(date = date) }
    fun scrub(fraction: Float) {
        live = false
        selected = selected.copy(minute = (fraction * LAST_MINUTE).roundToInt().coerceIn(0, LAST_MINUTE))
    }
    fun finishScrub() { Log.i("CikeYanyuan", "Timeline drag: ${formatTime(selected.minute)}") }
    fun returnToNow() { live = true; selected = now(); Log.i("CikeYanyuan", "Timeline now: ${formatTime(selected.minute)}") }
    fun refresh() { if (live) selected = now() }
    private fun now(): CampusTime {
        val t = ZonedDateTime.now(ZoneId.of("Asia/Shanghai"))
        return CampusTime(t.toLocalDate(), t.hour * 60 + t.minute)
    }
}
internal fun formatTime(minute: Int): String = "%02d:%02d".format(Locale.ROOT, minute / 60, minute % 60)
