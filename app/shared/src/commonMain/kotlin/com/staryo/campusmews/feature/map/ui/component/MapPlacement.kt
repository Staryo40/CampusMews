package com.staryo.campusmews.feature.map.ui.component

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import kotlin.math.roundToInt

// places something on the map: centred across on a point (dp from the view's top left), and centred down too
// unless anchorY says how far down from its top the point should fall; read at placement, so panning only moves it
fun Modifier.placeAt(
    point: () -> Offset,
    anchorY: Dp? = null,
): Modifier =
    layout { measurable, constraints ->
        val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
        layout(placeable.width, placeable.height) {
            val at = point()
            val down = anchorY?.roundToPx() ?: (placeable.height / 2)
            placeable.place((at.x * density - placeable.width / 2f).roundToInt(), (at.y * density).roundToInt() - down)
        }
    }

// a card over the map keeps its taps, so they don't reach the map under it
fun Modifier.keepTaps(): Modifier = pointerInput(Unit) { detectTapGestures { } }
