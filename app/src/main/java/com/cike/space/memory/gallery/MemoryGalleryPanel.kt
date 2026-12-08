package com.cike.space.memory.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cike.space.memory.repository.MemoryRecord
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Text
import java.util.UUID

@Composable
fun MemoryGalleryPanel(
    records: List<MemoryRecord>,
    loading: Boolean,
    importing: Boolean,
    message: String?,
    onImport: () -> Unit,
    onSelect: (UUID) -> Unit,
    onClose: () -> Unit,
    selected: UUID? = null,
    filter: GalleryFilter = GalleryFilter.ALL,
    onFilter: (GalleryFilter) -> Unit = {},
    samples: List<MemoryRecord> = emptyList(),
    onShowAll: (() -> Unit)? = null,
) {
    val items = filterMemories(records, filter)
    var limit by remember(filter) { mutableStateOf(12) }
    Column(
        Modifier.width(480.dp).height(438.dp).background(Color(0xFFF5F7F9), RoundedCornerShape(22.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("图库", Modifier.weight(1f), color = Color(0xFF26323E), fontSize = 22.sp)
            Button(onClick = onImport, enabled = !importing, size = ButtonDefaults.Regular) { Text(if (importing) "导入中" else "＋ 导入") }
            Button(onClick = onClose, size = ButtonDefaults.Regular) { Text("关闭") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(GalleryFilter.ALL, GalleryFilter.TIME, GalleryFilter.PLACE).forEach { option ->
                Button(onClick = { onFilter(option) }, size = ButtonDefaults.Regular) { Text(if (filter == option) "· ${option.title}" else option.title) }
            }
        }
        if (onShowAll != null) Button(onClick = onShowAll, size = ButtonDefaults.Small) { Text("全部照片") }
        Text(if (loading) "读取图库…" else "${items.size} 张照片", color = Color(0xFF53616C), fontSize = 13.sp)
        message?.let { Text(it, color = Color(0xFF53616C), fontSize = 12.sp, maxLines = 2) }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!loading && items.isEmpty()) Text("暂无照片，请导入校园照片。", color = Color(0xFF53616C))
            items.take(limit).chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { record ->
                        Column(Modifier.width(210.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Button(onClick = { onSelect(record.id) }, enabled = !importing) {
                                LocalPhotoImage(record, 384, Modifier.size(176.dp, 100.dp), ContentScale.Fit)
                            }
                            Text((if (record.id == selected) "· " else "") + record.originalFilename, color = Color(0xFF26323E), maxLines = 1, fontSize = 13.sp)
                            Text(record.metadata.capturedAt?.local?.toLocalDate()?.toString() ?: "时间未知", color = Color(0xFF647480), fontSize = 12.sp)
                            Text(if (record.metadata.coordinates == null) "未定位" else "有 GPS · 可在匹配底图显示", color = Color(0xFF647480), fontSize = 12.sp)
                        }
                    }
                }
            }
            if (items.size > limit) Button(onClick = { limit += 12 }) { Text("加载更多") }
            if (samples.isNotEmpty()) {
                Text("示例照片 · 真实校园实拍", color = Color(0xFF8B2533), fontSize = 14.sp)
                samples.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { record ->
                            Column(Modifier.width(210.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Button(onClick = { onSelect(record.id) }) {
                                    LocalPhotoImage(record, 384, Modifier.size(176.dp, 100.dp), ContentScale.Fit)
                                }
                                Text(record.originalFilename, color = Color(0xFF26323E), fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
