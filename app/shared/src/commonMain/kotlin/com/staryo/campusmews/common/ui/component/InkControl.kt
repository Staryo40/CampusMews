package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.theme.CampusTheme

private const val ACTIVE_TILT = -3f

// the small ink-outlined control (Back, Zones, Account, Edit, ⋯, Flash); active takes the section's tint and tilts
@Composable
fun InkControl(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    icon: Painter? = null,
    iconTint: Color? = null,
    contentDescription: String? = null,
    active: Boolean = false,
    activeTint: Color = CampusTheme.colors.apricot,
    enabled: Boolean = true,
    busy: Boolean = false,
) {
    val colors = CampusTheme.colors
    val ink = if (enabled) colors.ink else colors.soft

    InkSurface(
        onClick = { if (!busy) onClick() },
        shape = CampusTheme.shapes.control,
        color =
            if (active && enabled) {
                activeTint
            } else if (enabled) {
                colors.card
            } else {
                colors.paper
            },
        modifier =
            modifier
                .then(if (active && enabled) Modifier.tilt(ACTIVE_TILT) else Modifier)
                .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier),
        enabled = enabled,
    ) {
        Row(
            Modifier.padding(horizontal = if (text == null) 8.dp else 11.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (busy) {
                PawTrail(Modifier.size(44.dp, 10.dp), color = ink)
            } else {
                icon?.let { Icon(it, contentDescription = null, tint = iconTint ?: ink, modifier = Modifier.size(15.dp)) }
                text?.let { Text(it, style = CampusTheme.type.control, color = ink) }
            }
        }
    }
}

@Preview
@Composable
private fun InkControlPreview() {
    CampusTheme {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            InkControl({}, text = "Back")
            InkControl({}, text = "Zones", active = true, activeTint = CampusTheme.colors.blueTint)
            InkControl({}, text = "Edit", enabled = false)
            InkControl({}, text = "Save", busy = true)
        }
    }
}
