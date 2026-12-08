package com.cike.space.campus

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.LookAtComponent
import com.pico.spatial.core.ecs.LookAtForwardDirection
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.math.Vector3

/** Owns the independent account overlay, not any campus or authentication state. */
internal class AccountOverlay(private val volumetric: Boolean = false) {
    private var origin: Entity? = null
    private var anchor: Entity? = null
    private var viewer = Vector3(0f, 1.65f, 0f)

    private var requestedOpen = false
    fun attach(root: Entity, panel: Entity) {
        origin = root
        anchor = panel
        if (volumetric) {
            // The Volumetric account panel follows the viewer using PICO's native look-at behavior.
            panel.components.set(LookAtComponent().apply {
                lookAtForwardDirection = LookAtForwardDirection.POSITIVE_Z
                alignLocalUpToWorldUp = true
                setViewerAsTarget()
            })
        }
        setOpen(requestedOpen)
    }
    fun setOpen(value: Boolean) {
        requestedOpen = value
        if (value) open() else close()
    }
    fun open() {
        val panel = anchor ?: return
        val root = origin ?: return
        panel.components[TransformComponent::class.java]?.setPosition(
            if (volumetric) Vector3(0f, 0.05f, 0.45f) else root.convertPositionFrom(viewer + Vector3(0f, -0.15f, -1.55f), null)
        )
        panel.enabled = true
        if (!volumetric) panel.faceViewer(viewer)
    }
    fun close() { anchor?.enabled = false }
    fun updateViewer(position: Vector3) {
        if (!position.x.isFinite() || !position.y.isFinite() || !position.z.isFinite()) return
        viewer = position
        if (!volumetric) anchor?.faceViewer(viewer)
    }
    fun detach() { anchor = null; origin = null }
}
