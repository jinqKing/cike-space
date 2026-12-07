package com.cike.space.memory.spatializer

import com.cike.space.memory.repository.MemoryRecord
import java.io.File

/** Derived files are optional and local. Original photo bytes are never replaced. */
internal fun stereoAsset(record: MemoryRecord): File? =
    File(record.photo.parentFile, "derived/stereo-sbs.png").takeIf { it.isFile && it.length() > 0 }
