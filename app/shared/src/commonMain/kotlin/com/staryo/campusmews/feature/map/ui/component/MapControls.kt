package com.staryo.campusmews.feature.map.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.collection_all
import campusmews.app.shared.generated.resources.collection_mine
import campusmews.app.shared.generated.resources.ic_filter
import campusmews.app.shared.generated.resources.ic_pin
import campusmews.app.shared.generated.resources.map_chip_clear
import campusmews.app.shared.generated.resources.map_chip_edit
import campusmews.app.shared.generated.resources.map_chip_not_met_count
import campusmews.app.shared.generated.resources.map_chip_not_met_zones
import campusmews.app.shared.generated.resources.map_not_met_only
import campusmews.app.shared.generated.resources.map_not_met_only_on
import campusmews.app.shared.generated.resources.map_zones_more
import campusmews.app.shared.generated.resources.zones_title
import com.staryo.campusmews.common.ui.component.InkControl
import com.staryo.campusmews.common.ui.component.SegmentSwitch
import com.staryo.campusmews.common.ui.isWide
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.map.presentation.MapMode
import com.staryo.campusmews.feature.map.presentation.MapUiState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// the ✕ target reaches past the pill's end
private val ClearOverhang = 14.dp

// Mine / All cats (guests: All cats only) · Not met only in All · Zones; under them the chip summing up the filters
@Composable
fun MapControls(
    state: MapUiState,
    zonesOpen: Boolean,
    onSelectMode: (MapMode) -> Unit,
    onToggleNotMetOnly: () -> Unit,
    onOpenZones: () -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors

    Column(modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (state.signedIn) {
                SegmentSwitch(
                    listOf(stringResource(Res.string.collection_mine), stringResource(Res.string.collection_all)),
                    selected = if (state.mode == MapMode.Mine) 0 else 1,
                    onSelect = { onSelectMode(if (it == 0) MapMode.Mine else MapMode.All) },
                    tint = colors.blueTint,
                    modifier = Modifier.width(140.dp),
                    compact = true,
                )
                if (state.mode == MapMode.All) {
                    InkControl(
                        onToggleNotMetOnly,
                        text = stringResource(if (state.onlyNotMet) Res.string.map_not_met_only_on else Res.string.map_not_met_only),
                        active = state.onlyNotMet,
                        activeTint = colors.sageTint,
                    )
                }
            } else {
                SegmentSwitch(
                    listOf(stringResource(Res.string.collection_all)),
                    0,
                    {},
                    colors.blueTint,
                    Modifier.width(84.dp),
                    compact = true,
                )
            }
            // wide windows keep it beside the filters, clear of the side panel
            if (!isWide()) Spacer(Modifier.weight(1f))
            InkControl(
                onOpenZones,
                text = stringResource(Res.string.zones_title),
                icon = painterResource(Res.drawable.ic_filter),
                active = zonesOpen || state.showBorders,
                activeTint = colors.blueTint,
            )
        }
        if (state.filtered) FilterChip(chipText(state), onOpenZones, onClearFilters, Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun chipText(state: MapUiState): String {
    val zones =
        when (state.ticked.size) {
            0 -> null
            1 -> state.ticked.first()
            else -> stringResource(Res.string.map_zones_more, state.ticked.first(), state.ticked.size - 1)
        }
    return when {
        state.notMetOnly && zones == null -> stringResource(Res.string.map_chip_not_met_count, state.pins.size)
        state.notMetOnly -> stringResource(Res.string.map_chip_not_met_zones, zones!!)
        else -> zones.orEmpty()
    }
}

// the dark chip: tap it to edit the filters, its ✕ clears them all; the pill is drawn inside 48 dp targets
@Composable
private fun FilterChip(
    text: String,
    onEdit: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val edit = stringResource(Res.string.map_chip_edit)
    val clear = stringResource(Res.string.map_chip_clear)

    Row(
        modifier
            .height(48.dp)
            .drawBehind {
                val pill = 34.dp.toPx()
                drawRoundRect(
                    colors.ink,
                    topLeft = Offset(0f, (size.height - pill) / 2),
                    size = Size(size.width - ClearOverhang.toPx(), pill),
                    cornerRadius = CornerRadius(pill / 2),
                )
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier
                .fillMaxHeight()
                .clickable(role = Role.Button, onClick = onEdit)
                .semantics { contentDescription = "$text. $edit" }
                .padding(start = 12.dp, end = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(Res.drawable.ic_pin), contentDescription = null, tint = colors.card, modifier = Modifier.size(13.dp))
            Text(text, style = CampusTheme.type.control, color = colors.card)
        }
        Box(
            Modifier
                .size(48.dp)
                .clickable(role = Role.Button, onClick = onClear)
                .semantics { contentDescription = clear }
                .padding(start = 8.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Canvas(Modifier.size(16.dp)) {
                val inset = 4.dp.toPx()
                val stroke = 1.8.dp.toPx()
                drawLine(colors.card, Offset(inset, inset), Offset(size.width - inset, size.height - inset), stroke, StrokeCap.Round)
                drawLine(colors.card, Offset(size.width - inset, inset), Offset(inset, size.height - inset), stroke, StrokeCap.Round)
            }
        }
    }
}
