package com.staryo.campusmews.feature.cat.presentation

import com.staryo.campusmews.common.time.campusDaysBetween
import kotlin.time.Instant

// within this many days "N days ago", after it the date
private const val RECENT_DAYS = 13L

sealed interface LastSeen {
    data object Today : LastSeen

    data object Yesterday : LastSeen

    data class DaysAgo(
        val days: Int,
    ) : LastSeen

    data class On(
        val at: Instant,
    ) : LastSeen
}

fun lastSeenOf(
    at: Instant,
    now: Instant,
): LastSeen =
    when (val days = campusDaysBetween(at, now)) {
        0L -> LastSeen.Today
        1L -> LastSeen.Yesterday
        in 2L..RECENT_DAYS -> LastSeen.DaysAgo(days.toInt())
        else -> LastSeen.On(at)
    }
