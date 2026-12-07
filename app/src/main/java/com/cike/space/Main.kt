package com.cike.space

import com.cike.space.content.HomeStage
import com.cike.space.wrist.WristStage
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultStage
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope

fun mainApp(scope: SpatialAppScope) =
    with(scope) {
        DefaultStage {
            PicoTheme {
                if (BuildConfig.WRIST_TIMELINE_LAB) WristStage() else HomeStage()
            }
        }
    }
