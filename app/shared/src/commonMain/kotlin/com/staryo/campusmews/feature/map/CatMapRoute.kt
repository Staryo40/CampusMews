package com.staryo.campusmews.feature.map

import com.staryo.campusmews.shell.Route
import kotlin.uuid.Uuid

// one cat's sightings; photoId opens with that sighting picked
data class CatMapRoute(
    val catId: Uuid,
    val photoId: Uuid? = null,
) : Route
