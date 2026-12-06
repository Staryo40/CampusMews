package com.staryo.campusmews.feature.map.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.map_cluster
import campusmews.app.shared.generated.resources.map_cluster_at
import campusmews.app.shared.generated.resources.pin_usually_around
import coil3.compose.rememberAsyncImagePainter
import com.staryo.campusmews.common.ui.component.CampusSheet
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.common.ui.theme.catColorOf
import com.staryo.campusmews.model.cat.CatSummary
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.uuid.Uuid

private val ListShape = RoundedCornerShape(12.dp)
private val ThumbShape = RoundedCornerShape(13.dp)
private val ThumbPhotoShape = RoundedCornerShape(10.dp)

// cats that share one spot even at the closest zoom: a row each, which opens its pin card
@Composable
fun ClusterSheet(
    visible: Boolean,
    // the zone they share; null off every zone
    place: String?,
    cats: List<CatSummary>,
    signedIn: Boolean,
    onOpenCat: (Uuid) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val title =
        if (place == null) {
            pluralStringResource(Res.plurals.map_cluster, cats.size, cats.size)
        } else {
            pluralStringResource(Res.plurals.map_cluster_at, cats.size, cats.size, place)
        }

    CampusSheet(visible, onDismiss, title, modifier = modifier) {
        Column(
            Modifier
                .weight(1f, fill = false)
                .padding(top = 10.dp)
                .fillMaxWidth()
                .background(colors.card, ListShape)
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
private fun ClusterRow(
    cat: CatSummary,
    met: Boolean,
    onClick: () -> Unit,
) {
    val colors = CampusTheme.colors

    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 62.dp)
            .padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CatThumb(cat, met, Modifier.size(44.dp))
        Column(Modifier.weight(1f)) {
            Text(
                cat.displayName,
                style = CampusTheme.type.subheading.copy(fontSize = 17.sp),
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (cat.zoneNames.isNotEmpty()) {
                Text(
                    "${stringResource(Res.string.pin_usually_around)} ${cat.zoneNames.joinToString(", ")}",
                    style = CampusTheme.type.handSmall,
                    color = colors.soft,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        MetPill(cat)
    }
}

// a small sticker: the cat's colour once met, dashed and greyed before
@Composable
internal fun CatThumb(
    cat: CatSummary,
    met: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val tile =
        if (met) {
            Modifier.background(catColorOf(cat.id, colors.catTints), ThumbShape)
        } else {
            Modifier.background(colors.card, ThumbShape).drawBehind {
                drawRoundRect(
                    colors.ink,
                    cornerRadius = CornerRadius(13.dp.toPx()),
                    style = Stroke(1.6.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))),
                )
            }
        }

    Box(modifier.then(tile).padding(3.dp)) {
        Image(
            rememberAsyncImagePainter(cat.coverUrl),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            colorFilter = if (met) null else NotMetFilter,
            alpha = if (met) 1f else 0.85f,
            modifier = Modifier.fillMaxSize().clip(ThumbPhotoShape),
        )
    }
}
