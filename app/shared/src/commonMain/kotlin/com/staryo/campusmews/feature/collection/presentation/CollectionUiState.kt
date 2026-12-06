package com.staryo.campusmews.feature.collection.presentation

import com.staryo.campusmews.common.network.Failure
import com.staryo.campusmews.common.zone.catsInZones
import com.staryo.campusmews.model.cat.CatSummary
import com.staryo.campusmews.model.map.Zone

data class CollectionUiState(
    val signedIn: Boolean = false,
    val cats: List<CatSummary> = emptyList(),
    val zones: List<Zone> = emptyList(),
    val mode: CollectionMode = CollectionMode.Mine,
    // All cats only: just the ones you haven't met
    val onlyNotMet: Boolean = false,
    val ticked: Set<String> = emptySet(),
    val view: CollectionView = CollectionView.Grid,
    // the zone you're standing in, for the Zones sheet's shortcut
    val yourZone: String? = null,
    val loading: Boolean = false,
    val failure: Failure? = null,
) {
    val met: List<CatSummary> get() = cats.filter { it.caughtByMe == true }

    // the cats of the current mode and hunt filter, before zones; the Zones sheet counts these
    val inMode: List<CatSummary>
        get() =
            when {
                mode == CollectionMode.Mine -> met
                onlyNotMet && signedIn -> cats.filter { it.caughtByMe == false }
                else -> cats
            }

    val shown: List<CatSummary> get() = catsInZones(inMode, ticked)

    // every cat in the ticked zones (all of them when none is ticked), for the counts and the hunt note
    val inZones: List<CatSummary> get() = catsInZones(cats, ticked)
}
