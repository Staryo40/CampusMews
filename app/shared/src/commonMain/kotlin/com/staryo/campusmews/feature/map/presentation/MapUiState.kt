package com.staryo.campusmews.feature.map.presentation

import com.staryo.campusmews.common.network.Failure
import com.staryo.campusmews.common.zone.catsInZones
import com.staryo.campusmews.model.cat.CatSummary
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.Zone
import com.staryo.campusmews.protocol.response.MapData
import kotlin.uuid.Uuid

// how many tints the zone borders have
const val ZONE_TINTS = 5

data class MapUiState(
    val signedIn: Boolean = false,
    val map: MapData? = null,
    val cats: List<CatSummary> = emptyList(),
    val mode: MapMode = MapMode.All,
    // All cats only: just the ones you haven't met
    val onlyNotMet: Boolean = false,
    val ticked: Set<String> = emptySet(),
    val showBorders: Boolean = false,
    // a zone the map should frame and lift, once its shape is known
    val focus: String? = null,
    // each zone's tint, neighbours never sharing one
    val zoneTints: Map<Uuid, Int> = emptyMap(),
    val player: GeoLocation? = null,
    // the zone you're standing in, for the Zones sheet's shortcut
    val yourZone: String? = null,
    val loading: Boolean = false,
    val failure: Failure? = null,
) {
    val zones: List<Zone> get() = map?.zones.orEmpty()

    val notMetOnly: Boolean get() = signedIn && mode == MapMode.All && onlyNotMet

    // the cats of the current mode and hunt filter, before zones; guests always see every cat
    val inMode: List<CatSummary>
        get() =
            when {
                !signedIn -> cats
                mode == MapMode.Mine -> cats.filter { it.caughtByMe == true }
                notMetOnly -> cats.filter { it.caughtByMe == false }
                else -> cats
            }

    val pins: List<CatSummary> get() = catsInZones(inMode, ticked)

    // what the dark chip sums up; empty when nothing narrows the map
    val filtered: Boolean get() = notMetOnly || ticked.isNotEmpty()

    // loaded, but the mode and filters leave no pin
    val noMatch: Boolean get() = cats.isNotEmpty() && pins.isEmpty()

    // the cats usually around one zone, for its card
    fun catsAround(zone: String): List<CatSummary> = catsInZones(cats, setOf(zone))
}
