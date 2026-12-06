package com.staryo.campusmews.model.map

import com.staryo.campusmews.model.common.GeoLocation
import kotlinx.serialization.Serializable

@Serializable
data class CampusEntrance(
    val name: String,
    val location: GeoLocation,
)

object CampusEntrances {
    // ITB Ganesha's entrances, placed and named by hand (pass 8c)
    val Default =
        listOf(
            CampusEntrance("Gerbang SBM", GeoLocation(-6.887863, 107.609351)),
            CampusEntrance("Gerbang Utara", GeoLocation(-6.887783, 107.610325)),
            CampusEntrance("Gerbang Darurat", GeoLocation(-6.887456, 107.611377)),
            CampusEntrance("Gerbang Barat", GeoLocation(-6.888801, 107.608177)),
            CampusEntrance("Gerbang Parkir Sipil", GeoLocation(-6.893574, 107.608782)),
            CampusEntrance("Gerbang Motor Selatan", GeoLocation(-6.893241, 107.609938)),
            CampusEntrance("Gerbang Parkir SR", GeoLocation(-6.893470, 107.611825)),
            CampusEntrance("Gerbang Selatan", GeoLocation(-6.893029, 107.610423)),
        )
}
