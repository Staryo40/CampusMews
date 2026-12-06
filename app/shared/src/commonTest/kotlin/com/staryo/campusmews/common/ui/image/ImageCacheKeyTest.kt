package com.staryo.campusmews.common.ui.image

import kotlin.test.Test
import kotlin.test.assertEquals

class ImageCacheKeyTest {
    @Test
    fun twoSignedLinksToOnePhotoShareAKey() {
        val first = "https://bucket.example/seed/a.jpg?X-Amz-Date=20261206T175555Z&X-Amz-Signature=one"
        val second = "https://bucket.example/seed/a.jpg?X-Amz-Date=20261207T010101Z&X-Amz-Signature=two"

        assertEquals(imageCacheKey(first), imageCacheKey(second))
        assertEquals("https://bucket.example/seed/a.jpg", imageCacheKey(first))
    }

    @Test
    fun aPlainLinkIsItsOwnKey() {
        assertEquals("http://localhost:8080/images/seed/a.jpg", imageCacheKey("http://localhost:8080/images/seed/a.jpg"))
    }
}
