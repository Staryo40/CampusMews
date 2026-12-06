package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.staryo.campusmews.common.ui.modifier.hardShadow
import com.staryo.campusmews.common.ui.modifier.inkOutline
import com.staryo.campusmews.common.ui.theme.CampusTheme

private val OuterShape = RoundedCornerShape(16.dp)
private val CompactShape = RoundedCornerShape(12.dp)
private val CompactHalf = RoundedCornerShape(9.dp)

// the one strong ink control on a screen (Mine / All cats); the chosen half takes the section's tint
@Composable
fun SegmentSwitch(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    tint: Color,
    modifier: Modifier = Modifier,
    // the map's lighter top row; small targets still get 48 dp to touch
    compact: Boolean = false,
) {
    val colors = CampusTheme.colors
    val shapes = CampusTheme.shapes
    val outer = if (compact) CompactShape else OuterShape

    Row(
        modifier
            .hardShadow(outer, colors.ink, shapes.hardShadow)
            .background(colors.card, outer)
            .inkOutline(outer, colors.ink, shapes.outline)
            .padding(if (compact) 3.dp else 4.dp)
            .selectableGroup(),
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = index == selected
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = if (compact) 28.dp else 44.dp)
                    .clip(if (compact) CompactHalf else shapes.control)
                    .background(if (isSelected) tint else Color.Transparent)
                    .selectable(isSelected, interactionSource = null, indication = null, role = Role.Tab) { onSelect(index) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    option,
                    style = if (compact) CampusTheme.type.control else CampusTheme.type.button,
                    color = if (isSelected) colors.ink else colors.soft,
                )
            }
        }
    }
}

@Preview
@Composable
private fun SegmentSwitchPreview() {
    CampusTheme {
        var selected by remember { mutableIntStateOf(0) }
        Box(Modifier.width(360.dp).padding(16.dp)) {
            SegmentSwitch(listOf("Mine", "All cats"), selected, { selected = it }, CampusTheme.colors.sageTint, Modifier.fillMaxWidth())
        }
    }
}
