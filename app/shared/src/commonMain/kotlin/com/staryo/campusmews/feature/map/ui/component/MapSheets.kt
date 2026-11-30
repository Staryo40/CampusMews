package com.staryo.campusmews.feature.map.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.map_cluster
import campusmews.app.shared.generated.resources.map_zone_cats
import campusmews.app.shared.generated.resources.map_zone_no_cats
import campusmews.app.shared.generated.resources.map_zone_show_only
import campusmews.app.shared.generated.resources.not_met_yet
import campusmews.app.shared.generated.resources.seen_days_ago
import campusmews.app.shared.generated.resources.seen_on
import campusmews.app.shared.generated.resources.seen_today
import campusmews.app.shared.generated.resources.seen_yesterday
import coil3.compose.rememberAsyncImagePainter
import com.staryo.campusmews.common.ui.component.CampusButton
import com.staryo.campusmews.common.ui.component.CampusSheet
import com.staryo.campusmews.common.ui.component.CatSticker
import com.staryo.campusmews.common.ui.text.dayMonthOf
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.common.ui.theme.catColorOf
import com.staryo.campusmews.feature.cat.presentation.LastSeen
import com.staryo.campusmews.feature.cat.presentation.lastSeenOf
import com.staryo.campusmews.model.cat.CatSummary
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.uuid.Uuid

private val ThumbShape = RoundedCornerShape(12.dp)
private val ThumbPhotoShape = RoundedCornerShape(9.dp)

// cats that share one spot even at the closest zoom: a row each, which opens it like its pin
@Composable
fun ClusterSheet(
    visible: Boolean,
    cats: List<CatSummary>,
    signedIn: Boolean,
    onOpenCat: (Uuid) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = CampusTheme.colors

    CampusSheet(visible, onDismiss, pluralStringResource(Res.plurals.map_cluster, cats.size, cats.size)) {
        Column(
            Modifier
                .weight(1f, fill = false)
                .padding(top = 10.dp)
                .fillMaxWidth()
                .background(colors.card, ThumbShape)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
        ) {
            cats.sortedBy { it.displayName.lowercase() }.forEachIndexed { index, cat ->
                if (index > 0) HorizontalDivider(thickness = 1.5.dp, color = colors.line)
                ClusterRow(cat, met = !signedIn || cat.caughtByMe == true) { onOpenCat(cat.id) }
            }
        }
    }
}

@Composable
private fun ClusterRow(cat: CatSummary, met: Boolean, onClick: () -> Unit) {
    val colors = CampusTheme.colors

    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).heightIn(min = 64.dp).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(48.dp).background(if (met) catColorOf(cat.id, colors.catTints) else colors.paperShade, ThumbShape).padding(3.dp)) {
            Image(
                rememberAsyncImagePainter(cat.coverUrl),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(ThumbPhotoShape),
            )
        }
        Column(Modifier.weight(1f)) {
            Text(cat.displayName, style = CampusTheme.type.bodySmall.copy(fontWeight = FontWeight.Black), color = colors.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(seenLine(cat), style = CampusTheme.type.bodySmall, color = colors.soft, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (!met) Text(stringResource(Res.string.not_met_yet), style = CampusTheme.type.handSmall, color = colors.soft)
    }
}

@Composable
private fun seenLine(cat: CatSummary): String {
    val place = cat.zoneNames.firstOrNull().orEmpty()
    return when (val last = lastSeenOf(cat.lastSeenAt, Clock.System.now())) {
        LastSeen.Today -> stringResource(Res.string.seen_today, place)
        LastSeen.Yesterday -> stringResource(Res.string.seen_yesterday, place)
        is LastSeen.DaysAgo -> stringResource(Res.string.seen_days_ago, last.days, place)
        is LastSeen.On -> stringResource(Res.string.seen_on, dayMonthOf(last.at), place)
    }.removeSuffix(" · ")
}

// a tapped zone (borders on): the cats usually around it, met first, and a way to show only them
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ZoneCardSheet(
    visible: Boolean,
    zone: String,
    cats: List<CatSummary>,
    signedIn: Boolean,
    onOpenCat: (Uuid) -> Unit,
    onShowOnly: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = CampusTheme.colors
    val metFirst = cats.sortedWith(compareByDescending<CatSummary> { !signedIn || it.caughtByMe == true }.thenBy { it.displayName.lowercase() })

    CampusSheet(visible, onDismiss, zone) {
        Text(
            if (cats.isEmpty()) stringResource(Res.string.map_zone_no_cats) else pluralStringResource(Res.plurals.map_zone_cats, cats.size, cats.size),
            style = CampusTheme.type.handSmall,
            color = colors.soft,
        )
        if (cats.isNotEmpty()) {
            FlowRow(
                Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(top = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                metFirst.forEach { cat ->
                    CatSticker(
                        cat.displayName,
                        rememberAsyncImagePainter(cat.coverUrl),
                        catColorOf(cat.id, colors.catTints),
                        Modifier.width(80.dp),
                        met = !signedIn || cat.caughtByMe == true,
                        onClick = { onOpenCat(cat.id) },
                    )
                }
            }
            CampusButton(stringResource(Res.string.map_zone_show_only, zone), onShowOnly, Modifier.fillMaxWidth().padding(top = 16.dp))
        }
    }
}
