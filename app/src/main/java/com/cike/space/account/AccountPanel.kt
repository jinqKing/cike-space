package com.cike.space.account

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cike.space.core.preferences.SpacePreferences
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.ListItem
import com.pico.spatial.ui.design.ListItemDefaults
import com.pico.spatial.ui.design.Switch
import com.pico.spatial.ui.design.Text

private enum class Page(val title: String) {
    MAIN("账户与设置"), LOGIN("登录此课"), CAMPUS("校园"), DATA("校园数据"), DISPLAY("空间显示"), ABOUT("关于")
}
private val brand = Color(0xFF8B2533)
private val ink = Color(0xFF26323E)
private val muted = Color(0xFF687681)
private val paper = Color(0xFFF8FAFD)
private val rowBackground = Color(0xFFEFF2F5)

/** Host supplies the account action when real authentication is available. */
@Composable
fun AccountPanel(
    preferences: SpacePreferences,
    campusName: String,
    version: String,
    onClose: () -> Unit,
    onLogin: (() -> Unit)? = null,
    brandMark: @Composable () -> Unit,
) {
    val context = LocalContext.current
    var page by remember { mutableStateOf(Page.MAIN) }
    Column(
        Modifier.fillMaxSize().clip(RoundedCornerShape(28.dp)).background(paper).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (page != Page.MAIN) {
                Button(onClick = { page = Page.MAIN }, size = ButtonDefaults.Small) { Text("返回") }
            }
            Text(page.title, modifier = Modifier.weight(1f), fontSize = 26.sp, color = ink)
            brandMark()
            Button(onClick = onClose, size = ButtonDefaults.Small) { Text("关闭") }
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            when (page) {
                Page.MAIN -> {
                    AccountRow("登录此课", "未登录 · 使用本地校园", "›") { page = Page.LOGIN }
                    Section("校园")
                    AccountRow("默认校园", campusName, "›") { page = Page.CAMPUS }
                    AccountRow("校园数据", "离线模式", "›") { page = Page.DATA }
                    Section("显示")
                    AccountRow("空间显示", "时间轴、天气", "›") { page = Page.DISPLAY }
                    Section("此课")
                    AccountRow("关于", version, "›") { page = Page.ABOUT }
                }
                Page.LOGIN -> {
                    Section("此课账户")
                    Text("使用已有此课账户，访问获授权的校园服务。", color = ink, fontSize = 17.sp)
                    Text("当前可直接使用离线校园，无需登录。", color = muted, fontSize = 15.sp)
                    Button(onClick = { onLogin?.invoke() }, enabled = onLogin != null) { Text("登录") }
                    if (onLogin == null) Text("联网登录暂不可用", color = muted, fontSize = 14.sp)
                    Button(onClick = { page = Page.MAIN }) { Text("继续离线使用") }
                }
                Page.CAMPUS -> {
                    Section("当前校园")
                    AccountRow(campusName, "已选择", "✓")
                    Text("当前设备已准备的校园资源。", color = muted, fontSize = 14.sp)
                }
                Page.DATA -> {
                    AccountRow("离线模式", "使用本地校园资源", "✓")
                    AccountRow("自动模式", "暂不可用")
                    AccountRow("联网模式", "暂不可用")
                    Section("数据")
                    AccountRow("数据来源", "设备本地")
                    AccountRow("最近更新", "—")
                }
                Page.DISPLAY -> {
                    PreferenceRow("时间轴", "在沙盘下方显示", preferences.showTimeline, preferences::setTimeline)
                    PreferenceRow("天气", "在底部 Bar 显示", preferences.showWeather, preferences::setWeather)
                    Section("空间面板")
                    AccountRow("面板朝向", "面向用户")
                }
                Page.ABOUT -> {
                    brandMark()
                    Text("此课 Space", color = brand, fontSize = 24.sp)
                    Text("让校园成为可以探索的空间", color = muted, fontSize = 16.sp)
                    AccountRow("应用版本", version)
                    AccountRow("地图数据", "© OpenStreetMap contributors · ODbL 1.0")
                    Text("https://www.openstreetmap.org/copyright", color = muted, fontSize = 14.sp,
                        modifier = Modifier.clickable {
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.openstreetmap.org/copyright")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                        })
                    AccountRow("项目许可", "Apache 2.0 · 原创地图视觉 CC BY-NC-SA 4.0")
                    Text("独立开发项目，与北京大学及 PICO 官方无隶属关系。照片和本地偏好保存在设备内。", color = muted, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun Section(title: String) {
    Text(title, fontSize = 14.sp, color = muted, modifier = Modifier.padding(top = 4.dp, start = 4.dp))
}

@Composable
private fun AccountRow(title: String, subtitle: String, trailing: String? = null, onClick: (() -> Unit)? = null) {
    ListItem(
        modifier = Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        headlineContent = { Text(title) },
        supportingContent = { Text(subtitle) },
        trailingContent = { if (trailing != null) Text(trailing, color = muted) },
        colors = ListItemDefaults.listItemColors(backgroundColor = rowBackground, headlineColor = ink, supportingColor = muted),
    )
}

@Composable
private fun PreferenceRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    ListItem(
        modifier = Modifier.fillMaxWidth(),
        headlineContent = { Text(title) },
        supportingContent = { Text(subtitle) },
        trailingContent = { Switch(checked = checked, onCheckedChange = onChange) },
        colors = ListItemDefaults.listItemColors(backgroundColor = rowBackground, headlineColor = ink, supportingColor = muted),
    )
}
