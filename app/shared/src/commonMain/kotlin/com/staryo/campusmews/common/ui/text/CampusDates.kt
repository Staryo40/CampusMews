package com.staryo.campusmews.common.ui.text

import androidx.compose.runtime.Composable
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.date_day_month
import campusmews.app.shared.generated.resources.months_short
import campusmews.app.shared.generated.resources.time_hour_minute
import com.staryo.campusmews.common.time.campusDateTimeOf
import kotlin.time.Instant
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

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
