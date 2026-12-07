package com.cike.space.memory

import android.graphics.Bitmap
import android.net.Uri
import androidx.exifinterface.media.ExifInterface as Exif
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.cike.space.memory.exif.ExifMetadataReader
import com.cike.space.memory.exif.HeadingReference
import com.cike.space.memory.exif.PhotoFormat
import com.cike.space.memory.exif.movieContentIdentifier
import com.cike.space.memory.importer.PhotoImporter
import com.cike.space.memory.location.MockCampusLocationResolver
import com.cike.space.memory.repository.MemoryRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.File
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.time.Instant

@RunWith(AndroidJUnit4::class)
class PhotoImportTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val folder = Files.createTempDirectory(context.cacheDir.toPath(), "photo-test-").toFile()
    private val reader = ExifMetadataReader()

    @After fun cleanUp() { folder.deleteRecursively() }

    @Test fun jpegMetadataAndOriginalTimezone() {
        val image = jpeg("original.jpg") {
            setLatLong(-33.88, -70.65)
            setAltitude(-27.0)
            setAttribute(Exif.TAG_GPS_IMG_DIRECTION, "451/2")
            setAttribute(Exif.TAG_GPS_IMG_DIRECTION_REF, "M")
            setAttribute(Exif.TAG_DATETIME_ORIGINAL, "2026:11:12 15:42:17")
            setAttribute(Exif.TAG_OFFSET_TIME_ORIGINAL, "+08:00")
            setAttribute(Exif.TAG_SUBSEC_TIME_ORIGINAL, "123")
            setAttribute(Exif.TAG_ORIENTATION, "7")
            setAttribute(Exif.TAG_MAKE, "Test camera")
            setAttribute(Exif.TAG_FOCAL_LENGTH, "43/10")
            setAttribute(Exif.TAG_EXPOSURE_TIME, "1/125")
            setAttribute(Exif.TAG_PHOTOGRAPHIC_SENSITIVITY, "80")
        }
        val result = reader.read(image)
        val metadata = result.metadata
        assertEquals(PhotoFormat.JPEG, metadata.format)
        assertEquals(-33.88, metadata.coordinates!!.latitude, 1e-6)
        assertEquals(-70.65, metadata.coordinates.longitude, 1e-6)
        assertEquals(-27.0, metadata.altitudeMeters!!, 1e-6)
        assertEquals(225.5, metadata.imageHeadingDegrees!!, 1e-6)
        assertEquals(HeadingReference.MAGNETIC_NORTH, metadata.headingReference)
        assertEquals(Instant.parse("2026-11-12T07:42:17.123Z"), metadata.capturedAt!!.instant)
        assertEquals(7, metadata.exifOrientation)
        assertEquals(4.3, metadata.camera.focalLengthMm!!, 1e-6)
        assertEquals(0.008, metadata.camera.exposureSeconds!!, 1e-6)
        assertEquals(80, metadata.camera.iso)
        assertTrue(result.warnings.toString(), result.warnings.isEmpty())
    }

    @Test fun noGpsAndMalformedValues() {
        val plain = reader.read(jpeg("plain.jpg"))
        assertNull(plain.metadata.coordinates)
        assertNull(plain.metadata.capturedAt)
        assertTrue("no_exif_fields" in plain.warnings)
        val invalid = reader.read(jpeg("invalid.jpg") {
            setAttribute(Exif.TAG_GPS_LATITUDE, "40/1,0/1,0/1")
            setAttribute(Exif.TAG_DATETIME_ORIGINAL, "2026:02:30 09:00:00")
        })
        assertNull(invalid.metadata.coordinates)
        assertNull(invalid.metadata.capturedAt)
        assertTrue(invalid.warnings.containsAll(listOf("invalid_gps", "invalid_capture_time")))
        val floating = reader.read(jpeg("local.jpg") {
            setAttribute(Exif.TAG_DATETIME_ORIGINAL, "2026:11:12 09:00:00")
        })
        assertNotNull(floating.metadata.capturedAt)
        assertNull(floating.metadata.capturedAt!!.instant)
        val broken = File(folder, "broken.heic").apply { writeText("not a photo") }
        assertThrows(IOException::class.java) { reader.read(broken) }
    }

    @Test fun dngSignatureAndMetadata() {
        val dng = File(folder, "synthetic.dng").apply { writeBytes(tiff(withDngVersion = true)) }
        val metadata = reader.read(dng).metadata
        assertEquals(PhotoFormat.DNG, metadata.format)
        assertEquals(2, metadata.width)
        assertEquals(2, metadata.height)
        val tiff = File(folder, "ordinary.tiff").apply { writeBytes(tiff(withDngVersion = false)) }
        assertThrows(IOException::class.java) { reader.read(tiff) }
    }

    @Test fun livePhotoPairAndRepositoryRoundTrip() = runBlocking {
        val still = jpeg("still.jpg") {
            setAttribute(Exif.TAG_MAKER_NOTE, String(appleMakerNote(), Charsets.US_ASCII))
            setLatLong(39.992, 116.308)
        }
        val movie = File(folder, "different-name.mov").apply { writeBytes(quickTime(contentId)) }
        val unpaired = File(folder, "still.mov").apply { writeBytes(quickTime("10203040-5060-7080-90ab-cdef12345678")) }
        val missingGps = jpeg("nogps.jpg")
        val storage = File(folder, "saved")
        val importer = PhotoImporter(context, MemoryRepository(storage), MockCampusLocationResolver())

        assertEquals(contentId, reader.read(still).metadata.livePhotoContentId)
        assertEquals(contentId, movieContentIdentifier(movie))
        val result = importer.importPhotos(listOf(still, movie, missingGps, unpaired).map(Uri::fromFile))
        assertEquals(result.issues.toString(), 2, result.memories.size)
        assertEquals("unpaired_live_photo_video", result.issues.single().reason)
        val repository = MemoryRepository(storage)
        val record = result.memories.first()
        assertEquals("pku", record.campusLocation?.campusId)
        assertNull(result.memories.last().campusLocation)
        assertNull(MockCampusLocationResolver().resolve(31.3, 121.5))
        assertEquals(record, repository.find(record.id))
        assertEquals(result.memories.toSet(), repository.list().toSet())
        assertArrayEquals(still.readBytes(), record.photo.readBytes())
        assertArrayEquals(movie.readBytes(), record.livePhotoVideo!!.readBytes())
    }

    private fun jpeg(name: String, attributes: (Exif.() -> Unit)? = null): File = File(folder, name).apply {
        val bitmap = Bitmap.createBitmap(8, 6, Bitmap.Config.ARGB_8888)
        try {
            outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it)) }
        } finally {
            bitmap.recycle()
        }
        if (attributes != null) Exif(this).apply { attributes(); saveAttributes() }
    }

    private fun tiff(withDngVersion: Boolean): ByteArray {
        val tags = if (withDngVersion) 3 else 2
        return ByteBuffer.allocate(8 + 2 + 12 * tags + 4).order(ByteOrder.LITTLE_ENDIAN).apply {
            put(byteArrayOf(73, 73, 42, 0)).putInt(8).putShort(tags.toShort())
            putShort(256).putShort(4).putInt(1).putInt(2)
            putShort(257).putShort(4).putInt(1).putInt(2)
            if (withDngVersion) putShort(50706.toShort()).putShort(1).putInt(4).put(byteArrayOf(1, 4, 0, 0))
            putInt(0)
        }.array()
    }

    private fun appleMakerNote(): ByteArray {
        val idBytes = "$contentId\u0000".toByteArray(Charsets.US_ASCII)
        return ByteBuffer.allocate(32 + idBytes.size).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("Apple iOS\u0000".toByteArray(Charsets.US_ASCII)).putShort(1).putShort(0x4949).putShort(1)
            putShort(0x11).putShort(2).putInt(idBytes.size).putInt(32).putInt(0).put(idBytes)
        }.array()
    }

    private fun quickTime(id: String): ByteArray {
        val key = "com.apple.quicktime.content.identifier".toByteArray(Charsets.US_ASCII)
        val keys = box("keys", intBytes(0) + intBytes(1) + box("mdta", key))
        val value = box("data", intBytes(1) + intBytes(0) + id.toByteArray(Charsets.US_ASCII))
        val items = box("ilst", intBytes(8 + value.size) + intBytes(1) + value)
        return box("ftyp", "qt  \u0000\u0000\u0000\u0000qt  ".toByteArray(Charsets.US_ASCII)) +
            box("moov", box("meta", keys + items))
    }

    private fun box(type: String, payload: ByteArray) =
        intBytes(payload.size + 8) + type.toByteArray(Charsets.US_ASCII) + payload

    private fun intBytes(value: Int): ByteArray = ByteArrayOutputStream(4).use { bytes ->
        DataOutputStream(bytes).writeInt(value)
        bytes.toByteArray()
    }

    private companion object {
        const val contentId = "00112233-4455-6677-8899-aabbccddeeff"
    }
}
