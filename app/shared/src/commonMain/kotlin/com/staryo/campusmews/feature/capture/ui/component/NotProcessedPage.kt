package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.back_to_the_camera
import campusmews.app.shared.generated.resources.not_processed_line
import campusmews.app.shared.generated.resources.not_processed_title
import campusmews.app.shared.generated.resources.not_this_time
import com.staryo.campusmews.common.ui.component.CampusButton
import com.staryo.campusmews.common.ui.theme.CampusTheme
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
    
    PolaroidPage(photo, placeName, tilt = 3f, modifier, caption = stringResource(Res.string.not_this_time)) {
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
            modifier = Modifier.padding(top = 10.dp, start = 24.dp, end = 24.dp),
        )
        CampusButton(stringResource(Res.string.back_to_the_camera), onBackToCamera, Modifier.padding(top = 22.dp).width(260.dp))
    }
}
