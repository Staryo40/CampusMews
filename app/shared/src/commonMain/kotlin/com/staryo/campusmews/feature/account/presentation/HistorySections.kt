package com.staryo.campusmews.feature.account.presentation

import com.staryo.campusmews.common.time.campusDateTimeOf
import com.staryo.campusmews.common.time.campusDayOf
import com.staryo.campusmews.model.capture.CaptureHistoryEntry
import com.staryo.campusmews.model.cat.CatSummary
import kotlin.time.Instant

// day 0 (1970-01-01) was a Thursday, three days after its Monday
private const val THURSDAY_OFFSET = 3
private const val DAYS_PER_WEEK = 7

sealed interface HistoryHeader {
    data object Today : HistoryHeader

    data object ThisWeek : HistoryHeader

    // year is null for the current one
    data class Month(
        val month: Int,
        val year: Int?,
    ) : HistoryHeader
}

data class HistorySection(
    val header: HistoryHeader,
    val entries: List<CaptureHistoryEntry>,
)

// one of your cats, with how many of your photos it's in
data class PhotoCat(
    val cat: CatSummary,
    val photos: Int,
)

// newest first: today, the rest of this week (from Monday, like the stats), then month by month
fun historySectionsOf(
    history: List<CaptureHistoryEntry>,
    now: Instant,
): List<HistorySection> =
    history
        .sortedByDescending { it.takenAt }
        .groupBy { headerOf(it.takenAt, now) }
        .map { (header, entries) -> HistorySection(header, entries) }

// most photos first; cats no longer in your collection are left out
fun photoCatsOf(
    history: List<CaptureHistoryEntry>,
    cats: List<CatSummary>,
): List<PhotoCat> {
    val counts = history.flatMap { it.catIds.distinct() }.groupingBy { it }.eachCount()

    return cats
        .mapNotNull { cat -> counts[cat.id]?.let { PhotoCat(cat, it) } }
        .sortedWith(compareByDescending<PhotoCat> { it.photos }.thenBy { it.cat.displayName.lowercase() })
}

private fun headerOf(
    takenAt: Instant,
    now: Instant,
): HistoryHeader {
    val day = campusDayOf(takenAt)
    val today = campusDayOf(now)
    val monday = today - (today + THURSDAY_OFFSET).mod(DAYS_PER_WEEK)
    val date = campusDateTimeOf(takenAt)

    return when {
        day >= today -> HistoryHeader.Today
        day >= monday -> HistoryHeader.ThisWeek
        else -> HistoryHeader.Month(date.month, date.year.takeIf { it != campusDateTimeOf(now).year })
    }
}
