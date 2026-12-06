package com.staryo.campusmews.feature.collection.rule

import com.staryo.campusmews.feature.common.rule.CampusUtcOffset
import com.staryo.campusmews.feature.common.rule.campusDateOf
import java.time.DayOfWeek
import java.time.temporal.TemporalAdjusters
import kotlin.time.Duration
import kotlin.time.Instant

fun photosThisWeekOf(
    photoTimes: List<Instant>,
    now: Instant,
    utcOffset: Duration = CampusUtcOffset,
): Int {
    val monday = campusDateOf(now, utcOffset).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    return photoTimes.count { it <= now && !campusDateOf(it, utcOffset).isBefore(monday) }
}
