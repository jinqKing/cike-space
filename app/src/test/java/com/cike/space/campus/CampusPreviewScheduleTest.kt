package com.cike.space.campus

import org.junit.Assert.*
import org.junit.Test

class CampusPreviewScheduleTest {
    @Test fun countsAndMixedLabel() {
        val counts = CampusPreviewSchedule.counts(850).associateBy { it.building }
        assertEquals(4, counts.size)
        val mixed = counts.getValue("理科教学楼（黄廷方楼）")
        assertEquals(2, mixed.courses)
        assertEquals(1, mixed.activities)
        assertEquals("理科教学楼 · 2 · 1", mixed.label)
        assertEquals("百周年纪念讲堂 · 1", counts.getValue("百周年纪念讲堂").label)
    }
    @Test fun timeWindowsAreHalfOpenAndNeverInventCounts() {
        assertTrue(CampusPreviewSchedule.counts(60).isEmpty())
        assertTrue(CampusPreviewSchedule.active(930).none { it.title.endsWith("学术分享会") })
        assertEquals(1, CampusPreviewSchedule.counts(970).first { it.building == "英杰交流中心" }.activities)
        assertTrue(CampusPreviewSchedule.counts(1050).isEmpty())
    }
}
