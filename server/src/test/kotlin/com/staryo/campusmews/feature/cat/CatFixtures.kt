package com.staryo.campusmews.feature.cat

import com.staryo.campusmews.feature.cat.repository.ProfileRow
import com.staryo.campusmews.feature.cat.repository.SightingRow
import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.model.common.GeoLocation
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal object CatFixtures {
    fun id(n: Int): Uuid = Uuid.parse("00000000-0000-0000-0000-%012d".format(n))

    fun at(seconds: Long): Instant = Instant.fromEpochSeconds(seconds)

    fun profile(
        n: Int,
        createdAt: Long,
    ) = ProfileRow(id(n), null, null, at(createdAt), n)

    fun sighting(
        capture: Int,
        takenAt: Long,
        lat: Double = 0.0,
        lon: Double = 0.0,
    ) = SightingRow(
        id(100),
        id(capture),
        "captures/$capture.jpg",
        Box(0, 0, 10, 10),
        at(takenAt),
        GeoLocation(lat, lon),
        id(200),
        "taker",
        null,
    )
}
