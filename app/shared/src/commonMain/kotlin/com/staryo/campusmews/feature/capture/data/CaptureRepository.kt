package com.staryo.campusmews.feature.capture.data

import com.staryo.campusmews.feature.capture.api.CaptureApi
import com.staryo.campusmews.feature.map.api.MapApi
import com.staryo.campusmews.model.capture.CaptureSummary
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.CampusBoundary
import kotlin.uuid.Uuid

class CaptureRepository(
    private val captureApi: CaptureApi,
    private val mapApi: MapApi,
) {
    suspend fun upload(photo: ByteArray, location: GeoLocation, uploadId: Uuid): CaptureSummary = captureApi.upload(photo, location, uploadId)

    suspend fun summary(id: Uuid): CaptureSummary = captureApi.summary(id)

    suspend fun delete(id: Uuid) = captureApi.delete(id)

    suspend fun boundary(): CampusBoundary = mapApi.map().boundary
}
