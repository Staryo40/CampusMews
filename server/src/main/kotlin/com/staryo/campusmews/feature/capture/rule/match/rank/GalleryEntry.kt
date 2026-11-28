package com.staryo.campusmews.feature.capture.rule.match.rank

import com.staryo.campusmews.model.common.GeoLocation
import kotlin.uuid.Uuid

data class GalleryEntry(
    val profileId: Uuid,
    val vector: FloatArray,
    val sighting: GeoLocation,
)
