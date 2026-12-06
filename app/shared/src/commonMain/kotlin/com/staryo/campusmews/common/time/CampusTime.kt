package com.staryo.campusmews.common.time

import kotlin.time.Instant

// ITB keeps Jakarta time (WIB, UTC+7, no daylight saving)
private const val CAMPUS_OFFSET_SECONDS = 7 * 3600L
private const val SECONDS_PER_DAY = 86_400L

data class CampusDateTime(
    val year: Int,
    val month: Int,
    val day: Int,
    val hour: Int,
    val minute: Int,
)

// which campus day it is, counted from 1970-01-01
fun campusDayOf(instant: Instant): Long = (instant.epochSeconds + CAMPUS_OFFSET_SECONDS).floorDiv(SECONDS_PER_DAY)

// how many campus days lie between the two instants (later minus earlier)
fun campusDaysBetween(
    earlier: Instant,
    later: Instant,
): Long = campusDayOf(later) - campusDayOf(earlier)

fun campusDateTimeOf(instant: Instant): CampusDateTime {
    val seconds = instant.epochSeconds + CAMPUS_OFFSET_SECONDS
    val days = seconds.floorDiv(SECONDS_PER_DAY)
    val secondOfDay = seconds.mod(SECONDS_PER_DAY)
    // days since 1970-01-01 to a civil date (Howard Hinnant's algorithm)
    val z = days + 719_468
    val era = z.floorDiv(146_097)
    val dayOfEra = z - era * 146_097
    val yearOfEra = (dayOfEra - dayOfEra / 1460 + dayOfEra / 36_524 - dayOfEra / 146_096) / 365
    val dayOfYear = dayOfEra - (365 * yearOfEra + yearOfEra / 4 - yearOfEra / 100)
    val monthIndex = (5 * dayOfYear + 2) / 153
    val day = dayOfYear - (153 * monthIndex + 2) / 5 + 1
    val month = if (monthIndex < 10) monthIndex + 3 else monthIndex - 9
    val year = yearOfEra + era * 400 + if (month <= 2) 1 else 0

    return CampusDateTime(year.toInt(), month.toInt(), day.toInt(), (secondOfDay / 3600).toInt(), (secondOfDay % 3600 / 60).toInt())
}
