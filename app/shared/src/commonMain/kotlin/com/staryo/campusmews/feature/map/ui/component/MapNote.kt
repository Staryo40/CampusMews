package com.staryo.campusmews.feature.map.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.staryo.campusmews.common.ui.component.ButtonStyle
import com.staryo.campusmews.common.ui.component.CampusButton
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.theme.CampusTheme

private val NoteShape = RoundedCornerShape(16.dp)

// the sun note on the map: what's wrong and the one way out
@Composable
fun MapNote(
    title: String,
    line: String,
    action: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors

    Column(
        modifier
            .fillMaxWidth()
            .keepTaps()
            .paperShadow(NoteShape)
            .background(colors.sunNote, NoteShape)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, style = CampusTheme.type.heading.copy(fontSize = 21.sp), color = colors.ink, textAlign = TextAlign.Center)
        Text(
            line,
            style = CampusTheme.type.bodySmall.copy(fontSize = 13.5.sp),
            color = colors.soft,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp),
        )
        CampusButton(action, onAction, Modifier.padding(top = 12.dp), style = ButtonStyle.Secondary)
    }
}
