package com.staryo.campusmews.common.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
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
import org.jetbrains.compose.resources.FontResource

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

// one font as the type uses it; web preloads exactly these, since its font cache keys on the variation settings
internal class FontSpec(
    val resource: FontResource,
    val weight: FontWeight,
    val variationSettings: FontVariation.Settings = FontVariation.Settings(weight, FontStyle.Normal),
)

private val ZenRegular = FontSpec(Res.font.zen_maru_gothic_regular, FontWeight.Normal)
private val ZenMedium = FontSpec(Res.font.zen_maru_gothic_medium, FontWeight.Medium)
private val ZenBold = FontSpec(Res.font.zen_maru_gothic_bold, FontWeight.Bold)
private val ZenBlack = FontSpec(Res.font.zen_maru_gothic_black, FontWeight.Black)
private val GaeguRegular = FontSpec(Res.font.gaegu_regular, FontWeight.Normal)
private val GaeguBold = FontSpec(Res.font.gaegu_bold, FontWeight.Bold)
private val FrauncesDisplay = fraunces(SemiBold, 36f)
private val FrauncesTitle = fraunces(SemiBold, 28f)
private val FrauncesHeading = fraunces(SemiBold, 22f)
private val FrauncesSubheading = fraunces(SemiBold, 19f)
private val FrauncesHeadSmall = fraunces(SemiBold, 14f)
private val FrauncesHeadLabel = fraunces(FontWeight.Bold, 11.5f)

internal val campusFonts: List<FontSpec> =
    listOf(
        ZenRegular,
        ZenMedium,
        ZenBold,
        ZenBlack,
        GaeguRegular,
        GaeguBold,
        FrauncesDisplay,
        FrauncesTitle,
        FrauncesHeading,
        FrauncesSubheading,
        FrauncesHeadSmall,
        FrauncesHeadLabel,
    )

@Composable
fun campusType(): CampusType {
    val body = FontFamily(font(ZenRegular), font(ZenMedium), font(ZenBold), font(ZenBlack))
    val hand = FontFamily(font(GaeguRegular), font(GaeguBold))

    return CampusType(
        display = TextStyle(fontFamily = FontFamily(font(FrauncesDisplay)), fontWeight = SemiBold, fontSize = 36.sp),
        title = TextStyle(fontFamily = FontFamily(font(FrauncesTitle)), fontWeight = SemiBold, fontSize = 28.sp),
        heading = TextStyle(fontFamily = FontFamily(font(FrauncesHeading)), fontWeight = SemiBold, fontSize = 22.sp),
        subheading = TextStyle(fontFamily = FontFamily(font(FrauncesSubheading)), fontWeight = SemiBold, fontSize = 19.sp),
        headSmall = TextStyle(fontFamily = FontFamily(font(FrauncesHeadSmall)), fontWeight = SemiBold, fontSize = 14.sp),
        headLabel = TextStyle(fontFamily = FontFamily(font(FrauncesHeadLabel)), fontWeight = FontWeight.Bold, fontSize = 11.5.sp),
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

@Composable
private fun font(spec: FontSpec) = Font(spec.resource, spec.weight, variationSettings = spec.variationSettings)

// one Font per optical size, since Compose has no automatic opsz like browsers
private fun fraunces(
    weight: FontWeight,
    opticalSize: Float,
) = FontSpec(
    Res.font.fraunces,
    weight,
    FontVariation.Settings(
        FontVariation.weight(weight.weight),
        FontVariation.Setting("opsz", opticalSize),
        FontVariation.Setting("SOFT", 100f),
        FontVariation.Setting("WONK", 1f),
    ),
)
