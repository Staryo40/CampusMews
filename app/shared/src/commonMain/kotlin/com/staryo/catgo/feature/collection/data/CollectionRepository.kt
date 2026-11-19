package com.staryo.catgo.feature.collection.data

import com.staryo.catgo.feature.cat.api.CatApi
import com.staryo.catgo.feature.collection.api.CollectionApi
import com.staryo.catgo.model.capture.CaptureHistoryEntry
import com.staryo.catgo.model.cat.CatSummary

class CollectionRepository(
    private val catApi: CatApi,
    private val collectionApi: CollectionApi,
) {
    suspend fun cats(): List<CatSummary> = catApi.summaries()

    suspend fun history(): List<CaptureHistoryEntry> = collectionApi.history()
}
