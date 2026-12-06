package com.staryo.campusmews.feature.cat.data

import com.staryo.campusmews.feature.cat.api.CatApi
import com.staryo.campusmews.model.cat.CatDetail
import kotlin.uuid.Uuid

class CatRepository(
    private val catApi: CatApi,
) {
    suspend fun detail(id: Uuid): CatDetail = catApi.detail(id)
}
