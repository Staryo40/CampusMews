package com.staryo.catgo.feature.capture.service

import com.staryo.catgo.storage.ImageStore

internal class FakeImageStore : ImageStore {
    val saved = mutableMapOf<String, ByteArray>()
    val deleted = mutableListOf<String>()

    override fun save(imageKey: String, bytes: ByteArray) {
        saved[imageKey] = bytes
    }

    override fun delete(imageKey: String) {
        deleted += imageKey
        saved.remove(imageKey)
    }
}
