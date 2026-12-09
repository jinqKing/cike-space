package com.cike.space.memory.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cike.space.core.location.FlatCampusProjection
import com.cike.space.memory.repository.MemoryRecord
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Text

@Composable
internal fun MemoryPhotoDetail(
    record: MemoryRecord,
    sample: Boolean,
    projection: FlatCampusProjection?,
    onBack: () -> Unit,
    onClose: () -> Unit,
    onEnterMemory: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().background(Color(0xFFF5F7F9), RoundedCornerShape(22.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (sample) "示例照片" else "照片详情", Modifier.weight(1f), color = Color(0xFF26323E), fontSize = 22.sp)
            Button(onClick = onBack, size = ButtonDefaults.Small) { Text("图库") }
            Button(onClick = onEnterMemory, enabled = !sample, size = ButtonDefaults.Small) {
                Text(if (sample) "示例不可进入" else "进入回忆空间")
            }
            Button(onClick = onClose, size = ButtonDefaults.Small) { Text("关闭") }
        }
        LocalPhotoImage(record, 1600, Modifier.fillMaxWidth().weight(1f))
        Text(record.originalFilename, color = Color(0xFF26323E), maxLines = 1)
        val gps = record.metadata.coordinates
        Text(
            (record.metadata.capturedAt?.local?.toLocalDate()?.toString() ?: "时间未记录") + " · " +
                (if (gps == null) "未定位" else if (projection?.project(gps.latitude, gps.longitude) != null) "已在燕园地图标记" else "不在当前校园范围"),
            color = Color(0xFF647480),
            fontSize = 13.sp,
        )
    }
}
