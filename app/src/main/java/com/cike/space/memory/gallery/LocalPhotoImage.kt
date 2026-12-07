package com.cike.space.memory.gallery

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.cike.space.memory.repository.MemoryRecord
import com.pico.spatial.ui.design.Text
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

internal sealed interface PhotoImageResult {
    data object Loading : PhotoImageResult
    data object Unavailable : PhotoImageResult
    data class Ready(val bitmap: Bitmap) : PhotoImageResult
}

internal object LocalPhotoImages {
    private val thumbnails = object : LruCache<String, Bitmap>(20 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap) = value.byteCount
    }

    suspend fun load(file: File, maxSide: Int): PhotoImageResult = withContext(Dispatchers.IO) {
        val key = "${file.absolutePath}:${file.lastModified()}:${maxSide}"
        if (maxSide <= 512) thumbnails.get(key)?.let { return@withContext PhotoImageResult.Ready(it) }
        try {
            // ImageDecoder handles EXIF orientation and supported HEIC/JPEG codecs.
            val bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(file)) { decoder, info, _ ->
                val scale = minOf(1.0, maxSide.toDouble() / maxOf(info.size.width, info.size.height).coerceAtLeast(1))
                decoder.setTargetSize((info.size.width * scale).roundToInt().coerceAtLeast(1), (info.size.height * scale).roundToInt().coerceAtLeast(1))
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
            if (maxSide <= 512) thumbnails.put(key, bitmap)
            PhotoImageResult.Ready(bitmap)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            PhotoImageResult.Unavailable
        }
    }
}

@Composable
internal fun LocalPhotoImage(record: MemoryRecord, maxSide: Int, modifier: Modifier = Modifier, scale: ContentScale = ContentScale.Fit) {
    val result = produceState<PhotoImageResult>(PhotoImageResult.Loading, record.id, maxSide) {
        value = PhotoImageResult.Loading
        value = LocalPhotoImages.load(record.photo, maxSide)
    }.value
    PhotoBitmap(result, record.originalFilename, modifier, scale)
}

@Composable
internal fun PhotoBitmap(result: PhotoImageResult, description: String, modifier: Modifier = Modifier, scale: ContentScale = ContentScale.Fit) {
    Box(modifier, contentAlignment = Alignment.Center) {
        when (result) {
            PhotoImageResult.Loading -> Text("加载照片…")
            PhotoImageResult.Unavailable -> Text("此格式暂无法显示，原片已保留")
            is PhotoImageResult.Ready -> Image(bitmap = result.bitmap.asImageBitmap(), contentDescription = description, modifier = Modifier.matchParentSize(), contentScale = scale)
        }
    }
}
