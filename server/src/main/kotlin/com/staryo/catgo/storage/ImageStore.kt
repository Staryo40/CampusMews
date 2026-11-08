package com.staryo.catgo.storage

interface ImageStore {
    fun save(imageKey: String, bytes: ByteArray)

    fun delete(imageKey: String)
}
