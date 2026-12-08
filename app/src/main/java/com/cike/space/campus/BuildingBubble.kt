package com.cike.space.campus

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text

// A custom pill keeps the confirmed map-specific colors and compact count notation.
@Composable
internal fun BuildingBubble(count: BuildingCounts, selected: Boolean, visualScale: Float = 1f, onSelect: () -> Unit) {
    val color = if (count.courses > 0) { if (selected) Color(0xFF5F111D) else Color(0xFF8F1D2C) } else { if (selected) Color(0xFF6F4820) else Color(0xFF8A5A2B) }
    val name = if (selected) count.building else CampusBubbleNames.compact(count.building)
    val label = listOf(name, count.courses.takeIf { it > 0 }, count.activities.takeIf { it > 0 }).filterNotNull().joinToString(" · ")
    Box(Modifier.fillMaxSize()
        .clickable(role = Role.Button, onClick = onSelect)
        .semantics { contentDescription = "${count.building}，课程 ${count.courses}，活动 ${count.activities}" },
        contentAlignment = Alignment.Center) {
        Box(Modifier.padding(horizontal = (3 * visualScale).dp).background(color, RoundedCornerShape(50)).border((2 * visualScale).dp, Color.White, RoundedCornerShape(50)).padding(horizontal = (10 * visualScale).dp, vertical = (8 * visualScale).dp), contentAlignment = Alignment.Center) {
            Text(label, color = Color.White, fontSize = (20 * visualScale).sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
