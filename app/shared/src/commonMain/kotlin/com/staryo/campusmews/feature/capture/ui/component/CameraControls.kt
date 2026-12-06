package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.demo_photos
import campusmews.app.shared.generated.resources.ic_photos
import campusmews.app.shared.generated.resources.last_photo_description
import campusmews.app.shared.generated.resources.mode_boxes
import campusmews.app.shared.generated.resources.mode_boxes_score
import campusmews.app.shared.generated.resources.mode_no_boxes
import campusmews.app.shared.generated.resources.shutter_description
import com.staryo.campusmews.common.ui.modifier.hardShadow
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.capture.presentation.DetectionMode
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.graphics.shadow.Shadow as DropShadow

private val StatusShape = RoundedCornerShape(10.dp)
private val ModeShape = RoundedCornerShape(15.dp)
private val StatusShadow = Color(0xB3000000)

enum class StatusTone { Fine, Waiting, Blocked }

// the camera's one line of status, a little paper tag above the shutter row
@Composable
fun StatusTag(
    text: String,
    tone: StatusTone,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val dot =
        when (tone) {
            StatusTone.Fine -> colors.sage
            StatusTone.Waiting -> colors.sun
            StatusTone.Blocked -> colors.terra
        }

    Row(
        modifier
            .tilt(-1.5f)
            .dropShadow(StatusShape, DropShadow(radius = 14.dp, color = StatusShadow, spread = (-8).dp, offset = DpOffset(0.dp, 8.dp)))
            .background(colors.card, StatusShape)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.dp).background(dot, CircleShape))
        Text(text, style = CampusTheme.type.label.copy(fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold), color = colors.ink)
    }
}

// the round ink shutter; off (flat and grey) until a shot can go
@Composable
fun Shutter(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    // a long press offers the demo photos, for trying the app away from campus cats
    onLongClick: (() -> Unit)? = null,
) {
    val colors = CampusTheme.colors
    val description = stringResource(Res.string.shutter_description)

    Box(
        modifier
            .size(82.dp)
            .then(if (enabled) Modifier.hardShadow(CircleShape, colors.ink, 3.dp) else Modifier)
            .background(if (enabled) colors.card else colors.paperShade, CircleShape)
            .border(2.dp, if (enabled) colors.ink else colors.shutterOffRing, CircleShape)
            .combinedClickable(enabled = enabled, role = Role.Button, onLongClick = onLongClick, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(62.dp)
                .background(if (enabled) colors.terra else colors.shutterOffCore, CircleShape)
                .border(1.8.dp, if (enabled) colors.ink else colors.shutterOffRing, CircleShape),
        )
    }
}

// the last photo you sent, as a tiny polaroid; tapping it opens its summary
@Composable
fun LastPhotoThumb(
    photo: ByteArray?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val description = stringResource(Res.string.last_photo_description)

    if (photo == null) {
        Spacer(modifier.width(54.dp))
        return
    }
    val painter = remember(photo) { BitmapPainter(photo.decodeToImageBitmap()) }

    Box(
        modifier
            .width(54.dp)
            .tilt(-5f)
            .paperShadow(RectangleShape)
            .background(colors.polaroid)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description }
            .padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 12.dp),
    ) {
        Image(painter, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().aspectRatio(3f / 4f))
    }
}

// cycles no boxes → boxes → boxes + score; the icon and the word show the current mode
@Composable
fun DetectionModeControl(
    mode: DetectionMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val label =
        stringResource(
            when (mode) {
                DetectionMode.NoBoxes -> Res.string.mode_no_boxes
                DetectionMode.Boxes -> Res.string.mode_boxes
                DetectionMode.BoxesAndScore -> Res.string.mode_boxes_score
            },
        )

    Column(
        modifier
            .width(62.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            Modifier
                .size(52.dp)
                .tilt(3f)
                .hardShadow(ModeShape, colors.ink, 2.dp)
                .background(colors.apricot, ModeShape)
                .border(1.8.dp, colors.ink, ModeShape),
            contentAlignment = Alignment.Center,
        ) {
            ModeIcon(mode, colors.ink)
        }
        Text(
            label,
            style =
                CampusTheme.type.label.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    shadow = Shadow(Color(0xB3000000), Offset(0f, 1f), blurRadius = 3f),
                ),
            color = colors.card,
            maxLines = 1,
        )
    }
}

@Composable
fun DemoPhotosControl(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val label = stringResource(Res.string.demo_photos)

    Column(
        modifier
            .width(62.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            Modifier
                .size(52.dp)
                .tilt(3f)
                .hardShadow(ModeShape, colors.ink, 2.dp)
                .background(colors.apricot, ModeShape)
                .border(1.8.dp, colors.ink, ModeShape),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painterResource(Res.drawable.ic_photos),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                colorFilter = ColorFilter.tint(colors.ink),
            )
        }
        Text(
            label,
            style =
                CampusTheme.type.label.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    shadow = Shadow(Color(0xB3000000), Offset(0f, 1f), blurRadius = 3f),
                ),
            color = colors.card,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

// the mock's three mode icons: a dashed box, struck through for none, with a % for the score
@Composable
private fun ModeIcon(
    mode: DetectionMode,
    ink: Color,
) {
    Box(Modifier.size(24.dp)) {
        Canvas(Modifier.size(24.dp)) {
            val unit = size.width / 24
            val stroke =
                Stroke(2 * unit, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(3 * unit, 2.5f * unit)))
            val (left, top, width, height) = if (mode == DetectionMode.BoxesAndScore) listOf(3f, 7f, 13f, 12f) else listOf(4f, 5f, 16f, 14f)
            drawRoundRect(ink, Offset(left * unit, top * unit), Size(width * unit, height * unit), CornerRadius(3 * unit), style = stroke)
            if (mode ==
                DetectionMode.NoBoxes
            ) {
                drawLine(ink, Offset(4 * unit, 21 * unit), Offset(20 * unit, 3 * unit), 2 * unit, StrokeCap.Round)
            }
        }
        if (mode == DetectionMode.BoxesAndScore) {
            Text(
                "%",
                style = CampusTheme.type.label.copy(fontSize = 9.sp, fontWeight = FontWeight.Black, lineHeight = 9.sp),
                color = ink,
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 1.dp),
            )
        }
    }
}
