package com.cike.space.memory.scene

import org.junit.Assert.assertEquals
import org.junit.Test

class MemoryCampusCoordinatesTest {
    @Test
    fun originMapsToZero() {
        val point = MemoryCampusCoordinates.fromWgs84(39.992, 116.304)
        assertEquals(0f, point.x, 0.0001f)
        assertEquals(0f, point.z, 0.0001f)
    }

    @Test
    fun eastIsPositiveXAndNorthIsNegativeZ() {
        val east = MemoryCampusCoordinates.fromWgs84(39.992, 116.305)
        val north = MemoryCampusCoordinates.fromWgs84(39.993, 116.304)
        assertEquals(85.4038f, east.x, 0.02f)
        assertEquals(0f, east.z, 0.0001f)
        assertEquals(0f, north.x, 0.0001f)
        assertEquals(-111.0345f, north.z, 0.02f)
    }
}
