package com.staryo.campusmews.common.zone

import com.staryo.campusmews.model.cat.CatSummary
import com.staryo.campusmews.model.map.Zone

// one zone in the Zones sheet, with how many of the shown cats are usually around it
data class ZoneRow(
    val name: String,
    val cats: Int,
)

// the zones of one pass-6 band (1 = south … 5 = north; null = no band)
data class ZoneGroup(
    val band: Int?,
    val zones: List<ZoneRow>,
)

// the cats usually around any of the ticked zones; nothing ticked keeps them all
fun catsInZones(
    cats: List<CatSummary>,
    ticked: Set<String>,
): List<CatSummary> = if (ticked.isEmpty()) cats else cats.filter { cat -> cat.zoneNames.any { it in ticked } }

// bands south to north, then zones with the most cats first, then by name; a search keeps matching zones only
fun zoneGroupsOf(
    zones: List<Zone>,
    cats: List<CatSummary>,
    search: String = "",
): List<ZoneGroup> {
    val counts = cats.flatMap { it.zoneNames.distinct() }.groupingBy { it }.eachCount()
    val query = search.trim()

    return zones
        .filter { query.isEmpty() || it.name.contains(query, ignoreCase = true) }
        .groupBy { it.band }
        .toList()
        .sortedWith(compareBy(nullsLast()) { it.first })
        .map { (band, inBand) ->
            ZoneGroup(
                band,
                inBand
                    .map { ZoneRow(it.name, counts[it.name] ?: 0) }
                    .sortedWith(compareByDescending<ZoneRow> { it.cats }.thenBy { it.name }),
            )
        }
}
