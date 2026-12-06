package com.staryo.campusmews.config

data class DatabaseConfig(
    val url: String,
    val user: String,
    val password: String,
) {
    companion object {
        fun fromEnvironment(): DatabaseConfig =
            DatabaseConfig(
                url = requireEnv("DATABASE_URL"),
                user = requireEnv("DATABASE_USER"),
                password = requireEnv("DATABASE_PASSWORD"),
            )

        private fun requireEnv(name: String): String =
            System.getenv(name) ?: throw IllegalStateException("Environment variable $name is not set")
    }
}
