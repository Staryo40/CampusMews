package com.staryo.catgo.feature.capture.rule.match.rank

import com.staryo.catgo.model.common.GeoLocation
import kotlin.uuid.Uuid

data class GalleryEntry(
    val profileId: Uuid,
    val vector: FloatArray,
    val sighting: GeoLocation,
)
