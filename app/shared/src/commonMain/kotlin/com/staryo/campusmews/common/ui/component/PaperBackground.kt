package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.paper_grain
import com.staryo.campusmews.common.ui.theme.CampusTheme
import org.jetbrains.compose.resources.imageResource
import kotlin.math.roundToInt

private val GrainTile = 160.dp

@Composable
fun PaperBackground(
    modifier: Modifier = Modifier,
    color: Color = CampusTheme.colors.paper,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val grain = imageResource(Res.drawable.paper_grain)

    Box(modifier.background(color).drawBehind { drawGrain(grain, GrainTile.toPx().roundToInt()) }, content = content)
}

private fun DrawScope.drawGrain(
    grain: ImageBitmap,
    tile: Int,
) {
    for (x in 0 until size.width.roundToInt() step tile) {
        for (y in 0 until size.height.roundToInt() step tile) {
            drawImage(grain, dstOffset = IntOffset(x, y), dstSize = IntSize(tile, tile))
        }
    }
}

@Preview
@Composable
private fun PaperBackgroundPreview() {
    CampusTheme {
        PaperBackground(Modifier.size(320.dp)) { Text("Paper") }
    }
}
