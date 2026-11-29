package com.staryo.campusmews.db

import com.staryo.campusmews.config.DatabaseConfig
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.junit.Assume.assumeTrue
import org.testcontainers.DockerClientFactory
import org.testcontainers.postgresql.PostgreSQLContainer
import org.testcontainers.utility.DockerImageName

// One throwaway Postgres per test run, shared by every database test. Tests skip when Docker is missing
internal object TestDatabase {
    private val database: Database by lazy {
        val image = DockerImageName.parse("pgvector/pgvector:pg17").asCompatibleSubstituteFor("postgres")
        val container = PostgreSQLContainer(image).also { it.start() }
        connectDatabase(DatabaseConfig(container.jdbcUrl, container.username, container.password))
    }

    fun fresh(): Database {
        assumeTrue(DockerClientFactory.instance().isDockerAvailable)
        transaction(database) {
            exec("TRUNCATE users, oauth_accounts, captures, cat_profiles, detections, embeddings, zones RESTART IDENTITY CASCADE")
        }
        return database
    }
}
