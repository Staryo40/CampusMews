package com.staryo.campusmews.feature.capture.api

import com.staryo.campusmews.common.network.photoPart
import com.staryo.campusmews.model.capture.CaptureSummary
import com.staryo.campusmews.model.common.GeoLocation
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import kotlin.uuid.Uuid

class CaptureApi(
    private val client: HttpClient,
) {
    suspend fun upload(
        photo: ByteArray,
        location: GeoLocation,
        uploadId: Uuid,
    ): CaptureSummary =
        client
            .submitFormWithBinaryData(
                url = "api/captures",
                formData =
                    formData {
                        append("lat", location.lat.toString())
                        append("lon", location.lon.toString())
                        append("uploadId", uploadId.toString())
                    } + photoPart(photo),
            ).body()

    suspend fun summary(id: Uuid): CaptureSummary = client.get("api/captures/$id").body()

    suspend fun delete(id: Uuid) {
        client.delete("api/me/captures/$id")
    }
}
