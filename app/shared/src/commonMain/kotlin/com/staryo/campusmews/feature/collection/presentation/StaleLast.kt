package com.staryo.campusmews.feature.collection.presentation

import com.staryo.campusmews.model.cat.CatSummary
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

// a cat not seen for this long moves down the list
private val STALE_AFTER = 30.days

// cats seen lately first, then the ones not seen in a while; each part keeps its order
fun staleLast(
    cats: List<CatSummary>,
    now: Instant,
): List<CatSummary> {
    val (recent, stale) = cats.partition { now - it.lastSeenAt <= STALE_AFTER }

    return recent + stale
}
