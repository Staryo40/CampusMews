package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.staryo.campusmews.common.ui.theme.CampusTheme

private val GridStep = 22.dp
private val GridLine = 1.dp
private val EdgeLine = 1.5.dp

// a full page, or a top zone that ends in a firmer edge under the header
@Composable
fun GraphPaperZone(
    modifier: Modifier = Modifier,
    bottomEdge: Boolean = false,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val colors = CampusTheme.colors
    
    Box(
        modifier
            .background(colors.graphPaper)
            .drawBehind {
                val step = GridStep.toPx()
                val line = GridLine.toPx()
                var y = step - line
                while (y < size.height) {
                    drawRect(colors.graphLine, Offset(0f, y), Size(size.width, line))
                    y += step
                }
                var x = step - line
                while (x < size.width) {
                    drawRect(colors.graphLine, Offset(x, 0f), Size(line, size.height))
                    x += step
                }
                if (bottomEdge) {
                    val edge = EdgeLine.toPx()
                    drawRect(colors.graphEdge, Offset(0f, size.height - edge), Size(size.width, edge))
                }
            },
        content = content,
    )
}

@Preview
@Composable
private fun GraphPaperZonePreview() {
    CampusTheme {
        Column {
            GraphPaperZone(Modifier.fillMaxWidth().height(140.dp), bottomEdge = true) { Text("Top zone") }
            PaperBackground(Modifier.fillMaxWidth().height(140.dp))
        }
    }
}
