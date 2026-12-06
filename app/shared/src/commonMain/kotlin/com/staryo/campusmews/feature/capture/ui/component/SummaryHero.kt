package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.summary_caption
import campusmews.app.shared.generated.resources.summary_photo
import campusmews.app.shared.generated.resources.summary_whole_photo
import com.staryo.campusmews.common.image.centreCropOf
import com.staryo.campusmews.common.image.heroAspectOf
import com.staryo.campusmews.common.image.paddedCropOf
import com.staryo.campusmews.common.ui.component.CatSticker
import com.staryo.campusmews.common.ui.component.GraphPaperZone
import com.staryo.campusmews.common.ui.component.Polaroid
import com.staryo.campusmews.common.ui.component.Postmark
import com.staryo.campusmews.common.ui.component.StickerSize
import com.staryo.campusmews.common.ui.image.CropPainter
import com.staryo.campusmews.common.ui.modifier.hardShadow
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.text.dayMonthOf
import com.staryo.campusmews.common.ui.text.hourMinuteOf
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.common.ui.theme.catColorOf
import com.staryo.campusmews.model.capture.CaptureSummary
import com.staryo.campusmews.model.capture.CatReveal
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

val HeroWidth = 300.dp
private val ThumbShape = RoundedCornerShape(4.dp)

// the graph-paper hero: the reveal's polaroid and postmark, then the switcher (the whole photo first, then each cat)
@Composable
fun SummaryHero(
    summary: CaptureSummary,
    photo: Painter?,
    selected: CatReveal?,
    onSelectWhole: () -> Unit,
    onSelectCat: (CatReveal) -> Unit,
    modifier: Modifier = Modifier,
    heroLift: Dp = 0.dp,
    topInset: Dp = 0.dp,
    // false when the page already lays graph paper behind it
    paper: Boolean = true,
    width: Dp = HeroWidth,
) {
    val reveals = listOf(summary.main) + summary.others
    val size = photo?.intrinsicSize?.let { IntSize(it.width.roundToInt(), it.height.roundToInt()) }
    val aspect = size?.let(::heroAspectOf) ?: (3f / 4f)
    val date = dayMonthOf(summary.takenAt)

    val zone: @Composable (@Composable () -> Unit) -> Unit = { body ->
        if (paper) GraphPaperZone(modifier.fillMaxWidth(), bottomEdge = true) { body() } else Box(modifier.fillMaxWidth()) { body() }
    }

    zone {
        Column(
            Modifier.fillMaxWidth().padding(top = topInset + 28.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.offset(y = heroLift)) {
                Polaroid(
                    cropOf(photo, size, selected, aspect),
                    Modifier.width(width).tilt(-2f),
                    caption =
                        if (selected == null) {
                            stringResource(Res.string.summary_whole_photo)
                        } else {
                            stringResource(Res.string.summary_caption, selected.cat.displayName, date)
                        },
                    wide = aspect > 1f,
                )
                Postmark(
                    top = summary.locationName.uppercase(),
                    line1 = date.uppercase(),
                    line2 = hourMinuteOf(summary.takenAt),
                    size = 92.dp,
                    modifier =
                        Modifier.align(Alignment.BottomEnd).offset(x = 18.dp, y = (-16).dp).graphicsLayer {
                            rotationZ = -12f
                            alpha =
                                0.92f
                        },
                )
            }
            Row(
                Modifier.padding(top = 18.dp).horizontalScroll(rememberScrollState()).padding(horizontal = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                WholePhotoThumb(photo?.let { CropPainter(it, centreCropOf(size!!, aspect)) }, selected == null, aspect, onSelectWhole)
                Spacer(Modifier.width(1.5.dp).height(58.dp).background(CampusTheme.colors.line))
                reveals.forEach { reveal ->
                    CatSticker(
                        reveal.cat.displayName,
                        photo?.let { CropPainter(it, paddedCropOf(reveal.box, size!!, 1f)) },
                        catColorOf(reveal.cat.id, CampusTheme.colors.catTints),
                        active = reveal == selected,
                        size = StickerSize.Small,
                        onClick = { onSelectCat(reveal) },
                    )
                }
            }
        }
    }
}

private fun cropOf(
    photo: Painter?,
    size: IntSize?,
    selected: CatReveal?,
    aspect: Float,
): Painter {
    if (photo == null || size == null) return ColorPainter(Color.Transparent)

    return CropPainter(photo, if (selected == null) centreCropOf(size, aspect) else paddedCropOf(selected.box, size, aspect))
}

// the switcher's first tile: a tiny polaroid of the whole photo
@Composable
private fun WholePhotoThumb(
    photo: Painter?,
    active: Boolean,
    aspect: Float,
    onClick: () -> Unit,
) {
    val colors = CampusTheme.colors
    val frame =
        if (active) {
            Modifier
                .tilt(
                    -4f,
                ).hardShadow(
                    ThumbShape,
                    colors.ink,
                    CampusTheme.shapes.hardShadow,
                ).background(colors.polaroid, ThumbShape)
                .border(CampusTheme.shapes.outline, colors.ink, ThumbShape)
        } else {
            Modifier.paperShadow(ThumbShape).background(colors.polaroid, ThumbShape)
        }
    val (width, height) = if (aspect > 1f) 58.dp to 46.dp else 44.dp to 58.dp

    Column(
        Modifier.clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(Modifier.size(width, height).then(frame).padding(start = 3.dp, end = 3.dp, top = 3.dp, bottom = 9.dp)) {
            Image(
                photo ?: ColorPainter(colors.line),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
            )
        }
        Text(
            stringResource(Res.string.summary_photo),
            style = CampusTheme.type.label.copy(fontSize = 12.sp, fontWeight = FontWeight.ExtraBold),
            color = if (active) colors.ink else colors.soft,
        )
    }
}
