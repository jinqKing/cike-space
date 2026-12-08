package com.cike.space.campus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CampusLayerFilterTest {
    private val source = listOf(
        BuildingCounts("混合建筑", courses = 2, activities = 1),
        BuildingCounts("仅课程", courses = 3, activities = 0),
        BuildingCounts("仅活动", courses = 0, activities = 2),
    )

    @Test
    fun bothLayersVisiblePreservesOriginalCounts() {
        assertEquals(source, filterBuildingCountsByLayers(source, showCourses = true, showActivities = true))
    }

    @Test
    fun courseAndActivityLayersCanBeHiddenIndependently() {
        assertEquals(
            listOf(BuildingCounts("混合建筑", 0, 1), BuildingCounts("仅活动", 0, 2)),
            filterBuildingCountsByLayers(source, showCourses = false, showActivities = true),
        )
        assertEquals(
            listOf(BuildingCounts("混合建筑", 2, 0), BuildingCounts("仅课程", 3, 0)),
            filterBuildingCountsByLayers(source, showCourses = true, showActivities = false),
        )
    }

    @Test
    fun disablingBothLayersRemovesAllMapBubbles() {
        assertTrue(filterBuildingCountsByLayers(source, showCourses = false, showActivities = false).isEmpty())
    }

    @Test
    fun emptyRowsAreNeverRendered() {
        assertTrue(
            filterBuildingCountsByLayers(listOf(BuildingCounts("空", 0, 0)), true, true).isEmpty(),
        )
    }
}
