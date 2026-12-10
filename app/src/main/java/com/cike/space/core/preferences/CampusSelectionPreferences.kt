package com.cike.space.core.preferences

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Persists the selected campus independently from display-only preferences. */
class CampusSelectionPreferences(context: Context) {
    private val store = context.applicationContext.getSharedPreferences("campus_selection", Context.MODE_PRIVATE)
    var selectedCampusId by mutableStateOf(store.getString("selected_campus_id", "yanyuan") ?: "yanyuan")
        private set

    fun setCampus(value: String) {
        selectedCampusId = value
        store.edit().putString("selected_campus_id", value).apply()
    }
}
