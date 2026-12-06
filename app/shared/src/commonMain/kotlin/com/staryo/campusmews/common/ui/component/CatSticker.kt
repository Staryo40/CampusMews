package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.not_met_yet
import com.staryo.campusmews.common.ui.modifier.hardShadow
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.theme.CampusTheme
import org.jetbrains.compose.resources.stringResource

enum class StickerSize { Regular, Small }

private val RegularShape = RoundedCornerShape(18.dp)
private val RegularPhotoShape = RoundedCornerShape(14.dp)
private val SmallShape = RoundedCornerShape(15.dp)
private val SmallPhotoShape = RoundedCornerShape(10.dp)
private val SmallTile = 54.dp
private const val ACTIVE_TILT = -4f
private val NotMetFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.15f) })

// a cat on its own colour backing; not met is dashed and greyed; small is the summary switcher's tile
@Composable
fun CatSticker(
    name: String,
    photo: Painter?,
    tint: Color,
    modifier: Modifier = Modifier,
    met: Boolean = true,
    active: Boolean = false,
    size: StickerSize = StickerSize.Regular,
    onClick: (() -> Unit)? = null,
) {
    val clickable = if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier
    when (size) {
        StickerSize.Regular -> RegularSticker(name, photo, tint, met, modifier.then(clickable))
        StickerSize.Small -> SmallSticker(name, photo, tint, active, modifier.then(clickable))
    }
}

@Composable
private fun RegularSticker(
    name: String,
    photo: Painter?,
    tint: Color,
    met: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val ink = colors.ink
    val tile =
        if (met) {
            Modifier.paperShadow(RegularShape).background(tint, RegularShape)
        } else {
            Modifier.background(colors.card, RegularShape).drawBehind {
                val radius = 18.dp.toPx()
                drawRoundRect(
                    ink,
                    cornerRadius = CornerRadius(radius),
                    style = Stroke(1.8.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))),
                )
            }
        }

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .then(tile)
                .padding(4.dp),
        ) {
            StickerPhoto(photo, RegularPhotoShape, if (met) 2.5.dp else 0.dp, if (met) null else NotMetFilter, if (met) 1f else 0.85f)
        }
        Text(
            name,
            style = CampusTheme.type.headSmall,
            color = if (met) ink else colors.soft,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 7.dp),
        )
        if (!met) Text(stringResource(Res.string.not_met_yet), style = CampusTheme.type.handSmall, color = colors.soft)
    }
}

@Composable
private fun SmallSticker(
    name: String,
    photo: Painter?,
    tint: Color,
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val shapes = CampusTheme.shapes
    val tile =
        if (active) {
            Modifier
                .tilt(
                    ACTIVE_TILT,
                ).hardShadow(SmallShape, colors.ink, shapes.hardShadow)
                .background(tint, SmallShape)
                .border(shapes.outline, colors.ink, SmallShape)
        } else {
            Modifier.paperShadow(SmallShape).background(tint, SmallShape)
        }

    Column(
        modifier.width(SmallTile + 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(Modifier.size(SmallTile).then(tile).padding(4.dp)) {
            StickerPhoto(photo, SmallPhotoShape, 0.dp, null, 1f)
        }
        Text(
            name,
            style = CampusTheme.type.label,
            color = if (active) colors.ink else colors.soft,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StickerPhoto(
    photo: Painter?,
    shape: RoundedCornerShape,
    rim: Dp,
    filter: ColorFilter?,
    alpha: Float,
) {
    Image(
        photo ?: ColorPainter(CampusTheme.colors.line),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        colorFilter = filter,
        alpha = alpha,
        modifier =
            Modifier
                .fillMaxSize()
                .clip(shape)
                .then(if (rim > 0.dp) Modifier.border(rim, Color.White, shape) else Modifier),
    )
}

@Preview
@Composable
private fun CatStickerPreview() {
    CampusTheme {
        val tints = CampusTheme.colors.catTints
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                CatSticker("Gary", null, tints[1], Modifier.width(104.dp))
                CatSticker("Cream cat", null, tints[0], Modifier.width(104.dp), met = false)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CatSticker("Belang", null, tints[2], size = StickerSize.Small, active = true)
                CatSticker("Abu", null, tints[3], size = StickerSize.Small)
            }
        }
    }
}
