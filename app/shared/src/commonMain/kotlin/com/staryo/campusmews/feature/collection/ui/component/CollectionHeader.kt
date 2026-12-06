package com.staryo.campusmews.feature.collection.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.all_zones
import campusmews.app.shared.generated.resources.collection_all
import campusmews.app.shared.generated.resources.collection_mine
import campusmews.app.shared.generated.resources.collection_title_all
import campusmews.app.shared.generated.resources.collection_title_mine
import campusmews.app.shared.generated.resources.count_all
import campusmews.app.shared.generated.resources.count_all_every
import campusmews.app.shared.generated.resources.count_all_guest
import campusmews.app.shared.generated.resources.count_mine
import campusmews.app.shared.generated.resources.count_mine_none
import campusmews.app.shared.generated.resources.count_mine_zones
import campusmews.app.shared.generated.resources.count_zones
import campusmews.app.shared.generated.resources.count_zones_guest
import campusmews.app.shared.generated.resources.hunt_all_met
import campusmews.app.shared.generated.resources.hunt_all_met_zones
import campusmews.app.shared.generated.resources.hunt_not_met
import campusmews.app.shared.generated.resources.hunt_show_all
import campusmews.app.shared.generated.resources.hunt_show_only
import campusmews.app.shared.generated.resources.hunt_showing
import campusmews.app.shared.generated.resources.ic_pin
import campusmews.app.shared.generated.resources.view_by_place
import campusmews.app.shared.generated.resources.view_grid
import com.staryo.campusmews.common.ui.WideContentWidth
import com.staryo.campusmews.common.ui.component.CampusChip
import com.staryo.campusmews.common.ui.component.GraphPaperZone
import com.staryo.campusmews.common.ui.component.InlineNote
import com.staryo.campusmews.common.ui.component.SegmentSwitch
import com.staryo.campusmews.common.ui.isWide
import com.staryo.campusmews.common.ui.modifier.drawnUnderline
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.collection.presentation.CollectionMode
import com.staryo.campusmews.feature.collection.presentation.CollectionUiState
import com.staryo.campusmews.feature.collection.presentation.CollectionView
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val ToggleShape = RoundedCornerShape(10.dp)

// the graph-paper top: title and count, Mine / All cats, the hunt note, then the quiet row (zones · view)
@Composable
fun CollectionHeader(
    state: CollectionUiState,
    onSelectMode: (CollectionMode) -> Unit,
    onToggleNotMetOnly: () -> Unit,
    onOpenZones: () -> Unit,
    onRemoveZone: (String) -> Unit,
    onSelectView: (CollectionView) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val mine = state.mode == CollectionMode.Mine

    val wide = isWide()
    val switch: @Composable (Modifier) -> Unit = {
        SegmentSwitch(
            listOf(stringResource(Res.string.collection_mine), stringResource(Res.string.collection_all)),
            selected = if (mine) 0 else 1,
            onSelect = { onSelectMode(if (it == 0) CollectionMode.Mine else CollectionMode.All) },
            tint = colors.sageTint,
            modifier = it,
        )
    }
    val hunts = !mine && state.signedIn && state.cats.isNotEmpty()

    GraphPaperZone(modifier.fillMaxWidth(), bottomEdge = true) {
        Column(
            Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = WideContentWidth)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = if (wide) 40.dp else 24.dp, bottom = 12.dp),
        ) {
            Text(
                stringResource(if (mine) Res.string.collection_title_mine else Res.string.collection_title_all),
                style = CampusTheme.type.title,
                color = colors.ink,
                modifier = Modifier.drawnUnderline(colors.ink),
            )
            if (!state.loading || state.cats.isNotEmpty()) CountLine(state, Modifier.padding(top = 14.dp))
            if (wide) {
                // one row: switch, hunt note (only as wide as its words), zones, then the view on the far right
                Row(Modifier.fillMaxWidth().padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        switch(Modifier.width(240.dp))
                        if (hunts) HuntNote(state, onToggleNotMetOnly, Modifier.weight(1f, fill = false).width(IntrinsicSize.Max))
                        ZonesPart(state, onOpenZones, onRemoveZone, Modifier.widthIn(max = 320.dp))
                    }
                    ViewToggle(state.view, onSelectView)
                }
            } else {
                switch(Modifier.fillMaxWidth().padding(top = 14.dp))
                if (hunts) HuntNote(state, onToggleNotMetOnly, Modifier.padding(top = 12.dp).fillMaxWidth())
                QuietRow(state, onOpenZones, onRemoveZone, onSelectView, Modifier.padding(top = 10.dp))
            }
        }
    }
}

// "12 met so far · 139 still around campus", with the number on a sage pill
@Composable
private fun CountLine(
    state: CollectionUiState,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val zoned = state.ticked.isNotEmpty()
    val metInZones = state.inZones.count { it.caughtByMe == true }
    val (number, rest) =
        when {
            state.mode == CollectionMode.Mine && zoned -> {
                metInZones to stringResource(Res.string.count_mine_zones)
            }

            state.mode == CollectionMode.Mine -> {
                val met = state.met.size
                val left = state.cats.size - met
                met to stringResource(if (met == 0) Res.string.count_mine_none else Res.string.count_mine, left)
            }

            zoned -> {
                state.inZones.size to
                    if (state.signedIn) stringResource(Res.string.count_zones, metInZones) else stringResource(Res.string.count_zones_guest)
            }

            !state.signedIn -> {
                state.cats.size to stringResource(Res.string.count_all_guest)
            }

            state.met.size == state.cats.size -> {
                state.cats.size to stringResource(Res.string.count_all_every)
            }

            else -> {
                state.cats.size to stringResource(Res.string.count_all, state.met.size)
            }
        }

    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            number.toString(),
            style = CampusTheme.type.bodyStrong.copy(fontSize = 12.5.sp),
            color = colors.ink,
            modifier = Modifier.background(colors.sageTint, RoundedCornerShape(8.dp)).padding(horizontal = 7.dp),
        )
        Text(rest, style = CampusTheme.type.bodySmall.copy(fontSize = 13.sp), color = colors.soft)
    }
}

// the hunt lives in All cats: how many you haven't met, with a way to see only them
@Composable
private fun HuntNote(
    state: CollectionUiState,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val notMet = state.inZones.count { it.caughtByMe == false }
    val bold = SpanStyle(fontFamily = CampusTheme.type.bodyStrong.fontFamily, fontWeight = CampusTheme.type.bodyStrong.fontWeight)

    if (notMet == 0) {
        val text = stringResource(if (state.ticked.isEmpty()) Res.string.hunt_all_met else Res.string.hunt_all_met_zones)
        InlineNote(buildAnnotatedString { append(text) }, modifier, tint = colors.sageTint)
        return
    }
    val line =
        if (state.onlyNotMet) {
            pluralStringResource(Res.plurals.hunt_showing, notMet, notMet)
        } else {
            pluralStringResource(Res.plurals.hunt_not_met, notMet, notMet)
        }
    val count = notMet.toString()

    InlineNote(
        buildAnnotatedString {
            val at = line.indexOf(count)
            if (at < 0) {
                append(line)
            } else {
                append(line.substring(0, at))
                withStyle(bold) { append(count) }
                append(line.substring(at + count.length))
            }
        },
        modifier,
        action = stringResource(if (state.onlyNotMet) Res.string.hunt_show_all else Res.string.hunt_show_only),
        onAction = onToggle,
        actionActive = state.onlyNotMet,
    )
}

// quiet controls: the zones on the left, the view on the right
@Composable
private fun QuietRow(
    state: CollectionUiState,
    onOpenZones: () -> Unit,
    onRemoveZone: (String) -> Unit,
    onSelectView: (CollectionView) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        ZonesPart(state, onOpenZones, onRemoveZone, Modifier.weight(1f))
        ViewToggle(state.view, onSelectView)
    }
}

// the zones link, or a chip per ticked zone
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ZonesPart(
    state: CollectionUiState,
    onOpenZones: () -> Unit,
    onRemoveZone: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier) {
        if (state.ticked.isEmpty()) {
            ZonesLink(onOpenZones)
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (zone in state.ticked) {
                    CampusChip(zone, { onRemoveZone(zone) })
                }
            }
        }
    }
}

@Composable
private fun ZonesLink(onClick: () -> Unit) {
    val colors = CampusTheme.colors

    Row(
        Modifier.clickable(role = Role.Button, onClick = onClick).heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(Res.drawable.ic_pin), contentDescription = null, tint = colors.blue, modifier = Modifier.size(14.dp))
        Text(
            stringResource(Res.string.all_zones),
            style = CampusTheme.type.bodySmall.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold),
            color = colors.ink,
            textDecoration = TextDecoration.Underline,
        )
        Text("▾", style = CampusTheme.type.bodySmall, color = colors.ink)
    }
}

@Composable
private fun ViewToggle(
    view: CollectionView,
    onSelect: (CollectionView) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        ToggleTile(view == CollectionView.Grid, stringResource(Res.string.view_grid), { onSelect(CollectionView.Grid) }) { GridIcon(it) }
        ToggleTile(view == CollectionView.ByPlace, stringResource(Res.string.view_by_place), { onSelect(CollectionView.ByPlace) }) { tint ->
            Icon(painterResource(Res.drawable.ic_pin), contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun ToggleTile(
    active: Boolean,
    label: String,
    onClick: () -> Unit,
    icon: @Composable (Color) -> Unit,
) {
    val colors = CampusTheme.colors

    Box(
        Modifier
            .size(48.dp)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(34.dp, 30.dp)
                .then(if (active) Modifier.background(colors.card, ToggleShape).border(1.4.dp, colors.ink, ToggleShape) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            icon(if (active) colors.ink else colors.soft)
        }
    }
}

@Composable
private fun GridIcon(tint: Color) {
    Canvas(Modifier.size(16.dp)) {
        val cell = size.width * 0.4f
        val gap = size.width * 0.2f
        for (corner in listOf(Offset(0f, 0f), Offset(cell + gap, 0f), Offset(0f, cell + gap), Offset(cell + gap, cell + gap))) {
            drawRoundRect(tint, corner, Size(cell, cell), CornerRadius(1.5.dp.toPx()), style = Stroke(1.6.dp.toPx()))
        }
    }
}
