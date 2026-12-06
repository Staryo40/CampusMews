package com.staryo.campusmews.feature.capture

import com.staryo.campusmews.feature.cat.api.sampleCat
import com.staryo.campusmews.model.capture.CaptureSummary
import com.staryo.campusmews.model.capture.CatReveal
import com.staryo.campusmews.model.capture.RevealTier
import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.model.common.GeoLocation
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal val sampleCaptureId = Uuid.parse("1b4e28ba-2fa1-11d2-883f-0016d3cca427")

internal val sampleFirstMet: Instant = Instant.parse("2026-11-02T04:00:00Z")

internal val mainReveal = CatReveal(Box(10, 20, 300, 400), RevealTier.MATCHED, sampleCat(caughtByMe = true), 1, false, sampleFirstMet, null)

internal val suspectedReveal =
    CatReveal(
        Box(320, 20, 600, 400),
        RevealTier.SUSPECTED,
        sampleCat(caughtByMe = true).copy(id = Uuid.parse("9b2e4c1a-7d3f-4e8a-b6c5-1f0a2d3e4b5c"), displayName = "Belang"),
        1,
        false,
        sampleFirstMet,
        null,
    )

internal val newReveal =
    CatReveal(
        Box(620, 20, 900, 400),
        RevealTier.NEW,
        sampleCat(caughtByMe = true).copy(id = Uuid.parse("c7d8e9f0-1a2b-4c3d-8e4f-5a6b7c8d9e0f"), displayName = "Orange cat of Labtek V"),
        1,
        false,
        sampleFirstMet,
        null,
    )

internal fun sampleSummary(others: List<CatReveal> = listOf(suspectedReveal, newReveal)) =
    CaptureSummary(
        captureId = sampleCaptureId,
        imageUrl = "http://server.test/images/captures/b.jpg",
        takenAt = Instant.parse("2026-11-02T04:00:00Z"),
        location = GeoLocation(-6.8908, 107.6105),
        locationName = "Labtek V",
        main = mainReveal,
        others = others,
    )
