package com.cike.space.campus

/** Port of web map-label-density.js: stable priority, small vertical stagger, hide collisions.
 * Angular rectangles are measured from the viewer, not from map XY coordinates.
 * Unlike the web active-label fallback, VR hides unresolved collisions. */
internal data class BubbleRect(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    fun overlaps(other: BubbleRect, padding: Float) = !(right + padding <= other.left || left >= other.right + padding || bottom + padding <= other.top || top >= other.bottom + padding)
}
internal data class BubbleCandidate(val key: String, val selected: Boolean, val count: Int, val options: List<BubbleRect>)
internal object CampusBubbleDensity {
    fun place(candidates: List<BubbleCandidate>, padding: Float = .003f): Map<String, Int> {
        val occupied = mutableListOf<BubbleRect>()
        val result = linkedMapOf<String, Int>()
        for (c in candidates.sortedWith(compareByDescending<BubbleCandidate> { it.selected }.thenByDescending { it.count }.thenBy { it.key })) {
            val index = c.options.indexOfFirst { rect -> occupied.none { it.overlaps(rect, padding) } }
            if (index >= 0) { occupied += c.options[index]; result[c.key] = index }
        }
        return result
    }
}
