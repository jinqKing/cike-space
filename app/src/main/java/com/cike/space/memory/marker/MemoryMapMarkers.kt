package com.cike.space.memory.marker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cike.space.core.location.FlatCampusProjection
import com.cike.space.core.location.FlatMapPoint
import com.cike.space.memory.gallery.LocalPhotoImage
import com.cike.space.memory.repository.MemoryRecord
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Text
import java.util.UUID
import kotlin.math.hypot

data class MemoryMapGroup(val point: FlatMapPoint, val records: List<MemoryRecord>) {
    val key: String get() = records.joinToString(":") { it.id.toString() }
}

data class MemoryMapRequest(val ids: List<UUID>, val nonce: Long)
data class MemoryMapTransition(val point: FlatMapPoint, val progress: Float)

fun memoryMapGroups(records: List<MemoryRecord>, projection: FlatCampusProjection, spacing: Float = .055f): List<MemoryMapGroup> {
    require(spacing > 0)
    val groups = mutableListOf<MemoryMapGroup>()
    for (record in records.sortedByDescending { it.importedAt }) {
        val gps = record.metadata.coordinates ?: continue
        val point = projection.project(gps.latitude, gps.longitude) ?: continue
        val existing = groups.indexOfFirst { hypot(it.point.x - point.x, it.point.z - point.z) < spacing }
        if (existing < 0) groups.add(MemoryMapGroup(point, listOf(record)))
        else groups[existing] = groups[existing].let { it.copy(records = it.records + record) }
    }
    return groups
}

@Composable
internal fun MemoryMapThumbnail(group: MemoryMapGroup, selected: Boolean = false, onSelect: () -> Unit) {
    Button(onClick = onSelect, size = ButtonDefaults.Small) {
        Column(
            Modifier.background(if (selected) Color(0xFFF1D7DD) else Color(0xFFF8FAFB), RoundedCornerShape(8.dp)).padding(3.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            LocalPhotoImage(group.records.first(), 384, Modifier.size(82.dp, 54.dp), ContentScale.Crop)
            Text(if (group.records.size == 1) "回忆" else "${group.records.size} 张回忆", color = Color(0xFF8B2533), fontSize = 11.sp)
        }
    }
}
