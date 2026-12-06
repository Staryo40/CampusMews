package com.staryo.campusmews.feature.cat.api

import com.staryo.campusmews.model.cat.CatSummary
import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.model.common.GeoLocation
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal val sampleCatId = Uuid.parse("6d3a2b9e-2f4c-4b8e-9a51-3c0f7e1d2a44")

internal fun sampleCat(
    caughtByMe: Boolean? = null,
    timesMet: Int? = caughtByMe?.let { if (it) 1 else 0 },
) = CatSummary(
    id = sampleCatId,
    displayName = "Oyen",
    coverUrl = "http://server.test/images/captures/a.jpg",
    coverBox = Box(10, 20, 300, 400),
    zoneNames = listOf("Labtek V"),
    lastSeenAt = Instant.parse("2026-11-01T03:00:00Z"),
    pin = GeoLocation(-6.8905, 107.6105),
    caughtByMe = caughtByMe,
    timesMet = timesMet,
    confirmed = true,
)
