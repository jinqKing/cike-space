package com.cike.space.memory.repository

import com.cike.space.memory.exif.CameraParameters
import com.cike.space.memory.exif.HeadingReference
import com.cike.space.memory.exif.PhotoCoordinates
import com.cike.space.memory.exif.PhotoFormat
import com.cike.space.memory.exif.PhotoMetadata
import com.cike.space.memory.exif.PhotoTime
import com.cike.space.memory.location.CampusLocalPosition
import com.cike.space.memory.location.CampusLocation
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.UUID

internal fun MemoryRecord.toJson() = JSONObject()
    .put("version", 1)
    .put("importedAt", importedAt.toString())
    .put("originalFilename", originalFilename)
    .put("metadata", metadata.toJson())
    .put("campusLocation", campusLocation?.let {
        JSONObject().put("campusId", it.campusId).put("buildingId", it.buildingId)
            .put("eastMeters", it.localPosition.eastMeters).put("northMeters", it.localPosition.northMeters)
    })
    .put("hasLivePhotoVideo", livePhotoVideo != null)
    .put("warnings", JSONArray(warnings))

private fun PhotoMetadata.toJson() = JSONObject()
    .put("format", format.name)
    .put("latitude", coordinates?.latitude)
    .put("longitude", coordinates?.longitude)
    .put("altitudeMeters", altitudeMeters)
    .put("horizontalAccuracyMeters", horizontalAccuracyMeters)
    .put("capturedAtLocal", capturedAt?.local?.toString())
    .put("capturedAtOffset", capturedAt?.offset?.id)
    .put("exifOrientation", exifOrientation)
    .put("imageHeadingDegrees", imageHeadingDegrees)
    .put("headingReference", headingReference?.name)
    .put("width", width)
    .put("height", height)
    .put("livePhotoContentId", livePhotoContentId)
    .put("camera", JSONObject()
        .put("make", camera.make).put("model", camera.model).put("lensModel", camera.lensModel)
        .put("focalLengthMm", camera.focalLengthMm).put("focalLength35Mm", camera.focalLength35Mm)
        .put("aperture", camera.aperture).put("exposureSeconds", camera.exposureSeconds).put("iso", camera.iso))

internal fun JSONObject.toMemoryRecord(folder: File, id: UUID, videoFilename: String): MemoryRecord {
    if (getInt("version") != 1) throw IOException("unsupported_memory_record_version")
    val metadata = getJSONObject("metadata").toPhotoMetadata()
    val location = optJSONObject("campusLocation")?.let {
        CampusLocation(it.getString("campusId"), it.stringOrNull("buildingId"),
            CampusLocalPosition(it.getDouble("eastMeters"), it.getDouble("northMeters")))
    }
    val warnings = getJSONArray("warnings")
    return MemoryRecord(
        id, Instant.parse(getString("importedAt")), getString("originalFilename"), metadata, location,
        File(folder, "photo.${metadata.format.extension}"),
        if (getBoolean("hasLivePhotoVideo")) File(folder, videoFilename) else null,
        List(warnings.length(), warnings::getString),
    )
}

private fun JSONObject.toPhotoMetadata() = PhotoMetadata(
    format = PhotoFormat.valueOf(getString("format")),
    coordinates = if (has("latitude") && has("longitude")) {
        PhotoCoordinates(getDouble("latitude"), getDouble("longitude"))
    } else null,
    altitudeMeters = doubleOrNull("altitudeMeters"),
    horizontalAccuracyMeters = doubleOrNull("horizontalAccuracyMeters"),
    capturedAt = stringOrNull("capturedAtLocal")?.let {
        PhotoTime(LocalDateTime.parse(it), stringOrNull("capturedAtOffset")?.let(ZoneOffset::of))
    },
    exifOrientation = intOrNull("exifOrientation"),
    imageHeadingDegrees = doubleOrNull("imageHeadingDegrees"),
    headingReference = stringOrNull("headingReference")?.let(HeadingReference::valueOf),
    width = intOrNull("width"),
    height = intOrNull("height"),
    camera = getJSONObject("camera").let {
        CameraParameters(
            it.stringOrNull("make"), it.stringOrNull("model"), it.stringOrNull("lensModel"),
            it.doubleOrNull("focalLengthMm"), it.intOrNull("focalLength35Mm"),
            it.doubleOrNull("aperture"), it.doubleOrNull("exposureSeconds"), it.intOrNull("iso"),
        )
    },
    livePhotoContentId = stringOrNull("livePhotoContentId"),
)

private fun JSONObject.stringOrNull(key: String) = if (isNull(key)) null else getString(key)
private fun JSONObject.doubleOrNull(key: String) = if (isNull(key)) null else getDouble(key)
private fun JSONObject.intOrNull(key: String) = if (isNull(key)) null else getInt(key)
