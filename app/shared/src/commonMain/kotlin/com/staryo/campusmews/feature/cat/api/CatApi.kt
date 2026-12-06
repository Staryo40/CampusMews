package com.staryo.campusmews.feature.cat.api

import com.staryo.campusmews.model.cat.CatDetail
import com.staryo.campusmews.model.cat.CatSummary
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlin.uuid.Uuid

class CatApi(
    private val client: HttpClient,
) {
    suspend fun summaries(): List<CatSummary> = client.get("api/cats").body()

    suspend fun detail(id: Uuid): CatDetail = client.get("api/cats/$id").body()
}
