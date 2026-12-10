package com.cike.space.account

import android.content.ContentValues
import android.content.Intent
import android.os.Environment
import android.provider.MediaStore
import android.net.Uri
import android.widget.Toast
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
import com.cike.space.core.preferences.SpaceTuningStore
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.ListItem
import com.pico.spatial.ui.design.ListItemDefaults
import com.pico.spatial.ui.design.Switch
import com.pico.spatial.ui.design.Text
import java.util.Locale

private enum class Page(val title: String) {
    MAIN("账户与设置"), LOGIN("登录此课"), CAMPUS("校园"), DATA("校园数据"), DISPLAY("空间显示"), DEBUG("开发调试"), ABOUT("关于")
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
    debugToolsAvailable: Boolean = false,
    tuning: SpaceTuningStore? = null,
    dataStatus: String = "自动 · 联网优先，离线回退",
    dataUpdatedAt: String = "—",
    brandMark: @Composable () -> Unit,
) {
    val context = LocalContext.current
    var page by remember { mutableStateOf(Page.MAIN) }
    val exportTuningProfile = {
        runCatching {
            val displayName = "cike-space-tuning-${System.currentTimeMillis()}.json"
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/json")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: error("无法创建下载文件")
            try {
                context.contentResolver.openOutputStream(uri, "w")?.bufferedWriter(Charsets.UTF_8)?.use { writer ->
                    writer.write(requireNotNull(tuning).exportJson())
                } ?: error("无法写入配置文件")
                val ready = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
                context.contentResolver.update(uri, ready, null, null)
                displayName
            } catch (failure: Exception) {
                context.contentResolver.delete(uri, null, null)
                throw failure
            }
        }.onSuccess { name ->
            Toast.makeText(context, "调试配置已导出到下载：$name", Toast.LENGTH_LONG).show()
        }.onFailure { failure ->
            Toast.makeText(context, "导出失败：${failure.message}", Toast.LENGTH_LONG).show()
        }
    }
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
                    AccountRow("当前校区", campusName, "›") { page = Page.CAMPUS }
                    AccountRow("校园数据", "在线优先 · 离线回退", "›") { page = Page.DATA }
                    Section("显示")
                    AccountRow("空间显示", "时间轴、天气", "›") { page = Page.DISPLAY }
                    if (debugToolsAvailable && tuning != null) {
                        Section("开发者")
                        AccountRow("调试参数", "调整沙盘与面板尺寸 · 导出正式版配置", "›") { page = Page.DEBUG }
                    }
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
                    Text("点击沙盘底部的校区名称，可以切换学校和校区。", color = muted, fontSize = 14.sp)
                }
                Page.DATA -> {
                    AccountRow("当前数据来源", dataStatus, "✓")
                    AccountRow("活动数据更新", dataUpdatedAt.take(19))
                    Section("数据策略")
                    Text("地图和活动在联网时自动更新；成功数据会保存到设备。燕园首次安装自带离线地图与活动快照。其他校区首次加载需要网络，成功后可离线使用。", color = muted, fontSize = 14.sp)
                }
                Page.DISPLAY -> {
                    PreferenceRow("时间轴", "在沙盘下方显示", preferences.showTimeline, preferences::setTimeline)
                    PreferenceRow("天气", "在底部 Bar 显示", preferences.showWeather, preferences::setWeather)
                    Section("空间面板")
                    AccountRow("面板朝向", "面向用户")
                }
                Page.DEBUG -> {
                    val store = requireNotNull(tuning)
                    val values = store.values
                    Section("实时尺寸调整")
                    TuningAdjustRow("沙盘模型比例", values.modelScale, 0.65f, 1.45f, 0.05f, "×", store::setModelScale)
                    TuningAdjustRow("面板整体比例", values.panelScale, 0.75f, 1.35f, 0.05f, "×", store::setPanelScale)
                    TuningAdjustRow("活动气泡比例", values.bubbleScale, 0.65f, 1.5f, 0.05f, "×", store::setBubbleScale)
                    Text("调整会立即作用于沙盘。参数保存在本机，重新打开应用仍然有效。", color = muted, fontSize = 14.sp)
                    Section("带到正式版本")
                    Button(onClick = { exportTuningProfile(); Unit }) { Text("导出调试配置 JSON") }
                    Text("配置会保存到设备的 Download 文件夹。将 JSON 文件放到构建电脑后，使用 -PspaceTuningFile=文件路径 重新构建正式版；正式版会把这组参数作为初始默认值。", color = muted, fontSize = 14.sp)
                    Button(onClick = store::reset, size = ButtonDefaults.Small) { Text("恢复当前构建默认值") }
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
private fun TuningAdjustRow(
    title: String, value: Float, minimum: Float, maximum: Float, step: Float, suffix: String,
    onChange: (Float) -> Unit,
) {
    Row(Modifier.fillMaxWidth().background(rowBackground, RoundedCornerShape(16.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, color = ink, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Button(onClick = { onChange((value - step).coerceAtLeast(minimum)) }, size = ButtonDefaults.Small) { Text("−") }
        Text(String.format(Locale.ROOT, "%.2f%s", value, suffix), color = brand, fontSize = 15.sp)
        Button(onClick = { onChange((value + step).coerceAtMost(maximum)) }, size = ButtonDefaults.Small) { Text("+") }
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
