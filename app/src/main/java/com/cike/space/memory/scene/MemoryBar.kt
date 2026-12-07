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
internal fun MemoryBar(session: MemorySession, onReturn: () -> Unit, onGallery: () -> Unit, onPhoto: () -> Unit, onCancel: () -> Unit, onAccount: (() -> Unit)? = null) {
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
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.cike_brand_mark), contentDescription = "此课", modifier = Modifier.size(48.dp))
                Button(onClick = onReturn, size = ButtonDefaults.Regular, modifier = Modifier.size(108.dp, 64.dp)) { Text("地图", fontSize = 18.sp) }
                Button(onClick = onGallery, size = ButtonDefaults.Regular, modifier = Modifier.size(108.dp, 64.dp)) { Text("图库", fontSize = 18.sp) }
                Button(onClick = onPhoto, size = ButtonDefaults.Regular, modifier = Modifier.size(108.dp, 64.dp)) { Text("照片", fontSize = 18.sp) }
                if (onAccount != null) Button(onClick = onAccount, size = ButtonDefaults.Regular, modifier = Modifier.size(108.dp, 64.dp)) { Text("账户", fontSize = 18.sp) }
            }
        } else {
            Button(onClick = onGallery, size = ButtonDefaults.Small) { Text("回忆") }
        }
    }
}
