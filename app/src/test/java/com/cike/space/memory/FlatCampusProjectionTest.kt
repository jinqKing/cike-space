package com.cike.space.memory

import com.cike.space.core.location.FlatCampusProjection
import org.junit.Assert.*
import org.junit.Test

class FlatCampusProjectionTest {
    private val frame = FlatCampusProjection(116.29839,39.98518,116.30959,39.99824,1.03)
    @Test fun centerNorthEastAndOutside() {
        val mid = frame.project((39.98518+39.99824)/2,(116.29839+116.30959)/2)!!
        assertEquals(0f,mid.x,1e-6f); assertEquals(0f,mid.z,1e-6f)
        val ne = frame.project(39.99824,116.30959)!!
        assertTrue(ne.x > 0); assertEquals(-.515f,ne.z,1e-6f)
        assertNull(frame.project(0.0,0.0)); assertNull(frame.project(Double.NaN,116.3))
    }
}
