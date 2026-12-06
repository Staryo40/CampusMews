package com.staryo.campusmews.feature.account

import com.staryo.campusmews.model.capture.CaptureHistoryEntry
import com.staryo.campusmews.model.capture.RevealTier
import com.staryo.campusmews.model.common.Box
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal fun sampleEntry(
    n: Int,
    takenAt: String,
    vararg cats: Uuid,
) = CaptureHistoryEntry(
    captureId = Uuid.fromLongs(1, n.toLong()),
    takenAt = Instant.parse(takenAt),
    thumbnailUrl = "http://server.test/images/captures/$n.jpg",
    catCount = cats.size,
    mainCatName = "Gary",
    mainTier = RevealTier.MATCHED,
    mainBox = Box(10, 20, 300, 400),
    locationName = "Labtek V",
    catIds = cats.toList(),
    firstGuess = null,
)
