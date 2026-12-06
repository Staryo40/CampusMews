package com.staryo.campusmews.feature.capture.service

import com.staryo.campusmews.storage.ImageStore

internal class FakeImageStore : ImageStore {
    val saved = mutableMapOf<String, ByteArray>()
    val deleted = mutableListOf<String>()
    val photos: List<String> get() = saved.keys.filterNot { it.startsWith("thumbs/") }
    val deletedPhotos: List<String> get() = deleted.filterNot { it.startsWith("thumbs/") }

    override fun save(
        imageKey: String,
        bytes: ByteArray,
    ) {
        saved[imageKey] = bytes
    }

    override fun delete(imageKey: String) {
        deleted += imageKey
        saved.remove(imageKey)
    }

    override fun load(imageKey: String): ByteArray? = saved[imageKey]
}
