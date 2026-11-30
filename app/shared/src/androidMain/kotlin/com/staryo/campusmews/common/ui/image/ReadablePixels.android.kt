package com.staryo.campusmews.common.ui.image

import coil3.request.ImageRequest
import coil3.request.allowHardware

actual fun ImageRequest.Builder.readablePixels(): ImageRequest.Builder = allowHardware(false)
