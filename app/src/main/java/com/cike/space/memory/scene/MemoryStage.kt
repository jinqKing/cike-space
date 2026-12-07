package com.cike.space.memory.scene

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.unit.dp
import com.cike.space.core.location.FlatCampusProjection
import com.cike.space.memory.marker.MemoryMapRequest
import com.cike.space.memory.marker.MemoryMapTransition
import com.cike.space.memory.repository.MemoryRecord
import com.cike.space.memory.gallery.GalleryFilter
import com.cike.space.memory.gallery.LocalPhotoImages
import com.cike.space.memory.gallery.MemoryGalleryPanel
import com.cike.space.memory.gallery.PhotoImageResult
import com.cike.space.memory.location.CampusLocationResolver
import com.cike.space.memory.spatializer.stereoAsset
import com.cike.space.memory.ui.rememberMemoryLibrary
import com.pico.spatial.core.ecs.AttachmentPanelComponent
import com.pico.spatial.core.ecs.AnchorComponent
import com.pico.spatial.core.ecs.AnchorEntity
import com.pico.spatial.core.ecs.anchor.AnchorTarget
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.content.attachmentPanelComponent
import com.pico.spatial.ui.foundation.content.panelSize

/** Standalone original-photo scene. Campus host can reuse the gallery and navigation contract. */
@Composable
fun MemoryStage(
    embedded: Boolean = false,
    galleryRequested: Boolean = true,
    onGalleryClosed: () -> Unit = {},
    onImmersiveChanged: (Boolean) -> Unit = {},
    onAccount: (() -> Unit)? = null,
    projection: FlatCampusProjection? = null,
    mapRequest: MemoryMapRequest? = null,
    onRecordsChanged: (List<MemoryRecord>) -> Unit = {},
    onMapTransition: (MemoryMapTransition?) -> Unit = {},
) {
    // No invented campus position in standalone mode; preserve GPS in the original metadata.
    val resolver = remember { CampusLocationResolver { _, _ -> null } }
    val (library, importPhotos) = rememberMemoryLibrary(resolver)
    var session by remember { mutableStateOf(MemorySession(galleryVisible = !embedded || galleryRequested)) }
    var filter by remember { mutableStateOf(GalleryFilter.ALL) }
    var groupIds by remember { mutableStateOf<Set<java.util.UUID>?>(null) }
    LaunchedEffect(library.records) { onRecordsChanged(library.records) }
    LaunchedEffect(mapRequest) {
        val request = mapRequest ?: return@LaunchedEffect
        if (session.immersive || session.transitioning) return@LaunchedEffect
        if (request.ids.size == 1) {
            groupIds = null
            session = session.select(request.ids.first())
        } else {
            groupIds = request.ids.toSet()
            filter = GalleryFilter.ALL
            session = session.copy(galleryVisible = true)
        }
    }
    LaunchedEffect(galleryRequested) { if (!galleryRequested) groupIds = null }
    var original by remember { mutableStateOf<PhotoImageResult>(PhotoImageResult.Loading) }
    var stereo by remember { mutableStateOf<PhotoImageResult>(PhotoImageResult.Unavailable) }
    val anchors = remember { MemoryAnchors() }
    val galleryPanel = attachmentPanelComponent(size = panelSize(480.dp, 438.dp), alignment = AttachmentPanelComponent.Alignment.CENTER) {
        PicoTheme {
            MemoryGalleryPanel(library.records.filter { groupIds?.contains(it.id) ?: true }, library.loading, library.importing, library.message, importPhotos,
                { session = session.select(it) }, { session = session.closeGallery(); if (embedded && !session.immersive) onGalleryClosed() }, session.selectedId, filter, { filter = it; groupIds = null })
        }
    }
    val photoPanel = attachmentPanelComponent(size = panelSize(640.dp, 436.dp), alignment = AttachmentPanelComponent.Alignment.CENTER) {
        PicoTheme {
            library.records.firstOrNull { it.id == session.selectedId }?.let {
                SpatialPhotoPanel(it, original, if (session.stereoEnabled) stereo else PhotoImageResult.Unavailable)
            }
        }
    }
    val barPanel = attachmentPanelComponent(size = panelSize(1000.dp, 96.dp), alignment = AttachmentPanelComponent.Alignment.CENTER) {
        PicoTheme { MemoryBar(session, { session = session.returnToEntry() }, { session = session.toggleGallery() }, { session = session.togglePhotoMenu() }, { session = session.cancel() }, onAccount) }
    }
    val optionsPanel = attachmentPanelComponent(size = panelSize(420.dp, 120.dp), alignment = AttachmentPanelComponent.Alignment.CENTER) {
        PicoTheme { MemoryPhotoOptions(session, stereo is PhotoImageResult.Ready, { session = session.togglePhoto() }, { session = session.setStereo(it) }, { session = session.togglePhotoMenu() }) }
    }
    LaunchedEffect(galleryRequested, session.immersive) {
        if (embedded && !session.immersive && !session.transitioning && session.galleryVisible != galleryRequested) {
            session = session.copy(galleryVisible = galleryRequested)
        }
    }
    LaunchedEffect(session.immersive) { onImmersiveChanged(session.immersive) }
    LaunchedEffect(session.pendingId, session.returning, anchors.ready) {
        if (!anchors.ready || !session.transitioning) return@LaunchedEffect
        val target = library.records.firstOrNull { it.id == session.pendingId }
        val prepared = target?.let { LocalPhotoImages.load(it.photo, 2048) }
        val preparedStereo = target?.let(::stereoAsset)?.let { LocalPhotoImages.load(it, 2048) }
        if (target != null && prepared !is PhotoImageResult.Ready) {
            library.message = "该照片暂无法解码，原片已保留"
            session = session.cancel()
            return@LaunchedEffect
        }
        if (!session.returning && target == null) {
            library.message = "照片不存在"
            session = session.cancel()
            return@LaunchedEffect
        }
        val point = target?.metadata?.coordinates?.let { projection?.project(it.latitude, it.longitude) }
        val fromMap = !session.immersive && point != null
        val palette = (prepared as? PhotoImageResult.Ready)?.let { photoAmbientPalette(it.bitmap) }
        try {
            runMemoryTransition(if (fromMap) 650 else 380) { progress ->
                anchors.animateExit(progress)
                if (fromMap && point != null) onMapTransition(MemoryMapTransition(point, progress))
            }
        } finally {
            onMapTransition(null)
        }
        if (prepared != null) {
            original = prepared
            palette?.let { anchors.environment?.applyPalette(it) }
            stereo = (preparedStereo as? PhotoImageResult.Ready)?.takeIf { it.bitmap.width % 2 == 0 } ?: PhotoImageResult.Unavailable
        } else {
            original = PhotoImageResult.Loading
            stereo = PhotoImageResult.Unavailable
        }
        groupIds = null
        session = session.commit()
    }
    LaunchedEffect(session, anchors.ready) {
        if (anchors.ready) anchors.apply(session, embedded)
    }
    SpatialView(initial = { content, _ ->
        val root = Entity().apply { setName("MemoryStandalone") }
        anchors.root = root
        anchors.environment = createNeutralMemoryEnvironment().also { root.addChild(it.entity) }
        anchors.room = anchors.environment?.entity
        anchors.gallery = Entity().apply { setName("MemoryGallery"); components.set(galleryPanel) }.also(root::addChild)
        anchors.photo = Entity().apply { setName("MemoryPhoto"); enabled = false; components.set(photoPanel) }.also(root::addChild)
        val hud = AnchorEntity(AnchorTarget.createCameraTarget()).apply {
            setName("MemoryControlDock")
            components[AnchorComponent::class.java]?.trackingMode = AnchorComponent.TrackingMode.CONTINUOUS
        }.also(root::addChild)
        anchors.bar = Entity().apply {
            setName("MemoryBar"); components.set(barPanel)
            components[TransformComponent::class.java]?.setPosition(Vector3(0f, -0.78f, -1.55f))
        }.also(hud::addChild)
        anchors.options = Entity().apply { setName("MemoryPhotoOptions"); enabled = false; components.set(optionsPanel) }.also(root::addChild)
        content.addEntity(root)
        withFrameNanos { }
        anchors.ready = true
        anchors.apply(session, embedded)
    })
}

private class MemoryAnchors {
    var root: Entity? = null
    var room: Entity? = null
    var environment: PhotoMemoryEnvironment? = null
    var gallery: Entity? = null
    var photo: Entity? = null
    var bar: Entity? = null
    var options: Entity? = null
    var ready by mutableStateOf(false)

    private fun position(entity: Entity?, world: Vector3) {
        val origin = root ?: return
        entity?.components?.get(TransformComponent::class.java)?.setPosition(origin.convertPositionFrom(world, null))
    }

    private fun scale(entity: Entity?, factor: Float) {
        entity?.components?.get(TransformComponent::class.java)?.setScaleVector(Vector3(factor, factor, factor))
    }

    fun animateExit(progress: Float) {
        val factor = 1f - .12f * progress
        scale(gallery, factor)
        scale(photo, factor)
    }

    fun apply(state: MemorySession, embedded: Boolean) {
        position(room, Vector3.ZERO)
        position(gallery, if (state.immersive) Vector3(.72f, 1.48f, -1.75f) else if (embedded) Vector3(.73f, 1.5f, -1.75f) else Vector3(0f, 1.45f, -1.65f))
        position(photo, Vector3(-.35f, 1.52f, -2.1f))
        position(options, Vector3(-.45f, 1.05f, -1.8f))
        room?.enabled = state.immersive
        gallery?.enabled = state.galleryVisible
        photo?.enabled = state.immersive && state.photoVisible
        bar?.enabled = !embedded || state.immersive || state.transitioning
        options?.enabled = state.immersive && state.photoMenuVisible && !state.transitioning
        if (!state.transitioning) {
            scale(gallery, 1f)
            scale(photo, 1f)
        }
    }
}
