package com.staryo.campusmews.feature.capture.rule.identify.mock

import com.staryo.campusmews.feature.common.rule.TestImages.image
import com.staryo.campusmews.feature.common.rule.TestImages.jpeg
import com.staryo.campusmews.model.common.Box
import java.security.MessageDigest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class MockIdentifierTest {
    private val photo = jpeg(image(40, 30) { _, _ -> 0x808080 })
    private val known = MockCat(Box(5, 5, 20, 20), floatArrayOf(1f, 0f, 0f))

    private fun sha256(bytes: ByteArray) = MessageDigest.getInstance("SHA-256").digest(bytes).toHexString()

    @Test
    fun aKnownPhotoGivesItsOwnCats() {
        val identifier = MockIdentifier(3, knownPhotos = mapOf(sha256(photo) to listOf(known, known)))
        val cats = identifier.identify(photo)
        
        assertEquals(listOf(Box(5, 5, 20, 20), Box(5, 5, 20, 20)), cats.map { it.box })
        assertContentEquals(floatArrayOf(1f, 0f, 0f), cats.first().embedding)
    }

    @Test
    fun anyOtherPhotoIsOneCatFillingThePhoto() {
        val identifier = MockIdentifier(3, knownPhotos = mapOf("not-this-photo" to listOf(known)))
        
        assertEquals(Box(0, 0, 40, 30), identifier.identify(photo).single().box)
    }
}
