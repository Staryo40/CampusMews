package com.staryo.campusmews.feature.account.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.ic_edit
import campusmews.app.shared.generated.resources.owner_belongs
import campusmews.app.shared.generated.resources.owner_edit
import campusmews.app.shared.generated.resources.owner_since
import campusmews.app.shared.generated.resources.postmark_campus
import coil3.compose.rememberAsyncImagePainter
import com.staryo.campusmews.common.time.campusDateTimeOf
import com.staryo.campusmews.common.ui.component.Avatar
import com.staryo.campusmews.common.ui.component.InkControl
import com.staryo.campusmews.common.ui.component.Postmark
import com.staryo.campusmews.common.ui.modifier.drawnUnderline
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.text.dayMonthOf
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.model.player.Player
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

private val CardShape = RoundedCornerShape(18.dp)
private val TagShape = RoundedCornerShape(8.dp)

// whose journal it is; the stamp carries the day they joined (both wait for the stats)
@Composable
fun OwnerCard(player: Player, since: Instant?, onEdit: () -> Unit, modifier: Modifier = Modifier) {
    val colors = CampusTheme.colors
    
    Box(modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .paperShadow(CardShape)
                .background(colors.card, CardShape)
                .border(CampusTheme.shapes.heroOutline, colors.ink, CardShape)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Avatar(player.avatarUrl?.let { rememberAsyncImagePainter(it) }, player.id, size = 92.dp)
            Column(Modifier.weight(1f)) {
                Text(
                    player.username,
                    style = CampusTheme.type.title.copy(fontSize = 27.sp),
                    color = colors.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 8.dp).drawnUnderline(colors.ink),
                )
                Text(
                    since?.let { stringResource(Res.string.owner_since, dayMonthOf(it)) }.orEmpty(),
                    style = CampusTheme.type.hand,
                    color = colors.soft,
                    modifier = Modifier.padding(top = 12.dp),
                )
                InkControl(onEdit, text = stringResource(Res.string.owner_edit), icon = painterResource(Res.drawable.ic_edit))
            }
        }
        Text(
            stringResource(Res.string.owner_belongs),
            style = CampusTheme.type.handSmall,
            color = colors.ink,
            modifier = Modifier
                .offset(x = 16.dp, y = (-14).dp)
                .tilt(-2f)
                .background(colors.sunNote, TagShape)
                .border(1.6.dp, colors.ink, TagShape)
                .padding(horizontal = 10.dp, vertical = 2.dp),
        )
        since?.let {
            Postmark(
                top = stringResource(Res.string.postmark_campus),
                line1 = dayMonthOf(it).uppercase(),
                line2 = campusDateTimeOf(it).year.toString(),
                modifier = Modifier.align(Alignment.BottomEnd).offset(8.dp, 22.dp).tilt(-14f).alpha(0.92f),
                size = 74.dp,
            )
        }
    }
}
