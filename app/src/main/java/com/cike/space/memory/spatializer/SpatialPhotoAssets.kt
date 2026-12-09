package com.cike.space.memory.spatializer

import com.cike.space.memory.repository.MemoryRecord
import java.io.File

/** Derived files are optional and local. Original photo bytes are never replaced. */
internal fun stereoOutputFile(record: MemoryRecord): File =
    File(File(record.photo.parentFile, "derived").apply { mkdirs() }, "stereo-sbs.png")

internal fun stereoAsset(record: MemoryRecord): File? =
    stereoOutputFile(record).takeIf { it.isFile && it.length() > 0 }
