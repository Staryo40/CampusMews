package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.cat_where_been
import campusmews.app.shared.generated.resources.ic_pin
import campusmews.app.shared.generated.resources.note_first_guess
import campusmews.app.shared.generated.resources.note_first_met
import campusmews.app.shared.generated.resources.note_when
import campusmews.app.shared.generated.resources.note_where
import campusmews.app.shared.generated.resources.summary_whole_photo_line
import campusmews.app.shared.generated.resources.summary_whole_photo_title
import campusmews.app.shared.generated.resources.tier_its
import campusmews.app.shared.generated.resources.tier_looks_like
import campusmews.app.shared.generated.resources.tier_new
import campusmews.app.shared.generated.resources.tier_turned_out
import campusmews.app.shared.generated.resources.when_date
import campusmews.app.shared.generated.resources.when_today
import campusmews.app.shared.generated.resources.when_yesterday
import com.staryo.campusmews.common.time.campusDaysBetween
import com.staryo.campusmews.common.ui.component.AreaMap
import com.staryo.campusmews.common.ui.component.FieldNote
import com.staryo.campusmews.common.ui.component.FieldNoteRow
import com.staryo.campusmews.common.ui.modifier.drawnUnderline
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.text.dayMonthOf
import com.staryo.campusmews.common.ui.text.hourMinuteOf
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.capture.presentation.revealPillOf
import com.staryo.campusmews.model.capture.CaptureSummary
import com.staryo.campusmews.model.capture.CatReveal
import com.staryo.campusmews.model.capture.RevealTier
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.time.Instant

// the selected cat: tier word, name and pill, then the field note (where → its map, when, first met)
@Composable
fun SummaryCatDetails(
    summary: CaptureSummary,
    reveal: CatReveal,
    onOpenMap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val guess = reveal.firstGuess
    val rows =
        buildList {
            guess?.let { add(FieldNoteRow(stringResource(Res.string.note_first_guess), revealTitleOf(it.tier, it.name))) }
            add(
                FieldNoteRow(
                    stringResource(Res.string.note_where),
                    summary.locationName,
                    valueIcon = painterResource(Res.drawable.ic_pin),
                    onClick = onOpenMap,
                ),
            )
            add(FieldNoteRow(stringResource(Res.string.note_when), whenOf(summary.takenAt)))
            add(FieldNoteRow(stringResource(Res.string.note_first_met), dayMonthOf(reveal.firstMetAt)))
        }

    Column(modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.Top,
        ) {
            Column(Modifier.padding(end = 12.dp)) {
                Text(tierWordOf(reveal), style = CampusTheme.type.hand.copy(fontSize = 17.sp), color = colors.soft)
                Text(
                    reveal.cat.displayName,
                    style = CampusTheme.type.title.copy(fontSize = 32.sp),
                    color = colors.ink,
                    modifier = Modifier.drawnUnderline(colors.ink),
                )
            }
            RevealPillTag(revealPillOf(reveal), Modifier.padding(top = 6.dp))
        }
        FieldNote(rows, Modifier.padding(top = 18.dp))
    }
}

// the whole photo is selected: how many cats it holds
// wide recap: where this photo was taken; a tap opens the cat's sightings
@Composable
fun SummaryMap(
    summary: CaptureSummary,
    reveal: CatReveal,
    onOpenMap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = CampusTheme.shapes.card

    Column(modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        Text(
            stringResource(Res.string.cat_where_been, reveal.cat.displayName),
            style = CampusTheme.type.subheading,
            color = CampusTheme.colors.ink,
        )
        AreaMap(
            listOf(summary.location),
            Modifier
                .padding(top = 12.dp)
                .fillMaxWidth()
                .height(200.dp)
                .paperShadow(shape)
                .clip(shape)
                .clickable(role = Role.Button, onClick = onOpenMap),
        )
    }
}

@Composable
fun SummaryWholePhotoLine(
    catCount: Int,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val title = stringResource(Res.string.summary_whole_photo_title)
    val line = pluralStringResource(Res.plurals.summary_whole_photo_line, catCount, catCount)

    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = colors.ink, fontWeight = FontWeight.Bold)) { append(title) }
            append(" ")
            append(line)
        },
        style = CampusTheme.type.bodySmall,
        color = colors.soft,
        modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp),
    )
}

// a correction since the reveal reads "turned out to be"
@Composable
private fun tierWordOf(reveal: CatReveal): String =
    stringResource(
        when {
            reveal.firstGuess != null -> Res.string.tier_turned_out
            reveal.tier == RevealTier.MATCHED -> Res.string.tier_its
            reveal.tier == RevealTier.SUSPECTED -> Res.string.tier_looks_like
            else -> Res.string.tier_new
        },
    )

// "Today, 12:36", "Yesterday, 12:36" or "24 Nov, 12:36"
@Composable
private fun whenOf(takenAt: Instant): String {
    val time = hourMinuteOf(takenAt)

    return when (campusDaysBetween(takenAt, Clock.System.now())) {
        0L -> stringResource(Res.string.when_today, time)
        1L -> stringResource(Res.string.when_yesterday, time)
        else -> stringResource(Res.string.when_date, dayMonthOf(takenAt), time)
    }
}
