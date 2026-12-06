package com.staryo.campusmews.feature.capture

import com.staryo.campusmews.shell.Route
import kotlin.uuid.Uuid

// where the summary was opened from: right after the reveal it's fresh, otherwise a recap
enum class SummaryFrom { Reveal, History, Camera }

data class CaptureRoute(
    val captureId: Uuid,
    val from: SummaryFrom,
) : Route
