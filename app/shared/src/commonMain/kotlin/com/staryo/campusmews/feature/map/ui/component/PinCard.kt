package com.staryo.campusmews.feature.map.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.cats_page
import campusmews.app.shared.generated.resources.not_met_yet
import campusmews.app.shared.generated.resources.pin_met_once
import campusmews.app.shared.generated.resources.pin_met_times
import campusmews.app.shared.generated.resources.pin_seen_days_ago
import campusmews.app.shared.generated.resources.pin_seen_on
import campusmews.app.shared.generated.resources.pin_seen_today
import campusmews.app.shared.generated.resources.pin_seen_yesterday
import campusmews.app.shared.generated.resources.pin_usually_around
import campusmews.app.shared.generated.resources.show_sightings
import coil3.compose.rememberAsyncImagePainter
import com.staryo.campusmews.common.ui.component.ButtonStyle
import com.staryo.campusmews.common.ui.component.CampusButton
import com.staryo.campusmews.common.ui.modifier.drawnUnderline
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.text.dayMonthOf
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.common.ui.theme.catColorOf
import com.staryo.campusmews.feature.cat.presentation.LastSeen
import com.staryo.campusmews.feature.cat.presentation.lastSeenOf
import com.staryo.campusmews.model.cat.CatSummary
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

private val CardShape = RoundedCornerShape(18.dp)
private val StickerShape = RoundedCornerShape(16.dp)
private val PhotoShape = RoundedCornerShape(11.dp)

// the picked pin: who it is, where and when it was seen, whether you've met; its sightings or its page
@Composable
fun PinCard(cat: CatSummary, onShowSightings: () -> Unit, onOpenCat: () -> Unit, modifier: Modifier = Modifier) {
    val colors = CampusTheme.colors
    
    Column(
        modifier
            .fillMaxWidth()
            .keepTaps()
            .paperShadow(CardShape)
            .background(colors.card, CardShape)
            .padding(12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(66.dp)
                    .paperShadow(StickerShape)
                    .background(catColorOf(cat.id, colors.catTints), StickerShape)
                    .padding(5.dp),
            ) {
                Image(
                    rememberAsyncImagePainter(cat.coverUrl),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(PhotoShape),
                )
            }
            Column(Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(1f)) {
                        Text(
                            cat.displayName,
                            style = CampusTheme.type.heading.copy(fontSize = 24.sp),
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.drawnUnderline(colors.ink),
                        )
                    }
                    MetPill(cat)
                }
                SeenLine(cat, Modifier.padding(top = 8.dp))
            }
        }
        Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CampusButton(stringResource(Res.string.show_sightings), onShowSightings, Modifier.weight(1f))
            CampusButton(stringResource(Res.string.cats_page, cat.displayName), onOpenCat, Modifier.weight(1f), style = ButtonStyle.Secondary)
        }
    }
}

// sage once met, dashed before; guests have no met state
@Composable
internal fun MetPill(cat: CatSummary) {
    val colors = CampusTheme.colors
    val met = cat.caughtByMe ?: return
    val times = cat.timesMet ?: 0
    val text = when {
        !met -> stringResource(Res.string.not_met_yet)
        times <= 1 -> stringResource(Res.string.pin_met_once)
        else -> stringResource(Res.string.pin_met_times, times)
    }
    val shape = if (met) {
        Modifier.background(colors.sageTint, CircleShape)
    } else {
        Modifier.drawBehind {
            drawRoundRect(
                colors.ink,
                cornerRadius = CornerRadius(size.height / 2),
                style = Stroke(1.4.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))),
            )
        }
    }
    
    Text(
        text,
        style = CampusTheme.type.label.copy(fontSize = 12.sp, fontWeight = FontWeight.Black),
        color = colors.ink,
        maxLines = 1,
        modifier = shape.padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
private fun SeenLine(cat: CatSummary, modifier: Modifier = Modifier) {
    val colors = CampusTheme.colors
    val seen = when (val last = lastSeenOf(cat.lastSeenAt, Clock.System.now())) {
        LastSeen.Today -> stringResource(Res.string.pin_seen_today)
        LastSeen.Yesterday -> stringResource(Res.string.pin_seen_yesterday)
        is LastSeen.DaysAgo -> stringResource(Res.string.pin_seen_days_ago, last.days)
        is LastSeen.On -> stringResource(Res.string.pin_seen_on, dayMonthOf(last.at))
    }
    val around = stringResource(Res.string.pin_usually_around)
    val place = CampusTheme.type.bodyStrong
    
    Text(
        buildAnnotatedString {
            if (cat.zoneNames.isNotEmpty()) {
                append("$around ")
                withStyle(SpanStyle(fontFamily = place.fontFamily, fontWeight = place.fontWeight, fontSize = 13.sp, color = colors.ink)) {
                    append(cat.zoneNames.joinToString(", "))
                }
                append(" · ")
            }
            append(seen)
        },
        style = CampusTheme.type.handSmall,
        color = colors.soft,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}
