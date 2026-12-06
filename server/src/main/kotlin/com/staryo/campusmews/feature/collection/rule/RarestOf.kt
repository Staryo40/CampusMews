package com.staryo.campusmews.feature.collection.rule

import kotlin.time.Instant
import kotlin.uuid.Uuid

fun rarestOf(
    meetings: Map<Uuid, List<Instant>>,
    playersPerCat: Map<Uuid, Int>,
): CatTally? =
    meetings
        .filter { (catId, times) -> times.isNotEmpty() && catId in playersPerCat }
        .map { (catId, times) -> Triple(catId, playersPerCat.getValue(catId), times.max()) }
        .minWithOrNull(compareBy<Triple<Uuid, Int, Instant>> { it.second }.thenByDescending { it.third })
        ?.let { CatTally(it.first, it.second) }
