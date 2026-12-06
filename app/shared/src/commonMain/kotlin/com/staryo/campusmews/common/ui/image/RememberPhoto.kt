package com.staryo.campusmews.common.ui.image

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.Painter
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImagePainter
import coil3.compose.LocalPlatformContext
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import coil3.size.Size

// a photo at its full size (boxes are in its own pixels), or null until it has loaded
@Composable
fun rememberPhoto(url: String): Painter? {
    val context = LocalPlatformContext.current
    val request =
        remember(url) {
            ImageRequest
                .Builder(context)
                .data(url)
                .size(Size.ORIGINAL)
                .build()
        }
    val painter = rememberAsyncImagePainter(request)
    val state by painter.state.collectAsStateWithLifecycle()

    return (state as? AsyncImagePainter.State.Success)?.painter
}
