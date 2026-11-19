package com.staryo.catgo.feature.cat.data

import com.staryo.catgo.feature.cat.api.CatApi
import com.staryo.catgo.model.cat.CatDetail
import kotlin.uuid.Uuid

class CatRepository(private val catApi: CatApi) {
    suspend fun detail(id: Uuid): CatDetail = catApi.detail(id)
}
