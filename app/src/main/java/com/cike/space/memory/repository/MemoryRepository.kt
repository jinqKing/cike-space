package com.cike.space.memory.repository

import android.content.Context
import com.cike.space.memory.exif.PhotoMetadata
import com.cike.space.memory.location.CampusLocation
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.time.Instant
import java.util.UUID

data class MemoryRecord(
    val id: UUID,
    val importedAt: Instant,
    val originalFilename: String,
    val metadata: PhotoMetadata,
    val campusLocation: CampusLocation?,
    val photo: File,
    val livePhotoVideo: File?,
    val warnings: List<String>,
)

class MemoryRepository(private val directory: File) {
    constructor(context: Context) : this(File(context.noBackupFilesDir, "memories"))

    fun list(): List<MemoryRecord> {
        if (!directory.exists()) return emptyList()
        val folders = directory.listFiles() ?: throw IOException("memory_directory_unreadable")
        return folders.mapNotNull { folder ->
            val id = runCatching { UUID.fromString(folder.name) }.getOrNull()
            if (id == null || folder.name != id.toString() || !folder.isDirectory) null else read(folder, id)
        }.sortedByDescending(MemoryRecord::importedAt)
    }

    fun find(id: UUID): MemoryRecord? {
        val folder = File(directory, id.toString())
        return if (folder.isDirectory) read(folder, id) else null
    }

    internal fun save(
        originalFilename: String,
        metadata: PhotoMetadata,
        campusLocation: CampusLocation?,
        photo: File,
        video: File?,
        warnings: List<String>,
    ): MemoryRecord {
        Files.createDirectories(directory.toPath())
        val id = UUID.randomUUID()
        val destination = File(directory, id.toString())
        val staging = Files.createTempDirectory(directory.toPath(), ".import-").toFile()
        val photoName = "photo.${metadata.format.extension}"
        val record = MemoryRecord(
            id, Instant.now(), originalFilename, metadata, campusLocation,
            File(destination, photoName), video?.let { File(destination, videoFilename) }, warnings,
        )
        try {
            photo.copyTo(File(staging, photoName))
            video?.copyTo(File(staging, videoFilename))
            File(staging, recordFilename).writeText(record.toJson().toString())
            Files.move(staging.toPath(), destination.toPath(), ATOMIC_MOVE)
        } finally {
            staging.deleteRecursively()
        }
        return record
    }

    private fun read(folder: File, id: UUID): MemoryRecord =
        JSONObject(File(folder, recordFilename).readText()).toMemoryRecord(folder, id, videoFilename)

    private companion object {
        const val recordFilename = "metadata.json"
        const val videoFilename = "live.mov"
    }
}
