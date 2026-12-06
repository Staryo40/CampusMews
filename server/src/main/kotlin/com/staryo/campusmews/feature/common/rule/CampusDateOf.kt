package com.staryo.campusmews.feature.common.rule

import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.time.Duration
import kotlin.time.Instant

fun campusDateOf(
    time: Instant,
    utcOffset: Duration = CampusUtcOffset,
): LocalDate =
    java.time.Instant
        .ofEpochSecond(time.epochSeconds)
        .atOffset(ZoneOffset.ofTotalSeconds(utcOffset.inWholeSeconds.toInt()))
        .toLocalDate()
