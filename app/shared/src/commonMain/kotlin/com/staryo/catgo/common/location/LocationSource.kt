package com.staryo.catgo.common.location

import com.staryo.catgo.model.common.GeoLocation
import kotlinx.coroutines.flow.StateFlow

interface LocationSource {
    val location: StateFlow<GeoLocation?>
}
