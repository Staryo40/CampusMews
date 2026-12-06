package com.staryo.campusmews.feature.collection.rule

import com.staryo.campusmews.feature.common.rule.daysMetOf
import kotlin.time.Instant
import kotlin.uuid.Uuid

fun metMostOf(meetings: Map<Uuid, List<Instant>>): CatTally? =
    meetings
        .filterValues { it.isNotEmpty() }
        .map { (catId, times) -> Triple(catId, daysMetOf(times), times.max()) }
        .maxWithOrNull(compareBy<Triple<Uuid, Int, Instant>> { it.second }.thenBy { it.third })
        ?.let { CatTally(it.first, it.second) }
