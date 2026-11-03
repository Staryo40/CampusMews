package com.staryo.catgo.model.capture

import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class CaptureResult(val captureId: Uuid, val reveal: CatReveal, val others: List<CatReveal>)
