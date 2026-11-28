package com.staryo.campusmews.feature.cat.rule

import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.feature.common.rule.haversineM

fun medoid(points: List<GeoLocation>): GeoLocation? =
    points.minByOrNull { candidate -> points.sumOf { haversineM(candidate, it) } }
