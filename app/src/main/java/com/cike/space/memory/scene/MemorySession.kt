package com.cike.space.memory.scene

import java.util.UUID

/** Map-independent navigation contract. The eventual campus adapter owns spatial poses. */
data class MemorySession(
    val selectedId: UUID? = null,
    val galleryVisible: Boolean = true,
    val photoVisible: Boolean = true,
    val photoMenuVisible: Boolean = false,
    val stereoEnabled: Boolean = false,
    val pendingId: UUID? = null,
    val returning: Boolean = false,
) {
    val immersive get() = selectedId != null
    val transitioning get() = pendingId != null || returning

    fun select(id: UUID): MemorySession =
        if (transitioning) this else if (id == selectedId) copy(galleryVisible = false, photoVisible = true, photoMenuVisible = false) else copy(pendingId = id, photoMenuVisible = false)
    fun returnToEntry(): MemorySession =
        if (!immersive || transitioning) this else copy(returning = true)
    /** A Stage lifecycle boundary invalidates every transient selection/transition. */
    fun resetForStageExit(galleryVisible: Boolean): MemorySession =
        MemorySession(galleryVisible = galleryVisible)
    fun cancel(): MemorySession = copy(pendingId = null, returning = false)
    fun commit(): MemorySession = when {
        returning -> MemorySession()
        pendingId != null -> copy(selectedId = pendingId, pendingId = null, galleryVisible = false, photoVisible = true, photoMenuVisible = false, stereoEnabled = false)
        else -> this
    }
    fun closeGallery() = copy(galleryVisible = false)
    fun toggleGallery() = if (transitioning) this else copy(galleryVisible = !galleryVisible)
    fun togglePhoto() = if (transitioning) this else copy(photoVisible = !photoVisible)
    fun togglePhotoMenu() = if (transitioning || !immersive) this else copy(photoMenuVisible = !photoMenuVisible)
    fun setStereo(enabled: Boolean) = if (transitioning || !immersive) this else copy(stereoEnabled = enabled)
}
