package com.staryo.campusmews.feature.capture.presentation

import com.staryo.campusmews.common.location.LocationFix
import com.staryo.campusmews.model.map.CampusBoundary
import com.staryo.campusmews.model.map.CampusEntrances
import com.staryo.campusmews.rule.geo.isPointInsidePolygon
import com.staryo.campusmews.rule.geo.outsideTierOf

fun shutterBlockOf(
    fix: LocationFix,
    boundary: CampusBoundary,
): ShutterBlock? =
    when (fix) {
        LocationFix.Off -> {
            ShutterBlock.NoLocation
        }

        LocationFix.Finding -> {
            ShutterBlock.FindingLocation
        }

        // a rough fix can't say which side of the campus edge you're on
        is LocationFix.Fuzzy -> {
            ShutterBlock.FuzzyLocation
        }

        is LocationFix.At -> {
            if (isPointInsidePolygon(fix.location, boundary.shape)) {
                null
            } else {
                ShutterBlock.OutsideCampus(fix.location, outsideTierOf(fix.location, boundary, CampusEntrances.Default))
            }
        }
    }
