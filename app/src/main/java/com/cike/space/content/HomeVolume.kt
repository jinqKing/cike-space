package com.cike.space.content

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.cike.space.campus.CampusStage
import com.cike.space.campus.readFlatCampusProjection
import com.cike.space.memory.gallery.*
import com.cike.space.memory.location.CampusLocationResolver
import com.cike.space.memory.location.CampusLocation
import com.cike.space.memory.location.CampusLocalPosition
import com.cike.space.memory.marker.memoryMapGroups
import com.cike.space.memory.ui.rememberMemoryLibrary
import java.util.UUID
import kotlin.math.cos

/** Volumetric map with the shared library; M1 never enters a Stage. */
@Composable
fun HomeVolume() {
    var accountOpen by remember { mutableStateOf(false) }
    var galleryOpen by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<UUID?>(null) }
    var groupIds by remember { mutableStateOf<Set<UUID>?>(null) }
    var filter by remember { mutableStateOf(GalleryFilter.ALL) }
    val context = LocalContext.current
    val projection = remember(context) { runCatching { readFlatCampusProjection(context) }.getOrNull() }
    val resolver = remember(projection) {
        CampusLocationResolver { lat, lon ->
            val p = projection
            if (p == null || p.project(lat, lon) == null) null else {
                val centerLat = (p.south + p.north) / 2
                CampusLocation("pku", null, CampusLocalPosition(
                    (lon - (p.west + p.east) / 2) * 111320 * cos(Math.toRadians(centerLat)),
                    (lat - centerLat) * 111320,
                ))
            }
        }
    }
    val (library, importPhotos) = rememberMemoryLibrary(resolver)
    val samples = rememberDemoPhotos()
    val groups = remember(library.records, projection) { projection?.let { memoryMapGroups(library.records, it) }.orEmpty() }
    fun closeGallery() { galleryOpen = false; selected = null; groupIds = null }
    CampusStage(
        visible = true, memoryMode = galleryOpen, accountOpen = accountOpen,
        onAccount = { accountOpen = it; if (it) closeGallery() },
        onMemory = { if (galleryOpen) closeGallery() else { accountOpen = false; galleryOpen = true } },
        memoryGroups = groups, selectedMemoryId = selected,
        onMemoryGroup = { group ->
            galleryOpen = true
            groupIds = group.records.map { it.id }.toSet()
            selected = group.records.singleOrNull()?.id
            filter = GalleryFilter.ALL
        },
        volumetric = true,
        galleryContent = {
            val record = (library.records + samples).firstOrNull { it.id == selected }
            if (record != null) {
                MemoryPhotoDetail(record, samples.any { it.id == selected }, projection,
                    onBack = { selected = null }, onClose = ::closeGallery)
            } else {
                MemoryGalleryPanel(
                    records = library.records.filter { groupIds?.contains(it.id) ?: true },
                    loading = library.loading, importing = library.importing, message = library.message,
                    onImport = importPhotos, onSelect = { selected = it }, onClose = ::closeGallery,
                    filter = filter, onFilter = { filter = it; groupIds = null },
                    samples = if (groupIds == null) samples else emptyList(),
                    onShowAll = if (groupIds != null) ({ groupIds = null; selected = null }) else null,
                )
            }
        },
    )
}
