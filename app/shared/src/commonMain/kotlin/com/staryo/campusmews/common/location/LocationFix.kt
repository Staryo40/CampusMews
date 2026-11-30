package com.staryo.campusmews.common.location

import com.staryo.campusmews.model.common.GeoLocation

sealed interface LocationFix {
    // off or denied
    data object Off : LocationFix
    // allowed, no fix yet
    data object Finding : LocationFix
    data class At(val location: GeoLocation) : LocationFix
}
