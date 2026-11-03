package com.staryo.catgo.model.cat

import com.staryo.catgo.model.common.Box
import kotlinx.serialization.Serializable
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Serializable
data class CatPhoto(val captureId: Uuid, val imageUrl: String, val box: Box, val takenAt: Instant)
