package com.staryo.campusmews.feature.cat.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.cat_last_seen
import campusmews.app.shared.generated.resources.cat_times
import campusmews.app.shared.generated.resources.cat_usually_around
import campusmews.app.shared.generated.resources.cat_youve_met
import campusmews.app.shared.generated.resources.ic_tab_clock
import campusmews.app.shared.generated.resources.ic_tab_met
import campusmews.app.shared.generated.resources.ic_tab_pin
import campusmews.app.shared.generated.resources.not_met_yet
import campusmews.app.shared.generated.resources.seen_days_ago
import campusmews.app.shared.generated.resources.seen_on
import campusmews.app.shared.generated.resources.seen_today
import campusmews.app.shared.generated.resources.seen_yesterday
import com.staryo.campusmews.common.ui.component.FieldNote
import com.staryo.campusmews.common.ui.component.FieldNoteRow
import com.staryo.campusmews.common.ui.component.ValuePill
import com.staryo.campusmews.common.ui.text.dayMonthOf
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.cat.presentation.LastSeen
import com.staryo.campusmews.feature.cat.presentation.lastSeenOf
import com.staryo.campusmews.model.cat.CatDetail
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

// you've met (hidden for guests) · last seen · usually around, each with a sticker in its tab's colour
@Composable
fun CatNote(
    detail: CatDetail,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val cat = detail.cat
    val latestPlace =
        detail.photos
            .maxByOrNull { it.takenAt }
            ?.locationName
            .orEmpty()
    val rows =
        buildList {
            cat.caughtByMe?.let { met ->
                val value = if (met) stringResource(Res.string.cat_times, cat.timesMet ?: 0) else stringResource(Res.string.not_met_yet)
                add(
                    FieldNoteRow(
                        stringResource(Res.string.cat_youve_met),
                        value,
                        painterResource(Res.drawable.ic_tab_met),
                        colors.sageSticker,
                        pill = if (met) ValuePill.Sage else ValuePill.Dashed,
                    ),
                )
            }
            val seen =
                when (val last = lastSeenOf(cat.lastSeenAt, Clock.System.now())) {
                    LastSeen.Today -> stringResource(Res.string.seen_today, latestPlace)
                    LastSeen.Yesterday -> stringResource(Res.string.seen_yesterday, latestPlace)
                    is LastSeen.DaysAgo -> stringResource(Res.string.seen_days_ago, last.days, latestPlace)
                    is LastSeen.On -> stringResource(Res.string.seen_on, dayMonthOf(last.at), latestPlace)
                }
            add(FieldNoteRow(stringResource(Res.string.cat_last_seen), seen, painterResource(Res.drawable.ic_tab_clock), colors.apricot))
            add(
                FieldNoteRow(
                    stringResource(Res.string.cat_usually_around),
                    cat.zoneNames.joinToString(", "),
                    painterResource(Res.drawable.ic_tab_pin),
                    colors.blueSticker,
                ),
            )
        }

    FieldNote(rows, modifier)
}
