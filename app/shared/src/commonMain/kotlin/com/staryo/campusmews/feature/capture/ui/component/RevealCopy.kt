package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.date_day_month
import campusmews.app.shared.generated.resources.months_short
import campusmews.app.shared.generated.resources.pill_first_meeting
import campusmews.app.shared.generated.resources.pill_met_again_today
import campusmews.app.shared.generated.resources.pill_met_before
import campusmews.app.shared.generated.resources.pill_new_cat
import campusmews.app.shared.generated.resources.reveal_its
import campusmews.app.shared.generated.resources.reveal_looks_like
import campusmews.app.shared.generated.resources.reveal_new
import campusmews.app.shared.generated.resources.time_hour_minute
import com.staryo.campusmews.common.time.campusDateTimeOf
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.capture.presentation.RevealPill
import com.staryo.campusmews.feature.capture.presentation.ordinalOf
import com.staryo.campusmews.model.capture.RevealTier
import kotlin.time.Instant
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

// how this cat sits in your journal, as a pill: sun when it's new to you, sage when met before; large on the reveal
@Composable
fun RevealPillTag(pill: RevealPill, modifier: Modifier = Modifier, large: Boolean = false) {
    val colors = CampusTheme.colors
    val text = when (pill) {
        is RevealPill.NewCat -> stringResource(Res.string.pill_new_cat, pill.name)
        RevealPill.FirstMeeting -> stringResource(Res.string.pill_first_meeting)
        RevealPill.MetAgainToday -> stringResource(Res.string.pill_met_again_today)
        is RevealPill.MetBefore -> stringResource(Res.string.pill_met_before, ordinalOf(pill.days))
    }
    
    Text(
        text,
        style = CampusTheme.type.bodyStrong.copy(fontSize = if (large) 14.sp else 13.sp, fontWeight = FontWeight.ExtraBold),
        color = colors.ink,
        textAlign = TextAlign.Center,
        modifier = modifier
            .background(if (pill.isNew) colors.sunNote else colors.sageTint, RoundedCornerShape(99.dp))
            .padding(horizontal = if (large) 14.dp else 12.dp, vertical = if (large) 6.dp else 5.dp),
    )
}

// "It's Belang!", "Looks like Gary?", "New cat!"
@Composable
fun revealTitleOf(tier: RevealTier, name: String): String = when (tier) {
    RevealTier.MATCHED -> stringResource(Res.string.reveal_its, name)
    RevealTier.SUSPECTED -> stringResource(Res.string.reveal_looks_like, name)
    RevealTier.NEW -> stringResource(Res.string.reveal_new)
}

// "24 Nov", in campus time
@Composable
fun dayMonthOf(instant: Instant): String {
    val date = campusDateTimeOf(instant)
    val month = stringArrayResource(Res.array.months_short).getOrElse(date.month - 1) { "" }
    
    return stringResource(Res.string.date_day_month, date.day, month)
}

// "12:36", in campus time
@Composable
fun hourMinuteOf(instant: Instant): String {
    val time = campusDateTimeOf(instant)
    
    return stringResource(Res.string.time_hour_minute, time.hour.toString().padStart(2, '0'), time.minute.toString().padStart(2, '0'))
}
