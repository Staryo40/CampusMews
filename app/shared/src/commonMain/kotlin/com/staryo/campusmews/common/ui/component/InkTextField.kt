package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.staryo.campusmews.common.ui.theme.CampusTheme

// one line of text in an ink outline, terra when it's wrong; trailing is a small handwritten count
@Composable
fun InkTextField(
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    trailing: String? = null,
    wrong: Boolean = false,
    enabled: Boolean = true,
    // a small paw trail takes the count's place
    busy: Boolean = false,
) {
    val colors = CampusTheme.colors
    val shape = CampusTheme.shapes.control
    val style = CampusTheme.type.body.copy(color = colors.ink)
    
    BasicTextField(
        value,
        onChange,
        enabled = enabled,
        singleLine = true,
        textStyle = style,
        cursorBrush = SolidColor(colors.ink),
        modifier = modifier.fillMaxWidth(),
        decorationBox = { field ->
            Row(
                Modifier
                    .background(colors.card, shape)
                    .border(CampusTheme.shapes.outline, if (wrong) colors.terraDeep else colors.ink, shape)
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) Text(placeholder, style = style, color = colors.faint)
                    field()
                }
                if (busy) PawTrail(Modifier.size(44.dp, 12.dp), color = colors.ink)
                trailing?.takeIf { !busy }?.let { Text(it, style = CampusTheme.type.handSmall, color = colors.soft) }
            }
        },
    )
}
