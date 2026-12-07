package com.cike.space.core.preferences

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Local UI preferences only. Network and credentials belong to their own modules. */
class SpacePreferences(context: Context) {
    private val store = context.applicationContext.getSharedPreferences("space_display", Context.MODE_PRIVATE)
    var showTimeline by mutableStateOf(store.getBoolean("show_timeline", true))
        private set
    var showWeather by mutableStateOf(store.getBoolean("show_weather", true))
        private set

    fun setTimeline(value: Boolean) {
        showTimeline = value
        store.edit().putBoolean("show_timeline", value).apply()
    }
    fun setWeather(value: Boolean) {
        showWeather = value
        store.edit().putBoolean("show_weather", value).apply()
    }
}
