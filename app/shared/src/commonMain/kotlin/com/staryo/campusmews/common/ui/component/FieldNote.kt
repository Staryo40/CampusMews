package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.theme.CampusTheme

private val NoteShape = RoundedCornerShape(6.dp)
private val TabShape = RoundedCornerShape(6.dp)

// a row with onClick is a link row: underlined value and an arrow; icon is the flat tab before the key
// a value shown on a pill: sage for counts, dashed for "not met yet"
enum class ValuePill { Sage, Dashed }

data class FieldNoteRow(
    val key: String,
    val value: String,
    val icon: Painter? = null,
    val iconTint: Color? = null,
    val valueIcon: Painter? = null,
    val onClick: (() -> Unit)? = null,
    val pill: ValuePill? = null,
    // the profile's bigger Fraunces value, with a small handwritten note after it
    val headValue: Boolean = false,
    val valueNote: String? = null,
)

@Composable
fun FieldNote(
    rows: List<FieldNoteRow>,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors

    Column(
        modifier
            .paperShadow(NoteShape)
            .background(colors.card, NoteShape)
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        rows.forEachIndexed { index, row ->
            if (index > 0) HorizontalDivider(thickness = 1.5.dp, color = colors.line)
            NoteRow(row)
        }
    }
}

@Composable
private fun NoteRow(row: FieldNoteRow) {
    val colors = CampusTheme.colors
    val link = row.onClick

    Row(
        Modifier
            .then(if (link != null) Modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClick = link) else Modifier)
            .padding(top = 10.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        row.icon?.let {
            Box(Modifier.size(26.dp).background(row.iconTint ?: colors.sunNote, TabShape), contentAlignment = Alignment.Center) {
                Icon(it, contentDescription = null, tint = colors.ink, modifier = Modifier.size(15.dp))
            }
        }
        Text(row.key, style = CampusTheme.type.hand, color = colors.soft, modifier = Modifier.alignByBaseline())
        FlowRow(
            Modifier.weight(1f).alignByBaseline(),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            row.valueIcon?.let { Icon(it, contentDescription = null, tint = colors.ink, modifier = Modifier.size(16.dp)) }
            Text(
                row.value,
                style = if (row.headValue) CampusTheme.type.subheading.copy(fontSize = 17.sp) else CampusTheme.type.bodyStrong,
                color = if (row.pill == ValuePill.Dashed) colors.soft else colors.ink,
                textAlign = TextAlign.End,
                textDecoration = if (link != null) TextDecoration.Underline else null,
                modifier = row.pill?.let { Modifier.valuePill(it, colors.sageTint, colors.soft) } ?: Modifier,
            )
            row.valueNote?.let { Text(it, style = CampusTheme.type.handSmall.copy(fontSize = 14.sp), color = colors.soft) }
            if (link != null) Text("→", style = CampusTheme.type.bodyStrong, color = colors.ink)
        }
    }
}

@Preview
@Composable
private fun FieldNotePreview() {
    CampusTheme {
        FieldNote(
            listOf(
                FieldNoteRow("where", "Labtek V", onClick = {}),
                FieldNoteRow("when", "Today, 12:36"),
                FieldNoteRow("first met", "20 Oct"),
            ),
            Modifier.width(340.dp).padding(16.dp),
        )
    }
}

private val PillShape = RoundedCornerShape(8.dp)

private fun Modifier.valuePill(
    pill: ValuePill,
    sage: Color,
    dash: Color,
): Modifier =
    when (pill) {
        ValuePill.Sage -> {
            background(sage, PillShape).padding(horizontal = 7.dp)
        }

        ValuePill.Dashed -> {
            drawBehind {
                drawRoundRect(
                    dash,
                    cornerRadius = CornerRadius(8.dp.toPx()),
                    style = Stroke(1.4.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))),
                )
            }.padding(horizontal = 7.dp)
        }
    }
