package com.staryo.campusmews.common.location

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FixedLocationSource(fix: LocationFix) : LocationSource {
    override val location: StateFlow<LocationFix> = MutableStateFlow(fix).asStateFlow()
}
