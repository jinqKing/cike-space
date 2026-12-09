package com.cike.space.memory.scene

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
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Text

@Composable
internal fun MemoryPhotoOptions(
    session: MemorySession,
    stereoAvailable: Boolean,
    canGenerate: Boolean,
    generationInProgress: Boolean,
    generationMessage: String,
    onVisibility: () -> Unit,
    onStereo: (Boolean) -> Unit,
    onGenerate: () -> Unit,
    onClose: () -> Unit,
) {
    Column(
        Modifier.background(Color(0xF7F8FAFC), RoundedCornerShape(18.dp)).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = onVisibility, size = ButtonDefaults.Small) {
                Text(if (session.photoVisible) "隐藏" else "显示")
            }
            Button(onClick = { onStereo(false) }, enabled = session.stereoEnabled, size = ButtonDefaults.Small) {
                Text("原片")
            }
            Button(onClick = { onStereo(true) }, enabled = stereoAvailable && !session.stereoEnabled, size = ButtonDefaults.Small) {
                Text("立体")
            }
            Button(onClick = onGenerate, enabled = canGenerate && !generationInProgress, size = ButtonDefaults.Small) {
                Text(when {
                    generationInProgress -> "处理中…"
                    stereoAvailable -> "重新生成"
                    else -> "生成立体"
                })
            }
            Button(onClick = onClose, size = ButtonDefaults.Small) { Text("关闭") }
        }
        Text(
            generationMessage.ifBlank {
                if (stereoAvailable) "立体图已在本机缓存，原片保持不变" else "首次使用会准备景深模型；照片不会上传"
            },
            color = Color(0xFF65747F),
            fontSize = 12.sp,
            maxLines = 1,
        )
    }
}
