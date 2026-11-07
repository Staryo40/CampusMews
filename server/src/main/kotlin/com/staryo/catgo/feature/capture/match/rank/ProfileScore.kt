package com.staryo.catgo.feature.capture.match.rank

import kotlin.uuid.Uuid

data class ProfileScore(
    val profileId: Uuid,
    val score: Double,
    val appearance: Double,
    val distanceM: Double,
)
