package com.cike.space.content

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.cike.space.campus.readFlatCampusProjection
import com.cike.space.memory.marker.MemoryMapRequest
import com.cike.space.memory.marker.MemoryMapTransition
import com.cike.space.memory.marker.memoryMapGroups
import com.cike.space.memory.repository.MemoryRecord
import com.cike.space.campus.CampusStage
import com.cike.space.memory.scene.MemoryStage

/** Single Stage: campus stays mounted while the original-photo scene is active. */
@Composable
fun HomeStage() {
    var memoryInitialized by remember { mutableStateOf(false) }
    var galleryOpen by remember { mutableStateOf(false) }
    var immersive by remember { mutableStateOf(false) }
    var accountOpen by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val projection = remember(context) { runCatching { readFlatCampusProjection(context) }.getOrNull() }
    var records by remember { mutableStateOf(emptyList<MemoryRecord>()) }
    var mapRequest by remember { mutableStateOf<MemoryMapRequest?>(null) }
    var mapTransition by remember { mutableStateOf<MemoryMapTransition?>(null) }
    val groups = remember(records, projection) { projection?.let { memoryMapGroups(records, it) }.orEmpty() }
    CampusStage(visible = !immersive, memoryMode = galleryOpen, accountOpen = accountOpen,
        memoryGroups = groups, memoryTransition = mapTransition,
        onMemoryGroup = { group -> mapRequest = MemoryMapRequest(group.records.map { it.id }, System.nanoTime()) }, onAccount = { accountOpen = it }, onMemory = {
        accountOpen = false
        memoryInitialized = true
        galleryOpen = !galleryOpen
    })
    if (memoryInitialized) {
        MemoryStage(
            embedded = true,
            galleryRequested = galleryOpen,
            onGalleryClosed = { galleryOpen = false },
            onImmersiveChanged = { active -> immersive = active; if (active) galleryOpen = false; accountOpen = false },
            onAccount = { accountOpen = true },
            projection = projection,
            mapRequest = mapRequest,
            onRecordsChanged = { records = it },
            onMapTransition = { mapTransition = it },
        )
    }
}
