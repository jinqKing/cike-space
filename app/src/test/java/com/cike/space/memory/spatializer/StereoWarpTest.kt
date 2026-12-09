package com.cike.space.memory.spatializer

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StereoWarpTest {
    @Test
    fun flatDepthKeepsBothEyesIdentical() {
        val width = 64
        val height = 24
        val source = IntArray(width * height) { index -> 0xff000000.toInt() or (index * 31) }
        val depth = FloatArray(width * height) { 0.5f }

        val pair = StereoWarp.render(source, depth, width, height, width, height)

        assertArrayEquals(source, pair.left)
        assertArrayEquals(source, pair.right)
    }

    @Test
    fun nearForegroundMovesInOppositeDirections() {
        val width = 400
        val height = 24
        val source = IntArray(width * height) { 0xff203040.toInt() }
        val depth = FloatArray(width * height) { 0.15f }
        for (y in 0 until height) for (x in 150 until 250) {
            source[y * width + x] = 0xffffffff.toInt()
            depth[y * width + x] = 1f
        }

        val pair = StereoWarp.render(source, depth, width, height, width, height)
        val row = height / 2
        fun centroid(pixels: IntArray): Double {
            val xs = (0 until width).filter { pixels[row * width + it] == 0xffffffff.toInt() }
            return xs.average()
        }

        assertTrue("left eye should shift the near object right", centroid(pair.left) > centroid(pair.right))
    }

    @Test
    fun normalizedDepthIsBoundedAndFlatMapsAreNeutral() {
        val flat = StereoWarp.normalizeDepth(FloatArray(100) { 7f })
        assertTrue(flat.all { it == 0.5f })

        val ramp = StereoWarp.normalizeDepth(FloatArray(100) { it.toFloat() })
        assertEquals(0f, ramp.minOrNull()!!, 0.0001f)
        assertEquals(1f, ramp.maxOrNull()!!, 0.0001f)
    }
}
