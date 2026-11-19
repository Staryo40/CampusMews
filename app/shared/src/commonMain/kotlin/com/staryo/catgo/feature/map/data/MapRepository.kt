package com.staryo.catgo.feature.map.data

import com.staryo.catgo.feature.cat.api.CatApi
import com.staryo.catgo.feature.map.api.MapApi
import com.staryo.catgo.model.cat.CatDetail
import com.staryo.catgo.model.cat.CatSummary
import com.staryo.catgo.protocol.response.MapData
import kotlin.uuid.Uuid

class MapRepository(
    private val mapApi: MapApi,
    private val catApi: CatApi,
) {
    suspend fun mapData(): MapData = mapApi.map()
    suspend fun cats(): List<CatSummary> = catApi.summaries()
    suspend fun detail(id: Uuid): CatDetail = catApi.detail(id)
}
