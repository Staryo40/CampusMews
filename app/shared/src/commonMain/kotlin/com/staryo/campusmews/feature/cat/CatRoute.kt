package com.staryo.campusmews.feature.cat

import com.staryo.campusmews.shell.Route
import kotlin.uuid.Uuid

// where the cat page was opened from; its Back says so
enum class CatFrom { Collection, Photo, Map }

data class CatRoute(
    val id: Uuid,
    val from: CatFrom,
) : Route
