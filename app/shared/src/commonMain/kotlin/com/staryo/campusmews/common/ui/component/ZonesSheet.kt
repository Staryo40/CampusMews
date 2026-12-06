package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.ic_filter
import campusmews.app.shared.generated.resources.ic_locate
import campusmews.app.shared.generated.resources.zone_band_1
import campusmews.app.shared.generated.resources.zone_band_2
import campusmews.app.shared.generated.resources.zone_band_3
import campusmews.app.shared.generated.resources.zone_band_4
import campusmews.app.shared.generated.resources.zone_band_5
import campusmews.app.shared.generated.resources.zone_band_other
import campusmews.app.shared.generated.resources.zones_borders
import campusmews.app.shared.generated.resources.zones_cats
import campusmews.app.shared.generated.resources.zones_clear
import campusmews.app.shared.generated.resources.zones_no_cats
import campusmews.app.shared.generated.resources.zones_note
import campusmews.app.shared.generated.resources.zones_search
import campusmews.app.shared.generated.resources.zones_show
import campusmews.app.shared.generated.resources.zones_tick_all
import campusmews.app.shared.generated.resources.zones_tick_it
import campusmews.app.shared.generated.resources.zones_title
import campusmews.app.shared.generated.resources.zones_you_are_in
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.common.zone.ZoneGroup
import com.staryo.campusmews.common.zone.ZoneRow
import com.staryo.campusmews.common.zone.catsInZones
import com.staryo.campusmews.common.zone.zoneGroupsOf
import com.staryo.campusmews.model.cat.CatSummary
import com.staryo.campusmews.model.map.Zone
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val FieldShape = RoundedCornerShape(12.dp)
private val BoxShape = RoundedCornerShape(6.dp)
private val TrackShape = RoundedCornerShape(13.dp)
private val BandNames =
    mapOf(
        1 to Res.string.zone_band_1,
        2 to Res.string.zone_band_2,
        3 to Res.string.zone_band_3,
        4 to Res.string.zone_band_4,
        5 to Res.string.zone_band_5,
    )

// pick zones to see only the cats usually around them; ticks wait for Show, the counts follow the cats given;
// the map adds its borders switch on top, which acts at once
@Composable
fun ZonesSheet(
    visible: Boolean,
    zones: List<Zone>,
    cats: List<CatSummary>,
    ticked: Set<String>,
    onApply: (Set<String>) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    yourZone: String? = null,
    showBorders: Boolean? = null,
    onToggleBorders: () -> Unit = {},
    sidePanel: Boolean = false,
) {
    var draft by remember(visible) { mutableStateOf(ticked) }
    var search by remember(visible) { mutableStateOf("") }
    var reveal by remember(visible) { mutableStateOf<String?>(null) }
    val groups = zoneGroupsOf(zones, cats, search)
    val toggle = { name: String -> draft = if (name in draft) draft - name else draft + name }

    CampusSheet(visible, onDismiss, stringResource(Res.string.zones_title), sidePanel = sidePanel, modifier = modifier) {
        showBorders?.let { BordersSwitch(it, onToggleBorders, Modifier.padding(top = 10.dp, bottom = 12.dp)) }
        Text(stringResource(Res.string.zones_note), style = CampusTheme.type.handSmall, color = CampusTheme.colors.soft)
        SearchField(search, { search = it }, stringResource(Res.string.zones_search, zones.size), Modifier.padding(top = 10.dp))
        yourZone?.let {
            YourZone(it, onTick = {
                draft = draft + it
                reveal = it
            }, Modifier.padding(top = 10.dp))
        }
        Column(
            Modifier
                .weight(1f, fill = false)
                .heightIn(min = 120.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 12.dp),
        ) {
            groups.forEach { group ->
                Group(group, draft, reveal, toggle, onTickAll = { draft = draft + group.zones.map { it.name } })
            }
        }
        Footer(
            showing = catsInZones(cats, draft).size,
            onClear = { draft = emptySet() },
            onShow = { onApply(draft) },
        )
    }
}

// one cat's map: the Zones control only switches the borders, since filtering one cat by zone means nothing
@Composable
fun ZoneBordersSheet(
    visible: Boolean,
    showBorders: Boolean,
    onToggleBorders: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CampusSheet(visible, onDismiss, stringResource(Res.string.zones_title), modifier = modifier) {
        BordersSwitch(showBorders, onToggleBorders, Modifier.padding(top = 10.dp, bottom = 8.dp))
    }
}

@Composable
private fun BordersSwitch(
    on: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors

    Row(
        modifier
            .fillMaxWidth()
            .background(colors.card, FieldShape)
            .toggleable(on, role = Role.Switch, onValueChange = { onToggle() })
            .heightIn(min = 48.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(Res.string.zones_borders),
            style = CampusTheme.type.bodySmall.copy(fontWeight = FontWeight.Black),
            color = colors.ink,
            modifier = Modifier.weight(1f),
        )
        Box(
            Modifier
                .size(44.dp, 26.dp)
                .background(if (on) colors.blueTint else colors.paperShade, TrackShape)
                .border(CampusTheme.shapes.outline, colors.ink, TrackShape)
                .padding(3.dp),
            contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
            Box(Modifier.size(18.dp).background(colors.card, CircleShape).border(1.6.dp, colors.ink, CircleShape))
        }
    }
}

@Composable
internal fun SearchField(
    value: String,
    onChange: (String) -> Unit,
    hint: String,
    modifier: Modifier = Modifier,
    icon: Boolean = true,
) {
    val colors = CampusTheme.colors
    val style = CampusTheme.type.bodySmall.copy(color = colors.ink)

    BasicTextField(
        value,
        onChange,
        singleLine = true,
        textStyle = style,
        cursorBrush = SolidColor(colors.ink),
        modifier = modifier.fillMaxWidth(),
        decorationBox = { field ->
            Row(
                Modifier
                    .background(colors.card, FieldShape)
                    .border(CampusTheme.shapes.outline, colors.ink, FieldShape)
                    .heightIn(min = 44.dp)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (icon) {
                    Icon(
                        painterResource(Res.drawable.ic_filter),
                        contentDescription = null,
                        tint = colors.soft,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) Text(hint, style = style, color = colors.soft)
                    field()
                }
            }
        },
    )
}

// the zone you're standing in, as a one-tap shortcut
@Composable
private fun YourZone(
    name: String,
    onTick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val prefix = stringResource(Res.string.zones_you_are_in, name)

    Row(
        modifier
            .fillMaxWidth()
            .background(colors.blueSticker, FieldShape)
            .clickable(role = Role.Button, onClick = onTick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(Res.drawable.ic_locate), contentDescription = null, tint = colors.ink, modifier = Modifier.size(16.dp))
        Text(
            buildAnnotatedString {
                val start = prefix.indexOf(name)
                append(prefix.substring(0, start.coerceAtLeast(0)))
                withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) { append(if (start >= 0) name else prefix) }
                if (start >= 0) append(prefix.substring(start + name.length))
            },
            style = CampusTheme.type.bodySmall.copy(fontSize = 13.5.sp, fontWeight = FontWeight.Bold),
            color = colors.ink,
            modifier = Modifier.weight(1f),
        )
        Text(stringResource(Res.string.zones_tick_it), style = CampusTheme.type.handSmall, color = colors.soft)
    }
}

@Composable
private fun ColumnScope.Group(
    group: ZoneGroup,
    ticked: Set<String>,
    reveal: String?,
    onToggle: (String) -> Unit,
    onTickAll: () -> Unit,
) {
    val colors = CampusTheme.colors
    val header = CampusTheme.type.label.copy(fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)

    Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(bandNameOf(group.band)), style = header, color = colors.soft, modifier = Modifier.weight(1f))
        Text(
            stringResource(Res.string.zones_tick_all),
            style = header.copy(letterSpacing = 0.sp),
            color = colors.ink,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier.clickable(role = Role.Button, onClick = onTickAll).heightIn(min = 32.dp).padding(start = 12.dp, top = 8.dp),
        )
    }
    Column(
        Modifier
            .padding(top = 6.dp)
            .fillMaxWidth()
            .background(colors.card, FieldShape)
            .padding(horizontal = 12.dp),
    ) {
        group.zones.forEachIndexed { index, zone ->
            if (index > 0) HorizontalDivider(thickness = 1.5.dp, color = colors.line)
            ZoneLine(zone, zone.name in ticked, revealed = zone.name == reveal) { onToggle(zone.name) }
        }
    }
}

@Composable
private fun ZoneLine(
    zone: ZoneRow,
    checked: Boolean,
    revealed: Boolean,
    onToggle: () -> Unit,
) {
    val colors = CampusTheme.colors
    val empty = zone.cats == 0
    val requester = remember { BringIntoViewRequester() }

    LaunchedEffect(revealed) { if (revealed) requester.bringIntoView() }

    Row(
        Modifier
            .bringIntoViewRequester(requester)
            .fillMaxWidth()
            .clickable(role = Role.Checkbox, onClick = onToggle)
            .heightIn(min = 44.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TickBox(checked)
        Text(
            zone.name,
            style = CampusTheme.type.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = if (empty) colors.faint else colors.ink,
            modifier = Modifier.weight(1f),
        )
        Text(
            if (empty) stringResource(Res.string.zones_no_cats) else pluralStringResource(Res.plurals.zones_cats, zone.cats, zone.cats),
            style = CampusTheme.type.handSmall,
            color = colors.soft,
        )
    }
}

@Composable
internal fun TickBox(checked: Boolean) {
    val colors = CampusTheme.colors

    Box(
        Modifier
            .size(20.dp)
            .background(if (checked) colors.blueTint else colors.card, BoxShape)
            .border(CampusTheme.shapes.outline, colors.ink, BoxShape)
            .drawBehind {
                if (!checked) return@drawBehind
                val stroke = 2.dp.toPx()
                drawLine(
                    colors.ink,
                    Offset(size.width * 0.27f, size.height * 0.5f),
                    Offset(size.width * 0.44f, size.height * 0.67f),
                    stroke,
                )
                drawLine(
                    colors.ink,
                    Offset(size.width * 0.44f, size.height * 0.67f),
                    Offset(size.width * 0.75f, size.height * 0.33f),
                    stroke,
                )
            },
    )
}

@Composable
private fun Footer(
    showing: Int,
    onClear: () -> Unit,
    onShow: () -> Unit,
) {
    val colors = CampusTheme.colors

    Row(
        Modifier
            .fillMaxWidth()
            .drawBehind { drawLine(colors.line, Offset(-20.dp.toPx(), 0f), Offset(size.width + 20.dp.toPx(), 0f), 1.5.dp.toPx()) }
            .padding(top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CampusButton(stringResource(Res.string.zones_clear), onClear, Modifier.weight(1f), style = ButtonStyle.Secondary)
        CampusButton(pluralStringResource(Res.plurals.zones_show, showing, showing), onShow, Modifier.weight(1f))
    }
}

internal fun bandNameOf(band: Int?): StringResource = BandNames[band] ?: Res.string.zone_band_other
