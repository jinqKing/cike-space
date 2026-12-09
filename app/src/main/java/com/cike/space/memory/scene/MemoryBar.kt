package com.cike.space.memory.scene

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.cike.space.R
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Text

@Composable
internal fun MemoryBar(
    session: MemorySession,
    campusAvailable: Boolean,
    environmentAvailable: Boolean,
    onMap: () -> Unit,
    onGallery: () -> Unit,
    onPhoto: () -> Unit,
    onCancel: () -> Unit,
    onRoam: () -> Unit,
    onLocate: () -> Unit,
    onEnvironment: () -> Unit,
    onAccount: (() -> Unit)? = null,
) {
    Column(
        Modifier.background(Color(0xF5F6F8FA), RoundedCornerShape(24.dp)).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (session.transitioning) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("空间过渡中…", color = Color(0xFF26323E))
                Button(onClick = onCancel, size = ButtonDefaults.Regular) { Text("取消") }
            }
        } else if (session.immersive) {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.cike_brand_mark), contentDescription = "此课", modifier = Modifier.size(42.dp))
                Button(onClick = onMap, size = ButtonDefaults.Regular, modifier = Modifier.size(100.dp, 62.dp)) { Text("沙盘", fontSize = 17.sp) }
                Button(onClick = onGallery, size = ButtonDefaults.Regular, modifier = Modifier.size(100.dp, 62.dp)) { Text("图库", fontSize = 17.sp) }
                Button(onClick = onPhoto, size = ButtonDefaults.Regular, modifier = Modifier.size(100.dp, 62.dp)) { Text("照片", fontSize = 17.sp) }
                Button(onClick = onRoam, enabled = campusAvailable, size = ButtonDefaults.Regular, modifier = Modifier.size(100.dp, 62.dp)) { Text("漫游", fontSize = 17.sp) }
                Button(onClick = onLocate, enabled = campusAvailable, size = ButtonDefaults.Regular, modifier = Modifier.size(100.dp, 62.dp)) { Text("定位", fontSize = 17.sp) }
                Button(onClick = onEnvironment, enabled = environmentAvailable, size = ButtonDefaults.Regular, modifier = Modifier.size(100.dp, 62.dp)) { Text("环境", fontSize = 17.sp) }
                if (onAccount != null) Button(onClick = onAccount, size = ButtonDefaults.Regular, modifier = Modifier.size(100.dp, 62.dp)) { Text("账户", fontSize = 17.sp) }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("回忆图库", color = Color(0xFF26323E))
                Button(onClick = onGallery, size = ButtonDefaults.Small) { Text(if (session.galleryVisible) "收起图库" else "打开图库") }
                Button(onClick = onMap, size = ButtonDefaults.Small) { Text("返回沙盘") }
            }
        }
    }
}
