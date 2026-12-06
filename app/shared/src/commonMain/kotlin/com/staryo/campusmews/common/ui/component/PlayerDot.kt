package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.theme.CampusTheme

// you: a blue dot with a white rim in a soft blue halo
@Composable
fun PlayerDot(modifier: Modifier = Modifier) {
    val blue = CampusTheme.colors.blue

    Box(modifier.size(44.dp).background(blue.copy(alpha = 0.18f), CircleShape), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(20.dp)
                .paperShadow(CircleShape)
                .background(blue, CircleShape)
                .border(3.dp, Color.White, CircleShape),
        )
    }
}
