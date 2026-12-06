package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.staryo.campusmews.common.ui.theme.CampusTheme

// the sun paper note (hunt, guest, empty, no match) with an optional ink control
@Composable
fun InlineNote(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: () -> Unit = {},
    actionActive: Boolean = false,
    tint: Color = CampusTheme.colors.sunNote,
) {
    val colors = CampusTheme.colors

    Row(
        modifier
            .background(tint, CampusTheme.shapes.control)
            .padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = CampusTheme.type.hand, color = colors.ink, modifier = Modifier.weight(1f))
        action?.let { InkControl(onAction, text = it, active = actionActive, activeTint = colors.sageTint) }
    }
}

@Preview
@Composable
private fun InlineNotePreview() {
    CampusTheme {
        Column(Modifier.width(360.dp).padding(16.dp)) {
            InlineNote(
                buildAnnotatedString {
                    append("you haven't met ")
                    withStyle(
                        SpanStyle(fontFamily = CampusTheme.type.bodyStrong.fontFamily, fontWeight = CampusTheme.type.bodyStrong.fontWeight),
                    ) {
                        append("139")
                    }
                    append(" cats yet")
                },
                Modifier.fillMaxWidth(),
                action = "Show only them",
            )
        }
    }
}
