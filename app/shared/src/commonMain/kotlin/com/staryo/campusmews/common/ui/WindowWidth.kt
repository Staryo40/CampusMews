package com.staryo.campusmews.common.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp

private val WideFrom = 840.dp

// desktop, web and tablet landscape: side rail instead of the bar, sheets as centred dialogs
@Composable
fun isWide(): Boolean = LocalWindowInfo.current.containerDpSize.width >= WideFrom
