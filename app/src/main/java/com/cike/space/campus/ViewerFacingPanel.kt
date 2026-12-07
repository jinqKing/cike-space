package com.cike.space.campus

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3
import kotlin.math.atan2
import kotlin.math.hypot

/** Face the viewer's head position, without moving the world-space anchor. */
internal fun Entity.faceViewer(viewer: Vector3) {
    val anchor = convertPositionTo(Vector3.ZERO, null)
    val delta = viewer - anchor
    val horizontal = hypot(delta.x, delta.z)
    if (horizontal < 0.04f) return
    val pitch = Math.toDegrees(atan2(-delta.y, horizontal).toDouble()).toFloat()
    val yaw = Math.toDegrees(atan2(delta.x, delta.z).toDouble()).toFloat()
    // AttachmentPanel's front normal is +Z in its owner entity.
    components[TransformComponent::class.java]?.setEulerAngles(EulerAngles(pitch, yaw, 0f))
}
