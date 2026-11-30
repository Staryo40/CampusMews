package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.back_to_the_camera
import campusmews.app.shared.generated.resources.not_processed_line
import campusmews.app.shared.generated.resources.not_processed_title
import campusmews.app.shared.generated.resources.not_this_time
import campusmews.app.shared.generated.resources.photo_place_just_now
import com.staryo.campusmews.common.ui.component.CampusButton
import com.staryo.campusmews.common.ui.component.GraphPaperZone
import com.staryo.campusmews.common.ui.component.Polaroid
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.theme.CampusTheme
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.stringResource

// after waiting, when no cat could be found in the photo: calm, nothing stored
@Composable
fun NotProcessedPage(
    photo: ByteArray,
    placeName: String,
    onBackToCamera: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val painter = remember(photo) { BitmapPainter(photo.decodeToImageBitmap()) }
    
    GraphPaperZone(modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 96.dp, bottom = 40.dp, start = 28.dp, end = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                stringResource(Res.string.photo_place_just_now, placeName),
                style = CampusTheme.type.label.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                color = colors.soft,
            )
            Polaroid(
                painter,
                Modifier.padding(top = 26.dp).width(250.dp).tilt(3f),
                caption = stringResource(Res.string.not_this_time),
                milky = true,
            )
            Text(
                stringResource(Res.string.not_processed_title),
                style = CampusTheme.type.title,
                color = colors.ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 26.dp),
            )
            Text(
                stringResource(Res.string.not_processed_line),
                style = CampusTheme.type.bodySmall,
                color = colors.soft,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 10.dp, start = 12.dp, end = 12.dp),
            )
            CampusButton(stringResource(Res.string.back_to_the_camera), onBackToCamera, Modifier.padding(top = 22.dp).width(260.dp))
        }
    }
}
