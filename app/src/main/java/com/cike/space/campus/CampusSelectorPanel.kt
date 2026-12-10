package com.cike.space.campus

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.ListItem
import com.pico.spatial.ui.design.ListItemDefaults
import com.pico.spatial.ui.design.Text

@Composable
internal fun CampusSelectorPanel(
    catalog: CampusCatalog,
    selectedCampusId: String,
    loadingCampusId: String?,
    errorMessage: String?,
    onSelect: (CampusOption) -> Unit,
    onClose: () -> Unit,
) {
    val selected = catalog.campus(selectedCampusId)
    var expandedSchoolId by remember(selectedCampusId) { mutableStateOf(selected?.schoolId) }
    Column(
        Modifier.fillMaxSize().background(CampusDesign.Panel, RoundedCornerShape(26.dp)).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("选择学校与校区", color = CampusDesign.Text, fontSize = 22.sp)
                Text("当前：${selected?.displayName ?: "燕园"}", color = CampusDesign.Muted, fontSize = 13.sp)
            }
            Button(onClick = onClose, size = ButtonDefaults.Small) { Text("关闭") }
        }
        if (loadingCampusId != null) Text("正在加载地图与活动…", color = CampusDesign.Action, fontSize = 14.sp)
        if (!errorMessage.isNullOrBlank()) Text(errorMessage, color = CampusDesign.Brand, fontSize = 13.sp)
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            catalog.schools.forEach { school ->
                val available = school.campuses.filter { it.mapAvailable }
                if (available.isNotEmpty()) {
                    val expanded = expandedSchoolId == school.id
                    ListItem(
                        modifier = Modifier.fillMaxWidth().clickable {
                            if (available.size == 1) onSelect(available.single())
                            else expandedSchoolId = if (expanded) null else school.id
                        },
                        headlineContent = { Text(school.name) },
                        supportingContent = { Text(if (available.size == 1) available.single().name else "${available.size} 个可用校区") },
                        trailingContent = { Text(if (available.size == 1) "›" else if (expanded) "⌃" else "⌄", color = CampusDesign.Muted) },
                        colors = ListItemDefaults.listItemColors(
                            backgroundColor = if (school.id == selected?.schoolId) CampusDesign.Axis else CampusDesign.Panel,
                            headlineColor = CampusDesign.Text,
                            supportingColor = CampusDesign.Muted,
                        ),
                    )
                    if (expanded) {
                        available.forEach { campus ->
                            ListItem(
                                modifier = Modifier.fillMaxWidth().padding(start = 16.dp).clickable { onSelect(campus) },
                                headlineContent = { Text(campus.name) },
                                supportingContent = { Text(if (campus.id == selectedCampusId) "当前校区" else "在线地图 · 可缓存离线使用") },
                                trailingContent = {
                                    Text(
                                        when {
                                            loadingCampusId == campus.id -> "加载中"
                                            campus.id == selectedCampusId -> "✓"
                                            else -> "选择"
                                        },
                                        color = if (campus.id == selectedCampusId) CampusDesign.Brand else CampusDesign.Muted,
                                    )
                                },
                                colors = ListItemDefaults.listItemColors(
                                    backgroundColor = if (campus.id == selectedCampusId) CampusDesign.Axis else CampusDesign.Panel,
                                    headlineColor = CampusDesign.Text,
                                    supportingColor = CampusDesign.Muted,
                                ),
                            )
                        }
                    }
                }
            }
        }
        Text("首次切换其他校区需要联网下载地图；成功后会保存在本机。", color = CampusDesign.Muted, fontSize = 12.sp)
    }
}
