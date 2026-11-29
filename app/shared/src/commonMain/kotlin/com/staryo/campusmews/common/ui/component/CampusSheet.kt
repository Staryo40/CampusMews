package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.staryo.campusmews.common.ui.theme.CampusTheme

private val SheetRadius = 24.dp

// stays composed while it slides away, so turning visible off animates the sheet out
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    title: String,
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
            SheetBody(title, modifier, content)
        }
    }
}

@Composable
private fun SheetBody(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CampusTheme.colors

    PaperBackground(
        Modifier.fillMaxWidth().openTopOutline(colors.ink, CampusTheme.shapes.outline, SheetRadius),
    ) {
        Column(
            modifier
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                .padding(start = 22.dp, end = 22.dp, top = 10.dp, bottom = 24.dp),
        ) {
            Box(
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(44.dp, 5.dp)
                    .background(colors.sheetHandle, RoundedCornerShape(3.dp)),
            )
            Text(title, style = CampusTheme.type.heading, color = colors.ink, modifier = Modifier.padding(top = 14.dp))
            content()
        }
    }
}

// the sheet's outline runs over the top and down the sides, leaving the bottom edge open
private fun Modifier.openTopOutline(color: Color, width: Dp, radius: Dp): Modifier = drawWithContent {
    drawContent()
    val half = width.toPx() / 2
    val r = radius.toPx() - half
    val right = size.width - half
    val path = Path().apply {
        moveTo(half, size.height)
        lineTo(half, half + r)
        arcTo(Rect(half, half, half + 2 * r, half + 2 * r), 180f, 90f, false)
        lineTo(right - r, half)
        arcTo(Rect(right - 2 * r, half, right, half + 2 * r), 270f, 90f, false)
        lineTo(right, size.height)
    }
    drawPath(path, color, style = Stroke(width.toPx()))
}

@Preview
@Composable
private fun CampusSheetPreview() {
    CampusTheme {
        Box(Modifier.width(390.dp)) {
            SheetBody("Account") {
                Text("Signed in as aryo", style = CampusTheme.type.bodySmall, color = CampusTheme.colors.soft)
                CampusButton("Sign out", {}, Modifier.fillMaxWidth().padding(top = 16.dp), style = ButtonStyle.Secondary)
            }
        }
    }
}
