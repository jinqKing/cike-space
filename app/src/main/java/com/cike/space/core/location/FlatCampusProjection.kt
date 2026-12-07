package com.cike.space.core.location

import kotlin.math.cos

/** Matches the flat asset generator, x east and z south. Coordinates are board-local metres, not world metres. */
data class FlatMapPoint(val x: Float, val z: Float)

data class FlatCampusProjection(
    val west: Double, val south: Double, val east: Double, val north: Double,
    val usefulDepth: Double,
) {
    init { require(west < east && south < north && usefulDepth > 0) }
    fun project(latitude: Double, longitude: Double): FlatMapPoint? {
        if (!latitude.isFinite() || !longitude.isFinite() || latitude !in south..north || longitude !in west..east) return null
        val longitudeScale = cos(Math.toRadians((south + north) / 2))
        return FlatMapPoint(
            ((longitude - (west + east) / 2) * longitudeScale * usefulDepth / (north - south)).toFloat(),
            (((south + north) / 2 - latitude) * usefulDepth / (north - south)).toFloat(),
        )
    }
}
