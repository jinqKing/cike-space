package com.cike.space.campus

import com.pico.spatial.core.ecs.AnchorComponent
import com.pico.spatial.core.ecs.AnchorEntity
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.anchor.AnchorTarget
import com.pico.spatial.core.math.Vector3

/** Head-locked HUD. Coordinates are camera-local metres; never derived from the campus transform. */
internal fun createCampusControlDock(timeline: Entity, toolbar: Entity, rowSpacingMetres: Float): Entity {
    val dock = AnchorEntity(AnchorTarget.createCameraTarget()).apply {
        setName("CampusControlDock")
        components[AnchorComponent::class.java]?.trackingMode = AnchorComponent.TrackingMode.CONTINUOUS
    }
    dock.addChild(timeline)
    dock.addChild(toolbar)
    timeline.components[TransformComponent::class.java]?.setPosition(Vector3(0f, -0.94f + rowSpacingMetres, -1.55f))
    toolbar.components[TransformComponent::class.java]?.setPosition(Vector3(0f, -0.94f, -1.55f))
    return dock
}
