package com.staryo.campusmews.config

data class AppVersionConfig(
    val minimum: Int,
) {
    companion object {
        // 1 is the first app version, so nothing is refused until MIN_APP_VERSION is raised
        fun fromEnvironment(): AppVersionConfig =
            AppVersionConfig(
                minimum = System.getenv("MIN_APP_VERSION")?.trim()?.toIntOrNull() ?: 1,
            )
    }
}
