package com.cike.space.memory.exif

import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

internal fun photoFormat(file: File): PhotoFormat? {
    val header = file.inputStream().buffered().use { it.readNBytes(128) }
    if (header.size < 4) return null
    val buffer = ByteBuffer.wrap(header)
    if (buffer.getShort(0).toInt() and 0xffff == 0xffd8 && header[2] == 0xff.toByte()) {
        return PhotoFormat.JPEG
    }
    val tiffByteOrder = when (buffer.getInt(0)) {
        0x49492a00 -> ByteOrder.LITTLE_ENDIAN
        0x4d4d002a -> ByteOrder.BIG_ENDIAN
        else -> null
    }
    if (tiffByteOrder != null) {
        if (header.size < 8) return null
        val firstIfd = buffer.order(tiffByteOrder).getInt(4).toLong() and 0xffffffffL
        return if (hasDngVersion(file, firstIfd, tiffByteOrder)) PhotoFormat.DNG else null
    }
    if (header.size < 16 || String(header, 4, 4, Charsets.US_ASCII) != "ftyp") return null

    val brandBoxEnd = minOf(buffer.getInt(0), header.size)
    for (offset in 8..brandBoxEnd - 4 step 4) {
        if (offset == 12) continue // Minor version, between major and compatible brands.
        if (String(header, offset, 4, Charsets.US_ASCII) in heicBrands) return PhotoFormat.HEIC
    }
    return null
}

// DNGVersion is required in the primary TIFF directory. AndroidX supplies the photo's EXIF fields.
private fun hasDngVersion(file: File, firstIfd: Long, order: ByteOrder): Boolean =
    RandomAccessFile(file, "r").use { tiff ->
        if (firstIfd !in 8..tiff.length() - 2) return@use false
        tiff.seek(firstIfd)
        val countBytes = ByteArray(2).also(tiff::readFully)
        val count = ByteBuffer.wrap(countBytes).order(order).short.toInt() and 0xffff
        if (count * 12L > tiff.length() - tiff.filePointer) return@use false
        val entryBytes = ByteArray(12)
        val entry = ByteBuffer.wrap(entryBytes).order(order)
        repeat(count) {
            tiff.readFully(entryBytes)
            val tag = entry.getShort(0).toInt() and 0xffff
            if (tag == 50706) {
                return@use entry.getShort(2).toInt() == 1 && entry.getInt(4) == 4 && entry.get(8) != 0.toByte()
            }
        }
        false
    }

private val heicBrands = setOf("heic", "heix", "hevc", "hevx", "heim", "heis", "hevm", "hevs")
