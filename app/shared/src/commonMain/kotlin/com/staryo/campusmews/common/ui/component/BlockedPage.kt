package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.draw_server
import com.staryo.campusmews.common.ui.modifier.drawnUnderline
import com.staryo.campusmews.common.ui.modifier.inkOutline
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.theme.CampusTheme
import org.jetbrains.compose.resources.painterResource

private val DrawingShape = RoundedCornerShape(40.dp)
private const val DrawingTilt = -4f

// a whole screen that can't do its job: an object on graph paper, an underlined title, one line, the fix as the only button
@Composable
fun BlockedPage(
    title: String,
    line: String,
    action: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    busy: Boolean = false,
    picture: @Composable () -> Unit,
) {
    val colors = CampusTheme.colors
    
    GraphPaperZone(modifier.fillMaxSize()) {
        Column(
            Modifier
                .align(Alignment.Center)
                .fillMaxSize()
                .widthIn(max = 480.dp)
                .padding(horizontal = 28.dp),
        ) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                picture()
            }
            Text(
                title,
                style = CampusTheme.type.title,
                color = colors.ink,
                modifier = Modifier.drawnUnderline(colors.ink),
            )
            Text(line, style = CampusTheme.type.bodySmall, color = colors.soft, modifier = Modifier.padding(top = 18.dp))
            CampusButton(action, onAction, Modifier.padding(top = 20.dp, bottom = 56.dp), busy = busy)
        }
    }
}

// the blocked pages' drawn object: a tilted card holding one of the mocks' drawings
@Composable
fun BlockedDrawing(
    drawing: Painter,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    
    Box(
        modifier
            .size(190.dp)
            .tilt(DrawingTilt)
            .paperShadow(DrawingShape)
            .background(colors.card, DrawingShape)
            .inkOutline(DrawingShape, colors.ink, CampusTheme.shapes.heroOutline),
        contentAlignment = Alignment.Center,
    ) {
        Image(drawing, contentDescription = null, modifier = Modifier.size(110.dp))
    }
}

@Preview
@Composable
private fun BlockedPagePreview() {
    CampusTheme {
        BlockedPage(
            title = "CampusMews can't reach its server",
            line = "You're online, but the server isn't answering right now. Your photos are safe.",
            action = "Try again",
            onAction = {},
            modifier = Modifier.size(390.dp, 760.dp),
        ) {
            BlockedDrawing(painterResource(Res.drawable.draw_server))
        }
    }
}
