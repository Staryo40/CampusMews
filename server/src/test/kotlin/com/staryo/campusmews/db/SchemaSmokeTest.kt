package com.staryo.campusmews.db

import com.staryo.campusmews.config.DatabaseConfig
import com.staryo.campusmews.db.table.Captures
import com.staryo.campusmews.db.table.CatProfiles
import com.staryo.campusmews.db.table.Detections
import com.staryo.campusmews.db.table.Embeddings
import com.staryo.campusmews.db.table.OauthAccounts
import com.staryo.campusmews.db.table.Users
import com.staryo.campusmews.db.table.Zones
import com.staryo.campusmews.enums.DetectionIdentityState
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.insertReturning
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.junit.AfterClass
import org.junit.Assume.assumeTrue
import org.junit.BeforeClass
import org.testcontainers.DockerClientFactory
import org.testcontainers.postgresql.PostgreSQLContainer
import org.testcontainers.utility.DockerImageName
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse

// Throwaway Postgres in Docker test, will be skipped when Docker isn't available
class SchemaSmokeTest {
    companion object {
        private var container: PostgreSQLContainer? = null
        private lateinit var database: Database

        @BeforeClass
        @JvmStatic
        fun startDatabase() {
            assumeTrue(DockerClientFactory.instance().isDockerAvailable)
            val image = DockerImageName.parse("pgvector/pgvector:pg17").asCompatibleSubstituteFor("postgres")
            container = PostgreSQLContainer(image).also { it.start() }
            database = connectDatabase(DatabaseConfig(container!!.jdbcUrl, container!!.username, container!!.password))
        }

        @AfterClass
        @JvmStatic
        fun stopDatabase() {
            container?.stop()
        }
    }

    @Test
    fun everyTableAcceptsAndReturnsARow() {
        val vector = FloatArray(1024) { it / 1024f }
        val shape = Json.parseToJsonElement("""{"type":"Polygon","coordinates":[[[0,0],[1,0],[1,1],[0,0]]]}""")

        transaction(database) {
            val userId = Users.insertReturning(listOf(Users.id)) { it[username] = "gary_fan" }.single()[Users.id]
            OauthAccounts.insert {
                it[OauthAccounts.userId] = userId
                it[provider] = "google"
                it[providerAccountId] = "1234567890"
            }
            val captureId =
                Captures
                    .insertReturning(listOf(Captures.id)) {
                        it[shooterId] = userId
                        it[imageKey] = "captures/a.jpg"
                        it[lat] = -6.8915
                        it[lon] = 107.6107
                    }.single()[Captures.id]
            val profileId = CatProfiles.insertReturning(listOf(CatProfiles.id)) { it[coverCaptureId] = captureId }.single()[CatProfiles.id]
            val detectionId =
                Detections
                    .insertReturning(listOf(Detections.id)) {
                        it[Detections.captureId] = captureId
                        it[boxX1] = 10
                        it[boxY1] = 20
                        it[boxX2] = 110
                        it[boxY2] = 220
                        it[Detections.profileId] = profileId
                        it[identityState] = DetectionIdentityState.SUSPECTED
                        it[isRevealed] = true
                        it[revealedProfileId] = profileId
                        it[revealedState] = DetectionIdentityState.SUSPECTED
                    }.single()[Detections.id]

            Embeddings.insert {
                it[Embeddings.detectionId] = detectionId
                it[embeddingVersion] = "test_version"
                it[Embeddings.vector] = vector
            }
            Zones.insert {
                it[name] = "Labtek V"
                it[Zones.shape] = shape
            }

            val user = Users.selectAll().single()
            assertEquals("gary_fan", user[Users.username])
            assertEquals("google", OauthAccounts.selectAll().single()[OauthAccounts.provider])
            assertEquals(-6.8915, Captures.selectAll().single()[Captures.lat])
            assertEquals(captureId, CatProfiles.selectAll().single()[CatProfiles.coverCaptureId])

            val detection = Detections.selectAll().single()
            assertEquals(DetectionIdentityState.SUSPECTED, detection[Detections.identityState])
            assertEquals(220, detection[Detections.boxY2])
            assertContentEquals(vector, Embeddings.selectAll().single()[Embeddings.vector])
            assertEquals(shape, Zones.selectAll().single()[Zones.shape])
            assertFalse(user[Users.createdAt].toString().isEmpty())
        }
    }
}
