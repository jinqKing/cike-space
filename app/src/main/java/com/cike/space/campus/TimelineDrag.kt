package com.cike.space.campus

/** The visible ruler spans two hours; dragging the content left selects a later time. */
internal const val AXIS_WINDOW_MINUTES = 120f

internal fun shiftedMinute(start: Float, deltaPx: Float, widthPx: Float): Float {
    if (widthPx <= 0f || !deltaPx.isFinite()) return start
    return (start - deltaPx / widthPx * AXIS_WINDOW_MINUTES).coerceIn(0f, LAST_MINUTE.toFloat())
}
