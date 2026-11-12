package com.staryo.catgo.plugin

import com.staryo.catgo.db.TestDatabase
import com.staryo.catgo.db.TestRows
import com.staryo.catgo.feature.capture.rule.identify.IdentifiedCat
import com.staryo.catgo.feature.capture.service.FakeIdentifier
import com.staryo.catgo.feature.common.route.assertError
import com.staryo.catgo.feature.common.route.photoForm
import com.staryo.catgo.feature.common.rule.TestImages
import com.staryo.catgo.model.capture.CaptureSummary
import com.staryo.catgo.model.common.Box
import com.staryo.catgo.module
import com.staryo.catgo.protocol.ApiJson
import com.staryo.catgo.protocol.error.ErrorCode
import com.staryo.catgo.storage.LocalImageStore
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.readRawBytes
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import org.jetbrains.exposed.v1.jdbc.Database
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.readBytes
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class LocalImagesTest {
    private lateinit var database: Database
    private lateinit var imageDir: Path
    private lateinit var staryo: Uuid

    @BeforeTest
    fun setUp() {
        database = TestDatabase.fresh()
        imageDir = Files.createTempDirectory("catgo-images")
        staryo = TestRows(database).user("Staryo")
    }

    @Test
    fun uploadedCaptureIsServedAtItsUrl() = testApplication {
        val identifier = FakeIdentifier()
        identifier.cats = listOf(IdentifiedCat(Box(5, 5, 30, 25), 15, 0.9f, floatArrayOf(1f, 0f, 0f), "test"))
        application { module(TestServer.modules(database, identifier = identifier, images = LocalImageStore(imageDir), imageDir = imageDir)) }
        val upload = client.post("/api/captures") {
            bearerAuth(TestServer.tokens.issueAccessToken(staryo))
            setBody(photoForm("photo", TestImages.jpeg(TestImages.image(40, 30) { _, _ -> 0x808080 }), mapOf("lat" to "-6.8908", "lon" to "107.6105")))
        }
        val imageUrl = ApiJson.decodeFromString<CaptureSummary>(upload.bodyAsText()).imageUrl
        
        val response = client.get(imageUrl.removePrefix("http://test"))
        
        assertEquals(HttpStatusCode.OK, response.status)
        assertContentEquals(imageDir.resolve(imageUrl.substringAfter("/images/")).readBytes(), response.readRawBytes())
    }

    @Test
    fun unknownImageIsNotFound() = testApplication {
        application { module(TestServer.modules(database, imageDir = imageDir)) }
        
        assertError(HttpStatusCode.NotFound, ErrorCode.NOT_FOUND, client.get("/images/captures/missing.jpg"))
    }
}
