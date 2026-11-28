package com.staryo.campusmews.storage

import com.staryo.campusmews.config.R2Config
import java.net.URI
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class R2ImageUrlsTest {
    private val connection = R2Connection(R2Config("account-1", "test-key", "test-secret", "itbcatproject-test"))
    private val urls = R2ImageUrls(connection.presigner, "itbcatproject-test")

    @Test
    fun urlPointsAtTheBucketAndKey() {
        val url = URI.create(urls.urlFor("captures/a.jpg"))
        
        assertEquals("account-1.r2.cloudflarestorage.com", url.host)
        assertEquals("/itbcatproject-test/captures/a.jpg", url.path)
    }

    @Test
    fun urlIsSignedForADay() {
        val query = URI.create(urls.urlFor("captures/a.jpg")).query
        
        assertTrue("X-Amz-Expires=86400" in query)
        assertTrue("X-Amz-Signature=" in query)
        assertTrue("X-Amz-Credential=test-key" in query)
    }
}
