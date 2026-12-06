package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.cat.CatSighting
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.Zone
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal object TestZones {
    val scienceArea =
        Zone(
            Uuid.parse("00000000-0000-0000-0000-000000000001"),
            "Science area",
            square(0.0, 0.0, 4.0, 4.0),
            null,
        )
    val labtekV =
        Zone(
            Uuid.parse("00000000-0000-0000-0000-000000000002"),
            "Labtek V",
            square(1.0, 1.0, 2.0, 2.0),
            null,
        )
    val ccBarat =
        Zone(
            Uuid.parse("00000000-0000-0000-0000-000000000003"),
            "CC Barat",
            square(10.0, 10.0, 11.0, 11.0),
            null,
        )
    val all = listOf(scienceArea, labtekV, ccBarat)

    val t1 = Instant.fromEpochSeconds(1_000)
    val t2 = Instant.fromEpochSeconds(2_000)
    val t3 = Instant.fromEpochSeconds(3_000)
    val t4 = Instant.fromEpochSeconds(4_000)

    fun square(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double,
    ): List<GeoLocation> =
        listOf(
            GeoLocation(lat1, lon1),
            GeoLocation(lat1, lon2),
            GeoLocation(lat2, lon2),
            GeoLocation(lat2, lon1),
        )

    fun sighting(
        lat: Double,
        lon: Double,
        takenAt: Instant,
    ) = CatSighting(GeoLocation(lat, lon), takenAt)
}
