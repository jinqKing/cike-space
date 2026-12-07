package com.cike.space.campus

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text
import kotlin.math.ceil

@Composable
internal fun TimeAxis(minute: Int, onScrub: (Float) -> Unit, modifier: Modifier = Modifier, onFinished: () -> Unit = {}) {
    val currentMinute = rememberUpdatedState(minute)
    val scrub = rememberUpdatedState(onScrub)
    val finished = rememberUpdatedState(onFinished)
    BoxWithConstraints(modifier.background(CampusDesign.Axis, RoundedCornerShape(14.dp))
        .semantics {
            contentDescription = "选择查看时间，左右拖动刻度"
            progressBarRangeInfo = ProgressBarRangeInfo(minute.toFloat(), 0f..LAST_MINUTE.toFloat())
            setProgress { scrub.value(it / LAST_MINUTE); true }
        }
        .pointerInput(Unit) {
            var preciseMinute = 0f
            detectHorizontalDragGestures(
                onDragStart = { preciseMinute = currentMinute.value.toFloat() },
                onDragEnd = { finished.value() },
                onHorizontalDrag = { change, amount ->
                    change.consume()
                    preciseMinute = shiftedMinute(preciseMinute, amount, size.width.toFloat())
                    scrub.value(preciseMinute / LAST_MINUTE)
                }
            )
        }) {
        val window = AXIS_WINDOW_MINUTES
        val start = minute - 60
        Canvas(Modifier.fillMaxSize()) {
            val y = size.height * .64f
            drawLine(CampusDesign.Tick, Offset(0f,y), Offset(size.width,y), 1.dp.toPx())
            val first = ceil(start / 5f).toInt() * 5
            for (m in first..(minute+60) step 5) {
                if (m !in 0..LAST_MINUTE) continue
                val x = (m-start)/window*size.width
                val h = if (m%30==0) 13.dp.toPx() else 6.dp.toPx()
                drawLine(CampusDesign.Tick, Offset(x,y-h), Offset(x,y), 1.dp.toPx())
            }
            drawLine(CampusDesign.Brand, Offset(size.width/2,24.dp.toPx()), Offset(size.width/2,size.height-4.dp.toPx()), 2.dp.toPx())
        }
        val first = ceil(start / 30f).toInt() * 30
        for (m in first..(minute+60) step 30) {
            if (m !in 0..LAST_MINUTE) continue
            val fraction = (m-start)/window
            if (fraction < .05f || fraction > .95f) continue
            Text(formatTime(m), modifier = Modifier.offset(x=maxWidth*fraction-18.dp,y=49.dp), color=CampusDesign.Muted,fontSize=12.sp)
        }
        Box(Modifier.align(Alignment.TopCenter).padding(top=5.dp).background(CampusDesign.Panel,RoundedCornerShape(5.dp)).padding(horizontal=7.dp,vertical=2.dp)) {
            Text(formatTime(minute),color=CampusDesign.Brand,fontSize=14.sp)
        }
        // The input and displayed ruler now share the same 120-minute relative window.
    }
}
