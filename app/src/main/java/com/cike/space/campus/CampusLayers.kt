package com.cike.space.campus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Switch
import com.pico.spatial.ui.design.Text

/** Independent, pure map-layer projection; the source schedule remains unchanged. */
internal fun filterBuildingCountsByLayers(
    counts: List<BuildingCounts>,
    showCourses: Boolean,
    showActivities: Boolean,
): List<BuildingCounts> = counts.mapNotNull { count ->
    val visible = count.copy(
        courses = if (showCourses) count.courses else 0,
        activities = if (showActivities) count.activities else 0,
    )
    visible.takeIf { it.courses > 0 || it.activities > 0 }
}

@Composable
internal fun CampusLayersPanel(
    showCourses: Boolean,
    onShowCoursesChange: (Boolean) -> Unit,
    showActivities: Boolean,
    onShowActivitiesChange: (Boolean) -> Unit,
    onClose: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize()
            .clip(RoundedCornerShape(26.dp))
            .background(CampusDesign.Panel)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("地图图层", color = CampusDesign.Text, fontSize = 25.sp)
                Text("控制沙盘上显示的信息", color = CampusDesign.Muted, fontSize = 14.sp)
            }
            Button(onClick = onClose, size = ButtonDefaults.Small) { Text("关闭") }
        }
        LayerSectionTitle("信息图层")
        LayerToggleRow(
            title = "课程",
            description = "显示当前时间的课程气泡",
            checked = showCourses,
            onCheckedChange = onShowCoursesChange,
        )
        LayerToggleRow(
            title = "活动",
            description = "显示当前时间的活动气泡",
            checked = showActivities,
            onCheckedChange = onShowActivitiesChange,
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(CampusDesign.Axis))
        LayerSectionTitle("地图底图")
        LayerStatusRow("二维校园地图", "当前使用")
        LayerStatusRow("三维建筑模型", "当前安装包未接入")
        LayerStatusRow("照片记忆", "通过回忆入口查看")
        Spacer(Modifier.weight(1f))
        Text(
            "关闭课程或活动只隐藏对应气泡，不会删除数据，也不影响时间轴和建筑详情。",
            color = CampusDesign.Muted,
            fontSize = 12.sp,
        )
    }
}

@Composable
private fun LayerSectionTitle(title: String) {
    Text(title, color = CampusDesign.Brand, fontSize = 15.sp)
}

@Composable
private fun LayerToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = CampusDesign.Text, fontSize = 17.sp)
            Text(description, color = CampusDesign.Muted, fontSize = 12.sp)
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun LayerStatusRow(title: String, status: String) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 36.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, color = CampusDesign.Text, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(status, color = CampusDesign.Muted, fontSize = 12.sp)
    }
}
