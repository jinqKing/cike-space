package com.cike.space.memory.scene

import android.os.Bundle
import com.cike.space.memory.marker.MemoryMapRequest
import java.util.UUID

internal object MemoryStageContract {
    const val STAGE_ID = "MemorySpace"
    private const val IDS_KEY = "memory_ids"

    fun bundleFor(ids: List<UUID>): Bundle = Bundle().apply {
        putStringArrayList(IDS_KEY, ArrayList(ids.map(UUID::toString)))
    }

    fun requestFrom(bundle: Bundle): MemoryMapRequest? {
        val ids = bundle.getStringArrayList(IDS_KEY)
            .orEmpty()
            .mapNotNull { runCatching { UUID.fromString(it) }.getOrNull() }
        return ids.takeIf { it.isNotEmpty() }?.let { MemoryMapRequest(it, System.nanoTime()) }
    }
}
