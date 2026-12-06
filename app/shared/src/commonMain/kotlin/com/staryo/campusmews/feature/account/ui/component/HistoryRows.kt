package com.staryo.campusmews.feature.account.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.history_its
import campusmews.app.shared.generated.resources.history_more
import campusmews.app.shared.generated.resources.history_new
import campusmews.app.shared.generated.resources.history_place_when
import campusmews.app.shared.generated.resources.history_this_week
import campusmews.app.shared.generated.resources.history_today
import campusmews.app.shared.generated.resources.history_turned_out
import campusmews.app.shared.generated.resources.history_year
import campusmews.app.shared.generated.resources.months_long
import campusmews.app.shared.generated.resources.reveal_looks_like
import campusmews.app.shared.generated.resources.when_date
import com.staryo.campusmews.common.ui.image.rememberCatCrop
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.text.dayMonthOf
import com.staryo.campusmews.common.ui.text.hourMinuteOf
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.account.presentation.HistoryHeader
import com.staryo.campusmews.model.capture.CaptureHistoryEntry
import com.staryo.campusmews.model.capture.RevealTier
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

private val Corner = 8.dp
private val ShadowShape = RoundedCornerShape(Corner)
private val ThumbShape = RoundedCornerShape(10.dp)

// "Today", "This week", "October" (with its year when it isn't this one)
@Composable
fun HistoryHeading(
    header: HistoryHeader,
    modifier: Modifier = Modifier,
) {
    val text =
        when (header) {
            HistoryHeader.Today -> {
                stringResource(Res.string.history_today)
            }

            HistoryHeader.ThisWeek -> {
                stringResource(Res.string.history_this_week)
            }

            is HistoryHeader.Month -> {
                val month = stringArrayResource(Res.array.months_long).getOrElse(header.month - 1) { "" }
                header.year?.let { stringResource(Res.string.history_year, month, it) } ?: month
            }
        }

    Text(text, style = CampusTheme.type.hand, color = CampusTheme.colors.soft, modifier = modifier)
}

// one photo; rows of a section share a card, so the first and last round its corners
@Composable
fun HistoryRow(
    entry: CaptureHistoryEntry,
    today: Boolean,
    first: Boolean,
    last: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val top = if (first) Corner else 0.dp
    val bottom = if (last) Corner else 0.dp
    val shape = RoundedCornerShape(top, top, bottom, bottom)
    val time = hourMinuteOf(entry.takenAt)
    val taken = if (today) time else stringResource(Res.string.when_date, dayMonthOf(entry.takenAt), time)
    val thumb = rememberCatCrop(entry.thumbnailUrl, entry.mainBox)

    Column(
        modifier
            .fillMaxWidth()
            // uneven corners smear a shadow, so the section's comes from evenly rounded ones
            .then(if (last) Modifier.paperShadow(ShadowShape) else Modifier)
            .background(colors.card, shape)
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(46.dp).clip(ThumbShape).background(colors.line)) {
                thumb?.let { Image(it, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
            }
            Column(Modifier.weight(1f)) {
                TierLine(entry)
                Text(
                    stringResource(Res.string.history_place_when, entry.locationName, taken),
                    style = CampusTheme.type.bodySmall.copy(fontSize = 12.5.sp),
                    color = colors.soft,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Text("›", style = CampusTheme.type.body, color = colors.soft)
        }
        if (!last) HorizontalDivider(thickness = 1.5.dp, color = colors.line)
    }
}

// "It's Belang · +1"; a corrected one strikes its first guess and says what it turned out to be
@Composable
private fun TierLine(entry: CaptureHistoryEntry) {
    val colors = CampusTheme.colors
    val hand = CampusTheme.type.hand
    val more = entry.catCount - 1
    val moreText = stringResource(Res.string.history_more, more)
    val guess = entry.firstGuess?.let { tierText(it.tier, it.name) }
    val now =
        if (guess ==
            null
        ) {
            tierText(entry.mainTier, entry.mainCatName)
        } else {
            stringResource(Res.string.history_turned_out, entry.mainCatName)
        }

    Text(
        buildAnnotatedString {
            if (guess == null) {
                append(now)
            } else {
                withStyle(
                    SpanStyle(color = colors.soft, fontWeight = FontWeight.Medium, textDecoration = TextDecoration.LineThrough),
                ) { append(guess) }
                append(" ")
                withStyle(
                    SpanStyle(color = colors.terraDeep, fontFamily = hand.fontFamily, fontWeight = hand.fontWeight, fontSize = 16.sp),
                ) { append(now) }
            }
            if (more > 0) {
                withStyle(SpanStyle(color = colors.soft, fontFamily = hand.fontFamily, fontWeight = hand.fontWeight, fontSize = 15.sp)) {
                    append(" $moreText")
                }
            }
        },
        style = CampusTheme.type.bodyStrong.copy(fontSize = 14.5.sp),
        color = colors.ink,
    )
}

@Composable
private fun tierText(
    tier: RevealTier,
    name: String,
): String =
    when (tier) {
        RevealTier.MATCHED -> stringResource(Res.string.history_its, name)
        RevealTier.SUSPECTED -> stringResource(Res.string.reveal_looks_like, name)
        RevealTier.NEW -> stringResource(Res.string.history_new, name)
    }
