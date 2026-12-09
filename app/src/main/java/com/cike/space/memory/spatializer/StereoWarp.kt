package com.cike.space.memory.spatializer

import java.util.Arrays
import kotlin.math.floor
import kotlin.math.roundToInt

internal data class StereoPixels(val left: IntArray, val right: IntArray)

/** Forward depth warp with a nearest-depth z-buffer and conservative disocclusion filling. */
internal object StereoWarp {
    fun render(
        source: IntArray,
        rawDepth: FloatArray,
        width: Int,
        height: Int,
        depthWidth: Int = SpatialPhotoPreprocessor.WIDTH,
        depthHeight: Int = SpatialPhotoPreprocessor.HEIGHT,
    ): StereoPixels {
        require(width > 0 && height > 0)
        require(source.size == width * height)
        require(rawDepth.size == depthWidth * depthHeight)
        val normalized = normalizeDepth(rawDepth)
        val depth = resizeDepth(normalized, depthWidth, depthHeight, width, height)
        val shift = width * 0.025f / 2f
        return StereoPixels(
            left = warpEye(source, depth, width, height, shift),
            right = warpEye(source, depth, width, height, -shift),
        )
    }

    internal fun normalizeDepth(raw: FloatArray): FloatArray {
        require(raw.isNotEmpty())
        val sorted = raw.copyOf()
        for (index in sorted.indices) if (!sorted[index].isFinite()) sorted[index] = 0f
        Arrays.sort(sorted)
        val low = sorted[(sorted.size * 0.02f).toInt().coerceIn(0, sorted.lastIndex)]
        val high = sorted[(sorted.size * 0.98f).toInt().coerceIn(0, sorted.lastIndex)]
        if (high - low < 1e-6f) return FloatArray(raw.size) { 0.5f }
        return FloatArray(raw.size) { index ->
            val value = raw[index].takeIf(Float::isFinite) ?: low
            ((value - low) / (high - low)).coerceIn(0f, 1f)
        }
    }

    private fun resizeDepth(source: FloatArray, sourceWidth: Int, sourceHeight: Int, width: Int, height: Int): FloatArray {
        if (sourceWidth == width && sourceHeight == height) return source
        val result = FloatArray(width * height)
        for (y in 0 until height) {
            val fy = ((y + 0.5f) * sourceHeight / height - 0.5f).coerceIn(0f, (sourceHeight - 1).toFloat())
            val y0 = floor(fy).toInt()
            val y1 = (y0 + 1).coerceAtMost(sourceHeight - 1)
            val wy = fy - y0
            for (x in 0 until width) {
                val fx = ((x + 0.5f) * sourceWidth / width - 0.5f).coerceIn(0f, (sourceWidth - 1).toFloat())
                val x0 = floor(fx).toInt()
                val x1 = (x0 + 1).coerceAtMost(sourceWidth - 1)
                val wx = fx - x0
                val top = source[y0 * sourceWidth + x0] * (1f - wx) + source[y0 * sourceWidth + x1] * wx
                val bottom = source[y1 * sourceWidth + x0] * (1f - wx) + source[y1 * sourceWidth + x1] * wx
                result[y * width + x] = top * (1f - wy) + bottom * wy
            }
        }
        return result
    }

    private fun warpEye(source: IntArray, depth: FloatArray, width: Int, height: Int, shift: Float): IntArray {
        val output = IntArray(source.size)
        val zBuffer = FloatArray(width)
        val valid = BooleanArray(width)
        val leftNearest = IntArray(width)
        val rightNearest = IntArray(width)
        for (y in 0 until height) {
            java.util.Arrays.fill(zBuffer, Float.NEGATIVE_INFINITY)
            java.util.Arrays.fill(valid, false)
            val row = y * width
            for (x in 0 until width) {
                val z = depth[row + x]
                val destinationX = (x + shift * (z - 0.5f)).roundToInt().coerceIn(0, width - 1)
                if (!valid[destinationX] || z > zBuffer[destinationX]) {
                    zBuffer[destinationX] = z
                    output[row + destinationX] = source[row + x]
                    valid[destinationX] = true
                }
            }
            var nearest = -1
            for (x in 0 until width) {
                if (valid[x]) nearest = x
                leftNearest[x] = nearest
            }
            nearest = -1
            for (x in width - 1 downTo 0) {
                if (valid[x]) nearest = x
                rightNearest[x] = nearest
            }
            for (x in 0 until width) {
                if (valid[x]) continue
                val left = leftNearest[x]
                val right = rightNearest[x]
                val fillFrom = when {
                    left < 0 -> right
                    right < 0 -> left
                    zBuffer[left] <= zBuffer[right] -> left
                    else -> right
                }
                output[row + x] = if (fillFrom >= 0) output[row + fillFrom] else source[row + x]
            }
        }
        return output
    }
}
