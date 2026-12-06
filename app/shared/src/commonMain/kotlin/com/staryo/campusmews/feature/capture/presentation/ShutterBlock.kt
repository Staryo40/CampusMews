package com.staryo.campusmews.feature.capture.presentation

import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.rule.geo.OutsideTier

sealed interface ShutterBlock {
    data object NoLocation : ShutterBlock

    data object FindingLocation : ShutterBlock

    // the camera stays open, the shutter waits for a sharper fix
    data object FuzzyLocation : ShutterBlock

    data class OutsideCampus(
        val you: GeoLocation,
        val tier: OutsideTier,
    ) : ShutterBlock
}
