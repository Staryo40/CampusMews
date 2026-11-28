package com.staryo.campusmews.feature.map.presentation

import com.staryo.campusmews.common.network.Failure
import com.staryo.campusmews.model.cat.CatDetail
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.protocol.response.MapData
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
