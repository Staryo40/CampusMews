package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.postmark_campus
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.theme.CampusTheme
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// geometry from the mocks' 120 × 120 stamp
private const val BOARD = 120f
private const val CENTRE = 60f
private const val TOP_ARC = 43f
private const val BOTTOM_ARC = 51f

// the meeting stamp: zone on the top arc, campus on the bottom one, date and time in the middle
@Composable
fun Postmark(
    top: String,
    line1: String,
    line2: String,
    modifier: Modifier = Modifier,
    bottom: String = stringResource(Res.string.postmark_campus),
    size: Dp = 96.dp,
    color: Color = CampusTheme.colors.itb,
    // shrinks the two middle lines, for longer words
    middleScale: Float = 1f,
) {
    val measurer = rememberTextMeasurer()
    val font = CampusTheme.type.bodyStrong.fontFamily

    Canvas(modifier.size(size)) {
        val unit = this.size.minDimension / BOARD

        fun style(
            units: Float,
            weight: FontWeight,
            spacing: Float = 0f,
        ) = TextStyle(
            fontFamily = font,
            fontWeight = weight,
            fontSize = (units * unit).toSp(),
            letterSpacing = (spacing * unit).toSp(),
            color = color,
        )

        drawCircle(color, 55f * unit, Offset(CENTRE * unit, CENTRE * unit), style = Stroke(2.6f * unit))
        drawCircle(color, 33f * unit, Offset(CENTRE * unit, CENTRE * unit), style = Stroke(1.6f * unit))
        drawCircle(color, 2.2f * unit, Offset(16f * unit, 73.4f * unit))
        drawCircle(color, 2.2f * unit, Offset(104f * unit, 73.4f * unit))
        drawArcText(measurer, top, style(11.5f, FontWeight.Black, 2f), TOP_ARC * unit, unit, onTop = true)
        drawArcText(measurer, bottom, style(9.5f, FontWeight.Black, 1.5f), BOTTOM_ARC * unit, unit, onTop = false)
        drawCentred(measurer, line1, style(14f * middleScale, FontWeight.Black), 58f * unit)
        drawCentred(measurer, line2, style(10f * middleScale, FontWeight.Bold), 73f * unit)
    }
}

private fun DrawScope.drawCentred(
    measurer: TextMeasurer,
    text: String,
    style: TextStyle,
    baseline: Float,
) {
    val layout = measurer.measure(text, style)
    drawText(layout, topLeft = Offset(size.width / 2 - layout.size.width / 2, baseline - layout.firstBaseline))
}

// letters sit with their baseline on the arc, centred on its top (or bottom) point, reading left to right
private fun DrawScope.drawArcText(
    measurer: TextMeasurer,
    text: String,
    style: TextStyle,
    radius: Float,
    unit: Float,
    onTop: Boolean,
) {
    val letters = text.map { measurer.measure(it.toString(), style) }
    val total = letters.sumOf { it.size.width.toDouble() }.toFloat()
    val centre = Offset(CENTRE * unit, CENTRE * unit)
    var run = 0f
    letters.forEach { letter ->
        val middle = run + letter.size.width / 2f
        val angle = if (onTop) -PI / 2 + (middle - total / 2) / radius else PI / 2 - (middle - total / 2) / radius
        val point = Offset(centre.x + radius * cos(angle).toFloat(), centre.y + radius * sin(angle).toFloat())
        val turn = (angle * 180 / PI).toFloat() + if (onTop) 90f else -90f
        rotate(turn, point) {
            translate(point.x - letter.size.width / 2f, point.y - letter.firstBaseline) { drawText(letter) }
        }
        run += letter.size.width
    }
}

@Preview
@Composable
private fun PostmarkPreview() {
    CampusTheme {
        Row(Modifier.padding(24.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Postmark("LABTEK V", "24 NOV", "12:36", Modifier.tilt(-12f))
            Postmark("ITB GANESHA", "20 OCT", "2026", size = 120.dp)
        }
    }
}
