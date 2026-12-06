package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.chip_remove
import com.staryo.campusmews.common.ui.theme.CampusTheme
import org.jetbrains.compose.resources.stringResource

enum class ChipStyle { Zone, Summary }

// the whole chip removes it, so the ✕ never needs its own 48 dp target
@Composable
fun CampusChip(
    text: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    style: ChipStyle = ChipStyle.Zone,
) {
    val colors = CampusTheme.colors
    val (fill, ink) =
        when (style) {
            ChipStyle.Zone -> colors.blueTint to colors.ink
            ChipStyle.Summary -> colors.ink to colors.card
        }
    val description = stringResource(Res.string.chip_remove, text)

    Row(
        modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(fill)
            .clickable(role = Role.Button, onClick = onRemove)
            .clearAndSetSemantics {
                contentDescription = description
                role = Role.Button
                onClick {
                    onRemove()
                    true
                }
            }.padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = CampusTheme.type.bodyStrong, color = ink)
        Canvas(Modifier.size(26.dp).background(ink.copy(alpha = 0.12f), CircleShape)) {
            val inset = 9.dp.toPx()
            val stroke = 2.dp.toPx()
            drawLine(ink, Offset(inset, inset), Offset(size.width - inset, size.height - inset), stroke, StrokeCap.Round)
            drawLine(ink, Offset(size.width - inset, inset), Offset(inset, size.height - inset), stroke, StrokeCap.Round)
        }
    }
}

@Preview
@Composable
private fun CampusChipPreview() {
    CampusTheme {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CampusChip("Labtek V", {})
            CampusChip("3 zones · not met", {}, style = ChipStyle.Summary)
        }
    }
}
