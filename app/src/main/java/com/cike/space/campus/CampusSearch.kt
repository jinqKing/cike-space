package com.cike.space.campus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.*

internal fun matchingBuildingNames(names: List<String>, query: String): List<String> {
    val q = query.trim()
    return names.distinct().filter { it.contains(q, ignoreCase = true) }
        .sortedWith(compareBy<String> { !it.startsWith(q, ignoreCase = true) }.thenBy { it })
}

@Composable
internal fun CampusSearchPanel(names: List<String>, onSelect: (String) -> Unit, onClose: () -> Unit) {
    var query by remember { mutableStateOf("") }
    val results = remember(names, query) { matchingBuildingNames(names, query) }
    Column(Modifier.fillMaxSize().clip(RoundedCornerShape(26.dp))
        .background(CampusDesign.Panel).padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("搜索建筑", Modifier.weight(1f), fontSize = 24.sp, color = CampusDesign.Text)
            Button(onClick = onClose, size = ButtonDefaults.Small) { Text("关闭") }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) {
                SearchField(value = query, onValueChange = { query = it }, onSearch = { query = it },
                    placeholder = { Text("输入建筑名称") })
            }
            Button(onClick = { query = "" }, enabled = query.isNotEmpty(), size = ButtonDefaults.Small) { Text("清空") }
        }
        Text(if (names.isEmpty()) "建筑索引尚未加载" else "${results.size} 个建筑", color = CampusDesign.Muted, fontSize = 13.sp)
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (results.isEmpty() && names.isNotEmpty()) Text("未找到匹配建筑", color = CampusDesign.Muted)
            results.forEach { name ->
                Button(onClick = { onSelect(name) }, modifier = Modifier.fillMaxWidth(), size = ButtonDefaults.Regular) {
                    Text(name, maxLines = 1)
                }
            }
        }
    }
}
