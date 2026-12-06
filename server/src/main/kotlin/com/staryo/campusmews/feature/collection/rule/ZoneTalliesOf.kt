package com.staryo.campusmews.feature.collection.rule

fun zoneTalliesOf(photoZones: List<String?>): List<ZoneTally> =
    photoZones
        .filterNotNull()
        .groupingBy { it }
        .eachCount()
        .map { (name, photos) -> ZoneTally(name, photos) }
        .sortedWith(compareByDescending<ZoneTally> { it.photos }.thenBy { it.name })
