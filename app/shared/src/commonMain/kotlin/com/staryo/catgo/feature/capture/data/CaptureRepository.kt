package com.staryo.catgo.feature.capture.data

import com.staryo.catgo.feature.capture.api.CaptureApi
import com.staryo.catgo.feature.map.api.MapApi
import com.staryo.catgo.model.capture.CaptureSummary
import com.staryo.catgo.model.common.GeoLocation
import com.staryo.catgo.model.map.CampusBoundary
import kotlin.uuid.Uuid

class CaptureRepository(
    private val captureApi: CaptureApi,
    private val mapApi: MapApi,
) {
    suspend fun upload(photo: ByteArray, location: GeoLocation): CaptureSummary = captureApi.upload(photo, location)

    suspend fun summary(id: Uuid): CaptureSummary = captureApi.summary(id)

    suspend fun boundary(): CampusBoundary = mapApi.map().boundary
}
