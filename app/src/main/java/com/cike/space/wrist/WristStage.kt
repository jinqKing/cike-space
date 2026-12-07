package com.cike.space.wrist

import com.cike.space.campus.CampusDesign
import com.cike.space.campus.CampusTimeline
import com.cike.space.campus.LAST_MINUTE
import com.cike.space.campus.TimeAxis
import com.cike.space.campus.formatTime
import android.content.pm.PackageManager
import android.os.SystemClock
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.pico.spatial.core.ecs.AnchorComponent
import com.pico.spatial.core.ecs.AnchorEntity
import com.pico.spatial.core.ecs.AttachmentPanelComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.anchor.AnchorTarget
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.tracking.hand.HandJoint
import com.pico.spatial.tracking.hand.HandTrackingData
import com.pico.spatial.tracking.hand.HandTrackingProvider
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.content.attachmentPanelComponent
import com.pico.spatial.ui.foundation.content.panelSize
import com.pico.spatial.ui.foundation.layout.requiredDepth
import com.pico.spatial.ui.foundation.layout.zOffset
import com.pico.spatial.ui.platform.LengthUnit
import com.pico.spatial.ui.platform.LocalPhysicalLengthConverter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val TAG = "CikeWristTimeline"
private const val PERMISSION = "com.picovr.permission.HAND_TRACKING"
internal const val TRACKING_TIMEOUT_MS = 350L
internal fun wristFresh(hasWrist: Boolean, ageMs: Long) = hasWrist && ageMs in 0..TRACKING_TIMEOUT_MS

@Composable
private fun WristTimeline(timeline: CampusTimeline, simulated: Boolean) {
    Column(Modifier.fillMaxSize().background(CampusDesign.Panel, RoundedCornerShape(16.dp)).padding(8.dp)) {
        Row(Modifier.fillMaxWidth().height(30.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(if (simulated) "模拟腕部 · 非实测" else "此课 · 左腕", fontSize = 14.sp, color = CampusDesign.Brand)
            Button(onClick = timeline::returnToNow, size = ButtonDefaults.Small) { Text("此时") }
        }
        TimeAxis(timeline.selected.minute, timeline::scrub, Modifier.fillMaxWidth().height(74.dp), timeline::finishScrub)
    }
}

private class WristScene {
    var root: Entity? = null
    var wrist: Entity? = null
    var preview: Entity? = null

    fun setWrist(joint: HandJoint?) {
        val origin = root ?: return
        val entity = wrist ?: return
        if (joint == null) {
            entity.enabled = false
            return
        }
        val transform = entity.components[TransformComponent::class.java] ?: return
        transform.setPosition(origin.convertPositionFrom(joint.position, null))
        transform.setQuaternion(origin.convertRotationFrom(joint.rotation, null))
        entity.enabled = true
    }

    fun showPreview(enabled: Boolean, alternate: Boolean) {
        val entity = preview ?: return
        entity.components[TransformComponent::class.java]?.apply {
            setPosition(if (alternate) Vector3(.12f, -.31f, -.85f) else Vector3(-.20f, -.27f, -.85f))
            setEulerAngles(if (alternate) EulerAngles(0f, 0f, 18f) else EulerAngles(0f, 0f, -12f))
        }
        entity.enabled = enabled
    }
}

@Composable
fun WristStage() {
    val context = LocalContext.current
    val lengths = LocalPhysicalLengthConverter.current
    val scene = remember { WristScene() }
    val timeline = remember { CampusTimeline() }
    var granted by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, PERMISSION) == PackageManager.PERMISSION_GRANTED) }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    var ready by remember { mutableStateOf(false) }
    var tracking by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("等待授权") }
    var preview by remember { mutableStateOf(true) }
    var alternate by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { if (!granted) request.launch(PERMISSION) }
    LaunchedEffect(timeline) {
        while (isActive) { timeline.refresh(); delay(15_000L) }
    }
    LaunchedEffect(granted, ready) {
        if (!granted || !ready) return@LaunchedEffect
        val provider = HandTrackingProvider()
        try {
            val result = provider.start()
            status = "追踪启动：$result"
            Log.i(TAG, "provider start=$result support=${provider.supportState}")
            coroutineScope {
                var latest: HandTrackingData? = null
                var received = 0L
                var frames = 0
                var lastLog = SystemClock.elapsedRealtime()
                launch {
                    provider.dataFlow.collect { data ->
                        latest = data
                        received = SystemClock.elapsedRealtime()
                        frames++
                    }
                }
                while (isActive) {
                    val wrist = latest?.left?.handJoints?.firstOrNull { it.index == HandJoint.Index.WRIST }
                    val now = SystemClock.elapsedRealtime()
                    val valid = wristFresh(wrist != null, now - received)
                    scene.setWrist(if (valid) wrist else null)
                    if (tracking != valid) {
                        tracking = valid
                        Log.i(TAG, "left wrist tracked=$valid pose=${if (valid) wrist?.position else null}")
                    }
                    status = if (valid) "左腕已追踪" else "等待左手 · ${provider.state}"
                    if (now-lastLog >= 5_000L) {
                        Log.i(TAG, "samples=$frames left=${latest?.left != null} right=${latest?.right != null} tracked=$valid")
                        frames=0; lastLog=now
                    }
                    delay(33L)
                }
            }
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) { status = "追踪异常：${e.javaClass.simpleName}"; Log.e(TAG, "tracking failure", e) }
        finally { provider.stop(); scene.setWrist(null); tracking=false }
    }
    LaunchedEffect(ready, preview, alternate, tracking) {
        if (ready) {
            scene.showPreview(preview && !tracking, alternate)
            Log.i(TAG, "preview=${preview && !tracking} alternate=$alternate")
        }
    }

    val actualPanel = attachmentPanelComponent(size = panelSize(340.dp, 120.dp), alignment=AttachmentPanelComponent.Alignment.CENTER) {
        PicoTheme { WristTimeline(timeline, false) }
    }
    val previewPanel = attachmentPanelComponent(size = panelSize(340.dp, 120.dp), alignment=AttachmentPanelComponent.Alignment.CENTER) {
        PicoTheme { WristTimeline(timeline, true) }
    }
    val controls = attachmentPanelComponent(size = panelSize(590.dp, 122.dp), alignment=AttachmentPanelComponent.Alignment.CENTER) {
        PicoTheme {
            Column(Modifier.fillMaxSize().background(CampusDesign.Panel, RoundedCornerShape(16.dp)).padding(12.dp), verticalArrangement=Arrangement.spacedBy(6.dp)) {
                Text("腕部时间轴实验 · $status", fontSize=17.sp, color=CampusDesign.Text)
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    Button(onClick={ preview=!preview }, size=ButtonDefaults.Small) { Text(if(preview) "隐藏模拟" else "模拟预览") }
                    Button(onClick={ alternate=!alternate }, size=ButtonDefaults.Small, enabled=preview && !tracking) { Text("模拟移动") }
                    if (!granted) Button(onClick={ request.launch(PERMISSION) }, size=ButtonDefaults.Small) { Text("授权") }
                }
                Text("真实左腕出现后自动替换模拟面板", fontSize=12.sp, color=CampusDesign.Muted)
            }
        }
    }
    SpatialView(
        modifier=Modifier.zOffset { lengths.lengthToDp(-3f, LengthUnit.Meters).toPx() }
            .requiredSize(lengths.lengthToDp(2.5f, LengthUnit.Meters), lengths.lengthToDp(2.2f, LengthUnit.Meters))
            .requiredDepth(lengths.lengthToDp(6f, LengthUnit.Meters)),
        initial={ content, _ ->
            val root = Entity().apply { setName("WristLabWorld") }
            val wrist = Entity().apply { setName("LeftWristPose"); enabled=false }
            val panel = Entity().apply {
                setName("WristTimeline")
                components.set(actualPanel)
                // Initial local offset; final dorsal axis and orientation require real-hand calibration.
                components[TransformComponent::class.java]?.setPosition(Vector3(0f, 0f, .035f))
            }
            wrist.addChild(panel); root.addChild(wrist)
            val camera = AnchorEntity(AnchorTarget.createCameraTarget()).apply {
                setName("WristLabDiagnosticCamera")
                components[AnchorComponent::class.java]?.trackingMode=AnchorComponent.TrackingMode.CONTINUOUS
            }
            val mock=Entity().apply { setName("ExplicitSimulatedWrist"); components.set(previewPanel) }
            val control=Entity().apply {
                setName("WristLabControls")
                components.set(controls)
                components[TransformComponent::class.java]?.setPosition(Vector3(0f,.25f,-1.2f))
            }
            camera.addChild(mock);camera.addChild(control);root.addChild(camera)
            content.addEntity(root)
            scene.root=root;scene.wrist=wrist;scene.preview=mock
            scene.showPreview(true,false);ready=true
            Log.i(TAG,"scene ready; independent mock and tracked entities")
        }
    )
}
