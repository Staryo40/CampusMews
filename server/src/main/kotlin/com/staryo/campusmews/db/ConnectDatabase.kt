package com.staryo.campusmews.db

import com.staryo.campusmews.config.DatabaseConfig
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.flywaydb.core.Flyway
import org.jetbrains.exposed.v1.jdbc.Database

fun connectDatabase(config: DatabaseConfig): Database {
    val dataSource =
        HikariDataSource(
            HikariConfig().apply {
                jdbcUrl = config.url
                username = config.user
                password = config.password
            },
        )

    Flyway
        .configure()
        .dataSource(dataSource)
        .load()
        .migrate()

    return Database.connect(dataSource)
}
