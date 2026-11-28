package com.staryo.campusmews.storage

interface ImageStore {
    fun save(imageKey: String, bytes: ByteArray)

    fun delete(imageKey: String)
}
