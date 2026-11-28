package com.staryo.campusmews.feature.common.route

import com.staryo.campusmews.feature.common.rule.image.ImageRejected
import com.staryo.campusmews.protocol.error.ErrorCode
import io.ktor.http.content.PartData
import io.ktor.http.content.forEachPart
import io.ktor.server.application.ApplicationCall
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.request.contentLength
import io.ktor.server.request.receiveMultipart
import io.ktor.utils.io.readRemaining
import kotlinx.io.readByteArray

private const val PHOTO_PART = "photo"
private const val PHOTO_LIMIT_BYTES = 15L * 1024 * 1024
private const val FORM_OVERHEAD_BYTES = 64L * 1024

suspend fun receivePhotoForm(call: ApplicationCall): PhotoForm {
    val length = call.request.contentLength()
    if (length != null && length > PHOTO_LIMIT_BYTES + FORM_OVERHEAD_BYTES) throw ImageRejected(ErrorCode.PHOTO_TOO_LARGE)
    
    var photo: ByteArray? = null
    val fields = mutableMapOf<String, String>()
    call.receiveMultipart(formFieldLimit = PHOTO_LIMIT_BYTES).forEachPart { part ->
        when {
            part is PartData.FileItem && part.name == PHOTO_PART -> photo = part.provider().readRemaining().readByteArray()
            part is PartData.FormItem && part.name != null -> fields[part.name!!] = part.value
        }
        part.dispose()
    }

    return PhotoForm(photo ?: throw BadRequestException("Missing $PHOTO_PART part"), fields)
}
