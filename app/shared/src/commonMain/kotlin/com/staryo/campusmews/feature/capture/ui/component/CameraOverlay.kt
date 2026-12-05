package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.chip_campus
import campusmews.app.shared.generated.resources.chip_locating
import campusmews.app.shared.generated.resources.chip_outside
import campusmews.app.shared.generated.resources.flash_auto
import campusmews.app.shared.generated.resources.flash_off
import campusmews.app.shared.generated.resources.flash_on
import campusmews.app.shared.generated.resources.ic_pin
import campusmews.app.shared.generated.resources.status_fuzzy
import campusmews.app.shared.generated.resources.status_outside
import campusmews.app.shared.generated.resources.status_phone_only
import campusmews.app.shared.generated.resources.status_point_at_cat
import campusmews.app.shared.generated.resources.status_starting
import com.staryo.campusmews.common.ui.WindowLayout
import com.staryo.campusmews.common.ui.component.InkControl
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.common.ui.windowLayout
import com.staryo.campusmews.feature.capture.hasLiveDetector
import com.staryo.campusmews.feature.capture.presentation.CaptureUiState
import com.staryo.campusmews.feature.capture.presentation.DetectionMode
import com.staryo.campusmews.feature.capture.presentation.FlashMode
import com.staryo.campusmews.feature.capture.presentation.ShutterBlock
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val SideColumnWidth = 96.dp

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
    // the live camera, drawn under everything; null shows the dark backdrop only
    preview: (@Composable (Modifier) -> Unit)? = null,
    starting: Boolean = false,
    onShutterLong: (() -> Unit)? = null,
    onDemoPhotos: (() -> Unit)? = null,
    phoneOnly: Boolean = false,
    seen: SeenCats? = null,
) {
    val colors = CampusTheme.colors
    val walkedOut = state.block is ShutterBlock.OutsideCampus
    val fuzzy = state.block == ShutterBlock.FuzzyLocation
    
    val sideways = windowLayout() == WindowLayout.Landscape
    val place: @Composable () -> Unit = {
        InkControl(
            onClick = onOpenMap,
            text = when {
                walkedOut -> stringResource(Res.string.chip_outside)
                fuzzy -> stringResource(Res.string.chip_locating)
                else -> state.placeName ?: stringResource(Res.string.chip_campus)
            },
            icon = painterResource(Res.drawable.ic_pin),
            iconTint = colors.blue,
        )
    }
    val flash: @Composable () -> Unit = { if (hasLiveDetector) InkControl(onClick = onCycleFlash, text = flashLabel(state.flash)) }
    val lastPhoto: @Composable () -> Unit = { LastPhotoThumb(state.lastShot?.photo, onOpenLastPhoto) }
    val mode: @Composable () -> Unit = {
        if (onDemoPhotos == null && !hasLiveDetector) {
            Spacer(Modifier.size(62.dp))
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                onDemoPhotos?.let { DemoPhotosControl(it) }
                if (hasLiveDetector) DetectionModeControl(state.detectionMode, onCycleDetectionMode)
            }
        }
    }
    
    val canShoot = state.canShoot && !starting && !phoneOnly && (seen == null || seen.cats.isNotEmpty())
    
    Box(modifier.fillMaxSize().background(colors.cameraDark)) {
        preview?.invoke(Modifier.fillMaxSize())
        if (seen != null && state.detectionMode != DetectionMode.NoBoxes) {
            LiveBoxes(seen, withScore = state.detectionMode == DetectionMode.BoxesAndScore, Modifier.fillMaxSize())
        }
        if (sideways) {
            // phone on its side: chips on top, the last photo, shutter and mode down the right edge
            Row(
                Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.End))
                    .padding(start = 14.dp, end = 14.dp + SideColumnWidth, top = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                place()
                flash()
            }
            CameraStatus(walkedOut, fuzzy, starting, phoneOnly, Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp))
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.End + WindowInsetsSides.Vertical))
                    .width(SideColumnWidth)
                    .padding(vertical = 14.dp),
            ) {
                Box(Modifier.align(Alignment.TopCenter)) { lastPhoto() }
                Box(Modifier.align(Alignment.Center)) { Shutter(canShoot, onShutter, onLongClick = onShutterLong) }
                Box(Modifier.align(Alignment.BottomCenter)) { mode() }
            }
        } else {
            Row(
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 14.dp, end = 14.dp, top = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                place()
                flash()
            }
            Column(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CameraStatus(walkedOut, fuzzy, starting, phoneOnly)
                Spacer(Modifier.height(20.dp))
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 30.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    lastPhoto()
                    Shutter(canShoot, onShutter, onLongClick = onShutterLong)
                    mode()
                }
            }
        }
    }
}

@Composable
private fun CameraStatus(walkedOut: Boolean, fuzzy: Boolean, starting: Boolean, phoneOnly: Boolean, modifier: Modifier = Modifier) {
    when {
        phoneOnly -> StatusTag(stringResource(Res.string.status_phone_only), StatusTone.Blocked, modifier)
        walkedOut -> StatusTag(stringResource(Res.string.status_outside), StatusTone.Blocked, modifier)
        fuzzy -> StatusTag(stringResource(Res.string.status_fuzzy), StatusTone.Waiting, modifier)
        starting -> StatusTag(stringResource(Res.string.status_starting), StatusTone.Waiting, modifier)
        else -> StatusTag(stringResource(Res.string.status_point_at_cat), StatusTone.Fine, modifier)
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
