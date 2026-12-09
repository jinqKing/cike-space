package com.cike.space.memory.scene

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.core.ecs.DirectionalLightComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.resource.MeshModel
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Text

internal enum class MemoryCampusMode(val label: String) {
    NEUTRAL("通用背景"),
    MAP_2D("2D地图"),
    CAMPUS_3D("3D校园"),
}

internal enum class MemoryEnvironmentPreset(
    val label: String,
    val sky: List<Color4>,
    val sunColor: Color4,
    val sunIntensity: Float,
) {
    DAY(
        "白天",
        listOf(
            Color4(.48f,.70f,.90f,1f), Color4(.48f,.70f,.90f,1f),
            Color4(.38f,.62f,.86f,1f), Color4(.38f,.62f,.86f,1f),
            Color4(.20f,.43f,.76f,1f), Color4(.32f,.40f,.50f,1f),
        ),
        Color4(1f,.96f,.88f,1f), 1.0f,
    ),
    DUSK(
        "黄昏",
        listOf(
            Color4(.86f,.52f,.40f,1f), Color4(.74f,.40f,.42f,1f),
            Color4(.64f,.39f,.50f,1f), Color4(.78f,.45f,.42f,1f),
            Color4(.20f,.20f,.38f,1f), Color4(.15f,.14f,.24f,1f),
        ),
        Color4(1f,.58f,.38f,1f), .42f,
    ),
    NIGHT(
        "夜晚",
        listOf(
            Color4(.025f,.045f,.12f,1f), Color4(.02f,.035f,.10f,1f),
            Color4(.035f,.055f,.15f,1f), Color4(.025f,.04f,.12f,1f),
            Color4(.008f,.015f,.055f,1f), Color4(.018f,.025f,.07f,1f),
        ),
        Color4(.38f,.48f,.78f,1f), .16f,
    ),
}

internal class MemorySkybox(val entity: Entity, private val materials: List<UnlitMaterial>) {
    fun apply(preset: MemoryEnvironmentPreset) {
        materials.zip(preset.sky).forEach { (material, color) -> material.setBaseColor(color) }
    }
}

internal fun createMemorySkybox(): MemorySkybox {
    val entity = Entity().apply { setName("MemorySkybox") }
    val materials = mutableListOf<UnlitMaterial>()
    val r = 2500f
    fun face(name: String, vertices: List<Vector3>) {
        val mesh = MeshResource.createWithMeshModel(
            MeshModel(vertices, listOf(0, 1, 2, 0, 2, 3)),
            name = name,
        )
        val material = UnlitMaterial.create()
        materials += material
        entity.addChild(Entity().apply {
            setName(name)
            components.set(ModelComponent(mesh, material))
        })
    }
    face("SkyFront", listOf(Vector3(-r,-r,-r),Vector3(r,-r,-r),Vector3(r,r,-r),Vector3(-r,r,-r)))
    face("SkyBack", listOf(Vector3(r,-r,r),Vector3(-r,-r,r),Vector3(-r,r,r),Vector3(r,r,r)))
    face("SkyLeft", listOf(Vector3(-r,-r,r),Vector3(-r,-r,-r),Vector3(-r,r,-r),Vector3(-r,r,r)))
    face("SkyRight", listOf(Vector3(r,-r,-r),Vector3(r,-r,r),Vector3(r,r,r),Vector3(r,r,-r)))
    face("SkyFloor", listOf(Vector3(-r,-r,-r),Vector3(-r,-r,r),Vector3(r,-r,r),Vector3(r,-r,-r)))
    face("SkyTop", listOf(Vector3(-r,r,r),Vector3(-r,r,-r),Vector3(r,r,-r),Vector3(r,r,r)))
    return MemorySkybox(entity, materials).also { it.apply(MemoryEnvironmentPreset.DAY) }
}

internal fun createMemorySun(): Entity = Entity().apply {
    setName("MemorySunLight")
    components.set(DirectionalLightComponent(MemoryEnvironmentPreset.DAY.sunColor, MemoryEnvironmentPreset.DAY.sunIntensity, false))
}

internal fun applyMemoryEnvironment(preset: MemoryEnvironmentPreset, skybox: MemorySkybox?, sun: Entity?) {
    skybox?.apply(preset)
    sun?.components?.get(DirectionalLightComponent::class.java)?.apply {
        color = preset.sunColor
        intensity = preset.sunIntensity
    }
}

@Composable
internal fun MemoryEnvironmentPanel(
    campusMode: MemoryCampusMode,
    flatMapAvailable: Boolean,
    campus3DAvailable: Boolean,
    loadingMode: MemoryCampusMode?,
    locationNote: String,
    message: String,
    preset: MemoryEnvironmentPreset,
    onCampusMode: (MemoryCampusMode) -> Unit,
    onSelect: (MemoryEnvironmentPreset) -> Unit,
    onClose: () -> Unit,
) {
    Column(
        Modifier.background(Color(0xF5F6F8FA), RoundedCornerShape(18.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Text("校园环境", color = Color(0xFF26323E), fontSize = 20.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onCampusMode(MemoryCampusMode.MAP_2D) },
                enabled = flatMapAvailable && campusMode != MemoryCampusMode.MAP_2D && loadingMode == null,
                size = ButtonDefaults.Regular,
            ) { Text(if (loadingMode == MemoryCampusMode.MAP_2D) "加载中…" else "2D地图") }
            Button(
                onClick = { onCampusMode(MemoryCampusMode.CAMPUS_3D) },
                enabled = campus3DAvailable && campusMode != MemoryCampusMode.CAMPUS_3D && loadingMode == null,
                size = ButtonDefaults.Regular,
            ) { Text(if (loadingMode == MemoryCampusMode.CAMPUS_3D) "加载中…" else "3D校园") }
            Button(
                onClick = { onCampusMode(MemoryCampusMode.NEUTRAL) },
                enabled = campusMode != MemoryCampusMode.NEUTRAL && loadingMode == null,
                size = ButtonDefaults.Regular,
            ) { Text("通用背景") }
        }
        Text(locationNote, color = Color(0xFF65747F), fontSize = 12.sp, maxLines = 2)
        if (message.isNotBlank()) {
            Text(message, color = Color(0xFF65747F), fontSize = 12.sp, maxLines = 2)
        }
        Text("环境时段", color = Color(0xFF26323E), fontSize = 16.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MemoryEnvironmentPreset.entries.forEach { option ->
                Button(
                    onClick = { onSelect(option) },
                    enabled = option != preset,
                    size = ButtonDefaults.Regular,
                ) { Text(option.label) }
            }
        }
        Row(horizontalArrangement = Arrangement.End) {
            Button(onClick = onClose, size = ButtonDefaults.Small) { Text("关闭") }
        }
    }
}
