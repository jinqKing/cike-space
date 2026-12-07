package com.cike.space.campus

import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.sense.base.AnchorUpdate
import com.pico.spatial.sense.base.SemanticLabelType
import com.pico.spatial.sense.plane.PlaneAnchor
import com.pico.spatial.sense.plane.PlaneTrackingManager
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private const val SPATIAL_DATA = "com.picovr.permission.SPATIAL_DATA"

internal data class TableSurface(val id: UUID, val center: Vector3, val shortSide: Float)

@Composable
internal fun TablePlacement(campus: TabletopModel) {
    val context = LocalContext.current
    var allowed by remember(context) {
        mutableStateOf(ContextCompat.checkSelfPermission(context, SPATIAL_DATA) == PackageManager.PERMISSION_GRANTED)
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        allowed = it
    }
    LaunchedEffect(Unit) {
        if (!allowed) permission.launch(SPATIAL_DATA)
    }
    LaunchedEffect(campus, allowed) {
        if (!allowed) return@LaunchedEffect
        try {
            coroutineScope {
                val tables = mutableMapOf<UUID, TableSurface>()
                val updates = launch(start = CoroutineStart.UNDISPATCHED) {
                    PlaneTrackingManager.anchorUpdates().collect { update ->
                        val anchor = update.anchor
                        val table = if (update.event == AnchorUpdate.Event.REMOVED) null else anchor.asTable()
                        if (table == null) tables.remove(anchor.anchorUUID)
                        else tables[table.id] = table
                        campus.updateTables(tables.values.toList())
                    }
                }
                try {
                    PlaneTrackingManager.start()
                    for (anchor in PlaneTrackingManager.loadAllAnchors()) {
                        val table = anchor.asTable() ?: continue
                        tables.putIfAbsent(table.id, table)
                    }
                    campus.updateTables(tables.values.toList())
                    awaitCancellation()
                } finally {
                    updates.cancel()
                    PlaneTrackingManager.stop()
                    campus.updateTables(emptyList())
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            Log.w("CikeYanyuan", "Table tracking unavailable, keeping manual placement", failure)
        }
    }
}

private fun PlaneAnchor.asTable(): TableSurface? {
    if (semantics != SemanticLabelType.TABLE) return null
    val size = minOf(boundingBoxSize.x, boundingBoxSize.y)
    if (size < 0.45f) return null
    return TableSurface(anchorUUID, transform.position, size)
}
