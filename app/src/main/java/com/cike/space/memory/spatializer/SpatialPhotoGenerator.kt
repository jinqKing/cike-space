package com.cike.space.memory.spatializer

import android.graphics.Bitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING
import kotlin.math.roundToInt

internal object StereoPhotoRenderer {
    private const val MAX_OUTPUT_SIDE = 1600

    fun render(source: Bitmap, rawDepth: FloatArray): Bitmap {
        val scale = minOf(1.0, MAX_OUTPUT_SIDE.toDouble() / maxOf(source.width, source.height).coerceAtLeast(1))
        val width = (source.width * scale).roundToInt().coerceAtLeast(1)
        val height = (source.height * scale).roundToInt().coerceAtLeast(1)
        val scaled = if (width == source.width && height == source.height) source
            else Bitmap.createScaledBitmap(source, width, height, true)
        val pixels = IntArray(width * height)
        scaled.getPixels(pixels, 0, width, 0, 0, width, height)
        val pair = StereoWarp.render(pixels, rawDepth, width, height)
        val sideBySide = IntArray(width * 2 * height)
        for (y in 0 until height) {
            val row = y * width
            val target = y * width * 2
            System.arraycopy(pair.left, row, sideBySide, target, width)
            System.arraycopy(pair.right, row, sideBySide, target + width, width)
        }
        if (scaled !== source) scaled.recycle()
        return Bitmap.createBitmap(sideBySide, width * 2, height, Bitmap.Config.ARGB_8888)
    }
}

internal object SpatialPhotoGenerator {
    suspend fun generate(
        context: android.content.Context,
        source: Bitmap,
        destination: File,
        onProgress: suspend (String) -> Unit,
    ): File {
        val model = SpatialPhotoModelRepository.ensureModel(context, onProgress)
        val depth = SpatialPhotoDepthEstimator.estimate(context, model, source, onProgress)
        onProgress("正在生成左右眼立体图像…")
        val stereo = withContext(Dispatchers.Default) { StereoPhotoRenderer.render(source, depth) }
        try {
            withContext(Dispatchers.IO) {
                val parent = checkNotNull(destination.parentFile)
                parent.mkdirs()
                val temporary = File(parent, ".${destination.name}.tmp")
                try {
                    FileOutputStream(temporary).use { output ->
                        if (!stereo.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                            throw IOException("立体图像写入失败")
                        }
                        output.fd.sync()
                    }
                    try {
                        Files.move(temporary.toPath(), destination.toPath(), ATOMIC_MOVE, REPLACE_EXISTING)
                    } catch (_: Exception) {
                        Files.move(temporary.toPath(), destination.toPath(), REPLACE_EXISTING)
                    }
                } finally {
                    temporary.delete()
                }
            }
        } finally {
            stereo.recycle()
        }
        onProgress("立体照片已生成并缓存在本机")
        return destination
    }
}
