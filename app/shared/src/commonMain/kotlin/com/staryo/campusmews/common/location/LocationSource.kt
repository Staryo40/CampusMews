package com.staryo.campusmews.common.location

import kotlinx.coroutines.flow.StateFlow

interface LocationSource {
    val location: StateFlow<LocationFix>
}
