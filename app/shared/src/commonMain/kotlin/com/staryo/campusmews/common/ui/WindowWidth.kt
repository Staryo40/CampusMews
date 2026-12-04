package com.staryo.campusmews.common.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp

private val WideFrom = 840.dp
private val LandscapeBelow = 480.dp

// wide layouts stop growing here and stay centred
val WideContentWidth = 1040.dp

// a phone on its side is wide enough for the wide layouts but too short, so height is checked first
enum class WindowLayout { Phone, Landscape, Wide }

@Composable
fun windowLayout(): WindowLayout {
    val size = LocalWindowInfo.current.containerDpSize

    return when {
        size.height < LandscapeBelow && size.width > size.height -> WindowLayout.Landscape
        size.width >= WideFrom -> WindowLayout.Wide
        else -> WindowLayout.Phone
    }
}

// desktop, web and tablet landscape: side rail instead of the bar, sheets as centred dialogs
@Composable
fun isWide(): Boolean = windowLayout() == WindowLayout.Wide
