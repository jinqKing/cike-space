package com.cike.space.content

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.cike.space.campus.CampusStage

/** First migration increment: Map only; original Stage remains in source. */
@Composable
fun HomeVolume() {
    var accountOpen by remember { mutableStateOf(false) }
    CampusStage(visible = true, memoryMode = false, accountOpen = accountOpen,
        onAccount = { accountOpen = it }, onMemory = {}, volumetric = true)
}