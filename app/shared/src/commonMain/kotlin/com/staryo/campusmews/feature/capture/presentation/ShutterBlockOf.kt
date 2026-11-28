package com.staryo.campusmews.feature.capture.presentation

import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.CampusBoundary
import com.staryo.campusmews.rule.geo.isPointInsidePolygon

fun shutterBlockOf(location: GeoLocation?, boundary: CampusBoundary): ShutterBlock? = when {
    location == null -> ShutterBlock.NoLocation
    !isPointInsidePolygon(location, boundary.shape) -> ShutterBlock.OutsideCampus
    else -> null
}
