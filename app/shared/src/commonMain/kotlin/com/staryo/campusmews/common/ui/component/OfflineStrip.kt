package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.staryo.campusmews.common.ui.theme.CampusTheme

private val StripShape = RoundedCornerShape(10.dp)
private val StripShadowColor = Color(0x803C2814)

// offline with cached data: a thin paper strip under the top controls, the page below stays usable
@Composable
fun OfflineStrip(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    
    Row(
        modifier
            .fillMaxWidth()
            .dropShadow(StripShape, Shadow(radius = 12.dp, spread = (-8).dp, color = StripShadowColor, offset = DpOffset(0.dp, 6.dp)))
            .background(colors.paperShade, StripShape)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.dp).background(colors.faint, CircleShape))
        Text(text, style = CampusTheme.type.handSmall, color = colors.soft)
    }
}

@Preview
@Composable
private fun OfflineStripPreview() {
    CampusTheme {
        Box(Modifier.width(390.dp).padding(16.dp)) {
            OfflineStrip("offline · showing the cats you saw last")
        }
    }
}
