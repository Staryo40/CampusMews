package com.staryo.campusmews.common.location

import com.staryo.campusmews.model.common.GeoLocation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// beside Labtek V, for testing away from campus
val FIXED_SPOT = GeoLocation(-6.8905, 107.6105)

class FixedLocationSource(
    fix: LocationFix,
) : LocationSource {
    override val location: StateFlow<LocationFix> = MutableStateFlow(fix).asStateFlow()
}
