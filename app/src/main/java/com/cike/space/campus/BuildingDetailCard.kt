package com.cike.space.campus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Alignment
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text

@Composable
internal fun BuildingPanel(building: CampusBuilding, items: List<PreviewItem>, sampleLabel: String, preview: Boolean, onClose: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = Modifier.fillMaxSize().clip(shape).background(CampusDesign.Panel).padding(18.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(building.name, modifier = Modifier.weight(1f), color = CampusDesign.Text, fontSize = 22.sp, maxLines = 2)
            Button(onClick = onClose, size = ButtonDefaults.Small) { Text("关闭") }
        }
        if (preview) {
            Text("$sampleLabel · 当前查看时刻", color = CampusDesign.Muted, fontSize = 14.sp)
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (items.isEmpty()) Text("当前时刻无样本课程或活动", color = CampusDesign.Muted, fontSize = 16.sp)
                items.forEach { item ->
                    Text((if (item.activity) "活动" else "课程") + " · " + item.title.removePrefix("示例 · "), color = CampusDesign.Text, fontSize = 18.sp)
                    Text("${formatTime(item.start)}–${formatTime(item.end)} ${item.room}", color = CampusDesign.Muted, fontSize = 14.sp)
                }
            }
        }
    }
}
