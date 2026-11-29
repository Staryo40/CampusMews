package com.staryo.campusmews.common.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.fraunces
import campusmews.app.shared.generated.resources.gaegu_bold
import campusmews.app.shared.generated.resources.gaegu_regular
import campusmews.app.shared.generated.resources.zen_maru_gothic_black
import campusmews.app.shared.generated.resources.zen_maru_gothic_bold
import campusmews.app.shared.generated.resources.zen_maru_gothic_medium
import campusmews.app.shared.generated.resources.zen_maru_gothic_regular
import org.jetbrains.compose.resources.Font

@Immutable
data class CampusType(
    val display: TextStyle,
    val title: TextStyle,
    val heading: TextStyle,
    val subheading: TextStyle,
    val headSmall: TextStyle,
    val headLabel: TextStyle,
    val body: TextStyle,
    val bodySmall: TextStyle,
    val bodyStrong: TextStyle,
    val button: TextStyle,
    val control: TextStyle,
    val label: TextStyle,
    val tab: TextStyle,
    val caption: TextStyle,
    val hand: TextStyle,
    val handLarge: TextStyle,
    val handSmall: TextStyle,
)

private val SemiBold = FontWeight(650)

@Composable
fun campusType(): CampusType {
    val body = FontFamily(
        Font(Res.font.zen_maru_gothic_regular, FontWeight.Normal),
        Font(Res.font.zen_maru_gothic_medium, FontWeight.Medium),
        Font(Res.font.zen_maru_gothic_bold, FontWeight.Bold),
        Font(Res.font.zen_maru_gothic_black, FontWeight.Black),
    )
    val hand = FontFamily(
        Font(Res.font.gaegu_regular, FontWeight.Normal),
        Font(Res.font.gaegu_bold, FontWeight.Bold),
    )
    
    return CampusType(
        display = TextStyle(fontFamily = fraunces(SemiBold, 36f), fontWeight = SemiBold, fontSize = 36.sp),
        title = TextStyle(fontFamily = fraunces(SemiBold, 28f), fontWeight = SemiBold, fontSize = 28.sp),
        heading = TextStyle(fontFamily = fraunces(SemiBold, 22f), fontWeight = SemiBold, fontSize = 22.sp),
        subheading = TextStyle(fontFamily = fraunces(SemiBold, 19f), fontWeight = SemiBold, fontSize = 19.sp),
        headSmall = TextStyle(fontFamily = fraunces(SemiBold, 14f), fontWeight = SemiBold, fontSize = 14.sp),
        headLabel = TextStyle(fontFamily = fraunces(FontWeight.Bold, 11.5f), fontWeight = FontWeight.Bold, fontSize = 11.5.sp),
        body = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = 16.sp),
        bodySmall = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = 14.sp),
        bodyStrong = TextStyle(fontFamily = body, fontWeight = FontWeight.Black, fontSize = 14.sp),
        button = TextStyle(fontFamily = body, fontWeight = FontWeight.Black, fontSize = 15.sp),
        control = TextStyle(fontFamily = body, fontWeight = FontWeight.Black, fontSize = 12.5.sp),
        label = TextStyle(fontFamily = body, fontWeight = FontWeight.Bold, fontSize = 13.sp),
        tab = TextStyle(fontFamily = body, fontWeight = FontWeight.Bold, fontSize = 11.5.sp),
        caption = TextStyle(fontFamily = body, fontWeight = FontWeight.Black, fontSize = 11.sp),
        hand = TextStyle(fontFamily = hand, fontWeight = FontWeight.Bold, fontSize = 16.sp),
        handLarge = TextStyle(fontFamily = hand, fontWeight = FontWeight.Bold, fontSize = 18.sp),
        handSmall = TextStyle(fontFamily = hand, fontWeight = FontWeight.Bold, fontSize = 15.sp),
    )
}

// one Font per optical size, since Compose has no automatic opsz like browsers
@Composable
private fun fraunces(weight: FontWeight, opticalSize: Float): FontFamily = FontFamily(
    Font(
        Res.font.fraunces,
        weight,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(weight.weight),
            FontVariation.Setting("opsz", opticalSize),
            FontVariation.Setting("SOFT", 100f),
            FontVariation.Setting("WONK", 1f),
        ),
    ),
)
