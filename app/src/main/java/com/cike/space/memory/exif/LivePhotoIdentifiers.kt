package com.cike.space.memory.exif

import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale

internal fun appleContentIdentifier(makerNote: ByteArray?): String? {
    if (makerNote == null || makerNote.size < 16 ||
        String(makerNote, 0, 10, Charsets.US_ASCII) != "Apple iOS\u0000"
    ) return null

    val data = ByteBuffer.wrap(makerNote)
    when (data.getShort(12).toInt()) {
        0x4949 -> data.order(ByteOrder.LITTLE_ENDIAN)
        0x4d4d -> data.order(ByteOrder.BIG_ENDIAN)
        else -> return null
    }
    val count = data.getShort(14).toInt() and 0xffff
    if (count > (makerNote.size - 16) / 12) return null
    for (index in 0 until count) {
        val entry = 16 + index * 12
        if (data.getShort(entry).toInt() != 0x11 || data.getShort(entry + 2).toInt() != 2) continue
        val length = data.getInt(entry + 4)
        val start = data.getInt(entry + 8)
        if (length !in 36..64 || start !in 0..makerNote.size - length) return null
        return normalizedIdentifier(String(makerNote, start, length, Charsets.US_ASCII))
    }
    return null
}

internal fun movieContentIdentifier(file: File): String? = RandomAccessFile(file, "r").use { movie ->
    val moov = movie.boxes(0, movie.length()).firstOrNull { it.type == "moov" || it.type == "ftyp" }
        ?.let { box ->
            if (box.type == "moov") box
            else movie.boxes(box.end, movie.length()).firstOrNull { it.type == "moov" }
        } ?: return@use null
    val children = movie.boxes(moov.payload, moov.end).toList()
    val metadata = children.filter { it.type == "meta" } + children.filter { it.type == "udta" }
        .flatMap { movie.boxes(it.payload, it.end).filter { child -> child.type == "meta" }.toList() }
    metadata.firstNotNullOfOrNull { meta ->
        // QuickTime uses a plain box here. ISO BMFF may prefix version and flags.
        movie.readMetadataId(meta.payload, meta.end) ?: movie.readMetadataId(meta.payload + 4, meta.end)
    }
}

private fun RandomAccessFile.readMetadataId(start: Long, end: Long): String? {
    val metadata = boxes(start, end).toList()
    val keys = metadata.firstOrNull { it.type == "keys" } ?: return null
    if (keys.end - keys.payload < 8) return null
    seek(keys.payload + 4)
    val count = readInt()
    if (count !in 1..4096) return null
    var itemIndex: Int? = null
    repeat(count) { index ->
        val entry = filePointer
        if (keys.end - entry < 8) return null
        val size = readInt()
        if (size < 8 || size > keys.end - entry) return null
        val namespace = readText(4)
        if (namespace == "mdta" && size == contentKey.length + 8 && readText(size - 8) == contentKey) {
            itemIndex = index + 1 // ilst items use one-based key indices.
        }
        seek(entry + size)
    }
    val items = metadata.firstOrNull { it.type == "ilst" } ?: return null
    val item = boxes(items.payload, items.end).firstOrNull { it.code == itemIndex } ?: return null
    val data = boxes(item.payload, item.end).firstOrNull { it.type == "data" } ?: return null
    val length = data.end - data.payload - 8
    if (length !in 36..64) return null
    seek(data.payload)
    if (readInt() != 1) return null // UTF-8 metadata.
    skipBytes(4) // Locale.
    return normalizedIdentifier(readText(length.toInt()))
}

private data class MovieBox(val code: Int, val payload: Long, val end: Long) {
    val type: String get() = ByteBuffer.allocate(4).putInt(code).array().toString(Charsets.US_ASCII)
}

private fun RandomAccessFile.boxes(start: Long, end: Long): Sequence<MovieBox> = sequence {
    var position = start
    while (end - position >= 8) {
        seek(position)
        val initialSize = readInt().toLong() and 0xffffffffL
        val type = readInt()
        val size = when (initialSize) {
            0L -> end - position
            1L -> if (end - position >= 16) readLong() else break
            else -> initialSize
        }
        val headerSize = filePointer - position
        if (size < headerSize || size > end - position) break
        yield(MovieBox(type, position + headerSize, position + size))
        position += size
    }
}

private fun RandomAccessFile.readText(length: Int): String =
    ByteArray(length).also(::readFully).toString(Charsets.UTF_8)

private fun normalizedIdentifier(text: String): String? = text.trimEnd('\u0000').trim()
    .takeIf(identifierPattern::matches)?.lowercase(Locale.ROOT)

private val identifierPattern = Regex("[a-fA-F0-9]{8}(?:-[a-fA-F0-9]{4}){3}-[a-fA-F0-9]{12}")
private const val contentKey = "com.apple.quicktime.content.identifier"
