package com.staryo.campusmews.feature.collection.rule

import com.staryo.campusmews.feature.common.rule.CampusUtcOffset
import com.staryo.campusmews.feature.common.rule.campusDateOf
import java.time.YearMonth
import kotlin.time.Duration
import kotlin.time.Instant

fun photosThisMonthOf(
    photoTimes: List<Instant>,
    now: Instant,
    utcOffset: Duration = CampusUtcOffset,
): Int {
    val month = YearMonth.from(campusDateOf(now, utcOffset))

    return photoTimes.count { it <= now && YearMonth.from(campusDateOf(it, utcOffset)) == month }
}
