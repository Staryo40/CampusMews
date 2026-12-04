package com.staryo.campusmews.shell.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.rail_name
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.shell.Tab
import org.jetbrains.compose.resources.stringResource

// wide windows: the bar's sticker tabs stacked down a card strip, with the name on top; thin: phone landscape, icons only, centred
@Composable
fun SideRail(
    selected: Tab,
    onSelect: (Tab) -> Unit,
    modifier: Modifier = Modifier,
    isOff: (Tab) -> Boolean = { false },
    thin: Boolean = false,
) {
    val colors = CampusTheme.colors
    val outline = CampusTheme.shapes.outline

    Column(
        modifier
            .fillMaxHeight()
            .width(if (thin) 72.dp else 96.dp)
            .background(colors.card)
            .drawBehind {
                val x = size.width - outline.toPx() / 2
                drawLine(colors.ink, Offset(x, 0f), Offset(x, size.height), outline.toPx())
            }
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical))
            .padding(top = if (thin) 0.dp else 18.dp)
            .selectableGroup(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = if (thin) Arrangement.spacedBy(14.dp, Alignment.CenterVertically) else Arrangement.spacedBy(16.dp),
    ) {
        if (!thin) {
            Text(
                stringResource(Res.string.rail_name),
                style = CampusTheme.type.subheading,
                color = colors.ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        Tab.entries.forEach { tab ->
            StickerTab(tab, selected = tab == selected, onClick = { onSelect(tab) }, off = isOff(tab), labelled = !thin)
        }
    }
}

@Preview
@Composable
private fun SideRailPreview() {
    CampusTheme {
        Row(Modifier.height(560.dp)) {
            SideRail(Tab.Map, onSelect = {}, isOff = { it == Tab.Camera })
        }
    }
}
