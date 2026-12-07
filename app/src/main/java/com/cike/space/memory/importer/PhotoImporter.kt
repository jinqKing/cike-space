package com.cike.space.memory.importer

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.cike.space.memory.exif.ExifMetadataReader
import com.cike.space.memory.exif.PhotoReadResult
import com.cike.space.memory.exif.movieContentIdentifier
import com.cike.space.memory.location.CampusLocationResolver
import com.cike.space.memory.repository.MemoryRecord
import com.cike.space.memory.repository.MemoryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.nio.file.Files

data class ImportIssue(val filename: String, val reason: String)
data class PhotoImportResult(val memories: List<MemoryRecord>, val issues: List<ImportIssue>)

class PhotoImporter(
    context: Context,
    private val repository: MemoryRepository,
    private val campusResolver: CampusLocationResolver,
) {
    private val resolver = context.contentResolver
    private val cache = context.cacheDir
    private val reader = ExifMetadataReader()

    suspend fun importPhotos(uris: List<Uri>): PhotoImportResult = withContext(Dispatchers.IO) {
        val photos = mutableListOf<StagedPhoto>()
        val videos = mutableListOf<StagedVideo>()
        val issues = mutableListOf<ImportIssue>()
        val staging = Files.createTempDirectory(cache.toPath(), "memory-import-").toFile()
        try {
            uris.distinct().forEachIndexed { index, uri ->
                ensureActive()
                var filename = uri.lastPathSegment?.substringAfterLast('/') ?: "Photo ${index + 1}"
                try {
                    filename = resolver.displayName(uri) ?: filename
                    val file = File(staging, index.toString())
                    val input = resolver.openInputStream(uri) ?: throw IOException("document_unreadable")
                    input.use { source -> file.outputStream().use { source.copyTo(it) } }
                    if (filename.endsWith(".mov", ignoreCase = true) || resolver.getType(uri)?.startsWith("video/") == true) {
                        val id = movieContentIdentifier(file) ?: throw IOException("missing_live_photo_video_identifier")
                        videos += StagedVideo(filename, file, id)
                    } else {
                        photos += StagedPhoto(filename, file, reader.read(file))
                    }
                } catch (error: IOException) {
                    issues += ImportIssue(filename, error.message ?: "document_unreadable")
                } catch (_: SecurityException) {
                    issues += ImportIssue(filename, "document_access_denied")
                }
            }

            val photosById = photos.groupBy { it.result.metadata.livePhotoContentId }
            val videosById = videos.groupBy(StagedVideo::id)
            val paired = mutableSetOf<StagedVideo>()
            val memories = photos.mapNotNull { photo ->
                ensureActive()
                val metadata = photo.result.metadata
                val id = metadata.livePhotoContentId
                val video = videosById[id]?.singleOrNull()?.takeIf { photosById[id]?.size == 1 }
                try {
                    val campus = metadata.coordinates?.let { campusResolver.resolve(it.latitude, it.longitude) }
                    val warnings = photo.result.warnings + if (id != null && video == null) {
                        listOf("live_photo_video_not_paired")
                    } else emptyList()
                    repository.save(photo.name, metadata, campus, photo.file, video?.file, warnings).also {
                        if (video != null) paired += video
                    }
                } catch (_: IOException) {
                    issues += ImportIssue(photo.name, "memory_save_failed")
                    null
                }
            }
            videos.filterNot(paired::contains).forEach { issues += ImportIssue(it.name, "unpaired_live_photo_video") }
            PhotoImportResult(memories, issues)
        } finally {
            staging.deleteRecursively()
        }
    }

    private fun ContentResolver.displayName(uri: Uri): String? =
        query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME)) else null
        }

    private data class StagedPhoto(val name: String, val file: File, val result: PhotoReadResult)
    private data class StagedVideo(val name: String, val file: File, val id: String)
}
