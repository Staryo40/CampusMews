package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.photo_place_just_now
import com.staryo.campusmews.common.ui.WindowLayout
import com.staryo.campusmews.common.ui.component.GraphPaperZone
import com.staryo.campusmews.common.ui.component.Polaroid
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.common.ui.windowLayout
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.stringResource

private val PolaroidWidth = 272.dp
private val SidewaysPolaroidWidth = 210.dp

// the photo you just took, milky, on full graph paper with its place: waiting and couldn't process
@Suppress("ktlint:compose:content-slot-reused")
@Composable
fun PolaroidPage(
    photo: ByteArray,
    placeName: String,
    tilt: Float,
    modifier: Modifier = Modifier,
    caption: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CampusTheme.colors
    val painter =
        remember(photo) { runCatching { BitmapPainter(photo.decodeToImageBitmap()) }.getOrElse { ColorPainter(Color.Transparent) } }

    GraphPaperZone(modifier.fillMaxSize()) {
        if (windowLayout() == WindowLayout.Landscape) {
            Row(Modifier.fillMaxSize().padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Polaroid(painter, Modifier.width(SidewaysPolaroidWidth).tilt(tilt), caption = caption, milky = true)
                }
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        stringResource(Res.string.photo_place_just_now, placeName),
                        style = CampusTheme.type.label.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                        color = colors.soft,
                    )
                    content()
                }
            }
            return@GraphPaperZone
        }
        Column(
            Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 480.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                stringResource(Res.string.photo_place_just_now, placeName),
                style = CampusTheme.type.label.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                color = colors.soft,
            )
            Polaroid(painter, Modifier.padding(top = 18.dp).width(PolaroidWidth).tilt(tilt), caption = caption, milky = true)
            content()
        }
    }
}
