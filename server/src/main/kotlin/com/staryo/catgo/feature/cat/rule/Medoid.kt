package com.staryo.catgo.feature.cat.rule

import com.staryo.catgo.model.common.GeoLocation
import com.staryo.catgo.feature.common.rule.haversineM

fun medoid(points: List<GeoLocation>): GeoLocation? =
    points.minByOrNull { candidate -> points.sumOf { haversineM(candidate, it) } }
