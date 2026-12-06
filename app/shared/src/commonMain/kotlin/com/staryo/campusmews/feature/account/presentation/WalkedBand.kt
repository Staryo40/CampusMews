package com.staryo.campusmews.feature.account.presentation

import com.staryo.campusmews.model.map.Zone
import com.staryo.campusmews.model.player.ZoneCount

// the zones you've walked in one band (1 = south … 5 = north; null = no band)
data class WalkedBand(
    val band: Int?,
    val zones: List<ZoneCount>,
)

// bands north to south, then the zones with the most photos first, then by name
fun walkedBandsOf(
    walked: List<ZoneCount>,
    zones: List<Zone>,
): List<WalkedBand> {
    val bands = zones.associate { it.name to it.band }

    return walked
        .groupBy { bands[it.name] }
        .map { (band, inBand) -> WalkedBand(band, inBand.sortedWith(compareByDescending<ZoneCount> { it.photos }.thenBy { it.name })) }
        .sortedByDescending { it.band ?: 0 }
}
