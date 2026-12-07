package com.cike.space.campus

import android.content.Context
import com.cike.space.core.location.FlatCampusProjection
import org.json.JSONObject

internal fun readFlatCampusProjection(context: Context): FlatCampusProjection {
    val frame = context.assets.open("campus/yanyuan-flat-frame.json").bufferedReader().use { JSONObject(it.readText()) }
    val bounds = frame.getJSONArray("arrivalBounds")
    return FlatCampusProjection(bounds.getDouble(0), bounds.getDouble(1), bounds.getDouble(2), bounds.getDouble(3), frame.getDouble("usefulDepth"))
}
