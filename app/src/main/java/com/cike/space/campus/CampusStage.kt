package com.cike.space.campus

import android.os.SystemClock
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.size
import androidx.compose.ui.res.painterResource
import com.cike.space.account.AccountPanel
import com.cike.space.core.preferences.SpacePreferences
import com.cike.space.R
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import com.pico.spatial.ui.design.windows.Toolbar
import com.pico.spatial.ui.design.windows.ToolbarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.pico.spatial.core.ecs.AttachmentPanelComponent
import com.pico.spatial.core.ecs.AccessibilityComponent
import com.pico.spatial.core.ecs.CollisionComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.InteractableComponent
import com.pico.spatial.core.ecs.LookAtComponent
import com.pico.spatial.core.ecs.LookAtForwardDirection
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.ViewCoordinateSpace
import com.pico.spatial.core.ecs.resource.MeshModel
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicsMaterialResource
import com.pico.spatial.core.ecs.resource.ShapeResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.tracking.hmd.HMDTrackingProvider
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.content.AttachmentPanelStyle
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.content.attachmentPanelComponent
import com.pico.spatial.ui.foundation.content.panelSize
import com.pico.spatial.ui.foundation.content.setAccessibilityActions
import com.pico.spatial.ui.foundation.layout.requiredDepth
import com.pico.spatial.ui.foundation.layout.zOffset
import com.pico.spatial.ui.geometry.Offset3D
import com.pico.spatial.ui.foundation.gesture.data.InteractionKind
import com.pico.spatial.ui.foundation.gesture.TargetEntity
import com.pico.spatial.ui.foundation.gesture.detectSpatialDragGesture
import com.pico.spatial.ui.foundation.gesture.detectSpatialTapGesture
import com.pico.spatial.ui.foundation.gesture.detectSpatialTransformGesture
import com.pico.spatial.ui.platform.LengthUnit
import com.pico.spatial.ui.platform.Material
import com.pico.spatial.ui.platform.ViewPoint
import com.pico.spatial.ui.platform.LocalPhysicalLengthConverter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.key
import com.cike.space.core.location.FlatMapPoint
import com.cike.space.memory.marker.MemoryMapGroup
import com.cike.space.memory.marker.MemoryMapTransition
import com.cike.space.memory.marker.MemoryMapThumbnail

private const val TAG = "CikeYanyuan"
private const val CAMPUS_NAME = "CampusTabletop"
private const val BUILDING_DETAILS_ATTACHMENT_ID = "building_details"
private const val CAMPUS_LAYERS_ATTACHMENT_ID = "campus_layers"
private const val CAMPUS_SEARCH_ATTACHMENT_ID = "campus_search"
private const val CAMPUS_GALLERY_ATTACHMENT_ID = "campus_gallery"
private const val CAMPUS_ACCOUNT_ATTACHMENT_ID = "campus_account"
private const val CAMPUS_SELECTOR_ATTACHMENT_ID = "campus_selector"

private fun createCampusVectorMapEntity(map: CampusMap): Entity {
    val root = Entity().apply { setName("CampusVectorMap") }
    map.renderLayers.forEach { layer ->
        if (layer.vertices.isEmpty() || layer.triangles.isEmpty()) return@forEach
        val mesh = MeshResource.createWithMeshModel(
            MeshModel(layer.vertices, layer.triangles),
            name = "Campus layer ${layer.name}",
        )
        val color = layer.color
        val material = UnlitMaterial.create().apply {
            setBaseColor(Color4(
                ((color shr 16) and 0xff) / 255f,
                ((color shr 8) and 0xff) / 255f,
                (color and 0xff) / 255f,
                ((color ushr 24) and 0xff) / 255f,
            ))
        }
        root.addChild(Entity().apply {
            setName("CampusLayer:${layer.name}")
            components.set(ModelComponent(mesh, material))
        })
    }
    return root
}

@Composable
fun CampusStage(visible: Boolean, memoryMode: Boolean, accountOpen: Boolean, onAccount: (Boolean) -> Unit, onMemory: () -> Unit,
    memoryGroups: List<MemoryMapGroup> = emptyList(), memoryTransition: MemoryMapTransition? = null,
    onMemoryGroup: (MemoryMapGroup) -> Unit = {},
    volumetric: Boolean = false,
    selectedMemoryId: java.util.UUID? = null,
    galleryContent: (@Composable () -> Unit)? = null,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val lengths = LocalPhysicalLengthConverter.current
    val preferences = remember(context) { SpacePreferences(context) }
    val campusPreferences = remember(context) { com.cike.space.core.preferences.CampusSelectionPreferences(context) }
    val tuning = remember(context) { com.cike.space.core.preferences.SpaceTuningStore(context) }
    val repository = remember(context) { CampusDataRepository(context) }
    val bundledCatalog = remember(repository) { repository.bundledCatalog() }
    var catalog by remember { mutableStateOf(bundledCatalog) }
    var selectedCampus by remember { mutableStateOf(bundledCatalog.defaultCampus()) }
    var bundle by remember { mutableStateOf(repository.bundledYanyuanBundle()) }
    var selectorOpen by remember { mutableStateOf(false) }
    var loadingCampusId by remember { mutableStateOf<String?>(null) }
    var campusError by remember { mutableStateOf<String?>(null) }
    val preview = context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0
    val yanyuanTabletop = remember(context) { YanyuanTabletopModel(context.assets) }
    var map by remember(context) { mutableStateOf(readCampusMap(context)) }
    val schedule = remember(selectedCampus.id, bundle.eventsJson, map.buildings) {
        CampusScheduleSample.fromEvents(bundle.eventsJson, map.buildings.map { it.name }, bundle.eventsSource)
    }
    val timeline = remember(selectedCampus.id) { CampusTimeline() }
    var showCourses by remember { mutableStateOf(true) }
    var showActivities by remember { mutableStateOf(true) }
    val counts = filterBuildingCountsByLayers(
        schedule.counts(timeline.selected), showCourses = showCourses, showActivities = showActivities,
    )
    val campus = remember(volumetric, selectedCampus.id) { TabletopModel(volumetric) }
    var tiledYanyuan by remember(campus) { mutableStateOf<YanyuanTabletopModel.Loaded?>(null) }
    LaunchedEffect(tiledYanyuan) {
        tiledYanyuan?.let { yanyuanTabletop.attachBuildings(it) }
    }
    var layersOpen by remember { mutableStateOf(false) }
    var searchOpen by remember { mutableStateOf(false) }
    val searchOverlay = remember(volumetric) { LayerOverlay(volumetric) }
    val galleryOverlay = remember(volumetric) { LayerOverlay(volumetric) }
    val layerOverlay = remember(volumetric) { LayerOverlay(volumetric) }
    val campusSelectorOverlay = remember(volumetric) { LayerOverlay(volumetric) }
    val accountOverlay = remember(volumetric) { LayerOverlay(volumetric) }
    val scope = rememberCoroutineScope()
    val gesture = remember { GestureSettle() }
    val memoryAvailable = selectedCampus.id == "yanyuan" && galleryContent != null
    fun closeGallery() { if (memoryMode && galleryContent != null) onMemory() }
    val openSearch: () -> Unit = { closeGallery(); selectorOpen = false; campusSelectorOverlay.setOpen(false); layersOpen = false; onAccount(false); campus.dismissBuilding(); searchOpen = true }
    val openLayers: () -> Unit = { closeGallery(); selectorOpen = false; campusSelectorOverlay.setOpen(false); searchOpen = false; onAccount(false); campus.dismissBuilding(); layersOpen = true }
    val openAccount: () -> Unit = { closeGallery(); selectorOpen = false; campusSelectorOverlay.setOpen(false); searchOpen = false; layersOpen = false; campus.dismissBuilding(); onAccount(true) }
    val openCampusSelector: () -> Unit = { closeGallery(); searchOpen = false; layersOpen = false; onAccount(false); campus.dismissBuilding(); campusError = null; selectorOpen = true }
    val toggleMemory: () -> Unit = { searchOpen = false; layersOpen = false; selectorOpen = false; onAccount(false); campus.dismissBuilding(); if (memoryAvailable) onMemory() }
    val target = remember { TargetEntity.any { it.getName() == CAMPUS_NAME } }

    LaunchedEffect(Unit) {
        catalog = repository.refreshCatalog()
        val savedCampus = catalog.campus(campusPreferences.selectedCampusId)?.takeIf { it.mapAvailable } ?: catalog.defaultCampus()
        loadingCampusId = savedCampus.id
        runCatching {
            val loaded = repository.loadCampusBundle(savedCampus)
            val parsedMap = if (savedCampus.id == "yanyuan") readCampusMap(context)
                else withContext(Dispatchers.Default) { CampusMapParser.parse(savedCampus, loaded.mapGeoJson) }
            loaded to parsedMap
        }
            .onSuccess { (loaded, parsedMap) ->
                map = parsedMap
                bundle = loaded
                selectedCampus = savedCampus
                campusPreferences.setCampus(savedCampus.id)
            }
            .onFailure { failure ->
                Log.w(TAG, "Could not restore saved campus ${savedCampus.id}; keeping bundled Yanyuan", failure)
                campusPreferences.setCampus("yanyuan")
                if (savedCampus.id == "yanyuan") runCatching { repository.bundledYanyuanBundle() }.onSuccess { bundle = it }
            }
        loadingCampusId = null
    }

    fun selectCampus(option: CampusOption) {
        if (loadingCampusId != null || !option.mapAvailable) return
        if (option.id == selectedCampus.id) { selectorOpen = false; return }
        scope.launch {
            loadingCampusId = option.id
            campusError = null
            try {
                val nextBundle = repository.loadCampusBundle(option)
                val nextMap = if (option.id == "yanyuan") readCampusMap(context)
                    else withContext(Dispatchers.Default) { CampusMapParser.parse(option, nextBundle.mapGeoJson) }
                map = nextMap
                bundle = nextBundle
                selectedCampus = option
                campusPreferences.setCampus(option.id)
                selectorOpen = false
                if (memoryMode && galleryContent != null) onMemory()
            } catch (failure: Exception) {
                campusError = failure.message ?: "校区数据加载失败，请检查网络后重试。"
                Log.w(TAG, "Campus switch failed: ${option.id}", failure)
            } finally {
                loadingCampusId = null
            }
        }
    }

    LaunchedEffect(tuning.values.modelScale, campus) { campus.setModelScaleFactor(tuning.values.modelScale) }
    LaunchedEffect(tuning.values.panelScale, campus) { campus.setPanelScaleFactor(tuning.values.panelScale) }
    val panelScale = tuning.values.panelScale
    val bubbleScale = tuning.values.bubbleScale
    val timePanel = attachmentPanelComponent(
        size = panelSize(1000.dp, 116.dp),
        alignment = AttachmentPanelComponent.Alignment.CENTER,
    ) { PicoTheme { TimelinePanel(timeline, schedule) } }
    val toolbarPanel = attachmentPanelComponent(
        size = panelSize(1000.dp, 96.dp),
        alignment = AttachmentPanelComponent.Alignment.CENTER,
    ) { PicoTheme {
        BottomActionBar(
            campusLabel = selectedCampus.displayName,
            onCampusSelector = openCampusSelector,
            onReset = campus::reset,
            onAccount = openAccount,
            onLayers = openLayers,
            onSearch = openSearch,
            showWeather = preferences.showWeather,
            memoryMode = memoryMode,
            onMemory = toggleMemory,
            joined = preferences.showTimeline,
            memoryAvailable = memoryAvailable,
        )
    } }
    val accountPanelSize = panelSize(510.dp, 600.dp)
    val detailsPanelSize = panelSize(420.dp, 240.dp)
    val layersPanelSize = panelSize(500.dp, 500.dp)
    val searchPanelSize = panelSize(500.dp, 500.dp)
    val galleryPanelSize = panelSize(480.dp, 438.dp)
    val campusSelectorPanelSize = panelSize(620.dp, 680.dp)
    LaunchedEffect(timePanel, toolbarPanel, campus) {
        if (!volumetric) campus.updateAttachmentPanels(timePanel, toolbarPanel)
    }
    fun metres(delta: Offset3D): Vector3 = with(density) {
        Vector3(
            lengths.dpToLength(delta.x.toDp(), LengthUnit.Meters),
            lengths.dpToLength((-delta.y).toDp(), LengthUnit.Meters),
            lengths.dpToLength(delta.z.toDp(), LengthUnit.Meters),
        )
    }

    DisposableEffect(campus) {
        onDispose { accountOverlay.detach(); layerOverlay.detach(); searchOverlay.detach(); galleryOverlay.detach(); campusSelectorOverlay.detach(); campus.close() }
    }
    LaunchedEffect(visible) {
        campus.setVisible(visible)
        if (!visible) {
            layersOpen = false
            selectorOpen = false
            layerOverlay.setOpen(false)
            campusSelectorOverlay.setOpen(false)
            onAccount(false)
        }
    }
    LaunchedEffect(layersOpen, searchOpen, memoryMode, accountOpen, selectorOpen, campus.selectedBuilding, visible, preferences.showTimeline, galleryContent) {
        campus.updateAccessibilityState(
            visible = visible,
            layersOpen = layersOpen,
            searchOpen = searchOpen,
            galleryOpen = visible && memoryMode && memoryAvailable,
            accountOpen = visible && accountOpen,
            selectorOpen = visible && selectorOpen,
            selectedBuildingName = campus.selectedBuilding?.name,
            timelineVisible = preferences.showTimeline,
        )
    }
    LaunchedEffect(searchOpen, visible) { searchOverlay.setOpen(visible && searchOpen) }
    LaunchedEffect(selectorOpen, visible) { campusSelectorOverlay.setOpen(visible && selectorOpen) }
    LaunchedEffect(memoryMode, visible, memoryAvailable) { galleryOverlay.setOpen(visible && memoryMode && memoryAvailable) }
    LaunchedEffect(memoryTransition) { campus.setMemoryTransition(memoryTransition) }
    if (visible && memoryMode && memoryAvailable && campus.markersReady) {
        memoryGroups.forEach { group ->
            key(group.key, selectedMemoryId) {
                val panel = attachmentPanelComponent(style = AttachmentPanelStyle(backgroundMaterial = Material.None), size = panelSize(124.dp * bubbleScale, 104.dp * bubbleScale), alignment = AttachmentPanelComponent.Alignment.CENTER) {
                    PicoTheme { MemoryMapThumbnail(group, group.records.any { it.id == selectedMemoryId }) { onMemoryGroup(group) } }
                }
                DisposableEffect(campus, group.key, panel) {
                    val marker = campus.addMemoryMarker(group.point, panel)
                    onDispose { campus.removeMemoryMarker(marker) }
                }
            }
        }
    }
    if (visible && !memoryMode && campus.markersReady) {
        counts.forEach { count ->
            key(count.building) {
                val panel = attachmentPanelComponent(style = AttachmentPanelStyle(backgroundMaterial = Material.None), size = panelSize((if (volumetric) 207 else 148).dp * bubbleScale, (if (volumetric) 78 else 56).dp * bubbleScale), alignment = AttachmentPanelComponent.Alignment.CENTER) {
                    PicoTheme { BuildingBubble(count, campus.selectedBuilding?.name == count.building, if (volumetric) 1.4f else 1f) { campus.selectByName(count.building) } }
                }
                DisposableEffect(campus, count.building, panel) {
                    val marker = campus.addScheduleMarker(count, panel, lengths.dpToLength((if (volumetric) 207 else 148).dp * bubbleScale, LengthUnit.Meters), lengths.dpToLength((if (volumetric) 78 else 56).dp * bubbleScale, LengthUnit.Meters))
                    onDispose { marker?.let(campus::removeScheduleMarker) }
                }
                LaunchedEffect(count) { campus.updateScheduleCount(count) }
            }
        }
    }
    LaunchedEffect(accountOpen) {
        accountOverlay.setOpen(accountOpen)
        if (accountOpen) { selectorOpen = false; campusSelectorOverlay.setOpen(false) }
        if (accountOpen) {
            layersOpen = false
            layerOverlay.setOpen(false)
        }
    }
    LaunchedEffect(layersOpen) {
        layerOverlay.setOpen(layersOpen)
        if (layersOpen) { selectorOpen = false; campusSelectorOverlay.setOpen(false) }
        if (layersOpen && accountOpen) onAccount(false)
    }
    LaunchedEffect(preferences.showTimeline) { campus.setTimelineVisible(preferences.showTimeline) }
    LaunchedEffect(timeline) {
        while (isActive) {
            timeline.refresh()
            delay(15_000L)
        }
    }
    LaunchedEffect(campus) {
        val provider = HMDTrackingProvider()
        try {
            Log.i(TAG, "Panel head tracking: ${provider.start()}")
            while (isActive) {
                provider.latestData?.hmdPose?.position?.let { campus.updateViewer(it); accountOverlay.updateViewer(it); layerOverlay.updateViewer(it); searchOverlay.updateViewer(it); galleryOverlay.updateViewer(it); campusSelectorOverlay.updateViewer(it) }
                delay(80L)
            }
        } catch (cancelled: CancellationException) { throw cancelled }
        catch (failure: Exception) { Log.w(TAG, "Using default viewer position", failure) }
        finally { provider.stop() }
    }
    if (!volumetric) TablePlacement(campus)
    if (volumetric && visible) {
        Toolbar(followViewpoints = ViewPoint.All, focusable = true, contentConfiguration = ToolbarDefaults.contentConfiguration(enableMaterial = false, backgroundColor = CampusDesign.Panel, cornerSize = 28.dp, contentPadding = PaddingValues(0.dp))) {
            Column(Modifier.clip(RoundedCornerShape(28.dp)).background(CampusDesign.Panel)) {
                if (preferences.showTimeline) {
                    Box(Modifier.size(1000.dp * panelScale, 116.dp * panelScale)) { TimelinePanel(timeline, schedule) }
                }
                Box(Modifier.size(1000.dp * panelScale, 96.dp * panelScale)) {
                    BottomActionBar(
                        campusLabel = selectedCampus.displayName,
                        onCampusSelector = openCampusSelector,
                        onReset = campus::reset,
                        onAccount = openAccount,
                        onLayers = openLayers,
            onSearch = openSearch,
                        showWeather = preferences.showWeather,
                        memoryMode = memoryMode,
                        onMemory = toggleMemory,
                        joined = preferences.showTimeline,
                        memoryAvailable = memoryAvailable,
                    )
                }
            }
        }
    }
    val sceneModifier = if (volumetric) {
        Modifier.fillMaxSize().requiredDepth(lengths.lengthToDp(1.65f, LengthUnit.Meters))
    } else {
        Modifier.zOffset { lengths.lengthToDp(-3f, LengthUnit.Meters).toPx() }
            .requiredSize(
                width = lengths.lengthToDp(2.5f, LengthUnit.Meters),
                height = lengths.lengthToDp(2.2f, LengthUnit.Meters),
            )
            .requiredDepth(lengths.lengthToDp(6f, LengthUnit.Meters))
    }

    key(selectedCampus.id) {
    SpatialView(
        modifier = sceneModifier
            .pointerInput(campus, density, lengths) {
                detectSpatialDragGesture(
                    context = context,
                    targetedToEntity = target,
                    onDragEnd = { campus.endGesture("drag") },
                    onDragCancel = { campus.endGesture("drag cancel") },
                ) { gesture ->
                    val delta = metres(gesture.dragAmount)
                    if (gesture.interactionKind == InteractionKind.Poke) {
                        campus.move(Vector3.ZERO, yawDelta = delta.x * 160f)
                    } else {
                        campus.move(delta)
                    }
                }
            }
            .pointerInput(campus, density, lengths) {
                detectSpatialTransformGesture(
                    context = context,
                    targetedToEntity = target,
                ) { input ->
                    val yaw = input.rotation.toQuaternion().toEulerAngles().yaw
                    campus.move(metres(input.dragAmount), yawDelta = yaw, scaleRatio = input.scaleValue)
                    gesture.settle?.cancel()
                    gesture.settle = scope.launch {
                        delay(200L)
                        campus.endGesture("transform")
                    }
                }
            }
            .pointerInput(campus, memoryMode, searchOpen, layersOpen, accountOpen) {
                detectSpatialTapGesture(
                    context = context,
                    targetedToEntity = target,
                    onTap = { if (!memoryMode && !searchOpen && !layersOpen && !accountOpen) campus.tap(it.position) },
                )
            },
        // Keep this as a SpatialView attachment: attachmentPanelComponent() is a one-shot
        // factory and its content does not update after the component is mounted on an Entity.
        attachments = {
            AttachmentPanel(
                id = CAMPUS_SEARCH_ATTACHMENT_ID,
                style = AttachmentPanelStyle(backgroundMaterial = Material.None, cornerRadius = 26.dp),
                size = searchPanelSize,
                alignment = AttachmentPanelComponent.Alignment.CENTER,
            ) { PicoTheme { if (searchOpen) CampusSearchPanel(campus.buildingNames, { name -> searchOpen = false; campus.selectByName(name) }, { searchOpen = false }) } }
            if (galleryContent != null) AttachmentPanel(
                id = CAMPUS_GALLERY_ATTACHMENT_ID,
                style = AttachmentPanelStyle(backgroundMaterial = Material.None, cornerRadius = 22.dp),
                size = galleryPanelSize,
                alignment = AttachmentPanelComponent.Alignment.CENTER,
            ) { PicoTheme { if (memoryMode) galleryContent() } }
            AttachmentPanel(
                id = CAMPUS_SELECTOR_ATTACHMENT_ID,
                style = AttachmentPanelStyle(backgroundMaterial = Material.None, cornerRadius = 26.dp),
                size = campusSelectorPanelSize,
                alignment = AttachmentPanelComponent.Alignment.CENTER,
            ) {
                PicoTheme {
                    if (selectorOpen) CampusSelectorPanel(
                        catalog = catalog,
                        selectedCampusId = selectedCampus.id,
                        loadingCampusId = loadingCampusId,
                        errorMessage = campusError,
                        onSelect = ::selectCampus,
                        onClose = { selectorOpen = false },
                    )
                }
            }
            AttachmentPanel(
                id = CAMPUS_LAYERS_ATTACHMENT_ID,
                style = AttachmentPanelStyle(backgroundMaterial = Material.None, cornerRadius = 26.dp),
                size = layersPanelSize,
                alignment = AttachmentPanelComponent.Alignment.CENTER,
            ) {
                PicoTheme {
                    CampusLayersPanel(
                        showCourses = showCourses,
                        onShowCoursesChange = { showCourses = it },
                        showActivities = showActivities,
                        onShowActivitiesChange = { showActivities = it },
                        onClose = { layersOpen = false },
                    )
                }
            }
            AttachmentPanel(
                id = CAMPUS_ACCOUNT_ATTACHMENT_ID,
                style = AttachmentPanelStyle(backgroundMaterial = Material.None, cornerRadius = 28.dp),
                size = accountPanelSize,
                alignment = AttachmentPanelComponent.Alignment.CENTER,
            ) { PicoTheme {
                AccountPanel(
                    preferences = preferences, campusName = selectedCampus.displayName, version = "开发版",
                    onClose = { onAccount(false) }, debugToolsAvailable = preview, tuning = tuning,
                    dataStatus = "地图 ${bundle.mapSource} · 活动 ${bundle.eventsSource}", dataUpdatedAt = bundle.generatedAt.ifBlank { "—" },
                ) { Image(painterResource(R.drawable.cike_brand_mark), contentDescription = "此课", modifier = Modifier.size(36.dp)) }
            } }
            AttachmentPanel(
                id = BUILDING_DETAILS_ATTACHMENT_ID,
                style = AttachmentPanelStyle(backgroundMaterial = Material.None, cornerRadius = 22.dp),
                size = detailsPanelSize,
                alignment = AttachmentPanelComponent.Alignment.BOTTOM_CENTER,
            ) {
                PicoTheme {
                    campus.selectedBuilding?.let { building ->
                        BuildingPanel(
                            building = building,
                            items = schedule.active(timeline.selected).filter { row -> row.building == building.name },
                            sampleLabel = schedule.label,
                            preview = schedule.label == "模拟数据",
                            onClose = campus::dismissBuilding,
                        )
                    }
                }
            }
        },
        initial = { content, attachments ->
            val started = System.nanoTime()
            try {
                val yanyuanModel = if (selectedCampus.id == "yanyuan") yanyuanTabletop.load() else null
                val model = yanyuanModel?.root ?: createCampusVectorMapEntity(map)
                val stageOrigin = Entity()
                val root = Entity().apply { setName(CAMPUS_NAME) }
                root.components.set(AccessibilityComponent(label = "${selectedCampus.schoolName} · ${selectedCampus.name}校园沙盘", value = if (visible) "可见" else "已隐藏").apply {
                    isAccessibilityElement = true
                })
                content.setAccessibilityActions(root, semanticId = "campus.map") { }
                campus.bind(stageOrigin)
                stageOrigin.addChild(root)
                root.addChild(model)
                val sortedCount = if (yanyuanModel?.is3d == true) 0 else CampusHudLayer.placeMapBehindUi(model)
                Log.i(TAG, "HUD render ordering: $sortedCount campus renderables")
                val boardShape = ShapeResource.createBox(map.size)
                    .offsetByTranslation(Vector3(0f, map.size.y / 2, 0f))
                root.components.set(
                    CollisionComponent(listOf(boardShape), PhysicsMaterialResource()),
                )
                root.components.set(InteractableComponent())
                val timeAnchor = Entity().apply {
                    setName("CampusTimeline")
                    components.set(timePanel)
                }
                timeAnchor.components.set(AccessibilityComponent(label = "校园时间轴", value = if (visible && preferences.showTimeline) "可见" else "已隐藏").apply {
                    isAccessibilityElement = true
                })
                content.setAccessibilityActions(timeAnchor, semanticId = "campus.timeline") { }
                val toolbarAnchor = Entity().apply {
                    setName("CampusToolbar")
                    components.set(toolbarPanel)
                }
                toolbarAnchor.components.set(AccessibilityComponent(label = "校园操作栏", value = if (visible) "可见" else "已隐藏").apply {
                    isAccessibilityElement = true
                })
                content.setAccessibilityActions(toolbarAnchor, semanticId = "campus.toolbar") { }
                val layersAnchor = attachments.entity(CAMPUS_LAYERS_ATTACHMENT_ID)
                    ?: throw IllegalStateException("Missing $CAMPUS_LAYERS_ATTACHMENT_ID attachment")
                layersAnchor.setName("CampusLayers")
                layersAnchor.enabled = false
                layersAnchor.components.set(AccessibilityComponent(label = "校园图层面板", value = "已关闭").apply {
                    isAccessibilityElement = true
                })
                content.setAccessibilityActions(layersAnchor, semanticId = "campus.layers") { }
                stageOrigin.addChild(layersAnchor)
                layerOverlay.attach(stageOrigin, layersAnchor)
                val searchAnchor = attachments.entity(CAMPUS_SEARCH_ATTACHMENT_ID) ?: error("Missing search attachment")
                searchAnchor.setName("CampusSearch")
                searchAnchor.components.set(AccessibilityComponent(label = "校园搜索面板", value = "已关闭").apply {
                    isAccessibilityElement = true
                })
                content.setAccessibilityActions(searchAnchor, semanticId = "campus.search") { }
                stageOrigin.addChild(searchAnchor)
                searchOverlay.attach(stageOrigin, searchAnchor)
                val campusSelectorAnchor = attachments.entity(CAMPUS_SELECTOR_ATTACHMENT_ID)
                    ?: error("Missing $CAMPUS_SELECTOR_ATTACHMENT_ID attachment")
                campusSelectorAnchor.setName("CampusSelector")
                campusSelectorAnchor.enabled = false
                campusSelectorAnchor.components.set(AccessibilityComponent(label = "学校与校区选择面板", value = "已关闭").apply {
                    isAccessibilityElement = true
                })
                content.setAccessibilityActions(campusSelectorAnchor, semanticId = "campus.selector") { }
                stageOrigin.addChild(campusSelectorAnchor)
                campusSelectorOverlay.attach(stageOrigin, campusSelectorAnchor)
                var galleryAnchor: Entity? = null
                if (galleryContent != null) {
                    val galleryEntity = attachments.entity(CAMPUS_GALLERY_ATTACHMENT_ID) ?: error("Missing gallery attachment")
                    galleryAnchor = galleryEntity
                    galleryEntity.setName("MemoryGallery")
                    galleryEntity.components.set(AccessibilityComponent(label = "回忆图库面板", value = "已关闭").apply {
                        isAccessibilityElement = true
                    })
                    content.setAccessibilityActions(galleryEntity, semanticId = "campus.gallery") { }
                    stageOrigin.addChild(galleryEntity)
                    galleryOverlay.attach(stageOrigin, galleryEntity)
                }
                val detailsAnchor = attachments.entity(BUILDING_DETAILS_ATTACHMENT_ID)
                    ?: throw IllegalStateException("Missing $BUILDING_DETAILS_ATTACHMENT_ID attachment")
                detailsAnchor.setName("BuildingDetails")
                detailsAnchor.enabled = false
                detailsAnchor.components.set(AccessibilityComponent(label = "建筑详情面板", value = "未选择建筑").apply {
                    isAccessibilityElement = true
                })
                content.setAccessibilityActions(detailsAnchor, semanticId = "campus.building-details") { }
                if (volumetric) {
                    // Use the same native viewer-facing rule as the building bubbles.
                    detailsAnchor.components.set(LookAtComponent().apply {
                        lookAtForwardDirection = LookAtForwardDirection.POSITIVE_Z
                        alignLocalUpToWorldUp = true
                        setViewerAsTarget()
                    })
                }
                if (!volumetric) {
                    stageOrigin.addChild(createCampusControlDock(timeAnchor, toolbarAnchor, lengths.dpToLength(108.dp, LengthUnit.Meters)))
                } else {
                    // The native Toolbar owns window-relative placement.
                    stageOrigin.addChild(timeAnchor)
                    stageOrigin.addChild(toolbarAnchor)
                    timeAnchor.components.remove(AttachmentPanelComponent::class.java)
                    toolbarAnchor.components.remove(AttachmentPanelComponent::class.java)
                }
                stageOrigin.addChild(detailsAnchor)
                val accountAnchor = attachments.entity(CAMPUS_ACCOUNT_ATTACHMENT_ID)
                    ?: error("Missing $CAMPUS_ACCOUNT_ATTACHMENT_ID attachment")
                accountAnchor.setName("CampusAccount")
                accountAnchor.enabled = false
                accountAnchor.components.set(AccessibilityComponent(label = "校园账户面板", value = "已关闭").apply {
                    isAccessibilityElement = true
                })
                content.setAccessibilityActions(accountAnchor, semanticId = "campus.account") { }
                stageOrigin.addChild(accountAnchor)
                accountOverlay.attach(stageOrigin, accountAnchor)
                campus.bindAttachmentAnchors(timeAnchor, toolbarAnchor)
                campus.bindPanelScaleTargets(listOfNotNull(timeAnchor, toolbarAnchor, layersAnchor, searchAnchor, campusSelectorAnchor, galleryAnchor, detailsAnchor, accountAnchor))
                campus.bindAccessibilityOwners(
                    root = root,
                    timeline = timeAnchor,
                    toolbar = toolbarAnchor,
                    layers = layersAnchor,
                    search = searchAnchor,
                    gallery = galleryAnchor,
                    campusSelector = campusSelectorAnchor,
                    details = detailsAnchor,
                    account = accountAnchor,
                    visible = visible,
                    layersOpen = layersOpen,
                    searchOpen = searchOpen,
                    galleryOpen = visible && memoryMode && memoryAvailable,
                    accountOpen = visible && accountOpen,
                    selectorOpen = visible && selectorOpen,
                    selectedBuildingName = campus.selectedBuilding?.name,
                    timelineVisible = preferences.showTimeline,
                )
                content.addEntity(stageOrigin)
                campus.attach(root, map, timeAnchor, toolbarAnchor, detailsAnchor) { point ->
                    val stagePoint = content.convertPosition(
                        Vector3(point.x, point.y, point.z),
                        ViewCoordinateSpace.Local,
                        content.localSpatialCoordinateSpace,
                    )
                    root.convertPositionFrom(stagePoint, null)
                }

                withFrameNanos { }
                campus.updatePanelFacing()
                val viewCorner = content.convertPosition(
                    Vector3.ZERO, ViewCoordinateSpace.Local, content.localSpatialCoordinateSpace,
                )
                Log.i(TAG, "Stage view corner=$viewCorner origin=${stageOrigin.convertPositionTo(Vector3.ZERO, null)} " +
                    "campusLocal=${root.components[TransformComponent::class.java]?.position} " +
                    "campusWorld=${root.convertPositionTo(Vector3.ZERO, null)} bounds=${root.getVisualBounds(null)}")
                val representation = when {
                    yanyuanModel?.terrain != null -> "PICO 3D terrain"
                    yanyuanModel?.is3d == true -> "PICO 3D"
                    yanyuanModel != null -> "bundled flat map"
                    else -> "online vector map"
                }
                Log.i(TAG, "${selectedCampus.displayName} $representation ready: ${map.size}, buildings=${map.buildings.size}, importMs=${(System.nanoTime() - started) / 1_000_000}")
                Log.i(TAG, "Stage controls ready: ${map.buildings.size} buildings, timeline attached")
                if (yanyuanModel?.terrain != null) tiledYanyuan = yanyuanModel
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                campus.close()
                Log.e(TAG, "Yanyuan model failed to initialize", failure)
            }
        },
    )
    }
}

private class GestureSettle(var settle: Job? = null)

internal class TabletopModel(private val volumetric: Boolean = false) {
    var selectedBuilding by mutableStateOf<CampusBuilding?>(null)
        private set

    private var stageOrigin: Entity? = null
    private var visible = true
    private var accessibilityOwners: Map<String, Entity> = emptyMap()

    fun bindAccessibilityOwners(
        root: Entity,
        timeline: Entity,
        toolbar: Entity,
        layers: Entity,
        search: Entity,
        gallery: Entity?,
        campusSelector: Entity,
        details: Entity,
        account: Entity,
        visible: Boolean,
        layersOpen: Boolean,
        searchOpen: Boolean,
        galleryOpen: Boolean,
        accountOpen: Boolean,
        selectorOpen: Boolean,
        selectedBuildingName: String?,
        timelineVisible: Boolean,
    ) {
        accessibilityOwners = buildMap {
            put("map", root)
            put("timeline", timeline)
            put("toolbar", toolbar)
            put("layers", layers)
            put("search", search)
            gallery?.let { put("gallery", it) }
            put("campusSelector", campusSelector)
            put("details", details)
            put("account", account)
        }
        updateAccessibilityState(visible, layersOpen, searchOpen, galleryOpen, accountOpen, selectorOpen, selectedBuildingName, timelineVisible)
    }

    fun updateAccessibilityState(
        visible: Boolean,
        layersOpen: Boolean,
        searchOpen: Boolean,
        galleryOpen: Boolean,
        accountOpen: Boolean,
        selectorOpen: Boolean,
        selectedBuildingName: String?,
        timelineVisible: Boolean,
    ) {
        setAccessibilityValue("map", if (visible) "可见" else "已隐藏")
        setAccessibilityValue("timeline", if (visible && timelineVisible) "可见" else "已隐藏")
        setAccessibilityValue("toolbar", if (visible) "可见" else "已隐藏")
        setAccessibilityValue("layers", if (!visible) "已隐藏" else if (layersOpen) "已打开" else "已关闭")
        setAccessibilityValue("search", if (!visible) "已隐藏" else if (searchOpen) "已打开" else "已关闭")
        setAccessibilityValue("gallery", if (!visible) "已隐藏" else if (galleryOpen) "已打开" else "已关闭")
        setAccessibilityValue("campusSelector", if (!visible) "已隐藏" else if (selectorOpen) "已打开" else "已关闭")
        setAccessibilityValue("details", selectedBuildingName ?: "未选择建筑")
        setAccessibilityValue("account", if (!visible) "已隐藏" else if (accountOpen) "已打开" else "已关闭")
    }

    private fun setAccessibilityValue(key: String, value: String) {
        accessibilityOwners[key]?.components?.get(AccessibilityComponent::class.java)?.value = value
    }

    fun setVisible(value: Boolean) {
        visible = value
        model?.enabled = value
        timeAnchor?.enabled = value && timelineVisible
        toolbarAnchor?.enabled = value
        detailsAnchor?.enabled = value && selectedBuilding != null
        memoryMarkers.keys.forEach { it.enabled = value }
        updateScheduleMarkers()
    }
    private var model: Entity? = null
    private var timeAnchor: Entity? = null
    private var timelineVisible = true
    fun setTimelineVisible(value: Boolean) { timelineVisible = value; timeAnchor?.enabled = value && visible }
    private var detailsAnchor: Entity? = null
    private var toolbarAnchor: Entity? = null
    private var map: CampusMap? = null
    var buildingNames by mutableStateOf<List<String>>(emptyList())
        private set
    private var mapPoint: ((Offset3D) -> Vector3)? = null
    var markersReady by mutableStateOf(false)
        private set
    private val memoryMarkers = mutableMapOf<Entity, FlatMapPoint>()
    private data class ScheduleMarker(val building: CampusBuilding, var count: BuildingCounts, val width: Float, val height: Float)
    private val scheduleMarkers = mutableMapOf<Entity, ScheduleMarker>()
    private var lastScheduleVisible = -1
    fun updateScheduleCount(count: BuildingCounts) {
        val entry = scheduleMarkers.values.firstOrNull { it.building.name == count.building } ?: return
        if (entry.count != count) { entry.count = count; updateScheduleMarkers() }
    }
    fun addScheduleMarker(count: BuildingCounts, panel: AttachmentPanelComponent, width: Float, height: Float): Entity? {
        val name = count.building
        val building = map?.buildings?.firstOrNull { it.name == name } ?: return null
        val origin = stageOrigin ?: return null
        val marker = Entity().apply {
            setName("ScheduleBubble:$name")
            components.set(panel)
            if (volumetric) components.set(LookAtComponent().apply {
                lookAtForwardDirection = LookAtForwardDirection.POSITIVE_Z
                alignLocalUpToWorldUp = true
                setViewerAsTarget()
            })
        }
        origin.addChild(marker)
        scheduleMarkers[marker] = ScheduleMarker(building, count, width, height)
        updateScheduleMarkers()
        Log.i(TAG, "Preview bubble attached: $name")
        return marker
    }
    fun removeScheduleMarker(marker: Entity) {
        if (scheduleMarkers.remove(marker) != null) { marker.destroy(true); updateScheduleMarkers() }
    }
    private fun updateScheduleMarkers() {
        val origin = stageOrigin ?: return
        val root = model ?: return
        if (scheduleMarkers.isEmpty()) return
        val centre = root.convertPositionTo(Vector3.ZERO, null) - viewer
        val bearing = kotlin.math.atan2(centre.x, -centre.z)
        val offsets = floatArrayOf(0f, .35f, -.35f, .7f, -.7f)
        fun rect(world: Vector3, width: Float, height: Float): BubbleRect {
            val d = world - viewer
            val horizontal = kotlin.math.hypot(d.x, d.z).coerceAtLeast(.05f)
            val distance = kotlin.math.hypot(horizontal, d.y).coerceAtLeast(.05f)
            val angle = kotlin.math.atan2(d.x, -d.z) - bearing
            val x = kotlin.math.atan2(kotlin.math.sin(angle), kotlin.math.cos(angle))
            val y = -kotlin.math.atan2(d.y, horizontal)
            val w = kotlin.math.atan2(width * .5f, distance)
            val h = kotlin.math.atan2(height * .5f, distance)
            return BubbleRect(x-w, y-h, x+w, y+h)
        }
        val positions = scheduleMarkers.mapValues { (_, entry) ->
            val anchor = root.convertPositionTo(entry.building.anchor, origin)
            offsets.map { anchor + Vector3(0f, .075f + it * entry.height, 0f) }
        }
        val candidates = scheduleMarkers.map { (marker, entry) ->
            BubbleCandidate(entry.building.name, selectedBuilding?.name == entry.building.name, entry.count.courses + entry.count.activities,
                positions.getValue(marker).map { rect(origin.convertPositionTo(it, null), entry.width, entry.height) })
        }
        val placements = CampusBubbleDensity.place(candidates, padding = if (volumetric) .016f else .003f)
        for ((marker, entry) in scheduleMarkers) {
            val slot = placements[entry.building.name]
            marker.enabled = visible && slot != null
            if (slot != null) {
                marker.components[TransformComponent::class.java]?.setPosition(positions.getValue(marker)[slot])
                if (!volumetric) marker.faceViewer(viewer)
            }
        }
        if (lastScheduleVisible != placements.size) {
            lastScheduleVisible = placements.size
            Log.i(TAG, "Bubble density: ${placements.size}/${scheduleMarkers.size} visible")
        }
    }
    fun selectByName(name: String) {
        if (!visible || memoryTransition != null) return
        map?.buildings?.firstOrNull { it.name == name }?.let { selectBuilding(it) }
    }
    private var memoryTransition: MemoryMapTransition? = null

    fun addMemoryMarker(point: FlatMapPoint, panel: AttachmentPanelComponent): Entity {
        val marker = Entity().apply {
            setName("MemoryMapMarker"); components.set(panel)
            if (volumetric) components.set(LookAtComponent().apply {
                lookAtForwardDirection = LookAtForwardDirection.POSITIVE_Z
                alignLocalUpToWorldUp = true
                setViewerAsTarget()
            })
        }
        stageOrigin?.addChild(marker)
        memoryMarkers[marker] = point
        updateMemoryMarkers()
        return marker
    }
    fun removeMemoryMarker(marker: Entity) {
        if (memoryMarkers.remove(marker) != null) marker.destroy(true)
    }
    fun setMemoryTransition(value: MemoryMapTransition?) {
        memoryTransition = value
        applyPose()
    }
    private fun updateMemoryMarkers() {
        val origin = stageOrigin ?: return
        val root = model ?: return
        for ((marker, point) in memoryMarkers) {
            val anchor = root.convertPositionTo(Vector3(point.x, footprint.y, point.z), origin)
            marker.components[TransformComponent::class.java]?.setPosition(anchor + Vector3(0f, .065f, 0f))
            if (!volumetric) marker.faceViewer(viewer)
        }
    }
    private var highlight: Entity? = null
    private val footprint get() = map?.size ?: Vector3.ZERO
    private var viewer = Vector3(0f, 1.65f, 0f)
    private val initialPosition get() = if (volumetric) Vector3(0f, -0.28f, 0f) else defaultPosition
    private var tuningScale = 1f
    private val initialScale get() = (if (volumetric) 0.98f else 1f) * tuningScale
    private var position = initialPosition
    private var yaw = 0f
    private var scale = initialScale
    private var moving = false
    private var manuallyPlaced = false
    private var attachedTable: TableSurface? = null
    private var tables = emptyList<TableSurface>()
    private var tappedAt: Long? = null
    private var panelScaleTargets: List<Entity> = emptyList()
    private var panelScaleFactor = 1f

    fun bindAttachmentAnchors(time: Entity, toolbar: Entity) {
        timeAnchor = time
        toolbarAnchor = toolbar
    }

    fun updateAttachmentPanels(time: AttachmentPanelComponent, toolbar: AttachmentPanelComponent) {
        if (volumetric) return
        timeAnchor?.components?.set(time)
        toolbarAnchor?.components?.set(toolbar)
    }

    fun bindPanelScaleTargets(anchors: List<Entity>) {
        panelScaleTargets = anchors
        applyPanelScale()
    }

    fun setPanelScaleFactor(value: Float) {
        panelScaleFactor = value.coerceIn(0.75f, 1.35f)
        applyPanelScale()
    }

    private fun applyPanelScale() {
        val scale = Vector3(panelScaleFactor, panelScaleFactor, panelScaleFactor)
        panelScaleTargets.forEach { anchor ->
            anchor.components[TransformComponent::class.java]?.setScaleVector(scale)
        }
    }

    fun setModelScaleFactor(value: Float) {
        val next = value.coerceIn(0.65f, 1.45f)
        if (kotlin.math.abs(next - tuningScale) < 0.0005f) return
        scale = (scale * next / tuningScale).coerceIn(0.38f, if (volumetric) 0.98f * next else 1.6f * next)
        tuningScale = next
        applyPose()
    }

    fun bind(origin: Entity) {
        stageOrigin = origin
        origin.enabled = true

    }

    fun attach(
        root: Entity,
        campusMap: CampusMap,
        time: Entity,
        toolbar: Entity,
        details: Entity,
        toMapPoint: (Offset3D) -> Vector3,
    ) {
        model = root
        map = campusMap
        buildingNames = campusMap.buildings.map { it.name }.distinct()
        mapPoint = toMapPoint
        timeAnchor = time
        time.enabled = timelineVisible
        toolbarAnchor = toolbar
        detailsAnchor = details
        highlight = Entity().apply { setName("SelectedBuilding"); root.addChild(this) }
        // The volume origin is attached now; the default viewing side is negative Z.
        if (volumetric) stageOrigin?.let { viewer = it.convertPositionTo(Vector3(0f, 0.25f, -2f), null) }
        reset()
        setVisible(visible)
        markersReady = true
    }

    fun updateTables(surfaces: List<TableSurface>) {
        tables = surfaces
        if (model == null || moving || !visible || memoryTransition != null) return
        val last = attachedTable
        if (last != null) {
            val update = tables.find { it.id == last.id }
            if (update != null) placeOn(update, followCenter = !manuallyPlaced)
            else attachedTable = null
        } else if (!manuallyPlaced) {
            nearestSurface(defaultPosition, 0.9f)?.let { placeOn(it, followCenter = true) }
        }
    }

    fun move(delta: Vector3, yawDelta: Float = 0f, scaleRatio: Float = 1f) {
        if (model == null || !visible || memoryTransition != null) return
        moving = true
        manuallyPlaced = true
        attachedTable = null
        position = if (volumetric) {
            Vector3((position.x + delta.x).coerceIn(-0.1f, 0.1f), initialPosition.y,
                (position.z + delta.z).coerceIn(-0.1f, 0.1f))
        } else {
            Vector3((position.x + delta.x).coerceIn(-1.7f, 1.7f),
                (position.y + delta.y).coerceIn(0.35f, 1.55f),
                (position.z + delta.z).coerceIn(-3f, -0.55f))
        }
        if (yawDelta.isFinite()) yaw = (yaw + yawDelta) % 360f
        if (scaleRatio.isFinite()) scale = (scale * scaleRatio).coerceIn(0.38f, if (volumetric) 0.98f * tuningScale else 1.6f * tuningScale)
        applyPose()
    }

    fun endGesture(action: String) {
        if (!moving) return
        moving = false
        nearestSurface(position, 0.3f)?.let { placeOn(it, followCenter = false) }
        Log.i(TAG, "$action completed: position=$position yaw=$yaw scale=$scale")
    }

    fun tap(position: Offset3D) {
        if (!visible || memoryTransition != null) return
        val point = mapPoint?.invoke(position) ?: return
        val building = map?.pick(point)
        if (building != null) {
            selectBuilding(building)
            return
        }
        dismissBuilding()
        val now = SystemClock.uptimeMillis()
        val previous = tappedAt
        tappedAt = now
        Log.i(TAG, "Map tapped at $point")
        if (previous != null && now - previous <= 380L) {
            tappedAt = null
            reset()
        }
    }

    private fun selectBuilding(building: CampusBuilding) {
            tappedAt = null
            if (building === selectedBuilding) return
            highlight?.let { entity ->
                entity.components.remove(ModelComponent::class.java)
                // The SDK releases these resources when their owning ModelComponent is removed.
                val mesh = MeshResource.createWithMeshModel(
                    MeshModel(building.outline, building.triangles),
                    name = "Campus selection ${building.name}",
                )
                val material = UnlitMaterial.create().apply {
                    setBaseColor(Color4(0.545f, 0.145f, 0.20f, 1f))
                }
                entity.components.set(ModelComponent(mesh, material))
                CampusHudLayer.placeMapBehindUi(entity)
            }
            selectedBuilding = building
            updatePanels()
            detailsAnchor?.enabled = true
            Log.i(TAG, "Building selected: ${building.name}")
    }

    fun dismissBuilding() {
        if (selectedBuilding == null) return
        selectedBuilding = null
        detailsAnchor?.enabled = false
        highlight?.components?.remove(ModelComponent::class.java)
        updateScheduleMarkers()
        Log.i(TAG, "Building details closed")
    }

    fun reset() {
        moving = false
        manuallyPlaced = false
        attachedTable = null
        position = initialPosition
        yaw = 0f
        scale = initialScale
        nearestSurface(defaultPosition, 0.9f)?.let { placeOn(it, followCenter = true) }
        applyPose()
        Log.i(TAG, "Reset: position=$position yaw=$yaw scale=$scale")
    }

    private fun nearestSurface(near: Vector3, maxDistance: Float): TableSurface? {
        return tables.map { table ->
            val center = table.center
            val dx = center.x - near.x
            val dy = center.y - near.y
            val dz = center.z - near.z
            table to dx * dx + dy * dy + dz * dz
        }.filter { (_, distance) -> distance <= maxDistance * maxDistance }
            .minByOrNull { (_, distance) -> distance }?.first
    }

    private fun placeOn(table: TableSurface, followCenter: Boolean) {
        val center = table.center
        val room = table.shortSide
        val diameter = kotlin.math.hypot(footprint.x, footprint.z)
        if (diameter <= 0f || room < diameter * 0.38f) return
        // A circle enclosing the model keeps the footprint on the surface at any yaw.
        scale = scale.coerceAtMost(0.95f * room / diameter)
        val margin = (room - scale * diameter) * 0.5f
        position = if (followCenter) center else Vector3(
            position.x.coerceIn(center.x - margin, center.x + margin),
            center.y,
            position.z.coerceIn(center.z - margin, center.z + margin),
        )
        attachedTable = table
        applyPose()
    }

    private fun applyPose() {
        val origin = stageOrigin ?: return
        val transition = memoryTransition
        val progress = transition?.progress?.coerceIn(0f, 1f) ?: 0f
        val renderScale = scale * (1f + progress * .8f)
        val angle = Math.toRadians(yaw.toDouble())
        val dx = transition?.point?.x ?: 0f
        val dz = transition?.point?.z ?: 0f
        val shift = renderScale - scale
        val renderPosition = position - Vector3((dx * kotlin.math.cos(angle) + dz * kotlin.math.sin(angle)).toFloat() * shift, 0f, (-dx * kotlin.math.sin(angle) + dz * kotlin.math.cos(angle)).toFloat() * shift)
        val localPosition = if (volumetric) renderPosition else origin.convertPositionFrom(renderPosition, null)
        model?.components?.get(TransformComponent::class.java)?.apply {
            setPosition(localPosition)
            setEulerAngles(EulerAngles(0f, yaw, 0f))
            setScaleVector(Vector3(renderScale, renderScale, renderScale))
        }
        updatePanels()
    }

    fun updateViewer(newPosition: Vector3) {
        if (!newPosition.x.isFinite() || !newPosition.y.isFinite() || !newPosition.z.isFinite()) return
        val d = newPosition - viewer
        if (d.x*d.x + d.y*d.y + d.z*d.z < 0.0001f) return
        viewer = newPosition
        updatePanelFacing()
    }

    fun updatePanelFacing() {
        if (stageOrigin == null) return
        if (selectedBuilding != null && !volumetric) detailsAnchor?.faceViewer(viewer)
        memoryMarkers.keys.forEach { it.faceViewer(viewer) }
        updateScheduleMarkers()
    }

    private fun updatePanels() {
        val origin = stageOrigin ?: return
        val root = model ?: return
        selectedBuilding?.let { building ->
            val anchor = root.convertPositionTo(building.anchor, origin)
            detailsAnchor?.components?.get(TransformComponent::class.java)?.setPosition(
                anchor + Vector3(0f, 0.135f, 0f),
            )
        }
        updateMemoryMarkers()
        updatePanelFacing()
    }

    fun close() {
        markersReady = false
        memoryMarkers.clear()
        scheduleMarkers.clear()
        highlight = null
        selectedBuilding = null
        panelScaleTargets = emptyList()
        map = null
        mapPoint = null
        timeAnchor = null
        toolbarAnchor = null
        detailsAnchor = null
        model = null
        stageOrigin?.destroy(true)
        stageOrigin = null
    }

    private companion object {
        val defaultPosition = Vector3(0f, 1.05f, -1.85f)
    }
}
