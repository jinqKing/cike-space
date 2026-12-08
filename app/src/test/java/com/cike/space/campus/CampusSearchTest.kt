package com.cike.space.campus
import org.junit.Assert.assertEquals
import org.junit.Test
class CampusSearchTest {
    @Test fun buildingNamesOnly() {
        val names = listOf("理科教学楼", "理科教学楼", "第二教学楼", "图书馆")
        assertEquals(listOf("理科教学楼", "第二教学楼"), matchingBuildingNames(names, " 教学楼 ").sorted())
        assertEquals(emptyList<String>(), matchingBuildingNames(names, "不存在"))
        assertEquals(3, matchingBuildingNames(names, "").size)
    }
}
