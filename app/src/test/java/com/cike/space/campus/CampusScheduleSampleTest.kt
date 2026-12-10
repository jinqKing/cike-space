package com.cike.space.campus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CampusScheduleSampleTest {
    @Test
    fun multiDayEventAddsEveryDayToTimeline() {
        val start = LocalDate.of(2026, 12, 10)
        val end = start.plusDays(3)
        val schedule = CampusScheduleSample(
            items = listOf(PreviewItem("图书馆", "展览", true, 0, 1439, start, endDate = end, allDay = true)),
            label = "网络",
            startDate = start,
            startMinute = 0,
        )
        assertEquals(listOf(start, start.plusDays(1), start.plusDays(2), end), schedule.dates)
        assertEquals(1, schedule.active(CampusTime(start.plusDays(2), 720)).size)
    }

    @Test
    fun timedMultiDayEventUsesStartAndEndTimes() {
        val start = LocalDate.of(2026, 12, 10)
        val end = start.plusDays(2)
        val schedule = CampusScheduleSample(
            items = listOf(PreviewItem("图书馆", "会议", true, 900, 1020, start, endDate = end)),
            label = "网络",
            startDate = start,
            startMinute = 0,
        )
        assertTrue(schedule.active(CampusTime(start, 850)).isEmpty())
        assertEquals(1, schedule.active(CampusTime(start.plusDays(1), 500)).size)
        assertEquals(1, schedule.active(CampusTime(end, 1019)).size)
        assertTrue(schedule.active(CampusTime(end, 1020)).isEmpty())
    }
}
