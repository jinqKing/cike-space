package com.cike.space.memory.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.cike.space.memory.importer.PhotoImporter
import com.cike.space.memory.location.CampusLocationResolver
import com.cike.space.memory.repository.MemoryRecord
import com.cike.space.memory.repository.MemoryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class MemoryLibraryState {
    var records by mutableStateOf<List<MemoryRecord>>(emptyList())
    var loading by mutableStateOf(true)
    var importing by mutableStateOf(false)
    var message by mutableStateOf<String?>(null)
}

@Composable
internal fun rememberMemoryLibrary(resolver: CampusLocationResolver): Pair<MemoryLibraryState, () -> Unit> {
    val context = LocalContext.current.applicationContext
    val repository = remember(context) { MemoryRepository(context) }
    val importer = remember(repository, resolver) { PhotoImporter(context, repository, resolver) }
    val state = remember { MemoryLibraryState() }
    val scope = rememberCoroutineScope()
    suspend fun refresh() {
        try { state.records = withContext(Dispatchers.IO) { repository.list() } }
        catch (cancelled: CancellationException) { throw cancelled }
        catch (_: Exception) { state.message = "图库读取失败" }
        finally { state.loading = false }
    }
    LaunchedEffect(repository) { refresh() }
    val picker = rememberLauncherForActivityResult(LocalMemoryDocuments()) { uris ->
        if (uris.isNotEmpty() && !state.importing) {
            state.importing = true
            state.message = null
            scope.launch {
                try {
                    val result = importer.importPhotos(uris)
                    refresh()
                    state.message = "已导入 ${result.memories.size} 张 · ${result.issues.size} 项未导入"
                } catch (cancelled: CancellationException) { throw cancelled }
                catch (_: Exception) { state.message = "照片导入失败" }
                finally { state.importing = false }
            }
        }
    }
    return state to {
        if (!state.importing) {
            try { picker.launch(arrayOf("image/*", "video/quicktime", "video/mp4", "application/octet-stream")) }
            catch (_: Exception) { state.message = "系统照片选择器不可用" }
        }
    }
}

private class LocalMemoryDocuments : ActivityResultContracts.OpenMultipleDocuments() {
    override fun createIntent(context: Context, input: Array<String>): Intent =
        super.createIntent(context, input).putExtra(Intent.EXTRA_LOCAL_ONLY, true)
}
