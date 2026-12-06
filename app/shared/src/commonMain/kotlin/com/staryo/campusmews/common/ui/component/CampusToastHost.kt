package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.theme.CampusTheme
import kotlinx.coroutines.delay

private const val TOAST_MILLIS = 3000L
private const val TOAST_TILT = -1f
private val ToastShadowColor = Color(0x8C000000)

// the shell's one toast host, for any screen that shows a toast
val LocalToasts = staticCompositionLocalOf<SnackbarHostState> { error("No toast host provided") }

// every toast lasts ~3 s whatever duration it was shown with; the platform may lengthen it for accessibility
@Composable
fun CampusToastHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val accessibility = LocalAccessibilityManager.current
    val current = hostState.currentSnackbarData

    LaunchedEffect(current) {
        current ?: return@LaunchedEffect
        val hasAction = current.visuals.actionLabel != null
        delay(
            accessibility?.calculateRecommendedTimeoutMillis(
                TOAST_MILLIS,
                containsIcons = false,
                containsText = true,
                containsControls = hasAction,
            )
                ?: TOAST_MILLIS,
        )
        current.dismiss()
    }

    SnackbarHost(hostState, modifier) { data ->
        Toast(data.visuals.message, data.visuals.actionLabel, onAction = data::performAction)
    }
}

// also used inside sheets, which cover the toast host
@Composable
internal fun Toast(
    message: String,
    action: String?,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val shape = CampusTheme.shapes.control

    Row(
        modifier
            .padding(horizontal = 16.dp)
            .tilt(TOAST_TILT)
            .dropShadow(shape, Shadow(radius = 18.dp, spread = (-8).dp, color = ToastShadowColor, offset = DpOffset(0.dp, 10.dp)))
            .background(colors.ink, shape)
            .padding(start = 15.dp, end = if (action == null) 15.dp else 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            message,
            style = CampusTheme.type.bodyStrong,
            color = colors.card,
            modifier = Modifier.padding(vertical = 10.dp).weight(1f, fill = false),
        )
        action?.let {
            Box(
                Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(role = Role.Button, onClick = onAction)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(it, style = CampusTheme.type.bodyStrong, color = colors.toastAction, textDecoration = TextDecoration.Underline)
            }
        }
    }
}

@Preview
@Composable
private fun ToastPreview() {
    CampusTheme {
        Column(Modifier.padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Toast("Saved to your journal", action = null, onAction = {})
            Toast("Photo deleted", action = "Undo", onAction = {})
        }
    }
}
