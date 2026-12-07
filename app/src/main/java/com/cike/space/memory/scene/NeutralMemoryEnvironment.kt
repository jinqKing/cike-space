package com.cike.space.memory.scene

import android.graphics.Bitmap
import android.graphics.Color
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.resource.MeshModel
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.Vector3

/** Non-geographic environment: photo-derived ambient colors, not a reconstructed location. */
internal class PhotoMemoryEnvironment(val entity: Entity, private val materials: List<UnlitMaterial>) {
    fun applyPalette(palette: List<Color4>) {
        materials.zip(palette).forEach { (material, color) -> material.setBaseColor(color) }
    }
}

internal fun photoAmbientPalette(bitmap: Bitmap): List<Color4> {
    fun sample(x0: Float, x1: Float, y0: Float, y1: Float, brightness: Float): Color4 {
        var r = 0.0; var g = 0.0; var b = 0.0
        for (i in 0 until 8) for (j in 0 until 8) {
            val x = ((x0 + (x1-x0)*(i+.5f)/8) * bitmap.width).toInt().coerceIn(0, bitmap.width-1)
            val y = ((y0 + (y1-y0)*(j+.5f)/8) * bitmap.height).toInt().coerceIn(0, bitmap.height-1)
            val pixel = bitmap.getPixel(x, y)
            r += Color.red(pixel) / 255.0; g += Color.green(pixel) / 255.0; b += Color.blue(pixel) / 255.0
        }
        // Restrained saturation and luminance avoid a distracting high-contrast room.
        fun channel(value: Double) = ((.24 + .48 * value / 64.0) * brightness).toFloat().coerceIn(.12f,.85f)
        return Color4(channel(r),channel(g),channel(b),1f)
    }
    return listOf(
        sample(0f,1f,0f,1f,1f), sample(0f,1f,0f,1f,.78f),
        sample(0f,.5f,0f,1f,.88f), sample(.5f,1f,0f,1f,.88f),
        sample(0f,1f,.65f,1f,.75f), sample(0f,1f,0f,.35f,1.12f),
    )
}

internal fun createNeutralMemoryEnvironment(): PhotoMemoryEnvironment {
    val room = Entity().apply { setName("NeutralMemoryEnvironment"); enabled = false }
    val materials = mutableListOf<UnlitMaterial>()
    val n = -4f
    val p = 4f
    val bottom = 0f
    val top = 4f
    // Vertices wind toward the room interior. Faces are opaque and unlit.
    fun face(name: String, vertices: List<Vector3>, color: Color4) {
        val mesh = MeshResource.createWithMeshModel(MeshModel(vertices, listOf(0, 1, 2, 0, 2, 3)), name = name)
        val material = UnlitMaterial.create().apply { setBaseColor(color) }
        materials.add(material)
        room.addChild(Entity().apply { setName(name); components.set(ModelComponent(mesh, material)) })
    }
    val wall = Color4(.74f, .80f, .84f, 1f)
    val side = Color4(.64f, .70f, .75f, 1f)
    face("MemoryWallFront", listOf(Vector3(n,bottom,n),Vector3(p,bottom,n),Vector3(p,top,n),Vector3(n,top,n)),wall)
    face("MemoryWallBack", listOf(Vector3(p,bottom,p),Vector3(n,bottom,p),Vector3(n,top,p),Vector3(p,top,p)),wall)
    face("MemoryWallLeft", listOf(Vector3(n,bottom,p),Vector3(n,bottom,n),Vector3(n,top,n),Vector3(n,top,p)),side)
    face("MemoryWallRight", listOf(Vector3(p,bottom,n),Vector3(p,bottom,p),Vector3(p,top,p),Vector3(p,top,n)),side)
    face("MemoryFloor", listOf(Vector3(n,bottom,n),Vector3(n,bottom,p),Vector3(p,bottom,p),Vector3(p,bottom,n)),Color4(.50f,.55f,.59f,1f))
    face("MemoryCeiling", listOf(Vector3(n,top,p),Vector3(n,top,n),Vector3(p,top,n),Vector3(p,top,p)),Color4(.84f,.88f,.91f,1f))
    return PhotoMemoryEnvironment(room, materials)
}
