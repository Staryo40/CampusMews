package com.staryo.campusmews.model.cat

import com.staryo.campusmews.model.common.GeoLocation
import kotlinx.serialization.Serializable
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Serializable
data class CatSummary(
    val id: Uuid,
    val displayName: String,
    val coverUrl: String,
    val zoneNames: List<String>,
    val lastSeenAt: Instant,
    val pin: GeoLocation,
    val caughtByMe: Boolean?,
    val timesMet: Int?,
)
