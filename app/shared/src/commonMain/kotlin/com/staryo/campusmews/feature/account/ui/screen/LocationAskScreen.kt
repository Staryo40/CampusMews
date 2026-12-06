package com.staryo.campusmews.feature.account.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.ic_camera
import campusmews.app.shared.generated.resources.ic_pin
import campusmews.app.shared.generated.resources.location_ask_campus
import campusmews.app.shared.generated.resources.location_ask_cats
import campusmews.app.shared.generated.resources.location_ask_line
import campusmews.app.shared.generated.resources.not_now
import campusmews.app.shared.generated.resources.setup_step
import campusmews.app.shared.generated.resources.turn_on_location
import com.staryo.campusmews.common.ui.component.AreaMap
import com.staryo.campusmews.common.ui.component.CampusButton
import com.staryo.campusmews.common.ui.component.PlayerDot
import com.staryo.campusmews.common.ui.modifier.inkOutline
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.account.ui.component.SetupPage
import com.staryo.campusmews.model.common.GeoLocation
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// beside Labtek VIII, where the slice shows you standing
private val SAMPLE_SPOT = GeoLocation(-6.89055, 107.6106)

// the second page of a sign-up, asking for location
@Composable
fun LocationAskContent(
    modifier: Modifier = Modifier,
    onTurnOn: () -> Unit = {},
    onNotNow: () -> Unit = {},
) {
    val colors = CampusTheme.colors
    val shape = CampusTheme.shapes.card

    SetupPage(
        modifier = modifier,
        title = stringResource(Res.string.turn_on_location),
        line = stringResource(Res.string.location_ask_line),
        step = stringResource(Res.string.setup_step, 2),
        actions = {
            CampusButton(stringResource(Res.string.turn_on_location), onTurnOn, Modifier.fillMaxWidth())
            Text(
                stringResource(Res.string.not_now),
                style = CampusTheme.type.bodyStrong.copy(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold),
                color = colors.ink,
                textDecoration = TextDecoration.Underline,
                modifier =
                    Modifier
                        .padding(top = 8.dp)
                        .heightIn(min = 48.dp)
                        .clickable(role = Role.Button, onClick = onNotNow)
                        .padding(vertical = 14.dp),
            )
        },
    ) {
        Box(
            Modifier
                .padding(top = 28.dp)
                .fillMaxWidth()
                .height(250.dp)
                .paperShadow(shape)
                .clip(shape)
                .inkOutline(shape, colors.ink, 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            AreaMap(listOf(SAMPLE_SPOT), Modifier.fillMaxSize())
            PlayerDot()
        }
        Column(
            Modifier
                .padding(top = 20.dp, bottom = 24.dp)
                .fillMaxWidth()
                .background(colors.card, shape)
                .padding(horizontal = 14.dp),
        ) {
            WhyRow(painterResource(Res.drawable.ic_pin), colors.blue, colors.blueSticker, stringResource(Res.string.location_ask_campus))
            HorizontalDivider(thickness = 1.dp, color = colors.line)
            WhyRow(painterResource(Res.drawable.ic_camera), colors.terraDeep, colors.apricot, stringResource(Res.string.location_ask_cats))
        }
    }
}

@Composable
private fun WhyRow(
    icon: Painter,
    tint: Color,
    chip: Color,
    text: String,
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(28.dp).background(chip, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
        }
        Text(text, style = CampusTheme.type.bodySmall, color = CampusTheme.colors.ink)
    }
}
