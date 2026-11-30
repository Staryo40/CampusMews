package com.staryo.campusmews.common.ui.image

import coil3.request.ImageRequest

// pixels we can draw into another bitmap; Android's hardware bitmaps can't be
expect fun ImageRequest.Builder.readablePixels(): ImageRequest.Builder
