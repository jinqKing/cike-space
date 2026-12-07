package com.cike.space.campus

import org.junit.Assert.*
import org.junit.Test

class CampusBubbleDensityTest {
    private fun rect(x: Float, y: Float) = BubbleRect(x, y, x+.05f, y+.02f)
    @Test fun selectedAndActivePriority() {
        val entries = listOf(BubbleCandidate("low", false, 1, listOf(rect(0f,0f))), BubbleCandidate("high", false, 9, listOf(rect(0f,0f))), BubbleCandidate("selected", true, 1, listOf(rect(0f,0f))))
        assertEquals(setOf("selected"), CampusBubbleDensity.place(entries).keys)
        assertEquals(setOf("high"), CampusBubbleDensity.place(entries.dropLast(1)).keys)
    }
    @Test fun staggerAndRestoreAfterSeparation() {
        val a = BubbleCandidate("a", false, 3, listOf(rect(0f,0f)))
        val b = BubbleCandidate("b", false, 2, listOf(rect(0f,0f), rect(0f,.03f)))
        assertEquals(1, CampusBubbleDensity.place(listOf(a,b))["b"])
        assertFalse(CampusBubbleDensity.place(listOf(a,b.copy(options=listOf(rect(0f,0f))))).containsKey("b"))
        assertEquals(0, CampusBubbleDensity.place(listOf(a,b.copy(options=listOf(rect(.1f,0f)))))["b"])
    }
    @Test fun webShortNames() {
        assertEquals("一教", CampusBubbleNames.compact("第一教学楼"))
        assertEquals("理教", CampusBubbleNames.compact("理科教学楼（黄廷方楼）"))
        assertEquals("经院", CampusBubbleNames.compact("经济学院"))
        assertEquals("很长很长的建筑…", CampusBubbleNames.compact("很长很长的建筑名称"))
    }
}
