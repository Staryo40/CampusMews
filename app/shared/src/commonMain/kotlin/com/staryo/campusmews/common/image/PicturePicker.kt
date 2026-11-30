package com.staryo.campusmews.common.image

import androidx.compose.runtime.Composable

// opens the platform's picture picker; nothing comes back when it's closed without picking
@Composable
expect fun rememberPicturePicker(onPicked: (ByteArray) -> Unit): () -> Unit
