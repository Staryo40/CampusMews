package com.staryo.campusmews.config

import kotlin.uuid.Uuid

data class AdminConfig(
    val adminUserIds: Set<Uuid>,
) {
    fun isAdmin(userId: Uuid): Boolean = userId in adminUserIds

    companion object {
        fun fromEnvironment(): AdminConfig =
            AdminConfig(
                adminUserIds =
                    System
                        .getenv("ADMIN_USER_IDS")
                        .orEmpty()
                        .split(",")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .map { Uuid.parse(it) }
                        .toSet(),
            )
    }
}
