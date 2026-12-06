package com.staryo.campusmews.common.location

import com.staryo.campusmews.model.common.GeoLocation

// worse than this, a fix can't tell which side of a building you're on
const val FUZZY_METRES = 50f

sealed interface LocationFix {
    // off, denied, or allowed only roughly
    data object Off : LocationFix

    // allowed, no fix yet
    data object Finding : LocationFix

    // a fix, but too rough to trust
    data class Fuzzy(
        val location: GeoLocation,
    ) : LocationFix

    data class At(
        val location: GeoLocation,
    ) : LocationFix
}
