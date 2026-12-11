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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal enum class MemoryCampusMode(val label: String) {
    NEUTRAL("通用背景"),
    MAP_2D("2D地图"),
    CAMPUS_3D("3D校园"),
}

internal enum class MemoryEnvironmentPreset(
    val label: String,
    val skyColor: Color4,
    val sunColor: Color4,
    val sunIntensity: Float,
) {
    DAY(
        "白天",
        Color4(.48f,.70f,.90f,1f),
        Color4(1f,.96f,.88f,1f), 1.0f,
    ),
    DUSK(
        "黄昏",
        Color4(.74f,.40f,.42f,1f),
        Color4(1f,.58f,.38f,1f), .42f,
    ),
    NIGHT(
        "夜晚",
        Color4(.025f,.035f,.10f,1f),
        Color4(.38f,.48f,.78f,1f), .16f,
    ),
}

internal class MemorySkybox(val entity: Entity, private val material: UnlitMaterial) {
    fun apply(preset: MemoryEnvironmentPreset) {
        material.setBaseColor(preset.skyColor)
    }
}

internal fun createMemorySkybox(): MemorySkybox {
    val radius = 2500f
    val latitudeSegments = 16
    val longitudeSegments = 32
    val rowSize = longitudeSegments + 1
    val vertices = buildList {
        for (latitude in 0..latitudeSegments) {
            val polar = PI * latitude / latitudeSegments
            val ringRadius = radius * sin(polar).toFloat()
            val y = radius * cos(polar).toFloat()
            for (longitude in 0..longitudeSegments) {
                val azimuth = 2 * PI * (longitude % longitudeSegments) / longitudeSegments
                add(Vector3(ringRadius * cos(azimuth).toFloat(), y, ringRadius * sin(azimuth).toFloat()))
            }
        }
    }
    val triangles = buildList {
        for (latitude in 0 until latitudeSegments) {
            for (longitude in 0 until longitudeSegments) {
                val top = latitude * rowSize + longitude
                val bottom = top + rowSize
                // Inward-facing triangles make the sky visible from inside the sphere.
                if (latitude > 0) {
                    add(top)
                    add(bottom)
                    add(top + 1)
                }
                if (latitude < latitudeSegments - 1) {
                    add(top + 1)
                    add(bottom)
                    add(bottom + 1)
                }
            }
        }
    }
    val mesh = MeshResource.createWithMeshModel(MeshModel(vertices, triangles), name = "MemorySkySphere")
    val material = UnlitMaterial.create()
    val entity = Entity().apply {
        setName("MemorySkybox")
        components.set(ModelComponent(mesh, material))
    }
    return MemorySkybox(entity, material).also { it.apply(MemoryEnvironmentPreset.DAY) }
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
