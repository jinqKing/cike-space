package com.cike.space

import android.os.Bundle
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.cike.space.content.HomeVolume
import com.cike.space.memory.scene.MemoryStage
import com.cike.space.memory.scene.MemoryStageContract
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.foundation.dsl.Stage
import com.pico.spatial.ui.platform.LocalSpatialContainerStateManager
import com.pico.spatial.ui.platform.containers.LocalSpatialNavigator
import kotlinx.coroutines.launch

fun mainApp(scope: SpatialAppScope) {
    // Shared by the Volumetric Map window and the independent Memory Stage.
    val memoryStageOpen = mutableStateOf(false)
    with(scope) {
        DefaultWindowContainer {
            PicoTheme {
                HomeVolume(
                    campusVisible = !memoryStageOpen.value,
                    onMemoryStageOpened = { memoryStageOpen.value = true },
                )
            }
        }
        Stage(id = MemoryStageContract.STAGE_ID) {
            val request = remember(bundle) { MemoryStageContract.requestFrom(bundle ?: Bundle()) }
            val navigator = LocalSpatialNavigator.current
            val coroutineScope = rememberCoroutineScope()
            val stageOnstage by LocalSpatialContainerStateManager.current.isOnstage
            var stageWasOnstage by remember { mutableStateOf(false) }
            DisposableEffect(Unit) {
                onDispose { memoryStageOpen.value = false }
            }
            LaunchedEffect(stageOnstage) {
                if (stageOnstage) {
                    stageWasOnstage = true
                    memoryStageOpen.value = true
                } else if (stageWasOnstage) {
                    // Also handles the system close/back path, not only the in-app Map button.
                    stageWasOnstage = false
                    memoryStageOpen.value = false
                }
            }
            PicoTheme {
                MemoryStage(
                    mapRequest = request,
                    stageActive = stageOnstage,
                    onCloseStage = {
                        coroutineScope.launch {
                            try {
                                navigator.closeStage()
                            } finally {
                                memoryStageOpen.value = false
                            }
                        }
                    },
                )
            }
        }
    }
}
