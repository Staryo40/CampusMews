package com.staryo.campusmews.feature.collection.api

import com.staryo.campusmews.model.capture.CaptureHistoryEntry
import com.staryo.campusmews.model.cat.CatSummary
import com.staryo.campusmews.model.player.PlayerStats
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class CollectionApi(
    private val client: HttpClient,
) {
    suspend fun personalCollection(): List<CatSummary> = client.get("api/me/collection").body()

    suspend fun stats(): PlayerStats = client.get("api/me/stats").body()

    suspend fun history(): List<CaptureHistoryEntry> = client.get("api/me/captures").body()
}
