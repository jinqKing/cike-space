package com.cike.space.memory.gallery

import com.cike.space.memory.repository.MemoryRecord

enum class GalleryFilter(val title: String) {
    ALL("全部"), TIME("时间"), PLACE("地点"), NEARBY("附近")
}

fun filterMemories(records: List<MemoryRecord>, filter: GalleryFilter, campusId: String? = null): List<MemoryRecord> =
    when (filter) {
        GalleryFilter.ALL -> records.sortedByDescending { it.importedAt }
        GalleryFilter.TIME -> records.sortedWith(compareByDescending<MemoryRecord> { it.metadata.capturedAt?.local }.thenByDescending { it.importedAt })
        GalleryFilter.PLACE -> records.sortedWith(compareBy<MemoryRecord> { it.metadata.coordinates == null }.thenByDescending { it.importedAt })
        GalleryFilter.NEARBY -> if (campusId == null) emptyList() else records.filter { it.campusLocation?.campusId == campusId }
    }
