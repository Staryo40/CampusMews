package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.box_cat
import campusmews.app.shared.generated.resources.box_cat_score
import com.staryo.campusmews.common.ui.theme.CampusTheme
import org.jetbrains.compose.resources.stringResource
import kotlin.math.max
import kotlin.math.roundToInt

private val BoxShape = RoundedCornerShape(20.dp)
private val LabelLift = 14.dp
private val LabelInset = 16.dp

@Composable
fun LiveBoxes(
    seen: SeenCats,
    withScore: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val density = LocalDensity.current
    val plain = stringResource(Res.string.box_cat)

    BoxWithConstraints(modifier) {
        val viewWidth = constraints.maxWidth.toFloat()
        val viewHeight = constraints.maxHeight.toFloat()
        val scale = max(viewWidth / seen.frameWidth, viewHeight / seen.frameHeight)
        val dx = (viewWidth - seen.frameWidth * scale) / 2
        val dy = (viewHeight - seen.frameHeight * scale) / 2

        seen.cats.forEach { cat ->
            val left = (dx + cat.x1 * seen.frameWidth * scale).coerceIn(0f, viewWidth)
            val top = (dy + cat.y1 * seen.frameHeight * scale).coerceIn(0f, viewHeight)
            val right = (dx + cat.x2 * seen.frameWidth * scale).coerceIn(0f, viewWidth)
            val bottom = (dy + cat.y2 * seen.frameHeight * scale).coerceIn(0f, viewHeight)
            if (right <= left || bottom <= top) return@forEach
            val label = if (withScore) stringResource(Res.string.box_cat_score, (cat.score * 100).roundToInt()) else plain

            with(density) {
                Box(
                    Modifier
                        .offset { IntOffset(left.roundToInt(), top.roundToInt()) }
                        .size((right - left).toDp(), (bottom - top).toDp())
                        .border(3.dp, colors.sun, BoxShape),
                )
                Text(
                    label,
                    style = CampusTheme.type.hand.copy(fontWeight = FontWeight.Bold),
                    color = colors.ink,
                    modifier =
                        Modifier
                            .offset {
                                IntOffset(
                                    (left + LabelInset.toPx()).roundToInt(),
                                    (top - LabelLift.toPx()).coerceAtLeast(0f).roundToInt(),
                                )
                            }.background(colors.sun, CircleShape)
                            .padding(horizontal = 10.dp, vertical = 1.dp),
                )
            }
        }
    }
}
