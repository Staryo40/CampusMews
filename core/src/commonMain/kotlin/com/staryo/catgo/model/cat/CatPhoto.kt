package com.staryo.catgo.model.cat

import com.staryo.catgo.model.common.GeoLocation
import kotlinx.serialization.Serializable
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Serializable
data class CatPhoto(
    val captureId: Uuid, 
    val imageUrl: String, 
    val takenAt: Instant, 
    val location: GeoLocation,
)
