package com.cike.space.core.preferences

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONObject
import java.security.MessageDigest
import java.time.Instant

/** Exportable scene tuning. Packaged defaults are replaced by a JSON profile at build time. */
data class SpaceTuningValues(
    val modelScale: Float = 1.0f,
    val panelScale: Float = 1.0f,
    val bubbleScale: Float = 1.0f,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("modelScale", modelScale.toDouble())
        .put("panelScale", panelScale.toDouble())
        .put("bubbleScale", bubbleScale.toDouble())

    companion object {
        val DEFAULTS = SpaceTuningValues()

        fun fromJson(json: JSONObject): SpaceTuningValues {
            val value = SpaceTuningValues(
                modelScale = json.optDouble("modelScale", 1.0).toFloat(),
                panelScale = json.optDouble("panelScale", 1.0).toFloat(),
                bubbleScale = json.optDouble("bubbleScale", 1.0).toFloat(),
            )
            require(value.modelScale in 0.65f..1.45f) { "modelScale out of range" }
            require(value.panelScale in 0.75f..1.35f) { "panelScale out of range" }
            require(value.bubbleScale in 0.65f..1.5f) { "bubbleScale out of range" }
            return value
        }
    }
}

class SpaceTuningStore(context: Context) {
    private val appContext = context.applicationContext
    private val store = appContext.getSharedPreferences("space_tuning", Context.MODE_PRIVATE)
    private val packagedProfile = readPackagedProfile(appContext)
    private val profileId = sha256(packagedProfile ?: "cike-space-default-tuning-v1")
    private val packagedDefaults = parsePackagedDefaults(packagedProfile)

    var values by mutableStateOf(loadValues())
        private set

    private fun loadValues(): SpaceTuningValues {
        if (store.getString("profile_id", null) != profileId) {
            store.edit().clear().putString("profile_id", profileId).apply()
            return packagedDefaults
        }
        return runCatching {
            SpaceTuningValues(
                modelScale = store.getFloat("model_scale", packagedDefaults.modelScale),
                panelScale = store.getFloat("panel_scale", packagedDefaults.panelScale),
                bubbleScale = store.getFloat("bubble_scale", packagedDefaults.bubbleScale),
            ).also { validate(it) }
        }.getOrElse { packagedDefaults }
    }

    fun setModelScale(value: Float) = update(values.copy(modelScale = value.coerceIn(0.65f, 1.45f)))
    fun setPanelScale(value: Float) = update(values.copy(panelScale = value.coerceIn(0.75f, 1.35f)))
    fun setBubbleScale(value: Float) = update(values.copy(bubbleScale = value.coerceIn(0.65f, 1.5f)))

    fun reset() {
        values = packagedDefaults
        persist(values)
    }

    fun exportJson(): String = JSONObject()
        .put("schemaVersion", 1)
        .put("app", "com.cike.space")
        .put("exportedAt", Instant.now().toString())
        .put("settings", values.toJson())
        .toString(2)

    private fun update(next: SpaceTuningValues) {
        validate(next)
        values = next
        persist(next)
    }

    private fun persist(value: SpaceTuningValues) {
        store.edit()
            .putString("profile_id", profileId)
            .putFloat("model_scale", value.modelScale)
            .putFloat("panel_scale", value.panelScale)
            .putFloat("bubble_scale", value.bubbleScale)
            .apply()
    }

    private fun validate(value: SpaceTuningValues) {
        require(value.modelScale.isFinite() && value.modelScale in 0.65f..1.45f)
        require(value.panelScale.isFinite() && value.panelScale in 0.75f..1.35f)
        require(value.bubbleScale.isFinite() && value.bubbleScale in 0.65f..1.5f)
    }

    private fun readPackagedProfile(context: Context): String? = runCatching {
        context.assets.open("config/space-tuning.json").bufferedReader().use { it.readText() }
    }.getOrNull()

    private fun parsePackagedDefaults(raw: String?): SpaceTuningValues = runCatching {
        if (raw == null) SpaceTuningValues.DEFAULTS else {
            val root = JSONObject(raw)
            require(root.getInt("schemaVersion") == 1)
            require(root.getString("app") == "com.cike.space")
            SpaceTuningValues.fromJson(root.getJSONObject("settings"))
        }
    }.getOrDefault(SpaceTuningValues.DEFAULTS)

    private fun sha256(value: String): String = MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
}
