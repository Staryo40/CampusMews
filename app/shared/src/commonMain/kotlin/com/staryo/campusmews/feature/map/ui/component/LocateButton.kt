package com.staryo.campusmews.feature.map.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.ic_locate
import campusmews.app.shared.generated.resources.map_locate
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.theme.CampusTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// back to your dot; off (greyed) with no location
@Composable
fun LocateButton(enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = CampusTheme.colors

    Box(
        modifier
            .size(48.dp)
            .then(if (enabled) Modifier.paperShadow(CircleShape) else Modifier)
            .clip(CircleShape)
            .background(if (enabled) colors.card else colors.paper)
            .border(1.6.dp, colors.line, CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(Res.drawable.ic_locate),
            contentDescription = stringResource(Res.string.map_locate),
            tint = if (enabled) colors.blue else colors.faint,
            modifier = Modifier.size(22.dp),
        )
    }
}
