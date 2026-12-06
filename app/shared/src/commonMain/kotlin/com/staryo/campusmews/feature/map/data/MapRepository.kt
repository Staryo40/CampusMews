package com.staryo.campusmews.feature.map.data

import com.staryo.campusmews.feature.cat.api.CatApi
import com.staryo.campusmews.feature.map.api.MapApi
import com.staryo.campusmews.model.cat.CatDetail
import com.staryo.campusmews.model.cat.CatSummary
import com.staryo.campusmews.protocol.response.MapData
import kotlin.uuid.Uuid

class MapRepository(
    private val mapApi: MapApi,
    private val catApi: CatApi,
) {
    suspend fun mapData(): MapData = mapApi.map()

    suspend fun cats(): List<CatSummary> = catApi.summaries()

    suspend fun detail(id: Uuid): CatDetail = catApi.detail(id)
}
