package com.staryo.campusmews.feature.account.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.ic_pin
import campusmews.app.shared.generated.resources.photos_of_count
import campusmews.app.shared.generated.resources.walked_line
import campusmews.app.shared.generated.resources.walked_title
import com.staryo.campusmews.common.ui.component.CampusSheet
import com.staryo.campusmews.common.ui.component.bandNameOf
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.account.presentation.walkedBandsOf
import com.staryo.campusmews.model.map.Zone
import com.staryo.campusmews.model.player.ZoneCount
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val ListShape = RoundedCornerShape(12.dp)

// the zones your photos are from, by area; a zone opens the map on it
@Composable
fun WalkedZonesSheet(
    visible: Boolean,
    walked: List<ZoneCount>,
    // the map's zones, for the areas; empty until they load
    zones: List<Zone>,
    onOpenZone: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val header = CampusTheme.type.label.copy(fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)

    CampusSheet(visible, onDismiss, stringResource(Res.string.walked_title), modifier = modifier) {
        Text(pluralStringResource(Res.plurals.walked_line, walked.size, walked.size), style = CampusTheme.type.hand, color = colors.soft)
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            walkedBandsOf(walked, zones).forEach { group ->
                if (zones.isNotEmpty()) {
                    // just the area; the buildings in brackets are for the Zones filter
                    Text(
                        stringResource(bandNameOf(group.band)).substringBefore(" ("),
                        style = header,
                        color = colors.soft,
                        modifier = Modifier.padding(top = 18.dp),
                    )
                }
                Column(
                    Modifier
                        .padding(top = 6.dp)
                        .fillMaxWidth()
                        .background(colors.card, ListShape)
                        .padding(horizontal = 12.dp),
                ) {
                    group.zones.forEachIndexed { index, zone ->
                        if (index > 0) HorizontalDivider(thickness = 1.5.dp, color = colors.line)
                        WalkedRow(zone) { onOpenZone(zone.name) }
                    }
                }
            }
        }
    }
}

@Composable
private fun WalkedRow(
    zone: ZoneCount,
    onClick: () -> Unit,
) {
    val colors = CampusTheme.colors

    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(Res.drawable.ic_pin), contentDescription = null, tint = colors.blue, modifier = Modifier.size(15.dp))
        Text(
            zone.name,
            style = CampusTheme.type.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = colors.ink,
            modifier = Modifier.weight(1f),
        )
        Text(
            pluralStringResource(Res.plurals.photos_of_count, zone.photos, zone.photos),
            style = CampusTheme.type.handSmall,
            color = colors.soft,
        )
        Text("›", style = CampusTheme.type.bodyStrong, color = colors.soft)
    }
}
