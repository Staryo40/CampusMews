package com.staryo.campusmews.feature.capture.rule.reveal

import com.staryo.campusmews.feature.common.rule.CampusUtcOffset
import kotlin.time.Duration
import kotlin.time.Instant

private const val SECONDS_PER_DAY = 86_400L

fun timesMetOf(photoTimes: List<Instant>, at: Instant, utcOffset: Duration = CampusUtcOffset): TimesMet {
    val today = localDayOf(at, utcOffset)
    val days = photoTimes.filter { it <= at }.map { localDayOf(it, utcOffset) }.toSet() + today
    
    return TimesMet(
        days = days.size,
        againToday = photoTimes.any { it < at && localDayOf(it, utcOffset) == today },
    )
}

private fun localDayOf(time: Instant, utcOffset: Duration): Long = (time + utcOffset).epochSeconds.floorDiv(SECONDS_PER_DAY)
