package com.cike.space.memory.exif

import androidx.exifinterface.media.ExifInterface as Exif
import java.io.File
import java.io.IOException
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import java.util.Locale

data class PhotoReadResult(val metadata: PhotoMetadata, val warnings: List<String>)

class ExifMetadataReader {
    @Throws(IOException::class)
    fun read(file: File): PhotoReadResult {
        val format = photoFormat(file) ?: throw IOException("unsupported_photo_format")
        val exif = Exif(file)

        val warnings = mutableListOf<String>()
        val coordinates = exif.latLong?.takeIf {
            exif.tag(Exif.TAG_GPS_LATITUDE_REF) in setOf("N", "S") &&
                exif.tag(Exif.TAG_GPS_LONGITUDE_REF) in setOf("E", "W") &&
                it[0] in -90.0..90.0 && it[1] in -180.0..180.0
        }?.let { PhotoCoordinates(it[0], it[1]) }
        if (coordinates == null && gpsTags.any(exif::hasAttribute)) warnings += "invalid_gps"

        val orientation = exif.positiveInt(Exif.TAG_ORIENTATION)?.takeIf { it in 1..8 }
        if (orientation == null && exif.hasAttribute(Exif.TAG_ORIENTATION)) {
            warnings += "invalid_orientation"
        }
        val heading = exif.number(Exif.TAG_GPS_IMG_DIRECTION)?.takeIf { it >= 0 && it < 360 }
        if (heading == null && exif.hasAttribute(Exif.TAG_GPS_IMG_DIRECTION)) {
            warnings += "invalid_heading"
        }
        val headingReference = when (exif.tag(Exif.TAG_GPS_IMG_DIRECTION_REF)) {
            "T" -> HeadingReference.TRUE_NORTH
            "M" -> HeadingReference.MAGNETIC_NORTH
            else -> null
        }
        val camera = CameraParameters(
            make = exif.tag(Exif.TAG_MAKE),
            model = exif.tag(Exif.TAG_MODEL),
            lensModel = exif.tag(Exif.TAG_LENS_MODEL),
            focalLengthMm = exif.positiveNumber(Exif.TAG_FOCAL_LENGTH),
            focalLength35Mm = exif.positiveInt(Exif.TAG_FOCAL_LENGTH_IN_35MM_FILM),
            aperture = exif.positiveNumber(Exif.TAG_F_NUMBER),
            exposureSeconds = exif.positiveNumber(Exif.TAG_EXPOSURE_TIME),
            iso = exif.positiveInt(Exif.TAG_PHOTOGRAPHIC_SENSITIVITY),
        )
        val capturedAt = exif.captureTime(warnings)
        val width = exif.positiveInt(Exif.TAG_IMAGE_WIDTH)
        val height = exif.positiveInt(Exif.TAG_IMAGE_LENGTH)
        if (width == null || height == null) throw IOException("missing_image_dimensions")
        if (capturedAt == null && coordinates == null && orientation == null && camera == CameraParameters()) {
            warnings += "no_exif_fields"
        }

        return PhotoReadResult(
            PhotoMetadata(
                format = format,
                coordinates = coordinates,
                altitudeMeters = exif.getAltitude(Double.NaN).takeIf(Double::isFinite),
                horizontalAccuracyMeters = exif.number(Exif.TAG_GPS_H_POSITIONING_ERROR)?.takeIf { it >= 0 },
                capturedAt = capturedAt,
                exifOrientation = orientation,
                imageHeadingDegrees = heading,
                headingReference = headingReference,
                width = width,
                height = height,
                camera = camera,
                livePhotoContentId = appleContentIdentifier(exif.getAttributeBytes(Exif.TAG_MAKER_NOTE)),
            ),
            warnings,
        )
    }

    private fun Exif.captureTime(warnings: MutableList<String>): PhotoTime? {
        val original = tag(Exif.TAG_DATETIME_ORIGINAL)
        val digitized = tag(Exif.TAG_DATETIME_DIGITIZED)
        val (date, offsetTag, subSecondTag) = when {
            original != null -> Triple(original, Exif.TAG_OFFSET_TIME_ORIGINAL, Exif.TAG_SUBSEC_TIME_ORIGINAL)
            digitized != null -> Triple(digitized, Exif.TAG_OFFSET_TIME_DIGITIZED, Exif.TAG_SUBSEC_TIME_DIGITIZED)
            else -> return null
        }
        val local = runCatching { LocalDateTime.parse(date, exifDateFormat) }.getOrNull()
        if (local == null) {
            warnings += "invalid_capture_time"
            return null
        }
        val offset = tag(offsetTag)?.let { value ->
            val parsed = if (offsetPattern.matches(value)) runCatching { ZoneOffset.of(value) }.getOrNull() else null
            if (parsed == null) warnings += "invalid_time_offset"
            parsed
        }
        val nanos = tag(subSecondTag)?.let { value ->
            val parsed = value.takeIf { it.all { digit -> digit in '0'..'9' } }
                ?.take(9)?.padEnd(9, '0')?.toIntOrNull()
            if (parsed == null) warnings += "invalid_capture_subseconds"
            parsed
        }
        return PhotoTime(local.withNano(nanos ?: 0), offset)
    }

    private fun Exif.tag(name: String) = getAttribute(name)?.trim()?.takeIf(String::isNotEmpty)
    private fun Exif.number(name: String) = getAttributeDouble(name, Double.NaN).takeIf(Double::isFinite)
    private fun Exif.positiveNumber(name: String) = number(name)?.takeIf { it > 0 }
    private fun Exif.positiveInt(name: String) = getAttributeInt(name, 0).takeIf { it > 0 }

    private companion object {
        val exifDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("uuuu:MM:dd HH:mm:ss", Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT)
        val offsetPattern = Regex("[+-][0-9]{2}:[0-9]{2}")
        val gpsTags = listOf(Exif.TAG_GPS_LATITUDE, Exif.TAG_GPS_LONGITUDE,
            Exif.TAG_GPS_LATITUDE_REF, Exif.TAG_GPS_LONGITUDE_REF)
    }
}
