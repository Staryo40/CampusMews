package com.staryo.campusmews.feature.account.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.cat_times
import campusmews.app.shared.generated.resources.ic_camera
import campusmews.app.shared.generated.resources.ic_journal
import campusmews.app.shared.generated.resources.ic_person
import campusmews.app.shared.generated.resources.ic_pin
import campusmews.app.shared.generated.resources.stat_cats_met
import campusmews.app.shared.generated.resources.stat_favourite
import campusmews.app.shared.generated.resources.stat_met_most
import campusmews.app.shared.generated.resources.stat_photos
import campusmews.app.shared.generated.resources.stat_players
import campusmews.app.shared.generated.resources.stat_rarest
import campusmews.app.shared.generated.resources.stat_this_month
import campusmews.app.shared.generated.resources.stat_this_week
import campusmews.app.shared.generated.resources.walked_zones
import com.staryo.campusmews.common.ui.component.FieldNote
import com.staryo.campusmews.common.ui.component.FieldNoteRow
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.model.player.PlayerStats
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val PillShape = RoundedCornerShape(6.dp)

// your numbers; a row with nothing to say yet stays out
@Composable
fun StatsNote(
    stats: PlayerStats,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val journal = painterResource(Res.drawable.ic_journal)
    val rows =
        buildList {
            add(
                FieldNoteRow(
                    stringResource(Res.string.stat_cats_met),
                    stats.catsMet.toString(),
                    journal,
                    colors.sageSticker,
                    headValue = true,
                ),
            )
            stats.metMost?.let {
                add(
                    FieldNoteRow(
                        stringResource(Res.string.stat_met_most),
                        it.name,
                        journal,
                        colors.sageSticker,
                        headValue = true,
                        valueNote = stringResource(Res.string.cat_times, it.count),
                    ),
                )
            }
            stats.rarest?.let {
                add(
                    FieldNoteRow(
                        stringResource(Res.string.stat_rarest),
                        it.name,
                        painterResource(Res.drawable.ic_person),
                        colors.sunSticker,
                        headValue = true,
                        valueNote = pluralStringResource(Res.plurals.stat_players, it.count, it.count),
                    ),
                )
            }
            add(
                FieldNoteRow(
                    stringResource(Res.string.stat_photos),
                    stringResource(Res.string.stat_this_week, stats.photosThisWeek),
                    painterResource(Res.drawable.ic_camera),
                    colors.apricot,
                    headValue = true,
                    valueNote = stringResource(Res.string.stat_this_month, stats.photosThisMonth),
                ),
            )
            stats.favouriteZone?.let {
                add(
                    FieldNoteRow(
                        stringResource(Res.string.stat_favourite),
                        it,
                        painterResource(Res.drawable.ic_pin),
                        colors.blueSticker,
                        headValue = true,
                    ),
                )
            }
        }

    FieldNote(rows, modifier)
}

// "you've walked through 9 zones →", the number on a blue pill
@Composable
fun WalkedLine(
    zones: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val line = pluralStringResource(Res.plurals.walked_zones, zones, zones)
    val number = zones.toString()
    val at = line.indexOf(number)

    Row(modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onClick), verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier.drawBehind { drawLine(colors.ink, Offset(0f, size.height), Offset(size.width, size.height), 1.6.dp.toPx()) },
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (at < 0) {
                Text(line, style = CampusTheme.type.handLarge, color = colors.ink)
            } else {
                Text(line.substring(0, at).trim(), style = CampusTheme.type.handLarge, color = colors.ink)
                Text(
                    number,
                    style = CampusTheme.type.bodyStrong,
                    color = colors.ink,
                    modifier = Modifier.background(colors.blueSticker, PillShape).padding(horizontal = 6.dp),
                )
                Text(line.substring(at + number.length).trim(), style = CampusTheme.type.handLarge, color = colors.ink)
            }
        }
    }
}
