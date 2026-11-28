package com.staryo.campusmews.model.cat

import com.staryo.campusmews.model.common.GeoLocation
import kotlin.time.Instant

data class CatSighting(
    val location: GeoLocation,
    val takenAt: Instant,
)
