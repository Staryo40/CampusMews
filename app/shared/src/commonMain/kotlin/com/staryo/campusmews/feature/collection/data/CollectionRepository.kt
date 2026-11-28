package com.staryo.campusmews.feature.collection.data

import com.staryo.campusmews.feature.cat.api.CatApi
import com.staryo.campusmews.feature.collection.api.CollectionApi
import com.staryo.campusmews.model.capture.CaptureHistoryEntry
import com.staryo.campusmews.model.cat.CatSummary

class CollectionRepository(
    private val catApi: CatApi,
    private val collectionApi: CollectionApi,
) {
    suspend fun cats(): List<CatSummary> = catApi.summaries()

    suspend fun history(): List<CaptureHistoryEntry> = collectionApi.history()
}
