package com.staryo.campusmews.feature.capture.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.desktop_camera_line
import campusmews.app.shared.generated.resources.desktop_camera_local
import campusmews.app.shared.generated.resources.desktop_camera_title
import campusmews.app.shared.generated.resources.draw_phone
import campusmews.app.shared.generated.resources.ic_camera
import com.staryo.campusmews.common.ui.component.BlockedDrawing
import com.staryo.campusmews.common.ui.component.BlockedPage
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.capture.data.CaptureRepository
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

// the Camera tab on desktop, where snapping isn't possible
@Composable
fun CaptureUnavailableScreen(
    modifier: Modifier = Modifier,
    repository: CaptureRepository = koinInject(),
) {
    val localMode by produceState(false, repository) { value = runCatching { repository.demoPhotosOn() }.getOrDefault(false) }

    BlockedPage(
        title = stringResource(Res.string.desktop_camera_title),
        line = stringResource(Res.string.desktop_camera_line),
        modifier = modifier,
        extra = { if (localMode) LocalModeNote() },
    ) {
        BlockedDrawing(painterResource(Res.drawable.draw_phone))
    }
}

@Composable
private fun LocalModeNote() {
    val colors = CampusTheme.colors

    Row(
        Modifier
            .padding(
                top = 20.dp,
            ).fillMaxWidth()
            .background(colors.sunNote, CampusTheme.shapes.control)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(Res.drawable.ic_camera), contentDescription = null, tint = colors.ink, modifier = Modifier.size(16.dp))
        Text(
            stringResource(Res.string.desktop_camera_local),
            style = CampusTheme.type.hand.copy(fontWeight = FontWeight.Bold),
            color = colors.ink,
        )
    }
}
