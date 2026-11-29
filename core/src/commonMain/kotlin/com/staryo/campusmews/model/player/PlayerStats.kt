package com.staryo.campusmews.model.player

import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class PlayerStats(
    val catsMet: Int,
    val metMost: CatCount?,
    val rarest: CatCount?,
    val photosThisWeek: Int,
    val photosThisMonth: Int,
    val zones: List<ZoneCount>,
    val favouriteZone: String?,
    val exploringSince: Instant,
)
