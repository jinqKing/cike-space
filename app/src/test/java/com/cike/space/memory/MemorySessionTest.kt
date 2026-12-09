package com.cike.space.memory

import com.cike.space.memory.scene.MemorySession
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class MemorySessionTest {
    @Test fun enterCancelCommitAndReturn() {
        val first = UUID.randomUUID()
        val second = UUID.randomUUID()
        val initial = MemorySession()
        val pending = initial.select(first)
        assertTrue(pending.transitioning)
        assertEquals(initial, pending.cancel())
        assertEquals(pending, pending.select(second))
        val entered = pending.commit()
        assertEquals(first, entered.selectedId)
        assertFalse(entered.galleryVisible)
        assertTrue(entered.immersive)
        assertTrue(entered.toggleGallery().galleryVisible)
        assertFalse(entered.togglePhoto().photoVisible)
        val switching = entered.select(second)
        assertEquals(first, switching.selectedId)
        assertEquals(second, switching.commit().selectedId)
        assertEquals(initial, entered.returnToEntry().commit())
    }

    @Test fun stageExitClearsSelectionAndTransientState() {
        val selected = MemorySession().select(UUID.randomUUID()).commit()
            .setStereo(true).togglePhotoMenu()
        assertTrue(selected.immersive)
        assertTrue(selected.stereoEnabled)
        val reset = selected.resetForStageExit(galleryVisible = false)
        assertEquals(MemorySession(galleryVisible = false), reset)
        assertNull(reset.selectedId)
        assertNull(reset.pendingId)
        assertFalse(reset.returning)
        assertFalse(reset.photoMenuVisible)
        assertFalse(reset.stereoEnabled)

        val pending = MemorySession().select(UUID.randomUUID())
        assertTrue(pending.transitioning)
        assertEquals(MemorySession(galleryVisible = true), pending.resetForStageExit(galleryVisible = true))
    }
}
