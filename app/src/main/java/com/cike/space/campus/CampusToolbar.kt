package com.cike.space.campus

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cike.space.R
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Text

@Composable
internal fun BottomActionBar(
    campusLabel: String,
    onCampusSelector: () -> Unit,
    onReset: () -> Unit,
    onAccount: () -> Unit,
    onLayers: () -> Unit,
    onSearch: () -> Unit,
    showWeather: Boolean,
    memoryMode: Boolean,
    onMemory: () -> Unit,
    joined: Boolean = false,
    memoryAvailable: Boolean = true,
) {
    Row(
        modifier = Modifier.fillMaxSize().background(CampusDesign.Panel, if (joined) RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp) else RoundedCornerShape(32.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Image(painterResource(R.drawable.cike_brand_mark), contentDescription = "此课", modifier = Modifier.size(48.dp))
        Button(onClick = onCampusSelector, size = ButtonDefaults.Small) { Text(campusLabel, color = CampusDesign.Text, fontSize = 17.sp) }
        if (showWeather) Text("天气 —", color = CampusDesign.Muted, fontSize = 13.sp)
        Spacer(Modifier.weight(1f))
        Button(onClick = onSearch, size = ButtonDefaults.Regular, modifier = Modifier.size(108.dp, 64.dp)) { Text("搜索", fontSize = 18.sp) }
        Button(onClick = onLayers, size = ButtonDefaults.Regular, modifier = Modifier.size(108.dp, 64.dp)) { Text("图层", fontSize = 18.sp) }
        Button(onClick = onMemory, enabled = memoryAvailable, size = ButtonDefaults.Regular, modifier = Modifier.size(108.dp, 64.dp)) { Text(if (memoryMode) "地图" else "回忆", fontSize = 18.sp) }
        Button(onClick = onReset, size = ButtonDefaults.Regular, modifier = Modifier.size(108.dp, 64.dp)) { Text("复位", fontSize = 18.sp) }
        Button(onClick = onAccount, size = ButtonDefaults.Regular, modifier = Modifier.size(108.dp, 64.dp)) { Text("账户", fontSize = 18.sp) }
    }
}
