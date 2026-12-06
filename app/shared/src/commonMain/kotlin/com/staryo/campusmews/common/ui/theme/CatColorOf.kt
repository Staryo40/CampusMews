package com.staryo.campusmews.common.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.uuid.Uuid

fun catColorOf(
    id: Uuid,
    tints: List<Color>,
): Color = id.toLongs { _, low -> tints[low.mod(tints.size)] }
