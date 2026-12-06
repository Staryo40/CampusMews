package com.staryo.campusmews.feature.map.api

import com.staryo.campusmews.protocol.response.MapData
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class MapApi(
    private val client: HttpClient,
) {
    suspend fun map(): MapData = client.get("api/map").body()
}
