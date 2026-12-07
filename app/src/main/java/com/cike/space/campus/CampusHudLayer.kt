package com.cike.space.campus

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.SortAsUIElementComponent
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.ecs.resource.MaterialCullingMode
import com.pico.spatial.core.ecs.resource.PhysicallyBasedMaterial
import android.util.Log

/**
 * Native mixed 3D/2D sorting, independent of camera anchors and map transforms.
 * PICO's distanceBias changes draw order, not depth testing or ray hit priority.
 * Apply to actual GLB renderables, because the component is not inherited.
 */
internal object CampusHudLayer {
    // The campus is constrained to a roughly 6m Stage; this keeps its renderables
    // behind UI in the SDK's mixed sorting hierarchy without moving the campus.
    private const val MAP_DISTANCE_BIAS_METRES = -10f

    fun placeMapBehindUi(entity: Entity): Int {
        var count = 0
        val model = entity.components[ModelComponent::class.java]
        if (model != null) {
            val ordering = entity.components[SortAsUIElementComponent::class.java]
                ?: SortAsUIElementComponent(MAP_DISTANCE_BIAS_METRES).also { entity.components.set(it) }
            ordering.distanceBias = MAP_DISTANCE_BIAS_METRES
            // The flat 2D board is a UI-like sheet. Keep depth testing, but do not
            // write its pixels into the depth buffer ahead of the HUD. Never use
            // this policy on a volumetric 3D campus: it needs self-occlusion.
            for (material in model.materials) {
                when (material) {
                    is UnlitMaterial -> {
                        material.setCullingMode(MaterialCullingMode.BACK)
                        material.setDepthWrite(false)
                    }
                    is PhysicallyBasedMaterial -> {
                        material.setCullingMode(MaterialCullingMode.BACK)
                        material.setDepthWrite(false)
                    }
                    else -> Log.w("CikeYanyuan", "Unsupported flat map material: ${material.javaClass.simpleName}")
                }
                Log.i("CikeYanyuan", "Flat map depth policy: ${material.javaClass.simpleName}")
            }
            count++
        }
        for (child in entity.getChildren()) count += placeMapBehindUi(child)
        return count
    }
}
