package com.cike.space.memory.exif

import java.time.LocalDateTime
import java.time.ZoneOffset

enum class PhotoFormat(val extension: String) {
    HEIC("heic"), JPEG("jpg"), DNG("dng")
}

data class PhotoCoordinates(val latitude: Double, val longitude: Double)

enum class HeadingReference { TRUE_NORTH, MAGNETIC_NORTH }

data class PhotoTime(val local: LocalDateTime, val offset: ZoneOffset?) {
    val instant get() = offset?.let(local::toInstant)
}

data class CameraParameters(
    val make: String? = null,
    val model: String? = null,
    val lensModel: String? = null,
    val focalLengthMm: Double? = null,
    val focalLength35Mm: Int? = null,
    val aperture: Double? = null,
    val exposureSeconds: Double? = null,
    val iso: Int? = null,
)

data class PhotoMetadata(
    val format: PhotoFormat,
    val coordinates: PhotoCoordinates? = null,
    val altitudeMeters: Double? = null,
    val horizontalAccuracyMeters: Double? = null,
    val capturedAt: PhotoTime? = null,
    val exifOrientation: Int? = null,
    val imageHeadingDegrees: Double? = null,
    val headingReference: HeadingReference? = null,
    val width: Int? = null,
    val height: Int? = null,
    val camera: CameraParameters = CameraParameters(),
    val livePhotoContentId: String? = null,
)
