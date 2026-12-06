package com.staryo.campusmews.feature.cat.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.cat_photos
import campusmews.app.shared.generated.resources.see_all
import campusmews.app.shared.generated.resources.show_less
import coil3.compose.rememberAsyncImagePainter
import com.staryo.campusmews.common.ui.component.InkControl
import com.staryo.campusmews.common.ui.component.Polaroid
import com.staryo.campusmews.common.ui.text.dayMonthOf
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.model.cat.CatPhoto
import org.jetbrains.compose.resources.stringResource

// the gallery opens on two rows; See all shows the rest
const val GALLERY_FIRST_ROWS = 2
const val GALLERY_ACROSS = 3
const val GALLERY_ACROSS_WIDE = 4

@Composable
fun GalleryHeading(
    name: String,
    count: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(stringResource(Res.string.cat_photos, name), style = CampusTheme.type.subheading, color = CampusTheme.colors.ink)
        Text(
            count.toString(),
            style = CampusTheme.type.bodySmall,
            color = CampusTheme.colors.soft,
            modifier = Modifier.padding(bottom = 2.dp),
        )
    }
}

// one row of small polaroids: the date on the strip, the photographer's handle at its end
@Composable
fun GalleryRow(
    photos: List<IndexedValue<CatPhoto>>,
    onOpenPhoto: (Int) -> Unit,
    modifier: Modifier = Modifier,
    across: Int = GALLERY_ACROSS,
) {
    Row(modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        photos.forEach { (index, photo) ->
            Polaroid(
                rememberAsyncImagePainter(photo.imageUrl),
                Modifier.weight(1f).clickable(role = Role.Button) { onOpenPhoto(index) },
                caption = dayMonthOf(photo.takenAt),
                captionEnd = photo.takenBy?.username,
                wide = true,
                tape = false,
            )
        }
        repeat(across - photos.size) { Spacer(Modifier.weight(1f)) }
    }
}

// See all N opens the gallery in place; Show less closes it
@Composable
fun GalleryToggle(
    expanded: Boolean,
    count: Int,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    InkControl(
        onToggle,
        modifier.padding(horizontal = 20.dp),
        text = if (expanded) stringResource(Res.string.show_less) else stringResource(Res.string.see_all, count),
    )
}
