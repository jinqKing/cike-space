package com.cike.space.memory.spatializer

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING
import java.security.MessageDigest

/** Copies the bundled model into app-private storage and verifies it before inference. */
internal object SpatialPhotoModelRepository {
    private const val MODEL_ASSET = "spatial-photo/depth-anything-v2-small.tflite"
    private const val MODEL_FILE = "depth-anything-v2-small-wi8-afp32.tflite"
    private const val MODEL_SIZE = 27_733_680L
    private const val MODEL_SHA256 = "f74509422e4a9270a354b249a9193abdd4903354be63701262238a7f4b869611"

    suspend fun ensureModel(context: Context, onProgress: suspend (String) -> Unit): File =
        withContext(Dispatchers.IO) {
            val destination = File(context.noBackupFilesDir, "models/$MODEL_FILE")
            if (isValid(destination)) return@withContext destination
            destination.parentFile?.mkdirs()
            destination.delete()

            val part = File(destination.parentFile, "$MODEL_FILE.part")
            part.delete()
            onProgress("正在校验内置景深模型…")
            try {
                context.assets.open(MODEL_ASSET).use { input ->
                    val digest = MessageDigest.getInstance("SHA-256")
                    var total = 0L
                    FileOutputStream(part).use { output ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val count = input.read(buffer)
                            if (count < 0) break
                            output.write(buffer, 0, count)
                            digest.update(buffer, 0, count)
                            total += count
                        }
                        output.fd.sync()
                    }
                    verifyAndMove(part, destination, total, digest.digest())
                }
            } catch (failure: Exception) {
                part.delete()
                if (failure is kotlinx.coroutines.CancellationException) throw failure
                throw IOException(
                    "APK 未包含可用的 Depth Anything V2 Small 内置模型；请重新打包应用。",
                    failure,
                )
            }
            check(isValid(destination)) { "景深模型复制后完整性校验失败" }
            onProgress("内置景深模型已就绪")
            destination
        }

    private fun verifyAndMove(part: File, destination: File, size: Long, digest: ByteArray) {
        val hash = digest.joinToString("") { "%02x".format(it) }
        if (size != MODEL_SIZE || hash != MODEL_SHA256) {
            part.delete()
            throw IOException("景深模型完整性校验失败（size=$size, sha256=$hash）")
        }
        try {
            Files.move(part.toPath(), destination.toPath(), ATOMIC_MOVE, REPLACE_EXISTING)
        } catch (_: Exception) {
            Files.move(part.toPath(), destination.toPath(), REPLACE_EXISTING)
        }
    }

    private fun isValid(file: File): Boolean {
        if (!file.isFile || file.length() != MODEL_SIZE) return false
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) } == MODEL_SHA256
    }
}
