package com.staryo.campusmews.feature.capture.ui.screen

import androidx.compose.runtime.Composable
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.desktop_camera_line
import campusmews.app.shared.generated.resources.desktop_camera_title
import campusmews.app.shared.generated.resources.draw_phone
import com.staryo.campusmews.common.ui.component.BlockedDrawing
import com.staryo.campusmews.common.ui.component.BlockedPage
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// the Camera tab on desktop, where snapping isn't possible
// TODO: add the local-mode line (try it in the web or Android app, see README) once local mode exists
@Composable
fun CaptureUnavailableScreen() {
    BlockedPage(
        title = stringResource(Res.string.desktop_camera_title),
        line = stringResource(Res.string.desktop_camera_line),
    ) {
        BlockedDrawing(painterResource(Res.drawable.draw_phone))
    }
}
