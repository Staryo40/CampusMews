package com.staryo.campusmews.feature.admin.route

import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.db.TestRows
import com.staryo.campusmews.enums.DetectionIdentityState.WILD
import com.staryo.campusmews.feature.admin.AdminRows
import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.capture.service.FakeImageStore
import com.staryo.campusmews.feature.cat.repository.CatRepository
import com.staryo.campusmews.feature.common.route.assertError
import com.staryo.campusmews.module
import com.staryo.campusmews.plugin.TestServer
import com.staryo.campusmews.protocol.error.ErrorCode
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.delete
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class RemovalRoutesTest {
    private val captures = CaptureRepository()
    private val cats = CatRepository()

    private lateinit var database: Database
    private lateinit var rows: AdminRows
    private lateinit var images: FakeImageStore
    private lateinit var staryo: Uuid
    private lateinit var randy: Uuid

    @BeforeTest
    fun setUp() {
        database = TestDatabase.fresh()
        rows = AdminRows(database)
        images = FakeImageStore()
        val users = TestRows(database)
        staryo = users.user("Staryo")
        randy = users.user("Randy")
    }

    @Test
    fun removingTheLastPhotoDeletesTheCaptureItsImageAndTheCat() =
        testApplication {
            application { module(TestServer.modules(database, admins = setOf(staryo), images = images)) }
            val cat = rows.profile()
            val photo = rows.photo(cat, WILD)
            val imageKey = transaction(database) { captures.capture(photo.captureId)!!.imageKey }

            val response =
                client.delete(
                    "/api/admin/detections/${photo.detectionId}",
                ) { bearerAuth(TestServer.tokens.issueAccessToken(staryo)) }

            assertEquals(HttpStatusCode.NoContent, response.status)
            assertNull(transaction(database) { captures.capture(photo.captureId) })
            assertNull(transaction(database) { cats.profile(cat) })
            assertEquals(listOf(imageKey), images.deletedPhotos)
        }

    @Test
    fun captureWithAnotherCatIsKept() =
        testApplication {
            application { module(TestServer.modules(database, admins = setOf(staryo), images = images)) }
            val gary = rows.profile("Gary")
            val shared = rows.photo(gary)
            val wrong = rows.photo(rows.profile(), WILD, captureId = shared.captureId)

            val response =
                client.delete(
                    "/api/admin/detections/${wrong.detectionId}",
                ) { bearerAuth(TestServer.tokens.issueAccessToken(staryo)) }

            assertEquals(HttpStatusCode.NoContent, response.status)
            assertNotNull(transaction(database) { captures.capture(shared.captureId) })
            assertEquals(emptyList(), images.deleted)
        }

    @Test
    fun unknownDetectionIsNotFound() =
        testApplication {
            application { module(TestServer.modules(database, admins = setOf(staryo), images = images)) }

            val response =
                client.delete(
                    "/api/admin/detections/${Uuid.random()}",
                ) { bearerAuth(TestServer.tokens.issueAccessToken(staryo)) }

            assertError(HttpStatusCode.NotFound, ErrorCode.NOT_FOUND, response)
        }

    @Test
    fun playerIsAdminOnly() =
        testApplication {
            application { module(TestServer.modules(database, admins = setOf(staryo), images = images)) }
            val photo = rows.photo(rows.profile(), WILD)

            val response =
                client.delete(
                    "/api/admin/detections/${photo.detectionId}",
                ) { bearerAuth(TestServer.tokens.issueAccessToken(randy)) }

            assertError(HttpStatusCode.Forbidden, ErrorCode.ADMIN_ONLY, response)
            assertNotNull(transaction(database) { captures.capture(photo.captureId) })
        }
}
