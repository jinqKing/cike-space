package com.cike.space.memory.location

import kotlin.math.cos

data class CampusLocalPosition(val eastMeters: Double, val northMeters: Double)

data class CampusLocation(
    val campusId: String,
    val buildingId: String?,
    val localPosition: CampusLocalPosition,
)

fun interface CampusLocationResolver {
    fun resolve(latitude: Double, longitude: Double): CampusLocation?
}

/** Approximate Yanyuan coordinates for development, without building-level matching. */
class MockCampusLocationResolver : CampusLocationResolver {
    override fun resolve(latitude: Double, longitude: Double): CampusLocation? {
        if (latitude !in 39.980..40.002 || longitude !in 116.296..116.322) return null
        return CampusLocation(
            campusId = "pku",
            buildingId = null,
            localPosition = CampusLocalPosition(
                eastMeters = (longitude - originLongitude) * metersPerDegree * cos(Math.toRadians(originLatitude)),
                northMeters = (latitude - originLatitude) * metersPerDegree,
            ),
        )
    }

    private companion object {
        const val originLatitude = 39.992
        const val originLongitude = 116.308
        const val metersPerDegree = 111_320.0
    }
}
