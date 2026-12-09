package com.cike.space.memory.scene

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cike.space.memory.gallery.PhotoBitmap
import com.cike.space.memory.gallery.PhotoImageResult
import com.cike.space.memory.repository.MemoryRecord
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.stereoImage.StereoImage
import com.pico.spatial.ui.design.stereoImage.TextureLayout

@Composable
internal fun SpatialPhotoPanel(
    record: MemoryRecord,
    original: PhotoImageResult,
    stereo: PhotoImageResult,
    campusMode: MemoryCampusMode,
) {
    Column(
        Modifier.background(Color(0xF6F8FAFC), RoundedCornerShape(18.dp)).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(616.dp, 366.dp), contentAlignment = Alignment.Center) {
            if (stereo is PhotoImageResult.Ready) {
                val aspect = (stereo.bitmap.width / 2f) / stereo.bitmap.height
                val w = minOf(616f, 366f * aspect)
                StereoImage(
                    bitmap = stereo.bitmap.asImageBitmap(),
                    textureLayout = TextureLayout.SideBySide,
                    modifier = Modifier.size(w.dp, (w / aspect).dp),
                )
            } else {
                PhotoBitmap(original, record.originalFilename, Modifier.matchParentSize())
            }
        }
        Text(record.originalFilename, color = Color(0xFF26323E), maxLines = 1)
        val environmentLabel = when (campusMode) {
            MemoryCampusMode.MAP_2D -> "燕园 2D 地图"
            MemoryCampusMode.CAMPUS_3D -> "燕园 3D 环境"
            MemoryCampusMode.NEUTRAL -> "通用环境"
        }
        Text(
            (record.metadata.capturedAt?.local?.toLocalDate()?.toString() ?: "时间未知") +
                (if (stereo is PhotoImageResult.Ready) " · 立体照片" else " · 原片") +
                " · $environmentLabel",
            color = Color(0xFF65747F),
            fontSize = 13.sp,
        )
    }
}
