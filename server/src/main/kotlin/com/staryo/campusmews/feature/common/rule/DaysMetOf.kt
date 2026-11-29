package com.staryo.campusmews.feature.common.rule

import kotlin.time.Instant

fun daysMetOf(photoTimes: List<Instant>): Int = if (photoTimes.isEmpty()) 0 else timesMetOf(photoTimes, photoTimes.max()).days
