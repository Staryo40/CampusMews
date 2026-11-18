package com.staryo.catgo.feature.map.api

import com.staryo.catgo.protocol.response.MapData
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class MapApi(private val client: HttpClient) {
    suspend fun map(): MapData = client.get("api/map").body()
}
