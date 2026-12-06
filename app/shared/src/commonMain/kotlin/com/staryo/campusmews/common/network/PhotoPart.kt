package com.staryo.campusmews.common.network

import io.ktor.client.request.forms.formData
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.content.PartData

private const val PHOTO_PART = "photo"

// the server only reads a part as a photo when it has a file name
fun photoPart(photo: ByteArray): PartData =
    formData {
        append(
            PHOTO_PART,
            photo,
            Headers.build {
                append(HttpHeaders.ContentType, ContentType.Image.JPEG.toString())
                append(HttpHeaders.ContentDisposition, "filename=\"photo.jpg\"")
            },
        )
    }.single()
