package com.staryo.campusmews.feature.map.presentation

import com.staryo.campusmews.common.network.Failure
import com.staryo.campusmews.model.cat.CatDetail
import com.staryo.campusmews.model.cat.CatPhoto
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.protocol.response.MapData
import kotlin.uuid.Uuid

data class CatMapUiState(
    val map: MapData? = null,
    val detail: CatDetail? = null,
    // its own borders switch, off each time a cat's map opens
    val showBorders: Boolean = false,
    val zoneTints: Map<Uuid, Int> = emptyMap(),
    // the sighting whose card is open; none until a dot is tapped, unless the map was opened from a photo
    val selectedPhoto: Uuid? = null,
    val player: GeoLocation? = null,
    val loading: Boolean = false,
    val failure: Failure? = null,
) {
    val sightings: List<CatPhoto> get() = detail?.photos.orEmpty()

    val selected: CatPhoto? get() = sightings.firstOrNull { it.captureId == selectedPhoto }
}
