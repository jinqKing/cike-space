package com.cike.space.memory.scene

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cike.space.campus.readCampusMap
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Text

internal data class MemoryWaypoint(val label: String, val point: CampusLocalPoint)

internal fun readMemoryWaypoints(context: Context): List<MemoryWaypoint> {
    val preferred = listOf("博雅塔", "百周年纪念讲堂", "邱德拔体育馆", "北大西门", "燕南食堂", "古籍图书馆")
    val buildings = readCampusMap(context).buildings
    return preferred.mapNotNull { name ->
        buildings.firstOrNull { it.name == name }?.let { building ->
            MemoryWaypoint(name, CampusLocalPoint(building.anchor.x, building.anchor.z))
        }
    }
}

@Composable
internal fun MemoryRoamPanel(
    waypoints: List<MemoryWaypoint>,
    onSelect: (CampusLocalPoint) -> Unit,
    onClose: () -> Unit,
) {
    Column(
        Modifier.background(Color(0xF5F6F8FA), RoundedCornerShape(20.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Text("校园漫游", color = Color(0xFF26323E), fontSize = 20.sp)
        Text("选择一个已知地点，虚拟视点将移动到对应位置", color = Color(0xFF65747F), fontSize = 12.sp)
        waypoints.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { waypoint ->
                    Button(
                        onClick = { onSelect(waypoint.point) },
                        modifier = Modifier.weight(1f),
                        size = ButtonDefaults.Regular,
                    ) { Text(waypoint.label, fontSize = 14.sp) }
                }
                if (pair.size == 1) androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
            }
        }
        Row(horizontalArrangement = Arrangement.End) {
            Button(onClick = onClose, size = ButtonDefaults.Small) { Text("关闭") }
        }
    }
}
