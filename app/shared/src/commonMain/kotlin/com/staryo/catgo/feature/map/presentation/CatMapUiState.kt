package com.staryo.catgo.feature.map.presentation

import com.staryo.catgo.common.network.Failure
import com.staryo.catgo.model.cat.CatDetail
import com.staryo.catgo.model.common.GeoLocation
import com.staryo.catgo.protocol.response.MapData
import kotlin.uuid.Uuid

data class CatMapUiState(
    val map: MapData? = null,
    val detail: CatDetail? = null,
    val showZones: Boolean = true,
    val selectedPhoto: Uuid? = null,
    val playerLocation: GeoLocation? = null,
    val loading: Boolean = false,
    val failure: Failure? = null,
)
