package com.cike.space.content

import android.widget.Toast
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.cike.space.campus.CampusStage
import com.cike.space.campus.readFlatCampusProjection
import com.cike.space.memory.gallery.*
import com.cike.space.memory.location.CampusLocationResolver
import com.cike.space.memory.location.CampusLocation
import com.cike.space.memory.location.CampusLocalPosition
import com.cike.space.memory.marker.memoryMapGroups
import com.cike.space.memory.scene.MemoryStageContract
import com.cike.space.memory.ui.rememberMemoryLibrary
import com.pico.spatial.ui.platform.containers.LocalSpatialNavigator
import com.pico.spatial.ui.platform.containers.OpenStageResult
import com.pico.spatial.ui.platform.containers.StageStyle
import com.pico.spatial.ui.platform.ability.UpperLimbRenderMode
import java.util.UUID
import kotlin.math.cos
import kotlinx.coroutines.launch

/** M1 campus tabletop; selected original photos enter the shared Full Space Memory Stage. */
@Composable
fun HomeVolume(
    campusVisible: Boolean = true,
    onMemoryStageOpened: () -> Unit = {},
) {
    var accountOpen by remember { mutableStateOf(false) }
    var galleryOpen by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<UUID?>(null) }
    var groupIds by remember { mutableStateOf<Set<UUID>?>(null) }
    var filter by remember { mutableStateOf(GalleryFilter.ALL) }
    val context = LocalContext.current
    val navigator = LocalSpatialNavigator.current
    val scope = rememberCoroutineScope()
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
    fun enterMemory(ids: List<UUID>) {
        scope.launch {
            val result = navigator.openStage(
                MemoryStageContract.STAGE_ID,
                StageStyle.Full,
                MemoryStageContract.bundleFor(ids),
                UpperLimbRenderMode.Default,
            )
            when (result) {
                // Keep the gallery/detail selection alive while the Volumetric Map is hidden.
                // It is restored automatically when the Full Space Stage closes.
                OpenStageResult.Allowed -> onMemoryStageOpened()
                OpenStageResult.NotAllowed -> Toast.makeText(context, "当前空间状态暂不允许进入回忆空间", Toast.LENGTH_LONG).show()
                is OpenStageResult.Error -> Toast.makeText(context, "回忆空间打开失败：${result.reason}", Toast.LENGTH_LONG).show()
            }
        }
    }
    CampusStage(
        visible = campusVisible, memoryMode = galleryOpen, accountOpen = accountOpen,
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
                MemoryPhotoDetail(
                    record,
                    samples.any { it.id == selected },
                    projection,
                    onBack = { selected = null },
                    onClose = ::closeGallery,
                    onEnterMemory = { if (library.records.any { it.id == record.id }) enterMemory(listOf(record.id)) },
                )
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
