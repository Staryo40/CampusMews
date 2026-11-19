package com.staryo.catgo.feature.capture.presentation

import com.staryo.catgo.model.common.GeoLocation
import com.staryo.catgo.model.map.CampusBoundary
import com.staryo.catgo.rule.geo.isPointInsidePolygon

fun shutterBlockOf(location: GeoLocation?, boundary: CampusBoundary): ShutterBlock? = when {
    location == null -> ShutterBlock.NoLocation
    !isPointInsidePolygon(location, boundary.shape) -> ShutterBlock.OutsideCampus
    else -> null
}
