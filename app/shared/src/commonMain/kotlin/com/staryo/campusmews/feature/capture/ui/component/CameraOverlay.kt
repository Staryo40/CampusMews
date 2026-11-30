package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.chip_campus
import campusmews.app.shared.generated.resources.chip_outside
import campusmews.app.shared.generated.resources.flash_auto
import campusmews.app.shared.generated.resources.flash_off
import campusmews.app.shared.generated.resources.flash_on
import campusmews.app.shared.generated.resources.ic_pin
import campusmews.app.shared.generated.resources.status_outside
import campusmews.app.shared.generated.resources.status_point_at_cat
import campusmews.app.shared.generated.resources.status_starting
import com.staryo.campusmews.common.ui.component.InkControl
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.feature.capture.hasLiveDetector
import com.staryo.campusmews.feature.capture.presentation.CaptureUiState
import com.staryo.campusmews.feature.capture.presentation.FlashMode
import com.staryo.campusmews.feature.capture.presentation.ShutterBlock
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// the camera: the preview full bleed, the zone chip and flash on top, the status tag and the shutter row below
// TODO: the live preview and the detector's boxes come with the real camera
@Composable
fun CameraOverlay(
    state: CaptureUiState,
    onOpenMap: () -> Unit,
    onShutter: () -> Unit,
    onOpenLastPhoto: () -> Unit,
    modifier: Modifier = Modifier,
    onCycleFlash: () -> Unit = {},
    onCycleDetectionMode: () -> Unit = {},
) {
    val colors = CampusTheme.colors
    val walkedOut = state.block is ShutterBlock.OutsideCampus
    
    Box(modifier.fillMaxSize().background(colors.cameraDark)) {
        Row(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 14.dp, end = 14.dp, top = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            InkControl(
                onClick = onOpenMap,
                text = if (walkedOut) stringResource(Res.string.chip_outside) else state.placeName ?: stringResource(Res.string.chip_campus),
                icon = painterResource(Res.drawable.ic_pin),
                iconTint = colors.blue,
            )
            if (hasLiveDetector) InkControl(onClick = onCycleFlash, text = flashLabel(state.flash))
        }
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when {
                !state.boundaryLoaded -> StatusTag(stringResource(Res.string.status_starting), StatusTone.Waiting)
                walkedOut -> StatusTag(stringResource(Res.string.status_outside), StatusTone.Blocked)
                else -> StatusTag(stringResource(Res.string.status_point_at_cat), StatusTone.Fine)
            }
            Spacer(Modifier.height(20.dp))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 30.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LastPhotoThumb(state.lastShot?.photo, onOpenLastPhoto)
                Shutter(state.canShoot, onShutter)
                if (hasLiveDetector) DetectionModeControl(state.detectionMode, onCycleDetectionMode) else Spacer(Modifier.width(62.dp))
            }
        }
    }
}

@Composable
private fun flashLabel(flash: FlashMode): String = stringResource(
    when (flash) {
        FlashMode.Auto -> Res.string.flash_auto
        FlashMode.On -> Res.string.flash_on
        FlashMode.Off -> Res.string.flash_off
    },
)
