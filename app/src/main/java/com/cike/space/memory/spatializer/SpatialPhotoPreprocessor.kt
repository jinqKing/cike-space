package com.cike.space.memory.spatializer

import android.graphics.Bitmap
import kotlin.math.abs
import kotlin.math.floor

/** Depth Anything V2 Small model contract: float32 NCHW [1,3,518,686], RGB normalized. */
internal object SpatialPhotoPreprocessor {
    const val WIDTH = 686
    const val HEIGHT = 518
    private val means = floatArrayOf(0.485f, 0.456f, 0.406f)
    private val stds = floatArrayOf(0.229f, 0.224f, 0.225f)

    fun toNchw(bitmap: Bitmap): FloatArray {
        require(bitmap.width > 0 && bitmap.height > 0)
        val sourceWidth = bitmap.width
        val sourceHeight = bitmap.height
        val pixels = IntArray(sourceWidth * sourceHeight)
        bitmap.getPixels(pixels, 0, sourceWidth, 0, 0, sourceWidth, sourceHeight)
        val xSamples = axisSamples(sourceWidth, WIDTH)
        val ySamples = axisSamples(sourceHeight, HEIGHT)
        val horizontal = FloatArray(sourceHeight * WIDTH * 3)

        for (y in 0 until sourceHeight) {
            val sourceRow = y * sourceWidth
            val targetRow = y * WIDTH * 3
            for (x in 0 until WIDTH) {
                val sample = xSamples[x]
                for (channel in 0..2) {
                    var value = 0f
                    for (tap in 0..3) {
                        val pixel = pixels[sourceRow + sample.indices[tap]]
                        val component = when (channel) {
                            0 -> (pixel ushr 16) and 0xff
                            1 -> (pixel ushr 8) and 0xff
                            else -> pixel and 0xff
                        }
                        value += component * sample.weights[tap]
                    }
                    horizontal[targetRow + x * 3 + channel] = value
                }
            }
        }

        val output = FloatArray(3 * HEIGHT * WIDTH)
        for (y in 0 until HEIGHT) {
            val sample = ySamples[y]
            for (x in 0 until WIDTH) {
                for (channel in 0..2) {
                    var value = 0f
                    for (tap in 0..3) {
                        val index = (sample.indices[tap] * WIDTH + x) * 3 + channel
                        value += horizontal[index] * sample.weights[tap]
                    }
                    output[(channel * HEIGHT + y) * WIDTH + x] =
                        (value / 255f - means[channel]) / stds[channel]
                }
            }
        }
        return output
    }

    private data class AxisSample(val indices: IntArray, val weights: FloatArray)

    private fun axisSamples(sourceSize: Int, targetSize: Int): Array<AxisSample> = Array(targetSize) { target ->
        val coordinate = (target + 0.5f) * sourceSize / targetSize - 0.5f
        val base = floor(coordinate).toInt()
        val indices = IntArray(4)
        val weights = FloatArray(4)
        var total = 0f
        for (tap in 0..3) {
            val sourceIndex = base + tap - 1
            indices[tap] = sourceIndex.coerceIn(0, sourceSize - 1)
            weights[tap] = cubicWeight(coordinate - sourceIndex)
            total += weights[tap]
        }
        if (abs(total) > 1e-6f) for (tap in 0..3) weights[tap] /= total
        AxisSample(indices, weights)
    }

    // Catmull-Rom-family cubic kernel, a=-0.75 (PyTorch bicubic convention).
    private fun cubicWeight(distance: Float): Float {
        val x = abs(distance)
        val a = -0.75f
        return when {
            x <= 1f -> (a + 2f) * x * x * x - (a + 3f) * x * x + 1f
            x < 2f -> a * x * x * x - 5f * a * x * x + 8f * a * x - 4f * a
            else -> 0f
        }
    }
}
