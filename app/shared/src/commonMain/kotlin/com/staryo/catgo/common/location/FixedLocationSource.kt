package com.staryo.catgo.common.location

import com.staryo.catgo.model.common.GeoLocation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FixedLocationSource(location: GeoLocation?) : LocationSource {
    override val location: StateFlow<GeoLocation?> = MutableStateFlow(location).asStateFlow()
}
