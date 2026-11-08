package com.staryo.catgo.storage

interface ImageUrls {
    fun urlFor(imageKey: String): String
}
