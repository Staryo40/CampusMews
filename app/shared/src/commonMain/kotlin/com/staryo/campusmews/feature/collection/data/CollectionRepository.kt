package com.staryo.campusmews.feature.collection.data

import com.staryo.campusmews.feature.cat.api.CatApi
import com.staryo.campusmews.feature.map.api.MapApi
import com.staryo.campusmews.model.cat.CatSummary
import com.staryo.campusmews.model.map.Zone

class CollectionRepository(
    private val catApi: CatApi,
    private val mapApi: MapApi,
) {
    suspend fun cats(): List<CatSummary> = catApi.summaries()

    suspend fun zones(): List<Zone> = mapApi.map().zones
}
