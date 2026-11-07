package com.staryo.catgo.model.cat

import com.staryo.catgo.model.common.GeoLocation
import kotlin.time.Instant

data class CatSighting(
    val location: GeoLocation,
    val takenAt: Instant,
)
