package com.staryo.campusmews.feature.cat.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.staryo.campusmews.common.image.LANDSCAPE_ASPECT
import com.staryo.campusmews.common.image.paddedCropOf
import com.staryo.campusmews.common.ui.image.CropPainter
import com.staryo.campusmews.common.ui.image.rememberPhoto
import com.staryo.campusmews.common.ui.modifier.drawnUnderline
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.model.cat.CatSummary
import kotlin.math.roundToInt

private val HeroShape = RoundedCornerShape(22.dp)
private val LabelShape = RoundedCornerShape(10.dp)

// the cover cropped 4:3 round the cat, inked, with its name on a paper label hanging off the edge (none until the cat is confirmed)
@Composable
fun CatHero(
    cat: CatSummary,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val photo = rememberPhoto(cat.coverUrl)
    val cropped =
        photo?.let {
            val size = IntSize(it.intrinsicSize.width.roundToInt(), it.intrinsicSize.height.roundToInt())
            CropPainter(it, paddedCropOf(cat.coverBox, size, LANDSCAPE_ASPECT))
        }

    Column(modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        val image =
            Modifier
                .fillMaxWidth()
                .aspectRatio(LANDSCAPE_ASPECT)
                .paperShadow(HeroShape)
                .clip(HeroShape)
                .background(colors.line)
                .border(CampusTheme.shapes.heroOutline, colors.ink, HeroShape)
        if (cropped !=
            null
        ) {
            Image(cropped, contentDescription = null, contentScale = ContentScale.Crop, modifier = image)
        } else {
            Column(image) {}
        }
        if (cat.confirmed) {
            Text(
                cat.displayName,
                style = CampusTheme.type.title,
                color = colors.ink,
                modifier =
                    Modifier
                        .offset(x = 14.dp, y = (-24).dp)
                        .tilt(-2f)
                        .paperShadow(LabelShape)
                        .background(colors.card, LabelShape)
                        .border(CampusTheme.shapes.outline, colors.ink, LabelShape)
                        .padding(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 10.dp)
                        .drawnUnderline(colors.ink),
            )
        }
    }
}
