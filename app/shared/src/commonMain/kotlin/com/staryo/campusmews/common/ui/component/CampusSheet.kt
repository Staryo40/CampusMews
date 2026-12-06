package com.staryo.campusmews.common.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.staryo.campusmews.common.ui.isWide
import com.staryo.campusmews.common.ui.modifier.inkOutline
import com.staryo.campusmews.common.ui.modifier.openTopOutline
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.theme.CampusTheme

private val SheetRadius = 24.dp
private val CentredShape = RoundedCornerShape(SheetRadius)
private val CentredWidth = 480.dp
val SidePanelWidth = 340.dp
private const val FADE_MILLIS = 150

// a bottom sheet on phones, a centred card over the same dim on wide windows; turning visible off animates it out
@Composable
fun CampusSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    // a small handwritten label above the title
    tag: String? = null,
    // wide windows: a panel down the right edge instead of a centred card, so what it filters stays in view
    sidePanel: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (isWide()) {
        if (sidePanel) {
            SidePanelSheet(
                visible,
                onDismiss,
                title,
                modifier,
                content,
            )
        } else {
            CentredSheet(visible, onDismiss, title, tag, modifier, content)
        }
    } else {
        BottomSheet(visible, onDismiss, title, tag, modifier, content)
    }
}

// stays composed while it slides away
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BottomSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    title: String,
    tag: String?,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CampusTheme.colors
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var shown by remember { mutableStateOf(false) }

    LaunchedEffect(visible) {
        if (visible) {
            shown = true
        } else if (shown) {
            state.hide()
            shown = false
        }
    }

    if (shown) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = state,
            shape = CampusTheme.shapes.sheet,
            containerColor = colors.paper,
            contentColor = colors.ink,
            scrimColor = colors.scrim,
            dragHandle = null,
            contentWindowInsets = { WindowInsets(0) },
        ) {
            SheetBody(title, centred = false, modifier, tag, content)
        }
    }
}

// a focusable popup draws its own dim, since a dialog's scrim colour can't be set on every platform
@Suppress("ktlint:compose:modifier-not-used-at-root")
@Composable
private fun CentredSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    title: String,
    tag: String?,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val transition = remember { MutableTransitionState(false) }
    val fade = if (CampusTheme.reducedMotion) snap() else tween<Float>(FADE_MILLIS)
    transition.targetState = visible

    if (transition.currentState || transition.targetState) {
        Popup(alignment = Alignment.Center, onDismissRequest = onDismiss, properties = PopupProperties(focusable = true)) {
            AnimatedVisibility(transition, enter = fadeIn(fade), exit = fadeOut(fade)) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(CampusTheme.colors.scrim)
                        .pointerInput(onDismiss) { detectTapGestures { onDismiss() } },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier
                            .padding(24.dp)
                            .widthIn(max = CentredWidth)
                            .pointerInput(Unit) { detectTapGestures { } },
                    ) {
                        SheetBody(title, centred = true, modifier, tag, content)
                    }
                }
            }
        }
    }
}

// no dim: a tap outside closes it
@Suppress("ktlint:compose:modifier-not-used-at-root")
@Composable
private fun SidePanelSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val transition = remember { MutableTransitionState(false) }
    val fade = if (CampusTheme.reducedMotion) snap() else tween<Float>(FADE_MILLIS)
    transition.targetState = visible

    if (transition.currentState || transition.targetState) {
        Popup(alignment = Alignment.TopEnd, onDismissRequest = onDismiss, properties = PopupProperties(focusable = true)) {
            AnimatedVisibility(transition, enter = fadeIn(fade), exit = fadeOut(fade)) {
                Box(Modifier.padding(16.dp).width(SidePanelWidth)) {
                    SheetBody(title, centred = true, modifier, content = content)
                }
            }
        }
    }
}

@Suppress("ktlint:compose:modifier-not-used-at-root")
@Composable
private fun SheetBody(
    title: String,
    centred: Boolean,
    modifier: Modifier = Modifier,
    tag: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CampusTheme.colors
    val shapes = CampusTheme.shapes
    val frame =
        if (centred) {
            Modifier.clip(CentredShape).inkOutline(CentredShape, colors.ink, shapes.outline)
        } else {
            Modifier.openTopOutline(colors.ink, shapes.outline, SheetRadius)
        }

    PaperBackground(Modifier.fillMaxWidth().then(frame)) {
        Column(
            modifier
                .then(
                    if (centred) {
                        Modifier.padding(22.dp)
                    } else {
                        Modifier
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                            .padding(start = 22.dp, end = 22.dp, top = 10.dp, bottom = 24.dp)
                    },
                ),
        ) {
            if (!centred) {
                Box(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 14.dp)
                        .size(44.dp, 5.dp)
                        .background(colors.sheetHandle, RoundedCornerShape(3.dp)),
                )
            }
            tag?.let { SheetTag(it, Modifier.padding(bottom = 8.dp)) }
            Text(title, style = CampusTheme.type.heading, color = colors.ink)
            content()
        }
    }
}

@Composable
private fun SheetTag(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val shape = RoundedCornerShape(8.dp)

    Text(
        text,
        style = CampusTheme.type.handSmall,
        color = colors.ink,
        modifier =
            modifier
                .tilt(-2f)
                .background(colors.sunSticker, shape)
                .border(1.5.dp, colors.ink, shape)
                .padding(horizontal = 10.dp, vertical = 2.dp),
    )
}

@Preview
@Composable
private fun CampusSheetPreview() {
    CampusTheme {
        Box(Modifier.width(390.dp)) {
            SheetBody("Account", centred = false) {
                Text("Signed in as aryo", style = CampusTheme.type.bodySmall, color = CampusTheme.colors.soft)
                CampusButton("Sign out", {}, Modifier.fillMaxWidth().padding(top = 16.dp), style = ButtonStyle.Secondary)
            }
        }
    }
}
