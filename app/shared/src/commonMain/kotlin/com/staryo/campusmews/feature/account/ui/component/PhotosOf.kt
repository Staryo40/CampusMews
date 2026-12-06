package com.staryo.campusmews.feature.account.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.photos_of
import campusmews.app.shared.generated.resources.photos_of_count
import campusmews.app.shared.generated.resources.photos_of_search
import coil3.compose.rememberAsyncImagePainter
import com.staryo.campusmews.common.ui.component.CampusSheet
import com.staryo.campusmews.common.ui.component.InkSurface
import com.staryo.campusmews.common.ui.component.SearchField
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.common.ui.theme.catColorOf
import com.staryo.campusmews.feature.account.presentation.PhotoCat
import com.staryo.campusmews.model.cat.CatSummary
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.uuid.Uuid

private const val COLUMNS = 4
private val StickerShape = RoundedCornerShape(15.dp)
private val PhotoShape = RoundedCornerShape(11.dp)
private val ChipPhotoShape = RoundedCornerShape(6.dp)

// the cats in your photos, most photographed first; picking one narrows the history to it
@Composable
fun PhotosOfSheet(
    visible: Boolean,
    cats: List<PhotoCat>,
    onPick: (Uuid) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var search by remember(visible) { mutableStateOf("") }
    val found = cats.filter { it.cat.displayName.contains(search.trim(), ignoreCase = true) }

    CampusSheet(visible, onDismiss, stringResource(Res.string.photos_of), modifier = modifier) {
        SearchField(search, { search = it }, stringResource(Res.string.photos_of_search), Modifier.padding(top = 10.dp), icon = false)
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(top = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            found.chunked(COLUMNS).forEachIndexed { index, row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEachIndexed {
                        column,
                        item,
                        ->
                        CatTile(item, spelled = index == 0 && column == 0, { onPick(item.cat.id) }, Modifier.weight(1f))
                    }
                    repeat(COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

// only the first count spells out "photos"
@Composable
private fun CatTile(
    item: PhotoCat,
    spelled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors

    Column(modifier.clickable(role = Role.Button, onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .width(60.dp)
                .aspectRatio(1f)
                .paperShadow(StickerShape)
                .background(catColorOf(item.cat.id, colors.catTints), StickerShape)
                .padding(4.dp),
        ) {
            Image(
                rememberAsyncImagePainter(item.cat.coverUrl),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(PhotoShape),
            )
        }
        Text(
            item.cat.displayName,
            style = CampusTheme.type.label,
            color = colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            if (spelled) pluralStringResource(Res.plurals.photos_of_count, item.photos, item.photos) else item.photos.toString(),
            style = CampusTheme.type.handSmall,
            color = colors.soft,
        )
    }
}

// the picked cat beside the history's title; tapping it clears the filter
@Composable
fun CatFilterChip(
    cat: CatSummary,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors

    InkSurface(onClear, CampusTheme.shapes.control, colors.sageTint, modifier.tilt(-2f)) {
        Row(
            Modifier.heightIn(min = 34.dp).padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                rememberAsyncImagePainter(cat.coverUrl),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(20.dp).clip(ChipPhotoShape),
            )
            Text("${cat.displayName} ✕", style = CampusTheme.type.control, color = colors.ink, maxLines = 1)
        }
    }
}
