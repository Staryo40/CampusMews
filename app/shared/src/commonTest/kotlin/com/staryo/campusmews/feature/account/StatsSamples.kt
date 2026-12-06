package com.staryo.campusmews.feature.account

import com.staryo.campusmews.model.player.PlayerStats
import com.staryo.campusmews.model.player.ZoneCount
import kotlin.time.Instant

internal fun sampleStats(
    catsMet: Int,
    photosThisWeek: Int,
) = PlayerStats(
    catsMet = catsMet,
    metMost = null,
    rarest = null,
    photosThisWeek = photosThisWeek,
    photosThisMonth = photosThisWeek,
    zones = listOf(ZoneCount("Labtek V", photosThisWeek)),
    favouriteZone = "Labtek V",
    exploringSince = Instant.parse("2026-10-20T03:00:00Z"),
)
