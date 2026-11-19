package com.staryo.catgo.feature.map.presentation

import com.staryo.catgo.common.network.Failure
import com.staryo.catgo.model.cat.CatSummary
import com.staryo.catgo.model.common.GeoLocation
import com.staryo.catgo.protocol.response.MapData
import kotlin.uuid.Uuid

data class MapUiState(
    val signedIn: Boolean = false,
    val map: MapData? = null,
    val cats: List<CatSummary> = emptyList(),
    val filter: CatFilter = CatFilter.All,
    val zoneFilter: Set<String> = emptySet(),
    val showZones: Boolean = true,
    val selectedCat: Uuid? = null,
    val playerLocation: GeoLocation? = null,
    val loading: Boolean = false,
    val failure: Failure? = null,
) {
    val pins: List<CatSummary>
        get() = cats.filter { matchesFilter(it) && matchesZones(it) }

    private fun matchesFilter(cat: CatSummary): Boolean = when {
        !signedIn -> true
        filter == CatFilter.Mine -> cat.caughtByMe == true
        filter == CatFilter.NotCaught -> cat.caughtByMe == false
        else -> true
    }

    private fun matchesZones(cat: CatSummary): Boolean =
        zoneFilter.isEmpty() || cat.zoneNames.any { it in zoneFilter }
}
