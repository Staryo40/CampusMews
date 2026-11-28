package com.staryo.campusmews.feature.admin.service

import com.staryo.campusmews.feature.admin.repository.AdminPhotoRow
import com.staryo.campusmews.feature.cat.repository.ProfileRow
import com.staryo.campusmews.feature.cat.rule.displayName
import com.staryo.campusmews.feature.cat.rule.placeholderNumbers
import com.staryo.campusmews.model.cat.CatSighting
import com.staryo.campusmews.model.map.Zone
import com.staryo.campusmews.rule.geo.catPlaceholderZone
import kotlin.uuid.Uuid

internal fun adminNames(profiles: List<ProfileRow>, photos: List<AdminPhotoRow>, zones: List<Zone>): Map<Uuid, String> {
    val numbers = placeholderNumbers(profiles)
    val sightings = photos.groupBy({ it.profileId }, { CatSighting(it.location, it.takenAt) })
    
    return profiles.associate {
        it.id to displayName(it.name, numbers.getValue(it.id), catPlaceholderZone(sightings[it.id].orEmpty(), zones))
    }
}
