package com.staryo.campusmews.model.cat

import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.model.common.GeoLocation
import kotlinx.serialization.Serializable
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Serializable
data class CatSummary(
    val id: Uuid,
    val displayName: String,
    val coverUrl: String,
    // the cat's own box in the cover photo, in its pixels
    val coverBox: Box,
    val zoneNames: List<String>,
    val lastSeenAt: Instant,
    val pin: GeoLocation,
    val caughtByMe: Boolean?,
    val timesMet: Int?,
    // false for a new cat only you have seen so far (no name label yet)
    val confirmed: Boolean,
    val coverThumbUrl: String? = null,
)
