package com.staryo.campusmews.feature.capture.data

import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.feature.account.api.AccountApi
import com.staryo.campusmews.feature.capture.api.CaptureApi
import com.staryo.campusmews.feature.map.api.MapApi
import com.staryo.campusmews.model.capture.CaptureSummary
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.protocol.error.ErrorCode
import com.staryo.campusmews.protocol.response.MapData
import kotlin.uuid.Uuid

class CaptureRepository(
    private val captureApi: CaptureApi,
    private val mapApi: MapApi,
    private val accountApi: AccountApi,
) {
    suspend fun upload(
        photo: ByteArray,
        location: GeoLocation,
        uploadId: Uuid,
    ): CaptureSummary = captureApi.upload(photo, location, uploadId)

    suspend fun summary(id: Uuid): CaptureSummary = captureApi.summary(id)

    suspend fun delete(id: Uuid) {
        try {
            captureApi.delete(id)
        } catch (e: ApiException) {
            // already gone: an earlier try worked and only its reply was lost
            if (e.code != ErrorCode.NOT_FOUND) throw e
        }
    }

    suspend fun map(): MapData = mapApi.map()

    suspend fun demoPhotosOn(): Boolean = accountApi.authOptions().mock
}
