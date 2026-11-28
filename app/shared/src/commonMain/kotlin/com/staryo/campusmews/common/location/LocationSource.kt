package com.staryo.campusmews.common.location

import com.staryo.campusmews.model.common.GeoLocation
import kotlinx.coroutines.flow.StateFlow

interface LocationSource {
    val location: StateFlow<GeoLocation?>
}
