package com.staryo.campusmews.feature.cat.rule

import com.staryo.campusmews.feature.cat.repository.ProfileRow
import kotlin.uuid.Uuid

fun placeholderNumbers(profiles: List<ProfileRow>): Map<Uuid, Int> =
    profiles
        .sortedWith(compareBy<ProfileRow> { it.createdAt }.thenBy { it.id.toString() })
        .mapIndexed { index, profile -> profile.id to index + 1 }
        .toMap()
