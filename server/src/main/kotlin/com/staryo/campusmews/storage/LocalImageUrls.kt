package com.staryo.campusmews.storage

class LocalImageUrls(
    private val baseUrl: String,
) : ImageUrls {
    override fun urlFor(imageKey: String): String = "$baseUrl/images/$imageKey"
}
