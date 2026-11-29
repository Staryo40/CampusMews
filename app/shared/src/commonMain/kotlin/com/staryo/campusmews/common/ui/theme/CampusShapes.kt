package com.staryo.campusmews.common.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class CampusShapes(
    val control: RoundedCornerShape = RoundedCornerShape(12.dp),
    val sticker: RoundedCornerShape = RoundedCornerShape(16.dp),
    val stickerSmall: RoundedCornerShape = RoundedCornerShape(14.dp),
    val card: RoundedCornerShape = RoundedCornerShape(18.dp),
    val sheet: RoundedCornerShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    val photo: RoundedCornerShape = RoundedCornerShape(12.dp),
    val photoSmall: RoundedCornerShape = RoundedCornerShape(10.dp),
    val outline: Dp = 1.8.dp,
    val heroOutline: Dp = 2.dp,
    val hardShadow: Dp = 2.dp,
    val minTouch: Dp = 48.dp,
)
