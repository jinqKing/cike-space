package com.cike.space.memory

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.cike.space.memory.exif.ExifMetadataReader
import com.cike.space.memory.exif.PhotoMetadata
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileNotFoundException
import java.security.DigestInputStream
import java.security.MessageDigest

@RunWith(AndroidJUnit4::class)
class PhotoParserCoverageTest {
    @Test
    fun originalPhotoCorpus() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val assets = instrumentation.context.assets
        val manifest = try {
            assets.open("sample-manifest.json").bufferedReader().use { JSONObject(it.readText()) }
        } catch (_: FileNotFoundException) {
            assumeTrue("Provide -PphotoSamplesDir to verify original photos", false)
            return
        }
        val samples = manifest.getJSONArray("samples")
        assertTrue("Sample manifest is empty", samples.length() > 0)
        val reader = ExifMetadataReader()
        val coverage = mutableMapOf<String, Coverage>()
        val sampleResults = JSONArray()
        val anomalies = JSONArray()
        val failures = mutableListOf<String>()

        repeat(samples.length()) { index ->
            val sample = samples.getJSONObject(index)
            val filename = sample.getString("filename")
            val format = sample.getString("format")
            val metrics = coverage.getOrPut(format) { Coverage() }
            metrics.total++
            val scratch = File.createTempFile("photo-coverage-", ".bin", instrumentation.targetContext.cacheDir)
            try {
                val digest = MessageDigest.getInstance("SHA-256")
                DigestInputStream(assets.open(filename), digest).use { source ->
                    scratch.outputStream().use { source.copyTo(it) }
                }
                check(scratch.length() == sample.getLong("bytes")) { "size_mismatch" }
                val hash = digest.digest().joinToString("") { "%02x".format(it) }
                check(hash.equals(sample.getString("sha256"), ignoreCase = true)) { "checksum_mismatch" }
                val result = reader.read(scratch)
                val metadata = result.metadata
                check(metadata.format.name == format) { "format_mismatch" }
                check(metadata.camera.make == sample.getString("make")) { "camera_make_mismatch" }
                check(metadata.camera.model == sample.getString("model")) { "camera_model_mismatch" }
                val present = metadata.fieldsPresent()
                present.filterValues { it }.keys.forEach { field -> metrics.fields.merge(field, 1, Int::plus) }
                metrics.parsed++
                result.warnings.forEach { warning -> anomalies.put(finding(filename, "warning", warning)) }
                sampleResults.put(JSONObject().put("filename", filename).put("format", format)
                    .put("sha256", hash).put("result", "parsed").put("fieldsPresent", JSONObject(present)))
            } catch (error: Exception) {
                val reason = error.message ?: error.javaClass.simpleName
                failures += "$filename ($reason)"
                anomalies.put(finding(filename, "error", reason))
                sampleResults.put(JSONObject().put("filename", filename).put("format", format).put("result", "failed"))
            } finally {
                scratch.delete()
            }
        }

        val fieldNames = PhotoMetadata(com.cike.space.memory.exif.PhotoFormat.HEIC).fieldsPresent().keys
        val formats = coverage.mapValues { (_, metrics) ->
            JSONObject().put("total", metrics.total).put("parsed", metrics.parsed)
                .put("fields", JSONObject(fieldNames.associateWith { name ->
                    val count = metrics.fields[name] ?: 0
                    JSONObject().put("present", count).put("total", metrics.total)
                        .put("percent", count * 100.0 / metrics.total)
                }))
        }
        val report = JSONObject().put("corpusType", "originals").put("formats", JSONObject(formats))
            .put("originalInventory", manifest.getJSONObject("originalInventory"))
            .put("samples", sampleResults).put("anomalies", anomalies)
        File(instrumentation.targetContext.noBackupFilesDir, "photo-parser-report.json").writeText(report.toString(2))
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    private fun finding(filename: String, severity: String, reason: String) =
        JSONObject().put("filename", filename).put("severity", severity).put("reason", reason)

    private data class Coverage(var total: Int = 0, var parsed: Int = 0, val fields: MutableMap<String, Int> = mutableMapOf())

    private fun PhotoMetadata.fieldsPresent() = linkedMapOf(
        "coordinates" to (coordinates != null),
        "altitudeMeters" to (altitudeMeters != null),
        "horizontalAccuracyMeters" to (horizontalAccuracyMeters != null),
        "capturedAtLocal" to (capturedAt != null),
        "captureTimeOffset" to (capturedAt?.offset != null),
        "captureInstant" to (capturedAt?.instant != null),
        "exifOrientation" to (exifOrientation != null),
        "imageHeadingDegrees" to (imageHeadingDegrees != null),
        "headingReference" to (headingReference != null),
        "width" to (width != null),
        "height" to (height != null),
        "cameraMake" to (camera.make != null),
        "cameraModel" to (camera.model != null),
        "lensModel" to (camera.lensModel != null),
        "focalLengthMm" to (camera.focalLengthMm != null),
        "focalLength35Mm" to (camera.focalLength35Mm != null),
        "aperture" to (camera.aperture != null),
        "exposureSeconds" to (camera.exposureSeconds != null),
        "iso" to (camera.iso != null),
        "livePhotoContentId" to (livePhotoContentId != null),
    )
}
