package com.cike.space.memory.scene

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.cike.space.campus.readFlatCampusProjection
import com.cike.space.core.location.FlatCampusProjection
import com.cike.space.memory.gallery.GalleryFilter
import com.cike.space.memory.gallery.LocalPhotoImages
import com.cike.space.memory.gallery.MemoryGalleryPanel
import com.cike.space.memory.gallery.PhotoImageResult
import com.cike.space.memory.location.CampusLocation
import com.cike.space.memory.location.CampusLocationResolver
import com.cike.space.memory.location.CampusLocalPosition
import com.cike.space.memory.marker.MemoryMapRequest
import com.cike.space.memory.marker.MemoryMapTransition
import com.cike.space.memory.repository.MemoryRecord
import com.cike.space.memory.spatializer.SpatialPhotoGenerator
import com.cike.space.memory.spatializer.stereoAsset
import com.cike.space.memory.spatializer.stereoOutputFile
import com.cike.space.memory.ui.rememberMemoryLibrary
import com.pico.spatial.core.ecs.AnchorComponent
import com.pico.spatial.core.ecs.AnchorEntity
import com.pico.spatial.core.ecs.AccessibilityComponent
import com.pico.spatial.core.ecs.AttachmentPanelComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.anchor.AnchorTarget
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.content.attachmentPanelComponent
import com.pico.spatial.ui.foundation.content.panelSize
import com.pico.spatial.ui.foundation.content.setAccessibilityActions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.channels.Channel
import kotlin.math.cos

/** Full-space photo memories. Original photos and all derived data stay on-device. */
@Composable
fun MemoryStage(
    embedded: Boolean = false,
    galleryRequested: Boolean = true,
    onGalleryClosed: () -> Unit = {},
    onImmersiveChanged: (Boolean) -> Unit = {},
    onAccount: (() -> Unit)? = null,
    onCloseStage: () -> Unit = {},
    stageActive: Boolean = true,
    projection: FlatCampusProjection? = null,
    mapRequest: MemoryMapRequest? = null,
    onRecordsChanged: (List<MemoryRecord>) -> Unit = {},
    onMapTransition: (MemoryMapTransition?) -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val activeProjection = projection ?: remember(context) {
        runCatching { readFlatCampusProjection(context) }.getOrNull()
    }
    val resolver = remember(activeProjection) {
        CampusLocationResolver { latitude, longitude ->
            val map = activeProjection
            if (map == null || map.project(latitude, longitude) == null) null else {
                val centerLatitude = (map.south + map.north) / 2.0
                CampusLocation(
                    "pku",
                    null,
                    CampusLocalPosition(
                        (longitude - (map.west + map.east) / 2) * 111320 * cos(Math.toRadians(centerLatitude)),
                        (latitude - centerLatitude) * 111320,
                    ),
                )
            }
        }
    }
    val (library, importPhotos) = rememberMemoryLibrary(resolver)
    val waypoints = remember(context) { runCatching { readMemoryWaypoints(context) }.getOrDefault(emptyList()) }
    var session by remember { mutableStateOf(MemorySession(galleryVisible = !embedded || galleryRequested)) }
    var filter by remember { mutableStateOf(GalleryFilter.ALL) }
    var groupIds by remember { mutableStateOf<Set<java.util.UUID>?>(null) }
    var original by remember { mutableStateOf<PhotoImageResult>(PhotoImageResult.Loading) }
    var stereo by remember { mutableStateOf<PhotoImageResult>(PhotoImageResult.Unavailable) }
    var generationInProgress by remember { mutableStateOf(false) }
    var generationMessage by remember { mutableStateOf("") }
    var generationJob by remember { mutableStateOf<Job?>(null) }
    var roamVisible by remember { mutableStateOf(false) }
    var environmentVisible by remember { mutableStateOf(false) }
    var environmentPreset by remember { mutableStateOf(MemoryEnvironmentPreset.DAY) }
    var environmentMode by remember { mutableStateOf(MemoryCampusMode.NEUTRAL) }
    var environmentLoadingMode by remember { mutableStateOf<MemoryCampusMode?>(null) }
    var environmentMessage by remember { mutableStateOf("") }
    var environmentLoadJob by remember { mutableStateOf<Job?>(null) }
    var wasOnstage by remember { mutableStateOf(false) }
    val anchors = remember { MemoryAnchors() }

    LaunchedEffect(library.records) { onRecordsChanged(library.records) }
    LaunchedEffect(stageActive) {
        if (stageActive) {
            wasOnstage = true
        } else if (wasOnstage) {
            wasOnstage = false
            generationJob?.cancel()
            generationJob = null
            environmentLoadJob?.cancel()
            environmentLoadJob = null
            generationInProgress = false
            generationMessage = ""
            environmentLoadingMode = null
            environmentMessage = ""
            original = PhotoImageResult.Loading
            stereo = PhotoImageResult.Unavailable
            groupIds = null
            filter = GalleryFilter.ALL
            roamVisible = false
            environmentVisible = false
            environmentMode = MemoryCampusMode.NEUTRAL
            anchors.resetPhotoLocation()
            anchors.activateCampusForPhoto(false)
            session = session.resetForStageExit(galleryVisible = !embedded || galleryRequested)
        }
    }
    LaunchedEffect(mapRequest, library.loading, stageActive) {
        if (!stageActive) return@LaunchedEffect
        val request = mapRequest ?: return@LaunchedEffect
        if (library.loading || session.immersive || session.transitioning) return@LaunchedEffect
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
    LaunchedEffect(session.immersive) { onImmersiveChanged(session.immersive) }

    fun generateSpatialPhoto() {
        if (generationInProgress) return
        val target = library.records.firstOrNull { it.id == session.selectedId } ?: return
        val source = (original as? PhotoImageResult.Ready)?.bitmap ?: return
        generationJob = scope.launch {
            generationInProgress = true
            generationMessage = "正在准备内置景深模型…"
            try {
                val output = SpatialPhotoGenerator.generate(context, source, stereoOutputFile(target)) { message ->
                    withContext(Dispatchers.Main.immediate) { generationMessage = message }
                }
                when (val result = LocalPhotoImages.load(output, 2048)) {
                    is PhotoImageResult.Ready -> {
                        stereo = result
                        session = session.setStereo(true)
                        generationMessage = "立体照片已生成并缓存在本机"
                    }
                    else -> generationMessage = "生成完成，但输出图像暂时无法解码"
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                generationMessage = failure.message ?: "立体照片生成失败"
            } finally {
                generationInProgress = false
            }
        }
    }

    fun selectCampusMode(mode: MemoryCampusMode) {
        if (mode == MemoryCampusMode.NEUTRAL) {
            environmentMode = mode
            environmentMessage = ""
            return
        }
        if (environmentLoadingMode != null || environmentMode == mode) return
        environmentLoadingMode = mode
        environmentMessage = if (mode == MemoryCampusMode.CAMPUS_3D) {
            "正在加载燕园三维模型…"
        } else {
            "正在加载燕园二维地图…"
        }
        environmentLoadJob = scope.launch {
            try {
                if (anchors.ensureCampus(mode)) {
                    if (mode == MemoryCampusMode.CAMPUS_3D) {
                        val coordinates = library.records.firstOrNull { it.id == session.selectedId }?.metadata?.coordinates
                        val onCampusCoordinates = coordinates?.takeIf {
                            activeProjection?.project(it.latitude, it.longitude) != null
                        }
                        if (onCampusCoordinates != null) {
                            anchors.focusCampusAt(MemoryCampusCoordinates.fromWgs84(onCampusCoordinates.latitude, onCampusCoordinates.longitude))
                            anchors.activateCampusForPhoto(true)
                        } else {
                            anchors.resetPhotoLocation()
                            anchors.activateCampusForPhoto(false)
                        }
                    }
                    environmentMode = mode
                    environmentMessage = when (mode) {
                        MemoryCampusMode.MAP_2D -> "已显示燕园二维校园地图。"
                        MemoryCampusMode.CAMPUS_3D -> "已显示燕园三维 GLB。"
                        MemoryCampusMode.NEUTRAL -> "已切换到通用背景。"
                    }
                } else {
                    environmentMessage = if (mode == MemoryCampusMode.CAMPUS_3D) {
                        "燕园三维模型不可用；可以继续使用二维地图。"
                    } else {
                        "燕园二维地图不可用；可以继续使用通用背景。"
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                environmentMessage = failure.message ?: "校园环境加载失败"
            } finally {
                environmentLoadingMode = null
                environmentLoadJob = null
            }
        }
    }

    val galleryPanel = attachmentPanelComponent(
        size = panelSize(480.dp, 438.dp),
        alignment = AttachmentPanelComponent.Alignment.CENTER,
    ) {
        PicoTheme {
            MemoryGalleryPanel(
                library.records.filter { groupIds?.contains(it.id) ?: true },
                library.loading,
                library.importing,
                library.message,
                importPhotos,
                { session = session.select(it) },
                {
                    session = session.closeGallery()
                    if (embedded && !session.immersive) onGalleryClosed()
                },
                session.selectedId,
                filter,
                { filter = it; groupIds = null },
            )
        }
    }
    val photoPanel = attachmentPanelComponent(
        size = panelSize(640.dp, 436.dp),
        alignment = AttachmentPanelComponent.Alignment.CENTER,
    ) {
        PicoTheme {
            library.records.firstOrNull { it.id == session.selectedId }?.let {
                SpatialPhotoPanel(
                    it,
                    original,
                    if (session.stereoEnabled) stereo else PhotoImageResult.Unavailable,
                    environmentMode,
                )
            }
        }
    }
    val barPanel = attachmentPanelComponent(
        size = panelSize(1160.dp, 96.dp),
        alignment = AttachmentPanelComponent.Alignment.CENTER,
    ) {
        PicoTheme {
            MemoryBar(
                session = session,
                campusAvailable = anchors.campusAvailable && anchors.campusForPhoto && environmentMode == MemoryCampusMode.CAMPUS_3D,
                environmentAvailable = anchors.environmentAvailable,
                onMap = { session = session.returnToEntry() },
                onGallery = {
                    session = session.toggleGallery()
                    roamVisible = false
                    environmentVisible = false
                },
                onPhoto = { session = session.togglePhotoMenu() },
                onCancel = { session = session.cancel() },
                onRoam = { roamVisible = !roamVisible; environmentVisible = false },
                onLocate = { anchors.locatePhoto(); roamVisible = false },
                onEnvironment = { environmentVisible = !environmentVisible; roamVisible = false },
                onAccount = onAccount,
            )
        }
    }
    val optionsPanel = attachmentPanelComponent(
        size = panelSize(520.dp, 144.dp),
        alignment = AttachmentPanelComponent.Alignment.CENTER,
    ) {
        PicoTheme {
            MemoryPhotoOptions(
                session = session,
                stereoAvailable = stereo is PhotoImageResult.Ready,
                canGenerate = original is PhotoImageResult.Ready,
                generationInProgress = generationInProgress,
                generationMessage = generationMessage,
                onVisibility = { session = session.togglePhoto() },
                onStereo = { session = session.setStereo(it) },
                onGenerate = ::generateSpatialPhoto,
                onClose = { session = session.togglePhotoMenu() },
            )
        }
    }
    val roamPanel = attachmentPanelComponent(
        size = panelSize(540.dp, 330.dp),
        alignment = AttachmentPanelComponent.Alignment.CENTER,
    ) {
        PicoTheme {
            MemoryRoamPanel(
                waypoints = waypoints,
                onSelect = { point -> anchors.teleportTo(point); roamVisible = false },
                onClose = { roamVisible = false },
            )
        }
    }
    val environmentPanel = attachmentPanelComponent(
        size = panelSize(540.dp, 276.dp),
        alignment = AttachmentPanelComponent.Alignment.CENTER,
    ) {
        PicoTheme {
            MemoryEnvironmentPanel(
                campusMode = environmentMode,
                flatMapAvailable = anchors.flatMapAssetAvailable,
                campus3DAvailable = anchors.campus3DAssetAvailable,
                loadingMode = environmentLoadingMode,
                locationNote = if (anchors.campusForPhoto) {
                    "照片有燕园 GPS；3D 环境会以拍摄位置为中心。原始 EXIF 不会被修改。"
                } else {
                    "照片没有可用的燕园 GPS；切换校园环境仅用于浏览，不代表照片拍摄位置。"
                },
                message = environmentMessage,
                preset = environmentPreset,
                onCampusMode = ::selectCampusMode,
                onSelect = { preset -> environmentPreset = preset; anchors.applyEnvironment(preset) },
                onClose = { environmentVisible = false },
            )
        }
    }

    LaunchedEffect(galleryRequested, session.immersive) {
        if (embedded && !session.immersive && !session.transitioning && session.galleryVisible != galleryRequested) {
            session = session.copy(galleryVisible = galleryRequested)
        }
    }

    LaunchedEffect(session.pendingId, session.returning, anchors.ready, library.loading, stageActive) {
        if (!stageActive || !anchors.ready || !session.transitioning) return@LaunchedEffect
        if (session.returning) {
            generationJob?.cancel()
            generationInProgress = false
            environmentLoadJob?.cancel()
            environmentLoadingMode = null
            roamVisible = false
            environmentVisible = false
            runMemoryTransition(380) { progress -> anchors.animateExit(progress) }
            session = session.commit()
            environmentMode = MemoryCampusMode.NEUTRAL
            anchors.activateCampusForPhoto(false)
            anchors.resetPhotoLocation()
            onCloseStage()
            return@LaunchedEffect
        }
        if (library.loading) return@LaunchedEffect

        generationJob?.cancel()
        generationInProgress = false
        generationMessage = ""
        val target = library.records.firstOrNull { it.id == session.pendingId }
        if (target == null) {
            library.message = "照片不存在"
            session = session.cancel()
            return@LaunchedEffect
        }

        val coordinates = target.metadata.coordinates
        val mapPoint = coordinates?.let { activeProjection?.project(it.latitude, it.longitude) }
        val campusTarget = mapPoint != null
        val (prepared, preparedStereo, campusReady) = coroutineScope {
            val photo = async { LocalPhotoImages.load(target.photo, 2048) }
            val stereoImage = async { stereoAsset(target)?.let { LocalPhotoImages.load(it, 2048) } }
            val campus = async {
                if (!campusTarget) false else {
                    try {
                        anchors.ensureCampus(MemoryCampusMode.CAMPUS_3D)
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (failure: Exception) {
                        library.message = "燕园 3D 模型加载失败，可在环境设置中尝试 2D 地图"
                        false
                    }
                }
            }
            Triple(photo.await(), stereoImage.await(), campus.await())
        }

        if (prepared !is PhotoImageResult.Ready) {
            library.message = "该照片暂无法解码，原片已保留"
            session = session.cancel()
            return@LaunchedEffect
        }
        if (campusTarget && campusReady) {
            library.message = null
            anchors.focusCampusAt(MemoryCampusCoordinates.fromWgs84(coordinates.latitude, coordinates.longitude))
            anchors.activateCampusForPhoto(true)
            environmentMode = MemoryCampusMode.CAMPUS_3D
            environmentMessage = ""
        } else {
            anchors.activateCampusForPhoto(false)
            anchors.resetPhotoLocation()
            environmentMode = MemoryCampusMode.NEUTRAL
            library.message = when {
                coordinates == null -> "照片没有 GPS，已进入通用照片空间；不会虚构拍摄地点"
                !campusTarget -> "照片 GPS 不在燕园范围内，已进入通用照片空间"
                else -> "燕园模型不可用，已进入通用照片空间"
            }
        }

        val fromMap = mapPoint != null
        try {
            runMemoryTransition(if (fromMap) 650 else 380) { progress ->
                anchors.animateExit(progress)
                if (mapPoint != null) onMapTransition(MemoryMapTransition(mapPoint, progress))
            }
        } finally {
            onMapTransition(null)
        }
        original = prepared
        stereo = (preparedStereo as? PhotoImageResult.Ready)
            ?.takeIf { it.bitmap.width % 2 == 0 } ?: PhotoImageResult.Unavailable
        generationMessage = if (stereo is PhotoImageResult.Ready) {
            "已检测到本机立体缓存"
        } else {
            "景深模型已内置；模拟器使用 LiteRT CPU，头显优先使用 SpatialML"
        }
        groupIds = null
        session = session.commit()
    }

    LaunchedEffect(session, anchors.ready, anchors.campusAvailable, anchors.campusForPhoto, environmentMode) {
        if (anchors.ready) anchors.apply(session, embedded, roamVisible, environmentVisible, environmentMode)
    }
    LaunchedEffect(roamVisible, environmentVisible, session, anchors.ready, environmentMode) {
        if (anchors.ready) anchors.apply(session, embedded, roamVisible, environmentVisible, environmentMode)
    }

    DisposableEffect(anchors) {
        onDispose {
            generationJob?.cancel()
            environmentLoadJob?.cancel()
            anchors.destroy()
        }
    }

    SpatialView(initial = { content, _ ->
        val root = Entity().apply { setName("MemoryStandalone") }
        root.components.set(AccessibilityComponent(label = "回忆空间", value = "已打开").apply {
            isAccessibilityElement = true
        })
        content.setAccessibilityActions(root, semanticId = "memory.stage") { }
        anchors.root = root
        anchors.skybox = createMemorySkybox().also { root.addChild(it.entity) }
        anchors.sun = createMemorySun().also(root::addChild)
        anchors.applyEnvironment(environmentPreset)
        val gallery = Entity().apply {
            setName("MemoryGallery")
            components.set(galleryPanel)
        }
        gallery.components.set(AccessibilityComponent(label = "回忆图库", value = if (session.galleryVisible) "已打开" else "已关闭").apply {
            isAccessibilityElement = true
        })
        content.setAccessibilityActions(gallery, semanticId = "memory.gallery") { }
        anchors.gallery = gallery
        root.addChild(gallery)
        val photo = Entity().apply {
            setName("MemoryPhoto")
            enabled = false
            components.set(photoPanel)
        }
        photo.components.set(AccessibilityComponent(label = "当前回忆照片", value = "已隐藏").apply {
            isAccessibilityElement = true
        })
        content.setAccessibilityActions(photo, semanticId = "memory.photo") { }
        anchors.photo = photo
        root.addChild(photo)
        val hud = AnchorEntity(AnchorTarget.createCameraTarget()).apply {
            setName("MemoryControlDock")
            components[AnchorComponent::class.java]?.trackingMode = AnchorComponent.TrackingMode.CONTINUOUS
        }.also(root::addChild)
        val bar = Entity().apply {
            setName("MemoryBar")
            components.set(barPanel)
            components[TransformComponent::class.java]?.setPosition(Vector3(0f, -0.78f, -1.55f))
        }
        bar.components.set(AccessibilityComponent(label = "回忆空间工具栏", value = "已显示").apply {
            isAccessibilityElement = true
        })
        content.setAccessibilityActions(bar, semanticId = "memory.toolbar") { }
        anchors.bar = bar
        hud.addChild(bar)
        val options = Entity().apply {
            setName("MemoryPhotoOptions")
            enabled = false
            components.set(optionsPanel)
        }
        options.components.set(AccessibilityComponent(label = "照片设置面板", value = "已隐藏").apply {
            isAccessibilityElement = true
        })
        content.setAccessibilityActions(options, semanticId = "memory.photo-options") { }
        anchors.options = options
        root.addChild(options)
        val roam = Entity().apply {
            setName("MemoryRoamPanel")
            enabled = false
            components.set(roamPanel)
        }
        roam.components.set(AccessibilityComponent(label = "校园漫游面板", value = "已隐藏").apply {
            isAccessibilityElement = true
        })
        content.setAccessibilityActions(roam, semanticId = "memory.roam") { }
        anchors.roam = roam
        root.addChild(roam)
        val environment = Entity().apply {
            setName("MemoryEnvironmentPanel")
            enabled = false
            components.set(environmentPanel)
        }
        environment.components.set(AccessibilityComponent(label = "回忆环境设置面板", value = "已隐藏").apply {
            isAccessibilityElement = true
        })
        content.setAccessibilityActions(environment, semanticId = "memory.environment") { }
        anchors.environmentPanel = environment
        root.addChild(environment)
        content.addEntity(root)
        // Entity.loadSuspend must run from work launched by SpatialView's initial scope.
        // The 2D/3D campus assets are inspected here and loaded lazily on GPS entry or user selection.
        anchors.startCampusLoader(scope, context)
        withFrameNanos { }
        anchors.ready = true
        anchors.apply(session, embedded, roamVisible, environmentVisible, environmentMode)
    })
}

private class MemoryAnchors {
    var root: Entity? = null
    var skybox: MemorySkybox? = null
    var sun: Entity? = null
    var gallery: Entity? = null
    var photo: Entity? = null
    var bar: Entity? = null
    var options: Entity? = null
    var roam: Entity? = null
    var environmentPanel: Entity? = null
    var campusAvailable by mutableStateOf(false)
        private set
    var campusForPhoto by mutableStateOf(false)
        private set
    var flatMapAssetAvailable by mutableStateOf(false)
        private set
    var campus3DAssetAvailable by mutableStateOf(false)
        private set
    val environmentAvailable: Boolean get() = flatMapAssetAvailable || campus3DAssetAvailable
    var ready by mutableStateOf(false)
    private var campusOrigin: Entity? = null
    private var flatMapOrigin: Entity? = null
    private var photoPoint = CampusLocalPoint(0f, 0f)
    private var currentPoint = CampusLocalPoint(0f, 0f)
    private data class CampusLoadRequest(val mode: MemoryCampusMode, val result: CompletableDeferred<Boolean>)
    private val campusLoadRequests = Channel<CampusLoadRequest>(Channel.UNLIMITED)
    private var campusLoaderJob: Job? = null

    fun startCampusLoader(scope: CoroutineScope, context: android.content.Context) {
        if (campusLoaderJob != null) return
        flatMapAssetAvailable = MemoryCampusEnvironment.isFlatAvailable(context)
        campus3DAssetAvailable = MemoryCampusEnvironment.isAvailable(context)
        campusLoaderJob = scope.launch {
            for (request in campusLoadRequests) {
                try {
                    val existing = when (request.mode) {
                        MemoryCampusMode.MAP_2D -> flatMapOrigin
                        MemoryCampusMode.CAMPUS_3D -> campusOrigin
                        MemoryCampusMode.NEUTRAL -> null
                    }
                    if (existing != null) {
                        request.result.complete(true)
                        continue
                    }
                    val loaded = when (request.mode) {
                        MemoryCampusMode.MAP_2D -> MemoryCampusEnvironment.loadFlat(context)
                        MemoryCampusMode.CAMPUS_3D -> MemoryCampusEnvironment.load(context)
                        MemoryCampusMode.NEUTRAL -> null
                    }
                    if (loaded == null) {
                        request.result.complete(false)
                        continue
                    }
                    loaded.enabled = false
                    val parent = root
                    if (parent == null) {
                        loaded.destroy(true)
                        request.result.complete(false)
                        continue
                    }
                    parent.addChild(loaded)
                    when (request.mode) {
                        MemoryCampusMode.MAP_2D -> {
                            flatMapOrigin = loaded
                            updateFlatMapTransform()
                        }
                        MemoryCampusMode.CAMPUS_3D -> {
                            campusOrigin = loaded
                            campusAvailable = true
                            updateCampusTransform()
                        }
                        MemoryCampusMode.NEUTRAL -> loaded.destroy(true)
                    }
                    request.result.complete(true)
                } catch (cancelled: CancellationException) {
                    request.result.cancel(cancelled)
                    throw cancelled
                } catch (failure: Exception) {
                    request.result.completeExceptionally(failure)
                }
            }
        }
    }

    suspend fun ensureCampus(mode: MemoryCampusMode): Boolean {
        if (mode == MemoryCampusMode.NEUTRAL) return true
        if (mode == MemoryCampusMode.MAP_2D && flatMapOrigin != null) return true
        if (mode == MemoryCampusMode.CAMPUS_3D && campusOrigin != null) return true
        if (mode == MemoryCampusMode.MAP_2D && !flatMapAssetAvailable) return false
        if (mode == MemoryCampusMode.CAMPUS_3D && !campus3DAssetAvailable) return false
        val request = CompletableDeferred<Boolean>()
        campusLoadRequests.send(CampusLoadRequest(mode, request))
        return request.await()
    }

    fun activateCampusForPhoto(enabled: Boolean) {
        campusForPhoto = enabled && campusAvailable
    }

    fun focusCampusAt(point: CampusLocalPoint) {
        photoPoint = point
        currentPoint = point
        updateCampusTransform()
        updatePhotoPosition()
    }

    fun resetPhotoLocation() {
        photoPoint = CampusLocalPoint(0f, 0f)
        currentPoint = photoPoint
        updateCampusTransform()
        updatePhotoPosition()
    }

    fun teleportTo(point: CampusLocalPoint) {
        if (!campusAvailable || !campusForPhoto) return
        currentPoint = point
        updateCampusTransform()
        updatePhotoPosition()
    }

    fun locatePhoto() = teleportTo(photoPoint)

    private fun updateCampusTransform() {
        campusOrigin?.components?.get(TransformComponent::class.java)
            ?.setPosition(MemoryCampusEnvironment.focusTransform(currentPoint))
    }

    private fun updateFlatMapTransform() {
        position(flatMapOrigin, Vector3(0f, .28f, -2.8f))
        scale(flatMapOrigin, 1.45f)
    }

    private fun updatePhotoPosition() {
        val relativeX = photoPoint.x - currentPoint.x
        val relativeZ = photoPoint.z - currentPoint.z
        position(photo, Vector3(relativeX - .35f, 1.52f, relativeZ - 2.1f))
    }

    fun applyEnvironment(preset: MemoryEnvironmentPreset) {
        applyMemoryEnvironment(preset, skybox, sun)
    }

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

    fun apply(
        state: MemorySession,
        embedded: Boolean,
        roamVisible: Boolean,
        environmentVisible: Boolean,
        environmentMode: MemoryCampusMode,
    ) {
        position(gallery, if (state.immersive) Vector3(.72f, 1.48f, -1.75f) else if (embedded) Vector3(.73f, 1.5f, -1.75f) else Vector3(0f, 1.45f, -1.65f))
        updatePhotoPosition()
        updateFlatMapTransform()
        position(options, Vector3(-.45f, 1.05f, -1.8f))
        position(roam, Vector3(.68f, 1.32f, -1.8f))
        position(environmentPanel, Vector3(-.68f, 1.18f, -1.8f))
        val immersive = state.immersive
        campusOrigin?.enabled = immersive && environmentMode == MemoryCampusMode.CAMPUS_3D
        flatMapOrigin?.enabled = immersive && environmentMode == MemoryCampusMode.MAP_2D
        // Full Stage disables real-world passthrough: always provide a virtual backdrop.
        skybox?.entity?.enabled = immersive
        sun?.enabled = immersive
        gallery?.enabled = state.galleryVisible
        photo?.enabled = state.immersive && state.photoVisible
        bar?.enabled = !embedded || state.immersive || state.transitioning
        options?.enabled = state.immersive && state.photoMenuVisible && !state.transitioning
        roam?.enabled = state.immersive && roamVisible && campusForPhoto && environmentMode == MemoryCampusMode.CAMPUS_3D && !state.transitioning
        environmentPanel?.enabled = state.immersive && environmentVisible && !state.transitioning
        gallery?.components?.get(AccessibilityComponent::class.java)?.value = if (state.galleryVisible) "已显示" else "已隐藏"
        photo?.components?.get(AccessibilityComponent::class.java)?.value = if (state.immersive && state.photoVisible) "已显示" else "已隐藏"
        bar?.components?.get(AccessibilityComponent::class.java)?.value = if (!embedded || state.immersive || state.transitioning) "已显示" else "已隐藏"
        options?.components?.get(AccessibilityComponent::class.java)?.value = if (state.immersive && state.photoMenuVisible && !state.transitioning) "已显示" else "已隐藏"
        roam?.components?.get(AccessibilityComponent::class.java)?.value = if (state.immersive && roamVisible && campusForPhoto && environmentMode == MemoryCampusMode.CAMPUS_3D && !state.transitioning) "已显示" else "已隐藏"
        environmentPanel?.components?.get(AccessibilityComponent::class.java)?.value = if (state.immersive && environmentVisible && !state.transitioning) "已显示 · ${environmentMode.label}" else "已隐藏"
        if (!state.transitioning) {
            scale(gallery, 1f)
            scale(photo, 1f)
        }
    }

    fun destroy() {
        campusLoadRequests.close()
        campusLoaderJob?.cancel()
        campusLoaderJob = null
        root?.destroy()
        root = null
        ready = false
        campusOrigin = null
        flatMapOrigin = null
        campusAvailable = false
        campusForPhoto = false
    }
}
