package com.cike.space.campus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Text
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateFormat = DateTimeFormatter.ofPattern("M月d日 E", Locale.SIMPLIFIED_CHINESE)

@Composable
internal fun TimelinePanel(timeline: CampusTimeline, schedule: CampusScheduleSample) {
    val selected = timeline.selected
    Row(
        Modifier.fillMaxSize().background(CampusDesign.Panel,RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment=Alignment.CenterVertically,
        horizontalArrangement=Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.width(154.dp), verticalArrangement=Arrangement.spacedBy(2.dp)) {
            Text(dateFormat.format(selected.date),color=CampusDesign.Brand,fontSize=18.sp)
            val rows = schedule.active(selected)
            Text(if (schedule.items.isEmpty()) schedule.label else "${schedule.label} · 课${rows.count { !it.activity }} / 活${rows.count { it.activity }}", color=CampusDesign.Muted,fontSize=12.sp)
            if (schedule.dates.isNotEmpty()) {
                val prev = schedule.adjacent(selected.date, -1)
                val next = schedule.adjacent(selected.date, 1)
                Row(horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                    Button(onClick={ prev?.let(timeline::changeDate) }, enabled=prev!=null, size=ButtonDefaults.Small) { Text("前日") }
                    Button(onClick={ next?.let(timeline::changeDate) }, enabled=next!=null, size=ButtonDefaults.Small) { Text("后日") }
                }
            } else Text(if(timeline.live) "当前时刻" else "查看时刻",color=CampusDesign.Text,fontSize=14.sp)
        }
        TimeAxis(selected.minute,timeline::scrub,Modifier.weight(1f).height(76.dp), onFinished=timeline::finishScrub)
        Column(verticalArrangement=Arrangement.spacedBy(5.dp)) {
            Button(onClick=timeline::returnToNow,size=ButtonDefaults.Small) { Text("此时") }
            Button(onClick={},enabled=false,size=ButtonDefaults.Small) { Text("此课") }
        }
    }
}
