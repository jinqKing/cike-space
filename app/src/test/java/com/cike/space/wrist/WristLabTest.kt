package com.cike.space.wrist

import com.cike.space.campus.shiftedMinute

import org.junit.Assert.*
import org.junit.Test

class WristLabTest {
    @Test fun lostTrackingHidesPanel() {
        assertTrue(wristFresh(true,0))
        assertTrue(wristFresh(true,350))
        assertFalse(wristFresh(false,0))
        assertFalse(wristFresh(true,351))
        assertFalse(wristFresh(true,-1))
    }

    @Test fun rulerMovesRelativeToVisibleWindow() {
        assertEquals(780f, shiftedMinute(720f,-150f,300f),.001f)
        assertEquals(660f, shiftedMinute(720f,150f,300f),.001f)
        assertEquals(0f, shiftedMinute(5f,300f,300f),.001f)
        assertEquals(1439f, shiftedMinute(1435f,-300f,300f),.001f)
    }
}
