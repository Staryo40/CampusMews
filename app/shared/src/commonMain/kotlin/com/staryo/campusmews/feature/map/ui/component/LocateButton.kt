package com.staryo.campusmews.feature.map.ui.component

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.ic_locate
import campusmews.app.shared.generated.resources.map_locate
import com.staryo.campusmews.common.ui.component.InkSurface
import com.staryo.campusmews.common.ui.theme.CampusTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val LocateShape = RoundedCornerShape(14.dp)

// back to your dot; off (greyed) with no location
@Composable
fun LocateButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors

    InkSurface(onClick, LocateShape, if (enabled) colors.card else colors.paperShade, modifier.size(46.dp), enabled) {
        Icon(
            painterResource(Res.drawable.ic_locate),
            contentDescription = stringResource(Res.string.map_locate),
            tint = if (enabled) colors.blue else colors.faint,
            modifier = Modifier.size(22.dp),
        )
    }
}
