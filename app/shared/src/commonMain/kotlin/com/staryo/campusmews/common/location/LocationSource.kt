package com.staryo.campusmews.common.location

import kotlinx.coroutines.flow.StateFlow

interface LocationSource {
    val location: StateFlow<LocationFix>

    // checks the permission and the phone's switch again, e.g. back from the settings
    fun refresh() {}
}
