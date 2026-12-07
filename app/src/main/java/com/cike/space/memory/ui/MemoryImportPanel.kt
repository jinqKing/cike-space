package com.cike.space.memory.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.cike.space.R
import com.cike.space.memory.importer.PhotoImporter
import com.cike.space.memory.location.MockCampusLocationResolver
import com.cike.space.memory.repository.MemoryRepository
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.Text
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun MemoryImportPanel() {
    val context = LocalContext.current
    val repository = remember(context) { MemoryRepository(context.applicationContext) }
    val importer = remember(repository) {
        PhotoImporter(context.applicationContext, repository, MockCampusLocationResolver())
    }
    val scope = rememberCoroutineScope()
    var memoryCount by remember { mutableStateOf<Int?>(null) }
    var importing by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(repository) {
        try {
            memoryCount = withContext(Dispatchers.IO) { repository.list().size }
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            message = context.getString(R.string.memory_read_failed)
        }
    }

    val picker = rememberLauncherForActivityResult(PickLocalPhotoDocuments()) { uris ->
        if (uris.isNotEmpty()) {
            importing = true
            message = null
            scope.launch {
                try {
                    val result = importer.importPhotos(uris)
                    memoryCount = withContext(Dispatchers.IO) { repository.list().size }
                    message = context.getString(R.string.memory_import_result, result.memories.size, result.issues.size)
                    val firstIssue = result.issues.firstOrNull()
                    if (firstIssue != null) message += "\n${firstIssue.filename} (${firstIssue.reason})"
                } catch (error: Exception) {
                    if (error is CancellationException) throw error
                    message = context.getString(R.string.memory_import_failed)
                } finally {
                    importing = false
                }
            }
        }
    }

    Column(
        modifier = Modifier.width(420.dp).background(Color(0xFF252930), RoundedCornerShape(24.dp)).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.memory_title))
        memoryCount?.let { Text(stringResource(R.string.memory_count, it)) }
        Button(onClick = {
            try {
                picker.launch(arrayOf("image/*", "video/quicktime", "video/mp4", "application/octet-stream"))
            } catch (_: ActivityNotFoundException) {
                message = context.getString(R.string.memory_picker_unavailable)
            }
        }, enabled = !importing) {
            Text(stringResource(if (importing) R.string.memory_importing else R.string.memory_import_action))
        }
        message?.let { Text(it) }
    }
}

private class PickLocalPhotoDocuments : ActivityResultContracts.OpenMultipleDocuments() {
    override fun createIntent(context: Context, input: Array<String>): Intent =
        super.createIntent(context, input).putExtra(Intent.EXTRA_LOCAL_ONLY, true)
}
