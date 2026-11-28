package com.staryo.campusmews.feature.admin.service.review

import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class Suggestion(
    val profileId: Uuid,
    val name: String,
    val score: Double,
    val appearance: Double,
    val distanceM: Double,
    val sightings: Int,
)
