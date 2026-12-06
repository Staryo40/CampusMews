package com.staryo.campusmews.feature.account.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.owner_belongs
import campusmews.app.shared.generated.resources.postmark_campus
import com.staryo.campusmews.common.time.campusDateTimeOf
import com.staryo.campusmews.common.ui.component.Postmark
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.text.dayMonthOf
import com.staryo.campusmews.common.ui.theme.CampusTheme
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

private val CardShape = RoundedCornerShape(18.dp)
private val TagShape = RoundedCornerShape(8.dp)

// "this journal belongs to": the owner's card, filled in or being filled in, with a dated stamp
@Composable
fun JournalCard(
    stamp: Instant?,
    stampModifier: BoxScope.() -> Modifier,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = CampusTheme.colors

    Box(modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .paperShadow(CardShape)
                .background(colors.card, CardShape)
                .border(CampusTheme.shapes.heroOutline, colors.ink, CardShape)
                .padding(16.dp),
        ) {
            content()
        }
        Text(
            stringResource(Res.string.owner_belongs),
            style = CampusTheme.type.handSmall,
            color = colors.ink,
            modifier =
                Modifier
                    .offset(x = 16.dp, y = (-14).dp)
                    .tilt(-2f)
                    .background(colors.sunNote, TagShape)
                    .border(1.6.dp, colors.ink, TagShape)
                    .padding(horizontal = 10.dp, vertical = 2.dp),
        )
        stamp?.let {
            Postmark(
                top = stringResource(Res.string.postmark_campus),
                line1 = dayMonthOf(it).uppercase(),
                line2 = campusDateTimeOf(it).year.toString(),
                modifier = stampModifier().alpha(0.92f),
                size = 74.dp,
            )
        }
    }
}
