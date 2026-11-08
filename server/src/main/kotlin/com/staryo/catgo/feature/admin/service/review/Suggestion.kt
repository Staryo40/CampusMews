package com.staryo.catgo.feature.admin.service.review

import kotlin.uuid.Uuid

data class Suggestion(
    val profileId: Uuid,
    val name: String,
    val score: Double,
    val appearance: Double,
    val distanceM: Double,
    val sightings: Int,
)
