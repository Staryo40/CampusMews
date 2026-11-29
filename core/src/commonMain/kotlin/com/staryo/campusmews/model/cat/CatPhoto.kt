package com.staryo.campusmews.model.cat

import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.player.Player
import kotlinx.serialization.Serializable
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Serializable
data class CatPhoto(
    val captureId: Uuid, 
    val imageUrl: String, 
    val takenAt: Instant, 
    val location: GeoLocation,
    val locationName: String,
    val takenBy: Player?,
)
