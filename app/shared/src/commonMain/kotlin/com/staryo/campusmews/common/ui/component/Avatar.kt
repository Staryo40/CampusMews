package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.theme.CampusColors
import com.staryo.campusmews.common.ui.theme.CampusTheme
import kotlin.random.Random
import kotlin.uuid.Uuid

// a player's picture, or the one made for them from their id: the mocks' shapes, moved and recoloured per player
@Composable
fun Avatar(
    photo: Painter?,
    playerId: Uuid,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    contentDescription: String? = null,
) {
    val colors = CampusTheme.colors

    Box(
        modifier
            .size(size)
            .paperShadow(CircleShape)
            .clip(CircleShape)
            .background(colors.card)
            .border(2.dp, colors.ink, CircleShape),
    ) {
        if (photo != null) {
            Image(photo, contentDescription, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Canvas(Modifier.fillMaxSize()) { drawMadeForYou(playerId, colors) }
        }
    }
}

// shapes on an 80 × 80 board, as in the mocks
private fun DrawScope.drawMadeForYou(
    playerId: Uuid,
    colors: CampusColors,
) {
    val random = playerId.toLongs { high, low -> Random(high xor low) }
    val unit = size.minDimension / 80f
    val inks = listOf(colors.sun, colors.terra, colors.blue, colors.sage).shuffled(random)

    fun jitter() = random.nextInt(-8, 9).toFloat()

    drawRect(colors.catTints[random.nextInt(colors.catTints.size)])
    drawCircle(inks[0], 16f * unit, Offset((24f + jitter()) * unit, (28f + jitter()) * unit))
    val square = Offset((38f + jitter()) * unit, (36f + jitter()) * unit)
    rotate(random.nextInt(0, 30).toFloat(), Offset(square.x + 17f * unit, square.y + 17f * unit)) {
        drawRoundRect(inks[1], square, Size(34f * unit, 34f * unit), CornerRadius(10f * unit))
    }
    drawCircle(inks[2], 9f * unit, Offset((22f + jitter()) * unit, (62f + jitter()) * unit))
    drawCircle(colors.card, 6f * unit, Offset((58f + jitter()) * unit, (18f + jitter()) * unit))
}

@Preview
@Composable
private fun AvatarPreview() {
    CampusTheme {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(4) { Avatar(null, Uuid.fromLongs(it.toLong(), it * 31L)) }
            Avatar(null, Uuid.fromLongs(9L, 9L), size = 36.dp)
        }
    }
}
