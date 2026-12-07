package com.cike.space.memory.scene

import androidx.compose.runtime.withFrameNanos
import kotlin.math.min

/** Reusable time/easing driver. No knowledge of campus, camera or photo resources. */
internal fun transitionEase(progress: Float): Float {
    val t = progress.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

internal suspend fun runMemoryTransition(durationMillis: Long, onProgress: (Float) -> Unit) {
    require(durationMillis > 0)
    val start = withFrameNanos { it }
    var progress = 0f
    onProgress(progress)
    while (progress < 1f) {
        val elapsed = withFrameNanos { it } - start
        progress = min(1f, elapsed.toFloat() / (durationMillis * 1_000_000f))
        onProgress(transitionEase(progress))
    }
}
