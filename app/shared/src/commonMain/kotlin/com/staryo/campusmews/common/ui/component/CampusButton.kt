package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.staryo.campusmews.common.ui.theme.CampusColors
import com.staryo.campusmews.common.ui.theme.CampusTheme

enum class ButtonStyle { Primary, Secondary, Sage, Apricot, Delete }

// busy: the label becomes a paw trail and taps are ignored until it answers
@Composable
fun CampusButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ButtonStyle = ButtonStyle.Primary,
    icon: Painter? = null,
    enabled: Boolean = true,
    busy: Boolean = false,
) {
    val colors = CampusTheme.colors
    val (fill, ink) = if (enabled) colorsOf(style, colors) else colors.paper to colors.soft

    InkSurface(
        onClick = { if (!busy) onClick() },
        shape = CampusTheme.shapes.control,
        color = fill,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
    ) {
        if (busy) {
            PawTrail(Modifier.size(64.dp, 14.dp), color = ink)
        } else {
            Row(
                Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                icon?.let { Icon(it, contentDescription = null, tint = ink, modifier = Modifier.size(20.dp)) }
                Text(text, style = CampusTheme.type.button, color = ink)
            }
        }
    }
}

private fun colorsOf(
    style: ButtonStyle,
    colors: CampusColors,
): Pair<Color, Color> =
    when (style) {
        ButtonStyle.Primary -> colors.terraDeep to Color.White
        ButtonStyle.Secondary -> colors.card to colors.ink
        ButtonStyle.Sage -> colors.sageTint to colors.ink
        ButtonStyle.Apricot -> colors.apricot to colors.ink
        ButtonStyle.Delete -> colors.deleteRed to Color.White
    }

@Preview
@Composable
private fun CampusButtonPreview() {
    CampusTheme {
        Column(Modifier.width(320.dp).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (style in ButtonStyle.entries) {
                CampusButton(style.name, {}, Modifier.fillMaxWidth(), style = style)
            }
            CampusButton("Disabled", {}, Modifier.fillMaxWidth(), enabled = false)
            CampusButton("Busy", {}, Modifier.fillMaxWidth(), busy = true)
        }
    }
}
