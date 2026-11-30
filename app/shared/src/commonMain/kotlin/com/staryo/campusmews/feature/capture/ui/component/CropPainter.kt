package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.IntRect

// draws one part of a full-size photo painter
class CropPainter(
    private val source: Painter,
    private val crop: IntRect,
) : Painter() {
    override val intrinsicSize: Size = Size(crop.width.toFloat(), crop.height.toFloat())

    override fun DrawScope.onDraw() {
        val scale = size.width / crop.width
        val full = source.intrinsicSize
        
        clipRect {
            translate(-crop.left * scale, -crop.top * scale) {
                with(source) { draw(Size(full.width * scale, full.height * scale)) }
            }
        }
    }
}
