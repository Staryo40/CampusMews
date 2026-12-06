package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.CampusEntrance

fun closestEntrance(
    point: GeoLocation,
    entrances: List<CampusEntrance>,
): CampusEntrance = entrances.minBy { haversineM(point, it.location) }
