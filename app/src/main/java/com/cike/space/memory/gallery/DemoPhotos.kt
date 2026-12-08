package com.cike.space.memory.gallery

import android.content.pm.ApplicationInfo
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.cike.space.memory.exif.PhotoFormat
import com.cike.space.memory.exif.PhotoMetadata
import com.cike.space.memory.repository.MemoryRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Instant
import java.util.UUID

/** Local opt-in debug-only assets, never written to the user's memory repository. */
@Composable
internal fun rememberDemoPhotos(): List<MemoryRecord> {
    val context = LocalContext.current.applicationContext
    return produceState(emptyList<MemoryRecord>(), context) {
        if (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE == 0) return@produceState
        value = withContext(Dispatchers.IO) {
            val dir = File(context.cacheDir, "demo-memory").apply { mkdirs() }
            context.assets.list("demo-memory").orEmpty().filter { it.matches(Regex("sample-[0-9]+[.]jpg")) }.sorted().mapNotNull { name ->
                runCatching {
                    val file = File(dir, name)
                    context.assets.open("demo-memory/$name").use { input -> file.outputStream().use { input.copyTo(it) } }
                    MemoryRecord(UUID.nameUUIDFromBytes(("demo-memory/$name").toByteArray()), Instant.EPOCH,
                        "燕园实景 " + name.substringAfter("sample-").substringBefore("."), PhotoMetadata(PhotoFormat.JPEG),
                        null, file, null, emptyList())
                }.getOrNull()
            }
        }
    }.value
}
