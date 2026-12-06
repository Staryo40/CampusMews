package com.staryo.campusmews.feature.map.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.cats_page
import campusmews.app.shared.generated.resources.close
import campusmews.app.shared.generated.resources.map_open_photo
import campusmews.app.shared.generated.resources.map_sighting_when_by
import campusmews.app.shared.generated.resources.map_sightings
import campusmews.app.shared.generated.resources.photo_by
import campusmews.app.shared.generated.resources.when_date
import coil3.compose.rememberAsyncImagePainter
import com.staryo.campusmews.common.ui.component.InkControl
import com.staryo.campusmews.common.ui.component.Polaroid
import com.staryo.campusmews.common.ui.modifier.hardShadow
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.text.dayMonthOf
import com.staryo.campusmews.common.ui.text.hourMinuteOf
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.common.ui.theme.catColorOf
import com.staryo.campusmews.model.cat.CatPhoto
import com.staryo.campusmews.model.cat.CatSummary
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val ChipShape = RoundedCornerShape(14.dp)
private val StickerShape = RoundedCornerShape(11.dp)
private val StickerPhotoShape = RoundedCornerShape(8.dp)
private val CloseShape = RoundedCornerShape(9.dp)
private val CardShape = RoundedCornerShape(18.dp)
private const val PRINT_TILT = -3f

// the one-cat header: the cat's sticker, name and sightings (opens its page); ✕ goes to all cats
@Composable
fun CatHeaderChip(
    cat: CatSummary,
    sightings: Int,
    onOpenCat: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val shapes = CampusTheme.shapes
    val page = stringResource(Res.string.cats_page, cat.displayName)
    val close = stringResource(Res.string.close)

    Row(
        modifier
            .fillMaxWidth()
            .hardShadow(ChipShape, colors.ink, shapes.hardShadow)
            .background(colors.card, ChipShape)
            .border(shapes.outline, colors.ink, ChipShape),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier
                .weight(1f)
                .clip(ChipShape)
                .clickable(role = Role.Button, onClick = onOpenCat)
                .semantics { contentDescription = page }
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(38.dp).background(catColorOf(cat.id, colors.catTints), StickerShape).padding(3.dp)) {
                Image(
                    rememberAsyncImagePainter(cat.coverThumbUrl ?: cat.coverUrl),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(StickerPhotoShape),
                )
            }
            Column {
                Text(
                    cat.displayName,
                    style = CampusTheme.type.subheading.copy(fontSize = 18.sp),
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    pluralStringResource(Res.plurals.map_sightings, sightings, sightings),
                    style = CampusTheme.type.handSmall,
                    color = colors.soft,
                )
            }
        }
        // a 30 dp ink square inside a 48 dp target
        Box(
            Modifier
                .size(48.dp)
                .clickable(role = Role.Button, onClick = onClose)
                .semantics { contentDescription = close },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(30.dp).border(1.6.dp, colors.ink, CloseShape)) {
                val inset = 10.dp.toPx()
                val stroke = 1.8.dp.toPx()
                drawLine(colors.ink, Offset(inset, inset), Offset(size.width - inset, size.height - inset), stroke, StrokeCap.Round)
                drawLine(colors.ink, Offset(size.width - inset, inset), Offset(inset, size.height - inset), stroke, StrokeCap.Round)
            }
        }
    }
}

// where a photo of the cat was taken: terra, ink-ringed; the picked one larger with a hard shadow
@Composable
fun SightingDot(
    picked: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val side = if (picked) 24.dp else 16.dp

    Box(
        modifier
            .size(side + 3.dp)
            .then(if (picked) Modifier.hardShadow(CircleShape, colors.ink, 3.dp) else Modifier)
            .background(colors.ink, CircleShape)
            .padding(if (picked) 2.dp else 1.5.dp)
            .background(colors.paper, CircleShape)
            .padding(2.5.dp)
            .background(colors.terra, CircleShape),
    )
}

// the picked sighting: its print, the zone, when and who, and Open photo
@Composable
fun SightingCard(
    photo: CatPhoto,
    onOpenPhoto: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val taken = stringResource(Res.string.when_date, dayMonthOf(photo.takenAt), hourMinuteOf(photo.takenAt))
    val line =
        photo.takenBy?.let { stringResource(Res.string.map_sighting_when_by, taken, stringResource(Res.string.photo_by, it.username)) }
            ?: taken

    Row(
        modifier
            .fillMaxWidth()
            .keepTaps()
            .paperShadow(CardShape)
            .background(colors.card, CardShape)
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Polaroid(rememberAsyncImagePainter(photo.imageUrl), Modifier.width(66.dp).tilt(PRINT_TILT), tape = false)
        Column(Modifier.weight(1f)) {
            Text(
                photo.locationName,
                style = CampusTheme.type.bodyStrong.copy(fontSize = 15.sp),
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(line, style = CampusTheme.type.handSmall, color = colors.soft, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        InkControl(onOpenPhoto, text = stringResource(Res.string.map_open_photo), modifier = Modifier.padding(end = 2.dp))
    }
}
