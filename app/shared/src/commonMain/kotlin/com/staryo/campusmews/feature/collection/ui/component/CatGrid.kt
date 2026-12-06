package com.staryo.campusmews.feature.collection.ui.component

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.ic_pin
import campusmews.app.shared.generated.resources.place_met
import campusmews.app.shared.generated.resources.place_met_to_meet
import campusmews.app.shared.generated.resources.zones_cats
import coil3.compose.rememberAsyncImagePainter
import com.staryo.campusmews.common.ui.component.CatSticker
import com.staryo.campusmews.common.ui.component.Skeleton
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.common.ui.theme.catColorOf
import com.staryo.campusmews.model.cat.CatSummary
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.uuid.Uuid

private const val ACROSS = 3

// one cat as a sticker on its own colour; dashed and greyed when you're signed in and haven't met it
@Composable
fun CollectionSticker(
    cat: CatSummary,
    onOpen: (Uuid) -> Unit,
    modifier: Modifier = Modifier,
) {
    CatSticker(
        cat.displayName,
        rememberAsyncImagePainter(cat.coverThumbUrl ?: cat.coverUrl),
        catColorOf(cat.id, CampusTheme.colors.catTints),
        modifier,
        met = cat.caughtByMe != false,
        onClick = { onOpen(cat.id) },
    )
}

// a row of the 3-across grid
@Composable
fun StickerRow(
    cats: List<CatSummary>,
    onOpen: (Uuid) -> Unit,
    modifier: Modifier = Modifier,
    across: Int = ACROSS,
) {
    Row(modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        for (cat in cats) {
            CollectionSticker(cat, onOpen, Modifier.weight(1f))
        }
        repeat(across - cats.size) { Spacer(Modifier.weight(1f)) }
    }
}

// by place: a zone's name and counts, its cats in a sideways row (wrapped on wide windows), closed by a faint line
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlaceRow(
    zone: String,
    cats: List<CatSummary>,
    signedIn: Boolean,
    onOpen: (Uuid) -> Unit,
    modifier: Modifier = Modifier,
    wrap: Boolean = false,
) {
    val colors = CampusTheme.colors
    val met = cats.count { it.caughtByMe == true }
    val toMeet = cats.count { it.caughtByMe == false }
    val counts =
        when {
            !signedIn -> pluralStringResource(Res.plurals.zones_cats, cats.size, cats.size)
            toMeet == 0 -> stringResource(Res.string.place_met, met)
            else -> stringResource(Res.string.place_met_to_meet, met, toMeet)
        }

    Column(modifier.fillMaxWidth().padding(top = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(Res.drawable.ic_pin), contentDescription = null, tint = colors.soft, modifier = Modifier.size(14.dp))
            Text(zone, style = CampusTheme.type.subheading, color = colors.ink, modifier = Modifier.padding(start = 6.dp).weight(1f))
            Text(counts, style = CampusTheme.type.handSmall, color = colors.soft)
        }
        if (wrap) {
            FlowRow(
                Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                for (cat in cats) {
                    CollectionSticker(cat, onOpen, Modifier.width(100.dp))
                }
            }
        } else {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                for (cat in cats) {
                    CollectionSticker(cat, onOpen, Modifier.width(100.dp))
                }
            }
        }
        HorizontalDivider(Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp), thickness = 1.5.dp, color = colors.line)
    }
}

// the grid's own shapes while the cats load
@Composable
fun SkeletonRow(modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        repeat(ACROSS) { Skeleton(Modifier.weight(1f).aspectRatio(0.85f)) }
    }
}
