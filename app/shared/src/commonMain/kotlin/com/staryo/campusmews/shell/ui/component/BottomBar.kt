package com.staryo.campusmews.shell.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.staryo.campusmews.common.ui.modifier.openTopOutline
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.shell.Tab

// the "lid": a card with the sheet's rounded, open-bottom outline, holding the four sticker tabs
@Composable
fun BottomBar(
    selected: Tab,
    onSelect: (Tab) -> Unit,
    modifier: Modifier = Modifier,
    isOff: (Tab) -> Boolean = { false },
) {
    val colors = CampusTheme.colors
    val shape = CampusTheme.shapes.sheet

    Row(
        modifier
            .fillMaxWidth()
            .background(colors.card, shape)
            .openTopOutline(colors.ink, CampusTheme.shapes.outline, 24.dp)
            .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            .padding(start = 8.dp, end = 8.dp, top = 10.dp, bottom = 12.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.Top,
    ) {
        Tab.entries.forEach { tab ->
            StickerTab(tab, selected = tab == selected, onClick = { onSelect(tab) }, off = isOff(tab))
        }
    }
}

@Preview
@Composable
private fun BottomBarPreview() {
    CampusTheme {
        Box(Modifier.width(390.dp).background(CampusTheme.colors.paper)) {
            BottomBar(Tab.Collection, onSelect = {}, isOff = { it == Tab.Camera })
        }
    }
}
