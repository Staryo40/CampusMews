package com.staryo.campusmews.feature.account.repository

import kotlin.time.Instant
import kotlin.uuid.Uuid

data class UserRow(
    val id: Uuid,
    val username: String?,
    val avatarKey: String?,
    val createdAt: Instant,
)
